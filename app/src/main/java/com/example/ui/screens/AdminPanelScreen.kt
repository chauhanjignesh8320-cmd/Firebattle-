package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ArenaModeConfigEntity
import com.example.model.EsportCategory
import com.example.ui.FireBattleUiState
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmberRed
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminPanelScreen(
    uiState: FireBattleUiState,
    onBack: () -> Unit,
    onAdjustCoins: (amount: Int, isGrant: Boolean, reason: String) -> Unit,
    onCreateMatch: (categoryId: String, title: String, mapName: String, entryFee: Int, prizePool: Int, status: String) -> Unit,
    onDeleteMatch: (Long) -> Unit,
    onSaveModeConfig: (modeId: String, entryFee: Int, multiplier: Float, waves: Int) -> Unit,
    onCreateMission: (title: String, targetCount: Int, rewardCoins: Int, missionType: String) -> Unit,
    onDeleteMission: (String) -> Unit,
    onUpdatePin: (String) -> Unit,
    onResetEconomy: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var coinAmountInput by remember { mutableStateOf("500") }
    var coinReasonInput by remember { mutableStateOf("Tournament Prize") }

    var matchTitle by remember { mutableStateOf("") }
    var matchMap by remember { mutableStateOf("Volcanic Ridge") }
    var matchEntry by remember { mutableStateOf("30") }
    var matchPrize by remember { mutableStateOf("500") }
    var matchCategory by remember { mutableStateOf(EsportCategory.CLASH_SQUAD.id) }
    var matchStatus by remember { mutableStateOf("UPCOMING") }

    var missionTitle by remember { mutableStateOf("") }
    var missionTarget by remember { mutableStateOf("5") }
    var missionReward by remember { mutableStateOf("250") }
    var missionType by remember { mutableStateOf("KILLS") }

    var newPinInput by remember { mutableStateOf("") }
    var showResetConfirm by remember { mutableStateOf(false) }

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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("admin_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = CyanPulse,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Admin Control Panel",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "Manage coins, eSport matches, modes & missions",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, FireCoinGold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = FireCoinGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${uiState.profile.coins}", style = MaterialTheme.typography.labelLarge, color = FireCoinGold)
                        }
                    }
                }
            }

            // 1. Coin Economy Manager
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, FireCoinGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Coin Wallet Control", style = MaterialTheme.typography.titleLarge, color = FireCoinGold)
                        Text(
                            text = "Player: ${uiState.profile.callsign} • UID: ${uiState.profile.gameUid.ifBlank { "Guest" }} • ${uiState.profile.gmail.ifBlank { "No Gmail" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanPulse
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(100, 500, 1000).forEach { preset ->
                                OutlinedButton(
                                    onClick = { coinAmountInput = preset.toString() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("+$preset")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = coinAmountInput,
                                onValueChange = { coinAmountInput = it.filter { ch -> ch.isDigit() }.take(6) },
                                label = { Text("Coins") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = coinReasonInput,
                                onValueChange = { if (it.length <= 28) coinReasonInput = it },
                                label = { Text("Reason") },
                                singleLine = true,
                                modifier = Modifier.weight(1.6f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val amt = coinAmountInput.toIntOrNull() ?: 0
                                    onAdjustCoins(amt, true, coinReasonInput)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSafe, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_grant_coins_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Grant Coins")
                            }
                            Button(
                                onClick = {
                                    val amt = coinAmountInput.toIntOrNull() ?: 0
                                    onAdjustCoins(amt, false, coinReasonInput)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmberRed, contentColor = TextPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_deduct_coins_button")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Deduct")
                            }
                        }
                    }
                }
            }

            // 2. Publish New eSport Match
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
                        Text("Create eSport Match", style = MaterialTheme.typography.titleLarge, color = FlameOrange)
                        OutlinedTextField(
                            value = matchTitle,
                            onValueChange = { if (it.length <= 30) matchTitle = it },
                            label = { Text("Match Title (e.g. Sunday Cup #12)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EsportCategory.entries.filter { it != EsportCategory.ALL_MATCHES }.forEach { cat ->
                                FilterChip(
                                    selected = matchCategory == cat.id,
                                    onClick = { matchCategory = cat.id },
                                    label = { Text(cat.title, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = FlameOrange,
                                        selectedLabelColor = ObsidianBg
                                    )
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("UPCOMING", "ONGOING", "COMPLETED").forEach { st ->
                                FilterChip(
                                    selected = matchStatus == st,
                                    onClick = { matchStatus = st },
                                    label = { Text(st, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyanPulse,
                                        selectedLabelColor = ObsidianBg
                                    )
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = matchMap,
                                onValueChange = { if (it.length <= 20) matchMap = it },
                                label = { Text("Map") },
                                singleLine = true,
                                modifier = Modifier.weight(1.2f)
                            )
                            OutlinedTextField(
                                value = matchEntry,
                                onValueChange = { matchEntry = it.filter { c -> c.isDigit() }.take(4) },
                                label = { Text("Entry FC") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.9f)
                            )
                            OutlinedTextField(
                                value = matchPrize,
                                onValueChange = { matchPrize = it.filter { c -> c.isDigit() }.take(5) },
                                label = { Text("Prize FC") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.9f)
                            )
                        }
                        Button(
                            onClick = {
                                onCreateMatch(
                                    matchCategory,
                                    matchTitle,
                                    matchMap,
                                    matchEntry.toIntOrNull() ?: 0,
                                    matchPrize.toIntOrNull() ?: 300,
                                    matchStatus
                                )
                                matchTitle = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_publish_match_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Publish Match to Home")
                        }
                    }
                }
            }

            // Active eSport Matches List
            items(uiState.esportMatches, key = { "admin_match_${it.id}" }) { match ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = ObsidianElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(match.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "${match.status} • ${match.categoryId.replace('_', ' ')} • Prize ${match.prizePoolCoins} FC",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = { onDeleteMatch(match.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete match", tint = EmberRed)
                        }
                    }
                }
            }

            // 3. Arena Mode Configurator
            item {
                Text("Arena Mode Rules", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }

            items(uiState.modeConfigs, key = { it.modeId }) { config ->
                ModeConfigEditorCard(
                    config = config,
                    onSave = { fee, mult, waves ->
                        onSaveModeConfig(config.modeId, fee, mult, waves)
                    }
                )
            }

            // 4. Custom Mission Creator
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Create Battle Mission", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        OutlinedTextField(
                            value = missionTitle,
                            onValueChange = { if (it.length <= 28) missionTitle = it },
                            label = { Text("Mission Title (e.g. Weekend Blitz)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("KILLS", "COINS", "WAVE", "MATCHES").forEach { type ->
                                FilterChip(
                                    selected = missionType == type,
                                    onClick = { missionType = type },
                                    label = { Text(type, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = FlameOrange,
                                        selectedLabelColor = ObsidianBg
                                    )
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = missionTarget,
                                onValueChange = { missionTarget = it.filter { c -> c.isDigit() }.take(4) },
                                label = { Text("Target") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = missionReward,
                                onValueChange = { missionReward = it.filter { c -> c.isDigit() }.take(5) },
                                label = { Text("Reward FC") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = {
                                onCreateMission(
                                    missionTitle,
                                    missionTarget.toIntOrNull() ?: 5,
                                    missionReward.toIntOrNull() ?: 150,
                                    missionType
                                )
                                missionTitle = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_add_mission_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Publish Mission")
                        }
                    }
                }
            }

            items(uiState.missions, key = { "admin_${it.id}" }) { mission ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = ObsidianElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mission.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "${mission.missionType} • Target ${mission.targetCount} • +${mission.rewardCoins} FC",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(
                            onClick = { onDeleteMission(mission.id) },
                            modifier = Modifier.testTag("admin_delete_${mission.id}")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete mission", tint = EmberRed)
                        }
                    }
                }
            }

            // 5. Security PIN & Reset
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Admin Security & Reset", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newPinInput,
                                onValueChange = { newPinInput = it.filter { c -> c.isDigit() }.take(8) },
                                label = { Text("New PIN (4-8 digits)") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    onUpdatePin(newPinInput)
                                    newPinInput = ""
                                },
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text("Set PIN")
                            }
                        }

                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            border = BorderStroke(1.dp, EmberRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmberRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_reset_economy_button")
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset All Local Progress & Coins")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ObsidianCard,
            title = { Text("Reset Economy Data?", color = TextPrimary) },
            text = {
                Text(
                    "This clears match history, coin ledger, unlocked skins, and resets balance to 350 FC.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetEconomy()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberRed)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ModeConfigEditorCard(
    config: ArenaModeConfigEntity,
    onSave: (entryFee: Int, multiplier: Float, waves: Int) -> Unit
) {
    var feeText by remember(config.entryFee) { mutableStateOf(config.entryFee.toString()) }
    var multText by remember(config.coinMultiplier) { mutableStateOf(config.coinMultiplier.toString()) }
    var wavesText by remember(config.totalWaves) { mutableStateOf(config.totalWaves.toString()) }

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
            Text(config.title, style = MaterialTheme.typography.titleMedium, color = FlameOrange)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = feeText,
                    onValueChange = { feeText = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Entry FC") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = multText,
                    onValueChange = { multText = it.filter { c -> c.isDigit() || c == '.' }.take(4) },
                    label = { Text("Mult x") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = wavesText,
                    onValueChange = { wavesText = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("Waves") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = {
                    onSave(
                        feeText.toIntOrNull() ?: config.entryFee,
                        multText.toFloatOrNull() ?: config.coinMultiplier,
                        wavesText.toIntOrNull() ?: config.totalWaves
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ObsidianElevated, contentColor = CyanPulse),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save ${config.title}")
            }
        }
    }
}
