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
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.ADMIN_EMAIL
import com.example.data.CoinPayRepository
import com.example.data.signOutFromFirebase
import com.example.ui.CoinPayViewModel
import com.example.ui.screens.AccountRegistrationScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PayScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReferScreen
import com.example.ui.screens.ScratchRewardsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.BeeYellowDeep
import com.example.ui.theme.BeeYellowSoft
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CoinPayTheme
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NaviPurple
import com.example.ui.theme.NaviPurpleSoft
import com.example.ui.theme.SurfaceWhite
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
const val ROUTE_REWARDS = "rewards"
const val ROUTE_PAY = "pay"
const val ROUTE_HISTORY = "history"
const val ROUTE_PROFILE = "profile"
const val ROUTE_WALLET = "wallet"
const val ROUTE_ADMIN = "admin"
const val ROUTE_ACCOUNT = "account"
const val ROUTE_SCRATCH_REWARDS = "scratch_rewards"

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
        route = ROUTE_REWARDS,
        labelRes = R.string.nav_rewards,
        selectedIcon = Icons.Filled.CardGiftcard,
        unselectedIcon = Icons.Outlined.CardGiftcard,
        testTag = "nav_rewards_tab"
    ),
    NavDestination(
        route = ROUTE_PAY,
        labelRes = R.string.nav_scan,
        selectedIcon = Icons.Filled.QrCodeScanner,
        unselectedIcon = Icons.Outlined.QrCodeScanner,
        testTag = "nav_pay_tab"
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
    private val deepLinkPayHandle = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        parseDeepLink(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            )
        )
        setContent {
            CoinPayTheme {
                CoinPayAppNavigation(
                    pendingInviteCode = deepLinkInviteCode.value,
                    pendingPayHandle = deepLinkPayHandle.value,
                    onConsumeInviteCode = { deepLinkInviteCode.value = null },
                    onConsumePayHandle = { deepLinkPayHandle.value = null }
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
        data.getQueryParameter("to")?.trim()?.lowercase()?.takeIf { it.isNotBlank() }?.let { handle ->
            deepLinkPayHandle.value = handle
        }
    }
}

@Composable
fun CoinPayAppNavigation(
    pendingInviteCode: String? = null,
    pendingPayHandle: String? = null,
    onConsumeInviteCode: () -> Unit = {},
    onConsumePayHandle: () -> Unit = {}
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
            CoinPayAuthenticatedApp(
                currentUserId = user.uid,
                pendingInviteCode = pendingInviteCode,
                pendingPayHandle = pendingPayHandle,
                onConsumeInviteCode = onConsumeInviteCode,
                onConsumePayHandle = onConsumePayHandle
            )
        }
    }
}

