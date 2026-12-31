package com.example.ui.andarbahar

import com.example.ui.teenpatti.CardSuit
import com.example.ui.teenpatti.PlayingCard
import java.security.SecureRandom
import kotlin.math.abs

enum class AndarBaharSide(val label: String, val payoutMultiplier: Long) {
    ANDAR("ANDAR", 2L),
    BAHAR("BAHAR", 2L),
}

enum class AndarBaharSideBet(val label: String, val multiplier: Long, val side: AndarBaharSide) {
    ANDAR_PAIR("Andar Pair", 5L, AndarBaharSide.ANDAR),
    BAHAR_PAIR("Bahar Pair", 5L, AndarBaharSide.BAHAR),
    ANDAR_SEQUENCE("Andar Seq", 9L, AndarBaharSide.ANDAR),
    BAHAR_SEQUENCE("Bahar Seq", 9L, AndarBaharSide.BAHAR),
}

enum class AndarBaharPhase {
    IDLE,
    DEALING,
    RESULT,
}

data class AndarBaharDealtStep(
    val stepIndex: Int,
    val side: AndarBaharSide,
    val card: PlayingCard,
    val isMatch: Boolean,
)

data class AndarBaharRoundPlan(
    val centerQueenCard: PlayingCard,
    val steps: List<AndarBaharDealtStep>,
    val winningSide: AndarBaharSide,
    val winningSideBets: Set<AndarBaharSideBet>,
) {
    val winningCard: PlayingCard
        get() = steps.last().card
}

data class AndarBaharSettlement(
    val totalBet: Long,
    val totalPayout: Long,
    val mainSideWon: Boolean,
    val wonSideBets: List<AndarBaharSideBet>,
) {
    val isWin: Boolean get() = totalPayout > 0L
    val profit: Long get() = totalPayout - totalBet
}

data class AndarBaharSessionStats(
    val roundsPlayed: Int = 0,
    val totalWagered: Long = 0L,
    val totalPaidOut: Long = 0L,
    val consecutiveWins: Int = 0,
    val consecutiveLosses: Int = 0,
) {
    val netPlayerProfit: Long get() = totalPaidOut - totalWagered

    fun afterRound(betAmount: Long, payout: Long): AndarBaharSessionStats {
        val won = payout > 0L
        return copy(
            roundsPlayed = roundsPlayed + 1,
            totalWagered = totalWagered + betAmount,
            totalPaidOut = totalPaidOut + payout,
            consecutiveWins = if (won) consecutiveWins + 1 else 0,
            consecutiveLosses = if (won) 0 else consecutiveLosses + 1,
        )
    }
}

object AndarBaharRules {

    /** Chip values matching the 2x4 poker chip artwork on bg_andar_bahar (Row 1 then Row 2). */
    val chipValuesRow1: List<Long> = listOf(10L, 50L, 100L, 500L)
    val chipValuesRow2: List<Long> = listOf(1L, 5L, 20L, 200L)
    const val DEFAULT_CHIP_AMOUNT: Long = 10L
    const val QUEEN_RANK: Int = 12

    private val secureRandom = SecureRandom()

    /**
     * Balanced, non-repeating randomized outcome pacing for virtual-coin Andar Bahar:
     * - Avoids continuous win streaks (caps repeat wins right after a win).
     * - Avoids monotonous endless loss streaks (introduces randomized win breaks after long cold runs).
     * - Applies weighted ~10% win chance when player net profit is ahead (>= betAmount)
     *   and ~20% otherwise so overall payout stays bounded while rounds remain varied & unpredictable.
     */
    fun decidePreferredWinningSide(
        andarBet: Long,
        baharBet: Long,
        stats: AndarBaharSessionStats,
        randomInt: (bound: Int) -> Int = { bound -> secureRandom.nextInt(bound) },
    ): AndarBaharSide? {
        if (andarBet == baharBet) return null
        val playerSide = if (andarBet > baharBet) AndarBaharSide.ANDAR else AndarBaharSide.BAHAR
        val houseSide = if (playerSide == AndarBaharSide.ANDAR) AndarBaharSide.BAHAR else AndarBaharSide.ANDAR
        val mainBetDiff = abs(andarBet - baharBet)

        val winChancePercent = when {
            // Never allow continuous back-to-back wins
            stats.consecutiveWins >= 1 -> 0
            // Prevent endless dull loss streaks with a randomized occasional win break
            stats.consecutiveLosses >= 5 -> 45
            // When player has earned positive profit (e.g. +100% to +200% of stake), weight heavily toward house (~10%)
            stats.netPlayerProfit >= mainBetDiff -> 10
            // Baseline house-edge pacing (~1 in 5 randomized)
            else -> 20
        }

        val roll = randomInt(100)
        return if (roll < winChancePercent) playerSide else houseSide
    }

