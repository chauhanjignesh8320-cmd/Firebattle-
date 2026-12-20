package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GameMode
import com.example.game.TableTier
import com.example.ui.CoinPayUiState
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.FeltBorder
import com.example.ui.theme.FeltDeepNight
import com.example.ui.theme.FeltEmeraldDark
import com.example.ui.theme.FeltSurface
import com.example.ui.theme.FeltSurfaceElevated
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldDeep
import com.example.ui.theme.RoyalGoldSoft
import com.example.ui.theme.TextOnFelt
import com.example.ui.theme.TextOnFeltMuted
import com.example.ui.theme.TextOnGold
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TeenPattiLobbyScreen(
    uiState: CoinPayUiState,
    selectedMode: GameMode,
    selectedTier: TableTier,
    onSelectMode: (GameMode) -> Unit,
    onSelectTier: (TableTier) -> Unit,
    onPlayNow: () -> Unit,
    onClaimStarterOrRefill: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onOpenRewards: () -> Unit
) {
    var showRankings by remember { mutableStateOf(false) }
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val isStarter = uiState.profile.totalCoinsEarned == 0 && uiState.profile.coins == 0
    val canRefill = isStarter || uiState.profile.coins < 300
    val canAffordSelected = uiState.profile.coins >= selectedTier.boot

    RoyalFeltBackground(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header bar: Player & live Chip Balance
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(RoyalGoldBright, RoyalGoldDeep))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.profile.callsign.take(1).uppercase().ifBlank { "P" },
                                color = TextOnGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = uiState.profile.callsign.ifBlank { "Player" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextOnFelt,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Royal Teen Patti",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalGoldBright
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = FeltDeepNight.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.5.dp, RoyalGold),
                            modifier = Modifier.testTag("lobby_chip_balance")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PokerChipBadge(amount = uiState.profile.coins, size = 20.dp)
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = numFmt.format(uiState.profile.coins),
                                    color = RoyalGoldBright,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                        IconButton(
                            onClick = { showRankings = true },
                            modifier = Modifier.testTag("lobby_rules_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = "Hand rankings and rules",
                                tint = RoyalGoldBright
                            )
                        }
                    }
                }
            }

            // Free Starter / Refill Banner when chips are 0 or low
            if (canRefill) {
                item {
                    Surface(
                        color = RoyalGoldSoft,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, RoyalGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isStarter) Icons.Default.CardGiftcard else Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = RoyalGoldBright,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isStarter) "Welcome Gift Ready!" else "Running Low on Chips",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalGoldBright
                                    )
                                    Text(
                                        text = if (isStarter) "Claim 1,000 free practice chips" else "Grab 500 free refill chips",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextOnFelt
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onClaimStarterOrRefill,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalGold,
                                    contentColor = TextOnGold
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("claim_free_chips_button")
                            ) {
                                Text(
                                    text = if (isStarter) "+1,000" else "+500",
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // Hero Artwork Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable {
                            if (canAffordSelected) onPlayNow() else onClaimStarterOrRefill()
                        }
                        .testTag("hero_play_banner")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_teen_patti_hero_1797761515585),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        FeltDeepNight.copy(alpha = 0.88f),
                                        FeltDeepNight.copy(alpha = 0.35f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = RoyalGold,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "FREE PLAY",
                                color = TextOnGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "Royal\nTeen Patti",
                            color = Color.White,
                            fontSize = 26.sp,
                            lineHeight = 29.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "4-Player Smart AI Table",
                            color = RoyalGoldBright,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Game Mode Selector (Classic, Joker, AK47, Muflis)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Choose Variation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextOnFelt
                    )
                    val rows = GameMode.entries.chunked(2)
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { mode ->
                                val isSelected = mode == selectedMode
                                Surface(
                                    color = if (isSelected) FeltSurfaceElevated else FeltSurface.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) RoyalGold else FeltBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onSelectMode(mode) }
                                        .testTag("mode_${mode.name.lowercase()}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = when (mode) {
                                                    GameMode.CLASSIC -> Icons.Default.Style
                                                    GameMode.JOKER -> Icons.Default.Casino
                                                    GameMode.AK47 -> Icons.Default.Stars
                                                    GameMode.MUFLIS -> Icons.Default.EmojiEvents
                                                },
                                                contentDescription = null,
                                                tint = if (isSelected) RoyalGold else TextOnFeltMuted,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = RoyalGold,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = mode.title,
                                            color = if (isSelected) RoyalGoldBright else TextOnFelt,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = mode.shortTag,
                                            color = TextOnFeltMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Table Stakes Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Select Table Boot",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextOnFelt
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TableTier.entries.forEach { tier ->
                            val isSelected = tier == selectedTier
                            val affordable = uiState.profile.coins >= tier.boot
                            Surface(
                                color = if (isSelected) RoyalGoldSoft else FeltSurface.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) RoyalGold else FeltBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectTier(tier) }
                                    .testTag("tier_${tier.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    PokerChipBadge(
                                        amount = tier.boot,
                                        chipColor = when (tier) {
                                            TableTier.FRIENDLY -> ActionEmerald
                                            TableTier.ROYAL -> RoyalGold
                                            TableTier.VIP -> ActionCrimson
                                        },
                                        size = 28.dp
                                    )
                                    Text(
                                        text = tier.title,
                                        color = if (isSelected) RoyalGoldBright else TextOnFelt,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Boot ${tier.boot}",
                                        color = if (affordable) RoyalGoldBright else TextOnFeltMuted,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "Pot ${numFmt.format(tier.potLimit)}",
                                        color = TextOnFeltMuted,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Primary PLAY NOW Button
            item {
                Button(
                    onClick = {
                        if (canAffordSelected) onPlayNow() else onClaimStarterOrRefill()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalGold,
                        contentColor = TextOnGold
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("play_now_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (canAffordSelected) {
                            "PLAY ${selectedMode.title.uppercase()} • BOOT ${selectedTier.boot}"
                        } else {
                            "CLAIM FREE CHIPS TO PLAY"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }

            // Quick Daily Bonus Row
            item {
                Surface(
                    color = FeltSurface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, FeltBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (uiState.canClaimDailyBonus) onClaimDailyBonus() else onOpenRewards()
                        }
                        .testTag("lobby_daily_bonus_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CardGiftcard,
                                contentDescription = null,
                                tint = RoyalGold,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (uiState.canClaimDailyBonus) "Daily Check-In Bonus" else "Daily Streak Active",
                                    color = TextOnFelt,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (uiState.canClaimDailyBonus) {
                                        "Tap to claim free chips • Day ${uiState.profile.dailyStreak + 1}"
                                    } else {
                                        "Day ${uiState.profile.dailyStreak} • Invite friends for +50 chips"
                                    },
                                    color = TextOnFeltMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Surface(
                            color = if (uiState.canClaimDailyBonus) ActionEmerald else FeltSurfaceElevated,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (uiState.canClaimDailyBonus) "CLAIM" else "VIEW",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Virtual Chips Entertainment Disclaimer
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = TextOnFeltMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.virtual_chips_notice),
                        color = TextOnFeltMuted,
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }

    if (showRankings) {
        HandRankingsDialog(onDismiss = { showRankings = false })
    }
}
