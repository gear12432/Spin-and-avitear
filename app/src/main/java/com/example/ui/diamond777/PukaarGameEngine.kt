package com.example.ui.diamond777

import androidx.compose.ui.graphics.Color
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * 3-reel × 5-payline slot machine engine for Pukaar (Diamond 777).
 * - Uses java.security.SecureRandom exclusively.
 * - Supports the tiered randomized cycle logic (1-4: 1 win, 5-10: 1 win, 11-20: 1 win, 21-50: 3 wins)
 *   plus ongoing 80% loss / 20% win random mode after spin 50.
 */
object PukaarGameEngine {

    private val secureRng = SecureRandom()

    val BET_STEPS: List<Long> = listOf(1L, 2L, 5L, 10L, 20L, 50L, 100L, 500L, 1000L)

    const val DEFAULT_RTP_PERCENT: Double = 92.0
    const val MIN_RTP_PERCENT: Double = 70.0
    const val MAX_RTP_PERCENT: Double = 98.0

    const val DEFAULT_WIN_RATE_PERCENT: Int = 20 // 20% win
    const val DEFAULT_LOSS_RATE_PERCENT: Int = 80 // 80% loss
    const val MAX_USER_PAYOUT_RATIO: Double = 0.20 // Max 20% cumulative payout budget
    const val ADMIN_PROFIT_TARGET_PERCENT: Double = 80.0 // 80% Admin gross revenue target
    const val CYCLE_LENGTH: Int = 50

    data class EconomySnapshot(
        val paidSpins: Int = 0,
        val totalBets: Long = 0L,
        val totalPayouts: Long = 0L,
    ) {
        val adminProfit: Long get() = totalBets - totalPayouts
        val payoutPercent: Double get() = if (totalBets > 0L) (totalPayouts * 100.0) / totalBets.toDouble() else 0.0
        val adminProfitPercent: Double get() = if (totalBets > 0L) (adminProfit * 100.0) / totalBets.toDouble() else 100.0
    }

    data class PaylineDef(
        val index: Int,
        val name: String,
        val rows: List<Int>,
        val color: Color,
    )

    val PAYLINES: List<PaylineDef> = listOf(
        PaylineDef(0, "4TH LINE", listOf(0, 1, 2), Color(0xFFD9531E)), // Diag ↘
        PaylineDef(1, "2ND LINE", listOf(0, 0, 0), Color(0xFF1D6CE0)), // Top
        PaylineDef(2, "1ST LINE", listOf(1, 1, 1), Color(0xFF1EA32E)), // Center
        PaylineDef(3, "3RD LINE", listOf(2, 2, 2), Color(0xFF9C1EC9)), // Bottom
        PaylineDef(4, "5TH LINE", listOf(2, 1, 0), Color(0xFFD12626)), // Diag ↗
    )

    data class PaytableEntry(
        val code: String,
        val label: String,
        val baseMultiplier: Double,
    )

    /** Predefined, transparent paytable shown in UI and rules. */
    val PAYTABLE: List<PaytableEntry> = listOf(
        PaytableEntry("ALL_MULT", "TRIPLE MULTIPLIER", 10.0),
        PaytableEntry("RED_777", "RED 777", 5.0),
        PaytableEntry("BLUE_777", "BLUE 777", 4.0),
        PaytableEntry("BAR_3", "TRIPLE BAR", 3.0),
        PaytableEntry("BAR_2", "DOUBLE BAR", 2.0),
        PaytableEntry("ANY_7", "ANY 3 7s", 2.0),
        PaytableEntry("BAR_1", "BAR WIN", 1.0),
        PaytableEntry("ANY_BAR", "ANY 3 BARs", 0.5),
    )

    data class SpinEvaluation(
        val winAmount: Long,
        val winningLineIndex: Int?,
        val winningPaylineName: String,
        val winningCells: Set<Pair<Int, Int>>, // (reelCol 0..2, row 0..2)
        val label: String,
        val triggersRespin: Boolean,
        val multiplierApplied: Int,
        val baseFactor: Double,
    )

    data class RevenueSummary(
        val totalSpins: Int,
        val winSpins: Int,
        val lossSpins: Int,
        val totalBets: Long,
        val totalPayouts: Long,
        val grossRevenue: Long,
        val actualRtpPercent: Double,
    )

