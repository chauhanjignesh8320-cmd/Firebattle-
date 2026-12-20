package com.example.game

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class TeenPattiGameController(
    private val scope: CoroutineScope,
    private val onRoundSettled: (netDelta: Int, summaryTitle: String) -> Unit
) {
    private val _state = MutableStateFlow(TeenPattiUiState())
    val state: StateFlow<TeenPattiUiState> = _state.asStateFlow()

    private var turnJob: Job? = null
    private var humanChipBudget: Int = 0
    private var roundSettledFlag: Boolean = false
    private val botProfiles = listOf(
        Pair("Rohan", "RH"),
        Pair("Priya", "PR"),
        Pair("Vikram", "VK")
    )

    fun startNewRound(
        mode: GameMode,
        tier: TableTier,
        playerName: String,
        availableChips: Int
    ): Boolean {
        if (availableChips < tier.boot) {
            _state.update { it.copy(statusMessage = "Need at least ${tier.boot} chips! Claim a free refill.") }
            return false
        }
        turnJob?.cancel()
        roundSettledFlag = false
        humanChipBudget = availableChips

        val deck = TeenPattiEngine.createShuffledDeck()
        val jokerCard = if (mode == GameMode.JOKER) deck[12] else null
        val jokerRank = jokerCard?.rank

        val prevDealer = _state.value.dealerIndex
        val nextRound = _state.value.roundNumber + 1
        val nextDealer = if (_state.value.seats.isEmpty()) 0 else (prevDealer + 1) % 4

        val cleanName = playerName.trim().take(12).ifBlank { "You" }
        val humanInitials = cleanName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "YO" }

        val seats = listOf(
            PlayerSeat(
                index = 0,
                name = cleanName,
                avatarInitials = humanInitials,
                isHuman = true,
                cards = deck.subList(0, 3).toList(),
                totalContributed = tier.boot,
                lastAction = "BOOT ${tier.boot}"
            ),
            PlayerSeat(
                index = 1,
                name = botProfiles[0].first,
                avatarInitials = botProfiles[0].second,
                isHuman = false,
                cards = deck.subList(3, 6).toList(),
                totalContributed = tier.boot,
                lastAction = "BOOT ${tier.boot}"
            ),
            PlayerSeat(
                index = 2,
                name = botProfiles[1].first,
                avatarInitials = botProfiles[1].second,
                isHuman = false,
                cards = deck.subList(6, 9).toList(),
                totalContributed = tier.boot,
                lastAction = "BOOT ${tier.boot}"
            ),
            PlayerSeat(
                index = 3,
                name = botProfiles[2].first,
                avatarInitials = botProfiles[2].second,
                isHuman = false,
                cards = deck.subList(9, 12).toList(),
                totalContributed = tier.boot,
                lastAction = "BOOT ${tier.boot}"
            )
        ).map { seat ->
            seat.copy(evaluatedHand = TeenPattiEngine.evaluateHand(seat.cards, mode, jokerRank))
        }

        val firstTurn = (nextDealer + 1) % 4

        _state.value = TeenPattiUiState(
            mode = mode,
            tier = tier,
            phase = TablePhase.DEALING,
            seats = seats,
            pot = tier.boot * 4,
            currentStake = tier.boot,
            activeTurnIndex = firstTurn,
            dealerIndex = nextDealer,
            jokerCard = jokerCard,
            roundNumber = nextRound,
            statusMessage = "Dealing ${mode.title} cards..."
        )

        turnJob = scope.launch {
            delay(550L)
            advanceToSeat(firstTurn)
        }
        return true
    }

    fun toggleRaise(raise: Boolean) {
        _state.update { s ->
            if (!s.isHumanTurn || (raise && !s.canHumanRaise)) s
            else s.copy(raiseSelected = raise)
        }
    }

    fun humanSeeCards() {
        _state.update { s ->
            if (!s.isHumanTurn) return@update s
            val updatedSeats = s.seats.map { seat ->
                if (seat.isHuman) seat.copy(isSeen = true, lastAction = "SEEN")
                else seat
            }
            s.copy(
                seats = updatedSeats,
                raiseSelected = false,
                statusMessage = "Cards seen! Chaal is now ${s.currentStake * 2} chips."
            )
        }
    }

    fun humanPack() {
        val current = _state.value
        if (!current.isHumanTurn) return
        val human = current.humanSeat ?: return
        val updatedSeats = current.seats.map { seat ->
            if (seat.isHuman) seat.copy(isPacked = true, hasActed = true, lastAction = "PACKED")
            else seat
        }
        _state.update {
            it.copy(
                seats = updatedSeats,
                raiseSelected = false,
                sideShowResult = null,
                statusMessage = "You folded. Settling hand..."
            )
        }
        // Settle player's loss immediately and conclude table nicely
        settleRoundLoss(human.totalContributed, "${current.mode.title} • Folded")
        concludeRoundForRemaining(updatedSeats)
    }

    fun humanCallOrRaise() {
        val current = _state.value
        if (!current.isHumanTurn) return
        val human = current.humanSeat ?: return
        val payAmount = current.humanCallAmount
        val remainingBudget = (humanChipBudget - human.totalContributed).coerceAtLeast(0)
        if (payAmount > remainingBudget) {
            _state.update {
                it.copy(
                    statusMessage = if (current.raiseSelected) "Not enough chips to raise — tap Call or Pack."
                    else "Not enough chips (${remainingBudget} left). Use Pack or Show."
                )
            }
            return
        }

        val newBlindStake = if (current.raiseSelected) {
            (current.currentStake * 2).coerceAtMost(current.tier.maxBlind)
        } else {
            current.currentStake
        }
        val label = when {
            human.isSeen && current.raiseSelected -> "RAISE $payAmount"
            human.isSeen -> "CHAAL $payAmount"
            current.raiseSelected -> "BLIND 2X $payAmount"
            else -> "BLIND $payAmount"
        }

        val updatedSeats = current.seats.map { seat ->
            if (seat.isHuman) {
                seat.copy(
                    totalContributed = seat.totalContributed + payAmount,
                    hasActed = true,
                    lastAction = label
                )
            } else seat
        }
        val newPot = current.pot + payAmount

        _state.update {
            it.copy(
                seats = updatedSeats,
                pot = newPot,
                currentStake = newBlindStake,
                raiseSelected = false,
                humanTurnCount = it.humanTurnCount + 1,
                sideShowResult = null,
                statusMessage = if (newPot >= it.tier.potLimit) "Pot limit reached! Auto Showdown!" else "$label"
            )
        }

        if (newPot >= current.tier.potLimit) {
            triggerShowdown(requesterIndex = 0)
        } else {
            scheduleNextTurn(fromIndex = 0)
        }
    }

    fun humanRequestSideShow() {
        val current = _state.value
        if (!current.canHumanSideShow) return
        val human = current.humanSeat ?: return
        val targetIdx = current.previousActiveSeatIndex ?: return
        val target = current.seats[targetIdx]

        val payAmount = current.humanBaseCallAmount
        val remainingBudget = (humanChipBudget - human.totalContributed).coerceAtLeast(0)
        if (payAmount > remainingBudget) {
            _state.update { it.copy(statusMessage = "Need $payAmount chips for Side Show.") }
            return
        }

        val humanHand = human.evaluatedHand ?: return
        val targetHand = target.evaluatedHand ?: return
        val cmp = TeenPattiEngine.compareHands(humanHand, targetHand, current.mode)

        // Standard Teen Patti: if tie, requester packs
        val humanWins = cmp > 0
        val loserIdx = if (humanWins) targetIdx else 0
        val msg = if (humanWins) {
            "Side Show won vs ${target.name}! (${humanHand.description})"
        } else {
            "Side Show lost to ${target.name}. You packed."
        }

        val updatedSeats = current.seats.map { seat ->
            when (seat.index) {
                0 -> seat.copy(
                    totalContributed = seat.totalContributed + payAmount,
                    isPacked = !humanWins,
                    hasActed = true,
                    lastAction = if (humanWins) "SS WON" else "SS LOST"
                )
                targetIdx -> seat.copy(
                    isPacked = humanWins,
                    lastAction = if (humanWins) "SS OUT" else "SS WON"
                )
                else -> seat
            }
        }

        _state.update {
            it.copy(
                seats = updatedSeats,
                pot = it.pot + payAmount,
                raiseSelected = false,
                sideShowResult = msg,
                statusMessage = msg
            )
        }

        if (loserIdx == 0) {
            settleRoundLoss(human.totalContributed + payAmount, "${current.mode.title} • Side Show Lost")
            concludeRoundForRemaining(updatedSeats)
            return
        }

        if (updatedSeats.count { !it.isPacked } <= 1) {
            concludeRoundForRemaining(updatedSeats)
        } else {
            scheduleNextTurn(fromIndex = 0)
        }
    }

    fun humanShow() {
        val current = _state.value
        if (!current.canHumanShow) return
        val human = current.humanSeat ?: return
        val payAmount = current.humanBaseCallAmount
        val remainingBudget = (humanChipBudget - human.totalContributed).coerceAtLeast(0)
        val actualPay = payAmount.coerceAtMost(remainingBudget)

        val updatedSeats = current.seats.map { seat ->
            if (seat.isHuman) {
                seat.copy(
                    totalContributed = seat.totalContributed + actualPay,
                    hasActed = true,
                    lastAction = "SHOW"
                )
            } else seat
        }

        _state.update {
            it.copy(
                seats = updatedSeats,
                pot = it.pot + actualPay,
                raiseSelected = false,
                statusMessage = "Showdown! Revealing cards..."
            )
        }
        triggerShowdown(requesterIndex = 0)
    }

    /**
     * Settle committed boot/bets if player leaves mid-round.
     */
    fun forfeitIfActive() {
        turnJob?.cancel()
        val s = _state.value
        if (!roundSettledFlag && (s.phase == TablePhase.PLAYER_TURN || s.phase == TablePhase.BOT_TURN || s.phase == TablePhase.DEALING)) {
            val human = s.humanSeat ?: return
            if (!human.isPacked && human.totalContributed > 0) {
                settleRoundLoss(human.totalContributed, "${s.mode.title} • Left Table")
            }
        }
    }

    private fun scheduleNextTurn(fromIndex: Int) {
        turnJob?.cancel()
        turnJob = scope.launch {
            delay(500L)
            val s = _state.value
            val activeCount = s.seats.count { !it.isPacked }
            if (activeCount <= 1) {
                concludeRoundForRemaining(s.seats)
                return@launch
            }
            var next = (fromIndex + 1) % s.seats.size
            while (s.seats[next].isPacked) {
                next = (next + 1) % s.seats.size
            }
            advanceToSeat(next)
        }
    }

    private fun advanceToSeat(seatIndex: Int) {
        val s = _state.value
        val activeCount = s.seats.count { !it.isPacked }
        if (activeCount <= 1) {
            concludeRoundForRemaining(s.seats)
            return
        }
        val seat = s.seats[seatIndex]
        if (seat.isHuman) {
            _state.update {
                it.copy(
                    phase = TablePhase.PLAYER_TURN,
                    activeTurnIndex = seatIndex,
                    raiseSelected = false,
                    statusMessage = "Your turn! (${if (seat.isSeen) "Chaal ${it.currentStake * 2}" else "Blind ${it.currentStake}"})"
                )
            }
        } else {
            _state.update {
                it.copy(
                    phase = TablePhase.BOT_TURN,
                    activeTurnIndex = seatIndex,
                    statusMessage = "${seat.name} is thinking..."
                )
            }
            turnJob?.cancel()
            turnJob = scope.launch {
                delay(Random.nextLong(650L, 1100L))
                performBotAction(seatIndex)
            }
        }
    }

    private fun performBotAction(seatIndex: Int) {
        val s = _state.value
        val bot = s.seats.getOrNull(seatIndex) ?: return
        val hand = bot.evaluatedHand ?: return
        val strength = TeenPattiEngine.botStrengthScore(hand, s.mode)
        val activeCount = s.seats.count { !it.isPacked }
        val action = decideBotAction(bot, s, strength, activeCount)

        when (action) {
            BotAction.SEE_CARDS -> {
                val updated = s.seats.map {
                    if (it.index == seatIndex) it.copy(isSeen = true, lastAction = "SEEN") else it
                }
                _state.update { it.copy(seats = updated, statusMessage = "${bot.name} saw their cards") }
                turnJob = scope.launch {
                    delay(500L)
                    performBotAction(seatIndex)
                }
            }
            BotAction.PACK -> {
                val updated = s.seats.map {
                    if (it.index == seatIndex) it.copy(isPacked = true, hasActed = true, lastAction = "PACKED") else it
                }
                _state.update { it.copy(seats = updated, statusMessage = "${bot.name} packed") }
                scheduleNextTurn(seatIndex)
            }
            BotAction.SHOW -> {
                val cost = if (bot.isSeen) s.currentStake * 2 else s.currentStake
                val updated = s.seats.map {
                    if (it.index == seatIndex) it.copy(
                        totalContributed = it.totalContributed + cost,
                        hasActed = true,
                        lastAction = "SHOW"
                    ) else it
                }
                _state.update {
                    it.copy(seats = updated, pot = it.pot + cost, statusMessage = "${bot.name} called SHOW!")
                }
                triggerShowdown(requesterIndex = seatIndex)
            }
            BotAction.BLIND_CALL, BotAction.BLIND_RAISE, BotAction.SEEN_CALL, BotAction.SEEN_RAISE -> {
                val isRaise = action == BotAction.BLIND_RAISE || action == BotAction.SEEN_RAISE
                val maxAllowed = if (bot.isSeen) s.tier.chaalLimit else s.tier.maxBlind
                val baseCost = if (bot.isSeen) s.currentStake * 2 else s.currentStake
                val cost = if (isRaise) (baseCost * 2).coerceAtMost(maxAllowed) else baseCost
                val newBlind = if (isRaise && cost > baseCost) {
                    (s.currentStake * 2).coerceAtMost(s.tier.maxBlind)
                } else s.currentStake

                val tag = when (action) {
                    BotAction.BLIND_RAISE -> "BLIND 2X"
                    BotAction.BLIND_CALL -> "BLIND $cost"
                    BotAction.SEEN_RAISE -> "RAISE $cost"
                    else -> "CHAAL $cost"
                }

                val updated = s.seats.map {
                    if (it.index == seatIndex) {
                        it.copy(
                            totalContributed = it.totalContributed + cost,
                            hasActed = true,
                            lastAction = tag
                        )
                    } else it
                }
                val newPot = s.pot + cost
                _state.update {
                    it.copy(
                        seats = updated,
                        pot = newPot,
                        currentStake = newBlind,
                        statusMessage = "${bot.name}: $tag"
                    )
                }
                if (newPot >= s.tier.potLimit) {
                    triggerShowdown(requesterIndex = seatIndex)
                } else {
                    scheduleNextTurn(seatIndex)
                }
            }
        }
    }

    private fun decideBotAction(
        bot: PlayerSeat,
        state: TeenPattiUiState,
        strength: Float,
        activeCount: Int
    ): BotAction {
        val roll = Random.nextFloat()
        val stakesRatio = state.currentStake.toFloat() / state.tier.maxBlind.toFloat()
        val potRatio = state.pot.toFloat() / state.tier.potLimit.toFloat()

        if (!bot.isSeen) {
            if (roll < 0.34f || stakesRatio >= 0.5f) return BotAction.SEE_CARDS
            if (stakesRatio < 0.5f && roll > 0.85f) return BotAction.BLIND_RAISE
            return BotAction.BLIND_CALL
        }

        // Seen bot logic
        if (activeCount == 2 && (potRatio > 0.45f || strength > 0.72f || (bot.hasActed && roll < 0.42f))) {
            return BotAction.SHOW
        }

        return when {
            strength >= 0.82f -> if (roll < 0.45f && state.currentStake * 2 <= state.tier.maxBlind) {
                BotAction.SEEN_RAISE
            } else BotAction.SEEN_CALL
            strength >= 0.52f -> if (roll < 0.18f && state.currentStake * 2 <= state.tier.maxBlind) {
                BotAction.SEEN_RAISE
            } else BotAction.SEEN_CALL
            strength >= 0.30f -> when {
                stakesRatio >= 0.75f && roll < 0.45f -> BotAction.PACK
                roll < 0.18f -> BotAction.PACK // realistic cautious fold
                else -> BotAction.SEEN_CALL
            }
            else -> when {
                roll < 0.16f && stakesRatio < 0.5f -> BotAction.SEEN_CALL // occasional bluff
                else -> BotAction.PACK
            }
        }
    }

    private fun triggerShowdown(requesterIndex: Int) {
        turnJob?.cancel()
        val s = _state.value
        val activeSeats = s.seats.filter { !it.isPacked }
        if (activeSeats.isEmpty()) return

        var winner = activeSeats.first()
        for (candidate in activeSeats.drop(1)) {
            val wHand = winner.evaluatedHand ?: continue
            val cHand = candidate.evaluatedHand ?: continue
            val cmp = TeenPattiEngine.compareHands(cHand, wHand, s.mode)
            if (cmp > 0) {
                winner = candidate
            } else if (cmp == 0 && winner.index == requesterIndex && candidate.index != requesterIndex) {
                // Standard Teen Patti rule: on exact tie, non-requester wins Show
                winner = candidate
            }
        }

        val winHandText = winner.evaluatedHand?.description ?: "Winner"
        val human = s.humanSeat
        val humanDelta = if (human != null) {
            if (winner.isHuman) s.pot - human.totalContributed else -human.totalContributed
        } else 0

        if (!roundSettledFlag) {
            roundSettledFlag = true
            val title = if (winner.isHuman) {
                "${s.mode.title} Win • $winHandText"
            } else {
                "${s.mode.title} • ${winner.name} Won"
            }
            onRoundSettled(humanDelta, title)
        }

        val evalMap = s.seats.mapNotNull { seat -> seat.evaluatedHand?.let { seat.index to it } }.toMap()
        _state.update {
            it.copy(
                phase = TablePhase.SHOWDOWN_REVEAL,
                winnerIndex = winner.index,
                winningHandText = winHandText,
                potWon = it.pot,
                humanNetDelta = humanDelta,
                handEvaluatedForWin = evalMap,
                statusMessage = if (winner.isHuman) {
                    "You won ${it.pot} chips! ($winHandText)"
                } else {
                    "${winner.name} won ${it.pot} chips ($winHandText)"
                }
            )
        }
    }

    private fun concludeRoundForRemaining(seats: List<PlayerSeat>) {
        turnJob?.cancel()
        val s = _state.value
        val active = seats.filter { !it.isPacked }
        val winner = active.firstOrNull() ?: return
        val human = seats.firstOrNull { it.isHuman }
        val humanDelta = if (human != null) {
            if (winner.isHuman) s.pot - human.totalContributed else -human.totalContributed
        } else 0

        if (!roundSettledFlag) {
            roundSettledFlag = true
            val title = if (winner.isHuman) {
                "${s.mode.title} Win • Opponents Folded"
            } else {
                "${s.mode.title} • ${winner.name} Won"
            }
            onRoundSettled(humanDelta, title)
        }

        _state.update {
            it.copy(
                seats = seats,
                phase = TablePhase.SHOWDOWN_REVEAL,
                winnerIndex = winner.index,
                winningHandText = "All others packed",
                potWon = it.pot,
                humanNetDelta = humanDelta,
                statusMessage = if (winner.isHuman) {
                    "You won ${it.pot} chips! Others packed."
                } else {
                    "${winner.name} won ${it.pot} chips"
                }
            )
        }
    }

    private fun settleRoundLoss(lostChips: Int, summaryTitle: String) {
        if (roundSettledFlag || lostChips <= 0) return
        roundSettledFlag = true
        onRoundSettled(-lostChips, summaryTitle)
    }
}