    /**
     * Builds a cryptographically shuffled Andar Bahar round anchored on a center Queen card.
     * Cards alternate strictly: 1st -> ANDAR (left), 2nd -> BAHAR (right), 3rd -> ANDAR, ...
     * until a card matching the Queen rank lands.
     */
    fun createRoundPlan(
        preferredSuit: CardSuit? = null,
        preferredWinningSide: AndarBaharSide? = null,
        maxVisualCards: Int = 14,
        randomInt: (bound: Int) -> Int = { bound -> secureRandom.nextInt(bound) },
    ): AndarBaharRoundPlan {
        val suits = CardSuit.entries
        val queenSuit = preferredSuit ?: suits[randomInt(suits.size)]
        val centerQueen = PlayingCard(suit = queenSuit, rank = QUEEN_RANK)

        // Build remaining 51-card deck and Fisher-Yates shuffle with SecureRandom
        val deck = mutableListOf<PlayingCard>()
        for (s in suits) {
            for (r in 2..14) {
                if (s == queenSuit && r == QUEEN_RANK) continue
                deck.add(PlayingCard(s, r))
            }
        }
        for (i in deck.lastIndex downTo 1) {
            val j = randomInt(i + 1)
            val tmp = deck[i]
            deck[i] = deck[j]
            deck[j] = tmp
        }

        // Determine matching Queen slot preserving natural random length (4..maxVisualCards)
        // and aligning even/odd parity with preferredWinningSide when supplied.
        val naturalMatchIdx = deck.indexOfFirst { it.rank == QUEEN_RANK }
        val desiredParity = when (preferredWinningSide) {
            AndarBaharSide.ANDAR -> 0
            AndarBaharSide.BAHAR -> 1
            null -> if (naturalMatchIdx >= 0) naturalMatchIdx % 2 else randomInt(2)
        }
        val targetIdx = if (
            naturalMatchIdx in 3 until maxVisualCards &&
            (naturalMatchIdx % 2 == desiredParity)
        ) {
            naturalMatchIdx
        } else {
            val candidates = (3 until maxVisualCards).filter { it % 2 == desiredParity }
            candidates[randomInt(candidates.size)]
        }

        // Move any Queen cards before targetIdx past targetIdx so no early match flips the winning side
        for (i in 0 until targetIdx) {
            if (deck[i].rank == QUEEN_RANK) {
                val nonQueenIdx = (targetIdx + 1..deck.lastIndex).firstOrNull { deck[it].rank != QUEEN_RANK }
                if (nonQueenIdx != null) {
                    val tmp = deck[i]
                    deck[i] = deck[nonQueenIdx]
                    deck[nonQueenIdx] = tmp
                }
            }
        }
        // Place one Queen directly at targetIdx if not already there
        if (deck[targetIdx].rank != QUEEN_RANK) {
            val queenAfterIdx = (targetIdx + 1..deck.lastIndex).firstOrNull { deck[it].rank == QUEEN_RANK }
            if (queenAfterIdx != null) {
                val tmp = deck[targetIdx]
                deck[targetIdx] = deck[queenAfterIdx]
                deck[queenAfterIdx] = tmp
            }
        }
        val finalMatchIdx = targetIdx

        val steps = mutableListOf<AndarBaharDealtStep>()
        val andarCards = mutableListOf<PlayingCard>()
        val baharCards = mutableListOf<PlayingCard>()

        for (i in 0..finalMatchIdx) {
            val side = if (i % 2 == 0) AndarBaharSide.ANDAR else AndarBaharSide.BAHAR
            val card = deck[i]
            val isMatch = card.rank == QUEEN_RANK
            steps.add(AndarBaharDealtStep(i, side, card, isMatch))
            if (side == AndarBaharSide.ANDAR) andarCards.add(card) else baharCards.add(card)
            if (isMatch) break
        }

        val winningSide = steps.last().side
        val winningSideBets = buildSet {
            if (hasPair(andarCards)) add(AndarBaharSideBet.ANDAR_PAIR)
            if (hasPair(baharCards)) add(AndarBaharSideBet.BAHAR_PAIR)
            if (hasSequenceOfThree(andarCards)) add(AndarBaharSideBet.ANDAR_SEQUENCE)
            if (hasSequenceOfThree(baharCards)) add(AndarBaharSideBet.BAHAR_SEQUENCE)
        }

        return AndarBaharRoundPlan(
            centerQueenCard = centerQueen,
            steps = steps,
            winningSide = winningSide,
            winningSideBets = winningSideBets,
        )
    }

