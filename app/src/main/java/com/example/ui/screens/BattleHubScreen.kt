package com.example.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.EsportCategory
import com.example.ui.FireBattleUiState
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val BrandOrange = Color(0xFFFF6B1A)
private val StatusPurple = Color(0xFF6D28D9)
private val BadgeTeal = Color(0xFF00897B)
private val CoinPillCream = Color(0xFFFFF8E1)

@Composable
fun BattleHubScreen(
    uiState: FireBattleUiState,
    onOpenMatchesByStatus: (String) -> Unit,
    onOpenCategory: (EsportCategory) -> Unit,
    onViewAllMatches: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenAdmin: () -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onUpdateIdentity: (callsign: String, gmail: String, gameUid: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    var showNotifications by remember { mutableStateOf(false) }
    var showGameUidDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Esports Header (matches screenshot)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                .size(46.dp)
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
                            if (profile.gameUid.isNotBlank()) {
                                Text(
                                    text = "UID: ${profile.gameUid}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FireCoinGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Solid Orange Admin Button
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
                                .testTag("open_admin_button")
                        ) {
                            Text(
                                text = "Admin",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Notification Bell with Yellow Badge
                        Box(contentAlignment = Alignment.Center) {
                            IconButton(
                                onClick = {
                                    showNotifications = true
                                    onMarkNotificationsRead()
                                },
                                modifier = Modifier.testTag("notifications_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = stringResource(R.string.cd_notifications),
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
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

                        // Cream Coin Balance Pill (clickable to open Coin Wallet)
                        Surface(
                            onClick = onOpenWallet,
                            shape = RoundedCornerShape(24.dp),
                            color = CoinPillCream,
                            border = BorderStroke(1.5.dp, FireCoinGold),
                            modifier = Modifier.testTag("coin_balance_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = BrandOrange,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.MonetizationOn,
                                            contentDescription = stringResource(R.string.cd_coin_icon),
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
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

            if (profile.gameUid.isBlank()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                        border = BorderStroke(1.dp, FireCoinGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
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
                                    text = "Set Your Game UID",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = FireCoinGold
                                )
                                Text(
                                    text = "Add your Game UID to join live Coin matches",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { showGameUidDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange, contentColor = Color.White),
                                modifier = Modifier.testTag("home_set_uid_button")
                            ) {
                                Text("Add UID")
                            }
                        }
                    }
                }
            }

            // 3 White Status Cards: Upcoming, Ongoing, Completed
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatusTrophyCard(
                        label = "Upcoming",
                        count = uiState.upcomingCount,
                        onClick = { onOpenMatchesByStatus("UPCOMING") },
                        testTag = "status_upcoming_card",
                        modifier = Modifier.weight(1f)
                    )
                    StatusTrophyCard(
                        label = "Ongoing",
                        count = uiState.ongoingCount,
                        onClick = { onOpenMatchesByStatus("ONGOING") },
                        testTag = "status_ongoing_card",
                        modifier = Modifier.weight(1f)
                    )
                    StatusTrophyCard(
                        label = "Completed",
                        count = uiState.completedCount,
                        onClick = { onOpenMatchesByStatus("COMPLETED") },
                        testTag = "status_completed_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Section Header: eSport Modes + View All
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "eSport Games",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    TextButton(
                        onClick = onViewAllMatches,
                        modifier = Modifier.testTag("view_all_matches_button")
                    ) {
                        Text(
                            text = "View All (${uiState.esportMatches.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandOrange
                        )
                    }
                }
            }

            // 3x3 Visual Grid of Mode Cards
            val rows = EsportCategory.entries.chunked(3)
            items(rows) { rowCategories ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowCategories.forEach { category ->
                        val activeCount = if (category == EsportCategory.ALL_MATCHES) {
                            uiState.esportMatches.size
                        } else {
                            uiState.esportMatches.count { it.categoryId == category.id }
                        }
                        EsportGridCard(
                            category = category,
                            count = activeCount,
                            onClick = { onOpenCategory(category) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            containerColor = ObsidianCard,
            title = { Text("Arena Alerts", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (uiState.notifications.isEmpty()) {
                        Text("No notifications right now.", color = TextSecondary)
                    } else {
                        uiState.notifications.take(5).forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianElevated,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = FireCoinGold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(item.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showNotifications = false },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange, contentColor = Color.White)
                ) {
                    Text("Close")
                }
            }
        )
    }

    if (showGameUidDialog) {
        var draftCallsign by remember(profile.callsign) { mutableStateOf(profile.callsign) }
        var draftUid by remember(profile.gameUid) { mutableStateOf(profile.gameUid) }
        AlertDialog(
            onDismissRequest = { showGameUidDialog = false },
            containerColor = ObsidianCard,
            title = { Text("Link Game UID", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Gmail: ${profile.gmail}",
                        style = MaterialTheme.typography.bodySmall,
                        color = FireCoinGold
                    )
                    OutlinedTextField(
                        value = draftCallsign,
                        onValueChange = { if (it.length <= 24) draftCallsign = it },
                        label = { Text("In-Game Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draftUid,
                        onValueChange = { draftUid = it.filter { ch -> ch.isLetterOrDigit() }.take(15) },
                        label = { Text("Game UID (5–15 chars)") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateIdentity(draftCallsign, profile.gmail, draftUid)
                        showGameUidDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange, contentColor = Color.White)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGameUidDialog = false }) {
                    Text("Later")
                }
            }
        )
    }
}

@Composable
private fun StatusTrophyCard(
    label: String,
    count: Int,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .testTag(testTag)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = label,
                    tint = StatusPurple,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1F2937),
                    maxLines = 1
                )
            }
        }

        if (count > 0) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFFEAD5),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-6).dp, y = (-6).dp)
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEA580C),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun EsportGridCard(
    category: EsportCategory,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val drawableRes = when (category) {
        EsportCategory.PYRO_ROYALE -> R.drawable.img_firebattle_hero_1797585345909
        EsportCategory.SKY_DROP -> R.drawable.img_squad_battle_1797588611533
        EsportCategory.CLASH_SQUAD -> R.drawable.img_arena_badge_1797585342773
        EsportCategory.ONE_V_ONE -> R.drawable.img_squad_battle_1797588611533
        EsportCategory.TWO_V_TWO -> R.drawable.img_firebattle_hero_1797585345909
        EsportCategory.FOUR_V_FOUR -> R.drawable.img_coin_vault_1797585345227
        EsportCategory.LONE_WOLF -> R.drawable.img_firebattle_hero_1797585345909
        EsportCategory.FULL_MAP -> R.drawable.img_coin_vault_1797585345227
        EsportCategory.ALL_MATCHES -> R.drawable.img_arena_badge_1797585342773
    }

    val tintOverlay = when (category) {
        EsportCategory.PYRO_ROYALE -> Color(0x20FF5722)
        EsportCategory.SKY_DROP -> Color(0x3800B0FF)
        EsportCategory.CLASH_SQUAD -> Color(0x2800E5FF)
        EsportCategory.ONE_V_ONE -> Color(0x38FF1744)
        EsportCategory.TWO_V_TWO -> Color(0x20FFB300)
        EsportCategory.FOUR_V_FOUR -> Color(0x25FF6D00)
        EsportCategory.LONE_WOLF -> Color(0x40D50000)
        EsportCategory.FULL_MAP -> Color(0x28FFD54F)
        EsportCategory.ALL_MATCHES -> Color(0x28651FFF)
    }

    val satMatrix = remember(category) {
        ColorMatrix().apply {
            setToSaturation(if (category.ordinal % 2 == 0) 1.15f else 0.95f)
        }
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("grid_card_${category.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.05f)
            ) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = category.title,
                    contentScale = ContentScale.Crop,
                    colorFilter = ColorFilter.colorMatrix(satMatrix),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(tintOverlay, Color(0x33000000))
                            )
                        )
                )
                if (count > 0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BadgeTeal,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandOrange)
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category.title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
