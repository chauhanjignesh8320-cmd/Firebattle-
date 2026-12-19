package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CloudFireBattleRepository
import com.example.model.EsportCategory
import com.example.ui.FireBattleUiState
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmberRed
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val AdminTopBarBg = Color(0xFF141826)
private val AdminNavBg = Color(0xFF141826)
private val AdminNavIndicator = Color(0xFF6B341E)
private val AdminFieldBg = Color(0xFF1E2433)
private val AdminCanvasBg = Color(0xFF0E121D)
private val AdminBorder = Color(0xFF2B3447)

private enum class AdminTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    MATCHES("Matches", Icons.Default.EmojiEvents, "admin_tab_matches"),
    DEPOSITS("Deposits", Icons.Default.ArrowDownward, "admin_tab_deposits"),
    WITHDRAW("Withdraw", Icons.Default.ArrowUpward, "admin_tab_withdraw"),
    PLAYERS("Players", Icons.Default.Groups, "admin_tab_players"),
    SETTINGS("Settings", Icons.Default.Settings, "admin_tab_settings")
}

private data class TournamentPreset(
    val chipLabel: String,
    val modeLabel: String,
    val categoryId: String,
    val formatLabel: String,
    val slots: Int,
    val title: String,
    val map: String,
    val entryCoins: Int,
    val perKillCoins: Int,
    val prizeCoins: Int
)

private val QUICK_PRESETS = listOf(
    TournamentPreset(
        chipLabel = "1vs1 Lone Wolf",
        modeLabel = "Lone Wolf",
        categoryId = EsportCategory.LONE_WOLF.id,
        formatLabel = "1vs1 (2)",
        slots = 2,
        title = "1v1 Lone Wolf Duel",
        map = "Iron Cage",
        entryCoins = 100,
        perKillCoins = 20,
        prizeCoins = 180
    ),
    TournamentPreset(
        chipLabel = "2vs2 CS Duo",
        modeLabel = "Clash Squad",
        categoryId = EsportCategory.TWO_V_TWO.id,
        formatLabel = "2vs2 (4)",
        slots = 4,
        title = "2v2 CS Duo Clash",
        map = "Bermuda",
        entryCoins = 150,
        perKillCoins = 30,
        prizeCoins = 500
    ),
    TournamentPreset(
        chipLabel = "4vs4 CS Squad",
        modeLabel = "Clash Squad",
        categoryId = EsportCategory.FOUR_V_FOUR.id,
        formatLabel = "4vs4 (8)",
        slots = 8,
        title = "4v4 CS Squad Cup",
        map = "Nexterra",
        entryCoins = 200,
        perKillCoins = 40,
        prizeCoins = 1200
    ),
    TournamentPreset(
        chipLabel = "Full Map BR",
        modeLabel = "Custom",
        categoryId = EsportCategory.FULL_MAP.id,
        formatLabel = "BR (48)",
        slots = 48,
        title = "Custom Full Map #1",
        map = "Bermuda",
        entryCoins = 50,
        perKillCoins = 20,
        prizeCoins = 2000
    )
)

private val MATCH_MODES = listOf(
    "Custom" to EsportCategory.FULL_MAP.id,
    "Clash Squad" to EsportCategory.CLASH_SQUAD.id,
    "Lone Wolf" to EsportCategory.LONE_WOLF.id
)

private val TEAM_FORMATS = listOf(
    "1vs1 (2)" to 2,
    "2vs2 (4)" to 4,
    "3vs3 (6)" to 6,
    "4vs4 (8)" to 8,
    "BR (48)" to 48
)

private val SUPPORTED_GAMES = listOf(
    "Free Fire MAX",
    "BGMI",
    "Call of Duty Mobile",
    "FireBattle Arena"
)