@Composable
private fun FirebaseConfigMissingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .background(SurfaceWhite, RoundedCornerShape(22.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = null,
                tint = NaviPurple,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Firebase Config Missing",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "This APK was compiled without app/google-services.json, so Cloud Sync & Google Sign-In are unavailable.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
fun CoinPayAuthenticatedApp(
    currentUserId: String,
    pendingInviteCode: String? = null,
    pendingPayHandle: String? = null,
    onConsumeInviteCode: () -> Unit = {},
    onConsumePayHandle: () -> Unit = {}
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

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSendingCoins by viewModel.isSendingCoins.collectAsStateWithLifecycle()
    val lastShopPaymentResult by viewModel.lastShopPaymentResult.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isFullScreen = currentRoute == ROUTE_ADMIN ||
        currentRoute == ROUTE_WALLET ||
        currentRoute == ROUTE_ACCOUNT ||
        currentRoute == ROUTE_SCRATCH_REWARDS

    var showAdminRestrictedDialog by remember { mutableStateOf(false) }
    var prefillInviteCode by remember(currentUserId) { mutableStateOf<String?>(null) }
    var payInitialTab by remember(currentUserId) { mutableIntStateOf(0) }
    var accountInitialPage by remember(currentUserId) { mutableIntStateOf(0) }
    var autoLaunchScanner by remember(currentUserId) { mutableStateOf(false) }

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(ROUTE_HOME) { saveState = true }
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

    LaunchedEffect(pendingPayHandle, uiState.isLoading) {
        if (!uiState.isLoading && !pendingPayHandle.isNullOrBlank()) {
            payInitialTab = 0
            onConsumePayHandle()
            navigateTopLevel(ROUTE_PAY)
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
                .background(CanvasBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = NaviPurple)
        }
        return
    }

    // Direct Bank Account Registration right after login until user links their bank
    if (!uiState.isAdmin && !uiState.hasBankAccount) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = SurfaceWhite,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AccountRegistrationScreen(
                    uiState = uiState,
                    initialPage = 1,
                    isProcessing = isSendingCoins,
                    isOnboardingGate = true,
                    onBack = {},
                    onOpenShopPay = {},
                    onSaveBankAccount = viewModel::saveBankAccount,
                    onLogout = {
                        signOutFromFirebase(credentialManager = credentialManager, scope = scope)
                    }
                )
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        val useNavRail = maxWidth >= 600.dp && !isFullScreen

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    containerColor = SurfaceWhite,
                    contentColor = InkPrimary
                ) {
                    TopLevelDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (dest.route == ROUTE_PAY) payInitialTab = 0
                                navigateTopLevel(dest.route)
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = InkPrimary,
                                selectedTextColor = BeeYellowDeep,
                                indicatorColor = BeeYellowSoft,
                                unselectedIconColor = InkSecondary,
                                unselectedTextColor = InkSecondary
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = CanvasBg,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && !isFullScreen) {
                        NavigationBar(
                            containerColor = SurfaceWhite,
                            tonalElevation = 4.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            TopLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (dest.route == ROUTE_PAY) payInitialTab = 0
                                        navigateTopLevel(dest.route)
                                    },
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
                                        selectedIconColor = InkPrimary,
                                        selectedTextColor = BeeYellowDeep,
                                        indicatorColor = BeeYellowSoft,
                                        unselectedIconColor = InkSecondary,
                                        unselectedTextColor = InkSecondary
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
                        HomeScreen(
                            uiState = uiState,
                            onScanShopQr = {
                                payInitialTab = 0
                                autoLaunchScanner = true
                                navigateTopLevel(ROUTE_PAY)
                            },
                            onOpenBank = {
                                accountInitialPage = if (uiState.hasBankAccount) 0 else 1
                                navController.navigate(ROUTE_ACCOUNT)
                            },
                            onOpenRecharge = {
                                payInitialTab = 1
                                autoLaunchScanner = false
                                navigateTopLevel(ROUTE_PAY)
                            },
                            onOpenWallet = { navController.navigate(ROUTE_WALLET) },
                            onOpenRewards = { navigateTopLevel(ROUTE_REWARDS) },
                            onOpenScratchRewards = { navController.navigate(ROUTE_SCRATCH_REWARDS) },
                            onOpenHistory = { navigateTopLevel(ROUTE_HISTORY) },
                            onOpenAdmin = openAdminOrNotice
                        )
                    }
                    composable(ROUTE_REWARDS) {
                        ReferScreen(
                            uiState = uiState,
                            initialInviteCode = prefillInviteCode,
                            onBack = { navigateTopLevel(ROUTE_HOME) },
                            onOpenHistory = { navigateTopLevel(ROUTE_HISTORY) },
                            onOpenWallet = { navController.navigate(ROUTE_WALLET) },
                            onOpenScratchRewards = { navController.navigate(ROUTE_SCRATCH_REWARDS) },
                            onClaimDailyBonus = viewModel::claimDailyBonus,
                            onRedeemReferral = { input ->
                                prefillInviteCode = null
                                viewModel.claimReferralBonus(input)
                            }
                        )
                    }
                    composable(ROUTE_SCRATCH_REWARDS) {
                        ScratchRewardsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onClaimDailyBonus = viewModel::claimDailyBonus
                        )
                    }
                    composable(ROUTE_PAY) {
                        PayScreen(
                            uiState = uiState,
                            initialTab = payInitialTab,
                            autoLaunchScanner = autoLaunchScanner,
                            isProcessing = isSendingCoins,
                            lastShopPaymentResult = lastShopPaymentResult,
                            onClearAutoLaunchScanner = { autoLaunchScanner = false },
                            onOpenBankAccount = {
                                accountInitialPage = if (uiState.hasBankAccount) 0 else 1
                                navController.navigate(ROUTE_ACCOUNT)
                            },
                            onRecordShopPayment = viewModel::recordShopPayment,
                            onDismissShopPaymentResult = viewModel::clearLastShopPaymentResult
                        )
                    }
                    composable(ROUTE_HISTORY) {
                        HistoryScreen(uiState = uiState)
                    }
                    composable(ROUTE_PROFILE) {
                        ProfileScreen(
                            uiState = uiState,
                            onOpenWallet = { navController.navigate(ROUTE_WALLET) },
                            onOpenMyQr = {
                                accountInitialPage = if (uiState.hasBankAccount) 0 else 1
                                navController.navigate(ROUTE_ACCOUNT)
                            },
                            onOpenAdmin = openAdminOrNotice,
                            onMarkNotificationsRead = viewModel::markNotificationsRead,
                            onToggleNotifications = viewModel::toggleNotifications,
                            onUpdateName = viewModel::updateProfileName,
                            onLogout = {
                                signOutFromFirebase(credentialManager = credentialManager, scope = scope)
                            }
                        )
                    }
                    composable(ROUTE_ACCOUNT) {
                        AccountRegistrationScreen(
                            uiState = uiState,
                            initialPage = accountInitialPage,
                            isProcessing = isSendingCoins,
                            onBack = { navController.popBackStack() },
                            onOpenShopPay = {
                                payInitialTab = 0
                                autoLaunchScanner = true
                                navigateTopLevel(ROUTE_PAY)
                            },
                            onSaveBankAccount = viewModel::saveBankAccount
                        )
                    }
                    composable(ROUTE_WALLET) {
                        WalletScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSubmitUpiRedeem = viewModel::submitUpiRedeem
                        )
                    }
                    composable(ROUTE_ADMIN) {
                        AdminPanelScreen(
                            uiState = uiState,
                            onBackToPlayer = { navController.popBackStack() },
                            onAdjustUserCoins = viewModel::adminAdjustUserCoins,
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
            containerColor = SurfaceWhite,
            title = { Text("Admin Access", color = InkPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Only the verified Admin Google account ($ADMIN_EMAIL) can open the Admin Console.\n\nSigned in as: ${uiState.profile.gmail.ifBlank { "User" }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = { showAdminRestrictedDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = NaviPurple, contentColor = Color.White)
                ) {
                    Text("OK")
                }
            }
        )
    }
}
