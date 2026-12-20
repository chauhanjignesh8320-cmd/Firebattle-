package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.CoinPayUiState
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.FeltBorder
import com.example.ui.theme.FeltSurface
import com.example.ui.theme.FeltSurfaceElevated
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldDeep
import com.example.ui.theme.TextOnFelt
import com.example.ui.theme.TextOnFeltMuted
import com.example.ui.theme.TextOnGold
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TeenPattiProfileScreen(
    uiState: CoinPayUiState,
    onOpenAdmin: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onUpdateName: (String) -> Unit,
    onLogout: () -> Unit
) {
    var showEditName by remember { mutableStateOf(false) }
    var showRankings by remember { mutableStateOf(false) }
    var editedName by remember(uiState.profile.callsign) { mutableStateOf(uiState.profile.callsign) }
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }

    RoyalFeltBackground(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Player Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = RoyalGoldBright
                )
            }

            // Identity Card
            item {
                Surface(
                    color = FeltSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, RoyalGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(RoyalGoldBright, RoyalGoldDeep))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.profile.callsign.take(1).uppercase().ifBlank { "P" },
                                color = TextOnGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.profile.callsign.ifBlank { "Player" },
                                color = TextOnFelt,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = uiState.profile.gmail.ifBlank { "Signed in via Mobile OTP" },
                                color = TextOnFeltMuted,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Chips: ${numFmt.format(uiState.profile.coins)} • Total Won: ${numFmt.format(uiState.profile.totalCoinsEarned)}",
                                color = RoyalGoldBright,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(
                            onClick = {
                                editedName = uiState.profile.callsign
                                showEditName = true
                            },
                            modifier = Modifier.testTag("profile_edit_name_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit player name",
                                tint = RoyalGoldBright
                            )
                        }
                    }
                }
            }

            // Options Card
            item {
                Surface(
                    color = FeltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, FeltBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        ProfileRowItem(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            title = "Hand Rankings & Rules",
                            subtitle = "Trail, Pure Sequence, Muflis & Joker guide",
                            onClick = { showRankings = true }
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Announcements", color = TextOnFelt, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("Updates & event notices", color = TextOnFeltMuted, fontSize = 11.sp)
                                }
                            }
                            Switch(
                                checked = uiState.profile.importanceNoticeEnabled,
                                onCheckedChange = onToggleNotifications,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TextOnGold,
                                    checkedTrackColor = RoyalGold
                                )
                            )
                        }
                        if (uiState.isAdmin) {
                            ProfileRowItem(
                                icon = Icons.Default.AdminPanelSettings,
                                title = "Admin Console",
                                subtitle = "Manage player chips & announcements",
                                onClick = onOpenAdmin
                            )
                        }
                    }
                }
            }

            // Entertainment Disclaimer
            item {
                Surface(
                    color = FeltSurfaceElevated,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, FeltBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = RoyalGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.virtual_chips_notice),
                            color = TextOnFeltMuted,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Sign Out
            item {
                OutlinedButton(
                    onClick = onLogout,
                    border = BorderStroke(1.dp, ActionCrimson),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("profile_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = Color(0xFFFCA5A5),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out", color = Color(0xFFFCA5A5), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showEditName) {
        AlertDialog(
            onDismissRequest = { showEditName = false },
            containerColor = FeltSurface,
            title = { Text("Update Player Name", color = RoyalGold, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { if (it.length <= 24) editedName = it },
                    label = { Text("Display Name", color = TextOnFeltMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = FeltBorder,
                        focusedTextColor = TextOnFelt,
                        unfocusedTextColor = TextOnFelt
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateName(editedName.trim())
                        showEditName = false
                    },
                    enabled = editedName.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = TextOnGold)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditName = false }) {
                    Text("Cancel", color = TextOnFeltMuted)
                }
            }
        )
    }

    if (showRankings) {
        HandRankingsDialog(onDismiss = { showRankings = false })
    }
}

@Composable
private fun ProfileRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = RoyalGold,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextOnFelt, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = TextOnFeltMuted, fontSize = 11.sp)
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = TextOnFeltMuted
        )
    }
}
