package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotificationEntity
import com.example.data.BankAccountEntity
import com.example.data.AdConfigEntity
import com.example.data.CoinPayRepository
import com.example.data.CoinTransactionEntity
import com.example.data.CoinTransferEntity
import com.example.data.CoinTransferResult
import com.example.data.GameConfigEntity
import com.example.data.PayHandleEntity
import com.example.data.ReferralRewardEntity
import com.example.data.ShopPaymentEntity
import com.example.data.ShopPaymentRecordResult
import com.example.data.UpiRedeemRequestEntity
import com.example.data.UserProfile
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
import java.util.concurrent.TimeUnit

data class CoinPayUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isAdmin: Boolean = false,
    val profile: UserProfile = UserProfile(),
    val payHandles: List<PayHandleEntity> = emptyList(),
    val transfers: List<CoinTransferEntity> = emptyList(),
    val transactions: List<CoinTransactionEntity> = emptyList(),
    val referralRewards: List<ReferralRewardEntity> = emptyList(),
    val upiRedeems: List<UpiRedeemRequestEntity> = emptyList(),
    val shopPayments: List<ShopPaymentEntity> = emptyList(),
    val bankAccount: BankAccountEntity? = null,
    val notifications: List<AppNotificationEntity> = emptyList(),
    val allUsersForAdmin: List<UserProfile> = emptyList(),
    val adminUpiRedeems: List<UpiRedeemRequestEntity> = emptyList(),
    val adminTransfers: List<CoinTransferEntity> = emptyList(),
    val adminShopPayments: List<ShopPaymentEntity> = emptyList(),
    val adminBankAccounts: Map<String, BankAccountEntity> = emptyMap(),
    val gameConfig: GameConfigEntity = GameConfigEntity(),
    val adConfig: AdConfigEntity = AdConfigEntity()
) {
    val hasBankAccount: Boolean
        get() = bankAccount != null && bankAccount.accountNumber.isNotBlank()
    val referralLink: String
        get() = CoinPayRepository.buildReferralLink(profile.referralCode)

    val payLink: String
        get() = CoinPayRepository.buildPayLink(profile.payHandle)

    val totalReferralsCount: Int
        get() = referralRewards.size

    val referralCoinsEarned: Int
        get() = referralRewards.sumOf { it.rewardCoins }

    val unreadNotificationsCount: Int
        get() = notifications.count { it.createdAtMillis() > profile.lastNotificationsReadAtMs }

    val canClaimDailyBonus: Boolean
        get() = profile.lastCheckInEpochDay != TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())

    val otherPayHandles: List<PayHandleEntity>
        get() = payHandles.filter { it.ownerUid != profile.userId }
}

