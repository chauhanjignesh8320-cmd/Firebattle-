package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotificationEntity
import com.example.data.ArenaModeConfigEntity
import com.example.data.ArmoryItemEntity
import com.example.data.CloudFireBattleRepository
import com.example.data.CoinTransactionEntity
import com.example.data.EsportMatchEntity
import com.example.data.LeaderboardEntry
import com.example.data.MatchRecordEntity
import com.example.data.PlayerProfile
import com.example.data.ReferralRewardEntity
import com.example.data.UpiRedeemRequestEntity
import com.example.model.ArenaMode
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FireBattleUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isAdmin: Boolean = false,
    val profile: PlayerProfile = PlayerProfile(),
    val modeConfigs: List<ArenaModeConfigEntity> = CloudFireBattleRepository.DEFAULT_MODE_CONFIGS,
    val esportMatches: List<EsportMatchEntity> = emptyList(),
    val joinedMatchIds: Set<String> = emptySet(),
    val notifications: List<AppNotificationEntity> = emptyList(),
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val allPlayersForAdmin: List<PlayerProfile> = emptyList(),
    val skins: List<ArmoryItemEntity> = CloudFireBattleRepository.DEFAULT_SKINS,
    val transactions: List<CoinTransactionEntity> = emptyList(),
    val matchRecords: List<MatchRecordEntity> = emptyList(),
    val referralRewards: List<ReferralRewardEntity> = emptyList(),
    val upiRedeems: List<UpiRedeemRequestEntity> = emptyList(),
    val adminUpiRedeems: List<UpiRedeemRequestEntity> = emptyList(),
    val selectedMode: ArenaMode = ArenaMode.SKIRMISH
) {
    val referralLink: String
        get() = CloudFireBattleRepository.buildReferralLink(profile.referralCode)

    val totalReferralsCount: Int
        get() = referralRewards.size

    val referralCoinsEarned: Int
        get() = referralRewards.sumOf { it.rewardCoins }

    val unreadNotificationsCount: Int
        get() = notifications.count { it.createdAtMillis() > profile.lastNotificationsReadAtMs }

    val upcomingCount: Int
        get() = esportMatches.count { it.status == "UPCOMING" }

    val ongoingCount: Int
        get() = esportMatches.count { it.status == "ONGOING" }

    val completedCount: Int
        get() = esportMatches.count { it.status == "COMPLETED" }

    fun isMatchJoined(matchId: String): Boolean = matchId in joinedMatchIds

    fun configFor(mode: ArenaMode): ArenaModeConfigEntity =
        modeConfigs.firstOrNull { it.modeId == mode.id } ?: ArenaModeConfigEntity(
            modeId = mode.id,
            title = mode.title,
            entryFee = mode.entryFee,
            coinMultiplier = mode.coinMultiplier,
            totalWaves = mode.totalWaves
        )
}

