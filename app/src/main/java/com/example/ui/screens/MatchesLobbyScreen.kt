package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.EsportMatchEntity
import com.example.model.ArenaMode
import com.example.ui.FireBattleUiState
import com.example.ui.theme.CyanPulse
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
fun MatchesLobbyScreen(
    uiState: FireBattleUiState,
    initialStatusFilter: String?,
    initialCategoryFilter: String?,
    onBack: () -> Unit,
    onJoinAndPlay: (EsportMatchEntity) -> Unit,
    onQuickPlayMode: (ArenaMode) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedStatus by remember(initialStatusFilter) {
        mutableStateOf(initialStatusFilter ?: "ALL")
    }

    val filteredMatches = remember(uiState.esportMatches, selectedStatus, initialCategoryFilter) {
        uiState.esportMatches.filter { match ->
            val matchesStatus = selectedStatus == "ALL" || match.status == selectedStatus
            val matchesCategory = initialCategoryFilter == null ||
                initialCategoryFilter == "ALL_MATCHES" ||
                match.categoryId == initialCategoryFilter
            matchesStatus && matchesCategory
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("matches_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                        Column {
                            Text(
                                text = initialCategoryFilter?.replace('_', ' ') ?: "Coin Matches",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (uiState.profile.gameUid.isNotBlank()) {
                                    "Joining as UID: ${uiState.profile.gameUid} (${uiState.profile.callsign})"
                                } else {
                                    "Join with Coins & play"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (uiState.profile.gameUid.isNotBlank()) FireCoinGold else TextSecondary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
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

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL", "UPCOMING", "ONGOING", "COMPLETED").forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            label = { Text(status, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FlameOrange,
                                selectedLabelColor = ObsidianBg
                            )
                        )
                    }
                }
            }

            if (filteredMatches.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                        border = BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "No matches added yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Admin can add matches from the Admin Panel anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Button(
                                onClick = { onQuickPlayMode(ArenaMode.SKIRMISH) },
                                colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Play Free Pyro Skirmish")
                            }
                        }
                    }
                }
            } else {
                items(filteredMatches, key = { it.id }) { match ->
                    EsportMatchCard(
                        match = match,
                        isJoined = uiState.isMatchJoined(match.id),
                        userCoins = uiState.profile.coins,
                        onAction = { onJoinAndPlay(match) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun EsportMatchCard(
    match: EsportMatchEntity,
    isJoined: Boolean,
    userCoins: Int,
    onAction: () -> Unit
) {
    val canAfford = userCoins >= match.entryFeeCoins || isJoined
    val statusColor = when (match.status) {
        "ONGOING" -> EmeraldSafe
        "COMPLETED" -> TextSecondary
        else -> FireCoinGold
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, if (isJoined) EmeraldSafe.copy(alpha = 0.6f) else ObsidianOutline),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(match.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Map, contentDescription = null, tint = CyanPulse, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${match.mapName} • ${match.categoryId.replace('_', ' ')}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = match.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MatchMetricBox("Prize Pool", "${match.prizePoolCoins} Coins", FireCoinGold, Modifier.weight(1f))
                MatchMetricBox("Per KO", "+${match.perKillCoins} Coins", EmeraldSafe, Modifier.weight(1f))
                MatchMetricBox(
                    "Entry Fee",
                    if (match.entryFeeCoins == 0) "FREE" else "${match.entryFeeCoins} Coins",
                    CyanPulse,
                    Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Groups, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                LinearProgressIndicator(
                    progress = { (match.joinedPlayers.toFloat() / match.maxPlayers.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = FlameOrange,
                    trackColor = ObsidianElevated
                )
                Text(
                    text = "${match.joinedPlayers}/${match.maxPlayers}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            if (match.status != "COMPLETED") {
                Button(
                    onClick = onAction,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isJoined) EmeraldSafe else FlameOrange,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("match_action_${match.id}")
                ) {
                    Icon(
                        imageVector = if (isJoined) Icons.Default.PlayArrow else Icons.Default.EmojiEvents,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isJoined -> "PLAY MATCH NOW"
                            match.entryFeeCoins == 0 -> "JOIN FREE & PLAY"
                            canAfford -> "JOIN (${match.entryFeeCoins} Coins) & PLAY"
                            else -> "NEED ${match.entryFeeCoins} Coins"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchMetricBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianElevated,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