    data class PeriodReport(
        val periodKey: String,
        val spins: Int,
        val totalBets: Long,
        val totalPayouts: Long,
        val grossRevenue: Long,
        val actualRtpPercent: Double,
    )

    fun newTransactionId(): String {
        val ts = System.currentTimeMillis()
        val rand = UUID.randomUUID().toString().replace("-", "").take(8).uppercase(Locale.US)
        return "PKR_${ts}_$rand"
    }

    /**
     * Adjusts reel symbol weights uniformly based on the disclosed global RTP setting (70%–98%).
     * Higher RTP slightly increases high-value/wild weights; lower RTP slightly favors lower symbols.
     * Applies equally to every single player — zero per-user targeting.
     */
    internal fun weightForSymbol(symbol: SlotSymbol, targetRtpPercent: Double): Int {
        val clampedRtp = targetRtpPercent.coerceIn(MIN_RTP_PERCENT, MAX_RTP_PERCENT)
        val delta = (clampedRtp - DEFAULT_RTP_PERCENT) / 100.0 // e.g. -0.22..+0.06
        val boostFactor = (1.0 + delta * 1.4).coerceIn(0.55, 1.35)
        val base = symbol.baseWeight.toDouble()
        val adjusted = when (symbol) {
            SlotSymbol.RED_7, SlotSymbol.BLUE_7, SlotSymbol.MULT_2X, SlotSymbol.MULT_5X -> base * boostFactor
            SlotSymbol.GOLD_BAR3 -> base * (1.0 + delta * 0.6)
            SlotSymbol.PURPLE_BAR2 -> base
            SlotSymbol.GREEN_BAR -> base * (1.0 - delta * 1.1)
        }
        return adjusted.toInt().coerceAtLeast(2)
    }

    internal fun pickWeightedSymbol(allowMultiplier: Boolean, targetRtpPercent: Double = DEFAULT_RTP_PERCENT): SlotSymbol {
        val pool = if (allowMultiplier) {
            SlotSymbol.entries
        } else {
            SlotSymbol.entries.filter { it != SlotSymbol.MULT_2X && it != SlotSymbol.MULT_5X }
        }
        val weights = pool.map { weightForSymbol(it, targetRtpPercent) }
        val totalWeight = weights.sum()
        var roll = secureRng.nextInt(totalWeight)
        for (i in pool.indices) {
            roll -= weights[i]
            if (roll < 0) return pool[i]
        }
        return SlotSymbol.GREEN_BAR
    }

    /** Generate a cryptographically secure 3×3 reel outcome grid. */
    internal fun generateReelGrid(targetRtpPercent: Double = DEFAULT_RTP_PERCENT): List<List<SlotSymbol>> {
        return List(3) { col ->
            List(3) { pickWeightedSymbol(allowMultiplier = col == 1, targetRtpPercent = targetRtpPercent) }
        }
    }

    /**
     * Tracks per-user randomized spin cycle state:
     * - Spins 1..4   (index 0..3):   1 random WIN, 3 LOSS
     * - Spins 5..10  (index 4..9):   1 random WIN, 5 LOSS
     * - Spins 11..20 (index 10..19): 1 random WIN, 9 LOSS
     * - Spins 21..50 (index 20..49): 3 random WIN, 27 LOSS
     * - Spins 51+    (index >= 50):  80% LOSS / 20% WIN (SecureRandom)
     */
    data class WinLossCycleState(
        val spinCount: Int,
        val winIndices: Set<Int>,
    ) {
        fun serialize(): String =
            "$spinCount|${winIndices.sorted().joinToString(",")}"

        companion object {
            fun parse(raw: String?, rng: SecureRandom = secureRng): WinLossCycleState {
                if (raw.isNullOrBlank()) return createShuffledCycleState(rng)
                val parts = raw.split("|")
                val count = parts.getOrNull(0)?.toIntOrNull()?.coerceAtLeast(0)
                    ?: return createShuffledCycleState(rng)
                val indices = parts.getOrNull(1)
                    ?.split(",")
                    ?.mapNotNull { it.toIntOrNull() }
                    ?.filter { it in 0 until CYCLE_LENGTH }
                    ?.toSet()
                    .orEmpty()
                return if (indices.size == 6) {
                    WinLossCycleState(spinCount = count, winIndices = indices)
                } else {
                    createShuffledCycleState(rng)
                }
            }
        }
    }

