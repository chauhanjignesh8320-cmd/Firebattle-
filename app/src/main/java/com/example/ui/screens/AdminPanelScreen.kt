package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BankAccountEntity
import com.example.data.CoinPayRepository
import com.example.data.ShopPaymentEntity
import com.example.data.UpiRedeemRequestEntity
import com.example.data.UserProfile
import com.example.ui.CoinPayUiState
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.NaviEmerald
import com.example.ui.theme.NaviPurple

private val ConsoleBg = Color(0xFF0E111B)
private val ConsoleSurface = Color(0xFF171B2A)
private val ConsoleCard = Color(0xFF1E2336)
private val ConsoleTextPrimary = Color(0xFFF3F4F6)
private val ConsoleTextSecondary = Color(0xFF9CA3AF)

private enum class AdminTab(val label: String, val icon: ImageVector) {
    SHOP_PAYS("Requests", Icons.Default.SwapHoriz),
    DEPOSITS("Deposits", Icons.Default.AddCircle),
    WITHDRAW("Withdraw", Icons.Default.AccountBalanceWallet),
    USERS("Users", Icons.Default.People),
    SETTINGS("Settings", Icons.Default.Settings)
}

@Composable
fun AdminPanelScreen(
    uiState: CoinPayUiState,
    onBackToPlayer: () -> Unit,
    onAdjustUserCoins: (targetUserId: String, amount: Int, isGrant: Boolean, reason: String) -> Unit,
    onProcessShopPayment: (paymentId: String, approveCredit: Boolean, customRewardCoins: Int?, note: String) -> Unit,
    onProcessUpiRedeem: (redeemId: String, approvePaid: Boolean, note: String) -> Unit,
    onPublishAnnouncement: (title: String, message: String) -> Unit,
    onLogout: () -> Unit
) {
    BackHandler { onBackToPlayer() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var adjustTargetUser by remember { mutableStateOf<UserProfile?>(null) }
    var adjustDefaultGrant by remember { mutableStateOf(true) }
    var giveCoinsRequest by remember { mutableStateOf<ShopPaymentEntity?>(null) }

    val pendingWithdrawCount = uiState.adminUpiRedeems.count { it.status == "PENDING" }
    val pendingShopCount = uiState.adminShopPayments.count { it.status == "PENDING" }

    Scaffold(
        containerColor = ConsoleBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(color = ConsoleSurface, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "COINPAY",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Admin Console",
                            style = MaterialTheme.typography.labelSmall,
                            color = CoinGold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = ConsoleBg,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(modifier = Modifier.padding(3.dp)) {
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onBackToPlayer() }
                                        .padding(horizontal = 12.dp)
                                        .testTag("admin_toggle_player"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Player",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ConsoleTextSecondary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .background(NaviPurple, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp)
                                        .testTag("admin_toggle_admin"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Admin",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = onLogout,
                            modifier = Modifier.testTag("admin_logout_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign out",
                                tint = DangerRed
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = ConsoleSurface,
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {
                AdminTab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = when {
                                    tab == AdminTab.WITHDRAW && pendingWithdrawCount > 0 -> "UPI ($pendingWithdrawCount)"
                                    tab == AdminTab.SHOP_PAYS && pendingShopCount > 0 -> "Req ($pendingShopCount)"
                                    else -> tab.label
                                },
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = NaviEmerald,
                            indicatorColor = NaviPurple,
                            unselectedIconColor = ConsoleTextSecondary,
                            unselectedTextColor = ConsoleTextSecondary
                        ),
                        modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ConsoleBg)
        ) {
            when (AdminTab.entries[selectedTab]) {
                AdminTab.SHOP_PAYS -> AdminShopPaymentsTab(
                    payments = uiState.adminShopPayments,
                    bankAccounts = uiState.adminBankAccounts,
                    onOpenGiveCoins = { giveCoinsRequest = it },
                    onProcess = onProcessShopPayment
                )
                AdminTab.DEPOSITS -> AdminUsersTab(
                    users = uiState.allUsersForAdmin,
                    bankAccounts = uiState.adminBankAccounts,
                    title = "Credit Coins (Deposits)",
                    subtitle = "Tap any user to add Coins with a custom note.",
                    onPickUser = { user, _ ->
                        adjustTargetUser = user
                        adjustDefaultGrant = true
                    },
                    creditOnly = true
                )
                AdminTab.WITHDRAW -> AdminWithdrawTab(
                    requests = uiState.adminUpiRedeems,
                    bankAccounts = uiState.adminBankAccounts,
                    onProcess = onProcessUpiRedeem
                )
                AdminTab.USERS -> AdminUsersTab(
                    users = uiState.allUsersForAdmin,
                    bankAccounts = uiState.adminBankAccounts,
                    title = "Manage Users",
                    subtitle = "Total registered: ${uiState.allUsersForAdmin.size}",
                    onPickUser = { user, grant ->
                        adjustTargetUser = user
                        adjustDefaultGrant = grant
                    },
                    creditOnly = false
                )
                AdminTab.SETTINGS -> AdminBroadcastTab(onPublishAnnouncement = onPublishAnnouncement)
            }
        }
    }

    giveCoinsRequest?.let { req ->
        GiveCoinsDialog(
            request = req,
            bank = uiState.adminBankAccounts[req.userId],
            onDismiss = { giveCoinsRequest = null },
            onConfirm = { coins, note ->
                onProcessShopPayment(req.id, true, coins, note)
                giveCoinsRequest = null
            }
        )
    }

    adjustTargetUser?.let { target ->
        AdjustCoinsDialog(
            user = target,
            initialIsGrant = adjustDefaultGrant,
            onDismiss = { adjustTargetUser = null },
            onConfirm = { amount, isGrant, reason ->
                onAdjustUserCoins(target.userId, amount, isGrant, reason)
                adjustTargetUser = null
            }
        )
    }
}

@Composable
private fun AdminShopPaymentsTab(
    payments: List<ShopPaymentEntity>,
    bankAccounts: Map<String, BankAccountEntity>,
    onOpenGiveCoins: (ShopPaymentEntity) -> Unit,
    onProcess: (paymentId: String, approveCredit: Boolean, customRewardCoins: Int?, note: String) -> Unit
) {
    val totalInr = payments.filter { it.status != "REJECTED" }.sumOf { it.amountInr }
    val totalCoins = payments.filter { it.status == "CREDITED" }.sumOf { it.rewardCoins }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ConsoleStatCard("Requests", "${payments.size}", NaviPurple, Modifier.weight(1f))
                ConsoleStatCard("Total ₹", "₹$totalInr", NaviEmerald, Modifier.weight(1f))
                ConsoleStatCard("Given C", "$totalCoins C", CoinGold, Modifier.weight(1f))
            }
        }
        if (payments.isEmpty()) {
            item {
                ConsoleEmptyCard("No Shop Payment or Recharge requests yet.")
            }
        } else {
            items(payments, key = { it.id }) { pay ->
                val isRecharge = pay.requestType == "RECHARGE"
                val bank = bankAccounts[pay.userId]
                Card(
                    colors = CardDefaults.cardColors(containerColor = ConsoleCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = if (isRecharge) NaviPurple.copy(alpha = 0.35f) else NaviEmerald.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (isRecharge) "RECHARGE" else "SHOP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isRecharge) Color(0xFFD8C8FF) else NaviEmerald,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (pay.upiResponseStatus == "SUCCESS") {
                                    Surface(
                                        color = NaviEmerald.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "UPI OK",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NaviEmerald,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                color = when (pay.status) {
                                    "CREDITED" -> NaviEmerald.copy(alpha = 0.2f)
                                    "REJECTED" -> DangerRed.copy(alpha = 0.2f)
                                    else -> CoinGold.copy(alpha = 0.2f)
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = pay.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (pay.status) {
                                        "CREDITED" -> NaviEmerald
                                        "REJECTED" -> DangerRed
                                        else -> CoinGold
                                    },
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "${pay.callsign} → ${pay.shopName} • ₹${pay.amountInr}",
                            style = MaterialTheme.typography.titleSmall,
                            color = ConsoleTextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append(pay.targetInfo.ifBlank { pay.shopUpiId }.ifBlank { "No target" })
                                append(" • Est: ${pay.rewardCoins} C")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ConsoleTextSecondary
                        )

                        // Linked Bank Account summary for Admin verification
                        Surface(
                            color = ConsoleSurface,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = if (bank != null) NaviEmerald else DangerRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (bank != null) {
                                        buildString {
                                            append("${bank.bankName} • ${bank.accountNumber} • ${bank.ifscCode}")
                                            if (bank.displayPhone.isNotBlank()) append(" • ${bank.displayPhone}")
                                        }
                                    } else {
                                        pay.bankSummary.ifBlank { "No linked bank account" }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (bank != null) ConsoleTextPrimary else DangerRed,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (pay.utrRef.isNotBlank()) {
                            Text(
                                text = "UTR / Ref: ${pay.utrRef}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoinGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (pay.adminNote.isNotBlank()) {
                            Text(
                                text = "Note: ${pay.adminNote}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ConsoleTextSecondary
                            )
                        }

                        if (pay.status == "PENDING") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onOpenGiveCoins(pay) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NaviEmerald),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .height(48.dp)
                                        .testTag("admin_give_coins_btn_${pay.id}")
                                ) {
                                    Text("Give Coins (${pay.rewardCoins}C)", maxLines = 1)
                                }
                                Button(
                                    onClick = { onProcess(pay.id, false, null, "Rejected • Not verified") },
                                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                                    modifier = Modifier
                                        .weight(0.7f)
                                        .height(48.dp)
                                ) {
                                    Text("Reject", maxLines = 1)
                                }
                            }
                        } else if (pay.status == "CREDITED") {
                            OutlinedButton(
                                onClick = { onProcess(pay.id, false, null, "Revoked by Admin") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Revoke & Cut ${pay.rewardCoins} Coins", color = DangerRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminWithdrawTab(
    requests: List<UpiRedeemRequestEntity>,
    bankAccounts: Map<String, BankAccountEntity>,
    onProcess: (redeemId: String, approvePaid: Boolean, note: String) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "UPI Redeem Requests (${requests.size})",
                style = MaterialTheme.typography.titleMedium,
                color = ConsoleTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        if (requests.isEmpty()) {
            item { ConsoleEmptyCard("No UPI redemption requests yet.") }
        } else {
            items(requests, key = { it.id }) { req ->
                val isPending = req.status == "PENDING"
                val bank = bankAccounts[req.userId]
                Card(
                    colors = CardDefaults.cardColors(containerColor = ConsoleCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${req.callsign} • ₹${req.amountInr}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ConsoleTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${req.upiId} (${req.coinsDeducted} Coins)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ConsoleTextSecondary
                                )
                                Text(
                                    text = bank?.let { "Bank: ${it.summary}" } ?: "No Bank Linked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (bank != null) NaviEmerald else ConsoleTextSecondary
                                )
                            }
                            Surface(
                                color = when (req.status) {
                                    "PAID" -> NaviEmerald.copy(alpha = 0.2f)
                                    "REJECTED" -> DangerRed.copy(alpha = 0.2f)
                                    else -> CoinGold.copy(alpha = 0.2f)
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = req.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (req.status) {
                                        "PAID" -> NaviEmerald
                                        "REJECTED" -> DangerRed
                                        else -> CoinGold
                                    },
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (isPending) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { copyToClipboard(context, "UPI ID", req.upiId) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy UPI", color = ConsoleTextPrimary, maxLines = 1)
                                }
                                Button(
                                    onClick = {
                                        val upiUri = Uri.Builder()
                                            .scheme("upi")
                                            .authority("pay")
                                            .appendQueryParameter("pa", req.upiId)
                                            .appendQueryParameter("pn", req.callsign)
                                            .appendQueryParameter("am", req.amountInr.toString())
                                            .appendQueryParameter("cu", "INR")
                                            .appendQueryParameter("tn", "CoinPay Redeem")
                                            .build()
                                        try {
                                            context.startActivity(
                                                Intent.createChooser(
                                                    Intent(Intent.ACTION_VIEW, upiUri),
                                                    "Pay via UPI App"
                                                )
                                            )
                                        } catch (_: Exception) {
                                            Toast.makeText(context, "No UPI app found on device", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NaviPurple),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text("Pay UPI", maxLines = 1)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onProcess(req.id, true, "Paid ₹${req.amountInr} via UPI") },
                                    colors = ButtonDefaults.buttonColors(containerColor = NaviEmerald),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Mark Paid", maxLines = 1)
                                }
                                Button(
                                    onClick = { onProcess(req.id, false, "Rejected • Coins refunded") },
                                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reject", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersTab(
    users: List<UserProfile>,
    bankAccounts: Map<String, BankAccountEntity>,
    title: String,
    subtitle: String,
    creditOnly: Boolean,
    onPickUser: (UserProfile, Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(users, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) users
        else users.filter {
            it.callsign.lowercase().contains(q) ||
                it.gmail.lowercase().contains(q) ||
                it.payHandle.lowercase().contains(q)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ConsoleTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ConsoleTextSecondary
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search name, email, or @coinpay") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ConsoleTextPrimary,
                        unfocusedTextColor = ConsoleTextPrimary,
                        focusedLabelColor = NaviEmerald,
                        unfocusedLabelColor = ConsoleTextSecondary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        items(filtered, key = { it.userId }) { user ->
            val bank = bankAccounts[user.userId]
            Card(
                colors = CardDefaults.cardColors(containerColor = ConsoleCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.callsign,
                            style = MaterialTheme.typography.titleSmall,
                            color = ConsoleTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = user.displayHandle.ifBlank { user.gmail },
                            style = MaterialTheme.typography.bodySmall,
                            color = ConsoleTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${user.coins} Coins (${CoinPayRepository.formatInrFromCoins(user.coins)})",
                            style = MaterialTheme.typography.labelMedium,
                            color = CoinGold
                        )
                        Text(
                            text = bank?.let { "Bank: ${it.summary}" } ?: "No Bank Linked",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (bank != null) NaviEmerald else ConsoleTextSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { onPickUser(user, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = NaviEmerald),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("+Add")
                        }
                        if (!creditOnly) {
                            Button(
                                onClick = { onPickUser(user, false) },
                                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("-Cut")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminBroadcastTab(
    onPublishAnnouncement: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(NaviPurple, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Campaign, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Broadcast Announcement",
                    style = MaterialTheme.typography.titleMedium,
                    color = ConsoleTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Visible to all CoinPay users inside Notices.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ConsoleTextSecondary
                )
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { if (it.length <= 80) title = it },
            label = { Text("Notice Title") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ConsoleTextPrimary,
                unfocusedTextColor = ConsoleTextPrimary,
                focusedLabelColor = NaviEmerald,
                unfocusedLabelColor = ConsoleTextSecondary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = message,
            onValueChange = { if (it.length <= 400) message = it },
            label = { Text("Message") },
            minLines = 3,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ConsoleTextPrimary,
                unfocusedTextColor = ConsoleTextPrimary,
                focusedLabelColor = NaviEmerald,
                unfocusedLabelColor = ConsoleTextSecondary
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                onPublishAnnouncement(title, message)
                title = ""
                message = ""
            },
            enabled = title.trim().length >= 2 && message.trim().length >= 2,
            colors = ButtonDefaults.buttonColors(containerColor = NaviEmerald),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("admin_publish_notice_btn")
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Send Announcement")
        }
    }
}

@Composable
private fun AdjustCoinsDialog(
    user: UserProfile,
    initialIsGrant: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (amount: Int, isGrant: Boolean, reason: String) -> Unit
) {
    var amountText by remember { mutableStateOf("100") }
    var reasonText by remember { mutableStateOf("") }
    var isGrant by remember { mutableStateOf(initialIsGrant) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ConsoleCard,
        title = {
            Text(
                text = if (isGrant) "Add Coins to ${user.callsign}" else "Deduct Coins from ${user.callsign}",
                color = ConsoleTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Current Balance: ${user.coins} Coins",
                    color = CoinGold,
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { if (it.all { ch -> ch.isDigit() }) amountText = it },
                    label = { Text("Amount (Coins)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ConsoleTextPrimary,
                        unfocusedTextColor = ConsoleTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reasonText,
                    onValueChange = { reasonText = it },
                    label = { Text("Reason / Note") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ConsoleTextPrimary,
                        unfocusedTextColor = ConsoleTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toIntOrNull() ?: 0
                    if (amt > 0) onConfirm(amt, isGrant, reasonText)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isGrant) NaviEmerald else DangerRed
                )
            ) {
                Text(if (isGrant) "Credit" else "Deduct")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ConsoleTextSecondary)
            }
        }
    )
}

@Composable
private fun GiveCoinsDialog(
    request: ShopPaymentEntity,
    bank: BankAccountEntity?,
    onDismiss: () -> Unit,
    onConfirm: (coins: Int, note: String) -> Unit
) {
    var coinsText by remember(request.id) { mutableStateOf(request.rewardCoins.coerceAtLeast(10).toString()) }
    var noteText by remember(request.id) { mutableStateOf("Verified ${if (request.requestType == "RECHARGE") "Recharge" else "Shop Pay"}") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ConsoleCard,
        title = {
            Text(
                text = "Give Coins to ${request.callsign}",
                color = ConsoleTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${if (request.requestType == "RECHARGE") "RECHARGE" else "SHOP PAY"} • ${request.shopName} • ₹${request.amountInr}",
                    color = CoinGold,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (bank != null) {
                    Text(
                        text = "Bank: ${bank.bankName} • ${bank.accountNumber} (${bank.ifscCode})",
                        color = NaviEmerald,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                if (request.utrRef.isNotBlank()) {
                    Text(
                        text = "UTR: ${request.utrRef}",
                        color = ConsoleTextSecondary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                OutlinedTextField(
                    value = coinsText,
                    onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) coinsText = it },
                    label = { Text("Coins to Give (0–5000)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ConsoleTextPrimary,
                        unfocusedTextColor = ConsoleTextPrimary,
                        focusedLabelColor = NaviEmerald,
                        unfocusedLabelColor = ConsoleTextSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_give_coins_input")
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 120) noteText = it },
                    label = { Text("Admin Note") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ConsoleTextPrimary,
                        unfocusedTextColor = ConsoleTextPrimary,
                        focusedLabelColor = NaviEmerald,
                        unfocusedLabelColor = ConsoleTextSecondary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val coins = coinsText.toIntOrNull()?.coerceIn(0, 5000) ?: 0
                    if (coins > 0) onConfirm(coins, noteText.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = NaviEmerald),
                modifier = Modifier.testTag("admin_confirm_give_coins_btn")
            ) {
                Text("Give Coins")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ConsoleTextSecondary)
            }
        }
    )
}

@Composable
private fun ConsoleStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ConsoleCard,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ConsoleTextSecondary
            )
        }
    }
}

@Composable
private fun ConsoleEmptyCard(text: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ConsoleCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            color = ConsoleTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(20.dp)
        )
    }
}
