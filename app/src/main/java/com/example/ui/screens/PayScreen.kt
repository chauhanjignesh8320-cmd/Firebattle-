package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CoinPayRepository
import com.example.data.ShopPaymentEntity
import com.example.data.ShopPaymentRecordResult
import com.example.ui.CoinPayUiState
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CoinGoldDeep
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NaviEmerald
import com.example.ui.theme.NaviEmeraldDark
import com.example.ui.theme.NaviEmeraldSoft
import com.example.ui.theme.NaviHeroTop
import com.example.ui.theme.NaviPlum
import com.example.ui.theme.NaviPurple
import com.example.ui.theme.NaviPurpleDark
import com.example.ui.theme.NaviPurpleSoft
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SurfaceWhite

private val QuickShopAmountsInr = listOf(20, 50, 100, 200, 500, 1000)

private data class PendingUpiCheck(
    val shopName: String,
    val shopUpiId: String,
    val amountInr: Int,
    val txnRef: String
)

@Composable
fun PayScreen(
    uiState: CoinPayUiState,
    initialShowQr: Boolean,
    autoLaunchScanner: Boolean,
    isProcessing: Boolean,
    lastShopPaymentResult: ShopPaymentRecordResult?,
    onClearAutoLaunchScanner: () -> Unit,
    onRecordShopPayment: (
        shopName: String,
        shopUpiId: String,
        amountInr: Int,
        txnRef: String,
        upiVerifiedSuccess: Boolean,
        utrRef: String
    ) -> Unit,
    onDismissShopPaymentResult: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember(initialShowQr) { mutableIntStateOf(if (initialShowQr) 1 else 0) }
    var showScannerDialog by remember { mutableStateOf(false) }

    var shopUpiId by remember { mutableStateOf("") }
    var shopName by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("100") }

    var activeUpiCheck by remember { mutableStateOf<PendingUpiCheck?>(null) }
    var confirmManualPayment by remember { mutableStateOf<PendingUpiCheck?>(null) }

    LaunchedEffect(autoLaunchScanner) {
        if (autoLaunchScanner) {
            selectedTab = 0
            showScannerDialog = true
            onClearAutoLaunchScanner()
        }
    }

    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        val pending = activeUpiCheck ?: return@rememberLauncherForActivityResult
        activeUpiCheck = null

        val rawResponse = activityResult.data?.getStringExtra("response").orEmpty()
        val parsed = parseUpiResponseString(rawResponse)
        val status = parsed["status"]?.uppercase().orEmpty()
        val approvalRef = parsed["approvalrefno"] ?: parsed["txnref"] ?: ""

        when {
            status == "SUCCESS" || status == "TXN_SUCCESS" -> {
                onRecordShopPayment(
                    pending.shopName,
                    pending.shopUpiId,
                    pending.amountInr,
                    pending.txnRef,
                    true,
                    approvalRef
                )
            }
            status == "FAILURE" || status == "FAILED" ||
                (activityResult.resultCode == Activity.RESULT_CANCELED && rawResponse.isNotBlank() && status.isNotBlank()) -> {
                Toast.makeText(context, "UPI payment failed or cancelled • 0 Coins added", Toast.LENGTH_LONG).show()
            }
            else -> {
                // Some UPI apps close without returning a standardized Status extra.
                // Ask the user to confirm & submit optional UTR for Admin approval.
                confirmManualPayment = pending
            }
        }
    }

    val parsedAmount = amountInput.toIntOrNull() ?: 0
    val rewardCoinsPreview = CoinPayRepository.calculateShopRewardCoins(parsedAmount)
    val cashbackInrPreview = CoinPayRepository.formatInrFromCoins(rewardCoinsPreview)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Pay at Any Shop & Earn Coins",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Scan any shop UPI QR (GPay / PhonePe / Paytm / BHIM) • Earn 1 Coin per ₹10",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = NaviPurpleSoft,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp)
                        ) {
                            PaySegmentTab(
                                title = "Scan & Pay Shop",
                                selected = selectedTab == 0,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pay_tab_shop"),
                                onClick = { selectedTab = 0 }
                            )
                            PaySegmentTab(
                                title = "My CoinPay ID",
                                selected = selectedTab == 1,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pay_tab_qr"),
                                onClick = { selectedTab = 1 }
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                item {
                    // Big Deep-Plum Scan Shop QR Card Button
                    Surface(
                        color = NaviPlum,
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showScannerDialog = true }
                            .testTag("pay_open_qr_scanner_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color.White.copy(alpha = 0.14f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "Scan shop QR",
                                    tint = NaviEmerald,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Scan Shop QR Code",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Use camera or pick QR photo from gallery",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            OutlinedTextField(
                                value = shopUpiId,
                                onValueChange = { shopUpiId = it },
                                label = { Text("Shopkeeper UPI ID") },
                                placeholder = { Text("kirana@okicici or 9876543210@ybl") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Storefront,
                                        contentDescription = null,
                                        tint = NaviPurple
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("shop_upi_id_input")
                            )

                            OutlinedTextField(
                                value = shopName,
                                onValueChange = { if (it.length <= 60) shopName = it },
                                label = { Text("Shop Name (auto-filled from QR)") },
                                placeholder = { Text("Shree Ganesh Kirana") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("shop_name_input")
                            )

                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { next ->
                                    if (next.length <= 6 && next.all { it.isDigit() }) {
                                        amountInput = next
                                    }
                                },
                                label = { Text("Payment Amount (₹)") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.CurrencyRupee,
                                        contentDescription = null,
                                        tint = NaviEmeraldDark
                                    )
                                },
                                supportingText = {
                                    Text("Pay ₹10 or more at any shop to earn Coins")
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("shop_amount_input")
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(QuickShopAmountsInr) { amt ->
                                    FilterChip(
                                        selected = parsedAmount == amt,
                                        onClick = { amountInput = amt.toString() },
                                        label = { Text("₹$amt") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NaviPurpleSoft,
                                            selectedLabelColor = NaviPurple
                                        ),
                                        modifier = Modifier.testTag("shop_quick_amount_$amt")
                                    )
                                }
                            }

                            Surface(
                                color = if (rewardCoinsPreview > 0) CoinGoldSoft else NaviHeroTop,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CardGiftcard,
                                        contentDescription = null,
                                        tint = if (rewardCoinsPreview > 0) CoinGoldDeep else NaviPurple,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (rewardCoinsPreview > 0) {
                                            "Earn +$rewardCoinsPreview Coins ($cashbackInrPreview cashback) when this ₹$parsedAmount UPI payment succeeds!"
                                        } else {
                                            "Enter ₹10+ to earn reward Coins (max 500 Coins/payment)."
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (rewardCoinsPreview > 0) CoinGoldDeep else NaviPurple
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    val cleanUpi = shopUpiId.trim().lowercase()
                                    if (!CoinPayRepository.isValidUpiId(cleanUpi)) {
                                        Toast.makeText(
                                            context,
                                            "Enter a valid shop UPI ID or scan QR code",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@Button
                                    }
                                    if (parsedAmount !in 1..CoinPayRepository.MAX_SHOP_PAYMENT_INR) {
                                        Toast.makeText(
                                            context,
                                            "Enter a valid ₹ amount (1–${CoinPayRepository.MAX_SHOP_PAYMENT_INR})",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@Button
                                    }
                                    val cleanShop = shopName.trim()
                                        .ifBlank { cleanUpi.substringBefore('@').replaceFirstChar { it.uppercase() } }
                                    val txnRef = "CP_${System.currentTimeMillis()}"
                                    val upiUri = Uri.Builder()
                                        .scheme("upi")
                                        .authority("pay")
                                        .appendQueryParameter("pa", cleanUpi)
                                        .appendQueryParameter("pn", cleanShop)
                                        .appendQueryParameter("am", "$parsedAmount.00")
                                        .appendQueryParameter("cu", "INR")
                                        .appendQueryParameter("tr", txnRef)
                                        .appendQueryParameter("tn", "CoinPay Shop Payment")
                                        .build()
                                    val intent = Intent(Intent.ACTION_VIEW, upiUri)
                                    val chooser = Intent.createChooser(intent, "Pay ₹$parsedAmount via UPI App")
                                    try {
                                        activeUpiCheck = PendingUpiCheck(
                                            shopName = cleanShop,
                                            shopUpiId = cleanUpi,
                                            amountInr = parsedAmount,
                                            txnRef = txnRef
                                        )
                                        upiLauncher.launch(chooser)
                                    } catch (_: Exception) {
                                        activeUpiCheck = null
                                        Toast.makeText(
                                            context,
                                            "No UPI app found (install GPay, PhonePe, Paytm, or BHIM)",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                },
                                enabled = !isProcessing && shopUpiId.isNotBlank() && parsedAmount > 0,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NaviEmerald,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("shop_pay_upi_submit_btn")
                            ) {
                                if (isProcessing) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Recording payment...")
                                } else {
                                    Text(
                                        text = if (parsedAmount > 0) "Pay ₹$parsedAmount via UPI App" else "Pay via UPI App",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "My Shop Payments (${uiState.shopPayments.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (uiState.shopPayments.isEmpty()) {
                    item {
                        Surface(
                            color = SurfaceWhite,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, OutlineMist),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Scan a shop QR and pay via GPay/PhonePe/Paytm to start earning Coins!",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(uiState.shopPayments.take(8), key = { it.id }) { pay ->
                        ShopPaymentStatusRow(pay)
                    }
                }
            } else {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = NaviPurpleSoft,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCode2,
                                        contentDescription = null,
                                        tint = NaviPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "My CoinPay Profile QR",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NaviPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = uiState.profile.callsign,
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiState.profile.displayHandle.ifBlank { "Setting up ID..." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = NaviPurple,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(20.dp),
                                shadowElevation = 2.dp,
                                modifier = Modifier.padding(4.dp)
                            ) {
                                DeterministicPayQrCanvas(
                                    payload = uiState.payLink,
                                    modifier = Modifier
                                        .size(210.dp)
                                        .padding(14.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = uiState.payLink,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { copyToClipboard(context, "Pay Link", uiState.payLink) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("qr_copy_link_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy")
                                }
                                Button(
                                    onClick = {
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "Join me on CoinPay & earn Coins on every shop UPI payment!\nMy Code: ${uiState.profile.referralCode}\n${uiState.referralLink}"
                                            )
                                        }
                                        context.startActivity(Intent.createChooser(share, "Share CoinPay"))
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NaviPurple),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("qr_share_link_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Share")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showScannerDialog) {
        ShopQrScannerDialog(
            onQrParsed = { parsed ->
                shopUpiId = parsed.upiId
                if (parsed.shopName.isNotBlank()) shopName = parsed.shopName
                if (parsed.amountInr != null && parsed.amountInr > 0) {
                    amountInput = parsed.amountInr.toString()
                }
                showScannerDialog = false
                Toast.makeText(
                    context,
                    "Scanned: ${parsed.shopName.ifBlank { parsed.upiId }}",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { showScannerDialog = false }
        )
    }

    confirmManualPayment?.let { pending ->
        var utrInput by remember(pending.txnRef) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { confirmManualPayment = null },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Confirm Shop Payment",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Your UPI app didn't send an automatic status back.\n\nIf you completed paying ₹${pending.amountInr} to ${pending.shopName}, enter the 12-digit UTR/Ref # (optional) and submit. Admin will verify & credit +${CoinPayRepository.calculateShopRewardCoins(pending.amountInr)} Coins!",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    OutlinedTextField(
                        value = utrInput,
                        onValueChange = { if (it.length <= 64) utrInput = it },
                        label = { Text("UTR / UPI Ref No. (optional)") },
                        placeholder = { Text("e.g. 435612349876") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shop_utr_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmManualPayment = null
                        onRecordShopPayment(
                            pending.shopName,
                            pending.shopUpiId,
                            pending.amountInr,
                            pending.txnRef,
                            false,
                            utrInput
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NaviEmerald),
                    modifier = Modifier.testTag("shop_confirm_paid_btn")
                ) {
                    Text("Yes, I Paid")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmManualPayment = null }) {
                    Text("Cancelled", color = DangerRed)
                }
            }
        )
    }

    lastShopPaymentResult?.let { res ->
        AlertDialog(
            onDismissRequest = onDismissShopPaymentResult,
            containerColor = SurfaceWhite,
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(if (res.creditedInstantly) NaviEmeraldSoft else CoinGoldSoft, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (res.creditedInstantly) Icons.Default.CheckCircle else Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = if (res.creditedInstantly) NaviEmeraldDark else CoinGoldDeep,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (res.creditedInstantly) "₹${res.amountInr} Paid!" else "Submitted!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Shop: ${res.shopName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary
                    )
                    Surface(
                        color = if (res.creditedInstantly) NaviEmeraldSoft else CoinGoldSoft,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (res.creditedInstantly) {
                                "+${res.rewardCoins} Coins Credited Instantly!"
                            } else {
                                "Pending Verification • +${res.rewardCoins} Coins on approval"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (res.creditedInstantly) NaviEmeraldDark else CoinGoldDeep,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        shopUpiId = ""
                        shopName = ""
                        amountInput = "100"
                        onDismissShopPaymentResult()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NaviPlum),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun ShopPaymentStatusRow(pay: ShopPaymentEntity) {
    val (bg, fg) = when (pay.status) {
        "CREDITED" -> NaviEmeraldSoft to NaviEmeraldDark
        "REJECTED" -> DangerRedSoft to DangerRed
        else -> CoinGoldSoft to CoinGoldDeep
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${pay.shopName} • ₹${pay.amountInr}",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${pay.shopUpiId} • ${formatShortTime(pay.createdAtMillis())}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = pay.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "+${pay.rewardCoins} C",
                    style = MaterialTheme.typography.labelSmall,
                    color = fg,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PaySegmentTab(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) NaviPlum else Color.Transparent,
        shape = RoundedCornerShape(11.dp),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else NaviPlum,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DeterministicPayQrCanvas(
    payload: String,
    modifier: Modifier = Modifier
) {
    val grid = 21
    val matrix = remember(payload) { buildQrVisualMatrix(payload, grid) }
    Canvas(
        modifier = modifier.semantics { contentDescription = "Personal CoinPay QR pattern for $payload" }
    ) {
        val cell = size.width / grid
        for (r in 0 until grid) {
            for (c in 0 until grid) {
                if (matrix[r][c]) {
                    drawRect(
                        color = NaviPurpleDark,
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell * 0.96f, cell * 0.96f)
                    )
                }
            }
        }
    }
}

private fun buildQrVisualMatrix(payload: String, size: Int): Array<BooleanArray> {
    val grid = Array(size) { BooleanArray(size) }

    fun drawFinder(row: Int, col: Int) {
        for (r in 0..6) {
            for (c in 0..6) {
                val border = r == 0 || r == 6 || c == 0 || c == 6
                val center = r in 2..4 && c in 2..4
                grid[row + r][col + c] = border || center
            }
        }
    }
    drawFinder(0, 0)
    drawFinder(0, size - 7)
    drawFinder(size - 7, 0)

    var seed = payload.fold(0x9E3779B9.toInt()) { acc, ch ->
        (acc * 31) xor ch.code
    }
    for (r in 0 until size) {
        for (c in 0 until size) {
            val inTopLeft = r < 8 && c < 8
            val inTopRight = r < 8 && c >= size - 8
            val inBottomLeft = r >= size - 8 && c < 8
            if (inTopLeft || inTopRight || inBottomLeft) continue
            seed = seed xor (seed shl 13)
            seed = seed xor (seed ushr 17)
            seed = seed xor (seed shl 5)
            grid[r][c] = (seed and 1) == 0
        }
    }
    return grid
}

private fun parseUpiResponseString(response: String): Map<String, String> {
    if (response.isBlank()) return emptyMap()
    return response.split("&")
        .mapNotNull { pair ->
            val parts = pair.split("=", limit = 2)
            if (parts.size == 2) parts[0].trim().lowercase() to parts[1].trim() else null
        }
        .toMap()
}