    private fun pickDistinctIndices(startInclusive: Int, endInclusive: Int, count: Int, rng: SecureRandom): Set<Int> {
        val pool = (startInclusive..endInclusive).toMutableList()
        val chosen = mutableSetOf<Int>()
        repeat(count.coerceAtMost(pool.size)) {
            val pickIdx = rng.nextInt(pool.size)
            chosen.add(pool.removeAt(pickIdx))
        }
        return chosen
    }

    fun createShuffledCycleState(rng: SecureRandom = secureRng): WinLossCycleState {
        val winners = buildSet {
            addAll(pickDistinctIndices(0, 3, 1, rng))    // Spins 1–4:  1 win, 3 losses
            addAll(pickDistinctIndices(4, 9, 1, rng))    // Spins 5–10: 1 win, 5 losses
            addAll(pickDistinctIndices(10, 19, 1, rng))  // Spins 11–20: 1 win, 9 losses
            addAll(pickDistinctIndices(20, 49, 3, rng))  // Spins 21–50: 3 wins, 27 losses
        }
        return WinLossCycleState(spinCount = 0, winIndices = winners)
    }

    /**
     * Advances the cycle state by one paid spin and returns (shouldWin, nextState).
     * Never exposes future win positions in UI.
     */
    fun nextSpinDecision(
        state: WinLossCycleState,
        winRatePercent: Int = DEFAULT_WIN_RATE_PERCENT,
        rng: SecureRandom = secureRng,
    ): Pair<Boolean, WinLossCycleState> {
        val currentIdx = state.spinCount
        val shouldWin = if (currentIdx < CYCLE_LENGTH) {
            currentIdx in state.winIndices
        } else {
            rng.nextInt(100) < winRatePercent.coerceIn(0, 100)
        }
        return shouldWin to state.copy(spinCount = currentIdx + 1)
    }

    /** Generates a 3x3 reel grid guaranteed to produce a winning payline. */
    internal fun generateWinningGrid(
        targetRtpPercent: Double = DEFAULT_RTP_PERCENT,
        rng: SecureRandom = secureRng,
    ): List<List<SlotSymbol>> {
        val grid = MutableList(3) {
            MutableList(3) {
                pickWeightedSymbol(allowMultiplier = false, targetRtpPercent = targetRtpPercent)
            }
        }
        val line = PAYLINES[rng.nextInt(PAYLINES.size)]
        val rtpBias = ((targetRtpPercent.coerceIn(MIN_RTP_PERCENT, MAX_RTP_PERCENT) - 70.0) / 28.0)
        val roll = rng.nextInt(100)
        val highBoost = (rtpBias * 14).toInt()
        val trio: List<SlotSymbol> = when {
            roll < 24 -> listOf(SlotSymbol.GREEN_BAR, SlotSymbol.PURPLE_BAR2, SlotSymbol.GOLD_BAR3).shuffled(rng)
            roll < 48 -> listOf(SlotSymbol.GREEN_BAR, SlotSymbol.GREEN_BAR, SlotSymbol.GREEN_BAR)
            roll < 66 -> listOf(SlotSymbol.PURPLE_BAR2, SlotSymbol.PURPLE_BAR2, SlotSymbol.PURPLE_BAR2)
            roll < 78 -> listOf(SlotSymbol.GOLD_BAR3, SlotSymbol.GOLD_BAR3, SlotSymbol.GOLD_BAR3)
            roll < 86 + (highBoost / 3) -> listOf(SlotSymbol.BLUE_7, SlotSymbol.BLUE_7, SlotSymbol.RED_7).shuffled(rng)
            roll < 92 + (highBoost / 2) -> listOf(SlotSymbol.BLUE_7, SlotSymbol.BLUE_7, SlotSymbol.BLUE_7)
            else -> listOf(SlotSymbol.RED_7, SlotSymbol.RED_7, SlotSymbol.RED_7)
        }
        val useMult = rng.nextInt(100) < (14 + highBoost.coerceAtLeast(0))
        val centerSym = if (useMult) {
            if (rng.nextInt(100) < 25) SlotSymbol.MULT_5X else SlotSymbol.MULT_2X
        } else {
            trio[1]
        }
        grid[0][line.rows[0]] = trio[0]
        grid[1][line.rows[1]] = centerSym
        grid[2][line.rows[2]] = trio[2]
        return grid.map { it.toList() }
    }

