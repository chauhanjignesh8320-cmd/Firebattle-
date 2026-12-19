package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CoinTransactionEntity
import com.example.ui.CoinPayUiState
import com.example.ui.theme.BeeHexLine
import com.example.ui.theme.BeeYellow
import com.example.ui.theme.BeeYellowDeep
import com.example.ui.theme.BeeYellowSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceWhite
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ScratchRewardsScreen(
    uiState: CoinPayUiState,
    onBack: () -> Unit,
    onClaimDailyBonus: () -> Unit
) {
    BackHandler { onBack() }

    val earnedRewards = uiState.transactions.filter { it.earn }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
    ) {
        // Top bar with yellow back arrow
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("scratch_rewards_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = BeeYellowDeep
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Rewards",
                style = MaterialTheme.typography.headlineLarge,
                color = InkPrimary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Claim rewards by redeeming scratch cards.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        if (!uiState.canClaimDailyBonus && earnedRewards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No rewards yet.\nRefer friends (+50 pts) or submit a Shop Payment / Recharge for Admin Coins!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (uiState.canClaimDailyBonus) {
                    item(key = "daily_claim_card") {
                        DailyScratchClaimCard(onClick = onClaimDailyBonus)
                    }
                }
                items(earnedRewards, key = { it.id }) { tx ->
                    HoneycombRewardCard(tx = tx)
                }
            }
        }
    }
}

@Composable
private fun DailyScratchClaimCard(onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BeeYellow),
        border = BorderStroke(1.5.dp, BeeYellowDeep.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("scratch_daily_claim_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HoneycombBackground(lineColor = Color.White.copy(alpha = 0.45f))
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = "Tap to claim daily reward",
                    tint = InkPrimary,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tap to Claim!",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Daily Bonus • +10 to +25 pts",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkPrimary.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun HoneycombRewardCard(tx: CoinTransactionEntity) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BeeHexLine.copy(alpha = 0.8f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HoneycombBackground(lineColor = BeeHexLine.copy(alpha = 0.55f))

            // Central double hexagon badge matching reference screenshot
            Canvas(
                modifier = Modifier
                    .size(116.dp)
                    .align(Alignment.Center)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension / 2f
                val innerR = outerR * 0.86f
                drawPath(buildHexPath(center, outerR), color = SurfaceWhite)
                drawPath(buildHexPath(center, outerR), color = BeeHexLine, style = Stroke(width = 1.5.dp.toPx()))
                drawPath(buildHexPath(center, innerR), color = BeeHexLine.copy(alpha = 0.65f), style = Stroke(width = 1.dp.toPx()))
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${tx.amount}",
                    fontSize = 28.sp,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "CoinPay Points",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    maxLines = 1
                )
            }

            Text(
                text = tx.title.ifBlank { "Added to your Points" },
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(BeeYellowSoft.copy(alpha = 0.65f))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun HoneycombBackground(lineColor: Color) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val hexR = 14.dp.toPx()
        val dx = hexR * 1.5f
        val dy = hexR * kotlin.math.sqrt(3f)
        var col = 0
        var x = -hexR
        while (x < size.width + hexR) {
            val yOffset = if (col % 2 == 0) 0f else dy / 2f
            var y = -hexR + yOffset
            while (y < size.height + hexR) {
                drawPath(
                    path = buildHexPath(Offset(x, y), hexR),
                    color = lineColor,
                    style = Stroke(width = 0.7.dp.toPx())
                )
                y += dy
            }
            x += dx
            col++
        }
    }
}

private fun buildHexPath(center: Offset, radius: Float): Path {
    val path = Path()
    for (i in 0 until 6) {
        val angleRad = Math.toRadians((60.0 * i) - 30.0)
        val px = center.x + (radius * cos(angleRad)).toFloat()
        val py = center.y + (radius * sin(angleRad)).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
}