@OptIn(ExperimentalCoroutinesApi::class)
class FireBattleViewModel(
    private val repository: CloudFireBattleRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedMode = MutableStateFlow(ArenaMode.SKIRMISH)
    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val _activeMatchResult = MutableStateFlow<MatchSummary?>(null)
    val activeMatchResult: StateFlow<MatchSummary?> = _activeMatchResult.asStateFlow()

    private val isBootstrappedAdminFlow = MutableStateFlow(repository.isBootstrappedAdmin())
    private val isAdminFlow: Flow<Boolean> = combine(
        repository.observeIsAdminDoc(currentUserId),
        isBootstrappedAdminFlow
    ) { hasDoc, bootstrapped -> hasDoc || bootstrapped }
        .distinctUntilChanged()

    private val adminPlayersFlow: Flow<List<PlayerProfile>> = isAdminFlow.flatMapLatest { admin ->
        if (admin) repository.observeAllPlayersForAdmin(currentUserId)
        else flowOf(emptyList())
    }

    private val adminUpiRedeemsFlow: Flow<List<UpiRedeemRequestEntity>> = isAdminFlow.flatMapLatest { admin ->
        if (admin) repository.observeAllUpiRedeemsForAdmin(currentUserId)
        else flowOf(emptyList())
    }

    private val corePlayerFlow = combine(
        repository.observeProfile(currentUserId),
        repository.observeTransactions(currentUserId),
        repository.observeMatchRecords(currentUserId),
        repository.observeJoinedMatchIds(currentUserId),
        isAdminFlow
    ) { profile, txs, records, joinedIds, isAdmin ->
        CorePlayerBundle(profile, txs, records, joinedIds, isAdmin)
    }

    private val sharedArenaFlow = combine(
        repository.observeEsportMatches(currentUserId),
        repository.observeNotifications(currentUserId),
        repository.observeLeaderboard(currentUserId),
        adminPlayersFlow,
        _selectedMode
    ) { matches, notifications, leaderboard, adminPlayers, mode ->
        SharedArenaBundle(matches, notifications, leaderboard, adminPlayers, mode)
    }

    private val rewardsAndRedeemsFlow = combine(
        repository.observeReferralRewards(currentUserId),
        repository.observeMyUpiRedeems(currentUserId),
        adminUpiRedeemsFlow
    ) { referralRewards, myRedeems, adminRedeems ->
        Triple(referralRewards, myRedeems, adminRedeems)
    }

    val uiState: StateFlow<FireBattleUiState> = combine(
        corePlayerFlow,
        sharedArenaFlow,
        rewardsAndRedeemsFlow
    ) { core, shared, rewardsTriple ->
        FireBattleUiState(
            isLoading = core.profile == null,
            errorMessage = null,
            isAdmin = core.isAdmin,
            profile = core.profile ?: PlayerProfile(userId = currentUserId),
            modeConfigs = CloudFireBattleRepository.DEFAULT_MODE_CONFIGS,
            esportMatches = shared.matches,
            joinedMatchIds = core.joinedIds,
            notifications = shared.notifications,
            leaderboard = shared.leaderboard,
            allPlayersForAdmin = shared.adminPlayers,
            skins = CloudFireBattleRepository.DEFAULT_SKINS,
            transactions = core.transactions,
            matchRecords = core.records,
            referralRewards = rewardsTriple.first,
            upiRedeems = rewardsTriple.second,
            adminUpiRedeems = rewardsTriple.third,
            selectedMode = shared.mode
        )
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing FireBattle cloud state", rootError)
        emit(
            FireBattleUiState(
                isLoading = false,
                errorMessage = rootError.message ?: "Unable to sync cloud data"
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FireBattleUiState(isLoading = true)
    )

    private val claimedInSessionIds = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            repository.ensureUserProfileInitialized()
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Could not initialize profile")
                }
        }
        viewModelScope.launch {
            uiState.collect { state ->
                if (!state.isLoading && state.profile.userId == currentUserId) {
                    val pending = state.referralRewards.filter {
                        !it.claimedByReferrer && it.referredUid !in claimedInSessionIds
                    }
                    if (pending.isNotEmpty()) {
                        pending.forEach { claimedInSessionIds.add(it.referredUid) }
                        repository.claimPendingReferralRewards(pending)
                            .onSuccess { gained ->
                                if (gained > 0) {
                                    _snackbarEvents.emit("Referral Reward! +$gained Coins credited to your wallet")
                                }
                            }
                            .onFailure { err ->
                                pending.forEach { claimedInSessionIds.remove(it.referredUid) }
                                Log.w(TAG, "Auto-claim referral rewards deferred: ${err.message}")
                            }
                    }
                }
            }
        }
    }

    fun selectMode(mode: ArenaMode) {
        _selectedMode.value = mode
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

    fun submitUpiRedeem(upiId: String, amountInr: Int) {
        viewModelScope.launch {
            repository.submitUpiRedeem(upiId, amountInr)
                .onSuccess { inr ->
                    val coins = CloudFireBattleRepository.coinsForRupees(inr)
                    _snackbarEvents.emit("UPI Redeem submitted! ₹$inr ($coins Coins)")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "UPI redeem failed")
                }
        }
    }

    fun joinEsportMatch(matchId: String, onJoined: (EsportMatchEntity) -> Unit) {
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

    fun updatePlayerIdentity(callsign: String, gmail: String, gameUid: String) {
        viewModelScope.launch {
            repository.updatePlayerIdentity(callsign, gmail, gameUid)
                .onSuccess { _snackbarEvents.emit("Account & Game UID updated!") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Invalid account details") }
        }
    }

    fun toggleImportanceNotice(enabled: Boolean) {
        viewModelScope.launch {
            repository.setImportanceNoticeEnabled(enabled)
                .onSuccess {
                    _snackbarEvents.emit(if (enabled) "Importance Notice enabled" else "Importance Notice muted")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Failed to update preference")
                }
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
            repository.recordMatchOutcome(
                mode = mode,
                wavesCleared = wavesCleared,
                kills = kills,
                coinsCollected = arenaCoinsCollected,
                victory = victory,
                durationSeconds = durationSeconds
            ).onSuccess { totalEarned ->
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
            }.onFailure { err ->
                _snackbarEvents.emit(err.message ?: "Could not save match reward")
            }
        }
    }

    fun clearMatchSummary() {
        _activeMatchResult.value = null
    }

    // --- Admin Actions ---

    fun adminAdjustPlayerCoins(targetUserId: String, amount: Int, isGrant: Boolean, reason: String) {
        viewModelScope.launch {
            repository.adminAdjustPlayerCoins(targetUserId, amount, isGrant, reason)
                .onSuccess { newBal ->
                    val verb = if (isGrant) "Added" else "Deducted"
                    _snackbarEvents.emit("$verb $amount Coins • New Balance: $newBal Coins")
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
        status: String,
        perKillCoins: Int = 15,
        maxPlayers: Int = 20
    ) {
        viewModelScope.launch {
            repository.adminCreateEsportMatch(
                categoryId = categoryId,
                title = title,
                mapName = mapName,
                entryFee = entryFee,
                prizePool = prizePool,
                status = status,
                perKillCoins = perKillCoins,
                maxPlayers = maxPlayers
            )
                .onSuccess { _snackbarEvents.emit("Match '$title' published to all players!") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Could not create match") }
        }
    }

    fun adminUpdateMatchStatus(matchId: String, status: String) {
        viewModelScope.launch {
            repository.adminUpdateMatchStatus(matchId, status)
                .onSuccess { _snackbarEvents.emit("Match updated to $status") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Update failed") }
        }
    }

    fun adminDeleteEsportMatch(matchId: String) {
        viewModelScope.launch {
            repository.adminDeleteEsportMatch(matchId)
                .onSuccess { _snackbarEvents.emit("Match removed") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Failed to remove match") }
        }
    }

    fun adminPublishAnnouncement(title: String, message: String) {
        viewModelScope.launch {
            repository.adminPublishAnnouncement(title, message)
                .onSuccess { _snackbarEvents.emit("Announcement sent to all players!") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Failed to send announcement") }
        }
    }

    fun adminProcessUpiRedeem(redeemId: String, approvePaid: Boolean, note: String = "") {
        viewModelScope.launch {
            repository.adminProcessUpiRedeem(redeemId, approvePaid, note)
                .onSuccess {
                    _snackbarEvents.emit(
                        if (approvePaid) "UPI Redeem marked PAID!" else "UPI Redeem rejected & Coins refunded!"
                    )
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Failed to update UPI redeem")
                }
        }
    }

    private data class CorePlayerBundle(
        val profile: PlayerProfile?,
        val transactions: List<CoinTransactionEntity>,
        val records: List<MatchRecordEntity>,
        val joinedIds: Set<String>,
        val isAdmin: Boolean
    )

    private data class SharedArenaBundle(
        val matches: List<EsportMatchEntity>,
        val notifications: List<AppNotificationEntity>,
        val leaderboard: List<LeaderboardEntry>,
        val adminPlayers: List<PlayerProfile>,
        val mode: ArenaMode
    )

    private companion object {
        const val TAG = "FireBattleVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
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
