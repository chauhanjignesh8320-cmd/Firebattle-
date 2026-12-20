package com.example.game

import kotlin.random.Random

enum class Suit(val symbol: String, val displayName: String, val isRed: Boolean) {
    SPADES("♠", "Spades", false),
    HEARTS("♥", "Hearts", true),
    DIAMONDS("♦", "Diamonds", true),
    CLUBS("♣", "Clubs", false)
}

enum class Rank(val value: Int, val label: String) {
    TWO(2, "2"),
    THREE(3, "3"),
    FOUR(4, "4"),
    FIVE(5, "5"),
    SIX(6, "6"),
    SEVEN(7, "7"),
    EIGHT(8, "8"),
    NINE(9, "9"),
    TEN(10, "10"),
    JACK(11, "J"),
    QUEEN(12, "Q"),
    KING(13, "K"),
    ACE(14, "A")
}

data class PlayingCard(
    val rank: Rank,
    val suit: Suit
) {
    val shortLabel: String get() = "${rank.label}${suit.symbol}"
    val id: String get() = "${rank.name}_${suit.name}"
}

enum class GameMode(
    val title: String,
    val shortTag: String,
    val subtitle: String
) {
    CLASSIC("Classic", "3 Cards", "Standard Indian Teen Patti rules"),
    JOKER("Joker", "Wild Card", "1 random rank acts as wild Joker"),
    AK47("AK47", "A • K • 4 • 7", "All Aces, Kings, 4s & 7s are wild"),
    MUFLIS("Muflis", "Lowball", "Lowest hand wins the pot!")
}

enum class TableTier(
    val id: String,
    val title: String,
    val boot: Int,
    val minChips: Int,
    val maxBlind: Int,
    val chaalLimit: Int,
    val potLimit: Int
) {
    FRIENDLY("friendly", "Friendly", boot = 10, minChips = 50, maxBlind = 40, chaalLimit = 80, potLimit = 800),
    ROYAL("royal", "Royal", boot = 50, minChips = 200, maxBlind = 200, chaalLimit = 400, potLimit = 2000),
    VIP("vip", "VIP Crown", boot = 100, minChips = 500, maxBlind = 400, chaalLimit = 800, potLimit = 4500)
}

enum class HandCategory(val rankOrder: Int, val label: String) {
    HIGH_CARD(1, "High Card"),
    PAIR(2, "Pair"),
    COLOR(3, "Color"),
    SEQUENCE(4, "Sequence"),
    PURE_SEQUENCE(5, "Pure Sequence"),
    TRAIL(6, "Trail (Trio)")
}

data class EvaluatedHand(
    val category: HandCategory,
    val tieBreakers: List<Int>,
    val description: String
) : Comparable<EvaluatedHand> {
    override fun compareTo(other: EvaluatedHand): Int {
        if (this.category.rankOrder != other.category.rankOrder) {
            return this.category.rankOrder.compareTo(other.category.rankOrder)
        }
        val size = minOf(this.tieBreakers.size, other.tieBreakers.size)
        for (i in 0 until size) {
            if (this.tieBreakers[i] != other.tieBreakers[i]) {
                return this.tieBreakers[i].compareTo(other.tieBreakers[i])
            }
        }
        return 0
    }
}

object TeenPattiEngine {

    fun createShuffledDeck(random: Random = Random.Default): List<PlayingCard> {
        val deck = mutableListOf<PlayingCard>()
        for (suit in Suit.entries) {
            for (rank in Rank.entries) {
                deck.add(PlayingCard(rank, suit))
            }
        }
        deck.shuffle(random)
        return deck
    }

    fun isWildCard(card: PlayingCard, mode: GameMode, jokerRank: Rank?): Boolean = when (mode) {
        GameMode.CLASSIC, GameMode.MUFLIS -> false
        GameMode.JOKER -> jokerRank != null && card.rank == jokerRank
        GameMode.AK47 -> card.rank in setOf(Rank.ACE, Rank.KING, Rank.FOUR, Rank.SEVEN)
    }

    /**
     * Evaluates a 3-card Teen Patti hand using official Indian Teen Patti rankings:
     * Trail > Pure Sequence > Sequence > Color > Pair > High Card.
     * For Sequences: A-K-Q is highest (strength 15), A-2-3 is 2nd highest (strength 14),
     * K-Q-J is 13 ... down to 4-3-2 (strength 4).
     */
    fun evaluateHand(cards: List<PlayingCard>, mode: GameMode, jokerRank: Rank?): EvaluatedHand {
        require(cards.size == 3) { "Teen Patti hand must have 3 cards" }
        val wildCount = cards.count { isWildCard(it, mode, jokerRank) }
        val base = when {
            wildCount == 0 -> evaluatePureThree(cards)
            wildCount == 3 -> EvaluatedHand(HandCategory.TRAIL, listOf(14), "Trail of Aces (Wild!)")
            wildCount == 2 -> {
                val fixed = cards.first { !isWildCard(it, mode, jokerRank) }
                EvaluatedHand(
                    HandCategory.TRAIL,
                    listOf(fixed.rank.value),
                    "Trail of ${fixed.rank.label}s (Wild)"
                )
            }
            else -> evaluateWithOneWild(cards, mode, jokerRank)
        }
        return base
    }

