package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CoinPayRepository
import com.example.ui.CoinPayUiState
import com.example.ui.theme.BeeCoralSoft
import com.example.ui.theme.BeeCoralText
import com.example.ui.theme.BeeMintSoft
import com.example.ui.theme.BeeTeal
import com.example.ui.theme.BeeYellow
import com.example.ui.theme.BeeYellowBorder
import com.example.ui.theme.BeeYellowDeep
import com.example.ui.theme.BeeYellowSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NaviEmeraldDark
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SimpleCanvas
import com.example.ui.theme.SurfaceWhite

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
    onOpenScratchRewards: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAdmin: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onMarkNotificationsRead: () -> Unit
) {
    var showHelpDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SimpleCanvas)
    ) {
        // 1. Simple White Top Bar: CoinPay Wordmark + [QR Scan] [Profile] [?]
        Surface(
            color = SurfaceWhite,
            shadowElevation = 0.5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(InkPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "CoinPay logo",
                            tint = BeeYellow,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CoinPay",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Solid yellow Scan QR circle
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onScanShopQr)
                            .testTag("home_top_scan_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(BeeYellow, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan QR code",
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Yellow-outlined Profile / Admin circle
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (uiState.isAdmin) onOpenAdmin() else onOpenBank()
                            }
                            .testTag("home_profile_chip"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(SurfaceWhite, CircleShape)
                                .border(1.8.dp, BeeYellowBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                                contentDescription = if (uiState.isAdmin) "Admin Console" else "My Account & QR",
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Yellow-outlined Help '?' circle
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { showHelpDialog = true }
                            .testTag("home_help_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(SurfaceWhite, CircleShape)
                                .border(1.8.dp, BeeYellowBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = "Help",
                                tint = InkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Scrollable Clean White Cards Body
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 2. Top Status Card (Clean White Rounded Card)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, OutlineMist),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (uiState.hasBankAccount) {
                                "Your bank account (${uiState.bankAccount?.summary.orEmpty()}) is linked. Make any Shop Payment or Recharge and Admin will verify & add Coins to your wallet."
                            } else {
                                "Add your bank account first to register your Primary QR, submit Shop Payments or Recharges, and earn Coins from Admin."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                            lineHeight = 22.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onOpenBank() }
                                    .padding(vertical = 4.dp)
                                    .testTag("home_status_bank_link")
                            ) {
                                Icon(
                                    imageVector = if (uiState.hasBankAccount) Icons.Default.CheckCircle else Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = if (uiState.hasBankAccount) NaviEmeraldDark else BeeYellowDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (uiState.hasBankAccount) "View Primary QR" else "Add Bank Account",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BeeYellowDeep,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                )
                            }

                            if (uiState.isAdmin) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenAdmin() }
                                        .padding(vertical = 4.dp)
                                        .testTag("home_status_admin_link")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = BeeTeal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Admin Console",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BeeTeal,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = TextDecoration.Underline
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. "UPI Payments" White Card with 4 Warm-Cream Rounded Square Tiles
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, OutlineMist),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "UPI Payments",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = BeeCoralSoft,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = "10 Coins = ₹1",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BeeCoralText,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            SimpleGridTile(
                                icon = Icons.Default.QrCodeScanner,
                                label = "Scan QR\ncode",
                                testTag = "quick_action_pay",
                                onClick = onScanShopQr,
                                modifier = Modifier.weight(1f)
                            )
                            SimpleGridTile(
                                icon = Icons.Default.PhoneAndroid,
                                label = "Recharge\n& bills",
                                testTag = "quick_action_recharge",
                                onClick = onOpenRecharge,
                                modifier = Modifier.weight(1f)
                            )
                            SimpleGridTile(
                                icon = Icons.Default.History,
                                label = "Payment\nhistory",
                                testTag = "quick_action_history",
                                onClick = onOpenHistory,
                                modifier = Modifier.weight(1f)
                            )
                            SimpleGridTile(
                                icon = Icons.Default.QrCode2,
                                label = "My Bank\n& UPI",
                                testTag = "quick_action_bank",
                                onClick = onOpenBank,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 4. Bright Points Balance Banner Card (Taps to Redeem CoinPay points screen)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BeeYellow.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenRewards() }
                        .testTag("home_points_banner_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFFFFBEA), Color(0xFFEAF7F7))
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "CoinPay Points Balance",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(BeeYellow, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MonetizationOn,
                                            contentDescription = null,
                                            tint = InkPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${uiState.profile.coins}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = BeeTeal,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "(${CoinPayRepository.formatInrFromCoins(uiState.profile.coins)})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = NaviEmeraldDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tap to redeem cash transfer or invite friends (+50 pts)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Redeem points",
                                tint = BeeYellowDeep,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            // 5. "More Services" Card (matches Wealth & Wellness clean white centered card)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    border = BorderStroke(1.dp, OutlineMist),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Rewards & Services",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Top
                        ) {
                            SimpleGridTile(
                                icon = Icons.Default.Share,
                                label = "Refer\n(+50 pts)",
                                bgColor = BeeCoralSoft.copy(alpha = 0.7f),
                                testTag = "home_service_refer",
                                onClick = onOpenRewards,
                                modifier = Modifier.weight(1f)
                            )
                            SimpleGridTile(
                                icon = Icons.Default.CardGiftcard,
                                label = if (uiState.canClaimDailyBonus) "Scratch\nReady!" else "My\nRewards",
                                bgColor = BeeYellowSoft,
                                testTag = "home_service_rewards",
                                onClick = onOpenScratchRewards,
                                modifier = Modifier.weight(1f)
                            )
                            SimpleGridTile(
                                icon = Icons.Default.AccountBalanceWallet,
                                label = "Cash\nTransfer",
                                bgColor = BeeMintSoft,
                                testTag = "home_service_redeem",
                                onClick = onOpenWallet,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Compact Recent Activity Preview
            if (uiState.shopPayments.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = BorderStroke(1.dp, OutlineMist),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenHistory() }
                            .testTag("home_history_shortcut")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Recent Requests (${uiState.shopPayments.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                val latest = uiState.shopPayments.first()
                                Text(
                                    text = "${latest.shopName} • ₹${latest.amountInr} • ${latest.status}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "View history",
                                tint = BeeYellowDeep
                            )
                        }
                    }
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "How CoinPay Works",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "1. Add Bank & UPI: Tap My Bank & UPI to register your account (no PIN/OTP/CVV ever needed).\n\n" +
                        "2. Shop Pay / Recharge: Scan a shop QR or submit a recharge.\n\n" +
                        "3. Earn Coins: Admin verifies your request and gives CoinPay Points.\n\n" +
                        "4. Redeem Cash: 10 CoinPay Points = ₹1 via UPI Cash Transfer (₹10 to ₹1000).\n\n" +
                        "5. Refer Friends: Earn +50 Points per successful invite!",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = { showHelpDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BeeYellow,
                        contentColor = InkPrimary
                    )
                ) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SimpleGridTile(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bgColor: Color = BeeYellowSoft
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
                .size(58.dp)
                .background(bgColor, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label.replace("\n", " "),
                tint = InkPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = InkPrimary,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp
        )
    }
}
