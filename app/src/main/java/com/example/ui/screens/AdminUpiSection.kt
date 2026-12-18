package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UpiRedeemRequestEntity
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmberRed
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminUpiRedeemSectionCard(
    requests: List<UpiRedeemRequestEntity>,
    onProcessRedeem: (redeemId: String, approvePaid: Boolean, note: String) -> Unit
) {
    val context = LocalContext.current
    var noticeText by remember { mutableStateOf<String?>(null) }
    val pendingCount = requests.count { it.status == "PENDING" }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, EmeraldSafe.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = EmeraldSafe)
                    Text(
                        text = "UPI Redeem Requests",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
                if (pendingCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = FireCoinGold.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "$pendingCount Pending",
                            style = MaterialTheme.typography.labelMedium,
                            color = FireCoinGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (!noticeText.isNullOrBlank()) {
                Text(
                    text = noticeText.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanPulse
                )
            }

            if (requests.isEmpty()) {
                Text(
                    text = "No UPI redeem requests yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            } else {
                requests.take(15).forEach { req ->
                    AdminUpiRequestRow(
                        req = req,
                        onCopyUpi = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("UPI ID", req.upiId))
                            noticeText = "Copied ${req.upiId}"
                        },
                        onLaunchUpiPay = {
                            val uri = Uri.parse(
                                "upi://pay?pa=${Uri.encode(req.upiId)}&pn=${Uri.encode(req.callsign)}&am=${req.amountInr}&cu=INR&tn=${Uri.encode("FireBattle Redeem")}"
                            )
                            val payIntent = Intent(Intent.ACTION_VIEW, uri)
                            try {
                                context.startActivity(Intent.createChooser(payIntent, "Pay ₹${req.amountInr} via UPI"))
                            } catch (_: ActivityNotFoundException) {
                                noticeText = "No UPI app found on this device"
                            }
                        },
                        onMarkPaid = { onProcessRedeem(req.id, true, "Paid ₹${req.amountInr} via UPI") },
                        onRejectRefund = { onProcessRedeem(req.id, false, "Rejected • ${req.coinsDeducted} Coins refunded") }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminUpiRequestRow(
    req: UpiRedeemRequestEntity,
    onCopyUpi: () -> Unit,
    onLaunchUpiPay: () -> Unit,
    onMarkPaid: () -> Unit,
    onRejectRefund: () -> Unit
) {
    val statusColor = when (req.status) {
        "PAID" -> EmeraldSafe
        "REJECTED" -> EmberRed
        else -> FireCoinGold
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianElevated,
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${req.callsign} • ₹${req.amountInr} (${req.coinsDeducted} Coins)",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "UPI: ${req.upiId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanPulse
                    )
                    if (req.gmail.isNotBlank()) {
                        Text(
                            text = req.gmail,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCopyUpi) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy UPI ID", tint = TextPrimary)
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = req.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (req.status == "PENDING") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onLaunchUpiPay,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.CurrencyRupee, contentDescription = null, modifier = Modifier.size(16.dp), tint = CyanPulse)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pay UPI", color = CyanPulse, style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = onMarkPaid,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSafe, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_upi_paid_${req.id}")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Paid", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onRejectRefund,
                        colors = ButtonDefaults.buttonColors(containerColor = EmberRed, contentColor = TextPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_upi_reject_${req.id}")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Refund", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