    fun compareHands(a: EvaluatedHand, b: EvaluatedHand, mode: GameMode): Int {
        val raw = a.compareTo(b)
        return if (mode == GameMode.MUFLIS) -raw else raw
    }

    private fun evaluateWithOneWild(
        cards: List<PlayingCard>,
        mode: GameMode,
        jokerRank: Rank?
    ): EvaluatedHand {
        val fixed = cards.filter { !isWildCard(it, mode, jokerRank) }
        val c1 = fixed[0]
        val c2 = fixed[1]

        // Best possible substitution for the single wild card across all 52 cards (except duplicates already held)
        val heldIds = fixed.map { it.id }.toSet()
        var best: EvaluatedHand? = null
        for (suit in Suit.entries) {
            for (rank in Rank.entries) {
                val candidate = PlayingCard(rank, suit)
                if (candidate.id in heldIds) continue
                val eval = evaluatePureThree(listOf(c1, c2, candidate))
                if (best == null || eval > best) {
                    best = eval
                }
            }
        }
        val chosen = best ?: evaluatePureThree(cards)
        return chosen.copy(description = "${chosen.description} (Wild)")
    }

    private fun evaluatePureThree(cards: List<PlayingCard>): EvaluatedHand {
        val sortedDesc = cards.sortedByDescending { it.rank.value }
        val r0 = sortedDesc[0].rank.value
        val r1 = sortedDesc[1].rank.value
        val r2 = sortedDesc[2].rank.value
        val isFlush = cards[0].suit == cards[1].suit && cards[1].suit == cards[2].suit

        // 1. Trail (Three of a Kind)
        if (r0 == r1 && r1 == r2) {
            return EvaluatedHand(
                category = HandCategory.TRAIL,
                tieBreakers = listOf(r0),
                description = "Trail of ${rankPlural(sortedDesc[0].rank)}"
            )
        }

        // 2 & 3. Pure Sequence / Sequence
        val seqStrength = sequenceStrength(r0, r1, r2)
        if (seqStrength > 0) {
            val seqLabel = if (r0 == 14 && r1 == 3 && r2 == 2) "A-2-3"
            else "${sortedDesc[0].rank.label}-${sortedDesc[1].rank.label}-${sortedDesc[2].rank.label}"
            return if (isFlush) {
                EvaluatedHand(
                    category = HandCategory.PURE_SEQUENCE,
                    tieBreakers = listOf(seqStrength),
                    description = "Pure Sequence ($seqLabel)"
                )
            } else {
                EvaluatedHand(
                    category = HandCategory.SEQUENCE,
                    tieBreakers = listOf(seqStrength),
                    description = "Sequence ($seqLabel)"
                )
            }
        }

        // 4. Color (Flush)
        if (isFlush) {
            return EvaluatedHand(
                category = HandCategory.COLOR,
                tieBreakers = listOf(r0, r1, r2),
                description = "Color (${sortedDesc[0].rank.label} high ${cards[0].suit.symbol})"
            )
        }

        // 5. Pair
        if (r0 == r1 || r1 == r2) {
            val pairRank = if (r0 == r1) r0 else r1
            val kicker = if (r0 == r1) r2 else r0
            val pairLabel = if (r0 == r1) sortedDesc[0].rank.label else sortedDesc[1].rank.label
            return EvaluatedHand(
                category = HandCategory.PAIR,
                tieBreakers = listOf(pairRank, kicker),
                description = "Pair of ${pairLabel}s"
            )
        }

        // 6. High Card
        return EvaluatedHand(
            category = HandCategory.HIGH_CARD,
            tieBreakers = listOf(r0, r1, r2),
            description = "${sortedDesc[0].rank.label} High Card"
        )
    }

    private fun sequenceStrength(r0: Int, r1: Int, r2: Int): Int {
        // r0 > r1 > r2
        if (r0 == 14 && r1 == 13 && r2 == 12) return 15 // A-K-Q highest
        if (r0 == 14 && r1 == 3 && r2 == 2) return 14   // A-2-3 second highest in Teen Patti
        if (r0 - 1 == r1 && r1 - 1 == r2) return r0     // K-Q-J (13) down to 4-3-2 (4)
        return 0
    }

    private fun rankPlural(rank: Rank): String = when (rank) {
        Rank.ACE -> "Aces"
        Rank.KING -> "Kings"
        Rank.QUEEN -> "Queens"
        Rank.JACK -> "Jacks"
        Rank.SIX -> "Sixes"
        else -> "${rank.label}s"
    }

