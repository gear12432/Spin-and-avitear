package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet_state")
data class WalletEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val currentBalance: Long = DEFAULT_STARTING_BALANCE,
    val winBalance: Long = 0L,
    val totalSpins: Int = 0,
    val highestWin: Long = 0L,
    val hapticsEnabled: Boolean = true,
) {
    companion object {
        const val SINGLETON_ID = 1
        const val DEFAULT_STARTING_BALANCE = 1000L
    }
}

enum class TransactionType {
    SPIN,
    ADD_MONEY,
    TRANSFER_WIN_TO_CURRENT,
    RESET,
}

@Entity(tableName = "spin_history")
data class SpinRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String = TransactionType.SPIN.name,
    val betAmount: Long = 0L,
    val multiplier: Int = 0,
    val resultAmount: Long = 0L,
    val timestamp: Long = System.currentTimeMillis(),
)
