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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ads.AdMobManager
import com.example.ads.findActivity
import com.example.data.ADMIN_EMAIL
import com.example.data.CoinPayRepository
import com.example.data.signOutFromFirebase
import com.example.game.GameMode
import com.example.game.TableTier
import com.example.game.TeenPattiGameController
import com.example.ui.CoinPayViewModel
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AndarBaharGameScreen
import com.example.ui.screens.DragonTigerGameScreen
import com.example.ui.screens.HighLowGameScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.LuckyGemsSlotScreen
import com.example.ui.screens.RoyalFeltBackground
import com.example.ui.screens.RoyalSpinGameScreen
import com.example.ui.screens.SevenUpDownGameScreen
import com.example.ui.screens.SkyFlightGameScreen
import com.example.ui.screens.TeenPattiHistoryScreen
import com.example.ui.screens.TeenPattiLobbyScreen
import com.example.ui.screens.TeenPattiProfileScreen
import com.example.ui.screens.TeenPattiRewardsScreen
import com.example.ui.screens.TeenPattiTableScreen
import com.example.ui.theme.CoinPayTheme
import com.example.ui.theme.FeltDeepNight
import com.example.ui.theme.FeltSurface
import com.example.ui.theme.FeltSurfaceElevated
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldSoft
import com.example.ui.theme.TextOnFelt
import com.example.ui.theme.TextOnFeltMuted
import com.example.ui.theme.TextOnGold
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

