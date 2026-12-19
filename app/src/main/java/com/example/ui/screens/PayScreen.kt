package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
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
import com.example.data.CoinTransferResult
import com.example.ui.CoinPayUiState
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDeep
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NaviEmerald
import com.example.ui.theme.NaviEmeraldDark
import com.example.ui.theme.NaviEmeraldSoft
import com.example.ui.theme.NaviPurple
import com.example.ui.theme.NaviPurpleDark
import com.example.ui.theme.NaviPurpleSoft
import com.example.ui.theme.SurfaceWhite

private val QuickTransferAmounts = listOf(10, 50, 100, 200, 500)

@Composable
fun PayScreen(
    uiState: CoinPayUiState,
    initialRecipient: String?,
    initialShowQr: Boolean,
    isSending: Boolean,
    lastTransferSuccess: CoinTransferResult?,
    onClearRecipientPrefill: () -> Unit,
    onSendCoins: (receiverInput: String, amount: Int, note: String) -> Unit,
    onDismissSuccess: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember(initialShowQr) { mutableIntStateOf(if (initialShowQr) 1 else 0) }
    var recipientInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("50") }
    var noteInput by remember { mutableStateOf("") }

    LaunchedEffect(initialRecipient) {
        if (!initialRecipient.isNullOrBlank()) {
            recipientInput = "${CoinPayRepository.extractHandleSlug(initialRecipient)}@coinpay"
            selectedTab = 0
            onClearRecipientPrefill()
        }
    }

    val parsedAmount = amountInput.toIntOrNull() ?: 0
    val cashbackPreview = CoinPayRepository.calculateCashbackCoins(parsedAmount)
    val inrPreview = CoinPayRepository.formatInrFromCoins(parsedAmount)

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
                        text = "Pay & Receive Coins",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Balance: ${uiState.profile.coins} Coins (${CoinPayRepository.formatInrFromCoins(uiState.profile.coins)})",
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
                            SegmentTab(
                                title = "Send Coins",
                                selected = selectedTab == 0,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pay_tab_send"),
                                onClick = { selectedTab = 0 }
                            )
                            SegmentTab(
                                title = "My QR & Link",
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
                if (uiState.otherPayHandles.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Tap a Friend to Pay",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(uiState.otherPayHandles, key = { it.handle }) { friend ->
                                    val isSelected = CoinPayRepository.extractHandleSlug(recipientInput) == friend.handle
                                    Surface(
                                        color = if (isSelected) NaviPurple else SurfaceWhite,
                                        shape = RoundedCornerShape(14.dp),
                                        shadowElevation = 1.dp,
                                        modifier = Modifier
                                            .clickable { recipientInput = friend.displayHandle }
                                            .testTag("pay_friend_chip_${friend.handle}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .background(
                                                        if (isSelected) Color.White.copy(alpha = 0.22f) else NaviPurpleSoft,
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = friend.displayName.firstOrNull()?.uppercase() ?: "C",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isSelected) Color.White else NaviPurple,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = friend.displayName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isSelected) Color.White else InkPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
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
                                value = recipientInput,
                                onValueChange = { recipientInput = it },
                                label = { Text("Recipient CoinPay ID or Pay Link") },
                                placeholder = { Text("friend_1234@coinpay") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pay_recipient_input")
                            )

                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { next ->
                                    if (next.length <= 4 && next.all { it.isDigit() }) {
                                        amountInput = next
                                    }
                                },
                                label = { Text("Coins to Send (max ${CoinPayRepository.MAX_TRANSFER_COINS})") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.MonetizationOn,
                                        contentDescription = null,
                                        tint = CoinGold
                                    )
                                },
                                supportingText = {
                                    Text(
                                        text = if (parsedAmount > 0) "Value: $inrPreview (10 Coins = ₹1)" else "Enter 1 to ${CoinPayRepository.MAX_TRANSFER_COINS} Coins"
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pay_amount_input")
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(QuickTransferAmounts) { amt ->
                                    FilterChip(
                                        selected = parsedAmount == amt,
                                        onClick = { amountInput = amt.toString() },
                                        label = { Text("$amt") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NaviPurpleSoft,
                                            selectedLabelColor = NaviPurple
                                        ),
                                        modifier = Modifier.testTag("pay_quick_amount_$amt")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = noteInput,
                                onValueChange = { if (it.length <= 80) noteInput = it },
                                label = { Text("Note (optional)") },
                                placeholder = { Text("Thanks, treat, split...") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pay_note_input")
                            )

                            Surface(
                                color = if (cashbackPreview > 0) CoinGoldSoft else NaviEmeraldSoft,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CardGiftcard,
                                        contentDescription = null,
                                        tint = if (cashbackPreview > 0) CoinGoldDeep else NaviEmeraldDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (cashbackPreview > 0) {
                                            "Instant 5% Cashback! You'll get +$cashbackPreview Coins back."
                                        } else {
                                            "Send 10+ Coins to unlock 5% instant cashback (up to 25 Coins)!"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (cashbackPreview > 0) CoinGoldDeep else NaviEmeraldDark
                                    )
                                }
                            }

                            Button(
                                onClick = { onSendCoins(recipientInput, parsedAmount, noteInput) },
                                enabled = !isSending && recipientInput.isNotBlank() && parsedAmount > 0,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NaviEmerald,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("pay_send_submit_btn")
                            ) {
                                if (isSending) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Sending Coins...")
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (parsedAmount > 0) "Pay $parsedAmount Coins" else "Send Coins",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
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
                                        text = "Receive CoinPay Coins",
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
                                    onClick = {
                                        copyToClipboard(context, "Pay Link", uiState.payLink)
                                    },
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
                                    Text("Copy Link")
                                }
                                Button(
                                    onClick = {
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "Send me virtual Coins on CoinPay!\nID: ${uiState.profile.displayHandle}\nLink: ${uiState.payLink}"
                                            )
                                        }
                                        context.startActivity(Intent.createChooser(share, "Share CoinPay Link"))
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

    if (lastTransferSuccess != null) {
        AlertDialog(
            onDismissRequest = onDismissSuccess,
            containerColor = SurfaceWhite,
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(NaviEmeraldSoft, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Transfer successful",
                            tint = NaviEmeraldDark,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${lastTransferSuccess.amountSent} Coins Sent!",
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
                        text = "Paid to ${lastTransferSuccess.receiverName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary
                    )
                    Text(
                        text = lastTransferSuccess.receiverHandle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    if (lastTransferSuccess.cashbackEarned > 0) {
                        Surface(
                            color = CoinGoldSoft,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Instant Cashback Earned: +${lastTransferSuccess.cashbackEarned} Coins!",
                                style = MaterialTheme.typography.labelMedium,
                                color = CoinGoldDeep,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        amountInput = "50"
                        noteInput = ""
                        onDismissSuccess()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NaviEmerald),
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
private fun SegmentTab(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) NaviPurple else Color.Transparent,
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
                color = if (selected) Color.White else NaviPurple,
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
