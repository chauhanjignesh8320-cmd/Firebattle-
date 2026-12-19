package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.ui.theme.NaviPurpleSoft
import com.example.ui.theme.OutlineMist
import com.example.ui.theme.SurfaceWhite

private val QuickShopAmountsInr = listOf(20, 50, 100, 200, 500, 1000)
private val RechargeCategories = listOf("Mobile", "DTH", "Electricity", "FASTag")
private val RechargeOperators = listOf("Jio", "Airtel", "Vi", "BSNL", "Tata Play", "Other")
private val QuickRechargeAmountsInr = listOf(149, 199, 239, 299, 399, 666, 999)

private data class PendingUpiCheck(
    val shopName: String,
    val shopUpiId: String,
    val amountInr: Int,
    val txnRef: String,
    val requestType: String,
    val targetInfo: String
)

@Composable
fun PayScreen(
    uiState: CoinPayUiState,
    initialTab: Int,
    autoLaunchScanner: Boolean,
    isProcessing: Boolean,
    lastShopPaymentResult: ShopPaymentRecordResult?,
    onClearAutoLaunchScanner: () -> Unit,
    onSaveBankAccount: (
        accountHolderName: String,
        bankName: String,
        accountNumber: String,
        ifscCode: String,
        upiId: String,
        phoneNumber: String,
        onSaved: () -> Unit
    ) -> Unit,
    onRecordShopPayment: (
        shopName: String,
        shopUpiId: String,
        amountInr: Int,
        txnRef: String,
        upiVerifiedSuccess: Boolean,
        utrRef: String,
        requestType: String,
        targetInfo: String
    ) -> Unit,
    onDismissShopPaymentResult: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var showScannerDialog by remember { mutableStateOf(false) }

    // Shop Pay fields
    var shopUpiId by remember { mutableStateOf("") }
    var shopName by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("100") }

    // Recharge fields
    var rechargeCategory by remember { mutableStateOf("Mobile") }
    var rechargeOperator by remember { mutableStateOf("Jio") }
    var rechargeNumber by remember { mutableStateOf("") }
    var rechargeAmountInput by remember { mutableStateOf("299") }
    var rechargeUtrInput by remember { mutableStateOf("") }
    var rechargeBillerUpi by remember { mutableStateOf("") }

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
                    approvalRef,
                    pending.requestType,
                    pending.targetInfo
                )
            }
            status == "FAILURE" || status == "FAILED" ||
                (activityResult.resultCode == Activity.RESULT_CANCELED && rawResponse.isNotBlank() && status.isNotBlank()) -> {
                Toast.makeText(context, "UPI payment failed or cancelled • Not submitted", Toast.LENGTH_LONG).show()
            }
            else -> {
                confirmManualPayment = pending
            }
        }
    }

    val parsedAmount = amountInput.toIntOrNull() ?: 0
    val rewardCoinsPreview = CoinPayRepository.calculateShopRewardCoins(parsedAmount)
    val parsedRechargeAmount = rechargeAmountInput.toIntOrNull() ?: 0
    val rechargeCoinsPreview = CoinPayRepository.calculateShopRewardCoins(parsedRechargeAmount)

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
                        text = when (selectedTab) {
                            1 -> "Recharge & Earn Coins"
                            2 -> "My Bank Account"
                            else -> "Shop Pay & Earn Coins"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Add Bank → Pay or Recharge → Admin verifies & gives Coins",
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
                                title = "Shop Pay",
                                selected = selectedTab == 0,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pay_tab_shop"),
                                onClick = { selectedTab = 0 }
                            )
                            PaySegmentTab(
                                title = "Recharge",
                                selected = selectedTab == 1,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pay_tab_recharge"),
                                onClick = { selectedTab = 1 }
                            )
                            PaySegmentTab(
                                title = if (uiState.hasBankAccount) "Bank ✓" else "My Bank",
                                selected = selectedTab == 2,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pay_tab_bank"),
                                onClick = { selectedTab = 2 }
                            )
                        }
                    }
                }
            }

            if (selectedTab == 2) {
                item {
                    BankAccountCardContent(
                        bankAccount = uiState.bankAccount,
                        isProcessing = isProcessing,
                        onSaveBankAccount = onSaveBankAccount,
                        onLinkedSuccess = { /* Stay on card so user sees green Linked badge */ }
                    )
                }
            } else {
                // Bank Account Required Gate Banner or Linked Chip
                item {
                    if (!uiState.hasBankAccount) {
                        Surface(
                            color = CoinGoldSoft,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CoinGoldDeep.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bank_required_banner")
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
                                        imageVector = Icons.Default.AccountBalance,
                                        contentDescription = null,
                                        tint = CoinGoldDeep,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Add Bank Account First",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Link your bank account to submit payments & earn Coins from Admin.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CoinGoldDeep
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { selectedTab = 2 },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NaviPlum,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("bank_required_add_btn")
                                ) {
                                    Text("Add Bank", maxLines = 1)
                                }
                            }
                        }
                    } else {
                        Surface(
                            color = NaviEmeraldSoft,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NaviEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedTab = 2 }
                                .testTag("linked_bank_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = NaviEmeraldDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Linked Bank: ${uiState.bankAccount?.summary.orEmpty()}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NaviEmeraldDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "Edit",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NaviPlum,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (selectedTab == 0) {
                    item {
                        // Scan Shop QR Button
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

                                AdminAwardNoticePill(
                                    amountInr = parsedAmount,
                                    suggestedCoins = rewardCoinsPreview
                                )

                                Button(
                                    onClick = {
                                        if (!uiState.hasBankAccount) {
                                            selectedTab = 2
                                            Toast.makeText(context, "Please add your Bank Account first", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        val cleanUpi = shopUpiId.trim().lowercase()
                                        if (!CoinPayRepository.isValidUpiId(cleanUpi)) {
                                            Toast.makeText(context, "Enter a valid shop UPI ID or scan QR", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        if (parsedAmount !in 1..CoinPayRepository.MAX_SHOP_PAYMENT_INR) {
                                            Toast.makeText(context, "Enter a valid ₹ amount (1–${CoinPayRepository.MAX_SHOP_PAYMENT_INR})", Toast.LENGTH_SHORT).show()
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
                                        val chooser = Intent.createChooser(Intent(Intent.ACTION_VIEW, upiUri), "Pay ₹$parsedAmount via UPI App")
                                        try {
                                            activeUpiCheck = PendingUpiCheck(
                                                shopName = cleanShop,
                                                shopUpiId = cleanUpi,
                                                amountInr = parsedAmount,
                                                txnRef = txnRef,
                                                requestType = "SHOP_PAYMENT",
                                                targetInfo = cleanUpi
                                            )
                                            upiLauncher.launch(chooser)
                                        } catch (_: Exception) {
                                            activeUpiCheck = null
                                            Toast.makeText(context, "No UPI app found (install GPay, PhonePe, Paytm, or BHIM)", Toast.LENGTH_LONG).show()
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
                                        Text("Submitting...")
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
                } else {
                    // RECHARGE TAB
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
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Select Recharge Type",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(RechargeCategories) { cat ->
                                        FilterChip(
                                            selected = rechargeCategory == cat,
                                            onClick = { rechargeCategory = cat },
                                            label = { Text(cat) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NaviPlum,
                                                selectedLabelColor = Color.White
                                            ),
                                            modifier = Modifier.testTag("recharge_cat_${cat.lowercase()}")
                                        )
                                    }
                                }

                                Text(
                                    text = "Operator / Provider",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(RechargeOperators) { op ->
                                        FilterChip(
                                            selected = rechargeOperator == op,
                                            onClick = { rechargeOperator = op },
                                            label = { Text(op) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NaviPurpleSoft,
                                                selectedLabelColor = NaviPurple
                                            ),
                                            modifier = Modifier.testTag("recharge_op_${op.lowercase().replace(" ", "_")}")
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = rechargeNumber,
                                    onValueChange = { if (it.length <= 24) rechargeNumber = it },
                                    label = {
                                        Text(
                                            when (rechargeCategory) {
                                                "Mobile" -> "Mobile Number (10 digits)"
                                                "DTH" -> "Subscriber / Customer ID"
                                                "Electricity" -> "Consumer Number"
                                                else -> "Vehicle / FASTag Number"
                                            }
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.PhoneAndroid,
                                            contentDescription = null,
                                            tint = NaviPurple
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = if (rechargeCategory == "Mobile") KeyboardType.Phone else KeyboardType.Text
                                    ),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("recharge_number_input")
                                )

                                OutlinedTextField(
                                    value = rechargeAmountInput,
                                    onValueChange = { next ->
                                        if (next.length <= 6 && next.all { it.isDigit() }) {
                                            rechargeAmountInput = next
                                        }
                                    },
                                    label = { Text("Recharge Amount (₹)") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.CurrencyRupee,
                                            contentDescription = null,
                                            tint = NaviEmeraldDark
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("recharge_amount_input")
                                )

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(QuickRechargeAmountsInr) { amt ->
                                        FilterChip(
                                            selected = parsedRechargeAmount == amt,
                                            onClick = { rechargeAmountInput = amt.toString() },
                                            label = { Text("₹$amt") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NaviPurpleSoft,
                                                selectedLabelColor = NaviPurple
                                            ),
                                            modifier = Modifier.testTag("recharge_quick_amount_$amt")
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = rechargeUtrInput,
                                    onValueChange = { if (it.length <= 64) rechargeUtrInput = it },
                                    label = { Text("UTR / Recharge Ref No. (recommended)") },
                                    placeholder = { Text("e.g. 435612349876") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("recharge_utr_input")
                                )

                                OutlinedTextField(
                                    value = rechargeBillerUpi,
                                    onValueChange = { if (it.length <= 64) rechargeBillerUpi = it },
                                    label = { Text("Biller UPI ID (optional, for UPI launch)") },
                                    placeholder = { Text("optional@upi") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("recharge_biller_upi_input")
                                )

                                AdminAwardNoticePill(
                                    amountInr = parsedRechargeAmount,
                                    suggestedCoins = rechargeCoinsPreview
                                )

                                Button(
                                    onClick = {
                                        if (!uiState.hasBankAccount) {
                                            selectedTab = 2
                                            Toast.makeText(context, "Please add your Bank Account first", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        val cleanNum = rechargeNumber.trim()
                                        if (cleanNum.length < 4) {
                                            Toast.makeText(context, "Enter valid mobile / consumer number", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        if (parsedRechargeAmount !in 1..CoinPayRepository.MAX_SHOP_PAYMENT_INR) {
                                            Toast.makeText(context, "Enter a valid ₹ amount", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        val label = "$rechargeOperator $rechargeCategory"
                                        val target = "$cleanNum • $rechargeOperator"
                                        val txnRef = "RCH_${System.currentTimeMillis()}"
                                        val cleanBillerUpi = rechargeBillerUpi.trim().lowercase()

                                        if (cleanBillerUpi.isNotEmpty() && CoinPayRepository.isValidUpiId(cleanBillerUpi)) {
                                            val upiUri = Uri.Builder()
                                                .scheme("upi")
                                                .authority("pay")
                                                .appendQueryParameter("pa", cleanBillerUpi)
                                                .appendQueryParameter("pn", label)
                                                .appendQueryParameter("am", "$parsedRechargeAmount.00")
                                                .appendQueryParameter("cu", "INR")
                                                .appendQueryParameter("tr", txnRef)
                                                .appendQueryParameter("tn", "CoinPay $label")
                                                .build()
                                            try {
                                                activeUpiCheck = PendingUpiCheck(
                                                    shopName = label,
                                                    shopUpiId = cleanBillerUpi,
                                                    amountInr = parsedRechargeAmount,
                                                    txnRef = txnRef,
                                                    requestType = "RECHARGE",
                                                    targetInfo = target
                                                )
                                                upiLauncher.launch(Intent.createChooser(Intent(Intent.ACTION_VIEW, upiUri), "Pay Recharge via UPI"))
                                            } catch (_: Exception) {
                                                activeUpiCheck = null
                                                onRecordShopPayment(
                                                    label,
                                                    cleanBillerUpi,
                                                    parsedRechargeAmount,
                                                    txnRef,
                                                    false,
                                                    rechargeUtrInput.trim(),
                                                    "RECHARGE",
                                                    target
                                                )
                                            }
                                        } else {
                                            onRecordShopPayment(
                                                label,
                                                "",
                                                parsedRechargeAmount,
                                                txnRef,
                                                false,
                                                rechargeUtrInput.trim(),
                                                "RECHARGE",
                                                target
                                            )
                                        }
                                    },
                                    enabled = !isProcessing && rechargeNumber.isNotBlank() && parsedRechargeAmount > 0,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NaviEmerald,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("recharge_submit_btn")
                                ) {
                                    if (isProcessing) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text("Submitting...")
                                    } else {
                                        Text(
                                            text = if (rechargeBillerUpi.isNotBlank()) "Pay & Submit Recharge" else "Submit Recharge for Coins",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Recent submissions list (shared across Shop Pay & Recharge)
                item {
                    Text(
                        text = "My Payment & Recharge Requests (${uiState.shopPayments.size})",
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
                                text = "After adding your Bank Account, submit any Shop Payment or Recharge here. Admin will verify & add Coins to your wallet!",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(uiState.shopPayments.take(10), key = { it.id }) { pay ->
                        ShopPaymentStatusRow(pay)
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
        var utrInput by remember(pending.txnRef) { mutableStateOf(if (pending.requestType == "RECHARGE") rechargeUtrInput else "") }
        AlertDialog(
            onDismissRequest = { confirmManualPayment = null },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = if (pending.requestType == "RECHARGE") "Confirm Recharge" else "Confirm Shop Payment",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "If you paid ₹${pending.amountInr} for ${pending.shopName}, enter the 12-digit UTR/Ref # (optional) and submit. Admin will verify & give Coins!",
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
                            utrInput,
                            pending.requestType,
                            pending.targetInfo
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NaviEmerald),
                    modifier = Modifier.testTag("shop_confirm_paid_btn")
                ) {
                    Text("Send to Admin")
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
                            .background(CoinGoldSoft, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = CoinGoldDeep,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Sent to Admin!",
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
                        text = "${res.shopName} • ₹${res.amountInr}",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = NaviHeroTop,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Admin will verify your Bank + Payment/Recharge and give Coins (suggested: +${res.rewardCoins} Coins).",
                            style = MaterialTheme.typography.bodySmall,
                            color = NaviPlum,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
                        rechargeNumber = ""
                        rechargeUtrInput = ""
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
private fun AdminAwardNoticePill(
    amountInr: Int,
    suggestedCoins: Int
) {
    Surface(
        color = NaviHeroTop,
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
                tint = NaviPurple,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (amountInr > 0) {
                    "Admin will verify & give Coins (suggested +$suggestedCoins Coins for ₹$amountInr)."
                } else {
                    "Enter amount to send to Admin for Coin verification."
                },
                style = MaterialTheme.typography.labelMedium,
                color = NaviPlum
            )
        }
    }
}

@Composable
private fun ShopPaymentStatusRow(pay: ShopPaymentEntity) {
    val (bg, fg) = when (pay.status) {
        "CREDITED" -> NaviEmeraldSoft to NaviEmeraldDark
        "REJECTED" -> DangerRedSoft to DangerRed
        else -> CoinGoldSoft to CoinGoldDeep
    }
    val isRecharge = pay.requestType == "RECHARGE"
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
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = if (isRecharge) NaviPurpleSoft else NaviHeroTop,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (isRecharge) "RECHARGE" else "SHOP",
                            style = MaterialTheme.typography.labelSmall,
                            color = NaviPlum,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${pay.shopName} • ₹${pay.amountInr}",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = listOf(pay.targetInfo.ifBlank { pay.shopUpiId }, pay.bankSummary)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ") + " • ${formatShortTime(pay.createdAtMillis())}",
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
                        text = if (pay.status == "PENDING") "PENDING ADMIN" else pay.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (pay.status == "CREDITED") "+${pay.rewardCoins} C Given" else "Est. +${pay.rewardCoins} C",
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
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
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