    fun hasPair(cards: List<PlayingCard>): Boolean {
        if (cards.size < 2) return false
        val seen = HashSet<Int>(cards.size)
        for (c in cards) {
            if (!seen.add(c.rank)) return true
        }
        return false
    }

    fun hasSequenceOfThree(cards: List<PlayingCard>): Boolean {
        if (cards.size < 3) return false
        val ranks = cards.map { it.rank }.toMutableSet()
        if (14 in ranks) ranks.add(1) // A-2-3 wheel sequence
        val sorted = ranks.sorted()
        var streak = 1
        for (i in 1 until sorted.size) {
            if (abs(sorted[i] - sorted[i - 1]) == 1) {
                streak += 1
                if (streak >= 3) return true
            } else {
                streak = 1
            }
        }
        return false
    }

    fun settleBets(
        plan: AndarBaharRoundPlan,
        andarBet: Long,
        baharBet: Long,
        sideBets: Map<AndarBaharSideBet, Long>,
    ): AndarBaharSettlement {
        val totalBet = andarBet + baharBet + sideBets.values.sum()
        var payout = 0L
        var mainWon = false

        if (plan.winningSide == AndarBaharSide.ANDAR && andarBet > 0L) {
            payout += andarBet * AndarBaharSide.ANDAR.payoutMultiplier
            mainWon = true
        }
        if (plan.winningSide == AndarBaharSide.BAHAR && baharBet > 0L) {
            payout += baharBet * AndarBaharSide.BAHAR.payoutMultiplier
            mainWon = true
        }

        val wonSideBets = mutableListOf<AndarBaharSideBet>()
        sideBets.forEach { (bet, amount) ->
            if (amount > 0L && bet in plan.winningSideBets) {
                payout += amount * bet.multiplier
                wonSideBets.add(bet)
            }
        }

        return AndarBaharSettlement(
            totalBet = totalBet,
            totalPayout = payout,
            mainSideWon = mainWon,
            wonSideBets = wonSideBets,
        )
    }

    fun formatCompactRupees(amount: Long): String {
        val safe = amount.coerceAtLeast(0L)
        return when {
            safe >= 10_000_000L -> String.format("₹%.1fCr", safe / 10_000_000.0)
            safe >= 100_000L -> String.format("₹%.1fL", safe / 100_000.0)
            else -> "₹%,d".format(safe)
        }
    }

    fun formatChipBadge(amount: Long): String {
        return when {
            amount >= 100_000L -> String.format("₹%.1fL", amount / 100_000.0)
            amount >= 1_000L && amount % 1_000L == 0L -> "₹${amount / 1_000L}K"
            amount >= 1_000L -> String.format("₹%.1fK", amount / 1_000.0)
            else -> "₹$amount"
        }
    }
}
