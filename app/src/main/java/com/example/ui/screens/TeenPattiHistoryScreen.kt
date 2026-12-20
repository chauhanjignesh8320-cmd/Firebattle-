package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CoinPayUiState
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.FeltBorder
import com.example.ui.theme.FeltSurface
import com.example.ui.theme.FeltSurfaceElevated
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.TextOnFelt
import com.example.ui.theme.TextOnFeltMuted
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TeenPattiHistoryScreen(uiState: CoinPayUiState) {
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val totalTx = uiState.transactions.size
    val winsCount = uiState.transactions.count { it.earn && it.title.contains("Win", ignoreCase = true) }

    RoyalFeltBackground(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Chip History",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalGoldBright
                    )
                    Text(
                        text = "Cloud-synced wins, rounds, daily bonuses, and refills",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextOnFeltMuted
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMiniCard(
                        label = "Current Stack",
                        value = numFmt.format(uiState.profile.coins),
                        valueColor = RoyalGoldBright,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        label = "Table Wins",
                        value = "$winsCount",
                        valueColor = ActionEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniCard(
                        label = "Events",
                        value = "$totalTx",
                        valueColor = TextOnFelt,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (uiState.transactions.isEmpty()) {
                item {
                    Surface(
                        color = FeltSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, FeltBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = TextOnFeltMuted,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No Rounds Logged Yet",
                                color = TextOnFelt,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Play a hand in the Lobby or claim your free starter chips!",
                                color = TextOnFeltMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(uiState.transactions, key = { it.id.ifBlank { "${it.title}_${it.timestampMillis()}" } }) { tx ->
                    Surface(
                        color = FeltSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, FeltBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = if (tx.earn) ActionEmerald.copy(alpha = 0.2f) else ActionCrimson.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        imageVector = if (tx.earn) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                        contentDescription = null,
                                        tint = if (tx.earn) ActionEmerald else ActionCrimson,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = tx.title,
                                        color = TextOnFelt,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatShortTime(tx.timestampMillis()),
                                        color = TextOnFeltMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${if (tx.earn) "+" else "-"}${numFmt.format(tx.amount)}",
                                color = if (tx.earn) ActionEmerald else Color(0xFFFCA5A5),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = FeltSurfaceElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, FeltBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, color = valueColor, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, color = TextOnFeltMuted, fontSize = 11.sp)
        }
    }
}
