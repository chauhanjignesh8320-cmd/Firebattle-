package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppNotificationEntity
import com.example.data.CoinPayRepository
import com.example.data.CoinTransferEntity
import com.example.data.PayHandleEntity
import com.example.ui.CoinPayUiState
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDeep
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NaviEmerald
import com.example.ui.theme.NaviEmeraldDark
import com.example.ui.theme.NaviEmeraldSoft
import com.example.ui.theme.NaviPurple
import com.example.ui.theme.NaviPurpleDark
import com.example.ui.theme.NaviPurpleSoft
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SurfaceWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: CoinPayUiState,
    onPayFriend: (handleSlug: String?) -> Unit,
    onOpenMyQr: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAdmin: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onMarkNotificationsRead: () -> Unit
) {
    val context = LocalContext.current
    var showNotifications by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                HomeHeaderSection(
                    uiState = uiState,
                    onCopyHandle = {
                        val handle = uiState.profile.displayHandle
                        if (handle.isNotBlank()) {
                            copyToClipboard(context, "CoinPay ID", handle)
                        }
                    },
                    onOpenAdmin = onOpenAdmin,
                    onOpenNotifications = {
                        showNotifications = true
                        onMarkNotificationsRead()
                    },
                    onSendCoins = { onPayFriend(null) },
                    onOpenWallet = onOpenWallet
                )
            }

            item {
                QuickActionsSection(
                    onPayFriend = { onPayFriend(null) },
                    onOpenMyQr = onOpenMyQr,
                    onOpenWallet = onOpenWallet,
                    onOpenRewards = onOpenRewards
                )
            }

            item {
                DailyRewardBannerCard(
                    canClaim = uiState.canClaimDailyBonus,
                    streak = uiState.profile.dailyStreak,
                    onClaim = onClaimDailyBonus,
                    onOpenRewards = onOpenRewards
                )
            }

            if (uiState.otherPayHandles.isNotEmpty()) {
                item {
                    PeopleStripSection(
                        handles = uiState.otherPayHandles.take(12),
                        onSelectHandle = { onPayFriend(it.handle) },
                        onSeeAll = { onPayFriend(null) }
                    )
                }
            }

            item {
                RecentTransfersSection(
                    currentUserId = uiState.profile.userId,
                    transfers = uiState.transfers.take(4),
                    onSeeAll = onOpenHistory,
                    onPayNow = { onPayFriend(null) }
                )
            }
        }
    }

    if (showNotifications) {
        NotificationsDialog(
            notifications = uiState.notifications,
            onDismiss = { showNotifications = false }
        )
    }
}

