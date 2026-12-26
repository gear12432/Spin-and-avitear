package com.example.ui.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CurrencyFormatter {
    private val indianLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()

    fun formatRupees(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(indianLocale).apply {
            maximumFractionDigits = 0
        }
        return "₹${formatter.format(amount)}"
    }

    fun formatTime(timestampMillis: Long): String {
        val formatter = SimpleDateFormat("dd MMM, hh:mm a", indianLocale)
        return formatter.format(Date(timestampMillis))
    }

    fun formatFullDateTime(timestampMillis: Long): String {
        val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", indianLocale)
        return formatter.format(Date(timestampMillis))
    }

    fun formatTransactionId(timestampMillis: Long): String {
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(timestampMillis))
        val suffix = ((timestampMillis / 100L) % 1000L).toString().padStart(3, '0')
        return "#WIN567-$datePart$suffix"
    }
}
