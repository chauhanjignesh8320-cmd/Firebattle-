package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfile(
    @PrimaryKey val id: Int = 1,
    val callsign: String = "BlazeStriker",
    val coins: Int = 250,
    val totalCoinsEarned: Int = 250,
    val xp: Int = 0,
    val wins: Int = 0,
    val matchesPlayed: Int = 0,
    val bestWave: Int = 0,
    val totalKills: Int = 0,
    val dailyStreak: Int = 0,
    val lastCheckInEpochDay: Long = -1L,
    val equippedSkinId: String = "skin_ember",
    val blasterLevel: Int = 1,
    val shieldLevel: Int = 1,
    val magnetLevel: Int = 1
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
