package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ArmoryItemEntity
import com.example.data.BattleMissionEntity
import com.example.data.CoinTransactionEntity
import com.example.data.FireBattleDatabase
import com.example.data.FireBattleRepository
import com.example.data.GearType
import com.example.data.MatchRecordEntity
import com.example.data.PlayerProfile
import com.example.model.ArenaMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FireBattleUiState(
    val isLoading: Boolean = true,
    val profile: PlayerProfile = PlayerProfile(),
    val skins: List<ArmoryItemEntity> = emptyList(),
    val missions: List<BattleMissionEntity> = emptyList(),
    val transactions: List<CoinTransactionEntity> = emptyList(),
    val matchRecords: List<MatchRecordEntity> = emptyList(),
    val selectedMode: ArenaMode = ArenaMode.SKIRMISH,
    val canClaimDaily: Boolean = true,
    val nextDailyReward: Int = 100
)

class FireBattleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FireBattleRepository(
        FireBattleDatabase.getInstance(application).fireBattleDao()
    )

    private val _selectedMode = MutableStateFlow(ArenaMode.SKIRMISH)
    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val _activeMatchResult = MutableStateFlow<MatchSummary?>(null)
    val activeMatchResult: StateFlow<MatchSummary?> = _activeMatchResult.asStateFlow()

    val uiState: StateFlow<FireBattleUiState> = combine(
        repository.profile,
        repository.armoryItems,
        repository.missions,
        repository.transactions,
        repository.matchRecords,
        _selectedMode
    ) { values ->
        val profile = values[0] as PlayerProfile
        @Suppress("UNCHECKED_CAST")
        val skins = values[1] as List<ArmoryItemEntity>
        @Suppress("UNCHECKED_CAST")
        val missions = values[2] as List<BattleMissionEntity>
        @Suppress("UNCHECKED_CAST")
        val transactions = values[3] as List<CoinTransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val records = values[4] as List<MatchRecordEntity>
        val mode = values[5] as ArenaMode

        val today = repository.currentEpochDay()
        val canClaim = profile.lastCheckInEpochDay != today
        val previewStreak = if (profile.lastCheckInEpochDay == today - 1) {
            (profile.dailyStreak % 7) + 1
        } else if (!canClaim) {
            profile.dailyStreak
        } else {
            1
        }

        FireBattleUiState(
            isLoading = false,
            profile = profile,
            skins = skins,
            missions = missions,
            transactions = transactions,
            matchRecords = records,
            selectedMode = mode,
            canClaimDaily = canClaim,
            nextDailyReward = repository.dailyRewardForStreak(previewStreak)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FireBattleUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun selectMode(mode: ArenaMode) {
        _selectedMode.value = mode
    }

    fun claimDailyCheckIn() {
        viewModelScope.launch {
            repository.claimDailyCheckIn()
                .onSuccess { reward ->
                    _snackbarEvents.emit("Claimed +$reward FireCoins daily streak bonus!")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Already claimed today")
                }
        }
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            repository.claimMission(missionId)
                .onSuccess { reward ->
                    _snackbarEvents.emit("Mission complete! +$reward FireCoins credited")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Unable to claim mission")
                }
        }
    }

    fun refreshMissions() {
        viewModelScope.launch {
            repository.refreshMissionSet()
                .onSuccess {
                    _snackbarEvents.emit("New FireBattle missions deployed!")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Complete active missions first")
                }
        }
    }

    fun unlockOrEquipSkin(skinId: String) {
        viewModelScope.launch {
            repository.unlockOrEquipSkin(skinId)
                .onSuccess { msg -> _snackbarEvents.emit(msg) }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Not enough FireCoins") }
        }
    }

    fun upgradeGear(gearType: GearType) {
        viewModelScope.launch {
            repository.upgradeGear(gearType)
                .onSuccess { level ->
                    _snackbarEvents.emit("${gearType.title} upgraded to Lv.$level!")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Upgrade unavailable")
                }
        }
    }

    fun gearUpgradeCost(currentLevel: Int): Int = repository.gearUpgradeCost(currentLevel)

    fun updateCallsign(name: String) {
        viewModelScope.launch {
            repository.updateCallsign(name)
                .onSuccess { _snackbarEvents.emit("Callsign updated") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Invalid callsign") }
        }
    }

    fun startArenaMatch(mode: ArenaMode, onAllowed: () -> Unit) {
        viewModelScope.launch {
            _activeMatchResult.value = null
            repository.startArenaMatch(mode)
                .onSuccess { onAllowed() }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Cannot start match") }
        }
    }

    fun completeArenaMatch(
        mode: ArenaMode,
        wavesCleared: Int,
        kills: Int,
        arenaCoinsCollected: Int,
        victory: Boolean,
        durationSeconds: Int
    ) {
        viewModelScope.launch {
            val totalEarned = repository.recordMatchOutcome(
                mode = mode,
                wavesCleared = wavesCleared,
                kills = kills,
                coinsCollected = arenaCoinsCollected,
                victory = victory,
                durationSeconds = durationSeconds
            )
            val waveBonus = (totalEarned - arenaCoinsCollected).coerceAtLeast(0)
            _activeMatchResult.value = MatchSummary(
                mode = mode,
                wavesCleared = wavesCleared,
                kills = kills,
                arenaCoins = arenaCoinsCollected,
                bonusCoins = waveBonus,
                totalCoinsEarned = totalEarned,
                victory = victory,
                durationSeconds = durationSeconds
            )
        }
    }

    fun clearMatchSummary() {
        _activeMatchResult.value = null
    }
}

data class MatchSummary(
    val mode: ArenaMode,
    val wavesCleared: Int,
    val kills: Int,
    val arenaCoins: Int,
    val bonusCoins: Int,
    val totalCoinsEarned: Int,
    val victory: Boolean,
    val durationSeconds: Int
)
