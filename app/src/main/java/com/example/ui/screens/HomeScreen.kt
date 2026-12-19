package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppNotificationEntity
import com.example.data.CoinPayRepository
import com.example.data.PayHandleEntity
import com.example.ui.CoinPayUiState
import com.example.ui.theme.AvatarBlue
import com.example.ui.theme.AvatarIndigo
import com.example.ui.theme.AvatarOrange
import com.example.ui.theme.AvatarTeal
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDeep
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.DangerRed
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NaviEmerald
import com.example.ui.theme.NaviEmeraldDark
import com.example.ui.theme.NaviEmeraldSoft
import com.example.ui.theme.NaviForestIcon
import com.example.ui.theme.NaviHeroBottom
import com.example.ui.theme.NaviHeroTop
import com.example.ui.theme.NaviMintCircle
import com.example.ui.theme.NaviPlum
import com.example.ui.theme.NaviPurple
import com.example.ui.theme.NaviPurpleSoft
import com.example.ui.theme.NaviReferChipBg
import com.example.ui.theme.NaviReferChipBorder
import com.example.ui.theme.NaviReminderBg
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SurfaceWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SuggestedAvatarColors = listOf(AvatarOrange, AvatarIndigo, AvatarBlue, AvatarTeal)

@Composable
fun HomeScreen(
    uiState: CoinPayUiState,
    onPayFriend: (handleSlug: String?) -> Unit,
    onScanShopQr: () -> Unit,
    onOpenBank: () -> Unit,
    onOpenRecharge: () -> Unit,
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
    var showBalanceDialog by remember { mutableStateOf(false) }
    var showReminderBanner by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = if (showReminderBanner) 86.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Pastel Lavender Navi-Style Hero Header
            item {
                NaviHeroBanner(
                    uiState = uiState,
                    onProfileClick = {
                        if (uiState.isAdmin) onOpenAdmin()
                        else if (uiState.profile.displayHandle.isNotBlank()) {
                            copyToClipboard(context, "CoinPay ID", uiState.profile.displayHandle)
                        }
                    },
                    onCoinsClick = { showBalanceDialog = true },
                    onNotificationsClick = {
                        showNotifications = true
                        onMarkNotificationsRead()
                    },
                    onPayNowClick = onScanShopQr
                )
            }

            // 2. Full-width Deep Plum "Scan & pay" CTA Pill
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Button(
                        onClick = onScanShopQr,
                        shape = RoundedCornerShape(32.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NaviPlum,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("home_scan_pay_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Scan shop QR & pay",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3. Four Circular Mint-Green Quick Action Icons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top
                ) {
                    MintQuickAction(
                        icon = if (uiState.hasBankAccount) Icons.Default.CheckCircle else Icons.Default.AccountBalance,
                        label = if (uiState.hasBankAccount) "Bank\nlinked ✓" else "Add\nbank",
                        testTag = "quick_action_bank",
                        onClick = onOpenBank,
                        modifier = Modifier.weight(1f)
                    )
                    MintQuickAction(
                        icon = Icons.Default.QrCodeScanner,
                        label = "Shop\npay",
                        testTag = "quick_action_pay",
                        onClick = onScanShopQr,
                        modifier = Modifier.weight(1f)
                    )
                    MintQuickAction(
                        icon = Icons.Default.PhoneAndroid,
                        label = "Recharge\n& bills",
                        testTag = "quick_action_recharge",
                        onClick = onOpenRecharge,
                        modifier = Modifier.weight(1f)
                    )
                    MintQuickAction(
                        icon = Icons.Default.AccountBalanceWallet,
                        label = "UPI\nredeem",
                        testTag = "quick_action_upi",
                        onClick = onOpenWallet,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Compact Action Pills Row (Bank | Copy ID | Share -> +50C | Balance)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        CompactActionPill(
                            icon = if (uiState.hasBankAccount) Icons.Default.CheckCircle else Icons.Default.AccountBalance,
                            text = if (uiState.hasBankAccount) uiState.bankAccount?.summary.orEmpty().ifBlank { "Bank Linked" } else "Add Bank",
                            bgColor = if (uiState.hasBankAccount) NaviEmeraldSoft else CoinGoldSoft,
                            borderColor = if (uiState.hasBankAccount) NaviEmerald.copy(alpha = 0.4f) else CoinGold,
                            textColor = if (uiState.hasBankAccount) NaviEmeraldDark else CoinGoldDeep,
                            onClick = onOpenBank,
                            testTag = "chip_my_bank"
                        )
                    }
                    item {
                        CompactActionPill(
                            icon = Icons.Default.ContentCopy,
                            text = "Copy ID",
                            onClick = {
                                val handle = uiState.profile.displayHandle
                                if (handle.isNotBlank()) {
                                    copyToClipboard(context, "CoinPay ID", handle)
                                }
                            },
                            testTag = "chip_copy_id"
                        )
                    }
                    item {
                        CompactActionPill(
                            icon = Icons.AutoMirrored.Filled.Send,
                            text = "Share → +${CoinPayRepository.REFERRAL_REWARD_COINS}C",
                            bgColor = NaviReferChipBg,
                            borderColor = NaviReferChipBorder,
                            textColor = NaviPlum,
                            onClick = onOpenRewards,
                            testTag = "chip_refer_share"
                        )
                    }
                    item {
                        CompactActionPill(
                            icon = Icons.Outlined.AccountBalanceWallet,
                            text = "Balance",
                            onClick = { showBalanceDialog = true },
                            testTag = "chip_check_balance"
                        )
                    }
                }
            }

            // 5. "Next for you" Carousel Section
            item {
                NextForYouSection(
                    canClaimDaily = uiState.canClaimDailyBonus,
                    onPayClick = { onPayFriend(null) },
                    onDailyClick = onClaimDailyBonus,
                    onReferClick = onOpenRewards
                )
            }

            // 6. "Suggested payments" Monogram Avatars Row
            item {
                SuggestedPaymentsSection(
                    handles = uiState.otherPayHandles,
                    onSelectHandle = { onPayFriend(it.handle) },
                    onViewAll = { onPayFriend(null) }
                )
            }

            // 7. Quick History preview shortcut
            item {
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, OutlineMist),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onOpenHistory() }
                        .testTag("home_history_shortcut")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Recent shop payments (${uiState.shopPayments.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Balance: ${uiState.profile.coins} Coins • ${CoinPayRepository.formatInrFromCoins(uiState.profile.coins)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(NaviPlum, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "View history",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // 8. Floating Bottom Reminder Strip (Navi-style above bottom nav)
        if (showReminderBanner) {
            Surface(
                color = NaviReminderBg,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .align(Alignment.BottomCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                !uiState.hasBankAccount -> "Add your Bank Account first"
                                uiState.canClaimDailyBonus -> "Claim your daily Coins"
                                else -> "Invite friends & earn 50 Coins"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                !uiState.hasBankAccount -> "Link bank → Pay/Recharge → Admin gives Coins"
                                uiState.canClaimDailyBonus -> "Day ${uiState.profile.dailyStreak + 1} streak bonus is ready"
                                else -> "1 Refer = ₹5 worth of Coins"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            when {
                                !uiState.hasBankAccount -> onOpenBank()
                                uiState.canClaimDailyBonus -> onClaimDailyBonus()
                                else -> onOpenRewards()
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NaviPlum,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_reminder_cta_btn")
                    ) {
                        Text(
                            text = when {
                                !uiState.hasBankAccount -> "Add Bank"
                                uiState.canClaimDailyBonus -> "Claim"
                                else -> "Invite"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = { showReminderBanner = false },
                        modifier = Modifier.testTag("home_reminder_dismiss_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss reminder",
                            tint = InkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showNotifications) {
        NotificationsDialog(
            notifications = uiState.notifications,
            onDismiss = { showNotifications = false }
        )
    }

    if (showBalanceDialog) {
        AlertDialog(
            onDismissRequest = { showBalanceDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "CoinPay Wallet Balance",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = NaviHeroTop,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MonetizationOn,
                                    contentDescription = null,
                                    tint = CoinGold,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${uiState.profile.coins} Coins",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = NaviPlum,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Redeem value: ${CoinPayRepository.formatInrFromCoins(uiState.profile.coins)} (10 Coins = ₹1)",
                                style = MaterialTheme.typography.bodySmall,
                                color = NaviEmeraldDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (uiState.profile.displayHandle.isNotBlank()) {
                        Text(
                            text = "Your CoinPay ID: ${uiState.profile.displayHandle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            },
            dismissButton = {
                Button(
                    onClick = { showBalanceDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NaviPurpleSoft,
                        contentColor = NaviPurple
                    )
                ) {
                    Text("Close")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBalanceDialog = false
                        onOpenWallet()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NaviEmerald,
                        contentColor = Color.White
                    )
                ) {
                    Text("UPI Redeem")
                }
            }
        )
    }
}

@Composable
private fun NaviHeroBanner(
    uiState: CoinPayUiState,
    onProfileClick: () -> Unit,
    onCoinsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPayNowClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(NaviHeroTop, Color(0xFFFDFBFF), NaviHeroBottom)
                )
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar inside banner: Left profile/admin icon, Right Coin badge + Bell
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = SurfaceWhite,
                    shape = CircleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onProfileClick() }
                        .testTag("home_profile_chip")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (uiState.isAdmin) Icons.Default.AdminPanelSettings else Icons.Outlined.Person,
                                contentDescription = if (uiState.isAdmin) "Admin Console" else "Copy CoinPay ID",
                                tint = if (uiState.isAdmin) NaviPlum else InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = if (uiState.isAdmin) "ADMIN" else "ID",
                                fontSize = 8.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.isAdmin) NaviEmeraldDark else InkSecondary
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Gold Coin Balance Badge
                    Surface(
                        color = SurfaceWhite,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.5.dp, CoinGold),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onCoinsClick() }
                            .testTag("home_coins_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .background(CoinGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MonetizationOn,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${uiState.profile.coins}",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Bell Notification Circle with Red Badge
                    Surface(
                        color = SurfaceWhite,
                        shape = CircleShape,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onNotificationsClick() }
                            .testTag("home_notifications_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            BadgedBox(
                                badge = {
                                    if (uiState.unreadNotificationsCount > 0) {
                                        Badge(
                                            containerColor = DangerRed,
                                            contentColor = Color.White
                                        ) {
                                            Text("${uiState.unreadNotificationsCount}")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = stringResource(R.string.cd_notifications),
                                    tint = InkPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Festival Badge Pill
            Surface(
                color = NaviEmeraldSoft,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, NaviEmerald.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = CoinGoldDeep,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "SHOP & PAY REWARDS",
                        style = MaterialTheme.typography.labelSmall,
                        color = NaviForestIcon,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Earn Coins at shops",
                style = MaterialTheme.typography.headlineLarge,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "PAY VIA UPI QR • ₹10 = 1 REWARD COIN",
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                letterSpacing = 1.1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // White floating "Pay now >>" pill
            Surface(
                color = SurfaceWhite,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onPayNowClick() }
                    .testTag("home_hero_pay_now_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(NaviEmeraldSoft, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(NaviEmerald, CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Pay now",
                        style = MaterialTheme.typography.titleSmall,
                        color = NaviPlum,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = NaviPlum,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MintQuickAction(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .background(NaviMintCircle, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label.replace("\n", " "),
                tint = NaviForestIcon,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = InkPrimary,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun CompactActionPill(
    icon: ImageVector,
    text: String,
    bgColor: Color = SurfaceWhite,
    borderColor: Color = OutlineMist,
    textColor: Color = InkPrimary,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = InkSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NextForYouSection(
    canClaimDaily: Boolean,
    onPayClick: () -> Unit,
    onDailyClick: () -> Unit,
    onReferClick: () -> Unit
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
                text = "Next for you",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(4.dp)
                        .background(NaviPlum, RoundedCornerShape(2.dp))
                )
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(4.dp)
                        .background(OutlineMist, RoundedCornerShape(2.dp))
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PromoCarouselCard(
                    icon = Icons.Default.Star,
                    iconBg = NaviEmeraldSoft,
                    iconTint = NaviForestIcon,
                    title = "Pay at any shop & earn",
                    subtitle = "₹100 UPI payment = +10 Reward Coins!",
                    testTag = "next_card_cashback",
                    onClick = onPayClick
                )
            }
            item {
                PromoCarouselCard(
                    icon = Icons.Default.CardGiftcard,
                    iconBg = CoinGoldSoft,
                    iconTint = CoinGoldDeep,
                    title = if (canClaimDaily) "Daily check-in ready" else "Refer & earn 50 Coins",
                    subtitle = if (canClaimDaily) "Claim +10 to +25 bonus Coins now!" else "Share your link for ₹5 per friend",
                    testTag = "next_card_reward",
                    onClick = if (canClaimDaily) onDailyClick else onReferClick
                )
            }
        }
    }
}

@Composable
private fun PromoCarouselCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OutlineMist),
        modifier = Modifier
            .width(308.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(iconBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(NaviPlum, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun SuggestedPaymentsSection(
    handles: List<PayHandleEntity>,
    onSelectHandle: (PayHandleEntity) -> Unit,
    onViewAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Suggested payments",
            style = MaterialTheme.typography.titleLarge,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            if (handles.isEmpty()) {
                Surface(
                    color = NaviHeroTop,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onViewAll() }
                        .padding(end = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(AvatarBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Tap to pay any @coinpay ID",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    handles.take(3).forEachIndexed { idx, person ->
                        val initials = person.displayName
                            .split(" ")
                            .take(2)
                            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                            .joinToString("")
                            .ifBlank { "CP" }
                        val circleColor = SuggestedAvatarColors[idx % SuggestedAvatarColors.size]
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectHandle(person) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(circleColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = person.displayName.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Outlined "More" circle button matching screenshot
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onViewAll() }
                    .testTag("suggested_more_btn")
            ) {
                Surface(
                    shape = CircleShape,
                    color = SurfaceWhite,
                    border = BorderStroke(1.5.dp, NaviPlum),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(NaviPlum, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "See all people",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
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
                            color = NaviHeroTop,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = notice.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NaviPlum,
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
                colors = ButtonDefaults.buttonColors(containerColor = NaviPlum)
            ) {
                Text("Close")
            }
        }
    )
}

internal fun copyToClipboard(context: android.content.Context, label: String, text: String) {
    val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    cm.setPrimaryClip(android.content.ClipData.newPlainText(label, text))
    android.widget.Toast.makeText(context, "$label copied!", android.widget.Toast.LENGTH_SHORT).show()
}

internal fun formatShortTime(millis: Long): String {
    if (millis <= 0L) return ""
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))
}