@Composable
private fun HomeHeaderSection(
    uiState: CoinPayUiState,
    onCopyHandle: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSendCoins: () -> Unit,
    onOpenWallet: () -> Unit
) {
    val inrValue = CoinPayRepository.formatInrFromCoins(uiState.profile.coins)
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .background(
                    Brush.verticalGradient(listOf(NaviPurpleDark, NaviPurple)),
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_coinpay_icon_1797683256618),
                        contentDescription = stringResource(R.string.cd_coinpay_logo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hi, ${uiState.profile.callsign}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.isAdmin) {
                        IconButton(
                            onClick = onOpenAdmin,
                            modifier = Modifier.testTag("home_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Open Admin Console",
                                tint = CoinGold
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.unreadNotificationsCount > 0) {
                                    Badge(
                                        containerColor = CoinGold,
                                        contentColor = InkPrimary
                                    ) {
                                        Text("${uiState.unreadNotificationsCount}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications),
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            if (uiState.profile.displayHandle.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .clickable { onCopyHandle() }
                        .testTag("home_copy_handle_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ID: ${uiState.profile.displayHandle}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy CoinPay ID",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CoinPay Wallet Balance",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MonetizationOn,
                                    contentDescription = null,
                                    tint = CoinGold,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${uiState.profile.coins}",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Coins",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkSecondary
                                )
                            }
                        }
                        Surface(
                            color = NaviEmeraldSoft,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = inrValue,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = NaviEmeraldDark,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "10 Coins = ₹1",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NaviEmeraldDark
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSendCoins,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NaviPurple,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_send_coins_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Send Coins", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenWallet,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NaviEmeraldDark),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_redeem_upi_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("UPI Redeem", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionsSection(
    onPayFriend: () -> Unit,
    onOpenMyQr: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenRewards: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickActionTile(
                    icon = Icons.AutoMirrored.Filled.Send,
                    label = "Pay Friend",
                    tint = NaviPurple,
                    bg = NaviPurpleSoft,
                    testTag = "quick_action_pay",
                    onClick = onPayFriend
                )
                QuickActionTile(
                    icon = Icons.Default.QrCode2,
                    label = "My QR",
                    tint = NaviEmeraldDark,
                    bg = NaviEmeraldSoft,
                    testTag = "quick_action_qr",
                    onClick = onOpenMyQr
                )
                QuickActionTile(
                    icon = Icons.Default.AccountBalanceWallet,
                    label = "UPI Cash",
                    tint = Color(0xFF1D4ED8),
                    bg = Color(0xFFDBEAFE),
                    testTag = "quick_action_upi",
                    onClick = onOpenWallet
                )
                QuickActionTile(
                    icon = Icons.Default.CardGiftcard,
                    label = "Refer +50",
                    tint = CoinGoldDeep,
                    bg = CoinGoldSoft,
                    testTag = "quick_action_refer",
                    onClick = onOpenRewards
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(bg, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DailyRewardBannerCard(
    canClaim: Boolean,
    streak: Int,
    onClaim: () -> Unit,
    onOpenRewards: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onOpenRewards() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_coinpay_rewards_banner_1797683260039),
                contentDescription = stringResource(R.string.cd_rewards_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                NaviPurpleDark.copy(alpha = 0.92f),
                                NaviPurple.copy(alpha = 0.72f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = CoinGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (streak > 0) "Daily Streak: Day $streak" else "Earn 5% Cashback",
                        style = MaterialTheme.typography.labelMedium,
                        color = CoinGold
                    )
                }
                Column {
                    Text(
                        text = "Send Coins & Earn Rewards",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = if (canClaim) onClaim else onOpenRewards,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canClaim) NaviEmerald else Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_daily_reward_btn")
                    ) {
                        Text(
                            text = if (canClaim) "Claim Daily Coins" else "Refer & Earn 50 Coins",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PeopleStripSection(
    handles: List<PayHandleEntity>,
    onSelectHandle: (PayHandleEntity) -> Unit,
    onSeeAll: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "People on CoinPay",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onSeeAll) {
                Text("Pay Any ID", color = NaviPurple)
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(handles, key = { it.handle }) { person ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(68.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectHandle(person) }
                        .padding(vertical = 4.dp)
                ) {
                    val initials = person.displayName
                        .split(" ")
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .joinToString("")
                        .ifBlank { "C" }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(NaviPurpleSoft, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleSmall,
                            color = NaviPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = person.displayName.substringBefore(" "),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentTransfersSection(
    currentUserId: String,
    transfers: List<CoinTransferEntity>,
    onSeeAll: () -> Unit,
    onPayNow: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Coin Transfers",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onSeeAll) {
                Text("View All", color = NaviPurple)
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = NaviPurple,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (transfers.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No transfers yet",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Send Coins to any @coinpay friend and earn 5% instant cashback!",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onPayNow,
                        colors = ButtonDefaults.buttonColors(containerColor = NaviEmerald),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Send First Transfer")
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    transfers.forEachIndexed { index, transfer ->
                        val isSent = transfer.senderUid == currentUserId
                        val peerName = if (isSent) transfer.receiverName else transfer.senderName
                        val peerHandle = if (isSent) "${transfer.receiverHandle}@coinpay" else "${transfer.senderHandle}@coinpay"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (isSent) DangerRedSoft else NaviEmeraldSoft,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isSent) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                    contentDescription = if (isSent) "Sent" else "Received",
                                    tint = if (isSent) DangerRed else NaviEmeraldDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = peerName.ifBlank { "CoinUser" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = peerHandle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isSent) "-${transfer.amount}" else "+${transfer.amount}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSent) DangerRed else NaviEmeraldDark,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isSent && transfer.cashbackCoins > 0) {
                                    Text(
                                        text = "+${transfer.cashbackCoins} CB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CoinGoldDeep
                                    )
                                } else {
                                    Text(
                                        text = formatShortTime(transfer.createdAtMillis()),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                        if (index < transfers.lastIndex) {
                            HorizontalDivider(
                                color = OutlineMist,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsDialog(
    notifications: List<AppNotificationEntity>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = {
            Text(
                text = "Notices & Offers",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (notifications.isEmpty()) {
                Text(
                    text = "You're all caught up! No new announcements right now.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    notifications.take(8).forEach { notice ->
                        Surface(
                            color = CanvasBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = notice.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NaviPurple,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = notice.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkPrimary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = NaviPurple)
            ) {
                Text("Close")
            }
        }
    )
}

internal fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied!", Toast.LENGTH_SHORT).show()
}

internal fun formatShortTime(millis: Long): String {
    if (millis <= 0L) return ""
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))
}
