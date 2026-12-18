package com.example.data

import com.example.model.ArenaMode
import com.example.model.EsportCategory
import java.security.MessageDigest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull

enum class GearType(
    val title: String,
    val description: String,
    val maxLevel: Int = 5
) {
    BLASTER("Plasma Blaster", "Increases fire rate & bolt damage in the arena"),
    SHIELD("Ember Armor", "Boosts maximum health & Nova shield protection"),
    MAGNET("Coin Magnet", "Widens automatic FireCoin pickup radius")
}

class FireBattleRepository(private val dao: FireBattleDao) {

    val profile: Flow<PlayerProfile> = dao.observeProfile().filterNotNull()
    val modeConfigs: Flow<List<ArenaModeConfigEntity>> = dao.observeModeConfigs()
    val esportMatches: Flow<List<EsportMatchEntity>> = dao.observeEsportMatches()
    val notifications: Flow<List<AppNotificationEntity>> = dao.observeNotifications()
    val armoryItems: Flow<List<ArmoryItemEntity>> = dao.observeArmoryItems()
    val transactions: Flow<List<CoinTransactionEntity>> = dao.observeTransactions()
    val missions: Flow<List<BattleMissionEntity>> = dao.observeMissions()
    val matchRecords: Flow<List<MatchRecordEntity>> = dao.observeMatchRecords()

    suspend fun ensureInitialized() {
        val defaultProfile = PlayerProfile()
        val defaultModes = ArenaMode.entries.map { mode ->
            ArenaModeConfigEntity(
                modeId = mode.id,
                title = mode.title,
                entryFee = mode.entryFee,
                coinMultiplier = mode.coinMultiplier,
                totalWaves = mode.totalWaves
            )
        }
        val defaultMatches = buildStarterEsportMatches()
        val defaultNotifications = listOf(
            AppNotificationEntity(
                title = "Season 1 Coin Arena Live!",
                message = "Welcome to FireBattle! Join Free or Coin matches and claim +100 FC daily check-in.",
                isRead = false
            ),
            AppNotificationEntity(
                title = "New Clash Squad Lobby",
                message = "Clash Squad #104 is open with a 450 FireCoins virtual prize pool.",
                isRead = false
            ),
            AppNotificationEntity(
                title = "Play Store Virtual Economy",
                message = "All FireCoins are virtual arcade coins for in-app upgrades & skins.",
                isRead = false
            )
        )
        val defaultSkins = listOf(
            ArmoryItemEntity(
                id = "skin_ember",
                name = "Ember Knight",
                description = "Standard issue molten-plated arena striker.",
                cost = 0,
                unlocked = true,
                primaryColorHex = 0xFFFF5722,
                accentColorHex = 0xFFFFB300,
                bonusLabel = "Balanced Core",
                sortOrder = 0
            ),
            ArmoryItemEntity(
                id = "skin_solar",
                name = "Solar Valkyrie",
                description = "Radiant gold plating tuned for agile movement.",
                cost = 300,
                unlocked = false,
                primaryColorHex = 0xFFFFB300,
                accentColorHex = 0xFFFF3D57,
                bonusLabel = "+12% Move Speed",
                sortOrder = 1
            ),
            ArmoryItemEntity(
                id = "skin_cyber",
                name = "Cyber Phoenix",
                description = "Overclocked cyan plasma conduit with rapid cooling.",
                cost = 600,
                unlocked = false,
                primaryColorHex = 0xFF00E5FF,
                accentColorHex = 0xFFFF7A2F,
                bonusLabel = "+18% Fire Rate",
                sortOrder = 2
            ),
            ArmoryItemEntity(
                id = "skin_inferno",
                name = "Inferno Sovereign",
                description = "Apex twin-flare armor forged in volcanic cores.",
                cost = 1200,
                unlocked = false,
                primaryColorHex = 0xFFFF3D57,
                accentColorHex = 0xFFFFD54F,
                bonusLabel = "+30 HP & Twin Bolt",
                sortOrder = 3
            )
        )
        val defaultMissions = buildMissionSet(tier = 1)
        val welcomeTx = CoinTransactionEntity(
            title = "Welcome FireBattle Bonus",
            amount = 350,
            isEarn = true
        )
        dao.seedInitialData(
            defaultProfile,
            defaultModes,
            defaultMatches,
            defaultNotifications,
            defaultSkins,
            defaultMissions,
            welcomeTx
        )
    }

