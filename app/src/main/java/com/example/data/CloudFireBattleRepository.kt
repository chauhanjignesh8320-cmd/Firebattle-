package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ArenaMode
import com.example.model.EsportCategory
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudFireBattleRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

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

    fun observeProfile(userId: String): Flow<PlayerProfile?> {
        if (userId.isBlank()) return flowOf(null)
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error -> unwrapAndLogError(error, OperationType.GET, path, userId) }
    }

    fun observeTransactions(userId: String): Flow<List<CoinTransactionEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/transactions"
        return db.collection("users").document(userId).collection("transactions")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CoinTransactionEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, path, userId) }
    }

    fun observeMatchRecords(userId: String): Flow<List<MatchRecordEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users/$userId/match_records"
        return db.collection("users").document(userId).collection("match_records")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(MatchRecordEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, path, userId) }
    }

    fun observeJoinedMatchIds(userId: String): Flow<Set<String>> {
        if (userId.isBlank()) return flowOf(emptySet())
        val path = "users/$userId/joined_matches"
        return db.collection("users").document(userId).collection("joined_matches")
            .snapshots()
            .map { snapshot -> snapshot.documents.map { it.id }.toSet() }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, path, userId) }
    }

    fun observeEsportMatches(userId: String): Flow<List<EsportMatchEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "matches"
        return db.collection("matches")
            .whereEqualTo("visible", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(EsportMatchEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, path, userId) }
    }

    fun observeNotifications(userId: String): Flow<List<AppNotificationEntity>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "notifications"
        return db.collection("notifications")
            .whereEqualTo("visible", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(AppNotificationEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, path, userId) }
    }

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "leaderboard"
        return db.collection("leaderboard")
            .whereEqualTo("visible", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.totalCoinsEarned }
                    .take(25)
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, path, userId) }
    }

    fun observeAllPlayersForAdmin(userId: String): Flow<List<PlayerProfile>> {
        if (userId.isBlank()) return flowOf(emptyList())
        val path = "users"
        return db.collection("users")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.coins }
            }
            .catch { error -> unwrapAndLogError(error, OperationType.LIST, path, userId) }
    }

    suspend fun ensureUserProfileInitialized(): Result<Unit> {
        val currentUser = auth.currentUser ?: return Result.failure(IllegalStateException("Not authenticated"))
        val uid = currentUser.uid
        val userRef = db.collection("users").document(uid)
        return try {
            val existing = userRef.get().await()
            if (!existing.exists()) {
                val gmail = (currentUser.email ?: "").trim().lowercase()
                val rawName = (currentUser.displayName ?: gmail.substringBefore('@')).trim()
                val callsign = rawName.take(24).let { if (it.length >= 2) it else "FirePlayer" }
                val suffix = uid.takeLast(4).uppercase().padStart(4, '7')
                val referralCode = "FIRE-$suffix"

                val profileMap = mapOf(
                    "userId" to uid,
                    "callsign" to callsign,
                    "gmail" to gmail,
                    "gameUid" to "",
                    "coins" to 0,
                    "totalCoinsEarned" to 0,
                    "xp" to 0,
                    "wins" to 0,
                    "matchesPlayed" to 0,
                    "bestWave" to 0,
                    "totalKills" to 0,
                    "dailyStreak" to 0,
                    "lastCheckInEpochDay" to -1L,
                    "lastSpinEpochDay" to -1L,
                    "equippedSkinId" to "skin_ember",
                    "blasterLevel" to 1,
                    "shieldLevel" to 1,
                    "magnetLevel" to 1,
                    "referralCode" to referralCode,
                    "referralClaimed" to false,
                    "importanceNoticeEnabled" to true,
                    "lastNotificationsReadAtMs" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )

                val leaderboardMap = mapOf(
                    "userId" to uid,
                    "callsign" to callsign,
                    "gameUid" to "",
                    "totalKills" to 0,
                    "totalCoinsEarned" to 0,
                    "matchesPlayed" to 0,
                    "visible" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )

                val batch = db.batch()
                batch.set(userRef, profileMap)
                batch.set(db.collection("leaderboard").document(uid), leaderboardMap)
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun updatePlayerIdentity(
        callsign: String,
        gmail: String,
        gameUid: String
    ): Result<Unit> {
        val cleanCallsign = callsign.trim().take(24)
        val cleanGmail = gmail.trim().lowercase().ifEmpty {
            (auth.currentUser?.email ?: "").trim().lowercase()
        }
        val cleanUid = gameUid.trim().filter { it.isLetterOrDigit() }.take(15)

        if (cleanCallsign.length < 2) {
            return Result.failure(IllegalArgumentException("In-Game Name must be at least 2 characters"))
        }
        if (cleanUid.isNotEmpty() && cleanUid.length < 5) {
            return Result.failure(IllegalArgumentException("Game UID must be 5–15 characters"))
        }

        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val lbRef = db.collection("leaderboard").document(uid)

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "callsign" to cleanCallsign,
                    "gmail" to cleanGmail,
                    "gameUid" to cleanUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                lbRef,
                mapOf(
                    "userId" to uid,
                    "callsign" to cleanCallsign,
                    "gameUid" to cleanUid,
                    "totalKills" to 0,
                    "totalCoinsEarned" to 0,
                    "matchesPlayed" to 0,
                    "visible" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                com.google.firebase.firestore.SetOptions.mergeFields("callsign", "gameUid", "updatedAt")
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }

    suspend fun setImportanceNoticeEnabled(enabled: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docRef.update(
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
    }

    suspend fun markAllNotificationsRead(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docRef.update(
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
    }

    suspend fun claimReferralBonus(inviteCode: String): Result<Int> {
        val cleaned = inviteCode.trim().uppercase()
        if (cleaned.length < 4 || cleaned.length > 20) {
            return Result.failure(IllegalArgumentException("Enter a valid invite code (e.g. FIRE2026)"))
        }
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val snapshot = userRef.get().await()
            val profile = snapshot.toObject(PlayerProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            if (profile.referralClaimed) {
                return Result.failure(IllegalStateException("Welcome referral bonus already claimed"))
            }
            val bonus = 200
            val newCoins = profile.coins + bonus
            val newTotalEarned = profile.totalCoinsEarned + bonus
            val txRef = userRef.collection("transactions").document()
            val lbRef = db.collection("leaderboard").document(uid)

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "totalCoinsEarned" to newTotalEarned,
                    "referralClaimed" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Referral Bonus ($cleaned)",
                    "amount" to bonus,
                    "earn" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                lbRef,
                mapOf(
                    "totalCoinsEarned" to newTotalEarned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(bonus)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }

    suspend fun joinEsportMatch(matchId: String): Result<EsportMatchEntity> {
        return try {
            val uid = requireUserId()
            val matchRef = db.collection("matches").document(matchId)
            val userRef = db.collection("users").document(uid)
            val participantRef = matchRef.collection("participants").document(uid)
            val joinedRef = userRef.collection("joined_matches").document(matchId)

            val matchSnap = matchRef.get().await()
            val match = matchSnap.toObject(EsportMatchEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalArgumentException("Match not found"))

            if (participantRef.get().await().exists()) {
                return Result.success(match)
            }
            if (match.status == "COMPLETED") {
                return Result.failure(IllegalStateException("Match already completed"))
            }
            if (match.joinedPlayers >= match.maxPlayers) {
                return Result.failure(IllegalStateException("Match lobby is full"))
            }

            val profileSnap = userRef.get().await()
            val profile = profileSnap.toObject(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            if (profile.gameUid.isBlank()) {
                return Result.failure(IllegalStateException("Set your Game UID in Profile > My Profile before joining"))
            }
            if (profile.coins < match.entryFeeCoins) {
                return Result.failure(IllegalStateException("Need ${match.entryFeeCoins} Coins to join ${match.title}"))
            }

            val batch = db.batch()
            if (match.entryFeeCoins > 0) {
                batch.update(
                    userRef,
                    mapOf(
                        "coins" to profile.coins - match.entryFeeCoins,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val txRef = userRef.collection("transactions").document()
                batch.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "Joined: ${match.title}",
                        "amount" to match.entryFeeCoins,
                        "earn" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.update(
                matchRef,
                mapOf(
                    "joinedPlayers" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                participantRef,
                mapOf(
                    "userId" to uid,
                    "callsign" to profile.callsign,
                    "gameUid" to profile.gameUid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                joinedRef,
                mapOf(
                    "userId" to uid,
                    "matchId" to matchId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(match.copy(joinedPlayers = (match.joinedPlayers + 1).coerceAtMost(match.maxPlayers)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "matches/$matchId")
            Result.failure(e)
        }
    }

    suspend fun startArenaMatch(mode: ArenaMode, waiveFee: Boolean = false): Result<ArenaModeConfigEntity> {
        val config = ArenaModeConfigEntity(
            modeId = mode.id,
            title = mode.title,
            entryFee = mode.entryFee,
            coinMultiplier = mode.coinMultiplier,
            totalWaves = mode.totalWaves
        )
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(PlayerProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            if (!waiveFee && profile.coins < config.entryFee) {
                return Result.failure(IllegalStateException("Need ${config.entryFee} Coins to enter ${config.title}"))
            }
            if (!waiveFee && config.entryFee > 0) {
                val txRef = userRef.collection("transactions").document()
                val batch = db.batch()
                batch.update(
                    userRef,
                    mapOf(
                        "coins" to profile.coins - config.entryFee,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "title" to "${config.title} Entry",
                        "amount" to config.entryFee,
                        "earn" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }
            Result.success(config)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }

    suspend fun recordMatchOutcome(
        mode: ArenaMode,
        wavesCleared: Int,
        kills: Int,
        coinsCollected: Int,
        victory: Boolean,
        durationSeconds: Int
    ): Result<Int> {
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val profile = userRef.get().await().toObject(PlayerProfile::class.java)
                ?: return Result.failure(IllegalStateException("Profile missing"))

            val waveBonus = wavesCleared * (15 * mode.coinMultiplier).toInt()
            val victoryBonus = if (victory) (40 * mode.coinMultiplier).toInt() else 0
            val totalEarned = (coinsCollected + waveBonus + victoryBonus).coerceIn(10, 600)
            val xpGain = kills * 12 + wavesCleared * 35 + if (victory) 90 else 20

            val newCoins = profile.coins + totalEarned
            val newTotalEarned = profile.totalCoinsEarned + totalEarned
            val newKills = profile.totalKills + kills.coerceAtLeast(0)
            val newMatchesPlayed = profile.matchesPlayed + 1

            val recordRef = userRef.collection("match_records").document()
            val txRef = userRef.collection("transactions").document()
            val lbRef = db.collection("leaderboard").document(uid)

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "coins" to newCoins,
                    "totalCoinsEarned" to newTotalEarned,
                    "xp" to profile.xp + xpGain,
                    "wins" to profile.wins + if (victory) 1 else 0,
                    "matchesPlayed" to newMatchesPlayed,
                    "bestWave" to maxOf(profile.bestWave, wavesCleared),
                    "totalKills" to newKills,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                recordRef,
                mapOf(
                    "userId" to uid,
                    "modeTitle" to mode.title,
                    "wavesCleared" to wavesCleared.coerceIn(0, 100),
                    "kills" to kills.coerceIn(0, 5000),
                    "coinsEarned" to totalEarned,
                    "victory" to victory,
                    "durationSeconds" to durationSeconds.coerceIn(0, 86400),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "title" to "${mode.title} ${if (victory) "Victory" else "Battle"} Reward",
                    "amount" to totalEarned,
                    "earn" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                lbRef,
                mapOf(
                    "totalKills" to newKills,
                    "totalCoinsEarned" to newTotalEarned,
                    "matchesPlayed" to newMatchesPlayed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(totalEarned)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid ?: "unknown"}")
            Result.failure(e)
        }
    }

    // --- ADMIN OPERATIONS (Server-enforced by firestore.rules) ---

    suspend fun adminAdjustPlayerCoins(
        targetUserId: String,
        amount: Int,
        isGrant: Boolean,
        reason: String
    ): Result<Int> {
        if (amount <= 0) {
            return Result.failure(IllegalArgumentException("Enter an amount greater than 0"))
        }
        return try {
            requireUserId()
            val targetRef = db.collection("users").document(targetUserId)
            val targetProfile = targetRef.get().await().toObject(PlayerProfile::class.java)
                ?: return Result.failure(IllegalArgumentException("Player not found"))

            val note = reason.trim().ifEmpty { if (isGrant) "Admin Coin Grant" else "Admin Coin Adjustment" }.take(80)
            val newBalance = if (isGrant) {
                (targetProfile.coins + amount).coerceAtMost(10_000_000)
            } else {
                (targetProfile.coins - amount).coerceAtLeast(0)
            }
            val actualDelta = if (isGrant) {
                (newBalance - targetProfile.coins).coerceAtLeast(0)
            } else {
                (targetProfile.coins - newBalance).coerceAtLeast(0)
            }
            val newTotalEarned = if (isGrant) targetProfile.totalCoinsEarned + actualDelta else targetProfile.totalCoinsEarned

            val txRef = targetRef.collection("transactions").document()
            val lbRef = db.collection("leaderboard").document(targetUserId)

            val batch = db.batch()
            batch.update(
                targetRef,
                mapOf(
                    "coins" to newBalance,
                    "totalCoinsEarned" to newTotalEarned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to targetUserId,
                    "title" to "Admin: $note",
                    "amount" to actualDelta,
                    "earn" to isGrant,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            if (isGrant) {
                batch.update(
                    lbRef,
                    mapOf(
                        "totalCoinsEarned" to newTotalEarned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$targetUserId")
            Result.failure(e)
        }
    }

    suspend fun adminCreateEsportMatch(
        categoryId: String,
        title: String,
        mapName: String,
        entryFee: Int,
        prizePool: Int,
        status: String
    ): Result<Unit> {
        val cleanTitle = title.trim().take(60)
        if (cleanTitle.length < 3) {
            return Result.failure(IllegalArgumentException("Match title must be at least 3 characters"))
        }
        val cleanMap = mapName.trim().ifEmpty { "Volcanic Core" }.take(40)
        val category = EsportCategory.entries.firstOrNull { it.id == categoryId } ?: EsportCategory.PYRO_ROYALE
        val validStatus = if (status in listOf("UPCOMING", "ONGOING", "COMPLETED")) status else "UPCOMING"
        val cleanEntry = entryFee.coerceIn(0, 100_000)
        val cleanPrize = prizePool.coerceIn(0, 1_000_000)

        return try {
            val adminUid = requireUserId()
            val matchRef = db.collection("matches").document()
            val notifRef = db.collection("notifications").document()

            val batch = db.batch()
            batch.set(
                matchRef,
                mapOf(
                    "categoryId" to category.id,
                    "title" to cleanTitle,
                    "mapName" to cleanMap,
                    "entryFeeCoins" to cleanEntry,
                    "prizePoolCoins" to cleanPrize,
                    "perKillCoins" to 15,
                    "status" to validStatus,
                    "joinedPlayers" to 0,
                    "maxPlayers" to 20,
                    "arenaModeId" to category.defaultModeId,
                    "visible" to true,
                    "createdBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                notifRef,
                mapOf(
                    "title" to "New Match: $cleanTitle",
                    "message" to "Entry ${if (cleanEntry == 0) "Free" else "$cleanEntry Coins"} • Prize Pool $cleanPrize Coins",
                    "visible" to true,
                    "createdBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "matches")
            Result.failure(e)
        }
    }

    suspend fun adminUpdateMatchStatus(matchId: String, newStatus: String): Result<Unit> {
        val validStatus = if (newStatus in listOf("UPCOMING", "ONGOING", "COMPLETED")) newStatus else return Result.failure(
            IllegalArgumentException("Invalid match status")
        )
        return try {
            requireUserId()
            val matchRef = db.collection("matches").document(matchId)
            matchRef.update(
                mapOf(
                    "status" to validStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "matches/$matchId")
            Result.failure(e)
        }
    }

    suspend fun adminDeleteEsportMatch(matchId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("matches").document(matchId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "matches/$matchId")
            Result.failure(e)
        }
    }

    suspend fun adminPublishAnnouncement(title: String, message: String): Result<Unit> {
        val cleanTitle = title.trim().take(80)
        val cleanMsg = message.trim().take(400)
        if (cleanTitle.length < 2 || cleanMsg.length < 2) {
            return Result.failure(IllegalArgumentException("Enter both notification title and message"))
        }
        return try {
            val adminUid = requireUserId()
            val notifRef = db.collection("notifications").document()
            notifRef.set(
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
        val DEFAULT_MODE_CONFIGS: List<ArenaModeConfigEntity> = ArenaMode.entries.map { mode ->
            ArenaModeConfigEntity(
                modeId = mode.id,
                title = mode.title,
                entryFee = mode.entryFee,
                coinMultiplier = mode.coinMultiplier,
                totalWaves = mode.totalWaves
            )
        }

        val DEFAULT_SKINS: List<ArmoryItemEntity> = listOf(
            ArmoryItemEntity(
                id = "skin_ember",
                name = "Ember Knight",
                description = "Standard arena striker.",
                cost = 0,
                unlocked = true,
                primaryColorHex = 0xFFFF5722,
                accentColorHex = 0xFFFFB300,
                bonusLabel = "Standard",
                sortOrder = 0
            )
        )
    }
}