const val ROUTE_LOBBY = "lobby"
const val ROUTE_REWARDS = "rewards"
const val ROUTE_HISTORY = "history"
const val ROUTE_PROFILE = "profile"
const val ROUTE_TABLE = "table"
const val ROUTE_SKY_FLIGHT = "sky_flight"
const val ROUTE_HIGH_LOW = "high_low"
const val ROUTE_ROYAL_SPIN = "royal_spin"
const val ROUTE_ANDAR_BAHAR = "andar_bahar"
const val ROUTE_DRAGON_TIGER = "dragon_tiger"
const val ROUTE_SEVEN_UP_DOWN = "seven_up_down"
const val ROUTE_LUCKY_GEMS = "lucky_gems"
const val ROUTE_ADMIN = "admin"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelDestinations = listOf(
    NavDestination(
        route = ROUTE_LOBBY,
        labelRes = R.string.nav_lobby,
        selectedIcon = Icons.Filled.Casino,
        unselectedIcon = Icons.Outlined.Casino,
        testTag = "nav_lobby_tab"
    ),
    NavDestination(
        route = ROUTE_REWARDS,
        labelRes = R.string.nav_rewards,
        selectedIcon = Icons.Filled.CardGiftcard,
        unselectedIcon = Icons.Outlined.CardGiftcard,
        testTag = "nav_rewards_tab"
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
        parseDeepLink(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#051F17"))
        )
        setContent {
            CoinPayTheme {
                TeenPattiAppNavigation(
                    pendingInviteCode = deepLinkInviteCode.value,
                    onConsumeInviteCode = { deepLinkInviteCode.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        parseDeepLink(intent)
    }

    private fun parseDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        data.getQueryParameter("code")?.trim()?.uppercase()?.takeIf { it.isNotBlank() }?.let { code ->
            deepLinkInviteCode.value = code
        }
    }
}

@Composable
fun TeenPattiAppNavigation(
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
        LoginScreen(onAuthSuccess = { /* AuthStateListener drives transition automatically */ })
    } else {
        key(user.uid) {
            TeenPattiAuthenticatedApp(
                currentUserId = user.uid,
                pendingInviteCode = pendingInviteCode,
                onConsumeInviteCode = onConsumeInviteCode
            )
        }
    }
}

@Composable
private fun FirebaseConfigMissingScreen() {
    RoyalFeltBackground(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .align(Alignment.Center)
                .background(FeltSurface, RoundedCornerShape(22.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = null,
                tint = RoyalGold,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Firebase Config Missing",
                style = MaterialTheme.typography.titleLarge,
                color = RoyalGoldBright,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "This APK was compiled without app/google-services.json, so Cloud Sync & Login are unavailable.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextOnFeltMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
fun TeenPattiAuthenticatedApp(
    currentUserId: String,
    pendingInviteCode: String? = null,
    onConsumeInviteCode: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CoinPayViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CoinPayViewModel(CoinPayRepository(db), currentUserId)
            }
        }
    )

    val gameController = remember(currentUserId) {
        TeenPattiGameController(
            scope = scope,
            onRoundSettled = { netDelta, summaryTitle ->
                viewModel.recordTeenPattiResult(netDelta, summaryTitle)
            }
        )
    }
    DisposableEffect(gameController) {
        onDispose { gameController.forfeitIfActive() }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val tableState by gameController.state.collectAsStateWithLifecycle()
    val adMobManager = remember { AdMobManager() }
    val isRewardedAdReady by adMobManager.isRewardedReady.collectAsStateWithLifecycle()
    val activity = remember(context) { context.findActivity() }

    LaunchedEffect(uiState.adConfig) {
        adMobManager.syncAndPreload(context, uiState.adConfig)
    }

    val watchRewardedAd: () -> Unit = {
        adMobManager.showRewarded(
            activity = activity,
            adConfig = uiState.adConfig,
            onRewardEarned = { viewModel.claimRewardedAdBonus() },
            onUnavailable = { msg -> viewModel.showAdMessage(msg) }
        )
    }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isFullScreen = currentRoute == ROUTE_TABLE ||
        currentRoute == ROUTE_SKY_FLIGHT ||
        currentRoute == ROUTE_HIGH_LOW ||
        currentRoute == ROUTE_ROYAL_SPIN ||
        currentRoute == ROUTE_ANDAR_BAHAR ||
        currentRoute == ROUTE_DRAGON_TIGER ||
        currentRoute == ROUTE_SEVEN_UP_DOWN ||
        currentRoute == ROUTE_LUCKY_GEMS ||
        currentRoute == ROUTE_ADMIN

    var showAdminRestrictedDialog by remember { mutableStateOf(false) }
    var prefillInviteCode by remember(currentUserId) { mutableStateOf<String?>(null) }
    var selectedMode by remember(currentUserId) { mutableStateOf(GameMode.CLASSIC) }
    var selectedTier by remember(currentUserId) { mutableStateOf(TableTier.FRIENDLY) }

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(ROUTE_LOBBY) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(pendingInviteCode, uiState.isLoading) {
        if (!uiState.isLoading && !pendingInviteCode.isNullOrBlank()) {
            prefillInviteCode = pendingInviteCode
            onConsumeInviteCode()
            navigateTopLevel(ROUTE_REWARDS)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (uiState.isLoading) {
        RoyalFeltBackground(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = RoyalGold)
            }
        }
        return
    }

    val openAdminOrNotice = {
        if (uiState.isAdmin) {
            navController.navigate(ROUTE_ADMIN)
        } else {
            showAdminRestrictedDialog = true
        }
    }

    val exitGameToLobby: () -> Unit = {
        navController.popBackStack()
        adMobManager.onGameExit(activity, uiState.adConfig)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(FeltDeepNight)
    ) {
        val useNavRail = maxWidth >= 600.dp && !isFullScreen

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    containerColor = FeltDeepNight,
                    contentColor = TextOnFelt
                ) {
                    TopLevelDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = TextOnGold,
                                selectedTextColor = RoyalGoldBright,
                                indicatorColor = RoyalGold,
                                unselectedIconColor = TextOnFeltMuted,
                                unselectedTextColor = TextOnFeltMuted
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = FeltDeepNight,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && !isFullScreen) {
                        NavigationBar(
                            containerColor = FeltDeepNight,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            TopLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TextOnGold,
                                        selectedTextColor = RoyalGoldBright,
                                        indicatorColor = RoyalGold,
                                        unselectedIconColor = TextOnFeltMuted,
                                        unselectedTextColor = TextOnFeltMuted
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
                    startDestination = ROUTE_LOBBY,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(ROUTE_LOBBY) {
                        TeenPattiLobbyScreen(
                            uiState = uiState,
                            selectedMode = selectedMode,
                            selectedTier = selectedTier,
                            onSelectMode = { selectedMode = it },
                            onSelectTier = { selectedTier = it },
                            onPlayNow = {
                                val started = gameController.startNewRound(
                                    mode = selectedMode,
                                    tier = selectedTier,
                                    playerName = uiState.profile.callsign,
                                    availableChips = uiState.profile.coins
                                )
                                if (started) {
                                    navController.navigate(ROUTE_TABLE)
                                }
                            },
                            onOpenSkyFlight = { navController.navigate(ROUTE_SKY_FLIGHT) },
                            onOpenHighLow = { navController.navigate(ROUTE_HIGH_LOW) },
                            onOpenRoyalSpin = { navController.navigate(ROUTE_ROYAL_SPIN) },
                            onOpenAndarBahar = { navController.navigate(ROUTE_ANDAR_BAHAR) },
                            onOpenDragonTiger = { navController.navigate(ROUTE_DRAGON_TIGER) },
                            onOpenSevenUpDown = { navController.navigate(ROUTE_SEVEN_UP_DOWN) },
                            onOpenLuckyGems = { navController.navigate(ROUTE_LUCKY_GEMS) },
                            onClaimStarterOrRefill = viewModel::claimFreeChipRefill,
                            onClaimDailyBonus = viewModel::claimDailyBonus,
                            onWatchRewardedAd = watchRewardedAd,
                            isRewardedAdReady = isRewardedAdReady,
                            onOpenRewards = { navigateTopLevel(ROUTE_REWARDS) },
                            onOpenHistory = { navigateTopLevel(ROUTE_HISTORY) },
                            onOpenProfile = { navigateTopLevel(ROUTE_PROFILE) },
                            onOpenAdmin = openAdminOrNotice
                        )
                    }
                    composable(ROUTE_ANDAR_BAHAR) {
                        AndarBaharGameScreen(
                            availableChips = uiState.profile.coins,
                            onBack = exitGameToLobby,
                            onSettleResult = viewModel::recordTeenPattiResult,
                            onClaimRefill = viewModel::claimFreeChipRefill
                        )
                    }
                    composable(ROUTE_DRAGON_TIGER) {
                        DragonTigerGameScreen(
                            availableChips = uiState.profile.coins,
                            onBack = exitGameToLobby,
                            onSettleResult = viewModel::recordTeenPattiResult,
                            onClaimRefill = viewModel::claimFreeChipRefill
                        )
                    }
                    composable(ROUTE_SEVEN_UP_DOWN) {
                        SevenUpDownGameScreen(
                            availableChips = uiState.profile.coins,
                            onBack = exitGameToLobby,
                            onSettleResult = viewModel::recordTeenPattiResult,
                            onClaimRefill = viewModel::claimFreeChipRefill
                        )
                    }
                    composable(ROUTE_LUCKY_GEMS) {
                        LuckyGemsSlotScreen(
                            availableChips = uiState.profile.coins,
                            onBack = exitGameToLobby,
                            onSettleResult = viewModel::recordTeenPattiResult,
                            onClaimRefill = viewModel::claimFreeChipRefill
                        )
                    }
                    composable(ROUTE_SKY_FLIGHT) {
                        SkyFlightGameScreen(
                            availableChips = uiState.profile.coins,
                            onBack = exitGameToLobby,
                            onSettleResult = viewModel::recordTeenPattiResult,
                            onClaimRefill = viewModel::claimFreeChipRefill
                        )
                    }
                    composable(ROUTE_HIGH_LOW) {
                        HighLowGameScreen(
                            availableChips = uiState.profile.coins,
                            onBack = exitGameToLobby,
                            onSettleResult = viewModel::recordTeenPattiResult,
                            onClaimRefill = viewModel::claimFreeChipRefill
                        )
                    }
                    composable(ROUTE_ROYAL_SPIN) {
                        RoyalSpinGameScreen(
                            availableChips = uiState.profile.coins,
                            onBack = exitGameToLobby,
                            onSettleResult = viewModel::recordTeenPattiResult,
                            onClaimRefill = viewModel::claimFreeChipRefill
                        )
                    }
                    composable(ROUTE_TABLE) {
                        TeenPattiTableScreen(
                            tableState = tableState,
                            availableChips = uiState.profile.coins,
                            onExit = {
                                gameController.forfeitIfActive()
                                exitGameToLobby()
                            },
                            onPack = gameController::humanPack,
                            onSeeCards = gameController::humanSeeCards,
                            onToggleRaise = gameController::toggleRaise,
                            onCallOrRaise = gameController::humanCallOrRaise,
                            onSideShow = gameController::humanRequestSideShow,
                            onShow = gameController::humanShow,
                            onNextHand = {
                                gameController.startNewRound(
                                    mode = selectedMode,
                                    tier = selectedTier,
                                    playerName = uiState.profile.callsign,
                                    availableChips = uiState.profile.coins
                                )
                            },
                            onClaimRefill = viewModel::claimFreeChipRefill
                        )
                    }
                    composable(ROUTE_REWARDS) {
                        TeenPattiRewardsScreen(
                            uiState = uiState,
                            initialInviteCode = prefillInviteCode,
                            onClaimDailyBonus = viewModel::claimDailyBonus,
                            onClaimFreeRefill = viewModel::claimFreeChipRefill,
                            onWatchRewardedAd = watchRewardedAd,
                            isRewardedAdReady = isRewardedAdReady,
                            onRedeemReferral = { input ->
                                prefillInviteCode = null
                                viewModel.claimReferralBonus(input)
                            }
                        )
                    }
                    composable(ROUTE_HISTORY) {
                        TeenPattiHistoryScreen(uiState = uiState)
                    }
                    composable(ROUTE_PROFILE) {
                        TeenPattiProfileScreen(
                            uiState = uiState,
                            onOpenAdmin = openAdminOrNotice,
                            onToggleNotifications = viewModel::toggleNotifications,
                            onUpdateName = viewModel::updateProfileName,
                            onLogout = {
                                gameController.forfeitIfActive()
                                signOutFromFirebase(credentialManager = credentialManager, scope = scope)
                            }
                        )
                    }
                    composable(ROUTE_ADMIN) {
                        AdminPanelScreen(
                            uiState = uiState,
                            onBackToPlayer = { navController.popBackStack() },
                            onAdjustUserCoins = viewModel::adminAdjustUserCoins,
                            onUpdateGameConfig = viewModel::adminUpdateGameConfig,
                            onUpdateAdConfig = viewModel::adminUpdateAdConfig,
                            onProcessShopPayment = viewModel::adminProcessShopPayment,
                            onProcessUpiRedeem = viewModel::adminProcessUpiRedeem,
                            onPublishAnnouncement = viewModel::adminPublishAnnouncement,
                            onLogout = {
                                signOutFromFirebase(credentialManager = credentialManager, scope = scope)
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
            containerColor = FeltSurfaceElevated,
            title = { Text("Admin Access", color = RoyalGold, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Only the verified Admin Google account ($ADMIN_EMAIL) can open the Admin Console.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextOnFelt
                )
            },
            confirmButton = {
                Button(
                    onClick = { showAdminRestrictedDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = TextOnGold)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