    private fun buildStarterEsportMatches(): List<EsportMatchEntity> = listOf(
        EsportMatchEntity(
            categoryId = EsportCategory.PYRO_ROYALE.id,
            title = "Pyro Royale Cup #101",
            mapName = "Volcanic Ridge",
            entryFeeCoins = 50,
            prizePoolCoins = 600,
            perKillCoins = 15,
            status = "UPCOMING",
            joinedPlayers = 14,
            maxPlayers = 20,
            isJoined = false,
            arenaModeId = ArenaMode.SURVIVAL_RUSH.id
        ),
        EsportMatchEntity(
            categoryId = EsportCategory.SKY_DROP.id,
            title = "Sky Drop Starter #09",
            mapName = "Obsidian Isle",
            entryFeeCoins = 0,
            prizePoolCoins = 150,
            perKillCoins = 8,
            status = "ONGOING",
            joinedPlayers = 18,
            maxPlayers = 20,
            isJoined = true,
            arenaModeId = ArenaMode.SKIRMISH.id
        ),
        EsportMatchEntity(
            categoryId = EsportCategory.CLASH_SQUAD.id,
            title = "Clash Squad Arena #104",
            mapName = "Molten Dock",
            entryFeeCoins = 40,
            prizePoolCoins = 450,
            perKillCoins = 12,
            status = "UPCOMING",
            joinedPlayers = 6,
            maxPlayers = 8,
            isJoined = false,
            arenaModeId = ArenaMode.INFERNO_BLITZ.id
        ),
        EsportMatchEntity(
            categoryId = EsportCategory.ONE_V_ONE.id,
            title = "1v1 Fire Duel #22",
            mapName = "Ember Pit",
            entryFeeCoins = 25,
            prizePoolCoins = 220,
            perKillCoins = 15,
            status = "ONGOING",
            joinedPlayers = 1,
            maxPlayers = 2,
            isJoined = false,
            arenaModeId = ArenaMode.INFERNO_BLITZ.id
        ),
        EsportMatchEntity(
            categoryId = EsportCategory.TWO_V_TWO.id,
            title = "2v2 Neon Duo #15",
            mapName = "Cyber Core",
            entryFeeCoins = 50,
            prizePoolCoins = 400,
            perKillCoins = 14,
            status = "UPCOMING",
            joinedPlayers = 2,
            maxPlayers = 4,
            isJoined = false,
            arenaModeId = ArenaMode.INFERNO_BLITZ.id
        ),
        EsportMatchEntity(
            categoryId = EsportCategory.FOUR_V_FOUR.id,
            title = "4v4 Squad Siege #07",
            mapName = "Inferno Gate",
            entryFeeCoins = 80,
            prizePoolCoins = 800,
            perKillCoins = 20,
            status = "UPCOMING",
            joinedPlayers = 5,
            maxPlayers = 8,
            isJoined = false,
            arenaModeId = ArenaMode.SURVIVAL_RUSH.id
        ),
        EsportMatchEntity(
            categoryId = EsportCategory.LONE_WOLF.id,
            title = "Lone Wolf Blitz #31",
            mapName = "Crimson Valley",
            entryFeeCoins = 0,
            prizePoolCoins = 180,
            perKillCoins = 10,
            status = "ONGOING",
            joinedPlayers = 9,
            maxPlayers = 12,
            isJoined = false,
            arenaModeId = ArenaMode.SKIRMISH.id
        ),
        EsportMatchEntity(
            categoryId = EsportCategory.FULL_MAP.id,
            title = "Full Map Mega Royale #03",
            mapName = "Solar Ruins",
            entryFeeCoins = 100,
            prizePoolCoins = 1200,
            perKillCoins = 25,
            status = "COMPLETED",
            joinedPlayers = 48,
            maxPlayers = 48,
            isJoined = true,
            arenaModeId = ArenaMode.SURVIVAL_RUSH.id
        )
    )

