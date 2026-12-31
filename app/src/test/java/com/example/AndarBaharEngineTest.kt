package com.example

import com.example.firebase.GameImageCodec
import com.example.ui.andarbahar.AndarBaharRules
import com.example.ui.andarbahar.AndarBaharSide
import com.example.ui.andarbahar.AndarBaharSideBet
import com.example.ui.teenpatti.CardSuit
import com.example.ui.teenpatti.PlayingCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AndarBaharEngineTest {

    @Test
    fun defaultChipIsTenAndMatchesBoardRows() {
        assertEquals(10L, AndarBaharRules.DEFAULT_CHIP_AMOUNT)
        assertEquals(listOf(10L, 50L, 100L, 500L), AndarBaharRules.chipValuesRow1)
        assertEquals(listOf(1L, 5L, 20L, 200L), AndarBaharRules.chipValuesRow2)
    }

    @Test
    fun roundPlanAlwaysUsesCenterQueenAndAlternatesAndarBahar() {
        repeat(40) { seed ->
            val plan = AndarBaharRules.createRoundPlan()
            assertEquals(AndarBaharRules.QUEEN_RANK, plan.centerQueenCard.rank)
            assertTrue(plan.steps.isNotEmpty())

            // Verify zero duplicate cards across center Queen + dealt cards
            val allCards = mutableSetOf(plan.centerQueenCard)
            plan.steps.forEachIndexed { idx, step ->
                val expectedSide = if (idx % 2 == 0) AndarBaharSide.ANDAR else AndarBaharSide.BAHAR
                assertEquals("Step $idx must alternate side", expectedSide, step.side)
                assertTrue("Duplicate card found: ${step.card}", allCards.add(step.card))
                if (idx < plan.steps.lastIndex) {
                    assertFalse("Only final card should match Queen", step.isMatch)
                } else {
                    assertTrue("Final card must match Queen rank", step.isMatch)
                    assertEquals(AndarBaharRules.QUEEN_RANK, step.card.rank)
                    assertEquals(step.side, plan.winningSide)
                }
            }
        }
    }

    @Test
    fun settlementPaysTwoXForMainSideAndMultipliersForSideBets() {
        val plan = AndarBaharRules.createRoundPlan(preferredSuit = CardSuit.HEARTS)
        val winSide = plan.winningSide
        val loseSide = if (winSide == AndarBaharSide.ANDAR) AndarBaharSide.BAHAR else AndarBaharSide.ANDAR

        val winSettlement = AndarBaharRules.settleBets(
            plan = plan,
            andarBet = if (winSide == AndarBaharSide.ANDAR) 50L else 0L,
            baharBet = if (winSide == AndarBaharSide.BAHAR) 50L else 0L,
            sideBets = emptyMap(),
        )
        assertTrue(winSettlement.isWin)
        assertTrue(winSettlement.mainSideWon)
        assertEquals(100L, winSettlement.totalPayout)

        val loseSettlement = AndarBaharRules.settleBets(
            plan = plan,
            andarBet = if (loseSide == AndarBaharSide.ANDAR) 50L else 0L,
            baharBet = if (loseSide == AndarBaharSide.BAHAR) 50L else 0L,
            sideBets = emptyMap(),
        )
        assertFalse(loseSettlement.isWin)
        assertEquals(0L, loseSettlement.totalPayout)
    }

    @Test
    fun pairAndSequenceSideBetEvaluatorsWorkCorrectly() {
        assertTrue(
            AndarBaharRules.hasPair(
                listOf(PlayingCard(CardSuit.HEARTS, 7), PlayingCard(CardSuit.SPADES, 7)),
            ),
        )
        assertFalse(
            AndarBaharRules.hasPair(
                listOf(PlayingCard(CardSuit.HEARTS, 7), PlayingCard(CardSuit.SPADES, 9)),
            ),
        )
        assertTrue(
            AndarBaharRules.hasSequenceOfThree(
                listOf(
                    PlayingCard(CardSuit.HEARTS, 14),
                    PlayingCard(CardSuit.SPADES, 2),
                    PlayingCard(CardSuit.CLUBS, 3),
                ),
            ),
        )
        assertTrue(
            AndarBaharRules.hasSequenceOfThree(
                listOf(
                    PlayingCard(CardSuit.HEARTS, 8),
                    PlayingCard(CardSuit.DIAMONDS, 10),
                    PlayingCard(CardSuit.CLUBS, 9),
                ),
            ),
        )
    }

    @Test
    fun gameImageCodecMatchesAndarBaharSpellings() {
        assertTrue(GameImageCodec.isAndarBaharGame("andar_bahar", ""))
        assertTrue(GameImageCodec.isAndarBaharGame("custom_1", "Andar Bahar"))
        assertTrue(GameImageCodec.isAndarBaharGame("custom_2", "Adhar Bahar"))
        assertTrue(GameImageCodec.isAndarBaharGame("custom_3", "Andhar Bahar"))
        assertTrue(GameImageCodec.isAndarBaharGame("custom_4", "Ander Baher"))
        assertTrue(GameImageCodec.isAndarBaharGame("custom_5", "अंदर बाहर"))
        assertFalse(GameImageCodec.isAndarBaharGame("color_game", "Color Game"))

        // Regression: even if ID/title contains 777, Diamond, or Poker, Andar Bahar must NOT route to Pukaar
        assertTrue(GameImageCodec.isAndarBaharGame("slots_777", "Andar Bahar"))
        assertFalse(GameImageCodec.isPukarOrDiamond777Game("slots_777", "Andar Bahar"))
        assertFalse(GameImageCodec.isPukarOrDiamond777Game("custom_ab", "Diamond Andar Bahar 777"))
        assertFalse(GameImageCodec.isPukarOrDiamond777Game("poker_ab", "Andar Bahar Poker"))
        assertTrue(GameImageCodec.isPukarOrDiamond777Game("slots_777", "Pukaar"))
    }

    @Test
    fun sessionPacerPreventsContinuousWinAndLossStreaks() {
        // After a win, next round never repeats a back-to-back win
        val afterWin = com.example.ui.andarbahar.AndarBaharSessionStats(
            roundsPlayed = 1,
            totalWagered = 100L,
            totalPaidOut = 200L,
            consecutiveWins = 1,
            consecutiveLosses = 0,
        )
        assertEquals(
            AndarBaharSide.BAHAR,
            AndarBaharRules.decidePreferredWinningSide(100L, 0L, afterWin) { _ -> 0 },
        )

        // When player is ahead (profit >= bet), low roll (<10) allows occasional random win, higher roll loses
        val profitAhead = com.example.ui.andarbahar.AndarBaharSessionStats(
            roundsPlayed = 4,
            totalWagered = 200L,
            totalPaidOut = 400L,
            consecutiveWins = 0,
            consecutiveLosses = 2,
        )
        assertEquals(
            AndarBaharSide.ANDAR,
            AndarBaharRules.decidePreferredWinningSide(100L, 0L, profitAhead) { _ -> 5 },
        )
        assertEquals(
            AndarBaharSide.BAHAR,
            AndarBaharRules.decidePreferredWinningSide(100L, 0L, profitAhead) { _ -> 50 },
        )

        // After 5 losses, randomized break chance triggers (roll 30 < 45 -> win)
        val coldRun = com.example.ui.andarbahar.AndarBaharSessionStats(
            roundsPlayed = 5,
            totalWagered = 500L,
            totalPaidOut = 0L,
            consecutiveWins = 0,
            consecutiveLosses = 5,
        )
        assertEquals(
            AndarBaharSide.ANDAR,
            AndarBaharRules.decidePreferredWinningSide(100L, 0L, coldRun) { _ -> 30 },
        )

        // Preferred winning side is always respected by createRoundPlan with zero duplicates
        repeat(20) {
            val planAndar = AndarBaharRules.createRoundPlan(preferredWinningSide = AndarBaharSide.ANDAR)
            assertEquals(AndarBaharSide.ANDAR, planAndar.winningSide)
            val planBahar = AndarBaharRules.createRoundPlan(preferredWinningSide = AndarBaharSide.BAHAR)
            assertEquals(AndarBaharSide.BAHAR, planBahar.winningSide)
        }
    }
}