    /** Generates a 3x3 reel grid guaranteed to lose across all 5 paylines with no respin trigger. */
    internal fun generateLosingGrid(targetRtpPercent: Double = DEFAULT_RTP_PERCENT): List<List<SlotSymbol>> {
        repeat(120) {
            val candidate = List(3) {
                List(3) { pickWeightedSymbol(allowMultiplier = false, targetRtpPercent = targetRtpPercent) }
            }
            val eval = evaluateGrid(candidate, 100L)
            if (eval.winAmount == 0L && !eval.triggersRespin) {
                return candidate
            }
        }
        // Guaranteed 0-win fallback across all 5 paylines
        return listOf(
            listOf(SlotSymbol.RED_7, SlotSymbol.BLUE_7, SlotSymbol.GREEN_BAR),
            listOf(SlotSymbol.GREEN_BAR, SlotSymbol.GOLD_BAR3, SlotSymbol.RED_7),
            listOf(SlotSymbol.BLUE_7, SlotSymbol.PURPLE_BAR2, SlotSymbol.BLUE_7),
        )
    }

    /** Generates either a winning or losing 3x3 outcome grid matching the cycle decision. */
    internal fun generateOutcomeGrid(
        shouldWin: Boolean,
        targetRtpPercent: Double = DEFAULT_RTP_PERCENT,
    ): List<List<SlotSymbol>> =
        if (shouldWin) generateWinningGrid(targetRtpPercent) else generateLosingGrid(targetRtpPercent)

    /**
     * Computes remaining cumulative user payout budget under the Firestore 80% Admin Profit / 20% User Payout model.
     * Example: if totalBets + incomingBet = ₹100 and totalPayouts = ₹10, max cumulative payout = ₹20, remaining budget = ₹10.
     */
    fun availablePayoutBudget(
        economy: EconomySnapshot,
        incomingBet: Long,
        maxPayoutRatio: Double = MAX_USER_PAYOUT_RATIO,
    ): Long {
        val nextTotalBets = (economy.totalBets + incomingBet.coerceAtLeast(0L)).coerceAtLeast(0L)
        val maxCumulativePayout = kotlin.math.floor(nextTotalBets.toDouble() * maxPayoutRatio.coerceIn(0.0, 1.0)).toLong()
        return (maxCumulativePayout - economy.totalPayouts).coerceAtLeast(0L)
    }

