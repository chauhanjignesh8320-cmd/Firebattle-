package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.CoinPayUiState
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.CoinGoldDeep
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NaviEmeraldDark
import com.example.ui.theme.NaviEmeraldSoft
import com.example.ui.theme.NaviPurple
import com.example.ui.theme.NaviPurpleSoft
import com.example.ui.theme.SurfaceWhite

private enum class HistoryFilter(val label: String) {
    ALL("All"),
    SHOP_PAYS("Shop Pays"),
    REWARDS("Rewards"),
    SPENT("Redeems")
}

@Composable
fun HistoryScreen(
    uiState: CoinPayUiState
) {
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }

    val filteredTransactions = remember(uiState.transactions, filter) {
        when (filter) {
            HistoryFilter.ALL -> uiState.transactions
            HistoryFilter.SHOP_PAYS -> emptyList()
            HistoryFilter.SPENT -> uiState.transactions.filter { !it.earn }
            HistoryFilter.REWARDS -> uiState.transactions.filter { it.earn }
        }
    }

    val showShopPayments = filter == HistoryFilter.ALL || filter == HistoryFilter.SHOP_PAYS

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Payment & Coin History",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HistoryFilter.entries) { entry ->
                            FilterChip(
                                selected = filter == entry,
                                onClick = { filter = entry },
                                label = { Text(entry.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NaviPurpleSoft,
                                    selectedLabelColor = NaviPurple
                                ),
                                modifier = Modifier.testTag("history_filter_${entry.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (showShopPayments && uiState.shopPayments.isNotEmpty()) {
                item {
                    Text(
                        text = "Payments & Recharges",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(uiState.shopPayments, key = { "shop_${it.id}" }) { pay ->
                    val (bg, fg) = when (pay.status) {
                        "CREDITED" -> NaviEmeraldSoft to NaviEmeraldDark
                        "REJECTED" -> DangerRedSoft to DangerRed
                        else -> CoinGoldSoft to CoinGoldDeep
                    }
                    val typeLabel = if (pay.requestType == "RECHARGE") "RECHARGE" else "SHOP"
                    val statusLabel = if (pay.status == "PENDING") "PENDING ADMIN" else pay.status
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
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(bg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowUpward,
                                    contentDescription = typeLabel,
                                    tint = fg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "[$typeLabel] ${pay.shopName} • ₹${pay.amountInr}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$statusLabel • ${formatShortTime(pay.createdAtMillis())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "+${pay.rewardCoins} C",
                                style = MaterialTheme.typography.titleSmall,
                                color = fg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (filter != HistoryFilter.SHOP_PAYS && filteredTransactions.isNotEmpty()) {
                item {
                    Text(
                        text = "Coin Ledger",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (filteredTransactions.isEmpty() && !(showShopPayments && uiState.shopPayments.isNotEmpty())) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No entries found",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Shop UPI payments, rewards, referrals, and UPI redeems appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredTransactions, key = { it.id }) { tx ->
                    val isReward = tx.earn && (
                        tx.title.contains("Cashback", ignoreCase = true) ||
                            tx.title.contains("Daily", ignoreCase = true) ||
                            tx.title.contains("Refer", ignoreCase = true)
                        )
                    val (bg, fg, icon) = when {
                        !tx.earn -> Triple(DangerRedSoft, DangerRed, Icons.Default.ArrowUpward)
                        isReward -> Triple(CoinGoldSoft, CoinGoldDeep, Icons.Default.CardGiftcard)
                        else -> Triple(NaviEmeraldSoft, NaviEmeraldDark, Icons.Default.ArrowDownward)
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
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(bg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = if (tx.earn) "Earned" else "Spent",
                                    tint = fg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatShortTime(tx.timestampMillis()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (tx.earn) "+${tx.amount}" else "-${tx.amount}",
                                style = MaterialTheme.typography.titleSmall,
                                color = fg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
