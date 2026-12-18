package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.game.ArenaScreen
import com.example.model.ArenaMode
import com.example.ui.FireBattleViewModel
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.BattleHubScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MatchesLobbyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReferScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.EmberRed
import com.example.ui.theme.FireBattleTheme
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

const val ROUTE_HOME = "home"
const val ROUTE_WALLET = "wallet"
const val ROUTE_REFER = "refer"
const val ROUTE_HISTORY = "history"
const val ROUTE_PROFILE = "profile"
const val ROUTE_ADMIN = "admin"
const val ROUTE_MATCHES = "matches?status={status}&category={category}"

private val NavBarBg = Color(0xFF141726)
private val NavIndicatorPill = Color(0xFF6B341E)

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelDestinations = listOf(
    NavDestination(
        route = ROUTE_HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home_tab"
    ),
    NavDestination(
        route = ROUTE_WALLET,
        labelRes = R.string.nav_wallet,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_wallet_tab"
    ),
    NavDestination(
        route = ROUTE_REFER,
        labelRes = R.string.nav_refer,
        selectedIcon = Icons.Filled.CardGiftcard,
        unselectedIcon = Icons.Outlined.CardGiftcard,
        testTag = "nav_refer_tab"
    ),
    NavDestination(
        route = ROUTE_HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_history_tab"
    ),
    NavDestination(
        route = ROUTE_PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile_tab"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FireBattleTheme {
                FireBattleApp()
            }
        }
    }
}