    private fun buildMissionSet(tier: Int): List<BattleMissionEntity> {
        val scale = tier.coerceAtLeast(1)
        return listOf(
            BattleMissionEntity(
                id = "m_kills",
                title = "Bot Sweeper",
                subtitle = "Defeat ${10 * scale} enemy bots in the arena",
                targetCount = 10 * scale,
                currentProgress = 0,
                rewardCoins = 120 * scale,
                claimed = false,
                missionType = "KILLS"
            ),
            BattleMissionEntity(
                id = "m_coins",
                title = "Coin Harvester",
                subtitle = "Collect ${60 * scale} FireCoins during battles",
                targetCount = 60 * scale,
                currentProgress = 0,
                rewardCoins = 150 * scale,
                claimed = false,
                missionType = "COINS"
            ),
            BattleMissionEntity(
                id = "m_wave",
                title = "Firestorm Survivor",
                subtitle = "Clear at least Wave ${2 + scale} in one match",
                targetCount = 2 + scale,
                currentProgress = 0,
                rewardCoins = 200 * scale,
                claimed = false,
                missionType = "WAVE"
            ),
            BattleMissionEntity(
                id = "m_matches",
                title = "Arena Regular",
                subtitle = "Complete ${3 * scale} FireBattle matches",
                targetCount = 3 * scale,
                currentProgress = 0,
                rewardCoins = 180 * scale,
                claimed = false,
                missionType = "MATCHES"
            )
        )
    }

    fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    fun dailyRewardForStreak(streakDay: Int): Int {
        val normalized = ((streakDay - 1).coerceIn(0, 6)) + 1
        return if (normalized == 7) 500 else 100 + (normalized - 1) * 50
    }

    suspend fun claimDailyCheckIn(): Result<Int> {
        val current = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        val today = currentEpochDay()
        if (current.lastCheckInEpochDay == today) {
            return Result.failure(IllegalStateException("Today's FireCoins already claimed"))
        }
        val nextStreak = if (current.lastCheckInEpochDay == today - 1) {
            (current.dailyStreak % 7) + 1
        } else {
            1
        }
        val reward = dailyRewardForStreak(nextStreak)
        dao.updateProfile(
            current.copy(
                coins = current.coins + reward,
                totalCoinsEarned = current.totalCoinsEarned + reward,
                dailyStreak = nextStreak,
                lastCheckInEpochDay = today
            )
        )
        dao.insertTransaction(
            CoinTransactionEntity(
                title = "Daily Check-In (Day $nextStreak)",
                amount = reward,
                isEarn = true
            )
        )
        return Result.success(reward)
    }

    suspend fun claimLuckyCoinSpin(): Result<Int> {
        val current = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        val today = currentEpochDay()
        if (current.lastSpinEpochDay == today) {
            return Result.failure(IllegalStateException("Today's Lucky Coin Chest already opened"))
        }
        val pool = listOf(75, 100, 125, 150, 200, 300, 500)
        val reward = pool.random()
        dao.updateProfile(
            current.copy(
                coins = current.coins + reward,
                totalCoinsEarned = current.totalCoinsEarned + reward,
                lastSpinEpochDay = today
            )
        )
        dao.insertTransaction(
            CoinTransactionEntity(
                title = "Lucky Coin Chest Bonus",
                amount = reward,
                isEarn = true
            )
        )
        return Result.success(reward)
    }

    suspend fun claimLowBalanceCoinRefill(): Result<Int> {
        val current = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        if (current.coins >= 25) {
            return Result.failure(IllegalStateException("Refill unlocks when balance is below 25 Coins"))
        }
        val refill = 100
        dao.updateProfile(
            current.copy(
                coins = current.coins + refill,
                totalCoinsEarned = current.totalCoinsEarned + refill
            )
        )
        dao.insertTransaction(
            CoinTransactionEntity(
                title = "Free Arena Coin Refill",
                amount = refill,
                isEarn = true
            )
        )
        return Result.success(refill)
    }

    suspend fun claimReferralBonus(inviteCode: String): Result<Int> {
        val cleaned = inviteCode.trim().uppercase()
        if (cleaned.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid invite code (e.g. FIRE2026)"))
        }
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        if (profile.referralClaimed) {
            return Result.failure(IllegalStateException("Welcome referral bonus already claimed"))
        }
        val bonus = 200
        dao.updateProfile(
            profile.copy(
                coins = profile.coins + bonus,
                totalCoinsEarned = profile.totalCoinsEarned + bonus,
                referralClaimed = true
            )
        )
        dao.insertTransaction(
            CoinTransactionEntity(
                title = "Referral Bonus ($cleaned)",
                amount = bonus,
                isEarn = true
            )
        )
        return Result.success(bonus)
    }

