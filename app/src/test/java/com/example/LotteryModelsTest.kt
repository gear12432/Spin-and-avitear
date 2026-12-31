package com.example

import com.example.firebase.GameImageCodec
import com.example.ui.lottery.LotteryCatalog
import com.example.ui.lottery.LotteryDrawSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LotteryModelsTest {

    @Test
    fun slotsOrderMatchesReferenceTabs() {
        assertEquals(
            listOf(LotteryDrawSlot.MORNING, LotteryDrawSlot.NIGHT, LotteryDrawSlot.EVENING),
            LotteryDrawSlot.entries,
        )
    }

    @Test
    fun eachSlotReturnsSixUniqueTickets() {
        LotteryDrawSlot.entries.forEach { slot ->
            val tickets = LotteryCatalog.ticketsForSlot(slot, "12/03/2026")
            assertEquals(6, tickets.size)
            assertEquals(6, tickets.map { it.ticketNumber }.toSet().size)
            assertTrue(tickets.all { it.entryPrice > 0L && it.prizeAmount >= it.entryPrice })
        }
    }

    @Test
    fun formatCountdownFormatsHoursMinutesSeconds() {
        assertEquals("00:00:00", LotteryCatalog.formatCountdown(0L))
        assertEquals("00:00:00", LotteryCatalog.formatCountdown(-5L))
        assertEquals("00:12:45", LotteryCatalog.formatCountdown(12L * 60L + 45L))
        assertEquals("01:20:00", LotteryCatalog.formatCountdown(1L * 3600L + 20L * 60L))
    }

    @Test
    fun lotteryMatcherTakesPriorityOverPukaar777() {
        assertTrue(GameImageCodec.isLotteryGame("lottery_game", "Family Lottery"))
        assertTrue(GameImageCodec.isLotteryGame("custom_1", "Lottery 777"))
        assertTrue(GameImageCodec.isLotteryGame("lotto_id", "लॉटरी"))
        assertTrue(GameImageCodec.isLotteryGame("custom_2", "লটারি"))
        assertTrue(GameImageCodec.isLotteryGame("custom_3", "Lottry"))
        assertTrue(GameImageCodec.isLotteryGame("custom_4", "Lotery"))
        assertTrue(GameImageCodec.isLotteryGame("custom_5", "Lattery"))
        assertTrue(GameImageCodec.isLotteryGame("jono_jammer", "LOTTАREY".replace('А', 'A')))
        assertTrue(GameImageCodec.isLotteryGame("jono_jammer", "LOTTAREY"))
        assertTrue(GameImageCodec.isLotteryGame("my_lotarey_game", "Lotarey"))
        assertTrue(GameImageCodec.isLotteryGame("custom_7", "Lotterey"))
        assertTrue(GameImageCodec.isLotteryGame("spin_game", "Lottery"))
        assertTrue(GameImageCodec.isLotteryGame("custom_6", "Jackpot", "Lotto"))
        assertFalse(GameImageCodec.isLotteryGame("lotus_game", "Lotus Game", "Fish"))
        assertFalse(GameImageCodec.isLotteryGame("spin_game", "Spin Game", "Wheel"))
        assertFalse(GameImageCodec.isLotteryGame("jono_jammer", "Jono Jammer", "Slots"))
        assertFalse(GameImageCodec.isPukarOrDiamond777Game("custom_1", "Lottery 777"))
        assertFalse(GameImageCodec.isTeenPattiGame("lottery_3_patti", "Lottery 3 Patti"))
        assertEquals("lottery_game", GameImageCodec.canonicalGameId("family_lottery"))
        assertEquals("lottery_game", GameImageCodec.canonicalGameId("lottarey"))
    }
}
