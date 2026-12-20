package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameMode
import com.example.game.PlayerSeat
import com.example.game.TablePhase
import com.example.game.TeenPattiEngine
import com.example.game.TeenPattiUiState
import com.example.ui.theme.ActionAmber
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionCrimsonDark
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.ActionSapphire
import com.example.ui.theme.FeltDeepNight
import com.example.ui.theme.FeltEmerald
import com.example.ui.theme.FeltEmeraldDark
import com.example.ui.theme.FeltEmeraldLight
import com.example.ui.theme.FeltSurface
import com.example.ui.theme.MahoganyDark
import com.example.ui.theme.MahoganyRail
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldDeep
import com.example.ui.theme.RoyalGoldSoft
import com.example.ui.theme.TextOnFelt
import com.example.ui.theme.TextOnFeltMuted
import com.example.ui.theme.TextOnGold
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TeenPattiTableScreen(
    tableState: TeenPattiUiState,
    availableChips: Int,
    onExit: () -> Unit,
    onPack: () -> Unit,
    onSeeCards: () -> Unit,
    onToggleRaise: (Boolean) -> Unit,
    onCallOrRaise: () -> Unit,
    onSideShow: () -> Unit,
    onShow: () -> Unit,
    onNextHand: () -> Unit,
    onClaimRefill: () -> Unit
) {
    BackHandler { onExit() }

    var showRankings by remember { mutableStateOf(false) }
    val numFmt = remember { NumberFormat.getIntegerInstance(Locale.US) }

    val human = tableState.humanSeat
    val botLeft = tableState.seats.getOrNull(1)
    val botTop = tableState.seats.getOrNull(2)
    val botRight = tableState.seats.getOrNull(3)
    val isShowdown = tableState.phase == TablePhase.SHOWDOWN_REVEAL
    val effectiveChips = if (human != null && !isShowdown && !human.isPacked) {
        (availableChips - human.totalContributed).coerceAtLeast(0)
    } else availableChips

    RoyalFeltBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Back, Mode/Stake badge, Chip Balance, Rules
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("table_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to lobby",
                        tint = RoyalGoldBright
                    )
                }

                Surface(
                    color = FeltDeepNight.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "${tableState.mode.title} • Boot ${tableState.tier.boot} • R${tableState.roundNumber}",
                        color = RoyalGoldBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = FeltDeepNight.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, RoyalGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PokerChipBadge(amount = effectiveChips, size = 16.dp)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = numFmt.format(effectiveChips),
                                color = RoyalGoldBright,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    IconButton(onClick = { showRankings = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "Hand rankings",
                            tint = RoyalGoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Central Oval Mahogany & Emerald Felt Table
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                // Mahogany rail + gold inner rim + felt surface
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 20.dp)
                        .shadow(16.dp, RoundedCornerShape(140.dp))
                        .clip(RoundedCornerShape(140.dp))
                        .background(
                            Brush.verticalGradient(listOf(MahoganyRail, MahoganyDark))
                        )
                        .border(2.5.dp, RoyalGold.copy(alpha = 0.7f), RoundedCornerShape(140.dp))
                        .padding(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(130.dp))
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(FeltEmeraldLight, FeltEmerald, FeltEmeraldDark)
                                )
                            )
                            .border(1.dp, RoyalGold.copy(alpha = 0.35f), RoundedCornerShape(130.dp))
                    ) {
                        // Subtle table branding watermark
                        Text(
                            text = if (tableState.mode == GameMode.MUFLIS) "MUFLIS • LOWEST WINS" else "ROYAL TEEN PATTI",
                            color = Color.White.copy(alpha = 0.14f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(y = (-54).dp)
                        )
                    }
                }

                // Top Opponent Seat (Priya)
                botTop?.let { seat ->
                    BotSeatWidget(
                        seat = seat,
                        isTurn = tableState.activeTurnIndex == seat.index && !isShowdown && tableState.phase != TablePhase.DEALING,
                        isDealer = tableState.dealerIndex == seat.index,
                        isWinner = isShowdown && tableState.winnerIndex == seat.index,
                        revealCards = isShowdown && !seat.isPacked,
                        tableState = tableState,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }

                // Left Opponent Seat (Rohan)
                botLeft?.let { seat ->
                    BotSeatWidget(
                        seat = seat,
                        isTurn = tableState.activeTurnIndex == seat.index && !isShowdown && tableState.phase != TablePhase.DEALING,
                        isDealer = tableState.dealerIndex == seat.index,
                        isWinner = isShowdown && tableState.winnerIndex == seat.index,
                        revealCards = isShowdown && !seat.isPacked,
                        tableState = tableState,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset(y = (-14).dp)
                    )
                }

                // Right Opponent Seat (Vikram)
                botRight?.let { seat ->
                    BotSeatWidget(
                        seat = seat,
                        isTurn = tableState.activeTurnIndex == seat.index && !isShowdown && tableState.phase != TablePhase.DEALING,
                        isDealer = tableState.dealerIndex == seat.index,
                        isWinner = isShowdown && tableState.winnerIndex == seat.index,
                        revealCards = isShowdown && !seat.isPacked,
                        tableState = tableState,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .offset(y = (-14).dp)
                    )
                }

                // Center POT + Joker Wild Card Slot + Live Status
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = 4.dp)
                ) {
                    Surface(
                        color = FeltDeepNight.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.5.dp, RoyalGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PokerChipBadge(amount = tableState.pot, size = 22.dp)
                            Spacer(modifier = Modifier.width(7.dp))
                            Column {
                                Text(
                                    text = "POT",
                                    color = TextOnFeltMuted,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = numFmt.format(tableState.pot),
                                    color = RoyalGoldBright,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    // Show Joker wild card when in JOKER mode
                    tableState.jokerCard?.let { joker ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(FeltDeepNight.copy(alpha = 0.72f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "JOKER:",
                                color = RoyalGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${joker.rank.label}${joker.suit.symbol}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Compact status line
                    Surface(
                        color = Color.Black.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = tableState.statusMessage,
                            color = if (isShowdown && tableState.winnerIndex == 0) RoyalGoldBright else TextOnFelt,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Showdown Victory Banner
                androidx.compose.animation.AnimatedVisibility(
                    visible = isShowdown,
                    enter = fadeIn() + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-68).dp)
                ) {
                    val humanWon = tableState.winnerIndex == 0
                    val winnerName = tableState.seats.getOrNull(tableState.winnerIndex ?: -1)?.name ?: "Winner"
                    Surface(
                        color = if (humanWon) RoyalGold else FeltDeepNight,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(2.dp, if (humanWon) Color.White else RoyalGold),
                        shadowElevation = 10.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = if (humanWon) TextOnGold else RoyalGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = if (humanWon) "YOU WON +${tableState.potWon}" else "$winnerName WON ${tableState.potWon}",
                                    color = if (humanWon) TextOnGold else RoyalGoldBright,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = tableState.winningHandText,
                                    color = if (humanWon) TextOnGold.copy(alpha = 0.85f) else TextOnFelt,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Player Hand Area (bottom of table)
                human?.let { h ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 2.dp)
                    ) {
                        // Cards + overlay SEE button when blind
                        Box(contentAlignment = Alignment.Center) {
                            val showFace = h.isSeen || isShowdown
                            Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
                                h.cards.forEachIndexed { idx, card ->
                                    val angle = when (idx) {
                                        0 -> -8f
                                        2 -> 8f
                                        else -> 0f
                                    }
                                    val yOff = if (idx == 1) (-6).dp else 0.dp
                                    val isWild = showFace && TeenPattiEngine.isWildCard(
                                        card, tableState.mode, tableState.jokerCard?.rank
                                    )
                                    PlayingCardView(
                                        card = card,
                                        faceUp = showFace,
                                        isWild = isWild,
                                        width = 66.dp,
                                        height = 94.dp,
                                        modifier = Modifier
                                            .offset(y = yOff)
                                            .rotate(angle)
                                    )
                                }
                            }

                            if (!h.isSeen && !h.isPacked && !isShowdown && tableState.phase == TablePhase.PLAYER_TURN) {
                                Surface(
                                    color = FeltDeepNight.copy(alpha = 0.92f),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.5.dp, RoyalGold),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onSeeCards() }
                                        .testTag("table_see_cards_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Visibility,
                                            contentDescription = "See your cards",
                                            tint = RoyalGoldBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "SEE",
                                            color = RoyalGoldBright,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Player tag & evaluated hand badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = if (tableState.isHumanTurn) RoyalGold else FeltDeepNight.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isShowdown && tableState.winnerIndex == 0) Color.White else RoyalGold
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (tableState.dealerIndex == 0) {
                                        DealerBadge()
                                        Spacer(modifier = Modifier.width(5.dp))
                                    }
                                    Text(
                                        text = "${h.name} • ${if (h.isPacked) "PACKED" else if (h.isSeen) "SEEN" else "BLIND"}",
                                        color = if (tableState.isHumanTurn) TextOnGold else TextOnFelt,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            if ((h.isSeen || isShowdown) && h.evaluatedHand != null) {
                                Surface(
                                    color = RoyalGoldSoft,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = h.evaluatedHand.description,
                                        color = RoyalGoldBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar
            Surface(
                color = FeltDeepNight.copy(alpha = 0.92f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isShowdown) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onExit,
                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("table_exit_button")
                        ) {
                            Text("Lobby", color = TextOnFelt, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (availableChips >= tableState.tier.boot) onNextHand() else onClaimRefill()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalGold,
                                contentColor = TextOnGold
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("table_next_hand_button")
                        ) {
                            Text(
                                text = if (availableChips >= tableState.tier.boot) {
                                    "DEAL NEXT HAND • BOOT ${tableState.tier.boot}"
                                } else {
                                    "CLAIM +500 FREE CHIPS"
                                },
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    val isTurn = tableState.isHumanTurn
                    val isSeen = human?.isSeen == true
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // PACK
                        Button(
                            onClick = onPack,
                            enabled = isTurn,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ActionCrimson,
                                contentColor = Color.White,
                                disabledContainerColor = ActionCrimsonDark.copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("table_pack_button")
                        ) {
                            Text("PACK", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }

                        // Stake - / + toggle (2X Raise)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(FeltSurface)
                                .border(1.dp, RoyalGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        ) {
                            IconButton(
                                onClick = { onToggleRaise(false) },
                                enabled = isTurn && tableState.raiseSelected
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Normal stake",
                                    tint = if (isTurn && tableState.raiseSelected) RoyalGoldBright else TextOnFeltMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "${tableState.humanCallAmount}",
                                color = if (tableState.raiseSelected) RoyalGoldBright else TextOnFelt,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                            IconButton(
                                onClick = { onToggleRaise(true) },
                                enabled = isTurn && !tableState.raiseSelected && tableState.canHumanRaise
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Raise 2X stake",
                                    tint = if (isTurn && !tableState.raiseSelected && tableState.canHumanRaise) RoyalGoldBright else TextOnFeltMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // BLIND / CHAAL / RAISE
                        Button(
                            onClick = onCallOrRaise,
                            enabled = isTurn,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (tableState.raiseSelected) ActionAmber else ActionEmerald,
                                contentColor = Color.White,
                                disabledContainerColor = FeltSurface
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("table_call_button")
                        ) {
                            Text(
                                text = when {
                                    tableState.raiseSelected -> "2X RAISE"
                                    isSeen -> "CHAAL"
                                    else -> "BLIND"
                                },
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }

                        // SHOW (2 left) or SIDE SHOW (seen & 3+ left)
                        val showEnabled = tableState.canHumanShow
                        val sideShowEnabled = tableState.canHumanSideShow
                        Button(
                            onClick = { if (showEnabled) onShow() else onSideShow() },
                            enabled = showEnabled || sideShowEnabled,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (showEnabled) RoyalGold else ActionSapphire,
                                contentColor = if (showEnabled) TextOnGold else Color.White,
                                disabledContainerColor = FeltSurface
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("table_show_button")
                        ) {
                            Text(
                                text = if (showEnabled) "SHOW" else "S.SHOW",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRankings) {
        HandRankingsDialog(onDismiss = { showRankings = false })
    }
}

@Composable
private fun BotSeatWidget(
    seat: PlayerSeat,
    isTurn: Boolean,
    isDealer: Boolean,
    isWinner: Boolean,
    revealCards: Boolean,
    tableState: TeenPattiUiState,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier.width(96.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isWinner -> RoyalGold
                            seat.isPacked -> Color(0xFF334155)
                            else -> FeltDeepNight
                        }
                    )
                    .border(
                        width = if (isTurn || isWinner) 2.5.dp else 1.5.dp,
                        color = when {
                            isWinner -> Color.White
                            isTurn -> RoyalGoldBright
                            seat.isPacked -> Color(0xFF64748B)
                            else -> RoyalGold.copy(alpha = 0.6f)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = seat.avatarInitials,
                    color = if (isWinner) TextOnGold else if (seat.isPacked) TextOnFeltMuted else RoyalGoldBright,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
            if (isDealer) {
                DealerBadge(modifier = Modifier.offset(x = 4.dp, y = (-2).dp))
            }
        }

        // Compact card fan
        if (seat.cards.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy((-16).dp)) {
                seat.cards.forEachIndexed { idx, card ->
                    val isWild = revealCards && TeenPattiEngine.isWildCard(
                        card, tableState.mode, tableState.jokerCard?.rank
                    )
                    PlayingCardView(
                        card = card,
                        faceUp = revealCards,
                        isWild = isWild,
                        width = 32.dp,
                        height = 46.dp,
                        modifier = Modifier.rotate(
                            when (idx) {
                                0 -> -8f
                                2 -> 8f
                                else -> 0f
                            }
                        )
                    )
                }
            }
        }

        // Name + status pill
        Surface(
            color = FeltDeepNight.copy(alpha = 0.88f),
            shape = RoundedCornerShape(8.dp),
            border = if (isWinner) BorderStroke(1.dp, RoyalGold) else null
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = seat.name,
                    color = if (seat.isPacked) TextOnFeltMuted else Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        isWinner -> "WINNER"
                        seat.lastAction.isNotBlank() -> seat.lastAction
                        seat.isSeen -> "SEEN"
                        else -> "BLIND"
                    },
                    color = when {
                        isWinner -> RoyalGoldBright
                        seat.isPacked -> Color(0xFFF87171)
                        seat.isSeen -> Color(0xFF93C5FD)
                        else -> RoyalGold
                    },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DealerBadge(modifier: Modifier = Modifier) {
    Surface(
        color = RoyalGold,
        shape = CircleShape,
        border = BorderStroke(1.dp, Color.White),
        modifier = modifier.size(16.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "D",
                color = TextOnGold,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