    /**
     * Generates a 3x3 grid that strictly obeys BOTH:
     * 1) The 4-band randomized win/loss cycle (1-4: 1 win, 5-10: 1 win, 11-20: 1 win, 21-50: 3 wins, 51+: 80% loss / 20% win).
     * 2) The Firestore 80% Admin Profit / 20% User Payout cumulative budget so payouts never push house revenue below 80%.
     */
    internal fun generateBudgetedOutcomeGrid(
        shouldWin: Boolean,
        betAmount: Long,
        economy: EconomySnapshot,
        targetRtpPercent: Double = DEFAULT_RTP_PERCENT,
        maxPayoutRatio: Double = MAX_USER_PAYOUT_RATIO,
        rng: SecureRandom = secureRng,
    ): List<List<SlotSymbol>> {
        if (!shouldWin || betAmount <= 0L) {
            return generateLosingGrid(targetRtpPercent)
        }
        val budget = availablePayoutBudget(economy, betAmount, maxPayoutRatio)
        val minPossibleWin = (betAmount * 0.5).toLong().coerceAtLeast(1L)
        if (budget < minPossibleWin) {
            return generateLosingGrid(targetRtpPercent)
        }

        val candidates: List<Pair<Double, () -> List<SlotSymbol>>> = listOf(
            0.5 to { listOf(SlotSymbol.GREEN_BAR, SlotSymbol.PURPLE_BAR2, SlotSymbol.GOLD_BAR3).shuffled(rng) },
            1.0 to { listOf(SlotSymbol.GREEN_BAR, SlotSymbol.GREEN_BAR, SlotSymbol.GREEN_BAR) },
            2.0 to { listOf(SlotSymbol.PURPLE_BAR2, SlotSymbol.PURPLE_BAR2, SlotSymbol.PURPLE_BAR2) },
            2.0 to { listOf(SlotSymbol.BLUE_7, SlotSymbol.BLUE_7, SlotSymbol.RED_7).shuffled(rng) },
            3.0 to { listOf(SlotSymbol.GOLD_BAR3, SlotSymbol.GOLD_BAR3, SlotSymbol.GOLD_BAR3) },
            4.0 to { listOf(SlotSymbol.BLUE_7, SlotSymbol.BLUE_7, SlotSymbol.BLUE_7) },
            5.0 to { listOf(SlotSymbol.RED_7, SlotSymbol.RED_7, SlotSymbol.RED_7) },
        )

        val affordable = candidates.filter { (factor, _) ->
            val payout = (betAmount * factor).toLong().coerceAtLeast(1L)
            payout <= budget
        }
        if (affordable.isEmpty()) {
            return generateLosingGrid(targetRtpPercent)
        }

        val guaranteedLoseBase = listOf(
            listOf(SlotSymbol.RED_7, SlotSymbol.BLUE_7, SlotSymbol.GREEN_BAR),
            listOf(SlotSymbol.GREEN_BAR, SlotSymbol.GOLD_BAR3, SlotSymbol.RED_7),
            listOf(SlotSymbol.BLUE_7, SlotSymbol.PURPLE_BAR2, SlotSymbol.BLUE_7),
        )

        // Try random fillers first so reels look varied and natural, while strictly enforcing winAmount <= budget
        repeat(40) {
            val pick = affordable[rng.nextInt(affordable.size)]
            val trio = pick.second()
            val line = PAYLINES[rng.nextInt(PAYLINES.size)]
            val grid = MutableList(3) {
                MutableList(3) { pickWeightedSymbol(allowMultiplier = false, targetRtpPercent = targetRtpPercent) }
            }
            grid[0][line.rows[0]] = trio[0]
            grid[1][line.rows[1]] = trio[1]
            grid[2][line.rows[2]] = trio[2]
            val candidate = grid.map { it.toList() }
            val eval = evaluateGrid(candidate, betAmount)
            if (eval.winAmount in 1L..budget && !eval.triggersRespin) {
                return candidate
            }
        }

        // Safe fallback using low-value winning trio on guaranteed-loss background
        val lowestTrio = affordable.first().second()
        val line = PAYLINES[2] // center line
        val safeGrid = guaranteedLoseBase.map { it.toMutableList() }.toMutableList()
        safeGrid[0][line.rows[0]] = lowestTrio[0]
        safeGrid[1][line.rows[1]] = lowestTrio[1]
        safeGrid[2][line.rows[2]] = lowestTrio[2]
        val finalSafe = safeGrid.map { it.toList() }
        val safeEval = evaluateGrid(finalSafe, betAmount)
        return if (safeEval.winAmount in 1L..budget) finalSafe else generateLosingGrid(targetRtpPercent)
    }