@OptIn(ExperimentalCoroutinesApi::class)
class CoinPayViewModel(
    private val repository: CoinPayRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val _lastTransferSuccess = MutableStateFlow<CoinTransferResult?>(null)
    val lastTransferSuccess: StateFlow<CoinTransferResult?> = _lastTransferSuccess.asStateFlow()

    private val _isSendingCoins = MutableStateFlow(false)
    val isSendingCoins: StateFlow<Boolean> = _isSendingCoins.asStateFlow()

    private val _lastShopPaymentResult = MutableStateFlow<ShopPaymentRecordResult?>(null)
    val lastShopPaymentResult: StateFlow<ShopPaymentRecordResult?> = _lastShopPaymentResult.asStateFlow()

    private val isBootstrappedAdminFlow = MutableStateFlow(repository.isBootstrappedAdmin())
    private val isAdminFlow: Flow<Boolean> = combine(
        repository.observeIsAdminDoc(currentUserId),
        isBootstrappedAdminFlow
    ) { hasDoc, bootstrapped -> hasDoc || bootstrapped }.distinctUntilChanged()

    private val adminUsersFlow: Flow<List<UserProfile>> = isAdminFlow.flatMapLatest { admin ->
        if (admin) repository.observeAllUsersForAdmin(currentUserId) else flowOf(emptyList())
    }
    private val adminRedeemsFlow: Flow<List<UpiRedeemRequestEntity>> = isAdminFlow.flatMapLatest { admin ->
        if (admin) repository.observeAllUpiRedeemsForAdmin(currentUserId) else flowOf(emptyList())
    }
    private val adminTransfersFlow: Flow<List<CoinTransferEntity>> = isAdminFlow.flatMapLatest { admin ->
        if (admin) repository.observeAllTransfersForAdmin(currentUserId) else flowOf(emptyList())
    }
    private val adminShopPaymentsFlow: Flow<List<ShopPaymentEntity>> = isAdminFlow.flatMapLatest { admin ->
        if (admin) repository.observeAllShopPaymentsForAdmin(currentUserId) else flowOf(emptyList())
    }
    private val adminBankAccountsFlow: Flow<List<BankAccountEntity>> = isAdminFlow.flatMapLatest { admin ->
        if (admin) repository.observeAllBankAccountsForAdmin(currentUserId) else flowOf(emptyList())
    }

    private val userDataFlow = combine(
        repository.observeProfile(currentUserId),
        repository.observeTransactions(currentUserId),
        repository.observeReferralRewards(currentUserId),
        repository.observeMyUpiRedeems(currentUserId),
        isAdminFlow
    ) { profile, txs, refs, redeems, isAdmin ->
        UserDataBundle(profile, txs, refs, redeems, isAdmin)
    }

    private val networkDataFlow = combine(
        repository.observePayHandles(currentUserId),
        repository.observeMyTransfers(currentUserId),
        repository.observeNotifications(currentUserId),
        repository.observeMyShopPayments(currentUserId),
        repository.observeMyBankAccount(currentUserId)
    ) { handles, transfers, notifs, shopPayments, bank ->
        NetworkDataBundle(handles, transfers, notifs, shopPayments, bank)
    }

    private val adminDataFlow = combine(
        adminUsersFlow,
        adminRedeemsFlow,
        adminTransfersFlow,
        adminShopPaymentsFlow,
        adminBankAccountsFlow
    ) { users, redeems, transfers, shopPayments, banks ->
        AdminDataBundle(users, redeems, transfers, shopPayments, banks.associateBy { it.userId })
    }

    val uiState: StateFlow<CoinPayUiState> = combine(
        userDataFlow,
        networkDataFlow,
        adminDataFlow,
        repository.observeGameConfig(currentUserId),
        repository.observeAdConfig(currentUserId)
    ) { user, net, admin, gameConfig, adConfig ->
        CoinPayUiState(
            isLoading = user.profile == null,
            errorMessage = null,
            isAdmin = user.isAdmin,
            profile = user.profile ?: UserProfile(userId = currentUserId),
            payHandles = net.handles,
            transfers = net.transfers,
            transactions = user.transactions,
            referralRewards = user.referrals,
            upiRedeems = user.upiRedeems,
            shopPayments = net.shopPayments,
            bankAccount = net.bankAccount,
            notifications = net.notifications,
            allUsersForAdmin = admin.users,
            adminUpiRedeems = admin.redeems,
            adminTransfers = admin.transfers,
            adminShopPayments = admin.shopPayments,
            adminBankAccounts = admin.bankAccounts,
            gameConfig = gameConfig,
            adConfig = adConfig
        )
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w(TAG, "Error observing CoinPay cloud state", firestoreError ?: error)
        emit(
            CoinPayUiState(
                isLoading = false,
                errorMessage = (firestoreError ?: error).message ?: "Unable to sync wallet data"
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = CoinPayUiState(isLoading = true)
    )

    private val claimedReferralIds = mutableSetOf<String>()
    private val claimedTransferIds = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            repository.ensureUserProfileInitialized()
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Could not initialize CoinPay account")
                }
        }
        viewModelScope.launch {
            uiState.collect { state ->
                if (!state.isLoading && state.profile.userId == currentUserId) {
                    val pendingRefs = state.referralRewards.filter {
                        !it.claimedByReferrer && it.referredUid !in claimedReferralIds
                    }
                    if (pendingRefs.isNotEmpty()) {
                        pendingRefs.forEach { claimedReferralIds.add(it.referredUid) }
                        repository.claimPendingReferralRewards(pendingRefs)
                            .onSuccess { gained ->
                                if (gained > 0) {
                                    _snackbarEvents.emit("Referral Bonus! +$gained Coins credited!")
                                }
                            }
                            .onFailure {
                                pendingRefs.forEach { claimedReferralIds.remove(it.referredUid) }
                            }
                    }

                    val pendingIncoming = state.transfers.filter {
                        it.receiverUid == currentUserId &&
                            !it.claimedByReceiver &&
                            it.id.isNotBlank() &&
                            it.id !in claimedTransferIds
                    }
                    if (pendingIncoming.isNotEmpty()) {
                        pendingIncoming.forEach { claimedTransferIds.add(it.id) }
                        repository.claimPendingIncomingTransfers(pendingIncoming)
                            .onSuccess { gained ->
                                if (gained > 0) {
                                    _snackbarEvents.emit("Received +$gained Coins in your CoinPay Wallet!")
                                }
                            }
                            .onFailure {
                                pendingIncoming.forEach { claimedTransferIds.remove(it.id) }
                            }
                    }
                }
            }
        }
    }

    fun sendCoins(receiverInput: String, amount: Int, note: String) {
        if (_isSendingCoins.value) return
        viewModelScope.launch {
            _isSendingCoins.value = true
            repository.sendCoins(receiverInput, amount, note)
                .onSuccess { result ->
                    _lastTransferSuccess.value = result
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Transfer failed")
                }
            _isSendingCoins.value = false
        }
    }

    fun clearLastTransferSuccess() {
        _lastTransferSuccess.value = null
    }

    fun saveBankAccount(
        accountHolderName: String,
        bankName: String,
        accountNumber: String,
        ifscCode: String,
        upiId: String,
        phoneNumber: String = "",
        onSaved: () -> Unit = {}
    ) {
        if (_isSendingCoins.value) return
        viewModelScope.launch {
            _isSendingCoins.value = true
            repository.saveBankAccount(
                accountHolderName = accountHolderName,
                bankName = bankName,
                accountNumber = accountNumber,
                ifscCode = ifscCode,
                upiId = upiId,
                phoneNumber = phoneNumber
            )
                .onSuccess {
                    _snackbarEvents.emit("Account & Bank registered! Your Primary QR is ready.")
                    onSaved()
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Could not save Bank Account")
                }
            _isSendingCoins.value = false
        }
    }

    fun recordShopPayment(
        shopName: String,
        shopUpiId: String,
        amountInr: Int,
        txnRef: String,
        upiVerifiedSuccess: Boolean,
        utrRef: String,
        requestType: String = "SHOP_PAYMENT",
        targetInfo: String = ""
    ) {
        if (_isSendingCoins.value) return
        viewModelScope.launch {
            _isSendingCoins.value = true
            repository.recordShopPayment(
                shopName = shopName,
                shopUpiId = shopUpiId,
                amountInr = amountInr,
                txnRef = txnRef,
                upiVerifiedSuccess = upiVerifiedSuccess,
                utrRef = utrRef,
                requestType = requestType,
                targetInfo = targetInfo
            )
                .onSuccess { result ->
                    _lastShopPaymentResult.value = result
                    if (result.creditedInstantly) {
                        _snackbarEvents.emit("+${result.rewardCoins} Coins added to your wallet!")
                    } else {
                        _snackbarEvents.emit("Sent to Admin! Coins will be added once verified.")
                    }
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Could not submit request")
                }
            _isSendingCoins.value = false
        }
    }

    fun clearLastShopPaymentResult() {
        _lastShopPaymentResult.value = null
    }

    fun claimDailyBonus() {
        viewModelScope.launch {
            repository.claimDailyCheckInReward()
                .onSuccess { bonus ->
                    _snackbarEvents.emit("Daily Bonus claimed! +$bonus Free Chips")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Could not claim daily bonus")
                }
        }
    }

    fun claimFreeChipRefill() {
        viewModelScope.launch {
            repository.claimFreeChipRefill()
                .onSuccess { grant ->
                    _snackbarEvents.emit("+$grant Free Chips added to your stack!")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Could not add free chips")
                }
        }
    }

    fun claimRewardedAdBonus() {
        viewModelScope.launch {
            repository.claimRewardedAdBonus()
                .onSuccess { grant ->
                    _snackbarEvents.emit("Ad Reward! +$grant Free Chips added!")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Could not add ad reward chips")
                }
        }
    }

    fun showAdMessage(message: String) {
        viewModelScope.launch {
            _snackbarEvents.emit(message)
        }
    }

    fun recordTeenPattiResult(netDelta: Int, summaryTitle: String) {
        if (netDelta == 0) return
        viewModelScope.launch {
            repository.recordTeenPattiResult(netDelta, summaryTitle)
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Could not sync chip balance")
                }
        }
    }

    fun claimReferralBonus(input: String) {
        viewModelScope.launch {
            repository.claimReferralBonus(input)
                .onSuccess { reward ->
                    _snackbarEvents.emit("Referral redeemed! +$reward Coins added")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "Unable to redeem referral")
                }
        }
    }

    fun submitUpiRedeem(upiId: String, amountInr: Int) {
        viewModelScope.launch {
            repository.submitUpiRedeem(upiId, amountInr)
                .onSuccess { inr ->
                    _snackbarEvents.emit("UPI Redeem submitted for ₹$inr!")
                }
                .onFailure { err ->
                    _snackbarEvents.emit(err.message ?: "UPI redeem failed")
                }
        }
    }

    fun updateProfileName(newName: String) {
        viewModelScope.launch {
            repository.updateProfileName(newName)
                .onSuccess { _snackbarEvents.emit("Profile updated!") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Update failed") }
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            repository.setImportanceNoticeEnabled(enabled)
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    // --- Admin Actions ---

    fun adminAdjustUserCoins(targetUserId: String, amount: Int, isGrant: Boolean, reason: String) {
        viewModelScope.launch {
            repository.adminAdjustUserCoins(targetUserId, amount, isGrant, reason)
                .onSuccess { newBal ->
                    val verb = if (isGrant) "Added" else "Deducted"
                    _snackbarEvents.emit("$verb $amount Coins • Balance: $newBal")
                }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Failed to adjust Coins") }
        }
    }

    fun adminProcessUpiRedeem(redeemId: String, approvePaid: Boolean, note: String = "") {
        viewModelScope.launch {
            repository.adminProcessUpiRedeem(redeemId, approvePaid, note)
                .onSuccess {
                    _snackbarEvents.emit(if (approvePaid) "Marked PAID!" else "Rejected & Coins refunded!")
                }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Update failed") }
        }
    }

    fun adminProcessShopPayment(
        paymentId: String,
        approveCredit: Boolean,
        customRewardCoins: Int? = null,
        note: String = ""
    ) {
        viewModelScope.launch {
            repository.adminProcessShopPayment(paymentId, approveCredit, customRewardCoins, note)
                .onSuccess {
                    _snackbarEvents.emit(
                        if (approveCredit) "Approved & Coins given to user!" else "Request rejected!"
                    )
                }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Update failed") }
        }
    }

    fun adminPublishAnnouncement(title: String, message: String) {
        viewModelScope.launch {
            repository.adminPublishAnnouncement(title, message)
                .onSuccess { _snackbarEvents.emit("Announcement broadcast!") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Broadcast failed") }
        }
    }

    fun adminUpdateGameConfig(config: GameConfigEntity) {
        viewModelScope.launch {
            repository.adminUpdateGameConfig(config)
                .onSuccess { _snackbarEvents.emit("Live game settings saved!") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Failed to save game settings") }
        }
    }

    fun adminUpdateAdConfig(config: AdConfigEntity) {
        viewModelScope.launch {
            repository.adminUpdateAdConfig(config)
                .onSuccess { _snackbarEvents.emit("Live AdMob settings saved!") }
                .onFailure { err -> _snackbarEvents.emit(err.message ?: "Failed to save AdMob settings") }
        }
    }

    private data class UserDataBundle(
        val profile: UserProfile?,
        val transactions: List<CoinTransactionEntity>,
        val referrals: List<ReferralRewardEntity>,
        val upiRedeems: List<UpiRedeemRequestEntity>,
        val isAdmin: Boolean
    )

    private data class NetworkDataBundle(
        val handles: List<PayHandleEntity>,
        val transfers: List<CoinTransferEntity>,
        val notifications: List<AppNotificationEntity>,
        val shopPayments: List<ShopPaymentEntity>,
        val bankAccount: BankAccountEntity?
    )

    private data class AdminDataBundle(
        val users: List<UserProfile>,
        val redeems: List<UpiRedeemRequestEntity>,
        val transfers: List<CoinTransferEntity>,
        val shopPayments: List<ShopPaymentEntity>,
        val bankAccounts: Map<String, BankAccountEntity>
    )

    private companion object {
        const val TAG = "CoinPayVM"
    }
}
