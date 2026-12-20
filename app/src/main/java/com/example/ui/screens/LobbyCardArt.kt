package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArcadeCrimson
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.CardBlack
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CardRed
import com.example.ui.theme.TextOnGold

@Composable
internal fun AndarBaharCardArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.horizontalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF311052), Color(0xFF881337)))
        ),
        contentAlignment = Alignment.Center
    ) {
        // Soft split glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFF3B82F6).copy(alpha = 0.35f),
                radius = size.minDimension * 0.6f,
                center = Offset(size.width * 0.2f, size.height * 0.35f)
            )
            drawCircle(
                color = Color(0xFFF43F5E).copy(alpha = 0.35f),
                radius = size.minDimension * 0.6f,
                center = Offset(size.width * 0.8f, size.height * 0.35f)
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy((-6).dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.offset(y = (-8).dp)
        ) {
            MiniCardFace("K", "♠", CardBlack, -12f, "A")
            MiniCardFace("7", "♦", CardRed, 0f, "J", isGold = true)
            MiniCardFace("Q", "♥", CardRed, 12f, "B")
        }
    }
}

@Composable
private fun MiniCardFace(
    rank: String,
    suit: String,
    suitColor: Color,
    angle: Float,
    tag: String,
    isGold: Boolean = false
) {
    Box(
        modifier = Modifier
            .size(width = if (isGold) 50.dp else 42.dp, height = if (isGold) 68.dp else 58.dp)
            .rotate(angle)
            .clip(RoundedCornerShape(8.dp))
            .background(CardIvory)
            .border(
                width = if (isGold) 2.5.dp else 1.2.dp,
                color = if (isGold) ArcadeGoldTop else Color.White.copy(alpha = 0.8f),
                shape = RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(rank, color = suitColor, fontWeight = FontWeight.ExtraBold, fontSize = if (isGold) 18.sp else 14.sp, lineHeight = 16.sp)
            Text(suit, color = suitColor, fontSize = if (isGold) 18.sp else 14.sp, lineHeight = 16.sp)
        }
        Surface(
            color = when (tag) {
                "A" -> Color(0xFF2563EB)
                "B" -> ArcadeCrimson
                else -> ArcadeGoldTop
            },
            shape = CircleShape,
            modifier = Modifier.align(Alignment.TopEnd).padding(2.dp).size(14.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    tag,
                    color = if (tag == "J") TextOnGold else Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
internal fun SevenUpDownCardArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.radialGradient(listOf(Color(0xFF047857), Color(0xFF064E3B), Color(0xFF022C22)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.offset(y = (-8).dp)
        ) {
            MiniDieArt(value = 3, angle = -10f)
            Surface(
                color = ArcadeGoldTop,
                shape = CircleShape,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("7", color = TextOnGold, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            MiniDieArt(value = 4, angle = 10f)
        }
    }
}

@Composable
private fun MiniDieArt(value: Int, angle: Float) {
    Canvas(
        modifier = Modifier
            .size(46.dp)
            .rotate(angle)
    ) {
        drawRoundRect(CardIvory, cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()))
        drawRoundRect(ArcadeGoldTop, cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()), style = Stroke(2.dp.toPx()))
        val r = size.minDimension * 0.1f
        val l = size.width * 0.27f
        val m = size.width * 0.5f
        val rt = size.width * 0.73f
        val t = size.height * 0.27f
        val c = size.height * 0.5f
        val b = size.height * 0.73f
        val color = if (value == 4) Color(0xFFC62828) else Color(0xFF1E293B)
        val pts = if (value == 3) listOf(Offset(l, t), Offset(m, c), Offset(rt, b))
        else listOf(Offset(l, t), Offset(rt, t), Offset(l, b), Offset(rt, b))
        pts.forEach { drawCircle(color, r, it) }
    }
}

@Composable
internal fun FortuneWheelCardArt(modifier: Modifier = Modifier) {
    val segColors = listOf(
        Color(0xFF7B1FA2), Color(0xFFF5A623), Color(0xFF1D4ED8), Color(0xFFE11D48),
        Color(0xFF16A34A), Color(0xFFF59E0B), Color(0xFF9333EA), Color(0xFF0EA5E9)
    )
    Box(
        modifier = modifier.background(
            Brush.radialGradient(listOf(Color(0xFF581C87), Color(0xFF2E1065), Color(0xFF1A072E)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(98.dp).offset(y = (-6).dp)) {
            val sweep = 360f / segColors.size
            segColors.forEachIndexed { idx, col ->
                drawArc(
                    color = col,
                    startAngle = idx * sweep - 90f,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = Offset(6f, 6f),
                    size = Size(size.width - 12f, size.height - 12f)
                )
            }
            drawCircle(ArcadeGoldTop, radius = size.minDimension / 2f - 6f, style = Stroke(5.dp.toPx()))
            drawCircle(ArcadeGoldTop, radius = 14.dp.toPx())
            val pointer = Path().apply {
                moveTo(size.width / 2f, 20f)
                lineTo(size.width / 2f - 10f, 0f)
                lineTo(size.width / 2f + 10f, 0f)
                close()
            }
            drawPath(pointer, Color.White)
        }
        Icon(
            imageVector = Icons.Default.Casino,
            contentDescription = null,
            tint = TextOnGold,
            modifier = Modifier.offset(y = (-6).dp).size(16.dp)
        )
    }
}

@Composable
internal fun HighLowCardArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(Color(0xFF9A3412), Color(0xFF431407)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.offset(y = (-8).dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp, 62.dp)
                    .rotate(-8f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CardIvory)
                    .border(1.5.dp, ArcadeGoldTop, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("A", color = CardBlack, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, lineHeight = 16.sp)
                    Text("♠", color = CardBlack, fontSize = 16.sp, lineHeight = 16.sp)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(color = Color(0xFF16A34A), shape = CircleShape, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = Color.White, modifier = Modifier.padding(5.dp))
                }
                Surface(color = ArcadeCrimson, shape = CircleShape, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = Color.White, modifier = Modifier.padding(5.dp))
                }
            }
            Box(
                modifier = Modifier
                    .size(44.dp, 62.dp)
                    .rotate(8f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CardIvory)
                    .border(1.5.dp, Color.White, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("2", color = CardRed, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, lineHeight = 16.sp)
                    Text("♥", color = CardRed, fontSize = 16.sp, lineHeight = 16.sp)
                }
            }
        }
    }
}
