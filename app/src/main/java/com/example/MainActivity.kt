package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CloudOff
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ADMIN_EMAIL
import com.example.data.CloudFireBattleRepository
import com.example.data.signOutFromFirebase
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
import com.example.ui.theme.FireBattleTheme
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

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

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    private val deepLinkInviteCode = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deepLinkInviteCode.value = extractInviteCodeFromIntent(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FireBattleTheme {
                FireBattleAppNavigation(
                    pendingInviteCode = deepLinkInviteCode.value,
                    onConsumeInviteCode = { deepLinkInviteCode.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractInviteCodeFromIntent(intent)?.let { code ->
            deepLinkInviteCode.value = code
        }
    }

    private fun extractInviteCodeFromIntent(intent: Intent?): String? =
        intent?.data?.getQueryParameter("code")?.trim()?.uppercase()?.takeIf { it.isNotBlank() }
}

@Composable
fun FireBattleAppNavigation(
    pendingInviteCode: String? = null,
    onConsumeInviteCode: () -> Unit = {}
) {
    val context = LocalContext.current
    val auth = remember(context) {
        val ready = FirebaseApp.getApps(context).isNotEmpty() ||
            FirebaseApp.initializeApp(context) != null
        if (!ready) null
        else try {
            Firebase.auth
        } catch (_: IllegalStateException) {
            null
        }
    }

    if (auth == null) {
        FirebaseConfigMissingScreen()
        return
    }

    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        LoginScreen(
            onAuthSuccess = { /* AuthStateListener drives transition automatically */ }
        )
    } else {
        key(user.uid) {
            FireBattleAuthenticatedApp(
                currentUserId = user.uid,
                pendingInviteCode = pendingInviteCode,
                onConsumeInviteCode = onConsumeInviteCode
            )
        }
    }
}

@Composable
private fun FirebaseConfigMissingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .background(ObsidianCard, RoundedCornerShape(20.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = null,
                tint = FlameOrange,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Firebase Config Missing",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "This APK was compiled without app/google-services.json, so Cloud Sync & Google Sign-In are unavailable.\n\nInclude app/google-services.json in your build or generate the APK directly from AI Studio.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
fun FireBattleAuthenticatedApp(
    currentUserId: String,
    pendingInviteCode: String? = null,
    onConsumeInviteCode: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: FireBattleViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FireBattleViewModel(CloudFireBattleRepository(db), currentUserId)
            }
        }
    )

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
    var showAdminRestrictedDialog by remember { mutableStateOf(false) }
    var prefillInviteCode by remember(currentUserId) { mutableStateOf<String?>(null) }

    LaunchedEffect(pendingInviteCode, uiState.isLoading) {
        if (!uiState.isLoading && !pendingInviteCode.isNullOrBlank()) {
            prefillInviteCode = pendingInviteCode
            onConsumeInviteCode()
            navController.navigate(ROUTE_REFER) {
                popUpTo(ROUTE_HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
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

    val openAdminOrShowNotice = {
        if (uiState.isAdmin) {
            navController.navigate(ROUTE_ADMIN)
        } else {
            showAdminRestrictedDialog = true
        }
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
                            icon = { NavTabIcon(dest = dest, selected = selected, badgeCount = 0) },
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
                                    icon = { NavTabIcon(dest = dest, selected = selected, badgeCount = 0) },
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
                            onOpenAdmin = openAdminOrShowNotice,
                            onMarkNotificationsRead = viewModel::markNotificationsRead,
                            onUpdateIdentity = viewModel::updatePlayerIdentity
                        )
                    }
                    composable(ROUTE_WALLET) {
                        WalletScreen(
                            uiState = uiState,
                            onSubmitUpiRedeem = viewModel::submitUpiRedeem
                        )
                    }
                    composable(ROUTE_REFER) {
                        ReferScreen(
                            uiState = uiState,
                            initialInviteCode = prefillInviteCode,
                            onRedeemReferral = { input ->
                                prefillInviteCode = null
                                viewModel.claimReferralBonus(input)
                            }
                        )
                    }
                    composable(ROUTE_HISTORY) {
                        HistoryScreen(uiState = uiState)
                    }
                    composable(ROUTE_PROFILE) {
                        ProfileScreen(
                            uiState = uiState,
                            onOpenWallet = {
                                navController.navigate(ROUTE_WALLET) {
                                    popUpTo(ROUTE_HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenAdmin = openAdminOrShowNotice,
                            onMarkNotificationsRead = viewModel::markNotificationsRead,
                            onToggleImportanceNotice = viewModel::toggleImportanceNotice,
                            onUpdateIdentity = viewModel::updatePlayerIdentity,
                            onLogout = {
                                signOutFromFirebase(credentialManager = credentialManager, scope = scope)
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
                            onAdjustPlayerCoins = viewModel::adminAdjustPlayerCoins,
                            onCreateMatch = viewModel::adminCreateEsportMatch,
                            onUpdateMatchStatus = viewModel::adminUpdateMatchStatus,
                            onDeleteMatch = viewModel::adminDeleteEsportMatch,
                            onPublishAnnouncement = viewModel::adminPublishAnnouncement,
                            onProcessUpiRedeem = viewModel::adminProcessUpiRedeem,
                            onLogout = {
                                signOutFromFirebase(credentialManager = credentialManager, scope = scope)
                            }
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

    if (showAdminRestrictedDialog) {
        AlertDialog(
            onDismissRequest = { showAdminRestrictedDialog = false },
            containerColor = ObsidianCard,
            title = { Text("Admin Access", color = TextPrimary) },
            text = {
                Text(
                    text = "Only the verified Admin Google account ($ADMIN_EMAIL) can open the Admin Panel and manage live coins or matches.\n\nSigned in as: ${uiState.profile.gmail.ifBlank { "Player" }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = { showAdminRestrictedDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = FlameOrange, contentColor = ObsidianBg)
                ) {
                    Text("OK")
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
