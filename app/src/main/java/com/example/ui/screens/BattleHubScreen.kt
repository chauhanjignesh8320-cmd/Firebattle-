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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ArenaMode
import com.example.ui.FireBattleUiState
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.FlameBright
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.MoltenAmber
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BattleHubScreen(
    uiState: FireBattleUiState,
    onSelectMode: (ArenaMode) -> Unit,
    onDeployArena: (ArenaMode) -> Unit,
    onClaimDaily: () -> Unit,
    onUpdateCallsign: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val equippedSkin = uiState.skins.firstOrNull { it.id == profile.equippedSkinId }
    var showRenameDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Profile & FireCoins Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_arena_badge_1797585342773),
                            contentDescription = stringResource(R.string.cd_arena_badge),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(ObsidianCard)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile.callsign,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                IconButton(
                                    onClick = { showRenameDialog = true },
                                    modifier = Modifier.testTag("edit_callsign_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit callsign",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Lv.${profile.rankLevel} • ${profile.rankTitle}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MoltenAmber
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { ((profile.xp % 250) / 250f).coerceIn(0.05f, 1f) },
                                modifier = Modifier
                                    .width(132.dp)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = FlameOrange,
                                trackColor = ObsidianElevated
                            )
                        }
                    }

                    // FireCoins Balance Pill
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.5.dp, FireCoinGold.copy(alpha = 0.7f)),
                        modifier = Modifier.testTag("coin_balance_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = stringResource(R.string.cd_coin_icon),
                                tint = FireCoinGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${profile.coins}",
                                style = MaterialTheme.typography.titleLarge,
                                color = FireCoinGold
                            )
                        }
                    }
                }
            }

            // Daily Bonus Quick Banner
            if (uiState.canClaimDaily) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = Color(0xFF2B1C06),
                        border = BorderStroke(1.dp, FireCoinGold.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(onClick = onClaimDaily)
                            .testTag("quick_daily_bonus_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CardGiftcard,
                                    contentDescription = "Daily reward",
                                    tint = FireCoinGold,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Daily FireCoins Ready!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = FireCoinGold
                                    )
                                    Text(
                                        text = "Tap to claim +${uiState.nextDailyReward} virtual FireCoins",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = FireCoinGold
                            ) {
                                Text(
                                    text = "+${uiState.nextDailyReward}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ObsidianBg,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Hero Arena Banner Card
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_firebattle_hero_1797585345909),
                                contentDescription = stringResource(R.string.cd_hero_banner),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                ObsidianCard.copy(alpha = 0.55f),
                                                ObsidianCard
                                            )
                                        )
                                    )
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianBg.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = FlameBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "SEASON 1 • FIRE ARENA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FlameBright
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 18.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "FIREBATTLE ARENA",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Equipped: ${equippedSkin?.name ?: "Ember Knight"} • Blaster Lv.${profile.blasterLevel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MoltenAmber
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MiniStatChip(
                                    icon = Icons.Default.Bolt,
                                    label = "Blaster Lv.${profile.blasterLevel}",
                                    tint = FlameBright,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniStatChip(
                                    icon = Icons.Default.Shield,
                                    label = "Armor Lv.${profile.shieldLevel}",
                                    tint = EmeraldSafe,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniStatChip(
                                    icon = Icons.Default.MonetizationOn,
                                    label = "Magnet Lv.${profile.magnetLevel}",
                                    tint = FireCoinGold,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Button(
                                onClick = { onDeployArena(uiState.selectedMode) },
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FlameOrange,
                                    contentColor = ObsidianBg
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("deploy_arena_button")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                val feeText = if (uiState.selectedMode.entryFee == 0) {
                                    "DEPLOY • ${uiState.selectedMode.title.uppercase()}"
                                } else {
                                    "DEPLOY (${uiState.selectedMode.entryFee} FC) • ${uiState.selectedMode.title.uppercase()}"
                                }
                                Text(
                                    text = feeText,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Battle Mode Selection Section
            item {
                Text(
                    text = "Select Battle Mode",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            items(ArenaMode.entries) { mode ->
                val isSelected = uiState.selectedMode == mode
                val canAfford = profile.coins >= mode.entryFee
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) ObsidianElevated else ObsidianCard
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) FlameOrange else ObsidianOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSelectMode(mode) }
                        .testTag("mode_card_${mode.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = mode.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isSelected) FlameBright else TextPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (mode.entryFee == 0) EmeraldSafe.copy(alpha = 0.16f)
                                    else FireCoinGold.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = mode.badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (mode.entryFee == 0) EmeraldSafe else FireCoinGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mode.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (mode.entryFee == 0) "FREE" else "${mode.entryFee} FC",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (canAfford) FireCoinGold else CyanPulse
                            )
                            Text(
                                text = "${mode.totalWaves} Waves",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    if (showRenameDialog) {
        var draft by remember(profile.callsign) { mutableStateOf(profile.callsign) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = ObsidianCard,
            title = { Text("Striker Callsign", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 16) draft = it },
                    label = { Text("Callsign (3-16 chars)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateCallsign(draft)
                        showRenameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = ObsidianBg)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MiniStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianElevated,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}
