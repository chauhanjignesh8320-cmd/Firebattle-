package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GearType
import com.example.ui.FireBattleUiState
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.MoltenAmber
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    uiState: FireBattleUiState,
    upgradeCostProvider: (Int) -> Int,
    onUpgradeGear: (GearType) -> Unit,
    onUnlockOrEquipSkin: (String) -> Unit,
    onUpdateCallsign: (String) -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    var showRenameDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Player Profile Header
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_arena_badge_1797585342773),
                                    contentDescription = stringResource(R.string.cd_arena_badge),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(profile.callsign, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                        IconButton(
                                            onClick = { showRenameDialog = true },
                                            modifier = Modifier.testTag("edit_callsign_button")
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit callsign", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Text("Lv.${profile.rankLevel} • ${profile.rankTitle}", style = MaterialTheme.typography.labelMedium, color = MoltenAmber)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, FireCoinGold.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = FireCoinGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${profile.coins}", style = MaterialTheme.typography.labelLarge, color = FireCoinGold)
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { ((profile.xp % 250) / 250f).coerceIn(0.05f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = FlameOrange,
                            trackColor = ObsidianElevated
                        )

                        FilledTonalButton(
                            onClick = onOpenAdmin,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_open_admin_button")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Admin Control Panel (PIN Protected)")
                        }
                    }
                }
            }

            item {
                Text("Armory Tech Upgrades", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }

            items(GearType.entries) { gear ->
                val currentLevel = when (gear) {
                    GearType.BLASTER -> profile.blasterLevel
                    GearType.SHIELD -> profile.shieldLevel
                    GearType.MAGNET -> profile.magnetLevel
                }
                val isMax = currentLevel >= gear.maxLevel
                val cost = upgradeCostProvider(currentLevel)
                val canAfford = profile.coins >= cost
                val icon = when (gear) {
                    GearType.BLASTER -> Icons.Default.Bolt
                    GearType.SHIELD -> Icons.Default.Shield
                    GearType.MAGNET -> Icons.Default.MonetizationOn
                }
                val accent = when (gear) {
                    GearType.BLASTER -> FlameOrange
                    GearType.SHIELD -> EmeraldSafe
                    GearType.MAGNET -> FireCoinGold
                }

                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${gear.title} • Lv.$currentLevel/${gear.maxLevel}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(gear.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (lv in 1..gear.maxLevel) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (lv <= currentLevel) accent else ObsidianElevated)
                                )
                            }
                        }

                        Button(
                            onClick = { onUpgradeGear(gear) },
                            enabled = !isMax && canAfford,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = ObsidianBg,
                                disabledContainerColor = ObsidianElevated,
                                disabledContentColor = TextMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isMax -> "MAX LEVEL"
                                    canAfford -> "UPGRADE LV.${currentLevel + 1} • $cost FC"
                                    else -> "NEED $cost FC"
                                }
                            )
                        }
                    }
                }
            }

            item {
                Text("Striker Armor Skins", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }

            items(uiState.skins, key = { it.id }) { skin ->
                val isEquipped = profile.equippedSkinId == skin.id
                val canAfford = profile.coins >= skin.cost
                val primary = Color(skin.primaryColorHex)
                val accent = Color(skin.accentColorHex)

                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = if (isEquipped) ObsidianElevated else ObsidianCard),
                    border = BorderStroke(1.dp, if (isEquipped) primary else ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianBg,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val r = size.minDimension * 0.30f
                                drawCircle(color = primary.copy(alpha = 0.25f), radius = r * 1.4f, center = Offset(cx, cy))
                                val ship = Path().apply {
                                    moveTo(cx + r * 1.2f, cy)
                                    lineTo(cx - r * 0.9f, cy - r * 0.85f)
                                    lineTo(cx - r * 0.4f, cy)
                                    lineTo(cx - r * 0.9f, cy + r * 0.85f)
                                    close()
                                }
                                drawPath(ship, color = primary)
                                drawCircle(color = accent, radius = r * 0.34f, center = Offset(cx, cy))
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(skin.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(skin.bonusLabel, style = MaterialTheme.typography.labelSmall, color = CyanPulse)
                        }

                        if (isEquipped) {
                            FilledTonalButton(onClick = {}, enabled = false, modifier = Modifier.height(48.dp)) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Equipped")
                            }
                        } else if (skin.unlocked) {
                            FilledTonalButton(onClick = { onUnlockOrEquipSkin(skin.id) }, modifier = Modifier.height(48.dp)) {
                                Text("Equip")
                            }
                        } else {
                            Button(
                                onClick = { onUnlockOrEquipSkin(skin.id) },
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(containerColor = FireCoinGold, contentColor = ObsidianBg),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("${skin.cost} FC")
                            }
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
