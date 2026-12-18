package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MilitaryTech
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.ui.screens.ArmoryScreen
import com.example.ui.screens.BattleHubScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.FireBattleTheme
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

const val ROUTE_BATTLE = "battle"
const val ROUTE_MISSIONS = "missions"
const val ROUTE_ARMORY = "armory"
const val ROUTE_WALLET = "wallet"
const val ROUTE_ARENA = "arena/{modeId}"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelDestinations = listOf(
    NavDestination(
        route = ROUTE_BATTLE,
        labelRes = R.string.nav_battle,
        selectedIcon = Icons.Filled.LocalFireDepartment,
        unselectedIcon = Icons.Outlined.LocalFireDepartment,
        testTag = "nav_battle_tab"
    ),
    NavDestination(
        route = ROUTE_MISSIONS,
        labelRes = R.string.nav_missions,
        selectedIcon = Icons.Filled.MilitaryTech,
        unselectedIcon = Icons.Outlined.MilitaryTech,
        testTag = "nav_missions_tab"
    ),
    NavDestination(
        route = ROUTE_ARMORY,
        labelRes = R.string.nav_armory,
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield,
        testTag = "nav_armory_tab"
    ),
    NavDestination(
        route = ROUTE_WALLET,
        labelRes = R.string.nav_wallet,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_wallet_tab"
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
    val isInArena = currentRoute?.startsWith("arena/") == true
    var arenaRunId by remember { mutableIntStateOf(0) }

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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useNavRail = maxWidth >= 600.dp && !isInArena

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    containerColor = ObsidianSurface,
                    contentColor = TextPrimary
                ) {
                    TopLevelDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo(ROUTE_BATTLE) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                NavTabIcon(
                                    dest = dest,
                                    selected = selected,
                                    badgeCount = if (dest.route == ROUTE_MISSIONS) claimableCount else 0
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ObsidianBg,
                                selectedTextColor = FlameOrange,
                                indicatorColor = FlameOrange,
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
                containerColor = ObsidianBg,
                contentWindowInsets = if (isInArena) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && !isInArena) {
                        NavigationBar(
                            containerColor = ObsidianSurface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            TopLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(dest.route) {
                                            popUpTo(ROUTE_BATTLE) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        NavTabIcon(
                                            dest = dest,
                                            selected = selected,
                                            badgeCount = if (dest.route == ROUTE_MISSIONS) claimableCount else 0
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianBg,
                                        selectedTextColor = FlameOrange,
                                        indicatorColor = FlameOrange,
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
                    startDestination = ROUTE_BATTLE,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(ROUTE_BATTLE) {
                        BattleHubScreen(
                            uiState = uiState,
                            onSelectMode = viewModel::selectMode,
                            onDeployArena = { mode ->
                                viewModel.startArenaMatch(mode) {
                                    arenaRunId++
                                    navController.navigate("arena/${mode.id}?run=$arenaRunId")
                                }
                            },
                            onClaimDaily = viewModel::claimDailyCheckIn,
                            onUpdateCallsign = viewModel::updateCallsign
                        )
                    }
                    composable(ROUTE_MISSIONS) {
                        MissionsScreen(
                            uiState = uiState,
                            onClaimDaily = viewModel::claimDailyCheckIn,
                            onClaimMission = viewModel::claimMission,
                            onRefreshMissions = viewModel::refreshMissions
                        )
                    }
                    composable(ROUTE_ARMORY) {
                        ArmoryScreen(
                            uiState = uiState,
                            upgradeCostProvider = viewModel::gearUpgradeCost,
                            onUpgradeGear = viewModel::upgradeGear,
                            onUnlockOrEquipSkin = viewModel::unlockOrEquipSkin
                        )
                    }
                    composable(ROUTE_WALLET) {
                        WalletScreen(uiState = uiState)
                    }
                    composable(
                        route = "arena/{modeId}?run={runId}",
                        arguments = listOf(
                            navArgument("modeId") { type = NavType.StringType },
                            navArgument("runId") { type = NavType.IntType; defaultValue = 0 }
                        )
                    ) { entry ->
                        val mode = ArenaMode.fromId(entry.arguments?.getString("modeId"))
                        val equippedSkin = uiState.skins.firstOrNull { it.id == uiState.profile.equippedSkinId }
                        ArenaScreen(
                            mode = mode,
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
                                        popUpTo(ROUTE_BATTLE) { inclusive = false }
                                    }
                                }
                            },
                            onExitArena = {
                                viewModel.clearMatchSummary()
                                navController.popBackStack(ROUTE_BATTLE, inclusive = false)
                            }
                        )
                    }
                }
            }
        }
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
