package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotificationEntity
import com.example.data.ArenaModeConfigEntity
import com.example.data.ArmoryItemEntity
import com.example.data.BattleMissionEntity
import com.example.data.CoinTransactionEntity
import com.example.data.EsportMatchEntity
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
    val modeConfigs: List<ArenaModeConfigEntity> = emptyList(),
    val esportMatches: List<EsportMatchEntity> = emptyList(),
    val notifications: List<AppNotificationEntity> = emptyList(),
    val skins: List<ArmoryItemEntity> = emptyList(),
    val missions: List<BattleMissionEntity> = emptyList(),
    val transactions: List<CoinTransactionEntity> = emptyList(),
    val matchRecords: List<MatchRecordEntity> = emptyList(),
    val selectedMode: ArenaMode = ArenaMode.SKIRMISH,
    val canClaimDaily: Boolean = true,
    val canOpenCoinChest: Boolean = true,
    val nextDailyReward: Int = 100
) {
    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }

    val upcomingCount: Int
        get() = esportMatches.count { it.status == "UPCOMING" }

    val ongoingCount: Int
        get() = esportMatches.count { it.status == "ONGOING" }

    val completedCount: Int
        get() = esportMatches.count { it.status == "COMPLETED" }

    fun configFor(mode: ArenaMode): ArenaModeConfigEntity =
        modeConfigs.firstOrNull { it.modeId == mode.id } ?: ArenaModeConfigEntity(
            modeId = mode.id,
            title = mode.title,
            entryFee = mode.entryFee,
            coinMultiplier = mode.coinMultiplier,
            totalWaves = mode.totalWaves
        )
}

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
        repository.modeConfigs,
        repository.esportMatches,
        repository.notifications,
        repository.armoryItems,
        repository.missions,
        repository.transactions,
        repository.matchRecords,
        _selectedMode
    ) { values ->
        val profile = values[0] as PlayerProfile
        @Suppress("UNCHECKED_CAST")
        val modeConfigs = values[1] as List<ArenaModeConfigEntity>
        @Suppress("UNCHECKED_CAST")
        val matches = values[2] as List<EsportMatchEntity>
        @Suppress("UNCHECKED_CAST")
        val notifications = values[3] as List<AppNotificationEntity>
        @Suppress("UNCHECKED_CAST")
        val skins = values[4] as List<ArmoryItemEntity>
        @Suppress("UNCHECKED_CAST")
        val missions = values[5] as List<BattleMissionEntity>
        @Suppress("UNCHECKED_CAST")
        val transactions = values[6] as List<CoinTransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val records = values[7] as List<MatchRecordEntity>
        val mode = values[8] as ArenaMode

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
            modeConfigs = modeConfigs,
            esportMatches = matches,
            notifications = notifications,
            skins = skins,
            missions = missions,
            transactions = transactions,
            matchRecords = records,
            selectedMode = mode,
            canClaimDaily = canClaim,
            canOpenCoinChest = profile.lastSpinEpochDay != today,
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
                    _snackbarEvents.emit("Claimed +$reward Coins daily bonus!")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Already claimed today")
                }
        }
    }

    fun claimLuckyCoinSpin() {
        viewModelScope.launch {
            repository.claimLuckyCoinSpin()
                .onSuccess { reward ->
                    _snackbarEvents.emit("Coin Chest opened! +$reward Coins")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Chest already opened today")
                }
        }
    }

    fun claimLowBalanceCoinRefill() {
        viewModelScope.launch {
            repository.claimLowBalanceCoinRefill()
                .onSuccess { reward ->
                    _snackbarEvents.emit("+$reward Free Coins added to wallet!")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Coin refill not needed yet")
                }
        }
    }

    fun claimReferralBonus(code: String) {
        viewModelScope.launch {
            repository.claimReferralBonus(code)
                .onSuccess { reward ->
                    _snackbarEvents.emit("Invite code redeemed! +$reward Coins")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Unable to redeem code")
                }
        }
    }

    fun joinEsportMatch(matchId: Long, onJoined: (EsportMatchEntity) -> Unit) {
        viewModelScope.launch {
            repository.joinEsportMatch(matchId)
                .onSuccess { match ->
                    _snackbarEvents.emit("Joined ${match.title}! Ready to deploy.")
                    onJoined(match)
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Could not join match")
                }
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            repository.claimMission(missionId)
                .onSuccess { reward ->
                    _snackbarEvents.emit("Mission complete! +$reward Coins credited")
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
                    _snackbarEvents.emit("New missions deployed!")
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
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Not enough Coins") }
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

    fun loginOrRegister(
        callsign: String,
        gmail: String,
        gameUid: String,
        password: String,
        isRegisterMode: Boolean,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.loginOrRegisterPlayer(callsign, gmail, gameUid, password, isRegisterMode)
                .onSuccess { msg -> _snackbarEvents.emit(msg) }
                .onFailure { err -> onError(err.message ?: "Login failed") }
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            repository.continueAsGuest()
        }
    }

    fun updatePlayerIdentity(callsign: String, gmail: String, gameUid: String) {
        viewModelScope.launch {
            repository.updatePlayerIdentity(callsign, gmail, gameUid)
                .onSuccess { _snackbarEvents.emit("Account & Game UID updated!") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Invalid account details") }
        }
    }

    fun logoutAccount() {
        viewModelScope.launch {
            repository.logoutAccount()
        }
    }

    fun toggleImportanceNotice(enabled: Boolean) {
        viewModelScope.launch {
            repository.setImportanceNoticeEnabled(enabled)
            _snackbarEvents.emit(if (enabled) "Importance Notice enabled" else "Importance Notice muted")
        }
    }

    fun startArenaMatch(mode: ArenaMode, waiveFee: Boolean = false, onAllowed: () -> Unit) {
        viewModelScope.launch {
            _activeMatchResult.value = null
            repository.startArenaMatch(mode, waiveFee)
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
            val totalWaves = uiState.value.configFor(mode).totalWaves
            val waveBonus = (totalEarned - arenaCoinsCollected).coerceAtLeast(0)
            _activeMatchResult.value = MatchSummary(
                mode = mode,
                totalWaves = totalWaves,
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

    // --- Admin Actions ---

    fun adminAdjustCoins(amount: Int, isGrant: Boolean, reason: String) {
        viewModelScope.launch {
            repository.adminAdjustCoins(amount, isGrant, reason)
                .onSuccess { newBal ->
                    val verb = if (isGrant) "Added" else "Deducted"
                    _snackbarEvents.emit("$verb $amount Coins • Balance: $newBal Coins")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Coin adjustment failed")
                }
        }
    }

    fun adminCreateEsportMatch(
        categoryId: String,
        title: String,
        mapName: String,
        entryFee: Int,
        prizePool: Int,
        status: String
    ) {
        viewModelScope.launch {
            repository.adminCreateEsportMatch(categoryId, title, mapName, entryFee, prizePool, status)
                .onSuccess { _snackbarEvents.emit("Match '$title' published!") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Could not create match") }
        }
    }

    fun adminDeleteEsportMatch(matchId: Long) {
        viewModelScope.launch {
            repository.adminDeleteEsportMatch(matchId)
            _snackbarEvents.emit("Match removed")
        }
    }

    fun adminUpdateModeConfig(modeId: String, entryFee: Int, multiplier: Float, waves: Int) {
        viewModelScope.launch {
            repository.adminUpdateModeConfig(modeId, entryFee, multiplier, waves)
                .onSuccess { _snackbarEvents.emit("Arena mode config saved!") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Failed to update mode") }
        }
    }

    fun adminCreateMission(title: String, targetCount: Int, rewardCoins: Int, missionType: String) {
        viewModelScope.launch {
            repository.adminCreateMission(title, targetCount, rewardCoins, missionType)
                .onSuccess { _snackbarEvents.emit("Custom mission added!") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Failed to add mission") }
        }
    }

    fun adminDeleteMission(missionId: String) {
        viewModelScope.launch {
            repository.adminDeleteMission(missionId)
            _snackbarEvents.emit("Mission removed")
        }
    }

    fun adminUpdatePin(newPin: String) {
        viewModelScope.launch {
            repository.adminUpdatePin(newPin)
                .onSuccess { _snackbarEvents.emit("Admin PIN updated") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Invalid PIN") }
        }
    }

    fun adminResetEconomy() {
        viewModelScope.launch {
            repository.adminResetEconomy()
            _snackbarEvents.emit("FireBattle economy reset to starter state")
        }
    }
}

data class MatchSummary(
    val mode: ArenaMode,
    val totalWaves: Int,
    val wavesCleared: Int,
    val kills: Int,
    val arenaCoins: Int,
    val bonusCoins: Int,
    val totalCoinsEarned: Int,
    val victory: Boolean,
    val durationSeconds: Int
)
