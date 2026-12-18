package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.FireBattleUiState
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val HeaderDark = Color(0xFF151829)
private val LightCanvasBg = Color(0xFFF2F6FA)
private val BrandOrange = Color(0xFFFF6B1A)
private val CoinCream = Color(0xFFFFF8E1)
private val ProfileBlue = Color(0xFF0284C7)
private val AvatarGold = Color(0xFFFFC107)
private val VerifiedGreen = Color(0xFF16A34A)
private val CardDivider = Color(0xFFE2E8F0)
private val CharcoalText = Color(0xFF1E293B)
private val MutedSlate = Color(0xFF64748B)

@Composable
fun ProfileScreen(
    uiState: FireBattleUiState,
    onOpenWallet: () -> Unit,
    onOpenAdmin: () -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onToggleImportanceNotice: (Boolean) -> Unit,
    onUpdateIdentity: (callsign: String, gmail: String, gameUid: String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val context = LocalContext.current
    var activeSheet by remember { mutableStateOf<ProfileSheetType?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightCanvasBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Dark Header matching Home & Screenshot
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderDark)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_firebattle_crest_1797585341279),
                        contentDescription = stringResource(R.string.cd_arena_badge),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(2.dp, FireCoinGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Welcome Back,",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = profile.callsign,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = onOpenAdmin,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandOrange,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("profile_open_admin_button")
                    ) {
                        Text("Admin", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }

                    Box(contentAlignment = Alignment.Center) {
                        IconButton(
                            onClick = {
                                onMarkNotificationsRead()
                                activeSheet = ProfileSheetType.NOTIFICATIONS
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications),
                                tint = Color.White,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                        if (uiState.unreadNotificationsCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = FireCoinGold,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 4.dp)
                            ) {
                                Text(
                                    text = "${uiState.unreadNotificationsCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianBg,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onOpenWallet,
                        shape = RoundedCornerShape(24.dp),
                        color = CoinCream,
                        border = BorderStroke(1.5.dp, FireCoinGold),
                        modifier = Modifier.testTag("profile_coin_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = BrandOrange,
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.MonetizationOn,
                                        contentDescription = stringResource(R.string.cd_coin_icon),
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${profile.coins}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ObsidianBg
                            )
                        }
                    }
                }
            }
        }

        // Scrollable Light Profile Body
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar + Name + Verified + VIP Pill
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AvatarGold,
                        border = BorderStroke(3.dp, HeaderDark),
                        modifier = Modifier.size(88.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Player Avatar",
                                tint = ProfileBlue,
                                modifier = Modifier.size(54.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = profile.callsign,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalText
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = if (profile.gameUid.isNotBlank()) "Verified Player • UID ${profile.gameUid}" else "Verified Player",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = VerifiedGreen
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, Color(0xFFB45309)),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFFFDE047), Color(0xFFF59E0B))
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = Color(0xFF78350F),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PRO VIP MEMBER",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF451A03)
                            )
                        }
                    }
                }
            }

            // 3-Column White Stats Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileMetricColumn(
                            value = "${profile.matchesPlayed}",
                            label = "Matches Played",
                            modifier = Modifier.weight(1f)
                        )
                        HorizontalDivider(
                            modifier = Modifier
                                .width(1.dp)
                                .height(38.dp),
                            color = CardDivider
                        )
                        ProfileMetricColumn(
                            value = "${profile.totalKills}",
                            label = "Total Kills",
                            modifier = Modifier.weight(1f)
                        )
                        HorizontalDivider(
                            modifier = Modifier
                                .width(1.dp)
                                .height(38.dp),
                            color = CardDivider
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = AvatarGold,
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "C",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF78350F)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${profile.totalCoinsEarned}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ProfileBlue
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Prize Won",
                                fontSize = 13.sp,
                                color = MutedSlate,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Menu List Rows (matching both screenshots)
            item {
                ProfileMenuRow(
                    icon = Icons.Default.Person,
                    title = "My Profile",
                    onClick = { activeSheet = ProfileSheetType.MY_PROFILE },
                    testTag = "menu_my_profile"
                )
            }
            item {
                ProfileMenuRow(
                    icon = Icons.Default.AccountBalanceWallet,
                    title = "My Wallet",
                    onClick = onOpenWallet,
                    testTag = "menu_my_wallet"
                )
            }
            item {
                ProfileMenuRow(
                    icon = Icons.Default.BarChart,
                    title = "My Statistics",
                    onClick = { activeSheet = ProfileSheetType.MY_STATISTICS },
                    testTag = "menu_my_statistics"
                )
            }
            item {
                ProfileMenuRow(
                    icon = Icons.Default.EmojiEvents,
                    title = "Top Players",
                    onClick = { activeSheet = ProfileSheetType.TOP_PLAYERS },
                    testTag = "menu_top_players"
                )
            }
            item {
                ProfileMenuRow(
                    icon = Icons.Default.Notifications,
                    title = "Notifications",
                    onClick = {
                        onMarkNotificationsRead()
                        activeSheet = ProfileSheetType.NOTIFICATIONS
                    },
                    testTag = "menu_notifications"
                )
            }
            item {
                ProfileMenuRow(
                    icon = Icons.Default.HeadsetMic,
                    title = "Contact Us",
                    onClick = { activeSheet = ProfileSheetType.CONTACT_US },
                    testTag = "menu_contact_us"
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = ProfileBlue,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "Importance Notice",
                                fontSize = 16.sp,
                                color = CharcoalText
                            )
                        }
                        Switch(
                            checked = profile.importanceNoticeEnabled,
                            onCheckedChange = onToggleImportanceNotice,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF0369A1),
                                checkedTrackColor = Color(0xFFBAE6FD)
                            ),
                            modifier = Modifier.testTag("importance_notice_switch")
                        )
                    }
                }
            }
            item {
                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Filled.Help,
                    title = "FAQ",
                    onClick = { activeSheet = ProfileSheetType.FAQ },
                    testTag = "menu_faq"
                )
            }
            item {
                ProfileMenuRow(
                    icon = Icons.Default.Info,
                    title = "About Us",
                    onClick = { activeSheet = ProfileSheetType.ABOUT_US },
                    testTag = "menu_about_us"
                )
            }
            item {
                ProfileMenuRow(
                    icon = Icons.Default.Lock,
                    title = "Privacy Policy",
                    onClick = { activeSheet = ProfileSheetType.PRIVACY_POLICY },
                    testTag = "menu_privacy_policy"
                )
            }
            item {
                ProfileMenuRow(
                    icon = Icons.Default.VerifiedUser,
                    title = "Terms & Conditions",
                    onClick = { activeSheet = ProfileSheetType.TERMS },
                    testTag = "menu_terms"
                )
            }
            item {
                ProfileMenuRow(
                    icon = Icons.Default.Share,
                    title = "Share App",
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Join FireBattle Coin Matches! Use my invite code ${profile.referralCode} to claim bonus Coins."
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share FireBattle"))
                    },
                    testTag = "menu_share_app"
                )
            }
            item {
                ProfileMenuRow(
                    icon = Icons.Default.PowerSettingsNew,
                    title = "Logout",
                    onClick = onLogout,
                    testTag = "profile_logout_button"
                )
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "App Version : v1.0",
                    fontSize = 14.sp,
                    color = MutedSlate,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    ProfileDetailDialogs(
        sheetType = activeSheet,
        uiState = uiState,
        onDismiss = { activeSheet = null },
        onUpdateIdentity = onUpdateIdentity
    )
}

@Composable
private fun ProfileMetricColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = ProfileBlue
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            color = MutedSlate,
            maxLines = 1
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ProfileBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    fontSize = 16.sp,
                    color = CharcoalText
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MutedSlate,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
