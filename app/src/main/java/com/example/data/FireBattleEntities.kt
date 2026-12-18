package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfile(
    @PrimaryKey val id: Int = 1,
    val callsign: String = "FireBattle",
    val gmail: String = "",
    val gameUid: String = "",
    val passwordHash: String = "",
    val isLoggedIn: Boolean = false,
    val coins: Int = 0,
    val totalCoinsEarned: Int = 0,
    val xp: Int = 0,
    val wins: Int = 0,
    val matchesPlayed: Int = 0,
    val bestWave: Int = 0,
    val totalKills: Int = 0,
    val dailyStreak: Int = 0,
    val lastCheckInEpochDay: Long = -1L,
    val lastSpinEpochDay: Long = -1L,
    val equippedSkinId: String = "skin_ember",
    val blasterLevel: Int = 1,
    val shieldLevel: Int = 1,
    val magnetLevel: Int = 1,
    val adminPin: String = "1234",
    val referralCode: String = "FIRE-7721",
    val referralClaimed: Boolean = false,
    val importanceNoticeEnabled: Boolean = true
) {
    val rankLevel: Int get() = (xp / 250) + 1
    val rankTitle: String
        get() = when {
            rankLevel >= 12 -> "Apex Phoenix"
            rankLevel >= 8 -> "Inferno Marshal"
            rankLevel >= 5 -> "Solar Striker"
            rankLevel >= 3 -> "Ember Vanguard"
            else -> "Spark Recruit"
        }
}

@Entity(tableName = "arena_mode_configs")
data class ArenaModeConfigEntity(
    @PrimaryKey val modeId: String,
    val title: String,
    val entryFee: Int,
    val coinMultiplier: Float,
    val totalWaves: Int
)

@Entity(tableName = "esport_matches")
data class EsportMatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: String,
    val title: String,
    val mapName: String,
    val entryFeeCoins: Int,
    val prizePoolCoins: Int,
    val perKillCoins: Int,
    val status: String, // UPCOMING, ONGOING, COMPLETED
    val joinedPlayers: Int,
    val maxPlayers: Int,
    val isJoined: Boolean,
    val arenaModeId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_notifications")
data class AppNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "armory_items")
data class ArmoryItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val cost: Int,
    val unlocked: Boolean,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val bonusLabel: String,
    val sortOrder: Int
)

@Entity(tableName = "coin_transactions")
data class CoinTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Int,
    val isEarn: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "battle_missions")
data class BattleMissionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val targetCount: Int,
    val currentProgress: Int,
    val rewardCoins: Int,
    val claimed: Boolean,
    val missionType: String
)

@Entity(tableName = "match_records")
data class MatchRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modeTitle: String,
    val wavesCleared: Int,
    val kills: Int,
    val coinsEarned: Int,
    val victory: Boolean,
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
)
