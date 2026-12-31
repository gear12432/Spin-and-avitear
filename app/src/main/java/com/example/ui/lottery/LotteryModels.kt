package com.example.ui.lottery

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LotteryDrawSlot(
    val label: String,
    val drawTimeText: String,
    val baseCountdownSeconds: Long,
) {
    MORNING("Morning", "09:00 AM", 12L * 60L + 45L),
    NIGHT("Night", "08:00 PM", 1L * 3600L + 20L * 60L),
    EVENING("Evening", "05:00 PM", 45L * 60L + 10L),
}

data class LotteryTicketOffer(
    val id: String,
    val slot: LotteryDrawSlot,
    val brandTitle: String,
    val prizeAmount: Long,
    val entryPrice: Long,
    val ticketNumber: String,
    val drawDateLabel: String,
    val initialCountdownSeconds: Long,
)

data class PurchasedLotteryTicket(
    val ticketNumber: String,
    val slotLabel: String,
    val entryPrice: Long,
    val prizeAmount: Long,
    val drawDateLabel: String,
    val purchasedAtMs: Long = System.currentTimeMillis(),
)

object LotteryCatalog {

    fun currentDateShort(): String =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

    fun currentDatePretty(): String =
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

    fun ticketsForSlot(
        slot: LotteryDrawSlot,
        dateLabel: String = currentDateShort(),
    ): List<LotteryTicketOffer> {
        val (prefix, prizes, entries, offsets) = when (slot) {
            LotteryDrawSlot.MORNING -> Quad(
                "5465 5096",
                listOf(10_000L, 10_000L, 15_000L, 15_000L, 25_000L, 50_000L),
                listOf(10L, 20L, 50L, 100L, 200L, 500L),
                listOf(765L, 1530L, 2295L, 3020L, 3910L, 4800L),
            )
            LotteryDrawSlot.NIGHT -> Quad(
                "8842 9104",
                listOf(10_000L, 20_000L, 25_000L, 30_000L, 50_000L, 100_000L),
                listOf(20L, 50L, 100L, 200L, 500L, 1_000L),
                listOf(1240L, 1980L, 2610L, 3550L, 4290L, 5400L),
            )
            LotteryDrawSlot.EVENING -> Quad(
                "6720 3381",
                listOf(10_000L, 12_000L, 15_000L, 20_000L, 35_000L, 75_000L),
                listOf(10L, 30L, 50L, 100L, 250L, 500L),
                listOf(920L, 1690L, 2400L, 3180L, 4050L, 5020L),
            )
        }
        return (0 until 6).map { idx ->
            LotteryTicketOffer(
                id = "${slot.name.lowercase()}_$idx",
                slot = slot,
                brandTitle = "Spin 567",
                prizeAmount = prizes[idx],
                entryPrice = entries[idx],
                ticketNumber = "$prefix${45 + idx}",
                drawDateLabel = dateLabel,
                initialCountdownSeconds = offsets[idx],
            )
        }
    }

    fun formatCountdown(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val h = safe / 3600L
        val m = (safe % 3600L) / 60L
        val s = safe % 60L
        return String.format("%02d:%02d:%02d", h, m, s)
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
