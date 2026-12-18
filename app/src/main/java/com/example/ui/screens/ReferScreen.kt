package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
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
fun ReferScreen(
    uiState: FireBattleUiState,
    onClaimDaily: () -> Unit,
    onClaimMission: (String) -> Unit,
    onRefreshMissions: () -> Unit,
    onRedeemReferral: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inviteInput by remember { mutableStateOf("") }
    var copiedNotice by remember { mutableStateOf(false) }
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
                Column {
                    Text(
                        text = "Refer & Earn Coins",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Invite friends, claim daily login coins & arena quests",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // Referral Code Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Your FireBattle Invite Code", style = MaterialTheme.typography.titleLarge, color = FireCoinGold)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianElevated,
                            border = BorderStroke(1.dp, ObsidianOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.profile.referralCode,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = FireCoinGold
                                )
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("FireBattle Code", uiState.profile.referralCode))
                                        copiedNotice = true
                                    },
                                    modifier = Modifier.testTag("copy_referral_button")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy invite code", tint = TextPrimary)
                                }
                            }
                        }
                        if (copiedNotice) {
                            Text("Code copied to clipboard!", style = MaterialTheme.typography.labelSmall, color = EmeraldSafe)
                        }

                        if (!uiState.profile.referralClaimed) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = inviteInput,
                                    onValueChange = { if (it.length <= 12) inviteInput = it.uppercase() },
                                    label = { Text("Enter Promo / Invite Code") },
                                    placeholder = { Text("FIRE2026") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { onRedeemReferral(inviteInput.ifBlank { "FIRE2026" }) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("redeem_referral_button")
                                ) {
                                    Text("+200 FC")
                                }
                            }
                        } else {
                            Text(
                                text = "Welcome Invite Bonus (+200 FC) claimed!",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldSafe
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = FireCoinGold, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("7-Day Login Vault", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text(
                                    "Current Streak: Day ${uiState.profile.dailyStreak}/7",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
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
                                        Text("D$day", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        Text("$reward", style = MaterialTheme.typography.labelMedium, color = FireCoinGold)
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
                                text = if (uiState.canClaimDaily) "CLAIM +${uiState.nextDailyReward} FIRECOINS" else "TODAY'S CHECK-IN CLAIMED"
                            )
                        }
                    }
                }
            }

            // Missions Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Arena Coin Quests", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    if (allClaimed) {
                        FilledTonalButton(onClick = onRefreshMissions) {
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
                    border = BorderStroke(1.dp, if (isReady) FireCoinGold else ObsidianOutline),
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
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (mission.claimed) Icons.Default.CheckCircle else Icons.Default.MilitaryTech,
                                    contentDescription = null,
                                    tint = if (mission.claimed) EmeraldSafe else FlameOrange
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(mission.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(mission.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            }
                            Text("+${mission.rewardCoins} FC", style = MaterialTheme.typography.labelLarge, color = FireCoinGold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = if (mission.claimed) EmeraldSafe else FlameOrange,
                                trackColor = ObsidianElevated
                            )
                            Text("${mission.currentProgress}/${mission.targetCount}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }

                        if (isReady) {
                            Button(
                                onClick = { onClaimMission(mission.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = FireCoinGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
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
