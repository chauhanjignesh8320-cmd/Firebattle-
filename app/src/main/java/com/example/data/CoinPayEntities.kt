package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val callsign: String = "CoinPay User",
    val gmail: String = "",
    val payHandle: String = "",
    val gameUid: String = "",
    val coins: Int = 0,
    val totalCoinsEarned: Int = 0,
    val dailyStreak: Int = 0,
    val lastCheckInEpochDay: Long = -1L,
    val referralCode: String = "",
    val referralClaimed: Boolean = false,
    val importanceNoticeEnabled: Boolean = true,
    val lastNotificationsReadAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val displayHandle: String
        get() = if (payHandle.isNotBlank()) "$payHandle@coinpay" else ""
}

@Keep
@IgnoreExtraProperties
data class PayHandleEntity(
    @DocumentId val id: String = "",
    val handle: String = "",
    val ownerUid: String = "",
    val displayName: String = "",
    val visible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val displayHandle: String
        get() = "$handle@coinpay"
}

@Keep
@IgnoreExtraProperties
data class CoinTransferEntity(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderHandle: String = "",
    val receiverUid: String = "",
    val receiverName: String = "",
    val receiverHandle: String = "",
    val amount: Int = 0,
    val cashbackCoins: Int = 0,
    val note: String = "",
    val claimedByReceiver: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun createdAtMillis(): Long = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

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
data class BankAccountEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val accountHolderName: String = "",
    val bankName: String = "",
    val accountNumber: String = "",
    val ifscCode: String = "",
    val upiId: String = "",
    val phoneNumber: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val maskedAccount: String
        get() = if (accountNumber.length >= 4) "••••${accountNumber.takeLast(4)}" else accountNumber

    val lastFour: String
        get() = if (accountNumber.length >= 4) accountNumber.takeLast(4) else accountNumber

    val displayBankTitle: String
        get() = if (bankName.isNotBlank() && lastFour.isNotBlank()) "${bankName.trim()} - $lastFour" else bankName.trim()

    val displayPhone: String
        get() {
            val digits = phoneNumber.filter { it.isDigit() }
            return if (digits.length == 10) "+91 ${digits.take(5)} ${digits.takeLast(5)}" else digits
        }

    val summary: String
        get() {
            val shortBank = bankName.trim().take(24).ifBlank { "Bank" }
            return "$shortBank ••${accountNumber.takeLast(4)}"
        }
}

@Keep
@IgnoreExtraProperties
data class ShopPaymentEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val callsign: String = "",
    val gmail: String = "",
    val shopName: String = "",
    val shopUpiId: String = "",
    val amountInr: Int = 0,
    val rewardCoins: Int = 0,
    val txnRef: String = "",
    val upiResponseStatus: String = "SUBMITTED", // SUCCESS, SUBMITTED
    val utrRef: String = "",
    val status: String = "PENDING", // PENDING, CREDITED, REJECTED
    val adminNote: String = "",
    val requestType: String = "SHOP_PAYMENT", // SHOP_PAYMENT, RECHARGE
    val bankSummary: String = "",
    val targetInfo: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun createdAtMillis(): Long = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

data class ParsedShopQr(
    val upiId: String,
    val shopName: String = "",
    val amountInr: Int? = null
)

@Keep
@IgnoreExtraProperties
data class GameConfigEntity(
    @DocumentId val id: String = "games",
    val maintenanceMode: Boolean = false,
    val disabledGames: List<String> = emptyList(),
    val tickerMessage: String = "",
    val starterChips: Int = 1000,
    val refillChips: Int = 500,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isGameEnabled(gameId: String): Boolean = !maintenanceMode && gameId !in disabledGames
}

data class ManagedGameEntry(
    val id: String,
    val title: String,
    val category: String
)

val ManagedGamesCatalog: List<ManagedGameEntry> = listOf(
    ManagedGameEntry("teen_patti", "Teen Patti", "Classic / Joker / AK47 / Muflis"),
    ManagedGameEntry("andar_bahar", "Andar Bahar", "Card Duel"),
    ManagedGameEntry("dragon_tiger", "Dragon vs Tiger", "Card Duel"),
    ManagedGameEntry("high_low", "High-Low Cards", "Card Game"),
    ManagedGameEntry("sky_flight", "Sky Flight", "Arcade"),
    ManagedGameEntry("royal_spin", "Fortune Spin", "Wheel"),
    ManagedGameEntry("lucky_gems", "Lucky Gems", "Slot"),
    ManagedGameEntry("seven_up_down", "7 Up 7 Down", "Dice")
)

@Keep
@IgnoreExtraProperties
data class AdConfigEntity(
    @DocumentId val id: String = "ads",
    val adsEnabled: Boolean = true,
    val bannerEnabled: Boolean = true,
    val interstitialEnabled: Boolean = true,
    val rewardedEnabled: Boolean = true,
    val bannerAdUnitId: String = DEFAULT_TEST_BANNER_ID,
    val interstitialAdUnitId: String = DEFAULT_TEST_INTERSTITIAL_ID,
    val rewardedAdUnitId: String = DEFAULT_TEST_REWARDED_ID,
    val rewardChipsPerAd: Int = 250,
    val interstitialEveryRounds: Int = 3,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val effectiveBannerId: String get() = bannerAdUnitId.trim().ifBlank { DEFAULT_TEST_BANNER_ID }
    val effectiveInterstitialId: String get() = interstitialAdUnitId.trim().ifBlank { DEFAULT_TEST_INTERSTITIAL_ID }
    val effectiveRewardedId: String get() = rewardedAdUnitId.trim().ifBlank { DEFAULT_TEST_REWARDED_ID }
    val isUsingLiveIds: Boolean
        get() = effectiveBannerId != DEFAULT_TEST_BANNER_ID ||
            effectiveInterstitialId != DEFAULT_TEST_INTERSTITIAL_ID ||
            effectiveRewardedId != DEFAULT_TEST_REWARDED_ID

    companion object {
        const val DEFAULT_TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
        const val DEFAULT_TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
        const val DEFAULT_TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"
    }
}


