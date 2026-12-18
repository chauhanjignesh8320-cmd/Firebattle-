package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CloudFireBattleRepository
import com.example.data.UpiRedeemRequestEntity
import com.example.ui.FireBattleUiState
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmberRed
import com.example.ui.theme.EmeraldSafe
import com.example.ui.theme.FireCoinGold
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalletScreen(
    uiState: FireBattleUiState,
    onSubmitUpiRedeem: (upiId: String, amountInr: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val dateFormatter = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }
    var selectedAmountInr by remember { mutableIntStateOf(CloudFireBattleRepository.UPI_REDEEM_AMOUNTS_INR.first()) }
    var upiIdInput by remember { mutableStateOf("") }

    LaunchedEffect(uiState.upiRedeems) {
        if (upiIdInput.isBlank()) {
            val previousUpi = uiState.upiRedeems.firstOrNull()?.upiId
            if (!previousUpi.isNullOrBlank()) {
                upiIdInput = previousUpi
            }
        }
    }

    val selectedCoinsRequired = CloudFireBattleRepository.coinsForRupees(selectedAmountInr)
    val inrValueText = CloudFireBattleRepository.formatInrFromCoins(profile.coins)
    val hasEnoughCoins = profile.coins >= selectedCoinsRequired
    val isUpiValid = CloudFireBattleRepository.isValidUpiId(upiIdInput)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, FireCoinGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(166.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_coin_vault_1797585345227),
                                contentDescription = stringResource(R.string.cd_vault_banner),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, ObsidianCard)
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 18.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "COIN WALLET • 10 COINS = ₹1",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = FireCoinGold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.MonetizationOn,
                                        contentDescription = null,
                                        tint = FireCoinGold,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${profile.coins} Coins",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = TextPrimary
                                    )
                                }
                                Text(
                                    text = "Value: $inrValueText",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EmeraldSafe,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            WalletStatBox("Value", inrValueText, EmeraldSafe, Modifier.weight(1f))
                            WalletStatBox("Earned", "${profile.totalCoinsEarned}", FireCoinGold, Modifier.weight(1f))
                            WalletStatBox("Wins", "${profile.wins}/${profile.matchesPlayed}", CyanPulse, Modifier.weight(1f))
                        }
                    }
                }
            }

            // UPI Redeem Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                    border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = null,
                                    tint = FlameOrange
                                )
                                Text(
                                    text = "UPI Redeem",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, FireCoinGold.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "10 Coins = ₹1",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FireCoinGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Text(
                            text = "Select an amount to withdraw via UPI:",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CloudFireBattleRepository.UPI_REDEEM_AMOUNTS_INR.forEach { amountInr ->
                                val coinsNeeded = CloudFireBattleRepository.coinsForRupees(amountInr)
                                val isSelected = selectedAmountInr == amountInr
                                val affordable = profile.coins >= coinsNeeded
                                UpiAmountChip(
                                    amountInr = amountInr,
                                    coinsRequired = coinsNeeded,
                                    selected = isSelected,
                                    affordable = affordable,
                                    onClick = { selectedAmountInr = amountInr }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = upiIdInput,
                            onValueChange = { if (it.length <= 64) upiIdInput = it.replace(" ", "") },
                            label = { Text("Enter UPI ID") },
                            placeholder = { Text("name@upi or 9876543210@ybl") },
                            leadingIcon = {
                                Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = CyanPulse)
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("upi_id_input")
                        )

                        if (!hasEnoughCoins) {
                            val missing = selectedCoinsRequired - profile.coins
                            Text(
                                text = "Need $missing more Coins to redeem ₹$selectedAmountInr ($selectedCoinsRequired Coins required).",
                                style = MaterialTheme.typography.labelMedium,
                                color = FireCoinGold
                            )
                        } else if (upiIdInput.isNotBlank() && !isUpiValid) {
                            Text(
                                text = "Enter a valid UPI ID containing '@' (example: player@ybl).",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmberRed
                            )
                        }

                        Button(
                            onClick = { onSubmitUpiRedeem(upiIdInput, selectedAmountInr) },
                            enabled = hasEnoughCoins && isUpiValid,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FlameOrange,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("upi_redeem_submit_button")
                        ) {
                            Text(
                                text = "Redeem ₹$selectedAmountInr ($selectedCoinsRequired Coins)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (uiState.upiRedeems.isNotEmpty()) {
                item {
                    Text(
                        text = "My UPI Redeems",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }

                items(uiState.upiRedeems, key = { "upi_${it.id}" }) { req ->
                    UpiRedeemHistoryRow(req = req, dateFormatter = dateFormatter)
                }
            }

            item {
                Text(
                    text = "Coin History",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            if (uiState.transactions.isEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No coin history yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(uiState.transactions, key = { it.id }) { tx ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                        border = BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier.fillMaxWidth()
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
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (tx.earn) EmeraldSafe.copy(alpha = 0.16f) else EmberRed.copy(alpha = 0.16f),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (tx.earn) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                            contentDescription = null,
                                            tint = if (tx.earn) EmeraldSafe else EmberRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(tx.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        dateFormatter.format(Date(tx.timestampMillis())),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Text(
                                text = "${if (tx.earn) "+" else "-"}${tx.amount} Coins",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (tx.earn) FireCoinGold else EmberRed
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun UpiAmountChip(
    amountInr: Int,
    coinsRequired: Int,
    selected: Boolean,
    affordable: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        selected -> FlameOrange
        affordable -> EmeraldSafe.copy(alpha = 0.45f)
        else -> ObsidianOutline
    }
    val bgColor = when {
        selected -> FlameOrange.copy(alpha = 0.18f)
        else -> ObsidianElevated
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .defaultMinSize(minWidth = 88.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("upi_tier_$amountInr")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "₹$amountInr",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) FlameOrange else TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (affordable) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldSafe,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = "$coinsRequired Coins",
                style = MaterialTheme.typography.labelSmall,
                color = if (affordable) FireCoinGold else TextSecondary
            )
        }
    }
}

@Composable
private fun UpiRedeemHistoryRow(
    req: UpiRedeemRequestEntity,
    dateFormatter: SimpleDateFormat
) {
    val statusColor = when (req.status) {
        "PAID" -> EmeraldSafe
        "REJECTED" -> EmberRed
        else -> FireCoinGold
    }
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "₹${req.amountInr} via UPI • ${req.upiId}",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${req.coinsDeducted} Coins • ${dateFormatter.format(Date(req.createdAtMillis()))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                if (req.adminNote.isNotBlank()) {
                    Text(
                        text = req.adminNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanPulse
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = statusColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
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
}

@Composable
private fun WalletStatBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianElevated,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = color)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