    suspend fun joinEsportMatch(matchId: Long): Result<EsportMatchEntity> {
        val match = dao.getEsportMatch(matchId) ?: return Result.failure(IllegalArgumentException("Match not found"))
        if (match.isJoined) return Result.success(match)
        if (match.joinedPlayers >= match.maxPlayers) {
            return Result.failure(IllegalStateException("Match lobby is full"))
        }
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        if (profile.coins < match.entryFeeCoins) {
            return Result.failure(IllegalStateException("Need ${match.entryFeeCoins} FC to join ${match.title}"))
        }
        if (match.entryFeeCoins > 0) {
            dao.updateProfile(profile.copy(coins = profile.coins - match.entryFeeCoins))
            dao.insertTransaction(
                CoinTransactionEntity(
                    title = "Joined: ${match.title}",
                    amount = match.entryFeeCoins,
                    isEarn = false
                )
            )
        }
        val updated = match.copy(
            isJoined = true,
            joinedPlayers = (match.joinedPlayers + 1).coerceAtMost(match.maxPlayers),
            status = if (match.status == "UPCOMING") "ONGOING" else match.status
        )
        dao.upsertEsportMatch(updated)
        return Result.success(updated)
    }

    suspend fun markAllNotificationsRead() {
        dao.markAllNotificationsRead()
    }

    suspend fun claimMission(missionId: String): Result<Int> {
        val missions = dao.getMissionsOnce()
        val target = missions.firstOrNull { it.id == missionId }
            ?: return Result.failure(IllegalArgumentException("Mission not found"))
        if (target.claimed || target.currentProgress < target.targetCount) {
            return Result.failure(IllegalStateException("Mission not ready to claim"))
        }
        val current = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        dao.updateMission(target.copy(claimed = true))
        dao.updateProfile(
            current.copy(
                coins = current.coins + target.rewardCoins,
                totalCoinsEarned = current.totalCoinsEarned + target.rewardCoins,
                xp = current.xp + 75
            )
        )
        dao.insertTransaction(
            CoinTransactionEntity(
                title = "Mission: ${target.title}",
                amount = target.rewardCoins,
                isEarn = true
            )
        )
        return Result.success(target.rewardCoins)
    }

    suspend fun refreshMissionSet(): Result<Unit> {
        val currentMissions = dao.getMissionsOnce()
        if (currentMissions.any { !it.claimed }) {
            return Result.failure(IllegalStateException("Claim all current missions first"))
        }
        val nextTier = ((currentMissions.firstOrNull()?.targetCount ?: 10) / 10).coerceIn(1, 4) + 1
        dao.insertMissions(buildMissionSet(tier = nextTier.coerceAtMost(4)))
        return Result.success(Unit)
    }

    suspend fun startArenaMatch(mode: ArenaMode, waiveFee: Boolean = false): Result<ArenaModeConfigEntity> {
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        val config = dao.getModeConfig(mode.id) ?: ArenaModeConfigEntity(
            modeId = mode.id,
            title = mode.title,
            entryFee = mode.entryFee,
            coinMultiplier = mode.coinMultiplier,
            totalWaves = mode.totalWaves
        )
        if (!waiveFee && profile.coins < config.entryFee) {
            return Result.failure(IllegalStateException("Need ${config.entryFee} FireCoins to enter ${config.title}"))
        }
        if (!waiveFee && config.entryFee > 0) {
            dao.updateProfile(profile.copy(coins = profile.coins - config.entryFee))
            dao.insertTransaction(
                CoinTransactionEntity(
                    title = "${config.title} Entry",
                    amount = config.entryFee,
                    isEarn = false
                )
            )
        }
        return Result.success(config)
    }

