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
    ManagedGameEntry("classic_patti", "Classic Teen Patti", "Teen Patti"),
    ManagedGameEntry("joker_patti", "Joker Teen Patti", "Teen Patti"),
    ManagedGameEntry("ak47_patti", "AK47 Teen Patti", "Teen Patti"),
    ManagedGameEntry("muflis_patti", "Muflis (Lowball)", "Teen Patti"),
    ManagedGameEntry("royal_table", "Royal Table (Boot 50)", "Teen Patti"),
    ManagedGameEntry("vip_table", "VIP Crown (Boot 100)", "Teen Patti"),
    ManagedGameEntry("andar_bahar", "Andar Bahar", "Card Duel"),
    ManagedGameEntry("dragon_tiger", "Dragon vs Tiger", "Card Duel"),
    ManagedGameEntry("high_low", "High-Low Cards", "Card Duel"),
    ManagedGameEntry("sky_flight", "Sky Flight", "Arcade"),
    ManagedGameEntry("royal_spin", "Fortune Spin", "Arcade"),
    ManagedGameEntry("lucky_gems", "Lucky Gems Slot", "Slots"),
    ManagedGameEntry("seven_up_down", "7 Up 7 Down", "Dice")
)

