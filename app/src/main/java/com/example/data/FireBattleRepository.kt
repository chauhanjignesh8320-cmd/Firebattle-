package com.example.data

import com.example.model.ArenaMode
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
    val armoryItems: Flow<List<ArmoryItemEntity>> = dao.observeArmoryItems()
    val transactions: Flow<List<CoinTransactionEntity>> = dao.observeTransactions()
    val missions: Flow<List<BattleMissionEntity>> = dao.observeMissions()
    val matchRecords: Flow<List<MatchRecordEntity>> = dao.observeMatchRecords()

    suspend fun ensureInitialized() {
        val defaultProfile = PlayerProfile()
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
            title = "Welcome Striker Bonus",
            amount = 250,
            isEarn = true
        )
        dao.seedInitialData(defaultProfile, defaultSkins, defaultMissions, welcomeTx)
    }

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

    suspend fun startArenaMatch(mode: ArenaMode): Result<Unit> {
        val profile = dao.getProfileOnce() ?: return Result.failure(IllegalStateException("Profile missing"))
        if (profile.coins < mode.entryFee) {
            return Result.failure(IllegalStateException("Need ${mode.entryFee} FireCoins to enter ${mode.title}"))
        }
        if (mode.entryFee > 0) {
            dao.updateProfile(profile.copy(coins = profile.coins - mode.entryFee))
            dao.insertTransaction(
                CoinTransactionEntity(
                    title = "${mode.title} Entry",
                    amount = mode.entryFee,
                    isEarn = false
                )
            )
        }
        return Result.success(Unit)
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
        val waveBonus = wavesCleared * (15 * mode.coinMultiplier).toInt()
        val victoryBonus = if (victory) (40 * mode.coinMultiplier).toInt() else 0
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
                modeTitle = mode.title,
                wavesCleared = wavesCleared,
                kills = kills,
                coinsEarned = totalEarned,
                victory = victory,
                durationSeconds = durationSeconds
            )
        )

        dao.insertTransaction(
            CoinTransactionEntity(
                title = "${mode.title} ${if (victory) "Victory" else "Battle"} Reward",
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
}
