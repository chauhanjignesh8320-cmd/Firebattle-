package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameConfigEntity
import com.example.data.ManagedGamesCatalog
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.CoinGold
import com.example.ui.theme.TextOnGold

@Composable
internal fun AdminGamesControlTab(
    config: GameConfigEntity,
    onSaveConfig: (GameConfigEntity) -> Unit
) {
    var tickerInput by remember(config.tickerMessage) { mutableStateOf(config.tickerMessage) }
    var starterInput by remember(config.starterChips) { mutableStateOf(config.starterChips.toString()) }
    var refillInput by remember(config.refillChips) { mutableStateOf(config.refillChips.toString()) }

    val activeCount = ManagedGamesCatalog.count { config.isGameEnabled(it.id) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Master Maintenance Mode Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2336)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = null,
                            tint = if (config.maintenanceMode) ActionCrimson else ActionEmerald,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Global Maintenance Mode",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (config.maintenanceMode) {
                                    "All games PAUSED for players"
                                } else {
                                    "$activeCount / ${ManagedGamesCatalog.size} games LIVE now"
                                },
                                color = if (config.maintenanceMode) Color(0xFFFCA5A5) else Color(0xFF86EFAC),
                                fontSize = 12.sp
                            )
                        }
                    }
                    Switch(
                        checked = config.maintenanceMode,
                        onCheckedChange = { paused ->
                            onSaveConfig(config.copy(maintenanceMode = paused))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ActionCrimson,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = ActionEmerald
                        ),
                        modifier = Modifier.testTag("admin_maintenance_switch")
                    )
                }
            }
        }

        // Live Ticker & Free Bonus Config Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2336)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = CoinGold, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Live Lobby Banner & Bonuses", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    OutlinedTextField(
                        value = tickerInput,
                        onValueChange = { if (it.length <= 160) tickerInput = it },
                        label = { Text("Scrolling Ticker Message", color = Color(0xFF9CA3AF)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CoinGold,
                            unfocusedBorderColor = Color(0xFF374151),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("admin_ticker_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = starterInput,
                            onValueChange = { starterInput = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text("Starter Chips", color = Color(0xFF9CA3AF)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CoinGold,
                                unfocusedBorderColor = Color(0xFF374151),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = refillInput,
                            onValueChange = { refillInput = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text("Refill Chips", color = Color(0xFF9CA3AF)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CoinGold,
                                unfocusedBorderColor = Color(0xFF374151),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            val st = starterInput.toIntOrNull()?.coerceIn(100, 5000) ?: 1000
                            val rf = refillInput.toIntOrNull()?.coerceIn(100, 2000) ?: 500
                            onSaveConfig(
                                config.copy(
                                    tickerMessage = tickerInput.trim(),
                                    starterChips = st,
                                    refillChips = rf
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoinGold, contentColor = TextOnGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_config_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Banner & Bonus Settings", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Quick All ON / All OFF Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Control All ${ManagedGamesCatalog.size} Games",
                    color = CoinGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onSaveConfig(config.copy(disabledGames = emptyList(), maintenanceMode = false)) },
                        border = BorderStroke(1.dp, ActionEmerald),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("ALL ON", color = ActionEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onSaveConfig(config.copy(disabledGames = ManagedGamesCatalog.map { it.id })) },
                        border = BorderStroke(1.dp, ActionCrimson),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("ALL OFF", color = Color(0xFFFCA5A5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Individual Toggle Switch for Each Game
        items(ManagedGamesCatalog, key = { it.id }) { game ->
            val enabled = game.id !in config.disabledGames && !config.maintenanceMode
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2336)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.Casino,
                            contentDescription = null,
                            tint = if (enabled) CoinGold else Color(0xFF6B7280),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(game.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(game.category, color = Color(0xFF9CA3AF), fontSize = 11.sp)
                                Surface(
                                    color = if (enabled) ActionEmerald.copy(alpha = 0.2f) else ActionCrimson.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (enabled) "LIVE" else "PAUSED",
                                        color = if (enabled) Color(0xFF86EFAC) else Color(0xFFFCA5A5),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                    Switch(
                        checked = game.id !in config.disabledGames,
                        onCheckedChange = { turnOn ->
                            val nextDisabled = if (turnOn) {
                                config.disabledGames - game.id
                            } else {
                                (config.disabledGames + game.id).distinct()
                            }
                            onSaveConfig(config.copy(disabledGames = nextDisabled))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ActionEmerald,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFF4B5563)
                        ),
                        modifier = Modifier.testTag("admin_game_switch_${game.id}")
                    )
                }
            }
        }
    }
}
