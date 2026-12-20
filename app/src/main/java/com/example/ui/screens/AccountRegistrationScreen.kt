package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CoinPayRepository
import com.example.ui.CoinPayUiState
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NaviEmerald
import com.example.ui.theme.NaviEmeraldDark
import com.example.ui.theme.NaviEmeraldSoft
import com.example.ui.theme.NaviPlum
import com.example.ui.theme.NaviPurple
import com.example.ui.theme.NaviPurpleSoft
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfaceWhite
import kotlinx.coroutines.launch

private val WarmBannerBg = Color(0xFFFDF0B8)
private val StepBadgeYellow = Color(0xFFFCE99D)
private val PrimaryGreenBadge = Color(0xFF00A86B)
private val PopularIndianBanks = listOf(
    "State Bank of India",
    "HDFC Bank",
    "Bank of Baroda",
    "ICICI Bank",
    "Kotak Bank",
    "PNB"
)

@Composable
fun AccountRegistrationScreen(
    uiState: CoinPayUiState,
    initialPage: Int = 0,
    isProcessing: Boolean,
    isOnboardingGate: Boolean = false,
    onBack: () -> Unit,
    onOpenShopPay: () -> Unit,
    onSaveBankAccount: (
        accountHolderName: String,
        bankName: String,
        accountNumber: String,
        ifscCode: String,
        upiId: String,
        phoneNumber: String,
        onSaved: () -> Unit
    ) -> Unit,
    onLogout: (() -> Unit)? = null
) {
    if (!isOnboardingGate) {
        BackHandler { onBack() }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bank = uiState.bankAccount
    val isLinked = uiState.hasBankAccount
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, 1),
        pageCount = { 2 }
    )
    var showHelpDialog by remember { mutableStateOf(false) }

    // Form state synced from saved bank account / profile
    var holderName by remember { mutableStateOf(bank?.accountHolderName?.ifBlank { uiState.profile.callsign } ?: uiState.profile.callsign) }
    var phoneNumber by remember { mutableStateOf(bank?.phoneNumber.orEmpty()) }
    var bankName by remember { mutableStateOf(bank?.bankName.orEmpty()) }
    var accountNumber by remember { mutableStateOf(bank?.accountNumber.orEmpty()) }
    var ifscCode by remember { mutableStateOf(bank?.ifscCode.orEmpty()) }
    var upiId by remember { mutableStateOf(bank?.upiId.orEmpty()) }

    LaunchedEffect(bank?.updatedAt, bank?.accountNumber, bank?.phoneNumber) {
        if (bank != null) {
            if (holderName.isBlank()) holderName = bank.accountHolderName
            if (phoneNumber.isBlank()) phoneNumber = bank.phoneNumber
            if (bankName.isBlank()) bankName = bank.bankName
            if (accountNumber.isBlank()) accountNumber = bank.accountNumber
            if (ifscCode.isBlank()) ifscCode = bank.ifscCode
            if (upiId.isBlank()) upiId = bank.upiId
        }
    }

    val displayName = bank?.accountHolderName?.ifBlank { uiState.profile.callsign } ?: uiState.profile.callsign
    val displaySub = when {
        bank != null && bank.displayPhone.isNotBlank() -> bank.displayPhone
        uiState.profile.gmail.isNotBlank() -> uiState.profile.gmail
        else -> "Complete account setup"
    }
    val displayUpi = bank?.upiId?.ifBlank { uiState.profile.displayHandle } ?: uiState.profile.displayHandle
    val qrPayload = remember(bank?.upiId, displayName, uiState.payLink) {
        if (!bank?.upiId.isNullOrBlank()) {
            Uri.Builder()
                .scheme("upi")
                .authority("pay")
                .appendQueryParameter("pa", bank!!.upiId)
                .appendQueryParameter("pn", displayName)
                .appendQueryParameter("cu", "INR")
                .build()
                .toString()
        } else {
            uiState.payLink
        }
    }
    val qrBitmap = remember(qrPayload) {
        generateCoinPayQrBitmap(payload = qrPayload, sizePx = 720, showCenterBadge = true)
    }

    val scrollToForm: () -> Unit = {
        scope.launch { pagerState.animateScrollToPage(1) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
    ) {
        // 1. Navi-style Top Header: ←  [Avatar] Name > / +91 XXXXX XXXXX    HELP
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (!isOnboardingGate) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("account_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = InkPrimary
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(NaviPurpleSoft.copy(alpha = 0.7f), CircleShape)
                        .clip(CircleShape)
                        .clickable { scrollToForm() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Account profile",
                        tint = NaviPlum,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { scrollToForm() }
                        .padding(vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Edit account",
                            tint = InkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = displaySub,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isOnboardingGate && onLogout != null) {
                    TextButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("account_gate_logout_btn")
                    ) {
                        Text(
                            text = "LOGOUT",
                            style = MaterialTheme.typography.labelLarge,
                            color = com.example.ui.theme.DangerRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    TextButton(
                        onClick = { showHelpDialog = true },
                        modifier = Modifier.testTag("account_help_btn")
                    ) {
                        Text(
                            text = "HELP",
                            style = MaterialTheme.typography.labelLarge,
                            color = NaviPlum,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Soft Warm Yellow Banner (Receive money on CoinPay | Allow)
        Surface(
            color = WarmBannerBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(SurfaceWhite, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = NaviPlum,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = when {
                                isLinked -> "Bank Linked • Primary QR Ready"
                                isOnboardingGate -> "Step 1: Link Your Bank Account"
                                else -> "Complete Bank Registration"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                isLinked -> "Share QR or pay via UPI to earn Coins"
                                isOnboardingGate -> "Link once to pay & earn Coins automatically"
                                else -> "Register your bank account & UPI ID"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4B4326),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        if (isLinked && displayUpi.isNotBlank()) {
                            copyToClipboard(context, "UPI ID", displayUpi)
                        } else {
                            scrollToForm()
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NaviPlum,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("account_banner_cta_btn")
                ) {
                    Text(
                        text = if (isLinked) "Copy ID" else "Register",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Scrollable Body matching exact Navi centered layout
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 3. Swipeable Pager: Page 0 = Primary Bank QR Card, Page 1 = Registration Form
            item {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    if (page == 0) {
                        PrimaryQrCard(
                            isLinked = isLinked,
                            bankTitle = bank?.displayBankTitle?.ifBlank { "Add Bank Account" } ?: "Add Bank Account",
                            displayUpi = displayUpi.ifBlank { "Add UPI ID in next slide" },
                            qrBitmap = qrBitmap,
                            onEditBank = scrollToForm,
                            onCopyUpi = {
                                if (displayUpi.isNotBlank()) {
                                    copyToClipboard(context, "UPI ID", displayUpi)
                                }
                            },
                            onShare = {
                                shareQrDetails(
                                    context = context,
                                    bitmap = qrBitmap,
                                    displayName = displayName,
                                    upiId = bank?.upiId.orEmpty(),
                                    payLink = uiState.payLink
                                )
                            },
                            onDownload = {
                                saveQrBitmapToGallery(
                                    context = context,
                                    bitmap = qrBitmap,
                                    fileNamePrefix = "CoinPay_${bank?.lastFour ?: "QR"}"
                                )
                            }
                        )
                    } else {
                        RegistrationFormCard(
                            holderName = holderName,
                            onHolderNameChange = { if (it.length <= 60) holderName = it },
                            phoneNumber = phoneNumber,
                            onPhoneNumberChange = { next ->
                                if (next.length <= 10 && next.all { it.isDigit() }) phoneNumber = next
                            },
                            bankName = bankName,
                            onBankNameChange = { if (it.length <= 60) bankName = it },
                            accountNumber = accountNumber,
                            onAccountNumberChange = { next ->
                                if (next.length <= 18 && next.all { it.isDigit() }) accountNumber = next
                            },
                            ifscCode = ifscCode,
                            onIfscCodeChange = { next ->
                                ifscCode = next.uppercase().filter { it.isLetterOrDigit() }.take(11)
                            },
                            upiId = upiId,
                            onUpiIdChange = { if (it.length <= 64) upiId = it.trim() },
                            isLinked = isLinked,
                            isProcessing = isProcessing,
                            onSave = {
                                val cleanHolder = holderName.trim()
                                val cleanPhone = phoneNumber.trim()
                                val cleanBank = bankName.trim()
                                val cleanAcc = accountNumber.trim()
                                val cleanIfsc = ifscCode.trim().uppercase()
                                val cleanUpi = upiId.trim().lowercase()

                                when {
                                    cleanHolder.length < 2 -> Toast.makeText(context, "Enter full name", Toast.LENGTH_SHORT).show()
                                    cleanPhone.isNotEmpty() && cleanPhone.length != 10 -> Toast.makeText(context, "Enter 10-digit mobile number", Toast.LENGTH_SHORT).show()
                                    cleanBank.length < 2 -> Toast.makeText(context, "Select or enter bank name", Toast.LENGTH_SHORT).show()
                                    !cleanAcc.matches(Regex("^[0-9]{9,18}$")) -> Toast.makeText(context, "Enter valid 9–18 digit account number", Toast.LENGTH_SHORT).show()
                                    !cleanIfsc.matches(Regex("^[A-Z]{4}0[A-Z0-9]{6}$")) -> Toast.makeText(context, "Enter valid 11-char IFSC (e.g. SBIN0001234)", Toast.LENGTH_SHORT).show()
                                    cleanUpi.isNotEmpty() && !CoinPayRepository.isValidUpiId(cleanUpi) -> Toast.makeText(context, "Enter valid UPI ID or leave blank", Toast.LENGTH_SHORT).show()
                                    else -> onSaveBankAccount(
                                        cleanHolder,
                                        cleanBank,
                                        cleanAcc,
                                        cleanIfsc,
                                        cleanUpi,
                                        cleanPhone
                                    ) {
                                        scope.launch { pagerState.animateScrollToPage(0) }
                                    }
                                }
                            }
                        )
                    }
                }
            }

            // 4. Pill Pagination Dots (matches screenshot)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(2) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(8.dp)
                                .width(if (active) 20.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (active) NaviPlum else Color(0xFFB5A3BF))
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                }
                        )
                    }
                }
            }

            // Standard UPI compatibility note
            item {
                Text(
                    text = "Standard UPI QR • Works with any UPI app",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )
            }

            // 6. "1 step left" Action Card at Bottom (matches screenshot)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        border = BorderStroke(1.dp, OutlineMist),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                if (isLinked) onOpenShopPay() else scrollToForm()
                            }
                            .testTag("account_next_step_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .background(NaviEmeraldSoft, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = NaviEmeraldDark,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isLinked) "Make your payments faster" else "Register your bank account",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isLinked) {
                                            "Scan shop QR or Recharge to earn Coins"
                                        } else {
                                            "Add details once (no PIN/OTP required)"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(NaviPlum, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Overlapping top-left pill badge: "1 step left" or "Ready ✓"
                    Surface(
                        color = if (isLinked) NaviEmeraldSoft else StepBadgeYellow,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(start = 10.dp)
                    ) {
                        Text(
                            text = if (isLinked) "Account ready" else "1 step left",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isLinked) NaviEmeraldDark else InkPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Account Registration Help",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "1. Swipe to page 2 (or tap Manage) and enter your Name, Mobile Number, Bank Name, Account Number, IFSC Code, and optional UPI ID.\n\n" +
                        "2. Your Primary QR card works immediately with GPay, PhonePe, Paytm, and BHIM once you add your UPI ID.\n\n" +
                        "3. Safe & Secure: We NEVER ask for ATM PIN, CVV, OTP, or bank password.\n\n" +
                        "4. Direct automatic bank balance fetch requires NPCI/PSP bank license, so enter your details manually for Admin verification & Coin rewards.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = { showHelpDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = NaviPlum)
                ) {
                    Text("Got it")
                }
            }
        )
    }
}

@Composable
private fun PrimaryQrCard(
    isLinked: Boolean,
    bankTitle: String,
    displayUpi: String,
    qrBitmap: android.graphics.Bitmap,
    onEditBank: () -> Unit,
    onCopyUpi: () -> Unit,
    onShare: () -> Unit,
    onDownload: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OutlineMist),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("primary_account_qr_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Centered Green "Primary" Pill
                Surface(
                    color = if (isLinked) PrimaryGreenBadge else Color(0xFFB45309),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (isLinked) "Primary" else "Setup Needed",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bank Logo + Bank Name - XXXX >
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onEditBank() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("primary_bank_title_row")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(InfoBlueSoft, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = InfoBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = bankTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Edit bank details",
                        tint = InkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // UPI ID + Copy icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onCopyUpi() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("primary_upi_copy_row")
                ) {
                    Text(
                        text = "UPI ID: $displayUpi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy UPI ID",
                        tint = InkSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Real Scannable ZXing QR Code
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "Primary CoinPay QR code for $displayUpi",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(228.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("primary_qr_image")
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Share & Download Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = SurfaceMuted,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onShare)
                            .testTag("primary_qr_share_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Share",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share QR",
                                tint = InkPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        color = SurfaceMuted,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onDownload)
                            .testTag("primary_qr_download_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Download",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Download QR",
                                tint = InkPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Strip inside card matching Fingerprint/Manage row
            HorizontalDivider(color = OutlineMist)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFAFAFC))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isLinked) Icons.Default.VerifiedUser else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isLinked) NaviEmeraldDark else InkSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Bank Status",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isLinked) " • Linked" else " • Pending",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isLinked) PrimaryGreenBadge else Color(0xFFB45309),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (isLinked) "Ready for Admin Coin verification" else "Tap Manage to register bank",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TextButton(
                    onClick = onEditBank,
                    modifier = Modifier.testTag("primary_bank_manage_btn")
                ) {
                    Text(
                        text = "Manage",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    )
                }
            }
        }
    }
}

