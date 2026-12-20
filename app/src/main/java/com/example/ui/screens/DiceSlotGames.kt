package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ActionAmber
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ActionSapphire
import com.example.ui.theme.ArcadeGoldDark
import com.example.ui.theme.ArcadeGoldMid
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.ArcadeMagentaGlow
import com.example.ui.theme.ArcadePurpleDeep
import com.example.ui.theme.ArcadePurpleMid
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.TextOnFeltMuted
import com.example.ui.theme.TextOnGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// =====================================================================
// 1. 7 UP 7 DOWN (Classic Indian Dice Game)
// =====================================================================
@Composable
fun SevenUpDownGameScreen(
    availableChips: Int,
    onBack: () -> Unit,
    onSettleResult: (netDelta: Int, title: String) -> Unit,
    onClaimRefill: () -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    var stake by remember { mutableIntStateOf(25) }
    var die1 by remember { mutableIntStateOf(3) }
    var die2 by remember { mutableIntStateOf(4) }
    var isRolling by remember { mutableStateOf(false) }
    var lastOutcome by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf("Predict the dice total: 7 Down (2X), Lucky 7 (5X), or 7 Up (2X)!") }

    fun roll(pick: String) {
        if (isRolling) return
        if (availableChips < stake) {
            onClaimRefill()
            return
        }
        isRolling = true
        lastOutcome = null
        statusText = "Rolling dice..."

        scope.launch {
            repeat(10) {
                die1 = Random.nextInt(1, 7)
                die2 = Random.nextInt(1, 7)
                delay(75L)
            }
            val total = die1 + die2
            val outcome = when {
                total < 7 -> "DOWN"
                total > 7 -> "UP"
                else -> "SEVEN"
            }
            lastOutcome = outcome
            if (pick == outcome) {
                val net = if (outcome == "SEVEN") stake * 4 else stake
                statusText = "Total $total! YOU WON +$net chips!"
                onSettleResult(net, "7 Up 7 Down Win • Total $total")
            } else {
                statusText = "Total $total ($outcome). -$stake chips."
                onSettleResult(-stake, "7 Up 7 Down • Total $total")
            }
            isRolling = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF065F46), ArcadePurpleDeep, Color(0xFF1A0335))))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ArcadeGameHeader(title = "7 Up 7 Down", chips = availableChips, onBack = onBack)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = statusText,
                    color = RoyalGoldBright,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DiceFaceView(value = die1)
                    DiceFaceView(value = die2)
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, ArcadeGoldTop)
                ) {
                    Text(
                        text = "TOTAL: ${die1 + die2}",
                        color = ArcadeGoldTop,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }

                ArcadeStakeRow(
                    stakes = listOf(10, 25, 50, 100),
                    selectedStake = stake,
                    enabled = !isRolling,
                    onSelect = { stake = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { roll("DOWN") },
                        enabled = !isRolling,
                        colors = ButtonDefaults.buttonColors(containerColor = ActionSapphire, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(54.dp).testTag("seven_down_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("2 - 6", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text("2X", fontSize = 10.sp)
                        }
                    }
                    Button(
                        onClick = { roll("SEVEN") },
                        enabled = !isRolling,
                        colors = ButtonDefaults.buttonColors(containerColor = ArcadeGoldMid, contentColor = TextOnGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(54.dp).testTag("seven_exact_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("LUCKY 7", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            Text("5X", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { roll("UP") },
                        enabled = !isRolling,
                        colors = ButtonDefaults.buttonColors(containerColor = ActionCrimson, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(54.dp).testTag("seven_up_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("8 - 12", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text("2X", fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiceFaceView(value: Int) {
    Canvas(
        modifier = Modifier
            .size(96.dp)
            .shadow(10.dp, RoundedCornerShape(18.dp))
    ) {
        drawRoundRect(
            color = Color(0xFFFFFCF5),
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
        )
        drawRoundRect(
            color = ArcadeGoldMid,
            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
        )
        val pipColor = if (value == 1 || value == 4) Color(0xFFC62828) else Color(0xFF1E293B)
        val r = size.minDimension * 0.095f
        val left = size.width * 0.27f
        val mid = size.width * 0.50f
        val right = size.width * 0.73f
        val top = size.height * 0.27f
        val center = size.height * 0.50f
        val bot = size.height * 0.73f

        val pips = when (value) {
            1 -> listOf(Offset(mid, center))
            2 -> listOf(Offset(left, top), Offset(right, bot))
            3 -> listOf(Offset(left, top), Offset(mid, center), Offset(right, bot))
            4 -> listOf(Offset(left, top), Offset(right, top), Offset(left, bot), Offset(right, bot))
            5 -> listOf(Offset(left, top), Offset(right, top), Offset(mid, center), Offset(left, bot), Offset(right, bot))
            else -> listOf(Offset(left, top), Offset(right, top), Offset(left, center), Offset(right, center), Offset(left, bot), Offset(right, bot))
        }
        pips.forEach { drawCircle(color = pipColor, radius = r, center = it) }
    }
}

// =====================================================================
// 2. LUCKY GEMS SLOT (Colorful 3-reel virtual-chips arcade slot)
// =====================================================================
private data class GemSymbol(val label: String, val glyph: String, val color: Color, val tripleMult: Int)

private val SlotGems = listOf(
    GemSymbol("Diamond", "◆", Color(0xFF38BDF8), 10),
    GemSymbol("Crown", "♛", ArcadeGoldTop, 15),
    GemSymbol("Lucky 7", "7", Color(0xFFF43F5E), 20),
    GemSymbol("Emerald", "♣", Color(0xFF22C55E), 6),
    GemSymbol("Star", "★", Color(0xFFF59E0B), 8),
    GemSymbol("Spade", "♠", Color(0xFFA78BFA), 5)
)

@Composable
fun LuckyGemsSlotScreen(
    availableChips: Int,
    onBack: () -> Unit,
    onSettleResult: (netDelta: Int, title: String) -> Unit,
    onClaimRefill: () -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    var stake by remember { mutableIntStateOf(20) }
    var reel1 by remember { mutableIntStateOf(0) }
    var reel2 by remember { mutableIntStateOf(2) }
    var reel3 by remember { mutableIntStateOf(1) }
    var isSpinning by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Match 2 gems (2X) or 3 gems (up to 20X)!") }

    fun spin() {
        if (isSpinning) return
        if (availableChips < stake) {
            onClaimRefill()
            return
        }
        isSpinning = true
        statusText = "Spinning Lucky Gems..."
        scope.launch {
            val stop1 = Random.nextInt(SlotGems.size)
            val stop2 = Random.nextInt(SlotGems.size)
            val stop3 = Random.nextInt(SlotGems.size)

            repeat(18) { step ->
                if (step < 8) reel1 = Random.nextInt(SlotGems.size) else reel1 = stop1
                if (step < 13) reel2 = Random.nextInt(SlotGems.size) else reel2 = stop2
                reel3 = Random.nextInt(SlotGems.size)
                delay(65L)
            }
            reel3 = stop3

            val mult = when {
                stop1 == stop2 && stop2 == stop3 -> SlotGems[stop1].tripleMult
                stop1 == stop2 || stop2 == stop3 || stop1 == stop3 -> 2
                else -> 0
            }
            if (mult > 0) {
                val net = stake * (mult - 1)
                val sym = SlotGems[if (stop1 == stop2 || stop1 == stop3) stop1 else stop2].label
                statusText = if (mult >= 5) "JACKPOT ${mult}X ($sym)! +$net chips!" else "PAIR MATCH 2X! +$net chips!"
                onSettleResult(net, "Lucky Gems ${mult}X • $sym")
            } else {
                statusText = "No match this spin. -$stake chips."
                onSettleResult(-stake, "Lucky Gems Spin")
            }
            isSpinning = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(ArcadeMagentaGlow.copy(alpha = 0.55f), ArcadePurpleMid, ArcadePurpleDeep),
                    radius = 1000f
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ArcadeGameHeader(title = "Lucky Gems", chips = availableChips, onBack = onBack)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 540.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = statusText,
                    color = RoyalGoldBright,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                // Ornate Golden 3-Reel Frame
                Surface(
                    color = Color(0xFF1A072E),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(3.dp, Brush.verticalGradient(listOf(ArcadeGoldTop, ArcadeGoldDark))),
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SlotReelWindow(gem = SlotGems[reel1], modifier = Modifier.weight(1f))
                        SlotReelWindow(gem = SlotGems[reel2], modifier = Modifier.weight(1f))
                        SlotReelWindow(gem = SlotGems[reel3], modifier = Modifier.weight(1f))
                    }
                }

                // Mini paytable chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SlotGems.take(4).forEach { g ->
                        Surface(
                            color = Color.Black.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, g.color.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "${g.glyph}${g.glyph}${g.glyph} ${g.tripleMult}X",
                                color = g.color,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                ArcadeStakeRow(
                    stakes = listOf(10, 20, 50, 100),
                    selectedStake = stake,
                    enabled = !isSpinning,
                    onSelect = { stake = it }
                )

                Button(
                    onClick = { spin() },
                    enabled = !isSpinning,
                    colors = ButtonDefaults.buttonColors(containerColor = ArcadeGoldMid, contentColor = TextOnGold),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("gems_spin_button")
                ) {
                    Text(
                        text = if (availableChips < stake) "CLAIM FREE CHIPS" else "SPIN GEMS • $stake CHIPS",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SlotReelWindow(gem: GemSymbol, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(120.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF311052), Color(0xFF150427), Color(0xFF311052)))
            )
            .border(1.5.dp, gem.color.copy(alpha = 0.85f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = gem.glyph,
                color = gem.color,
                fontSize = 46.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = gem.label,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