    suspend fun recordMatchOutcome(
        mode: ArenaMode,
        wavesCleared: Int,
        kills: Int,
        coinsCollected: Int,
        victory: Boolean,
        durationSeconds: Int
    ): Int {
        val profile = dao.getProfileOnce() ?: return 0
        val config = dao.getModeConfig(mode.id)
        val multiplier = config?.coinMultiplier ?: mode.coinMultiplier
        val title = config?.title ?: mode.title

        val waveBonus = wavesCleared * (15 * multiplier).toInt()
        val victoryBonus = if (victory) (40 * multiplier).toInt() else 0
        val totalEarned = (coinsCollected + waveBonus + victoryBonus).coerceAtLeast(10)
        val xpGain = kills * 12 + wavesCleared * 35 + if (victory) 90 else 20

        dao.updateProfile(
            profile.copy(
                coins = profile.coins + totalEarned,
                totalCoinsEarned = profile.totalCoinsEarned + totalEarned,
                xp = profile.xp + xpGain,
                wins = profile.wins + if (victory) 1 else 0,
                matchesPlayed = profile.matchesPlayed + 1,
                bestWave = maxOf(profile.bestWave, wavesCleared),
                totalKills = profile.totalKills + kills
            )
        )

        dao.insertMatchRecord(
            MatchRecordEntity(
                modeTitle = title,
                wavesCleared = wavesCleared,
                kills = kills,
                coinsEarned = totalEarned,
                victory = victory,
                durationSeconds = durationSeconds
            )
        )

        dao.insertTransaction(
            CoinTransactionEntity(
                title = "$title ${if (victory) "Victory" else "Battle"} Reward",
                amount = totalEarned,
                isEarn = true
            )
        )

        val currentMissions = dao.getMissionsOnce()
        currentMissions.forEach { mission ->
            if (!mission.claimed) {
                val updatedProgress = when (mission.missionType) {
                    "KILLS" -> (mission.currentProgress + kills).coerceAtMost(mission.targetCount)
                    "COINS" -> (mission.currentProgress + totalEarned).coerceAtMost(mission.targetCount)
                    "WAVE" -> maxOf(mission.currentProgress, wavesCleared).coerceAtMost(mission.targetCount)
                    "MATCHES" -> (mission.currentProgress + 1).coerceAtMost(mission.targetCount)
                    else -> mission.currentProgress
                }
                if (updatedProgress != mission.currentProgress) {
                    dao.updateMission(mission.copy(currentProgress = updatedProgress))
                }
            }
        }
        return totalEarned
    }

    suspend fun unlockOrEquipSkin(skinId: String): Result<String> {
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        val skin = dao.getArmoryItem(skinId) ?: return Result.failure(IllegalArgumentException("Skin not found"))
        if (skin.unlocked) {
            dao.updateProfile(profile.copy(equippedSkinId = skin.id))
            return Result.success("${skin.name} equipped")
        }
        if (profile.coins < skin.cost) {
            return Result.failure(IllegalStateException("Need ${skin.cost} FireCoins to unlock ${skin.name}"))
        }
        dao.updateArmoryItem(skin.copy(unlocked = true))
        dao.updateProfile(
            profile.copy(
                coins = profile.coins - skin.cost,
                equippedSkinId = skin.id
            )
        )
        dao.insertTransaction(
            CoinTransactionEntity(
                title = "Unlocked Skin: ${skin.name}",
                amount = skin.cost,
                isEarn = false
            )
        )
        return Result.success("${skin.name} unlocked & equipped!")
    }

    fun gearUpgradeCost(currentLevel: Int): Int = currentLevel * 150

    suspend fun upgradeGear(gearType: GearType): Result<Int> {
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        val currentLevel = when (gearType) {
            GearType.BLASTER -> profile.blasterLevel
            GearType.SHIELD -> profile.shieldLevel
            GearType.MAGNET -> profile.magnetLevel
        }
        if (currentLevel >= gearType.maxLevel) {
            return Result.failure(IllegalStateException("${gearType.title} is already MAX level"))
        }
        val cost = gearUpgradeCost(currentLevel)
        if (profile.coins < cost) {
            return Result.failure(IllegalStateException("Need $cost FireCoins for Lv.${currentLevel + 1}"))
        }
        val nextLevel = currentLevel + 1
        val updated = when (gearType) {
            GearType.BLASTER -> profile.copy(coins = profile.coins - cost, blasterLevel = nextLevel)
            GearType.SHIELD -> profile.copy(coins = profile.coins - cost, shieldLevel = nextLevel)
            GearType.MAGNET -> profile.copy(coins = profile.coins - cost, magnetLevel = nextLevel)
        }
        dao.updateProfile(updated)
        dao.insertTransaction(
            CoinTransactionEntity(
                title = "Upgraded ${gearType.title} Lv.$nextLevel",
                amount = cost,
                isEarn = false
            )
        )
        return Result.success(nextLevel)
    }

    suspend fun updateCallsign(name: String): Result<Unit> {
        val cleaned = name.trim().take(16)
        if (cleaned.length < 3) {
            return Result.failure(IllegalArgumentException("Callsign must be at least 3 characters"))
        }
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        dao.updateProfile(profile.copy(callsign = cleaned))
        return Result.success(Unit)
    }

