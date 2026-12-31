package com.example

import com.example.ui.diamond777.PukaarGameEngine
import com.example.ui.diamond777.SlotSymbol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PukaarGameEngineTest {

    @Test
    fun red777OnCenterPaylinePays5x() {
        val grid = listOf(
            listOf(SlotSymbol.GREEN_BAR, SlotSymbol.RED_7, SlotSymbol.BLUE_7),
            listOf(SlotSymbol.GOLD_BAR3, SlotSymbol.RED_7, SlotSymbol.GREEN_BAR),
            listOf(SlotSymbol.PURPLE_BAR2, SlotSymbol.RED_7, SlotSymbol.GOLD_BAR3),
        )
        val eval = PukaarGameEngine.evaluateGrid(grid, betAmount = 100L)
        assertEquals(500L, eval.winAmount)
        assertEquals("1ST LINE", eval.winningPaylineName)
        assertEquals("RED 777", eval.label)
        assertEquals(1, eval.multiplierApplied)
        assertFalse(eval.triggersRespin)
    }

    @Test
    fun red777WithCenter5xMultipliesBy5AndTriggersRespin() {
        val grid = listOf(
            listOf(SlotSymbol.GREEN_BAR, SlotSymbol.RED_7, SlotSymbol.BLUE_7),
            listOf(SlotSymbol.GOLD_BAR3, SlotSymbol.MULT_5X, SlotSymbol.GREEN_BAR),
            listOf(SlotSymbol.PURPLE_BAR2, SlotSymbol.RED_7, SlotSymbol.GOLD_BAR3),
        )
        val eval = PukaarGameEngine.evaluateGrid(grid, betAmount = 10L)
        assertEquals(250L, eval.winAmount) // 10 * 5 (Red 777) * 5 (5x)
        assertEquals(5, eval.multiplierApplied)
        assertTrue(eval.triggersRespin)
    }

    @Test
    fun blue777WithCenter2xOnDiagonalLinePays8x() {
        val grid = listOf(
            listOf(SlotSymbol.BLUE_7, SlotSymbol.GREEN_BAR, SlotSymbol.GOLD_BAR3),
            listOf(SlotSymbol.PURPLE_BAR2, SlotSymbol.MULT_2X, SlotSymbol.GREEN_BAR),
            listOf(SlotSymbol.GREEN_BAR, SlotSymbol.PURPLE_BAR2, SlotSymbol.BLUE_7),
        )
        val eval = PukaarGameEngine.evaluateGrid(grid, betAmount = 50L)
        assertEquals(400L, eval.winAmount) // 50 * 4 (Blue 777) * 2 (2x)
        assertEquals("4TH LINE", eval.winningPaylineName)
        assertTrue(eval.triggersRespin)
    }

    @Test
    fun noMatchingPaylinePaysZero() {
        val grid = listOf(
            listOf(SlotSymbol.RED_7, SlotSymbol.GREEN_BAR, SlotSymbol.BLUE_7),
            listOf(SlotSymbol.BLUE_7, SlotSymbol.GOLD_BAR3, SlotSymbol.GREEN_BAR),
            listOf(SlotSymbol.GREEN_BAR, SlotSymbol.RED_7, SlotSymbol.PURPLE_BAR2),
        )
        val eval = PukaarGameEngine.evaluateGrid(grid, betAmount = 100L)
        assertEquals(0L, eval.winAmount)
        assertEquals("NONE", eval.winningPaylineName)
    }

    @Test
    fun grossRevenueFormulaAndRtpAreExact() {
        val summary = PukaarGameEngine.summarizeRevenue(
            listOf(
                Triple(100L, 0L, "LOSS"),
                Triple(100L, 250L, "WIN"),
                Triple(50L, 0L, "LOSS"),
            ),
        )
        assertEquals(3, summary.totalSpins)
        assertEquals(1, summary.winSpins)
        assertEquals(2, summary.lossSpins)
        assertEquals(250L, summary.totalBets)
        assertEquals(250L, summary.totalPayouts)
        assertEquals(0L, summary.grossRevenue)
        assertEquals(100.0, summary.actualRtpPercent, 0.001)
    }

    @Test
    fun secureRandomGridAlwaysProducesValid3x3Dimensions() {
        repeat(50) {
            val grid = PukaarGameEngine.generateReelGrid(92.0)
            assertEquals(3, grid.size)
            assertTrue(grid.all { it.size == 3 })
            // Multipliers only appear on center reel (col 1)
            assertTrue(grid[0].none { it == SlotSymbol.MULT_2X || it == SlotSymbol.MULT_5X })
            assertTrue(grid[2].none { it == SlotSymbol.MULT_2X || it == SlotSymbol.MULT_5X })
        }
    }

    @Test
    fun cycleLogicHonorsAllFourBandsAndPersistsState() {
        repeat(20) {
            var state = PukaarGameEngine.createShuffledCycleState()
            val serialized = state.serialize()
            val parsed = PukaarGameEngine.WinLossCycleState.parse(serialized)
            assertEquals(state.spinCount, parsed.spinCount)
            assertEquals(state.winIndices, parsed.winIndices)

            val results = mutableListOf<Boolean>()
            repeat(50) {
                val (won, next) = PukaarGameEngine.nextSpinDecision(state)
                results.add(won)
                state = next
            }
            assertEquals(50, state.spinCount)
            assertEquals(1, results.subList(0, 4).count { it })   // Spins 1–4: 1 win, 3 loss
            assertEquals(1, results.subList(4, 10).count { it })  // Spins 5–10: 1 win, 5 loss
            assertEquals(1, results.subList(10, 20).count { it }) // Spins 11–20: 1 win, 9 loss
            assertEquals(3, results.subList(20, 50).count { it }) // Spins 21–50: 3 win, 27 loss
            assertEquals(6, results.count { it })
            assertEquals(44, results.count { !it })
        }
    }

    @Test
    fun ongoingSpinsFollow80Loss20WinDistribution() {
        var state = PukaarGameEngine.createShuffledCycleState().copy(spinCount = 50)
        var wins = 0
        val total = 2000
        repeat(total) {
            val (won, next) = PukaarGameEngine.nextSpinDecision(state, winRatePercent = 20)
            if (won) wins++
            state = next
        }
        val winRatio = wins.toDouble() / total.toDouble()
        assertTrue("Expected ~20% win ratio, got $winRatio", winRatio in 0.15..0.25)
    }

    @Test
    fun outcomeGridGeneratorsAlwaysMatchDecision() {
        repeat(100) {
            val winGrid = PukaarGameEngine.generateOutcomeGrid(shouldWin = true, targetRtpPercent = 92.0)
            val winEval = PukaarGameEngine.evaluateGrid(winGrid, betAmount = 10L)
            assertTrue("Expected winAmount > 0 for winning grid, got ${winEval.winAmount}", winEval.winAmount > 0L)

            val lossGrid = PukaarGameEngine.generateOutcomeGrid(shouldWin = false, targetRtpPercent = 92.0)
            val lossEval = PukaarGameEngine.evaluateGrid(lossGrid, betAmount = 10L)
            assertEquals("Expected winAmount == 0 for losing grid", 0L, lossEval.winAmount)
            assertFalse("Expected no free respin trigger on losing grid", lossEval.triggersRespin)
        }
    }

    @Test
    fun budgetedEngineGuarantees80PercentAdminProfitOver50And500Spins() {
        var state = PukaarGameEngine.createShuffledCycleState()
        var economy = PukaarGameEngine.EconomySnapshot()
        val bet = 10L

        repeat(50) {
            val (shouldWin, nextState) = PukaarGameEngine.nextSpinDecision(state)
            val grid = PukaarGameEngine.generateBudgetedOutcomeGrid(
                shouldWin = shouldWin,
                betAmount = bet,
                economy = economy,
            )
            val eval = PukaarGameEngine.evaluateGrid(grid, bet)
            economy = economy.copy(
                paidSpins = economy.paidSpins + 1,
                totalBets = economy.totalBets + bet,
                totalPayouts = economy.totalPayouts + eval.winAmount,
            )
            state = nextState
        }
        assertTrue("Expected <=20% payout after 50 spins, got ${economy.payoutPercent}%", economy.payoutPercent <= 20.001)
        assertTrue("Expected >=80% admin profit after 50 spins, got ${economy.adminProfitPercent}%", economy.adminProfitPercent >= 79.999)

        repeat(450) {
            val (shouldWin, nextState) = PukaarGameEngine.nextSpinDecision(state)
            val grid = PukaarGameEngine.generateBudgetedOutcomeGrid(
                shouldWin = shouldWin,
                betAmount = bet,
                economy = economy,
            )
            val eval = PukaarGameEngine.evaluateGrid(grid, bet)
            economy = economy.copy(
                paidSpins = economy.paidSpins + 1,
                totalBets = economy.totalBets + bet,
                totalPayouts = economy.totalPayouts + eval.winAmount,
            )
            state = nextState
        }
        assertEquals(5000L, economy.totalBets)
        assertTrue("Expected <=20% payout after 500 spins, got ${economy.payoutPercent}%", economy.payoutPercent <= 20.001)
        assertTrue("Expected >=80% admin profit after 500 spins, got ${economy.adminProfitPercent}%", economy.adminProfitPercent >= 79.999)
    }

    @Test
    fun budgetedEngineBlocksWinWhenPayoutAlreadyExceeds20Percent() {
        val overBudget = PukaarGameEngine.EconomySnapshot(
            paidSpins = 10,
            totalBets = 100L,
            totalPayouts = 35L,
        )
        assertEquals(0L, PukaarGameEngine.availablePayoutBudget(overBudget, incomingBet = 10L))
        repeat(20) {
            val grid = PukaarGameEngine.generateBudgetedOutcomeGrid(
                shouldWin = true,
                betAmount = 10L,
                economy = overBudget,
            )
            val eval = PukaarGameEngine.evaluateGrid(grid, 10L)
            assertEquals(0L, eval.winAmount)
            assertFalse(eval.triggersRespin)
        }
    }

    @Test
    fun playerStartingAt100NaturallyTrendsDownUnder8020Engine() {
        var balance = 100L
        var state = PukaarGameEngine.createShuffledCycleState()
        var economy = PukaarGameEngine.EconomySnapshot()
        val bet = 10L
        var spins = 0
        while (balance >= bet && spins < 50) {
            balance -= bet
            val (shouldWin, nextState) = PukaarGameEngine.nextSpinDecision(state)
            val grid = PukaarGameEngine.generateBudgetedOutcomeGrid(shouldWin, bet, economy)
            val eval = PukaarGameEngine.evaluateGrid(grid, bet)
            balance += eval.winAmount
            economy = economy.copy(
                paidSpins = economy.paidSpins + 1,
                totalBets = economy.totalBets + bet,
                totalPayouts = economy.totalPayouts + eval.winAmount,
            )
            state = nextState
            spins++
        }
        assertTrue("Expected user balance to trend below single bet under 80/20 engine, left=$balance", balance < bet)
        assertTrue("Expected admin profit >= 80%, got ${economy.adminProfitPercent}%", economy.adminProfitPercent >= 79.999)
    }
}