    /**
     * Heuristic hand strength in [0f, 1f] used by AI opponents (inverted for Muflis).
     */
    fun botStrengthScore(hand: EvaluatedHand, mode: GameMode): Float {
        val normal = when (hand.category) {
            HandCategory.TRAIL -> 0.96f + (hand.tieBreakers[0] / 14f) * 0.04f
            HandCategory.PURE_SEQUENCE -> 0.86f + (hand.tieBreakers[0] / 15f) * 0.08f
            HandCategory.SEQUENCE -> 0.72f + (hand.tieBreakers[0] / 15f) * 0.12f
            HandCategory.COLOR -> 0.56f + (hand.tieBreakers[0] / 14f) * 0.12f
            HandCategory.PAIR -> 0.34f + (hand.tieBreakers[0] / 14f) * 0.18f
            HandCategory.HIGH_CARD -> 0.06f + (hand.tieBreakers[0] / 14f) * 0.22f
        }.coerceIn(0f, 1f)
        return if (mode == GameMode.MUFLIS) (1f - normal).coerceIn(0.05f, 0.98f) else normal
    }
}

enum class BotAction {
    PACK,
    BLIND_CALL,
    BLIND_RAISE,
    SEEN_CALL,
    SEEN_RAISE,
    SEE_CARDS,
    SHOW
}

data class PlayerSeat(
    val index: Int,
    val name: String,
    val avatarInitials: String,
    val isHuman: Boolean,
    val cards: List<PlayingCard> = emptyList(),
    val isPacked: Boolean = false,
    val isSeen: Boolean = false,
    val hasActed: Boolean = false,
    val totalContributed: Int = 0,
    val lastAction: String = "",
    val evaluatedHand: EvaluatedHand? = null
)

enum class TablePhase {
    IDLE,
    DEALING,
    PLAYER_TURN,
    BOT_TURN,
    SHOWDOWN_REVEAL
}

data class TeenPattiUiState(
    val mode: GameMode = GameMode.CLASSIC,
    val tier: TableTier = TableTier.FRIENDLY,
    val phase: TablePhase = TablePhase.IDLE,
    val seats: List<PlayerSeat> = emptyList(),
    val pot: Int = 0,
    val currentStake: Int = 10, // Blind stake; Seen player pays currentStake * 2
    val activeTurnIndex: Int = 0,
    val dealerIndex: Int = 0,
    val jokerCard: PlayingCard? = null,
    val roundNumber: Int = 0,
    val raiseSelected: Boolean = false,
    val humanTurnCount: Int = 0,
    val winnerIndex: Int? = null,
    val winningHandText: String = "",
    val potWon: Int = 0,
    val statusMessage: String = "Deal cards to start!",
    val sideShowResult: String? = null,
    val humanNetDelta: Int = 0,
    val handEvaluatedForWin: Map<Int, EvaluatedHand> = emptyMap()
) {
    val humanSeat: PlayerSeat? get() = seats.firstOrNull { it.isHuman }
    val activeSeatCount: Int get() = seats.count { !it.isPacked }
    val isHumanTurn: Boolean get() = phase == TablePhase.PLAYER_TURN && seats.getOrNull(activeTurnIndex)?.isHuman == true

    val humanCallAmount: Int
        get() {
            val h = humanSeat ?: return currentStake
            val base = if (h.isSeen) currentStake * 2 else currentStake
            return if (raiseSelected) (base * 2).coerceAtMost(
                if (h.isSeen) tier.chaalLimit else tier.maxBlind
            ) else base
        }

    val humanBaseCallAmount: Int
        get() {
            val h = humanSeat ?: return currentStake
            return if (h.isSeen) currentStake * 2 else currentStake
        }

    val canHumanRaise: Boolean
        get() {
            val h = humanSeat ?: return false
            val max = if (h.isSeen) tier.chaalLimit else tier.maxBlind
            return humanBaseCallAmount * 2 <= max
        }

    val canHumanShow: Boolean
        get() = isHumanTurn && activeSeatCount == 2

    val previousActiveSeatIndex: Int?
        get() {
            if (seats.isEmpty() || activeSeatCount < 3) return null
            var idx = (activeTurnIndex - 1 + seats.size) % seats.size
            while (idx != activeTurnIndex) {
                if (!seats[idx].isPacked) return idx
                idx = (idx - 1 + seats.size) % seats.size
            }
            return null
        }

    val canHumanSideShow: Boolean
        get() {
            val h = humanSeat ?: return false
            if (!isHumanTurn || !h.isSeen || activeSeatCount < 3) return false
            val prevIdx = previousActiveSeatIndex ?: return false
            return seats[prevIdx].isSeen
        }
}
