package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CloudFireBattleRepository
import com.example.data.PlayerProfile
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
fun AdminDepositsTab(
    uiState: FireBattleUiState,
    players: List<PlayerProfile>,
    onAdjustPlayerCoins: (targetUserId: String, amount: Int, isGrant: Boolean, reason: String) -> Unit
) {
    var playerQuery by remember { mutableStateOf("") }
    var selectedTargetUid by remember { mutableStateOf(uiState.profile.userId) }
    var coinAmountInput by remember { mutableStateOf("100") }
    var coinReasonInput by remember { mutableStateOf("UPI Deposit Verified") }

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
    val enteredCoins = coinAmountInput.toIntOrNull() ?: 0
    val inrPreview = CloudFireBattleRepository.formatInrFromCoins(enteredCoins)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = EmeraldSafe)
                        Text(
                            text = "Coin Deposits & Credits",
                            style = MaterialTheme.typography.titleLarge,
                            color = FlameOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Add or deduct Coins for any registered player • Rate: 10 Coins = ₹1",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    OutlinedTextField(
                        value = playerQuery,
                        onValueChange = { playerQuery = it },
                        label = { Text("Search Player (Name, Gmail, or UID)") },
                        leadingIcon = { Icon(Icons.Default.PersonSearch, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_search_player_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredPlayers.take(5).forEach { player ->
                            val isSelected = player.userId == selectedPlayer.userId
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) FlameOrange.copy(alpha = 0.14f) else ObsidianElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) FlameOrange else ObsidianOutline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedTargetUid = player.userId }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (isSelected) {
                                                Icon(
                                                    Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = FlameOrange,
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
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${player.coins} Coins",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = FireCoinGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = CloudFireBattleRepository.formatInrFromCoins(player.coins),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSafe
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = "Target: ${selectedPlayer.callsign} • Balance: ${selectedPlayer.coins} Coins (${CloudFireBattleRepository.formatInrFromCoins(selectedPlayer.coins)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanPulse
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(100 to "₹10", 500 to "₹50", 1000 to "₹100").forEach { (coins, inr) ->
                            OutlinedButton(
                                onClick = { coinAmountInput = coins.toString() },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (coinAmountInput == coins.toString()) FlameOrange else ObsidianOutline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("+$coins ($inr)", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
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
                            label = { Text("Coins ($inrPreview)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = coinReasonInput,
                            onValueChange = { if (it.length <= 40) coinReasonInput = it },
                            label = { Text("Note / Reason") },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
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
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSafe, contentColor = ObsidianBg),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_grant_coins_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Coins", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val amt = coinAmountInput.toIntOrNull() ?: 0
                                onAdjustPlayerCoins(selectedPlayer.userId, amt, false, coinReasonInput)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmberRed, contentColor = TextPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_deduct_coins_button")
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Deduct", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminWithdrawTab(
    uiState: FireBattleUiState,
    onProcessUpiRedeem: (redeemId: String, approvePaid: Boolean, note: String) -> Unit
) {
    val requests = uiState.adminUpiRedeems
    val pendingCount = requests.count { it.status == "PENDING" }
    val pendingAmountInr = requests.filter { it.status == "PENDING" }.sumOf { it.amountInr }
    val paidAmountInr = requests.filter { it.status == "PAID" }.sumOf { it.amountInr }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatPill(
                    label = "Pending",
                    value = "$pendingCount (₹$pendingAmountInr)",
                    valueColor = FireCoinGold,
                    modifier = Modifier.weight(1f)
                )
                AdminStatPill(
                    label = "Total Paid",
                    value = "₹$paidAmountInr",
                    valueColor = EmeraldSafe,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            AdminUpiRedeemSectionCard(
                requests = requests,
                onProcessRedeem = onProcessUpiRedeem
            )
        }
    }
}

@Composable
fun AdminPlayersTab(
    players: List<PlayerProfile>,
    onQuickCreditCoins: (targetUserId: String, amount: Int, isGrant: Boolean, reason: String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(players, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) players
        else players.filter {
            it.callsign.lowercase().contains(q) ||
                it.gmail.lowercase().contains(q) ||
                it.gameUid.lowercase().contains(q)
        }
    }
    val totalCoinsInEconomy = players.sumOf { it.coins }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatPill(
                    label = "Total Players",
                    value = "${players.size}",
                    valueColor = CyanPulse,
                    modifier = Modifier.weight(1f)
                )
                AdminStatPill(
                    label = "Total Coins",
                    value = "$totalCoinsInEconomy",
                    valueColor = FireCoinGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search players (Name, Gmail, UID)") },
                leadingIcon = { Icon(Icons.Default.PersonSearch, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_players_search_input")
            )
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = TextSecondary)
                        Text("No matching players found.", color = TextSecondary)
                    }
                }
            }
        } else {
            items(filtered, key = { "admin_player_${it.userId}" }) { player ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = player.callsign,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "UID: ${player.gameUid.ifBlank { "Not set" }} • Matches: ${player.matchesPlayed}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (player.gmail.isNotBlank()) {
                                    Text(
                                        text = player.gmail,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanPulse
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.MonetizationOn,
                                        contentDescription = null,
                                        tint = FireCoinGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${player.coins}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = FireCoinGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = CloudFireBattleRepository.formatInrFromCoins(player.coins),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSafe
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onQuickCreditCoins(player.userId, 50, true, "Admin Quick Bonus")
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = EmeraldSafe, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+50 Coins", color = EmeraldSafe, style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    onQuickCreditCoins(player.userId, 100, true, "Admin Quick Bonus")
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, FireCoinGold.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = FireCoinGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+100 Coins", color = FireCoinGold, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsTab(
    uiState: FireBattleUiState,
    onPublishAnnouncement: (title: String, message: String) -> Unit,
    onSwitchToPlayer: () -> Unit,
    onLogout: () -> Unit
) {
    var noticeTitle by remember { mutableStateOf("") }
    var noticeMessage by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = FlameOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Broadcast Global Notice",
                            style = MaterialTheme.typography.titleLarge,
                            color = FlameOrange,
                            fontWeight = FontWeight.Bold
                        )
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
                        enabled = noticeTitle.trim().length >= 2 && noticeMessage.trim().length >= 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_send_notice_button")
                    ) {
                        Text("Send Announcement", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = CyanPulse)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "App Economy & Admin Info",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider(color = ObsidianOutline)
                    AdminInfoRow("Admin Email", uiState.profile.gmail.ifBlank { "Verified Admin" }, CyanPulse)
                    AdminInfoRow("Coin Conversion Rate", "10 Coins = ₹1", FireCoinGold)
                    AdminInfoRow("Referral Bonus", "1 Refer = 50 Coins", EmeraldSafe)
                    AdminInfoRow("UPI Redeem Tiers", "₹10, ₹50, ₹100, ₹200, ₹300, ₹500, ₹1000", TextPrimary)
                    AdminInfoRow("Pending UPI Requests", "${uiState.adminUpiRedeems.count { it.status == "PENDING" }}", FlameOrange)

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onSwitchToPlayer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = CyanPulse, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Player Mode", color = CyanPulse)
                        }
                        Button(
                            onClick = onLogout,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmberRed, contentColor = TextPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_settings_logout_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Logout", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdminInfoRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Spacer(modifier = Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.labelLarge, color = valueColor)
    }
}