@Composable
fun FireBattleApp(
    viewModel: FireBattleViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val matchSummary by viewModel.activeMatchResult.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isFullScreen = currentRoute?.startsWith("arena/") == true ||
        currentRoute == ROUTE_ADMIN ||
        currentRoute?.startsWith("matches") == true
    var arenaRunId by remember { mutableIntStateOf(0) }

    var showAdminPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    val claimableCount = remember(uiState.canClaimDaily, uiState.missions) {
        val daily = if (uiState.canClaimDaily) 1 else 0
        val readyMissions = uiState.missions.count { !it.claimed && it.currentProgress >= it.targetCount }
        daily + readyMissions
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF111422)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = FlameOrange)
        }
        return
    }

    if (!uiState.profile.isLoggedIn) {
        LoginScreen(
            existingProfile = uiState.profile,
            onSubmitLogin = viewModel::loginOrRegister,
            onContinueAsGuest = viewModel::continueAsGuest
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111422))
    ) {
        val useNavRail = maxWidth >= 600.dp && !isFullScreen

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    containerColor = NavBarBg,
                    contentColor = TextPrimary
                ) {
                    TopLevelDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(ROUTE_HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                NavTabIcon(
                                    dest = dest,
                                    selected = selected,
                                    badgeCount = if (dest.route == ROUTE_REFER) claimableCount else 0
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color(0xFFFF7A2F),
                                indicatorColor = NavIndicatorPill,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color(0xFF111422),
                contentWindowInsets = if (currentRoute?.startsWith("arena/") == true) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && !isFullScreen) {
                        NavigationBar(
                            containerColor = NavBarBg,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            TopLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(dest.route) {
                                            popUpTo(ROUTE_HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        NavTabIcon(
                                            dest = dest,
                                            selected = selected,
                                            badgeCount = if (dest.route == ROUTE_REFER) claimableCount else 0
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = Color(0xFFFF7A2F),
                                        indicatorColor = NavIndicatorPill,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(ROUTE_HOME) {
                        BattleHubScreen(
                            uiState = uiState,
                            onOpenMatchesByStatus = { status ->
                                navController.navigate("matches?status=$status&category=ALL")
                            },
                            onOpenCategory = { category ->
                                val catParam = if (category.id == "ALL_MATCHES") "ALL_MATCHES" else category.id
                                navController.navigate("matches?status=ALL&category=$catParam")
                            },
                            onViewAllMatches = {
                                navController.navigate("matches?status=ALL&category=ALL_MATCHES")
                            },
                            onOpenWallet = {
                                navController.navigate(ROUTE_WALLET) {
                                    popUpTo(ROUTE_HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenAdmin = {
                                pinInput = ""
                                pinError = false
                                showAdminPinDialog = true
                            },
                            onMarkNotificationsRead = viewModel::markNotificationsRead
                        )
                    }
                    composable(ROUTE_WALLET) {
                        WalletScreen(
                            uiState = uiState,
                            onClaimDaily = viewModel::claimDailyCheckIn,
                            onClaimCoinChest = viewModel::claimLuckyCoinSpin,
                            onClaimLowBalanceRefill = viewModel::claimLowBalanceCoinRefill,
                            onOpenMatches = {
                                navController.navigate("matches?status=ALL&category=ALL_MATCHES")
                            },
                            onOpenArmory = {
                                navController.navigate(ROUTE_PROFILE) {
                                    popUpTo(ROUTE_HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenAdmin = {
                                pinInput = ""
                                pinError = false
                                showAdminPinDialog = true
                            }
                        )
                    }
                    composable(ROUTE_REFER) {
                        ReferScreen(
                            uiState = uiState,
                            onClaimDaily = viewModel::claimDailyCheckIn,
                            onClaimMission = viewModel::claimMission,
                            onRefreshMissions = viewModel::refreshMissions,
                            onRedeemReferral = viewModel::claimReferralBonus
                        )
                    }
                    composable(ROUTE_HISTORY) {
                        HistoryScreen(uiState = uiState)
                    }
                    composable(ROUTE_PROFILE) {
                        ProfileScreen(
                            uiState = uiState,
                            upgradeCostProvider = viewModel::gearUpgradeCost,
                            onUpgradeGear = viewModel::upgradeGear,
                            onUnlockOrEquipSkin = viewModel::unlockOrEquipSkin,
                            onUpdateIdentity = viewModel::updatePlayerIdentity,
                            onLogout = viewModel::logoutAccount,
                            onOpenAdmin = {
                                pinInput = ""
                                pinError = false
                                showAdminPinDialog = true
                            }
                        )
                    }
                    composable(
                        route = ROUTE_MATCHES,
                        arguments = listOf(
                            navArgument("status") { type = NavType.StringType; defaultValue = "ALL" },
                            navArgument("category") { type = NavType.StringType; defaultValue = "ALL_MATCHES" }
                        )
                    ) { entry ->
                        val statusArg = entry.arguments?.getString("status") ?: "ALL"
                        val catArg = entry.arguments?.getString("category") ?: "ALL_MATCHES"
                        MatchesLobbyScreen(
                            uiState = uiState,
                            initialStatusFilter = if (statusArg == "ALL") null else statusArg,
                            initialCategoryFilter = if (catArg == "ALL") null else catArg,
                            onBack = { navController.popBackStack() },
                            onJoinAndPlay = { match ->
                                viewModel.joinEsportMatch(match.id) { joinedMatch ->
                                    val mode = ArenaMode.fromId(joinedMatch.arenaModeId)
                                    viewModel.startArenaMatch(mode, waiveFee = true) {
                                        arenaRunId++
                                        navController.navigate("arena/${mode.id}?run=$arenaRunId")
                                    }
                                }
                            },
                            onQuickPlayMode = { mode ->
                                viewModel.startArenaMatch(mode) {
                                    arenaRunId++
                                    navController.navigate("arena/${mode.id}?run=$arenaRunId")
                                }
                            }
                        )
                    }
                    composable(ROUTE_ADMIN) {
                        AdminPanelScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onAdjustCoins = viewModel::adminAdjustCoins,
                            onCreateMatch = viewModel::adminCreateEsportMatch,
                            onDeleteMatch = viewModel::adminDeleteEsportMatch,
                            onSaveModeConfig = viewModel::adminUpdateModeConfig,
                            onCreateMission = viewModel::adminCreateMission,
                            onDeleteMission = viewModel::adminDeleteMission,
                            onUpdatePin = viewModel::adminUpdatePin,
                            onResetEconomy = viewModel::adminResetEconomy
                        )
                    }
                    composable(
                        route = "arena/{modeId}?run={runId}",
                        arguments = listOf(
                            navArgument("modeId") { type = NavType.StringType },
                            navArgument("runId") { type = NavType.IntType; defaultValue = 0 }
                        )
                    ) { entry ->
                        val mode = ArenaMode.fromId(entry.arguments?.getString("modeId"))
                        val cfg = uiState.configFor(mode)
                        val equippedSkin = uiState.skins.firstOrNull { it.id == uiState.profile.equippedSkinId }
                        ArenaScreen(
                            mode = mode,
                            coinMultiplier = cfg.coinMultiplier,
                            totalWaves = cfg.totalWaves,
                            profile = uiState.profile,
                            equippedSkin = equippedSkin,
                            matchSummary = matchSummary,
                            onMatchFinished = { wavesCleared, kills, arenaCoins, victory, durationSec ->
                                viewModel.completeArenaMatch(
                                    mode = mode,
                                    wavesCleared = wavesCleared,
                                    kills = kills,
                                    arenaCoinsCollected = arenaCoins,
                                    victory = victory,
                                    durationSeconds = durationSec
                                )
                            },
                            onPlayAgain = {
                                viewModel.startArenaMatch(mode) {
                                    arenaRunId++
                                    navController.navigate("arena/${mode.id}?run=$arenaRunId") {
                                        popUpTo(ROUTE_HOME) { inclusive = false }
                                    }
                                }
                            },
                            onExitArena = {
                                viewModel.clearMatchSummary()
                                navController.popBackStack(ROUTE_HOME, inclusive = false)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAdminPinDialog) {
        AlertDialog(
            onDismissRequest = { showAdminPinDialog = false },
            containerColor = ObsidianCard,
            title = { Text("Admin Access", color = TextPrimary) },
            text = {
                Column {
                    Text(
                        text = "Enter Admin PIN to manage coins, matches, and missions. (Default PIN: 1234)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            pinInput = it.filter { ch -> ch.isDigit() }.take(8)
                            pinError = false
                        },
                        label = { Text("Admin PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = pinError,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input")
                    )
                    if (pinError) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Incorrect PIN. Try again.",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmberRed
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput == uiState.profile.adminPin) {
                            showAdminPinDialog = false
                            navController.navigate(ROUTE_ADMIN)
                        } else {
                            pinError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = ObsidianBg),
                    modifier = Modifier.testTag("admin_pin_unlock_button")
                ) {
                    Text("Unlock")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdminPinDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun NavTabIcon(
    dest: NavDestination,
    selected: Boolean,
    badgeCount: Int
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = FireCoinGold,
                    contentColor = ObsidianBg
                ) {
                    Text("$badgeCount")
                }
            }
        ) {
            Icon(icon, contentDescription = stringResource(dest.labelRes))
        }
    } else {
        Icon(icon, contentDescription = stringResource(dest.labelRes))
    }
}
