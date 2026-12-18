package com.example.ui.screens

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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.FireBattleUiState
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
fun MissionsScreen(
    uiState: FireBattleUiState,
    onClaimDaily: () -> Unit,
    onClaimMission: (String) -> Unit,
    onRefreshMissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allClaimed = uiState.missions.isNotEmpty() && uiState.missions.all { it.claimed }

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
                            text = "Coin Missions",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Complete daily streaks & arena objectives",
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
                                text = "${uiState.profile.coins}",
                                style = MaterialTheme.typography.labelLarge,
                                color = FireCoinGold
                            )
                        }
                    }
                }
            }

            // 7-Day Daily Check-In Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(
                        1.dp,
                        if (uiState.canClaimDaily) FireCoinGold else ObsidianOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CardGiftcard,
                                    contentDescription = null,
                                    tint = FireCoinGold,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "7-Day Login Vault",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Current Streak: Day ${uiState.profile.dailyStreak}/7",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (day in 1..7) {
                                val reward = if (day == 7) 500 else 100 + (day - 1) * 50
                                val isCompleted = day <= uiState.profile.dailyStreak
                                val isCurrentTarget = uiState.canClaimDaily && day == ((uiState.profile.dailyStreak % 7) + 1)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isCurrentTarget -> FlameOrange.copy(alpha = 0.25f)
                                        isCompleted -> EmeraldSafe.copy(alpha = 0.18f)
                                        else -> ObsidianElevated
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            isCurrentTarget -> FireCoinGold
                                            isCompleted -> EmeraldSafe
                                            else -> ObsidianOutline
                                        }
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "D$day",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCurrentTarget) FireCoinGold else TextSecondary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "$reward",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isCompleted) EmeraldSafe else FireCoinGold
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = onClaimDaily,
                            enabled = uiState.canClaimDaily,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FireCoinGold,
                                contentColor = ObsidianBg,
                                disabledContainerColor = ObsidianElevated,
                                disabledContentColor = TextMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("claim_daily_button")
                        ) {
                            Text(
                                text = if (uiState.canClaimDaily) {
                                    "CLAIM +${uiState.nextDailyReward} FIRECOINS"
                                } else {
                                    "TODAY'S CHECK-IN CLAIMED"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Arena Quests",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    if (allClaimed) {
                        FilledTonalButton(
                            onClick = onRefreshMissions,
                            modifier = Modifier.testTag("refresh_missions_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Quests")
                        }
                    }
                }
            }

            items(uiState.missions, key = { it.id }) { mission ->
                val isReady = !mission.claimed && mission.currentProgress >= mission.targetCount
                val progress = (mission.currentProgress.toFloat() / mission.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(
                        1.dp,
                        when {
                            isReady -> FireCoinGold
                            mission.claimed -> EmeraldSafe.copy(alpha = 0.4f)
                            else -> ObsidianOutline
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Icon(
                                    imageVector = if (mission.claimed) Icons.Default.CheckCircle else Icons.Default.MilitaryTech,
                                    contentDescription = null,
                                    tint = if (mission.claimed) EmeraldSafe else FlameOrange,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = mission.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = mission.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = FireCoinGold.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "+${mission.rewardCoins} FC",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = FireCoinGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = if (mission.claimed) EmeraldSafe else FlameOrange,
                                trackColor = ObsidianElevated
                            )
                            Text(
                                text = "${mission.currentProgress}/${mission.targetCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }

                        if (isReady) {
                            Button(
                                onClick = { onClaimMission(mission.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FireCoinGold,
                                    contentColor = ObsidianBg
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("claim_mission_${mission.id}")
                            ) {
                                Text("CLAIM +${mission.rewardCoins} FIRECOINS")
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
