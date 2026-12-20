package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.PlayingCard
import com.example.game.TeenPattiEngine
import com.example.ui.theme.ActionAmber
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ActionSapphire
import com.example.ui.theme.ArcadeGoldMid
import com.example.ui.theme.ArcadeGoldTop
import com.example.ui.theme.ArcadePurpleBright
import com.example.ui.theme.ArcadePurpleDeep
import com.example.ui.theme.ArcadePurpleMid
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.TextOnFeltMuted
import com.example.ui.theme.TextOnGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun ArcadeGameHeader(
    title: String,
    chips: Int,
    onBack: () -> Unit
) {
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(ArcadeGoldTop, ArcadeGoldMid)))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_button")) {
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

@Composable
internal fun ArcadeStakeRow(
    stakes: List<Int>,
    selectedStake: Int,
    enabled: Boolean,
    onSelect: (Int) -> Unit
) {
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
                    .clickable(enabled = enabled) { onSelect(st) }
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
}

// =====================================================================
// 1. ANDAR BAHAR (Iconic Indian card matching game)
// =====================================================================
@Composable
fun AndarBaharGameScreen(
    availableChips: Int,
    onBack: () -> Unit,
    onSettleResult: (netDelta: Int, title: String) -> Unit,
    onClaimRefill: () -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    var stake by remember { mutableIntStateOf(25) }
    var isDealing by remember { mutableStateOf(false) }
    var jokerCard by remember { mutableStateOf<PlayingCard?>(null) }
    val andarCards = remember { mutableStateListOf<PlayingCard>() }
    val baharCards = remember { mutableStateListOf<PlayingCard>() }
    var winningSide by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf("Pick ANDAR or BAHAR to match the Joker card!") }

    fun play(choice: String) {
        if (isDealing) return
        if (availableChips < stake) {
            onClaimRefill()
            return
        }
        isDealing = true
        winningSide = null
        andarCards.clear()
        baharCards.clear()

        val deck = TeenPattiEngine.createShuffledDeck()
        val joker = deck[0]
        jokerCard = joker
        statusText = "Joker is ${joker.shortLabel}! Dealing cards..."

        scope.launch {
            delay(450L)
            var matchedSide = ""
            var dealToAndar = true
            var idx = 1
            while (idx < deck.size) {
                val drawn = deck[idx]
                if (dealToAndar) andarCards.add(drawn) else baharCards.add(drawn)
                if (drawn.rank == joker.rank) {
                    matchedSide = if (dealToAndar) "ANDAR" else "BAHAR"
                    break
                }
                dealToAndar = !dealToAndar
                idx++
                delay(240L)
            }
            winningSide = matchedSide
            val won = matchedSide == choice
            if (won) {
                statusText = "$matchedSide MATCHED ${joker.rank.label}! You WON +$stake chips!"
                onSettleResult(stake, "Andar Bahar Win • $matchedSide (${joker.rank.label})")
            } else {
                statusText = "$matchedSide matched ${joker.rank.label}. -$stake chips."
                onSettleResult(-stake, "Andar Bahar • $matchedSide won")
            }
            isDealing = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ArcadePurpleMid, ArcadePurpleDeep, Color(0xFF1A0335))))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ArcadeGameHeader(title = "Andar Bahar", chips = availableChips, onBack = onBack)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Joker Spotlight
                Surface(
                    color = Color.Black.copy(alpha = 0.38f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, ArcadeGoldTop),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("JOKER CARD", color = ArcadeGoldTop, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = statusText,
                                color = if (winningSide != null) RoyalGoldBright else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        PlayingCardView(
                            card = jokerCard,
                            faceUp = jokerCard != null,
                            isWild = true,
                            width = 58.dp,
                            height = 82.dp
                        )
                    }
                }

                // ANDAR Lane
                CardLaneBox(
                    label = "ANDAR",
                    cards = andarCards,
                    highlightColor = ActionSapphire,
                    isWinner = winningSide == "ANDAR",
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )

                // BAHAR Lane
                CardLaneBox(
                    label = "BAHAR",
                    cards = baharCards,
                    highlightColor = ActionCrimson,
                    isWinner = winningSide == "BAHAR",
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )

                ArcadeStakeRow(
                    stakes = listOf(10, 25, 50, 100),
                    selectedStake = stake,
                    enabled = !isDealing,
                    onSelect = { stake = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { play("ANDAR") },
                        enabled = !isDealing,
                        colors = ButtonDefaults.buttonColors(containerColor = ActionSapphire, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("andar_button")
                    ) {
                        Text("ANDAR • $stake", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                    Button(
                        onClick = { play("BAHAR") },
                        enabled = !isDealing,
                        colors = ButtonDefaults.buttonColors(containerColor = ActionCrimson, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("bahar_button")
                    ) {
                        Text("BAHAR • $stake", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun CardLaneBox(
    label: String,
    cards: List<PlayingCard>,
    highlightColor: Color,
    isWinner: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = highlightColor.copy(alpha = if (isWinner) 0.34f else 0.16f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (isWinner) 2.5.dp else 1.dp, if (isWinner) ArcadeGoldTop else highlightColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(label, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Text(
                    text = if (isWinner) "MATCHED!" else "${cards.size} cards",
                    color = if (isWinner) ArcadeGoldTop else TextOnFeltMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy((-14).dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize()
            ) {
                items(cards, key = { it.id }) { card ->
                    PlayingCardView(card = card, faceUp = true, width = 50.dp, height = 72.dp)
                }
            }
        }
    }
}

// =====================================================================
// 2. DRAGON VS TIGER (Fast 1-card showdown, Ace high)
// =====================================================================
@Composable
fun DragonTigerGameScreen(
    availableChips: Int,
    onBack: () -> Unit,
    onSettleResult: (netDelta: Int, title: String) -> Unit,
    onClaimRefill: () -> Unit
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    var stake by remember { mutableIntStateOf(25) }
    var isRevealing by remember { mutableStateOf(false) }
    var dragonCard by remember { mutableStateOf<PlayingCard?>(null) }
    var tigerCard by remember { mutableStateOf<PlayingCard?>(null) }
    var winnerLabel by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf("Pick DRAGON, TIGER, or TIE (8X)! Ace is highest.") }

    fun play(pick: String) {
        if (isRevealing) return
        if (availableChips < stake) {
            onClaimRefill()
            return
        }
        isRevealing = true
        winnerLabel = null
        dragonCard = null
        tigerCard = null
        statusText = "Dealing Dragon & Tiger..."

        val deck = TeenPattiEngine.createShuffledDeck()
        val d = deck[0]
        val t = deck[1]

        scope.launch {
            delay(300L)
            dragonCard = d
            delay(350L)
            tigerCard = t

            val outcome = when {
                d.rank.value > t.rank.value -> "DRAGON"
                t.rank.value > d.rank.value -> "TIGER"
                else -> "TIE"
            }
            winnerLabel = outcome
            if (pick == outcome) {
                val net = if (outcome == "TIE") stake * 7 else stake
                statusText = "$outcome WINS! (${d.shortLabel} vs ${t.shortLabel})  +$net chips!"
                onSettleResult(net, "Dragon Tiger Win • $outcome")
            } else {
                statusText = "$outcome won (${d.shortLabel} vs ${t.shortLabel}). -$stake chips."
                onSettleResult(-stake, "Dragon Tiger • $outcome won")
            }
            isRevealing = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF450A0A), ArcadePurpleDeep, Color(0xFF1A0335))))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ArcadeGameHeader(title = "Dragon vs Tiger", chips = availableChips, onBack = onBack)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DuelSideCard(
                        title = "DRAGON",
                        card = dragonCard,
                        color = ActionCrimson,
                        isWinner = winnerLabel == "DRAGON"
                    )
                    Text("VS", color = ArcadeGoldTop, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    DuelSideCard(
                        title = "TIGER",
                        card = tigerCard,
                        color = ActionAmber,
                        isWinner = winnerLabel == "TIGER"
                    )
                }

                ArcadeStakeRow(
                    stakes = listOf(10, 25, 50, 100),
                    selectedStake = stake,
                    enabled = !isRevealing,
                    onSelect = { stake = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { play("DRAGON") },
                        enabled = !isRevealing,
                        colors = ButtonDefaults.buttonColors(containerColor = ActionCrimson, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("dt_dragon_button")
                    ) {
                        Text("DRAGON", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                    Button(
                        onClick = { play("TIE") },
                        enabled = !isRevealing,
                        colors = ButtonDefaults.buttonColors(containerColor = ActionEmerald, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(52.dp).testTag("dt_tie_button")
                    ) {
                        Text("TIE 8X", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { play("TIGER") },
                        enabled = !isRevealing,
                        colors = ButtonDefaults.buttonColors(containerColor = ActionAmber, contentColor = TextOnGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("dt_tiger_button")
                    ) {
                        Text("TIGER", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DuelSideCard(
    title: String,
    card: PlayingCard?,
    color: Color,
    isWinner: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(color.copy(alpha = if (isWinner) 0.35f else 0.16f))
            .border(if (isWinner) 2.5.dp else 1.5.dp, if (isWinner) ArcadeGoldTop else color, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Text(
            text = if (isWinner) "★ $title" else title,
            color = if (isWinner) ArcadeGoldTop else Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
        )
        PlayingCardView(card = card, faceUp = card != null, width = 82.dp, height = 118.dp)
    }
}
