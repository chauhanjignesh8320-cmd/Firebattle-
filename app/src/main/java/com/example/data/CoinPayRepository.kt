package com.example.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

class CoinPayRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    fun isBootstrappedAdmin(user: FirebaseUser? = auth.currentUser): Boolean =
        user != null &&
            user.isEmailVerified &&
            user.email?.equals(ADMIN_EMAIL, ignoreCase = true) == true

    private fun unwrapAndLogError(error: Throwable, op: OperationType, path: String, expectedUid: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    fun observeIsAdminDoc(userId: String): Flow<Boolean> {
        if (userId.isBlank()) return flowOf(false)
        val path = "admins/$userId"
        return db.collection("admins").document(userId)
            .snapshots()
            .map { it.exists() }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    emit(false)
                } else {
                    unwrapAndLogError(error, OperationType.GET, path, userId)
                }
            }
    }

    fun observeGameConfig(userId: String): Flow<GameConfigEntity> {
        if (userId.isBlank()) return flowOf(GameConfigEntity())
        val path = "app_config/games"
        return db.collection("app_config").document("games")
            .snapshots()
            .map { snap ->
                if (!snap.exists()) GameConfigEntity()
                else snap.toObject(GameConfigEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: GameConfigEntity()
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(GameConfigEntity())
            }
    }

    suspend fun adminUpdateGameConfig(config: GameConfigEntity): Result<Unit> {
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "maintenanceMode" to config.maintenanceMode,
                "disabledGames" to config.disabledGames.distinct().take(30),
                "tickerMessage" to config.tickerMessage.trim().take(160),
                "starterChips" to config.starterChips.coerceIn(100, 5000),
                "refillChips" to config.refillChips.coerceIn(100, 2000),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("games").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "app_config/games")
            Result.failure(e)
        }
    }

    fun observeAdConfig(userId: String): Flow<AdConfigEntity> {
        if (userId.isBlank()) return flowOf(AdConfigEntity())
        return db.collection("app_config").document("ads")
            .snapshots()
            .map { snap ->
                if (!snap.exists()) AdConfigEntity()
                else snap.toObject(AdConfigEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AdConfigEntity()
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(AdConfigEntity())
            }
    }

    suspend fun adminUpdateAdConfig(config: AdConfigEntity): Result<Unit> {
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "adsEnabled" to config.adsEnabled,
                "bannerEnabled" to config.bannerEnabled,
                "interstitialEnabled" to config.interstitialEnabled,
                "rewardedEnabled" to config.rewardedEnabled,
                "bannerAdUnitId" to config.bannerAdUnitId.trim().take(100),
                "interstitialAdUnitId" to config.interstitialAdUnitId.trim().take(100),
                "rewardedAdUnitId" to config.rewardedAdUnitId.trim().take(100),
                "rewardChipsPerAd" to config.rewardChipsPerAd.coerceIn(50, 2000),
                "interstitialEveryRounds" to config.interstitialEveryRounds.coerceIn(1, 20),
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("ads").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "app_config/ads")
            Result.failure(e)
        }
    }

    suspend fun claimRewardedAdBonus(): Result<Int> {
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            val cfgSnap = runCatching { db.collection("app_config").document("ads").get().await() }.getOrNull()
            val cfg = cfgSnap?.toObject(AdConfigEntity::class.java) ?: AdConfigEntity()
            val grant = cfg.rewardChipsPerAd.coerceIn(50, 2000)

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to (profile.coins + grant).coerceAtMost(10_000_000),
                    "totalCoinsEarned" to (profile.totalCoinsEarned + grant).coerceAtMost(10_000_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("transactions").document(),
                mapOf(
                    "userId" to uid,
                    "title" to "Video Ad Reward Bonus",
                    "amount" to grant,
                    "earn" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(grant)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }

    fun observeProfile(userId: String): Flow<UserProfile?> {
        if (userId.isBlank()) return flowOf(null)
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error -> unwrapAndLogError(error, OperationType.GET, path, userId) }
    }

    fun observePayHandles(userId: String): Flow<List<PayHandleEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "pay_handles"
        return db.collection("pay_handles")
            .whereEqualTo("visible", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(PayHandleEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.displayName.lowercase() }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, path, userId) }
    }

    fun observeMyTransfers(userId: String): Flow<List<CoinTransferEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val sentFlow = db.collection("coin_transfers")
            .whereEqualTo("senderUid", userId)
            .snapshots()
            .map { it.toObjects(CoinTransferEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, "coin_transfers", userId) }

        val receivedFlow = db.collection("coin_transfers")
            .whereEqualTo("receiverUid", userId)
            .snapshots()
            .map { it.toObjects(CoinTransferEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, "coin_transfers", userId) }

        return combine(sentFlow, receivedFlow) { sent, received ->
            (sent + received)
                .distinctBy { it.id }
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
    }

    fun observeAllTransfersForAdmin(userId: String): Flow<List<CoinTransferEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return db.collection("coin_transfers")
            .snapshots()
            .map { snap ->
                snap.toObjects(CoinTransferEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, "coin_transfers", userId) }
    }

    fun observeTransactions(userId: String): Flow<List<CoinTransactionEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/transactions"
        return db.collection("users").document(userId).collection("transactions")
            .snapshots()
            .map { snap ->
                snap.toObjects(CoinTransactionEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, path, userId) }
    }

    fun observeReferralRewards(userId: String): Flow<List<ReferralRewardEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/referral_rewards"
        return db.collection("users").document(userId).collection("referral_rewards")
            .snapshots()
            .map { snap ->
                snap.toObjects(ReferralRewardEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, path, userId) }
    }

    fun observeMyUpiRedeems(userId: String): Flow<List<UpiRedeemRequestEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return db.collection("upi_redeems")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(UpiRedeemRequestEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, "upi_redeems", userId) }
    }

    fun observeAllUpiRedeemsForAdmin(userId: String): Flow<List<UpiRedeemRequestEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return db.collection("upi_redeems")
            .snapshots()
            .map { snap ->
                snap.toObjects(UpiRedeemRequestEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(
                        compareBy<UpiRedeemRequestEntity> { if (it.status == "PENDING") 0 else 1 }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, "upi_redeems", userId) }
    }

    fun observeMyShopPayments(userId: String): Flow<List<ShopPaymentEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return db.collection("shop_payments")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(ShopPaymentEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, "shop_payments", userId) }
    }

    fun observeAllShopPaymentsForAdmin(userId: String): Flow<List<ShopPaymentEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return db.collection("shop_payments")
            .snapshots()
            .map { snap ->
                snap.toObjects(ShopPaymentEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(
                        compareBy<ShopPaymentEntity> { if (it.status == "PENDING") 0 else 1 }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, "shop_payments", userId) }
    }

    fun observeMyBankAccount(userId: String): Flow<BankAccountEntity?> {
        if (userId.isBlank()) return flowOf(null)
        val path = "bank_accounts/$userId"
        return db.collection("bank_accounts").document(userId)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(BankAccountEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error -> unwrapAndLogError(error, OperationType.GET, path, userId) }
    }

    fun observeAllBankAccountsForAdmin(userId: String): Flow<List<BankAccountEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return db.collection("bank_accounts")
            .snapshots()
            .map { snap ->
                snap.toObjects(BankAccountEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, "bank_accounts", userId) }
    }

    fun observeNotifications(userId: String): Flow<List<AppNotificationEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return db.collection("notifications")
            .whereEqualTo("visible", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(AppNotificationEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, "notifications", userId) }
    }

    fun observeAllUsersForAdmin(userId: String): Flow<List<UserProfile>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return db.collection("users")
            .snapshots()
            .map { snap ->
                snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.coins }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, "users", userId) }
    }

    suspend fun ensureUserProfileInitialized(): Result<Unit> {
        val currentUser = auth.currentUser ?: return Result.failure(IllegalStateException("Not authenticated"))
        val uid = currentUser.uid
        val userRef = db.collection("users").document(uid)
        return try {
            val existing = userRef.get().await()
            val gmail = (currentUser.email ?: "").trim().lowercase()
            val phoneLast4 = currentUser.phoneNumber.orEmpty().filter { it.isDigit() }.takeLast(4)
            val rawName = when {
                !currentUser.displayName.isNullOrBlank() -> currentUser.displayName.orEmpty().trim()
                gmail.isNotBlank() -> gmail.substringBefore('@').trim()
                phoneLast4.length == 4 -> "User $phoneLast4"
                else -> "CoinUser"
            }
            val safeName = rawName.take(24).let { if (it.length >= 2) it else "CoinUser" }
            val defaultHandle = buildDefaultHandleSlug(safeName, uid)
            val suffix = uid.takeLast(6).uppercase().padStart(6, '7')
            val defaultRefCode = "PAY-$suffix"

            if (!existing.exists()) {
                val batch = db.batch()
                batch.set(
                    userRef,
                    mapOf(
                        "userId" to uid,
                        "callsign" to safeName,
                        "gmail" to gmail,
                        "payHandle" to defaultHandle,
                        "coins" to 0,
                        "totalCoinsEarned" to 0,
                        "dailyStreak" to 0,
                        "lastCheckInEpochDay" to -1L,
                        "referralCode" to defaultRefCode,
                        "referralClaimed" to false,
                        "importanceNoticeEnabled" to true,
                        "lastNotificationsReadAtMs" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    db.collection("pay_handles").document(defaultHandle),
                    mapOf(
                        "handle" to defaultHandle,
                        "ownerUid" to uid,
                        "displayName" to safeName,
                        "visible" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    db.collection("referral_codes").document(defaultRefCode),
                    mapOf(
                        "code" to defaultRefCode,
                        "ownerUid" to uid,
                        "ownerCallsign" to safeName,
                        "visible" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            } else {
                val existingName = (existing.getString("callsign") ?: safeName).trim().take(24)
                    .let { if (it.length >= 2) it else "CoinUser" }
                val existingHandle = (existing.getString("payHandle") ?: "").trim().lowercase()
                val resolvedHandle = if (isValidHandleSlug(existingHandle)) existingHandle else defaultHandle
                val existingCode = (existing.getString("referralCode") ?: "").trim().uppercase()

                val handleRef = db.collection("pay_handles").document(resolvedHandle)
                val needsHandleBackfill = !isValidHandleSlug(existingHandle)
                val handleExists = handleRef.get().await().exists()

                if (needsHandleBackfill || !handleExists) {
                    val batch = db.batch()
                    if (needsHandleBackfill) {
                        batch.update(
                            userRef,
                            mapOf(
                                "payHandle" to resolvedHandle,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    if (!handleExists) {
                        batch.set(
                            handleRef,
                            mapOf(
                                "handle" to resolvedHandle,
                                "ownerUid" to uid,
                                "displayName" to existingName,
                                "visible" to true,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    batch.commit().await()
                }

                if (existingCode.length in 4..24) {
                    val codeRef = db.collection("referral_codes").document(existingCode)
                    if (!codeRef.get().await().exists()) {
                        codeRef.set(
                            mapOf(
                                "code" to existingCode,
                                "ownerUid" to uid,
                                "ownerCallsign" to existingName,
                                "visible" to true,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileName(newName: String): Result<Unit> {
        val cleanName = newName.trim().take(24)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Name must be at least 2 characters"))
        }
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "callsign" to cleanName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (isValidHandleSlug(profile.payHandle)) {
                batch.update(
                    db.collection("pay_handles").document(profile.payHandle),
                    mapOf("displayName" to cleanName)
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }

    suspend fun setImportanceNoticeEnabled(enabled: Boolean): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("users").document(uid).update(
            mapOf(
                "importanceNoticeEnabled" to enabled,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid ?: "unknown"}")
        Result.failure(e)
    }

    suspend fun markAllNotificationsRead(): Result<Unit> = try {
        val uid = requireUserId()
        db.collection("users").document(uid).update(
            mapOf(
                "lastNotificationsReadAtMs" to System.currentTimeMillis(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid ?: "unknown"}")
        Result.failure(e)
    }

    suspend fun sendCoins(
        receiverInput: String,
        amount: Int,
        note: String
    ): Result<CoinTransferResult> {
        val slug = extractHandleSlug(receiverInput)
        if (!isValidHandleSlug(slug)) {
            return Result.failure(IllegalArgumentException("Enter a valid CoinPay ID (e.g. name@coinpay)"))
        }
        if (amount !in 1..MAX_TRANSFER_COINS) {
            return Result.failure(IllegalArgumentException("Enter 1 to $MAX_TRANSFER_COINS Coins per transfer"))
        }
        val cleanNote = note.trim().take(80)

        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val senderProfile = userRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            if (senderProfile.coins < amount) {
                return Result.failure(
                    IllegalStateException("Insufficient balance. You have ${senderProfile.coins} Coins.")
                )
            }

            val handleSnap = db.collection("pay_handles").document(slug).get().await()
            if (!handleSnap.exists()) {
                return Result.failure(IllegalArgumentException("CoinPay ID '$slug@coinpay' not found"))
            }
            val receiver = handleSnap.toObject(PayHandleEntity::class.java)
                ?: return Result.failure(IllegalArgumentException("Invalid recipient handle"))

            if (receiver.ownerUid == uid) {
                return Result.failure(IllegalArgumentException("You cannot send Coins to yourself"))
            }

            val senderHandle = senderProfile.payHandle.ifBlank { buildDefaultHandleSlug(senderProfile.callsign, uid) }
            val senderName = senderProfile.callsign.trim().take(24).let { if (it.length >= 2) it else "CoinUser" }
            val receiverName = receiver.displayName.trim().take(24).let { if (it.length >= 2) it else "CoinUser" }

            // Instant cashback reward: 5% back (1..25 Coins) when sending 10+ Coins!
            val cashbackCoins = calculateCashbackCoins(amount)
            val newBalance = senderProfile.coins - amount + cashbackCoins
            val newTotalEarned = senderProfile.totalCoinsEarned + cashbackCoins

            val transferRef = db.collection("coin_transfers").document()
            val outTxRef = userRef.collection("transactions").document()

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newBalance,
                    "totalCoinsEarned" to newTotalEarned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                transferRef,
                mapOf(
                    "senderUid" to uid,
                    "senderName" to senderName,
                    "senderHandle" to senderHandle,
                    "receiverUid" to receiver.ownerUid,
                    "receiverName" to receiverName,
                    "receiverHandle" to slug,
                    "amount" to amount,
                    "cashbackCoins" to cashbackCoins,
                    "note" to cleanNote,
                    "claimedByReceiver" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                outTxRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Sent to $receiverName ($slug@coinpay)",
                    "amount" to amount,
                    "earn" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            if (cashbackCoins > 0) {
                val cbTxRef = userRef.collection("transactions").document()
                batch.set(
                    cbTxRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Instant Cashback ($receiverName)",
                        "amount" to cashbackCoins,
                        "earn" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(
                CoinTransferResult(
                    receiverName = receiverName,
                    receiverHandle = "$slug@coinpay",
                    amountSent = amount,
                    cashbackEarned = cashbackCoins
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "coin_transfers")
            Result.failure(e)
        }
    }

    suspend fun claimPendingIncomingTransfers(pending: List<CoinTransferEntity>): Result<Int> {
        val toClaim = pending.filter { !it.claimedByReceiver && it.id.isNotBlank() && it.amount in 1..MAX_TRANSFER_COINS }
        if (toClaim.isEmpty()) return Result.success(0)

        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            // Claim up to total 5000 Coins per batch so Firestore Tier 2b delta bound always passes
            val batchItems = mutableListOf<CoinTransferEntity>()
            var totalCredit = 0
            for (item in toClaim) {
                if (totalCredit + item.amount > MAX_TRANSFER_COINS) break
                batchItems.add(item)
                totalCredit += item.amount
            }
            if (batchItems.isEmpty()) return Result.success(0)

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to profile.coins + totalCredit,
                    "totalCoinsEarned" to profile.totalCoinsEarned + totalCredit,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batchItems.forEach { tr ->
                batch.update(
                    db.collection("coin_transfers").document(tr.id),
                    mapOf("claimedByReceiver" to true)
                )
                val txRef = userRef.collection("transactions").document()
                batch.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Received from ${tr.senderName} (${tr.senderHandle}@coinpay)",
                        "amount" to tr.amount,
                        "earn" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(totalCredit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "coin_transfers")
            Result.failure(e)
        }
    }

    suspend fun claimDailyCheckInReward(): Result<Int> {
        val todayEpochDay = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            if (profile.lastCheckInEpochDay == todayEpochDay) {
                return Result.failure(IllegalStateException("Today's reward already claimed! Come back tomorrow."))
            }
            val newStreak = if (profile.lastCheckInEpochDay == todayEpochDay - 1) profile.dailyStreak + 1 else 1
            val bonusCoins = (10 + (newStreak.coerceAtMost(7) - 1) * 2).coerceAtMost(25)

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to profile.coins + bonusCoins,
                    "totalCoinsEarned" to profile.totalCoinsEarned + bonusCoins,
                    "dailyStreak" to newStreak,
                    "lastCheckInEpochDay" to todayEpochDay,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("transactions").document(),
                mapOf(
                    "userId" to uid,
                    "title" to "Daily Check-In Bonus (Day $newStreak)",
                    "amount" to bonusCoins,
                    "earn" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(bonusCoins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }

    suspend fun claimFreeChipRefill(): Result<Int> {
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            val isStarter = profile.totalCoinsEarned == 0 && profile.coins == 0
            if (!isStarter && profile.coins >= 300) {
                return Result.failure(IllegalStateException("Free refill unlocks when chips drop below 300."))
            }
            val cfgSnap = runCatching { db.collection("app_config").document("games").get().await() }.getOrNull()
            val cfg = cfgSnap?.toObject(GameConfigEntity::class.java) ?: GameConfigEntity()
            val grant = if (isStarter) cfg.starterChips.coerceIn(100, 5000) else cfg.refillChips.coerceIn(100, 2000)
            val title = if (isStarter) "Welcome Starter Chips (Free)" else "Free Practice Chip Refill"

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to (profile.coins + grant).coerceAtMost(10_000_000),
                    "totalCoinsEarned" to (profile.totalCoinsEarned + grant).coerceAtMost(10_000_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("transactions").document(),
                mapOf(
                    "userId" to uid,
                    "title" to title,
                    "amount" to grant,
                    "earn" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(grant)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }

    suspend fun recordTeenPattiResult(
        netDelta: Int,
        summaryTitle: String
    ): Result<Int> {
        if (netDelta == 0) return Result.success(0)
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            val safeDelta = netDelta.coerceIn(-4900, 4900)
            val newCoins = (profile.coins + safeDelta).coerceIn(0, 10_000_000)
            val earnedBump = if (safeDelta > 0) safeDelta else 0
            val newTotalEarned = (profile.totalCoinsEarned + earnedBump).coerceIn(0, 10_000_000)
            val safeTitle = summaryTitle.trim().take(120).ifEmpty {
                if (safeDelta > 0) "Teen Patti Win" else "Teen Patti Round"
            }

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "totalCoinsEarned" to newTotalEarned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("transactions").document(),
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "amount" to kotlin.math.abs(safeDelta).coerceAtLeast(1),
                    "earn" to (safeDelta > 0),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(newCoins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }

    suspend fun claimReferralBonus(inviteInput: String): Result<Int> {
        val cleaned = extractReferralCode(inviteInput)
        if (!cleaned.matches(Regex("^[A-Z0-9_-]{4,24}$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid referral code or paste a link"))
        }
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            if (profile.referralClaimed) {
                return Result.failure(IllegalStateException("Referral bonus already claimed"))
            }
            if (cleaned == profile.referralCode.trim().uppercase()) {
                return Result.failure(IllegalArgumentException("You cannot redeem your own referral link"))
            }

            val codeSnap = db.collection("referral_codes").document(cleaned).get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalArgumentException("Referral code '$cleaned' not found"))
            }
            val referrerUid = (codeSnap.getString("ownerUid") ?: "").trim()
            if (referrerUid.isBlank() || referrerUid == uid) {
                return Result.failure(IllegalArgumentException("Invalid referral link"))
            }

            val safeName = profile.callsign.trim().take(24).let { if (it.length >= 2) it else "CoinUser" }
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to profile.coins + REFERRAL_REWARD_COINS,
                    "totalCoinsEarned" to profile.totalCoinsEarned + REFERRAL_REWARD_COINS,
                    "referralClaimed" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("transactions").document(),
                mapOf(
                    "userId" to uid,
                    "title" to "Referral Bonus ($cleaned)",
                    "amount" to REFERRAL_REWARD_COINS,
                    "earn" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("users").document(referrerUid).collection("referral_rewards").document(uid),
                mapOf(
                    "referrerUid" to referrerUid,
                    "referredUid" to uid,
                    "referredCallsign" to safeName,
                    "codeUsed" to cleaned,
                    "rewardCoins" to REFERRAL_REWARD_COINS,
                    "claimedByReferrer" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(REFERRAL_REWARD_COINS)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "referral_codes/$cleaned")
            Result.failure(e)
        }
    }

    suspend fun claimPendingReferralRewards(rewards: List<ReferralRewardEntity>): Result<Int> {
        val pending = rewards.filter { !it.claimedByReferrer && it.referredUid.isNotBlank() }.take(10)
        if (pending.isEmpty()) return Result.success(0)

        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            val totalGain = pending.size * REFERRAL_REWARD_COINS
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to profile.coins + totalGain,
                    "totalCoinsEarned" to profile.totalCoinsEarned + totalGain,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            pending.forEach { reward ->
                batch.update(
                    userRef.collection("referral_rewards").document(reward.referredUid),
                    mapOf("claimedByReferrer" to true)
                )
                batch.set(
                    userRef.collection("transactions").document(),
                    mapOf(
                        "userId" to uid,
                        "title" to "Refer Reward (${reward.referredCallsign.ifBlank { "Friend" }})",
                        "amount" to REFERRAL_REWARD_COINS,
                        "earn" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(totalGain)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }

    suspend fun submitUpiRedeem(upiId: String, amountInr: Int): Result<Int> {
        if (amountInr !in UPI_REDEEM_AMOUNTS_INR) {
            return Result.failure(IllegalArgumentException("Select ₹10, ₹50, ₹100, ₹200, ₹300, ₹500, or ₹1000"))
        }
        val cleanUpi = upiId.trim().lowercase()
        if (!isValidUpiId(cleanUpi)) {
            return Result.failure(IllegalArgumentException("Enter a valid UPI ID (e.g. name@upi or mobile@ybl)"))
        }
        val coinsRequired = coinsForRupees(amountInr)

        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            if (profile.coins < coinsRequired) {
                return Result.failure(
                    IllegalStateException("Need $coinsRequired Coins for ₹$amountInr (Balance: ${profile.coins} Coins)")
                )
            }
            val safeName = profile.callsign.trim().take(24).let { if (it.length >= 2) it else "CoinUser" }
            val redeemRef = db.collection("upi_redeems").document()
            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to profile.coins - coinsRequired,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                userRef.collection("transactions").document(),
                mapOf(
                    "userId" to uid,
                    "title" to "UPI Redeem ₹$amountInr ($cleanUpi)",
                    "amount" to coinsRequired,
                    "earn" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                redeemRef,
                mapOf(
                    "userId" to uid,
                    "callsign" to safeName,
                    "gmail" to profile.gmail.trim().lowercase().take(120),
                    "upiId" to cleanUpi,
                    "amountInr" to amountInr,
                    "coinsDeducted" to coinsRequired,
                    "status" to "PENDING",
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(amountInr)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "upi_redeems")
            Result.failure(e)
        }
    }

    // --- BANK ACCOUNT LINKING & ADMIN-APPROVED PAYMENT / RECHARGE REQUESTS ---

    suspend fun saveBankAccount(
        accountHolderName: String,
        bankName: String,
        accountNumber: String,
        ifscCode: String,
        upiId: String,
        phoneNumber: String = ""
    ): Result<Unit> {
        val cleanHolder = accountHolderName.trim().take(60)
        val cleanBank = bankName.trim().take(60)
        val cleanAcc = accountNumber.trim().filter { it.isDigit() }
        val cleanIfsc = ifscCode.trim().uppercase()
        val cleanUpi = upiId.trim().lowercase()
        val cleanPhone = phoneNumber.trim().filter { it.isDigit() }.let {
            if (it.length == 12 && it.startsWith("91")) it.drop(2) else it
        }

        if (cleanHolder.length < 2) {
            return Result.failure(IllegalArgumentException("Enter account holder name"))
        }
        if (cleanBank.length < 2) {
            return Result.failure(IllegalArgumentException("Enter bank name (e.g. State Bank of India, HDFC, BOB)"))
        }
        if (!cleanAcc.matches(Regex("^[0-9]{9,18}$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid 9–18 digit bank account number"))
        }
        if (!cleanIfsc.matches(Regex("^[A-Z]{4}0[A-Z0-9]{6}$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid 11-character IFSC code (e.g. SBIN0001234)"))
        }
        if (cleanUpi.isNotEmpty() && !isValidUpiId(cleanUpi)) {
            return Result.failure(IllegalArgumentException("Enter a valid UPI ID or leave blank"))
        }
        if (cleanPhone.isNotEmpty() && !cleanPhone.matches(Regex("^[0-9]{10}$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit mobile number or leave blank"))
        }

        return try {
            val uid = requireUserId()
            val ref = db.collection("bank_accounts").document(uid)
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "accountHolderName" to cleanHolder,
                        "bankName" to cleanBank,
                        "accountNumber" to cleanAcc,
                        "ifscCode" to cleanIfsc,
                        "upiId" to cleanUpi,
                        "phoneNumber" to cleanPhone,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "accountHolderName" to cleanHolder,
                        "bankName" to cleanBank,
                        "accountNumber" to cleanAcc,
                        "ifscCode" to cleanIfsc,
                        "upiId" to cleanUpi,
                        "phoneNumber" to cleanPhone,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "bank_accounts/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }

    suspend fun recordShopPayment(
        shopName: String,
        shopUpiId: String,
        amountInr: Int,
        txnRef: String,
        upiVerifiedSuccess: Boolean,
        utrRef: String,
        requestType: String = "SHOP_PAYMENT",
        targetInfo: String = ""
    ): Result<ShopPaymentRecordResult> {
        val cleanType = if (requestType == "RECHARGE") "RECHARGE" else "SHOP_PAYMENT"
        val cleanUpi = shopUpiId.trim().lowercase()
        if (cleanType == "SHOP_PAYMENT" && !isValidUpiId(cleanUpi)) {
            return Result.failure(IllegalArgumentException("Enter a valid shop UPI ID (e.g. shop@okicici)"))
        }
        if (amountInr !in 1..MAX_SHOP_PAYMENT_INR) {
            return Result.failure(IllegalArgumentException("Enter ₹1 to ₹$MAX_SHOP_PAYMENT_INR"))
        }
        val cleanShop = shopName.trim()
            .ifBlank { if (cleanType == "RECHARGE") "Recharge" else cleanUpi.substringBefore('@') }
            .take(60)
        val cleanTxnRef = txnRef.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(48)
            .ifBlank { "CP_${System.currentTimeMillis()}" }
        val cleanUtr = utrRef.trim().take(64)
        val cleanTarget = targetInfo.trim().ifBlank { cleanUpi }.take(80)
        val suggestedCoins = calculateShopRewardCoins(amountInr)

        return try {
            val uid = requireUserId()
            val bankSnap = db.collection("bank_accounts").document(uid).get().await()
            if (!bankSnap.exists()) {
                return Result.failure(IllegalStateException("Add your Bank Account first before submitting payment/recharge"))
            }
            val bank = bankSnap.toObject(BankAccountEntity::class.java)
            val bankSummary = bank?.summary.orEmpty().take(80)

            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            val paymentRef = db.collection("shop_payments").document(cleanTxnRef)
            if (paymentRef.get().await().exists()) {
                return Result.failure(IllegalStateException("This payment/recharge was already submitted"))
            }

            val safeCallsign = profile.callsign.trim().take(24).let { if (it.length >= 2) it else "CoinUser" }
            val safeGmail = profile.gmail.trim().lowercase().take(120)

            // Verified UPI SUCCESS with linked Bank Account credits Coins instantly (1 Coin/₹10, max 500)!
            // Manual/unverified submissions stay PENDING for Admin review.
            val creditNow = upiVerifiedSuccess && suggestedCoins > 0
            val paymentData = mapOf(
                "userId" to uid,
                "callsign" to safeCallsign,
                "gmail" to safeGmail,
                "shopName" to cleanShop,
                "shopUpiId" to cleanUpi,
                "amountInr" to amountInr,
                "rewardCoins" to suggestedCoins,
                "txnRef" to cleanTxnRef,
                "upiResponseStatus" to if (upiVerifiedSuccess) "SUCCESS" else "SUBMITTED",
                "utrRef" to cleanUtr,
                "status" to if (creditNow) "CREDITED" else "PENDING",
                "adminNote" to "",
                "requestType" to cleanType,
                "bankSummary" to bankSummary,
                "targetInfo" to cleanTarget,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (creditNow) {
                val labelPrefix = if (cleanType == "RECHARGE") "Recharge Reward" else "Shop Pay Reward"
                val batch = db.batch()
                batch.set(paymentRef, paymentData)
                batch.update(
                    userRef,
                    mapOf(
                        "coins" to (profile.coins + suggestedCoins).coerceAtMost(10_000_000),
                        "totalCoinsEarned" to (profile.totalCoinsEarned + suggestedCoins).coerceAtMost(10_000_000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    userRef.collection("transactions").document(),
                    mapOf(
                        "userId" to uid,
                        "title" to "$labelPrefix: $cleanShop (₹$amountInr)",
                        "amount" to suggestedCoins,
                        "earn" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            } else {
                paymentRef.set(paymentData).await()
            }

            Result.success(
                ShopPaymentRecordResult(
                    shopName = cleanShop,
                    amountInr = amountInr,
                    rewardCoins = suggestedCoins,
                    creditedInstantly = creditNow
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "shop_payments/$cleanTxnRef")
            Result.failure(e)
        }
    }

    suspend fun adminProcessShopPayment(
        paymentId: String,
        approveCredit: Boolean,
        customRewardCoins: Int? = null,
        note: String = ""
    ): Result<Unit> = try {
        requireUserId()
        val payRef = db.collection("shop_payments").document(paymentId)
        val req = payRef.get().await().toObject(ShopPaymentEntity::class.java)
            ?: return Result.failure(IllegalArgumentException("Request not found"))

        val targetRef = db.collection("users").document(req.userId)
        val target = targetRef.get().await().toObject(UserProfile::class.java)
            ?: return Result.failure(IllegalStateException("User profile missing"))

        val batch = db.batch()
        if (approveCredit && req.status == "PENDING") {
            val coinsToGive = (customRewardCoins ?: req.rewardCoins).coerceIn(0, 5000)
            val cleanNote = note.trim().take(120).ifEmpty { "Approved • +$coinsToGive Coins given by Admin" }
            batch.update(
                payRef,
                mapOf(
                    "status" to "CREDITED",
                    "rewardCoins" to coinsToGive,
                    "adminNote" to cleanNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (coinsToGive > 0) {
                batch.update(
                    targetRef,
                    mapOf(
                        "coins" to (target.coins + coinsToGive).coerceAtMost(10_000_000),
                        "totalCoinsEarned" to (target.totalCoinsEarned + coinsToGive).coerceAtMost(10_000_000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val labelPrefix = if (req.requestType == "RECHARGE") "Recharge Reward" else "Shop Pay Reward"
                batch.set(
                    targetRef.collection("transactions").document(),
                    mapOf(
                        "userId" to req.userId,
                        "title" to "$labelPrefix: ${req.shopName} (₹${req.amountInr})",
                        "amount" to coinsToGive,
                        "earn" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        } else if (!approveCredit && req.status == "PENDING") {
            val cleanNote = note.trim().take(120).ifEmpty { "Rejected • Payment not verified" }
            batch.update(
                payRef,
                mapOf(
                    "status" to "REJECTED",
                    "adminNote" to cleanNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        } else if (!approveCredit && req.status == "CREDITED") {
            val cleanNote = note.trim().take(120).ifEmpty { "Revoked • Coins deducted" }
            batch.update(
                payRef,
                mapOf(
                    "status" to "REJECTED",
                    "adminNote" to cleanNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (req.rewardCoins > 0) {
                val deducted = req.rewardCoins.coerceAtMost(target.coins)
                batch.update(
                    targetRef,
                    mapOf(
                        "coins" to (target.coins - deducted).coerceAtLeast(0),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    targetRef.collection("transactions").document(),
                    mapOf(
                        "userId" to req.userId,
                        "title" to "Reward Revoked: ${req.shopName}",
                        "amount" to deducted,
                        "earn" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
        } else {
            return Result.failure(IllegalStateException("Already marked ${req.status}"))
        }
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "shop_payments/$paymentId")
        Result.failure(e)
    }

    // --- ADMIN OPERATIONS ---

    suspend fun adminAdjustUserCoins(
        targetUserId: String,
        amount: Int,
        isGrant: Boolean,
        reason: String
    ): Result<Int> {
        if (amount <= 0) return Result.failure(IllegalArgumentException("Enter an amount greater than 0"))
        return try {
            requireUserId()
            val targetRef = db.collection("users").document(targetUserId)
            val target = targetRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalArgumentException("User not found"))

            val note = reason.trim().ifEmpty { if (isGrant) "Admin Bonus" else "Admin Adjustment" }.take(80)
            val newBalance = if (isGrant) (target.coins + amount).coerceAtMost(10_000_000) else (target.coins - amount).coerceAtLeast(0)
            val delta = if (isGrant) (newBalance - target.coins).coerceAtLeast(0) else (target.coins - newBalance).coerceAtLeast(0)
            val newTotal = if (isGrant) target.totalCoinsEarned + delta else target.totalCoinsEarned

            val batch = db.batch()
            batch.update(
                targetRef,
                mapOf(
                    "coins" to newBalance,
                    "totalCoinsEarned" to newTotal,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                targetRef.collection("transactions").document(),
                mapOf(
                    "userId" to targetUserId,
                    "title" to "Admin: $note",
                    "amount" to delta,
                    "earn" to isGrant,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$targetUserId")
            Result.failure(e)
        }
    }

    suspend fun adminProcessUpiRedeem(redeemId: String, approvePaid: Boolean, note: String): Result<Unit> = try {
        requireUserId()
        val redeemRef = db.collection("upi_redeems").document(redeemId)
        val req = redeemRef.get().await().toObject(UpiRedeemRequestEntity::class.java)
            ?: return Result.failure(IllegalArgumentException("Request not found"))

        if (req.status != "PENDING") {
            return Result.failure(IllegalStateException("Already marked ${req.status}"))
        }
        val cleanNote = note.trim().take(120).ifEmpty {
            if (approvePaid) "Paid ₹${req.amountInr} via UPI" else "Rejected • Coins Refunded"
        }
        if (approvePaid) {
            redeemRef.update(
                mapOf(
                    "status" to "PAID",
                    "adminNote" to cleanNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            val targetRef = db.collection("users").document(req.userId)
            val target = targetRef.get().await().toObject(UserProfile::class.java)
                ?: return Result.failure(IllegalStateException("User profile missing"))
            val batch = db.batch()
            batch.update(
                redeemRef,
                mapOf(
                    "status" to "REJECTED",
                    "adminNote" to cleanNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                targetRef,
                mapOf(
                    "coins" to (target.coins + req.coinsDeducted).coerceAtMost(10_000_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                targetRef.collection("transactions").document(),
                mapOf(
                    "userId" to req.userId,
                    "title" to "UPI Refund ₹${req.amountInr}",
                    "amount" to req.coinsDeducted,
                    "earn" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "upi_redeems/$redeemId")
        Result.failure(e)
    }

    suspend fun adminPublishAnnouncement(title: String, message: String): Result<Unit> {
        val cleanTitle = title.trim().take(80)
        val cleanMsg = message.trim().take(400)
        if (cleanTitle.length < 2 || cleanMsg.length < 2) {
            return Result.failure(IllegalArgumentException("Enter both title and message"))
        }
        return try {
            val adminUid = requireUserId()
            db.collection("notifications").document().set(
                mapOf(
                    "title" to cleanTitle,
                    "message" to cleanMsg,
                    "visible" to true,
                    "createdBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "notifications")
            Result.failure(e)
        }
    }

    companion object {
        const val REFERRAL_REWARD_COINS = 50
        const val COINS_PER_RUPEE = 10
        const val MAX_TRANSFER_COINS = 5000
        const val MAX_SHOP_PAYMENT_INR = 100000
        const val MAX_SHOP_REWARD_COINS = 500
        val UPI_REDEEM_AMOUNTS_INR = listOf(10, 50, 100, 200, 300, 500, 1000)

        private val HANDLE_REGEX = Regex("^[a-z0-9_\\-]{3,32}$")
        private val UPI_ID_REGEX = Regex("^[a-zA-Z0-9._\\-]{2,48}@[a-zA-Z0-9.\\-]{2,20}$")

        // Real Shop UPI payment reward: 1 Coin per ₹10 (₹100 = +10 Coins = ₹1 cashback, max 500 Coins)
        fun calculateShopRewardCoins(amountInr: Int): Int {
            if (amountInr < 10) return 0
            return (amountInr / 10).coerceIn(0, MAX_SHOP_REWARD_COINS)
        }

        fun calculateCashbackCoins(amount: Int): Int {
            if (amount < 10) return 0
            return (amount / 20).coerceIn(1, 25)
        }

        fun parseUpiQrPayload(rawText: String): ParsedShopQr? {
            val trimmed = rawText.trim()
            if (trimmed.isEmpty()) return null
            if (trimmed.lowercase().startsWith("upi://")) {
                return try {
                    val uri = android.net.Uri.parse(trimmed)
                    val pa = uri.getQueryParameter("pa")?.trim()?.lowercase() ?: return null
                    if (!isValidUpiId(pa)) return null
                    val pn = uri.getQueryParameter("pn")?.trim().orEmpty()
                        .replace("%20", " ")
                        .take(60)
                    val amRaw = uri.getQueryParameter("am")?.trim()
                    val am = amRaw?.toDoubleOrNull()?.toInt()?.takeIf { it in 1..MAX_SHOP_PAYMENT_INR }
                    ParsedShopQr(upiId = pa, shopName = pn, amountInr = am)
                } catch (_: Exception) {
                    null
                }
            }
            if (isValidUpiId(trimmed.lowercase())) {
                return ParsedShopQr(upiId = trimmed.lowercase())
            }
            return null
        }

        fun coinsForRupees(amountInr: Int): Int = amountInr * COINS_PER_RUPEE

        fun formatInrFromCoins(coins: Int): String {
            val safe = coins.coerceAtLeast(0)
            val whole = safe / COINS_PER_RUPEE
            val decimal = safe % COINS_PER_RUPEE
            return if (decimal == 0) "₹$whole" else "₹$whole.$decimal"
        }

        fun isValidUpiId(upiId: String): Boolean {
            val clean = upiId.trim()
            return clean.length in 5..64 && UPI_ID_REGEX.matches(clean)
        }

        fun isValidHandleSlug(slug: String): Boolean = HANDLE_REGEX.matches(slug.trim().lowercase())

        fun buildDefaultHandleSlug(name: String, uid: String): String {
            val cleanName = name.lowercase().filter { it.isLetterOrDigit() }.take(12).ifEmpty { "user" }
            val suffix = uid.lowercase().filter { it.isLetterOrDigit() }.takeLast(4).padStart(4, '7')
            return "${cleanName}_$suffix"
        }

        fun extractHandleSlug(rawInput: String): String {
            val trimmed = rawInput.trim()
            if (trimmed.isEmpty()) return ""
            val paramMatch = Regex("[?&]to=([A-Za-z0-9_\\-]+)").find(trimmed)
            val candidate = (paramMatch?.groupValues?.getOrNull(1) ?: trimmed)
                .lowercase()
                .removePrefix("@")
                .substringBefore("@coinpay")
            return candidate.trim()
        }

        fun buildPayLink(handleSlug: String): String =
            "coinpay://pay?to=${handleSlug.trim().lowercase()}"

        fun buildReferralLink(referralCode: String): String =
            "coinpay://invite?code=${referralCode.trim().uppercase()}"

        fun extractReferralCode(rawInput: String): String {
            val trimmed = rawInput.trim()
            if (trimmed.isEmpty()) return ""
            val paramMatch = Regex("[?&]code=([A-Za-z0-9_-]+)").find(trimmed)
            return (paramMatch?.groupValues?.getOrNull(1) ?: trimmed).trim().uppercase()
        }
    }
}

data class CoinTransferResult(
    val receiverName: String,
    val receiverHandle: String,
    val amountSent: Int,
    val cashbackEarned: Int
)

data class ShopPaymentRecordResult(
    val shopName: String,
    val amountInr: Int,
    val rewardCoins: Int,
    val creditedInstantly: Boolean
)
