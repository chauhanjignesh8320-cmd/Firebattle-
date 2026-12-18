package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
    onAdjustPlayerCoins: (targetUserId: String, amount: Int, isGrant: Boolean, reason: String) -> Unit,
    onCreateMatch: (categoryId: String, title: String, mapName: String, entryFee: Int, prizePool: Int, status: String) -> Unit,
    onUpdateMatchStatus: (matchId: String, newStatus: String) -> Unit,
    onDeleteMatch: (matchId: String) -> Unit,
    onPublishAnnouncement: (title: String, message: String) -> Unit,
    onProcessUpiRedeem: (redeemId: String, approvePaid: Boolean, note: String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var playerQuery by remember { mutableStateOf("") }
    var selectedTargetUid by remember { mutableStateOf(uiState.profile.userId) }

    val players = uiState.allPlayersForAdmin.ifEmpty { listOf(uiState.profile) }
    LaunchedEffect(players, selectedTargetUid) {
        if (players.isNotEmpty() && players.none { it.userId == selectedTargetUid }) {
            selectedTargetUid = players.first().userId
        }
    }

    val filteredPlayers = remember(players, playerQuery) {
        val q = playerQuery.trim().lowercase()
        if (q.isEmpty()) players
        else players.filter {
            it.callsign.lowercase().contains(q) ||
                it.gmail.lowercase().contains(q) ||
                it.gameUid.lowercase().contains(q)
        }
    }
    val selectedPlayer = players.firstOrNull { it.userId == selectedTargetUid } ?: uiState.profile

    var coinAmountInput by remember { mutableStateOf("100") }
    var coinReasonInput by remember { mutableStateOf("Admin Bonus") }

    var matchTitle by remember { mutableStateOf("") }
    var matchMap by remember { mutableStateOf("Volcanic Ridge") }
    var matchEntry by remember { mutableStateOf("50") }
    var matchPrize by remember { mutableStateOf("500") }
    var matchCategory by remember { mutableStateOf(EsportCategory.CLASH_SQUAD.id) }
    var matchStatus by remember { mutableStateOf("UPCOMING") }

    var noticeTitle by remember { mutableStateOf("") }
    var noticeMessage by remember { mutableStateOf("") }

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
                                    text = "Live Admin Panel",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "Cloud Sync • ${players.size} Players Registered",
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

            // 1. Live Multi-User Coin Control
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
                        Text("Player Coin Control", style = MaterialTheme.typography.titleLarge, color = FireCoinGold)

                        OutlinedTextField(
                            value = playerQuery,
                            onValueChange = { playerQuery = it },
                            label = { Text("Search Player (Name, Gmail, or Game UID)") },
                            leadingIcon = { Icon(Icons.Default.PersonSearch, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_search_player_input")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            filteredPlayers.take(6).forEach { player ->
                                val isSelected = player.userId == selectedPlayer.userId
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) FireCoinGold.copy(alpha = 0.14f) else ObsidianElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) FireCoinGold else ObsidianOutline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedTargetUid = player.userId }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (isSelected) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = FireCoinGold,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                }
                                                Text(
                                                    text = player.callsign,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary
                                                )
                                            }
                                            Text(
                                                text = "UID: ${player.gameUid.ifBlank { "Not set" }} • ${player.gmail.ifBlank { "No email" }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                        Text(
                                            text = "${player.coins} Coins",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = FireCoinGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Target: ${selectedPlayer.callsign} • Balance: ${selectedPlayer.coins} Coins",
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
                                onValueChange = { if (it.length <= 40) coinReasonInput = it },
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
                                    onAdjustPlayerCoins(selectedPlayer.userId, amt, true, coinReasonInput)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSafe, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_grant_coins_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Coins")
                            }
                            Button(
                                onClick = {
                                    val amt = coinAmountInput.toIntOrNull() ?: 0
                                    onAdjustPlayerCoins(selectedPlayer.userId, amt, false, coinReasonInput)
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

            // 1b. UPI Redeem Payout Requests
            item {
                AdminUpiRedeemSectionCard(
                    requests = uiState.adminUpiRedeems,
                    onProcessRedeem = onProcessUpiRedeem
                )
            }

            // 2. Create Shared Live Match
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
                        Text("Publish Live Match (All Phones)", style = MaterialTheme.typography.titleLarge, color = FlameOrange)
                        OutlinedTextField(
                            value = matchTitle,
                            onValueChange = { if (it.length <= 50) matchTitle = it },
                            label = { Text("Match Title") },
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
                                onValueChange = { if (it.length <= 24) matchMap = it },
                                label = { Text("Map") },
                                singleLine = true,
                                modifier = Modifier.weight(1.2f)
                            )
                            OutlinedTextField(
                                value = matchEntry,
                                onValueChange = { matchEntry = it.filter { c -> c.isDigit() }.take(4) },
                                label = { Text("Entry Coins") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.9f)
                            )
                            OutlinedTextField(
                                value = matchPrize,
                                onValueChange = { matchPrize = it.filter { c -> c.isDigit() }.take(5) },
                                label = { Text("Prize Coins") },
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
                            Text("Publish Match")
                        }
                    }
                }
            }

            // Active Shared Matches List
            items(uiState.esportMatches, key = { "admin_match_${it.id}" }) { match ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = ObsidianElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(match.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "${match.status} • ${match.joinedPlayers}/${match.maxPlayers} joined • Prize ${match.prizePoolCoins} Coins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            IconButton(onClick = { onDeleteMatch(match.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete match", tint = EmberRed)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("UPCOMING", "ONGOING", "COMPLETED").forEach { st ->
                                FilterChip(
                                    selected = match.status == st,
                                    onClick = { onUpdateMatchStatus(match.id, st) },
                                    label = { Text(st, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyanPulse,
                                        selectedLabelColor = ObsidianBg
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 3. Global Announcement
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Campaign, contentDescription = null, tint = CyanPulse)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Global Notice", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                        OutlinedTextField(
                            value = noticeTitle,
                            onValueChange = { if (it.length <= 60) noticeTitle = it },
                            label = { Text("Notice Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = noticeMessage,
                            onValueChange = { if (it.length <= 240) noticeMessage = it },
                            label = { Text("Message to all players") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onPublishAnnouncement(noticeTitle, noticeMessage)
                                noticeTitle = ""
                                noticeMessage = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanPulse, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_send_notice_button")
                        ) {
                            Text("Broadcast Notice")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