    /** Evaluate all 5 paylines against the transparent paytable and multiplier symbols. */
    internal fun evaluateGrid(grid: List<List<SlotSymbol>>, betAmount: Long): SpinEvaluation {
        require(grid.size == 3 && grid.all { it.size == 3 }) { "Reel grid must be 3x3." }
        require(betAmount >= 0L) { "Bet amount must be non-negative." }

        val centerMid = grid[1][1]
        val centerMult = when (centerMid) {
            SlotSymbol.MULT_5X -> 5
            SlotSymbol.MULT_2X -> 2
            else -> 1
        }

        fun isWildMult(s: SlotSymbol) = s == SlotSymbol.MULT_2X || s == SlotSymbol.MULT_5X
        fun isSeven(s: SlotSymbol) = s == SlotSymbol.RED_7 || s == SlotSymbol.BLUE_7 || isWildMult(s)
        fun isBar(s: SlotSymbol) =
            s == SlotSymbol.GOLD_BAR3 || s == SlotSymbol.PURPLE_BAR2 || s == SlotSymbol.GREEN_BAR || isWildMult(s)

        var bestPayout = 0.0
        var bestLine: PaylineDef? = null
        var bestCells: Set<Pair<Int, Int>> = emptySet()
        var bestLabel = ""
        var bestBaseFactor = 0.0
        var bestMultApplied = 1

        for (line in PAYLINES) {
            val s0 = grid[0][line.rows[0]]
            val s1 = grid[1][line.rows[1]]
            val s2 = grid[2][line.rows[2]]
            val trio = listOf(s0, s1, s2)
            val nonWild = trio.filterNot(::isWildMult)
            val multBoost = when {
                SlotSymbol.MULT_5X in trio -> 5
                SlotSymbol.MULT_2X in trio -> 2
                else -> 1
            }

            val baseFactor = when {
                nonWild.isEmpty() -> 10.0
                nonWild.all { it == SlotSymbol.RED_7 } -> 5.0
                nonWild.all { it == SlotSymbol.BLUE_7 } -> 4.0
                nonWild.all { it == SlotSymbol.GOLD_BAR3 } -> 3.0
                nonWild.all { it == SlotSymbol.PURPLE_BAR2 } -> 2.0
                nonWild.all { it == SlotSymbol.GREEN_BAR } -> 1.0
                trio.all(::isSeven) -> 2.0
                trio.all(::isBar) -> 0.5
                else -> 0.0
            }

            val payout = betAmount * baseFactor * multBoost
            if (payout > bestPayout) {
                bestPayout = payout
                bestLine = line
                bestCells = setOf(0 to line.rows[0], 1 to line.rows[1], 2 to line.rows[2])
                bestBaseFactor = baseFactor
                bestMultApplied = multBoost
                bestLabel = when {
                    nonWild.isEmpty() -> "TRIPLE MULTIPLIER"
                    baseFactor >= 5.0 -> "RED 777"
                    baseFactor >= 4.0 -> "BLUE 777"
                    baseFactor >= 3.0 -> "TRIPLE BAR"
                    baseFactor >= 2.0 -> if (trio.all(::isSeven)) "ANY 777" else "DOUBLE BAR"
                    baseFactor >= 1.0 -> "BAR WIN"
                    else -> "ANY BAR"
                }
            }
        }

        val winLong = bestPayout.toLong().coerceAtLeast(if (bestPayout > 0.0) 1L else 0L)
        return SpinEvaluation(
            winAmount = winLong,
            winningLineIndex = bestLine?.index,
            winningPaylineName = bestLine?.name ?: "NONE",
            winningCells = bestCells,
            label = bestLabel,
            triggersRespin = centerMult > 1,
            multiplierApplied = if (bestLine != null) bestMultApplied else centerMult,
            baseFactor = bestBaseFactor,
        )
    }

    /** Serialize 3x3 reel grid deterministically for immutable spin audit history. */
    internal fun encodeGrid(grid: List<List<SlotSymbol>>): String =
        grid.joinToString("|") { col -> col.joinToString(",") { it.id } }

    fun summarizeRevenue(
        spins: List<Triple<Long, Long, String>>, // (betAmount, winAmount, status)
    ): RevenueSummary {
        var totalBets = 0L
        var totalPayouts = 0L
        var winCount = 0
        var lossCount = 0
        for ((bet, win, status) in spins) {
            totalBets += bet
            totalPayouts += win
            if (status == "WIN" || win > 0L) winCount++ else lossCount++
        }
        val gross = totalBets - totalPayouts
        val actualRtp = if (totalBets > 0L) (totalPayouts.toDouble() / totalBets.toDouble()) * 100.0 else 0.0
        return RevenueSummary(
            totalSpins = spins.size,
            winSpins = winCount,
            lossSpins = lossCount,
            totalBets = totalBets,
            totalPayouts = totalPayouts,
            grossRevenue = gross,
            actualRtpPercent = actualRtp,
        )
    }

    fun groupByPeriod(
        records: List<Triple<Long, Long, Long>>, // (timestampMillis, betAmount, winAmount)
        daily: Boolean,
    ): List<PeriodReport> {
        val pattern = if (daily) "yyyy-MM-dd" else "yyyy-MM"
        val fmt = SimpleDateFormat(pattern, Locale.US)
        return records
            .groupBy { (ts, _, _) -> fmt.format(Date(if (ts > 0L) ts else System.currentTimeMillis())) }
            .entries
            .sortedByDescending { it.key }
            .map { (period, rows) ->
                val bets = rows.sumOf { it.second }
                val payouts = rows.sumOf { it.third }
                val gross = bets - payouts
                val rtp = if (bets > 0L) (payouts.toDouble() / bets.toDouble()) * 100.0 else 0.0
                PeriodReport(
                    periodKey = period,
                    spins = rows.size,
                    totalBets = bets,
                    totalPayouts = payouts,
                    grossRevenue = gross,
                    actualRtpPercent = rtp,
                )
            }
    }
}
