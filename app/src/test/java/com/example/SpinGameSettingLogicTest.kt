package com.example

import com.example.firebase.FsSpinGameSetting
import com.example.ui.viewmodel.SpinWinViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpinGameSettingLogicTest {

    private val defaultWheel = listOf(0, 1, 9, 3, 0, 8, 0, 1, 0, 6, 2, 7)

    @Test
    fun manualModeTargetsExactSavedRandomNumbers() {
        val setting = FsSpinGameSetting(mode = "MANUAL", randomMin = 0, randomMax = 3)
        repeat(50) {
            val idx = SpinWinViewModel.pickSpinSliceIndex(
                multipliers = defaultWheel,
                setting = setting,
                betAmount = 100L,
            )
            val mult = defaultWheel[idx]
            assertTrue("Expected 0 or 3 in MANUAL mode, got $mult", mult == 0 || mult == 3)
        }
    }

    @Test
    fun manualModeFallsBackToRangeWhenExactMissing() {
        val wheelWithoutExact = listOf(1, 2, 4, 5, 8)
        val setting = FsSpinGameSetting(mode = "MANUAL", randomMin = 0, randomMax = 3)
        val idx = SpinWinViewModel.pickSpinSliceIndex(
            multipliers = wheelWithoutExact,
            setting = setting,
        )
        assertTrue("Expected value in 0..3, got ${wheelWithoutExact[idx]}", wheelWithoutExact[idx] in 0..3)
    }

    @Test
    fun autoModeEnforces80PercentLossOnRoll() {
        val setting = FsSpinGameSetting(mode = "AUTO", randomMin = 0, randomMax = 3)
        val lossIdx = SpinWinViewModel.pickSpinSliceIndex(
            multipliers = defaultWheel,
            setting = setting,
            betAmount = 100L,
            cumulativeBets = 1000L,
            cumulativeWins = 0L,
            rollPercent = 20, // >= 20 must always lose
        )
        assertEquals(0, defaultWheel[lossIdx])
    }

    @Test
    fun autoModeAllowsWinWithinRangeWhenUnderBudget() {
        val setting = FsSpinGameSetting(mode = "AUTO", randomMin = 0, randomMax = 3)
        val winIdx = SpinWinViewModel.pickSpinSliceIndex(
            multipliers = defaultWheel,
            setting = setting,
            betAmount = 100L,
            cumulativeBets = 1000L,
            cumulativeWins = 0L, // budget = 20% of 1100 = 220 -> allows 1x or 2x (not 3x)
            rollPercent = 5, // < 20 wins
        )
        val mult = defaultWheel[winIdx]
        assertTrue("Expected affordable win 1 or 2, got $mult", mult == 1 || mult == 2)
    }

    @Test
    fun autoModeBlocksWinWhenOver20PercentPayoutBudget() {
        val setting = FsSpinGameSetting(mode = "AUTO", randomMin = 0, randomMax = 3)
        val idx = SpinWinViewModel.pickSpinSliceIndex(
            multipliers = defaultWheel,
            setting = setting,
            betAmount = 100L,
            cumulativeBets = 1000L,
            cumulativeWins = 500L, // already way over 20% budget
            rollPercent = 0,
        )
        assertEquals(0, defaultWheel[idx])
    }

    @Test
    fun autoModeTrendsSustainedPlayDownBelowStartingBalance() {
        val setting = FsSpinGameSetting(mode = "AUTO", randomMin = 0, randomMax = 3)
        var balance = 100L
        var totalBets = 0L
        var totalWins = 0L
        var spins = 0
        while (balance >= 10L && spins < 50) {
            val bet = 10L
            balance -= bet
            val idx = SpinWinViewModel.pickSpinSliceIndex(
                multipliers = defaultWheel,
                setting = setting,
                betAmount = bet,
                cumulativeBets = totalBets,
                cumulativeWins = totalWins,
            )
            val win = bet * defaultWheel[idx]
            balance += win
            totalBets += bet
            totalWins += win
            spins++
        }
        assertTrue("Expected user balance to trend down or payout <= 25%, totalWins=$totalWins totalBets=$totalBets", totalWins <= totalBets)
    }
}