@Composable
fun AdminPanelScreen(
    uiState: FireBattleUiState,
    onBack: () -> Unit,
    onAdjustPlayerCoins: (targetUserId: String, amount: Int, isGrant: Boolean, reason: String) -> Unit,
    onCreateMatch: (
        categoryId: String,
        title: String,
        mapName: String,
        entryFee: Int,
        prizePool: Int,
        status: String,
        perKillCoins: Int,
        maxPlayers: Int
    ) -> Unit,
    onUpdateMatchStatus: (matchId: String, newStatus: String) -> Unit,
    onDeleteMatch: (matchId: String) -> Unit,
    onPublishAnnouncement: (title: String, message: String) -> Unit,
    onProcessUpiRedeem: (redeemId: String, approvePaid: Boolean, note: String) -> Unit,
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableStateOf(AdminTab.MATCHES) }
    val players = uiState.allPlayersForAdmin.ifEmpty { listOf(uiState.profile) }
    val pendingRedeems = uiState.adminUpiRedeems.count { it.status == "PENDING" }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AdminCanvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            AdminConsoleTopBar(
                onSwitchToPlayer = onBack,
                onLogout = onLogout
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = AdminNavBg,
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {
                AdminTab.entries.forEach { tab ->
                    val selected = selectedTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = tab },
                        icon = {
                            if (tab == AdminTab.WITHDRAW && pendingRedeems > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = FlameOrange, contentColor = Color.White) {
                                            Text("$pendingRedeems")
                                        }
                                    }
                                ) {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            } else {
                                Icon(tab.icon, contentDescription = tab.label)
                            }
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FlameOrange,
                            selectedTextColor = FlameOrange,
                            indicatorColor = AdminNavIndicator,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        ),
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (selectedTab) {
                AdminTab.MATCHES -> AdminMatchesTab(
                    uiState = uiState,
                    onCreateMatch = onCreateMatch,
                    onUpdateMatchStatus = onUpdateMatchStatus,
                    onDeleteMatch = onDeleteMatch
                )

                AdminTab.DEPOSITS -> AdminDepositsTab(
                    uiState = uiState,
                    players = players,
                    onAdjustPlayerCoins = onAdjustPlayerCoins
                )

                AdminTab.WITHDRAW -> AdminWithdrawTab(
                    uiState = uiState,
                    onProcessUpiRedeem = onProcessUpiRedeem
                )

                AdminTab.PLAYERS -> AdminPlayersTab(
                    players = players,
                    onQuickCreditCoins = onAdjustPlayerCoins
                )

                AdminTab.SETTINGS -> AdminSettingsTab(
                    uiState = uiState,
                    onPublishAnnouncement = onPublishAnnouncement,
                    onSwitchToPlayer = onBack,
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
private fun AdminConsoleTopBar(
    onSwitchToPlayer: () -> Unit,
    onLogout: () -> Unit
) {
    Surface(
        color = AdminTopBarBg,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF2B1C19),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "FireBattle Admin",
                            tint = FlameOrange,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "FIREBATTLE",
                    style = MaterialTheme.typography.titleMedium,
                    color = FlameOrange,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Segmented Player | Admin pill switch matching screenshot
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF1F2534),
                    border = BorderStroke(1.dp, AdminBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 60.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onSwitchToPlayer)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("admin_switch_player_pill"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Player",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 60.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(FlameOrange)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("admin_active_pill"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Admin",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.testTag("admin_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout",
                        tint = EmberRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminMatchesTab(
    uiState: FireBattleUiState,
    onCreateMatch: (
        categoryId: String,
        title: String,
        mapName: String,
        entryFee: Int,
        prizePool: Int,
        status: String,
        perKillCoins: Int,
        maxPlayers: Int
    ) -> Unit,
    onUpdateMatchStatus: (matchId: String, newStatus: String) -> Unit,
    onDeleteMatch: (matchId: String) -> Unit
) {
    var selectedModeLabel by remember { mutableStateOf("Custom") }
    var selectedCategoryId by remember { mutableStateOf(EsportCategory.FULL_MAP.id) }
    var selectedFormatLabel by remember { mutableStateOf("BR (48)") }
    var matchTitle by remember { mutableStateOf("") }
    var selectedGame by remember { mutableStateOf(SUPPORTED_GAMES.first()) }
    var gameMenuExpanded by remember { mutableStateOf(false) }
    var matchTime by remember { mutableStateOf("") }
    var matchMap by remember { mutableStateOf("") }
    var entryFeeInput by remember { mutableStateOf("") }
    var perKillInput by remember { mutableStateOf("") }
    var prizePoolInput by remember { mutableStateOf("") }
    var slotsInput by remember { mutableStateOf("48") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = AdminFieldBg,
        unfocusedContainerColor = AdminFieldBg,
        focusedBorderColor = FlameOrange,
        unfocusedBorderColor = AdminBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedPlaceholderColor = TextSecondary,
        unfocusedPlaceholderColor = TextSecondary,
        focusedLabelColor = FlameOrange,
        unfocusedLabelColor = TextSecondary
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // + Create New Tournament Card matching screenshot
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, AdminBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "+ Create New Tournament",
                        style = MaterialTheme.typography.titleLarge,
                        color = FlameOrange,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Quick Mode & Profit Presets (FF MAX / BGMI)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QUICK_PRESETS.forEach { preset ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF1D2331),
                                border = BorderStroke(
                                    1.dp,
                                    if (matchTitle == preset.title) FlameOrange else AdminBorder
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedModeLabel = preset.modeLabel
                                        selectedCategoryId = preset.categoryId
                                        selectedFormatLabel = preset.formatLabel
                                        slotsInput = preset.slots.toString()
                                        matchTitle = preset.title
                                        matchMap = preset.map
                                        entryFeeInput = preset.entryCoins.toString()
                                        perKillInput = preset.perKillCoins.toString()
                                        prizePoolInput = preset.prizeCoins.toString()
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = preset.chipLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Match Mode",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MATCH_MODES.forEach { (label, catId) ->
                            val isSelected = selectedModeLabel == label
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) FlameOrange else Color(0xFF1D2331),
                                border = BorderStroke(1.dp, if (isSelected) FlameOrange else AdminBorder),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedModeLabel = label
                                        selectedCategoryId = catId
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) Color.White else TextPrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Team Format & Default Slots",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TEAM_FORMATS.forEach { (label, slots) ->
                            val isSelected = selectedFormatLabel == label
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) FlameOrange.copy(alpha = 0.22f) else Color(0xFF1D2331),
                                border = BorderStroke(1.dp, if (isSelected) FlameOrange else AdminBorder),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedFormatLabel = label
                                        slotsInput = slots.toString()
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) FlameOrange else TextPrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = matchTitle,
                        onValueChange = { if (it.length <= 60) matchTitle = it },
                        placeholder = { Text("Match Title (e.g. Custom Full Map #1)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_match_title_input")
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AdminFieldBg,
                            border = BorderStroke(1.dp, AdminBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { gameMenuExpanded = true }
                                .testTag("admin_game_dropdown")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Game: $selectedGame",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Select game",
                                    tint = FlameOrange
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = gameMenuExpanded,
                            onDismissRequest = { gameMenuExpanded = false },
                            modifier = Modifier.background(ObsidianElevated)
                        ) {
                            SUPPORTED_GAMES.forEach { game ->
                                DropdownMenuItem(
                                    text = { Text(game, color = TextPrimary) },
                                    onClick = {
                                        selectedGame = game
                                        gameMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = matchTime,
                            onValueChange = { if (it.length <= 20) matchTime = it },
                            placeholder = { Text("Time (Today 8:30 PM)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = matchMap,
                            onValueChange = { if (it.length <= 24) matchMap = it },
                            placeholder = { Text("Map (Iron Cage / Bermuda)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = entryFeeInput,
                            onValueChange = { entryFeeInput = it.filter { ch -> ch.isDigit() }.take(5) },
                            placeholder = { Text("Entry (Coins)") },
                            supportingText = {
                                val v = entryFeeInput.toIntOrNull()
                                if (v != null && v > 0) {
                                    Text("≈ ${CloudFireBattleRepository.formatInrFromCoins(v)}", color = CyanPulse)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = perKillInput,
                            onValueChange = { perKillInput = it.filter { ch -> ch.isDigit() }.take(4) },
                            placeholder = { Text("Per Kill (Coins)") },
                            supportingText = {
                                val v = perKillInput.toIntOrNull()
                                if (v != null && v > 0) {
                                    Text("≈ ${CloudFireBattleRepository.formatInrFromCoins(v)}", color = CyanPulse)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = prizePoolInput,
                            onValueChange = { prizePoolInput = it.filter { ch -> ch.isDigit() }.take(6) },
                            placeholder = { Text("Prize Pool (Coins)") },
                            supportingText = {
                                val v = prizePoolInput.toIntOrNull()
                                if (v != null && v > 0) {
                                    Text("≈ ${CloudFireBattleRepository.formatInrFromCoins(v)}", color = CyanPulse)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = slotsInput,
                            onValueChange = { slotsInput = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = { Text("Player Slots (2..200)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = {
                            val combinedMap = buildString {
                                append(matchMap.trim().ifEmpty { "Bermuda" })
                                if (matchTime.isNotBlank()) {
                                    append(" • ")
                                    append(matchTime.trim())
                                }
                            }.take(40)
                            val entryCoins = entryFeeInput.toIntOrNull() ?: 0
                            val perKillCoins = perKillInput.toIntOrNull() ?: 15
                            val prizeCoins = prizePoolInput.toIntOrNull() ?: 500
                            val maxSlots = (slotsInput.toIntOrNull() ?: 48).coerceIn(2, 200)
                            onCreateMatch(
                                selectedCategoryId,
                                matchTitle,
                                combinedMap,
                                entryCoins,
                                prizeCoins,
                                "UPCOMING",
                                perKillCoins,
                                maxSlots
                            )
                            matchTitle = ""
                        },
                        enabled = matchTitle.trim().length >= 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FlameOrange,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("admin_publish_match_button")
                    ) {
                        Text(
                            text = "Publish Tournament",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (uiState.esportMatches.isNotEmpty()) {
            item {
                Text(
                    text = "Active Tournaments (${uiState.esportMatches.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(uiState.esportMatches, key = { "admin_match_${it.id}" }) { match ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, AdminBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = match.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${match.mapName} • ${match.joinedPlayers}/${match.maxPlayers} slots • Prize ${match.prizePoolCoins} Coins",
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
                                    selectedContainerColor = FlameOrange,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
