package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.GearType
import com.example.ui.FireBattleUiState
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ArmoryScreen(
    uiState: FireBattleUiState,
    upgradeCostProvider: (Int) -> Int,
    onUpgradeGear: (GearType) -> Unit,
    onUnlockOrEquipSkin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile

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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "FireBattle Armory",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Upgrade gear & unlock skins with FireCoins",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, FireCoinGold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                tint = FireCoinGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${profile.coins}",
                                style = MaterialTheme.typography.labelLarge,
                                color = FireCoinGold
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Combat Tech Upgrades",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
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
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = accent.copy(alpha = 0.16f),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(icon, contentDescription = null, tint = accent)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${gear.title} • Lv.$currentLevel/${gear.maxLevel}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = gear.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        // Level segments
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
                                .testTag("upgrade_${gear.name}")
                        ) {
                            Icon(Icons.Default.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isMax -> "MAX LEVEL REACHED"
                                    canAfford -> "UPGRADE TO LV.${currentLevel + 1} • $cost FC"
                                    else -> "NEED $cost FC FOR LV.${currentLevel + 1}"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Striker Armor Skins",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            items(uiState.skins, key = { it.id }) { skin ->
                val isEquipped = profile.equippedSkinId == skin.id
                val canAfford = profile.coins >= skin.cost
                val primary = Color(skin.primaryColorHex)
                val accent = Color(skin.accentColorHex)

                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEquipped) ObsidianElevated else ObsidianCard
                    ),
                    border = BorderStroke(
                        width = if (isEquipped) 1.5.dp else 1.dp,
                        color = if (isEquipped) primary else ObsidianOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Live Canvas Striker Preview
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianBg,
                            border = BorderStroke(1.dp, primary.copy(alpha = 0.5f)),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val r = size.minDimension * 0.30f
                                drawCircle(color = primary.copy(alpha = 0.25f), radius = r * 1.45f, center = Offset(cx, cy))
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
                            Text(
                                text = skin.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = skin.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CyanPulse.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = skin.bonusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanPulse,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (isEquipped) {
                            FilledTonalButton(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Equipped")
                            }
                        } else if (skin.unlocked) {
                            FilledTonalButton(
                                onClick = { onUnlockOrEquipSkin(skin.id) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("skin_action_${skin.id}")
                            ) {
                                Text("Equip")
                            }
                        } else {
                            Button(
                                onClick = { onUnlockOrEquipSkin(skin.id) },
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FireCoinGold,
                                    contentColor = ObsidianBg,
                                    disabledContainerColor = ObsidianElevated,
                                    disabledContentColor = TextMuted
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("skin_action_${skin.id}")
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
}