    private fun hashPassword(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun isValidEmail(email: String): Boolean {
        val atIdx = email.indexOf('@')
        val dotIdx = email.lastIndexOf('.')
        return atIdx > 0 && dotIdx > atIdx + 1 && dotIdx < email.length - 1 && !email.contains(' ')
    }

    suspend fun loginOrRegisterPlayer(
        callsign: String,
        gmail: String,
        gameUid: String,
        password: String,
        isRegisterMode: Boolean
    ): Result<String> {
        val cleanGmail = gmail.trim().lowercase()
        val cleanUid = gameUid.trim().filter { it.isLetterOrDigit() }
        val cleanCallsign = callsign.trim().take(16)

        if (!isValidEmail(cleanGmail)) {
            return Result.failure(IllegalArgumentException("Enter a valid Gmail ID (e.g. name@gmail.com)"))
        }
        if (cleanUid.length < 5 || cleanUid.length > 15) {
            return Result.failure(IllegalArgumentException("Game UID must be 5–15 digits or characters"))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Password must be at least 4 characters"))
        }

        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        val hashed = hashPassword(password)

        if (!isRegisterMode && profile.gmail.isNotBlank() && profile.passwordHash.isNotBlank()) {
            if (profile.gmail.equals(cleanGmail, ignoreCase = true) && profile.passwordHash != hashed) {
                return Result.failure(IllegalArgumentException("Incorrect password for $cleanGmail"))
            }
        }

        val finalCallsign = when {
            cleanCallsign.length >= 3 -> cleanCallsign
            profile.callsign.length >= 3 -> profile.callsign
            else -> cleanGmail.substringBefore('@').take(14).ifBlank { "FireBattle" }
        }

        val referralSuffix = cleanUid.takeLast(4).uppercase().padStart(4, '7')
        val nextReferralCode = if (profile.referralCode == "FIRE-7721") "FIRE-$referralSuffix" else profile.referralCode

        dao.updateProfile(
            profile.copy(
                callsign = finalCallsign,
                gmail = cleanGmail,
                gameUid = cleanUid,
                passwordHash = hashed,
                isLoggedIn = true,
                referralCode = nextReferralCode
            )
        )
        return Result.success("Welcome $finalCallsign (UID: $cleanUid)!")
    }

    suspend fun continueAsGuest(): Result<Unit> {
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        dao.updateProfile(
            profile.copy(
                callsign = profile.callsign.ifBlank { "FireBattle" },
                isLoggedIn = true
            )
        )
        return Result.success(Unit)
    }

    suspend fun updatePlayerIdentity(
        callsign: String,
        gmail: String,
        gameUid: String
    ): Result<Unit> {
        val cleanCallsign = callsign.trim().take(16)
        val cleanGmail = gmail.trim().lowercase()
        val cleanUid = gameUid.trim().filter { it.isLetterOrDigit() }

        if (cleanCallsign.length < 3) {
            return Result.failure(IllegalArgumentException("In-Game Name must be at least 3 characters"))
        }
        if (cleanGmail.isNotEmpty() && !isValidEmail(cleanGmail)) {
            return Result.failure(IllegalArgumentException("Enter a valid Gmail address"))
        }
        if (cleanUid.isNotEmpty() && (cleanUid.length < 5 || cleanUid.length > 15)) {
            return Result.failure(IllegalArgumentException("Game UID must be 5–15 characters"))
        }

        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        dao.updateProfile(
            profile.copy(
                callsign = cleanCallsign,
                gmail = cleanGmail,
                gameUid = cleanUid
            )
        )
        return Result.success(Unit)
    }

    suspend fun logoutAccount(): Result<Unit> {
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        dao.updateProfile(profile.copy(isLoggedIn = false))
        return Result.success(Unit)
    }

    // --- Admin Panel Operations ---

    suspend fun adminAdjustCoins(amount: Int, isGrant: Boolean, reason: String): Result<Int> {
        if (amount <= 0) return Result.failure(IllegalArgumentException("Enter an amount greater than 0"))
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        val note = reason.trim().ifEmpty { if (isGrant) "Admin Coin Grant" else "Admin Coin Adjustment" }
        val newBalance = if (isGrant) {
            profile.coins + amount
        } else {
            (profile.coins - amount).coerceAtLeast(0)
        }
        val actualDelta = if (isGrant) amount else (profile.coins - newBalance)
        dao.updateProfile(
            profile.copy(
                coins = newBalance,
                totalCoinsEarned = if (isGrant) profile.totalCoinsEarned + actualDelta else profile.totalCoinsEarned
            )
        )
        dao.insertTransaction(
            CoinTransactionEntity(
                title = "Admin: $note",
                amount = actualDelta,
                isEarn = isGrant
            )
        )
        return Result.success(newBalance)
    }

    suspend fun adminCreateEsportMatch(
        categoryId: String,
        title: String,
        mapName: String,
        entryFee: Int,
        prizePool: Int,
        status: String
    ): Result<Unit> {
        val cleanTitle = title.trim()
        if (cleanTitle.length < 3) {
            return Result.failure(IllegalArgumentException("Match title must be at least 3 characters"))
        }
        val category = EsportCategory.entries.firstOrNull { it.id == categoryId } ?: EsportCategory.PYRO_ROYALE
        dao.upsertEsportMatch(
            EsportMatchEntity(
                categoryId = category.id,
                title = cleanTitle,
                mapName = mapName.trim().ifEmpty { "Volcanic Core" },
                entryFeeCoins = entryFee.coerceIn(0, 5000),
                prizePoolCoins = prizePool.coerceIn(50, 50000),
                perKillCoins = 15,
                status = status,
                joinedPlayers = 1,
                maxPlayers = 20,
                isJoined = false,
                arenaModeId = category.defaultModeId
            )
        )
        dao.insertNotifications(
            listOf(
                AppNotificationEntity(
                    title = "New Match: $cleanTitle",
                    message = "Entry ${if (entryFee == 0) "Free" else "$entryFee FC"} • Prize Pool $prizePool FC",
                    isRead = false
                )
            )
        )
        return Result.success(Unit)
    }

    suspend fun adminDeleteEsportMatch(matchId: Long) {
        dao.deleteEsportMatch(matchId)
    }

    suspend fun adminUpdateModeConfig(
        modeId: String,
        entryFee: Int,
        coinMultiplier: Float,
        totalWaves: Int
    ): Result<Unit> {
        val existing = dao.getModeConfig(modeId) ?: return Result.failure(IllegalArgumentException("Mode not found"))
        dao.updateModeConfig(
            existing.copy(
                entryFee = entryFee.coerceIn(0, 5000),
                coinMultiplier = coinMultiplier.coerceIn(0.5f, 10f),
                totalWaves = totalWaves.coerceIn(1, 10)
            )
        )
        return Result.success(Unit)
    }

    suspend fun adminCreateMission(
        title: String,
        targetCount: Int,
        rewardCoins: Int,
        missionType: String
    ): Result<Unit> {
        val cleanTitle = title.trim()
        if (cleanTitle.length < 3) {
            return Result.failure(IllegalArgumentException("Mission title must be at least 3 characters"))
        }
        val target = targetCount.coerceIn(1, 5000)
        val reward = rewardCoins.coerceIn(10, 10000)
        val subtitle = when (missionType) {
            "KILLS" -> "Defeat $target enemy bots in the arena"
            "COINS" -> "Collect $target FireCoins in battles"
            "WAVE" -> "Clear at least Wave $target in one match"
            else -> "Complete $target FireBattle matches"
        }
        dao.upsertMission(
            BattleMissionEntity(
                id = "custom_${System.currentTimeMillis()}",
                title = cleanTitle,
                subtitle = subtitle,
                targetCount = target,
                currentProgress = 0,
                rewardCoins = reward,
                claimed = false,
                missionType = missionType
            )
        )
        return Result.success(Unit)
    }

    suspend fun adminDeleteMission(missionId: String) {
        dao.deleteMissionById(missionId)
    }

    suspend fun adminUpdatePin(newPin: String): Result<Unit> {
        val cleaned = newPin.trim()
        if (cleaned.length < 4 || cleaned.length > 8 || !cleaned.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("PIN must be 4-8 digits"))
        }
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        dao.updateProfile(profile.copy(adminPin = cleaned))
        return Result.success(Unit)
    }

    suspend fun adminResetEconomy(): Result<Unit> {
        dao.clearTransactions()
        dao.clearMatchRecords()
        dao.clearMissions()
        dao.clearArmory()
        dao.clearEsportMatches()
        dao.clearNotifications()
        dao.upsertProfile(PlayerProfile())
        ensureInitialized()
        return Result.success(Unit)
    }
}