@Composable
private fun RegistrationFormCard(
    holderName: String,
    onHolderNameChange: (String) -> Unit,
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    bankName: String,
    onBankNameChange: (String) -> Unit,
    accountNumber: String,
    onAccountNumberChange: (String) -> Unit,
    ifscCode: String,
    onIfscCodeChange: (String) -> Unit,
    upiId: String,
    onUpiIdChange: (String) -> Unit,
    isLinked: Boolean,
    isProcessing: Boolean,
    onSave: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, OutlineMist),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("account_registration_form_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isLinked) "Update Bank Account" else "Register Account & Bank",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (isLinked) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Linked",
                        tint = PrimaryGreenBadge,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                color = NaviEmeraldSoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = NaviEmeraldDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Never asks for ATM PIN, CVV, OTP, or bank password.",
                        style = MaterialTheme.typography.labelSmall,
                        color = NaviEmeraldDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            OutlinedTextField(
                value = holderName,
                onValueChange = onHolderNameChange,
                label = { Text("Full Name (as per Bank)") },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = NaviPurple) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_holder_input")
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = onPhoneNumberChange,
                label = { Text("Mobile Number (+91)") },
                placeholder = { Text("10-digit number") },
                leadingIcon = { Icon(Icons.Default.PhoneAndroid, null, tint = NaviPurple) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_phone_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(PopularIndianBanks) { bankChip ->
                    FilterChip(
                        selected = bankName.equals(bankChip, ignoreCase = true),
                        onClick = { onBankNameChange(bankChip) },
                        label = { Text(bankChip.replace(" Bank", "").replace("State Bank of India", "SBI"), maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NaviPlum,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedTextField(
                value = bankName,
                onValueChange = onBankNameChange,
                label = { Text("Bank Name") },
                placeholder = { Text("State Bank of India") },
                leadingIcon = { Icon(Icons.Default.AccountBalance, null, tint = NaviPurple) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_bank_name_input")
            )

            OutlinedTextField(
                value = accountNumber,
                onValueChange = onAccountNumberChange,
                label = { Text("Account Number (9–18 digits)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_account_input")
            )

            OutlinedTextField(
                value = ifscCode,
                onValueChange = onIfscCodeChange,
                label = { Text("IFSC Code") },
                placeholder = { Text("11-character IFSC") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_ifsc_input")
            )

            OutlinedTextField(
                value = upiId,
                onValueChange = onUpiIdChange,
                label = { Text("UPI ID (creates scannable QR)") },
                placeholder = { Text("Enter your UPI ID") },
                leadingIcon = { Icon(Icons.Default.QrCode2, null, tint = NaviEmeraldDark) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_upi_input")
            )

            Button(
                onClick = onSave,
                enabled = !isProcessing,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NaviEmerald, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("reg_save_btn")
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saving...")
                } else {
                    Text(
                        text = if (isLinked) "Save & View Primary QR" else "Register & Generate QR",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
