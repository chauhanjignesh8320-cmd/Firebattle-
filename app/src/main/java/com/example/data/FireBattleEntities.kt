package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val callsign: String = "FireBattle",
    val gmail: String = "",
    val gameUid: String = "",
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
    val referralCode: String = "FIRE-7721",
    val referralClaimed: Boolean = false,
    val importanceNoticeEnabled: Boolean = true,
    val lastNotificationsReadAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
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

@Keep
@IgnoreExtraProperties
data class ArenaModeConfigEntity(
    val modeId: String = "",
    val title: String = "",
    val entryFee: Int = 0,
    val coinMultiplier: Float = 1f,
    val totalWaves: Int = 3
)

@Keep
@IgnoreExtraProperties
data class EsportMatchEntity(
    @DocumentId val id: String = "",
    val categoryId: String = "",
    val title: String = "",
    val mapName: String = "",
    val entryFeeCoins: Int = 0,
    val prizePoolCoins: Int = 0,
    val perKillCoins: Int = 15,
    val status: String = "UPCOMING", // UPCOMING, ONGOING, COMPLETED
    val joinedPlayers: Int = 0,
    val maxPlayers: Int = 20,
    val arenaModeId: String = "skirmish",
    val visible: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotificationEntity(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val visible: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun createdAtMillis(): Long = createdAt?.toDate()?.time ?: 0L
}

@Keep
@IgnoreExtraProperties
data class ArmoryItemEntity(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val cost: Int = 0,
    val unlocked: Boolean = true,
    val primaryColorHex: Long = 0xFFFF5722,
    val accentColorHex: Long = 0xFFFFB300,
    val bonusLabel: String = "Standard",
    val sortOrder: Int = 0
)

@Keep
@IgnoreExtraProperties
data class CoinTransactionEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val amount: Int = 0,
    val earn: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun timestampMillis(): Long = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class BattleMissionEntity(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val targetCount: Int = 10,
    val currentProgress: Int = 0,
    val rewardCoins: Int = 100,
    val claimed: Boolean = false,
    val missionType: String = "KILLS"
)

@Keep
@IgnoreExtraProperties
data class MatchRecordEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val modeTitle: String = "",
    val wavesCleared: Int = 0,
    val kills: Int = 0,
    val coinsEarned: Int = 0,
    val victory: Boolean = false,
    val durationSeconds: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun timestampMillis(): Long = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val callsign: String = "",
    val gameUid: String = "",
    val totalKills: Int = 0,
    val totalCoinsEarned: Int = 0,
    val matchesPlayed: Int = 0,
    val visible: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JoinedMatchRef(
    @DocumentId val id: String = "",
    val userId: String = "",
    val matchId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralRewardEntity(
    @DocumentId val id: String = "",
    val referrerUid: String = "",
    val referredUid: String = "",
    val referredCallsign: String = "",
    val codeUsed: String = "",
    val rewardCoins: Int = 50,
    val claimedByReferrer: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun timestampMillis(): Long = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class UpiRedeemRequestEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val callsign: String = "",
    val gmail: String = "",
    val upiId: String = "",
    val amountInr: Int = 10,
    val coinsDeducted: Int = 100,
    val status: String = "PENDING", // PENDING, PAID, REJECTED
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun createdAtMillis(): Long = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

enum class GearType(
    val title: String,
    val description: String,
    val maxLevel: Int = 5
) {
    BLASTER("Plasma Blaster", "Increases fire rate & bolt damage in the arena"),
    SHIELD("Ember Armor", "Boosts maximum health & Nova shield protection"),
    MAGNET("Coin Magnet", "Widens automatic Coin pickup radius")
}
