package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.FireBattleUiState
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class ProfileSheetType {
    MY_PROFILE,
    MY_STATISTICS,
    TOP_PLAYERS,
    NOTIFICATIONS,
    CONTACT_US,
    FAQ,
    ABOUT_US,
    PRIVACY_POLICY,
    TERMS
}

@Composable
fun ProfileDetailDialogs(
    sheetType: ProfileSheetType?,
    uiState: FireBattleUiState,
    onDismiss: () -> Unit,
    onUpdateIdentity: (callsign: String, gmail: String, gameUid: String) -> Unit
) {
    if (sheetType == null) return
    val profile = uiState.profile
    val clipboard = LocalClipboardManager.current

    when (sheetType) {
        ProfileSheetType.MY_PROFILE -> {
            var draftCallsign by remember(profile.callsign) { mutableStateOf(profile.callsign) }
            var draftGmail by remember(profile.gmail) { mutableStateOf(profile.gmail) }
            var draftUid by remember(profile.gameUid) { mutableStateOf(profile.gameUid) }

            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ObsidianCard,
                title = { Text("My Profile", color = TextPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = draftCallsign,
                            onValueChange = { if (it.length <= 16) draftCallsign = it },
                            label = { Text("In-Game Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draftGmail,
                            onValueChange = { draftGmail = it },
                            label = { Text("Gmail ID") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = draftUid,
                            onValueChange = { draftUid = it.filter { c -> c.isLetterOrDigit() }.take(15) },
                            label = { Text("Game UID") },
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                            trailingIcon = {
                                if (draftUid.isNotBlank()) {
                                    IconButton(onClick = { clipboard.setText(AnnotatedString(draftUid)) }) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy UID", tint = CyanPulse)
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onUpdateIdentity(draftCallsign, draftGmail, draftUid)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = Color.White)
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                }
            )
        }

        ProfileSheetType.MY_STATISTICS -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ObsidianCard,
                title = { Text("My Statistics", color = TextPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatRow("Matches Played", "${profile.matchesPlayed}")
                        StatRow("Matches Won", "${profile.wins}")
                        StatRow("Total Kills", "${profile.totalKills}")
                        StatRow("Best Wave", "${profile.bestWave}")
                        StatRow("Prize Won", "${profile.totalCoinsEarned} Coins", FireCoinGold)
                        StatRow("Current Balance", "${profile.coins} Coins", EmeraldSafe)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = Color.White)
                    ) {
                        Text("Close")
                    }
                }
            )
        }

        ProfileSheetType.TOP_PLAYERS -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ObsidianCard,
                title = { Text("Top Players", color = TextPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val leaders = uiState.leaderboard
                        if (leaders.isEmpty()) {
                            Text("Leaderboard updates as players compete.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        } else {
                            leaders.take(5).forEachIndexed { index, leader ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ObsidianElevated,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = FireCoinGold, modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text("#${index + 1} ${leader.callsign}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                                Text(
                                                    text = "UID: ${leader.gameUid.ifBlank { "Not set" }} • ${leader.totalKills} Kills",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                        Text("${leader.totalCoinsEarned} Coins", style = MaterialTheme.typography.labelLarge, color = FireCoinGold)
                                    }
                                }
                            }
                        }
                        if (uiState.matchRecords.isNotEmpty()) {
                            Text("Your Best Match Results", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            uiState.matchRecords.sortedByDescending { it.coinsEarned }.take(3).forEach { rec ->
                                StatRow("${rec.modeTitle} (${rec.kills} KOs)", "${rec.coinsEarned} Coins", CyanPulse)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = Color.White)
                    ) {
                        Text("Close")
                    }
                }
            )
        }

        ProfileSheetType.NOTIFICATIONS -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = ObsidianCard,
                title = { Text("Notifications", color = TextPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (uiState.notifications.isEmpty()) {
                            Text("No notifications right now.", color = TextSecondary)
                        } else {
                            uiState.notifications.take(6).forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ObsidianElevated,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(item.title, style = MaterialTheme.typography.titleSmall, color = FireCoinGold)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(item.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = Color.White)
                    ) {
                        Text("Close")
                    }
                }
            )
        }

        ProfileSheetType.CONTACT_US -> {
            SimpleInfoDialog(
                title = "Contact Us",
                body = "Need help with matches, Game UID, or Coins?\n\nSupport Email: support@firebattle.app\nIn-App Support Hours: 10:00 AM – 8:00 PM",
                onDismiss = onDismiss
            )
        }

        ProfileSheetType.FAQ -> {
            SimpleInfoDialog(
                title = "FAQ",
                body = "1. How do I update my Game UID?\nOpen Profile > My Profile to edit your Name, Gmail, and Game UID anytime.\n\n2. How do Coins work?\nJoin Upcoming or Ongoing matches using Coins and win Prize Pool & Per-Kill Coins.",
                onDismiss = onDismiss
            )
        }

        ProfileSheetType.ABOUT_US -> {
            SimpleInfoDialog(
                title = "About Us",
                body = "FireBattle v1.0\n\nFireBattle is a skill-based virtual Coin esports match hub. Create or join custom match rooms using your Game UID.",
                onDismiss = onDismiss
            )
        }

        ProfileSheetType.PRIVACY_POLICY -> {
            SimpleInfoDialog(
                title = "Privacy Policy",
                body = "Your In-Game Name, Gmail ID, Game UID, and Coin history are stored securely on your device and used strictly for match registration and profile display.",
                onDismiss = onDismiss
            )
        }

        ProfileSheetType.TERMS -> {
            SimpleInfoDialog(
                title = "Terms & Conditions",
                body = "All Coins inside FireBattle are virtual in-app coins for match entry and prize tracking. Fair play and accurate Game UID entry are required for all lobbies.",
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    valueColor: Color = TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
private fun SimpleInfoDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text(title, color = TextPrimary) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary) },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = Color.White)
            ) {
                Text("OK")
            }
        }
    )
}
