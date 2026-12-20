package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.PlayingCard
import com.example.game.Rank
import com.example.ui.theme.CardBackGold
import com.example.ui.theme.CardBackMaroon
import com.example.ui.theme.CardBlack
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CardRed
import com.example.ui.theme.FeltDeepNight
import com.example.ui.theme.FeltEmerald
import com.example.ui.theme.FeltEmeraldDark
import com.example.ui.theme.FeltEmeraldLight
import com.example.ui.theme.FeltSurface
import com.example.ui.theme.FeltSurfaceElevated
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldDeep
import com.example.ui.theme.TextOnFelt
import com.example.ui.theme.TextOnFeltMuted
import com.example.ui.theme.TextOnGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RoyalFeltBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(
                Brush.radialGradient(
                    colors = listOf(FeltEmeraldLight, FeltEmerald, FeltEmeraldDark, FeltDeepNight),
                    radius = 1200f
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 44.dp.toPx()
            val strokeColor = Color.White.copy(alpha = 0.03f)
            var x = -size.height
            while (x < size.width + size.height) {
                drawLine(
                    color = strokeColor,
                    start = Offset(x, 0f),
                    end = Offset(x + size.height, size.height),
                    strokeWidth = 1f
                )
                drawLine(
                    color = strokeColor,
                    start = Offset(x + size.height, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
        }
        content()
    }
}

@Composable
fun PlayingCardView(
    card: PlayingCard?,
    faceUp: Boolean,
    isWild: Boolean = false,
    width: Dp = 56.dp,
    height: Dp = 80.dp,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (faceUp && card != null) 180f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "card_flip"
    )
    val showFront = rotation > 90f && card != null

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(8.dp))
    ) {
        if (showFront && card != null) {
            // Counter-flip front content so it is not mirrored
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .clip(RoundedCornerShape(8.dp))
                    .background(CardIvory)
                    .border(
                        width = if (isWild) 2.dp else 1.2.dp,
                        color = if (isWild) RoyalGold else CardBorder,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 4.dp, vertical = 3.dp)
            ) {
                val suitColor = if (card.suit.isRed) CardRed else CardBlack
                val cornerFontSize = (width.value * 0.24f).coerceIn(9f, 15f).sp
                val centerFontSize = (width.value * 0.42f).coerceIn(14f, 28f).sp

                Column(
                    modifier = Modifier.align(Alignment.TopStart),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = card.rank.label,
                        color = suitColor,
                        fontSize = cornerFontSize,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = cornerFontSize
                    )
                    Text(
                        text = card.suit.symbol,
                        color = suitColor,
                        fontSize = (cornerFontSize.value * 0.85f).sp,
                        lineHeight = (cornerFontSize.value * 0.85f).sp
                    )
                }

                Text(
                    text = if (card.rank in setOf(Rank.JACK, Rank.QUEEN, Rank.KING)) {
                        "${card.rank.label}${card.suit.symbol}"
                    } else card.suit.symbol,
                    color = suitColor,
                    fontSize = centerFontSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )

                if (isWild) {
                    Surface(
                        color = RoyalGold,
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Wild Joker",
                            tint = TextOnGold,
                            modifier = Modifier.padding(2.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .graphicsLayer { rotationZ = 180f },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = card.rank.label,
                        color = suitColor,
                        fontSize = (cornerFontSize.value * 0.82f).sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = (cornerFontSize.value * 0.82f).sp
                    )
                }
            }
        } else {
            // Ornate maroon & gold card back
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CardIvory)
                    .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CardBackMaroon, Color(0xFF530B17))
                            )
                        )
                        .border(1.dp, CardBackGold.copy(alpha = 0.85f), RoundedCornerShape(5.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val path = Path().apply {
                            moveTo(cx, cy - size.height * 0.24f)
                            lineTo(cx + size.width * 0.26f, cy)
                            lineTo(cx, cy + size.height * 0.24f)
                            lineTo(cx - size.width * 0.26f, cy)
                            close()
                        }
                        drawPath(
                            path = path,
                            color = CardBackGold.copy(alpha = 0.7f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = CardBackGold.copy(alpha = 0.65f),
                            radius = size.width * 0.08f,
                            center = Offset(cx, cy)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PokerChipBadge(
    amount: Int,
    modifier: Modifier = Modifier,
    chipColor: Color = RoyalGold,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(color = chipColor, radius = radius, center = center)
        val innerR = radius * 0.72f
        for (i in 0 until 8) {
            val angle = i * (PI / 4.0)
            val start = Offset(
                center.x + (innerR * cos(angle)).toFloat(),
                center.y + (innerR * sin(angle)).toFloat()
            )
            val end = Offset(
                center.x + (radius * 0.96f * cos(angle)).toFloat(),
                center.y + (radius * 0.96f * sin(angle)).toFloat()
            )
            drawLine(
                color = Color.White.copy(alpha = 0.92f),
                start = start,
                end = end,
                strokeWidth = radius * 0.22f
            )
        }
        drawCircle(
            color = RoyalGoldDeep,
            radius = radius * 0.68f,
            center = center
        )
        drawCircle(
            color = RoyalGoldBright.copy(alpha = 0.9f),
            radius = radius * 0.56f,
            center = center
        )
    }
}

@Composable
fun HandRankingsDialog(onDismiss: () -> Unit) {
    val ranks = listOf(
        Triple("1. Trail (Trio)", "A♠ A♥ A♦", "Three cards of same rank"),
        Triple("2. Pure Sequence", "A♠ K♠ Q♠", "Consecutive, same suit (A-2-3 is 2nd high)"),
        Triple("3. Sequence (Run)", "A♠ K♥ Q♦", "Consecutive, mixed suits"),
        Triple("4. Color (Flush)", "K♥ 9♥ 4♥", "All three cards same suit"),
        Triple("5. Pair (Double)", "J♠ J♣ 7♦", "Two cards of same rank"),
        Triple("6. High Card", "A♦ 10♠ 5♣", "Highest card wins")
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FeltSurface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hand Rankings",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = RoyalGold
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close rankings",
                        tint = TextOnFeltMuted
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ranks.forEach { (title, cards, desc) ->
                    Surface(
                        color = FeltSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextOnFelt
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextOnFeltMuted
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = CardIvory,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = cards,
                                    color = CardBlack,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "BLIND pays half of Chaal. Muflis reverses rankings so lowest hand wins!",
                    style = MaterialTheme.typography.bodySmall,
                    color = RoyalGoldBright
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = TextOnGold),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Got It", fontWeight = FontWeight.Bold)
            }
        }
    )
}
