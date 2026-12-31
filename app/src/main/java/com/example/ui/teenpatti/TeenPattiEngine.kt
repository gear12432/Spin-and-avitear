package com.example.ui.teenpatti

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class CardSuit(val symbol: String, val isRed: Boolean) {
    SPADES("♠", false),
    HEARTS("♥", true),
    DIAMONDS("♦", true),
    CLUBS("♣", false),
}

/**
 * Playing card rank 2..14 (14 = Ace).
 */
data class PlayingCard(
    val suit: CardSuit,
    val rank: Int,
) {
    val rankLabel: String
        get() = when (rank) {
            14 -> "A"
            13 -> "K"
            12 -> "Q"
            11 -> "J"
            else -> rank.toString()
        }
}

enum class HandCategory(val title: String, val strength: Int) {
    HIGH_CARD("High Card", 1),
    PAIR("Pair", 2),
    COLOR("Color", 3),
    SEQUENCE("Sequence", 4),
    PURE_SEQUENCE("Pure Seq", 5),
    TRAIL("Trail!", 6),
}

data class HandRank(
    val category: HandCategory,
    val tieBreakers: List<Int>,
) : Comparable<HandRank> {
    override fun compareTo(other: HandRank): Int {
        val catDiff = category.strength.compareTo(other.category.strength)
        if (catDiff != 0) return catDiff
        for (i in 0 until maxOf(tieBreakers.size, other.tieBreakers.size)) {
            val a = tieBreakers.getOrElse(i) { 0 }
            val b = tieBreakers.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        return 0
    }
}

object TeenPattiRules {

    fun createShuffledDeck(): List<PlayingCard> {
        val deck = mutableListOf<PlayingCard>()
        for (suit in CardSuit.entries) {
            for (rank in 2..14) {
                deck.add(PlayingCard(suit, rank))
            }
        }
        return deck.shuffled(Random)
    }

    /**
     * Standard Indian Teen Patti hand evaluator (A-2-3 is highest/second-highest sequence).
     */
    fun evaluateHand(cards: List<PlayingCard>): HandRank {
        if (cards.size < 3) return HandRank(HandCategory.HIGH_CARD, cards.map { it.rank }.sortedDescending())
        val sorted = cards.sortedByDescending { it.rank }
        val r0 = sorted[0].rank
        val r1 = sorted[1].rank
        val r2 = sorted[2].rank

        val isFlush = sorted[0].suit == sorted[1].suit && sorted[1].suit == sorted[2].suit
        val isTrail = r0 == r1 && r1 == r2

        // Check straight (including A-2-3 special sequence & A-K-Q)
        val isAceLow = (r0 == 14 && r1 == 3 && r2 == 2)
        val isNormalStraight = (r0 - 1 == r1 && r1 - 1 == r2)
        val isStraight = isNormalStraight || isAceLow
        val straightHigh = when {
            r0 == 14 && r1 == 13 && r2 == 12 -> 15 // A-K-Q highest sequence
            isAceLow -> 14 // A-2-3 second highest in classic Indian Teen Patti
            else -> r0
        }

        return when {
            isTrail -> HandRank(HandCategory.TRAIL, listOf(r0))
            isFlush && isStraight -> HandRank(HandCategory.PURE_SEQUENCE, listOf(straightHigh))
            isStraight -> HandRank(HandCategory.SEQUENCE, listOf(straightHigh))
            isFlush -> HandRank(HandCategory.COLOR, listOf(r0, r1, r2))
            r0 == r1 -> HandRank(HandCategory.PAIR, listOf(r0, r2))
            r1 == r2 -> HandRank(HandCategory.PAIR, listOf(r1, r0))
            r0 == r2 -> HandRank(HandCategory.PAIR, listOf(r0, r1))
            else -> HandRank(HandCategory.HIGH_CARD, listOf(r0, r1, r2))
        }
    }
}

/**
 * 5 seats arranged clockwise around the table:
 * 0 = Bottom Center (Logged-in User)
 * 1 = Lower-Left (Immediate left of User — target for SIDESHOW!)
 * 2 = Upper-Left
 * 3 = Upper-Right
 * 4 = Lower-Right
 */
data class TeenPattiPlayer(
    val seatIndex: Int,
    val name: String,
    val isUser: Boolean,
    val balance: Long,
    val avatarColor: Color,
    val cards: List<PlayingCard> = emptyList(),
    val isSeen: Boolean = false,
    val isPacked: Boolean = false,
    val lastAction: String = "",
    val lastBetAmount: Long = 0L,
    val isWinner: Boolean = false,
)

enum class TeenPattiPhase {
    WAITING,
    DEALING,
    PLAYING,
    SIDESHOW_ANIM,
    SHOWDOWN,
}

data class FlyingCoinEvent(
    val id: Long,
    val fromSeatIndex: Int,
    val amount: Long,
    val targetOffsetX: Float = 0f,
    val targetOffsetY: Float = 0f,
)

/**
 * A coin that has landed in the center pot and remains visibly stacked on the board.
 */
data class BoardCoin(
    val id: Long,
    val offsetXFraction: Float, // relative spread around pot center (-1f..1f)
    val offsetYFraction: Float, // relative spread around pot center (-1f..1f)
    val rotationDeg: Float,
    val amount: Long,
)
