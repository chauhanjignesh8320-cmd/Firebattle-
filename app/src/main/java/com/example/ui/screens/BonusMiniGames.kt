package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.PlayingCard
import com.example.game.TeenPattiEngine
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ArcadeCardCharcoal
import com.example.ui.theme.ArcadeCrimson
import com.example.ui.theme.ArcadeGoldDark
import com.example.ui.theme.ArcadeGoldMid
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.ArcadeMagentaGlow
import com.example.ui.theme.ArcadePurpleBright
import com.example.ui.theme.ArcadePurpleDeep
import com.example.ui.theme.ArcadePurpleMid
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.TextOnFelt
import com.example.ui.theme.TextOnFeltMuted
import com.example.ui.theme.TextOnGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
private fun ArcadeBackdrop(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                listOf(ArcadePurpleMid, ArcadePurpleDeep, Color(0xFF1A0335))
            )
        )
    ) {
        content()
    }
}

@Composable
private fun MiniGameTopBar(
    title: String,
    chips: Int,
    onBack: () -> Unit
) {
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(ArcadeGoldTop, ArcadeGoldMid))
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("minigame_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to lobby",
                    tint = TextOnGold
                )
            }
            Text(
                text = title,
                color = TextOnGold,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
        }
        Surface(
            color = Color(0xFF5A2E00),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, ArcadeGoldTop)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PokerChipBadge(amount = chips, size = 18.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = numFmt.format(chips),
                    color = ArcadeGoldTop,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// =====================================================================
// 1. SKY MULTIPLIER (Free virtual-chips flight timing mini-game)
// =====================================================================
@Composable
fun SkyFlightGameScreen(
    availableChips: Int,
    onBack: () -> Unit,
    onSettleResult: (netDelta: Int, title: String) -> Unit,
    onClaimRefill: () -> Unit
) {
    BackHandler { onBack() }

    val stakes = listOf(10, 25, 50, 100)
    var selectedStake by remember { mutableIntStateOf(25) }
    var isFlying by remember { mutableStateOf(false) }
    var hasCashedOut by remember { mutableStateOf(false) }
    var crashed by remember { mutableStateOf(false) }
    var multiplier by remember { mutableDoubleStateOf(1.0) }
    var crashPoint by remember { mutableDoubleStateOf(2.0) }
    var statusText by remember { mutableStateOf("Pick virtual chips & tap TAKE OFF!") }
    val recentHistory = remember { mutableStateListOf<Double>() }

    LaunchedEffect(isFlying) {
        if (isFlying) {
            val start = System.currentTimeMillis()
            while (isFlying) {
                val elapsedSec = (System.currentTimeMillis() - start) / 1000.0
                val current = (1.0 + elapsedSec * 0.24 + elapsedSec.pow(1.65) * 0.14)
                if (current >= crashPoint) {
                    multiplier = crashPoint
                    isFlying = false
                    crashed = true
                    recentHistory.add(0, crashPoint)
                    if (recentHistory.size > 6) recentHistory.removeAt(recentHistory.lastIndex)
                    if (!hasCashedOut) {
                        statusText = "Flew away at ${String.format(Locale.US, "%.2fx", crashPoint)}! (-$selectedStake)"
                        onSettleResult(-selectedStake, "Sky Flight • Flew Away ${String.format(Locale.US, "%.2fx", crashPoint)}")
                    }
                    break
                } else {
                    multiplier = current
                }
                delay(40L)
            }
        }
    }

    ArcadeBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            MiniGameTopBar(title = "Sky Multiplier", chips = availableChips, onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Recent multipliers strip
                if (recentHistory.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        recentHistory.forEach { m ->
                            Surface(
                                color = if (m >= 2.0) ActionEmerald.copy(alpha = 0.25f) else ArcadeCrimson.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (m >= 2.0) ActionEmerald else ArcadeCrimson)
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.2fx", m),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Flight Radar Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(ArcadeCardCharcoal)
                        .border(2.dp, ArcadeGoldMid, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val gridColor = Color.White.copy(alpha = 0.06f)
                        for (i in 1..4) {
                            val y = size.height * i / 5f
                            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1f)
                            val x = size.width * i / 5f
                            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1f)
                        }
                        val progress = ((multiplier - 1.0) / 5.0).toFloat().coerceIn(0f, 0.92f)
                        val endX = size.width * (0.08f + progress * 0.84f)
                        val endY = size.height * (0.88f - progress * 0.72f)
                        val path = Path().apply {
                            moveTo(0f, size.height * 0.9f)
                            quadraticTo(endX * 0.55f, size.height * 0.88f, endX, endY)
                        }
                        val fillPath = Path().apply {
                            addPath(path)
                            lineTo(endX, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(
                                    (if (crashed) Color(0xFF7F1D1D) else ArcadeCrimson).copy(alpha = 0.4f),
                                    Color.Transparent
                                )
                            )
                        )
                        drawPath(
                            path = path,
                            color = if (crashed) Color(0xFFF87171) else ArcadeCrimson,
                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        if (!crashed) {
                            drawCircle(color = ArcadeGoldTop, radius = 8.dp.toPx(), center = Offset(endX, endY))
                            drawCircle(color = ArcadeCrimson, radius = 4.dp.toPx(), center = Offset(endX, endY))
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format(Locale.US, "%.2fx", multiplier),
                            color = when {
                                crashed -> Color(0xFFFCA5A5)
                                hasCashedOut -> ActionEmerald
                                else -> Color.White
                            },
                            fontSize = 46.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = statusText,
                            color = if (hasCashedOut) RoyalGoldBright else TextOnFeltMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Stake chips row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stakes.forEach { st ->
                        val selected = st == selectedStake
                        Surface(
                            color = if (selected) ArcadeGoldMid else ArcadePurpleBright.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, if (selected) ArcadeGoldTop else Color.White.copy(alpha = 0.2f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !isFlying) { selectedStake = st }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$st",
                                    color = if (selected) TextOnGold else Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // Primary Action Button
                Button(
                    onClick = {
                        if (isFlying) {
                            // Cash out virtual chips!
                            val winTotal = (selectedStake * multiplier).roundToInt()
                            val net = (winTotal - selectedStake).coerceAtLeast(1)
                            hasCashedOut = true
                            isFlying = false
                            statusText = "Collected $winTotal chips at ${String.format(Locale.US, "%.2fx", multiplier)}!"
                            onSettleResult(net, "Sky Flight Win • ${String.format(Locale.US, "%.2fx", multiplier)}")
                        } else if (availableChips < selectedStake) {
                            onClaimRefill()
                        } else {
                            // Fair random crash multiplier between 1.15x and 6.0x (weighted realistic curve)
                            val r = Random.nextDouble()
                            crashPoint = when {
                                r < 0.08 -> 1.05 + Random.nextDouble() * 0.15
                                r < 0.55 -> 1.25 + Random.nextDouble() * 1.4
                                r < 0.85 -> 2.3 + Random.nextDouble() * 2.0
                                else -> 3.8 + Random.nextDouble() * 2.8
                            }
                            multiplier = 1.0
                            crashed = false
                            hasCashedOut = false
                            isFlying = true
                            statusText = "Flying! Tap COLLECT before it vanishes!"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFlying) ActionEmerald else ArcadeGoldMid,
                        contentColor = if (isFlying) Color.White else TextOnGold
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("sky_flight_action_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FlightTakeoff,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            isFlying -> "COLLECT ${(selectedStake * multiplier).roundToInt()} CHIPS"
                            availableChips < selectedStake -> "CLAIM FREE CHIPS"
                            else -> "TAKE OFF • $selectedStake CHIPS"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

// =====================================================================
// 2. HIGH-LOW CARD (Free virtual-chips card prediction mini-game)
// =====================================================================
@Composable
fun HighLowGameScreen(
    availableChips: Int,
    onBack: () -> Unit,
    onSettleResult: (netDelta: Int, title: String) -> Unit,
    onClaimRefill: () -> Unit
) {
    BackHandler { onBack() }

    val deckInit = remember { TeenPattiEngine.createShuffledDeck() }
    var currentCard by remember { mutableStateOf<PlayingCard>(deckInit[0]) }
    var nextCard by remember { mutableStateOf<PlayingCard?>(null) }
    var stake by remember { mutableIntStateOf(20) }
    var revealNext by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Will the next card be Higher or Lower?") }
    val scope = rememberCoroutineScope()

    fun guess(isHigher: Boolean) {
        if (revealNext) return
        if (availableChips < stake) {
            onClaimRefill()
            return
        }
        val drawn = TeenPattiEngine.createShuffledDeck().first { it.id != currentCard.id }
        nextCard = drawn
        revealNext = true
        val diff = drawn.rank.value - currentCard.rank.value
        when {
            diff == 0 -> {
                message = "Tie (${drawn.shortLabel})! Chips returned."
            }
            (isHigher && diff > 0) || (!isHigher && diff < 0) -> {
                message = "WIN! +$stake chips (${currentCard.shortLabel} → ${drawn.shortLabel})"
                onSettleResult(stake, "High-Low Win • ${currentCard.shortLabel}→${drawn.shortLabel}")
            }
            else -> {
                message = "Missed! -$stake chips (${currentCard.shortLabel} → ${drawn.shortLabel})"
                onSettleResult(-stake, "High-Low Round • ${currentCard.shortLabel}→${drawn.shortLabel}")
            }
        }
        scope.launch {
            delay(1150L)
            currentCard = drawn
            nextCard = null
            revealNext = false
        }
    }

    ArcadeBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            MiniGameTopBar(title = "High-Low Cards", chips = availableChips, onBack = onBack)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = message,
                    color = RoyalGoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayingCardView(card = currentCard, faceUp = true, width = 96.dp, height = 138.dp)
                    PlayingCardView(card = nextCard, faceUp = revealNext, width = 96.dp, height = 138.dp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 20, 50, 100).forEach { st ->
                        val selected = stake == st
                        Surface(
                            color = if (selected) ArcadeGoldMid else ArcadePurpleBright.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { stake = st }
                        ) {
                            Text(
                                text = "$st",
                                color = if (selected) TextOnGold else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { guess(false) },
                        enabled = !revealNext,
                        colors = ButtonDefaults.buttonColors(containerColor = ArcadeCrimson, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("hilow_lower_button")
                    ) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("LOWER", fontWeight = FontWeight.ExtraBold)
                    }
                    Button(
                        onClick = { guess(true) },
                        enabled = !revealNext,
                        colors = ButtonDefaults.buttonColors(containerColor = ActionEmerald, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("hilow_higher_button")
                    ) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("HIGHER", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// =====================================================================
// 3. ROYAL SPIN WHEEL (Free virtual-chips prize wheel)
// =====================================================================
@Composable
fun RoyalSpinGameScreen(
    availableChips: Int,
    onBack: () -> Unit,
    onSettleResult: (netDelta: Int, title: String) -> Unit,
    onClaimRefill: () -> Unit
) {
    BackHandler { onBack() }

    val segments = remember { listOf(5, 25, 10, 50, 0, 100, 15, 40) }
    val segColors = remember {
        listOf(
            Color(0xFF7B1FA2), Color(0xFFF5A623), Color(0xFF1D4ED8), Color(0xFFE11D48),
            Color(0xFF334155), Color(0xFF16A34A), Color(0xFFB45309), Color(0xFF9333EA)
        )
    }
    val spinCost = 20
    val angle = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("Spin for $spinCost virtual chips • Win up to 100!") }
    val scope = rememberCoroutineScope()

    ArcadeBackdrop(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            MiniGameTopBar(title = "Fortune Spin", chips = availableChips, onBack = onBack)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 480.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text = resultText,
                    color = RoyalGoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier.size(250.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sweep = 360f / segments.size
                        rotate(degrees = angle.value) {
                            segments.forEachIndexed { idx, _ ->
                                drawArc(
                                    color = segColors[idx],
                                    startAngle = idx * sweep - 90f,
                                    sweepAngle = sweep,
                                    useCenter = true,
                                    topLeft = Offset(10f, 10f),
                                    size = Size(size.width - 20f, size.height - 20f)
                                )
                            }
                            drawCircle(
                                color = ArcadeGoldTop,
                                radius = size.minDimension / 2f - 10f,
                                style = Stroke(width = 8.dp.toPx())
                            )
                            drawCircle(color = ArcadeGoldMid, radius = 26.dp.toPx())
                        }
                        // Top pointer triangle
                        val tri = Path().apply {
                            moveTo(size.width / 2f, 34f)
                            lineTo(size.width / 2f - 18f, 0f)
                            lineTo(size.width / 2f + 18f, 0f)
                            close()
                        }
                        drawPath(tri, Color.White)
                    }
                    // Center star icon
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = null,
                        tint = TextOnGold,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Legend row of prizes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("0", "5", "10", "15", "25", "40", "50", "100").forEachIndexed { idx, label ->
                        Surface(color = segColors[idx], shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = label,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (isSpinning) return@Button
                        if (availableChips < spinCost) {
                            onClaimRefill()
                            return@Button
                        }
                        isSpinning = true
                        val winningIdx = Random.nextInt(segments.size)
                        val prize = segments[winningIdx]
                        val sweep = 360f / segments.size
                        val target = angle.value + 360f * 5f + (360f - (winningIdx * sweep + sweep / 2f)) - (angle.value % 360f)
                        scope.launch {
                            angle.animateTo(
                                targetValue = target,
                                animationSpec = tween(durationMillis = 2600, easing = FastOutSlowInEasing)
                            )
                            val net = prize - spinCost
                            resultText = when {
                                net > 0 -> "Won $prize chips! (Net +$net)"
                                net == 0 -> "Won $prize chips (Break even)"
                                else -> "Landed on $prize chips (Net $net)"
                            }
                            if (net != 0) {
                                onSettleResult(net, "Fortune Spin • Won $prize Chips")
                            }
                            isSpinning = false
                        }
                    },
                    enabled = !isSpinning,
                    colors = ButtonDefaults.buttonColors(containerColor = ArcadeGoldMid, contentColor = TextOnGold),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("royal_spin_button")
                ) {
                    Text(
                        text = if (availableChips < spinCost) "CLAIM FREE CHIPS" else "SPIN WHEEL • $spinCost CHIPS",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
