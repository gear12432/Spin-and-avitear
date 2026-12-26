package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SpinWinRepository(
    private val database: SpinWinDatabase,
) {
    private val dao = database.spinWinDao()

    val walletFlow: Flow<WalletEntity> = dao.observeWallet().map { wallet ->
        wallet ?: WalletEntity()
    }

    val historyFlow: Flow<List<SpinRecordEntity>> = dao.observeHistory()

    suspend fun ensureInitialized() {
        database.withTransaction {
            if (dao.getWalletOnce() == null) {
                dao.upsertWallet(WalletEntity())
            }
        }
    }

    suspend fun deductBet(betAmount: Long): Boolean {
        return database.withTransaction {
            val current = dao.getWalletOnce() ?: WalletEntity()
            val totalAvailable = current.currentBalance + current.winBalance
            if (betAmount <= 0L || betAmount > totalAvailable) {
                false
            } else {
                val fromCurrent = minOf(betAmount, current.currentBalance)
                val fromWin = betAmount - fromCurrent
                dao.upsertWallet(
                    current.copy(
                        currentBalance = current.currentBalance - fromCurrent,
                        winBalance = current.winBalance - fromWin,
                    )
                )
                true
            }
        }
    }

    suspend fun creditSpinWin(betAmount: Long, multiplier: Int): Long {
        val winAmount = betAmount * multiplier.toLong()
        database.withTransaction {
            val current = dao.getWalletOnce() ?: WalletEntity()
            dao.upsertWallet(
                current.copy(
                    winBalance = current.winBalance + winAmount,
                    totalSpins = current.totalSpins + 1,
                    highestWin = maxOf(current.highestWin, winAmount),
                )
            )
            dao.insertHistory(
                SpinRecordEntity(
                    type = TransactionType.SPIN.name,
                    betAmount = betAmount,
                    multiplier = multiplier,
                    resultAmount = winAmount,
                )
            )
        }
        return winAmount
    }

    suspend fun addMoneyToCurrent(amount: Long): Boolean {
        if (amount <= 0L) return false
        database.withTransaction {
            val current = dao.getWalletOnce() ?: WalletEntity()
            dao.upsertWallet(
                current.copy(currentBalance = current.currentBalance + amount)
            )
            dao.insertHistory(
                SpinRecordEntity(
                    type = TransactionType.ADD_MONEY.name,
                    resultAmount = amount,
                )
            )
        }
        return true
    }

    suspend fun transferWinToCurrent(amount: Long? = null): Long {
        return database.withTransaction {
            val current = dao.getWalletOnce() ?: WalletEntity()
            val moveAmount = (amount ?: current.winBalance).coerceIn(0L, current.winBalance)
            if (moveAmount <= 0L) {
                0L
            } else {
                dao.upsertWallet(
                    current.copy(
                        currentBalance = current.currentBalance + moveAmount,
                        winBalance = current.winBalance - moveAmount,
                    )
                )
                dao.insertHistory(
                    SpinRecordEntity(
                        type = TransactionType.TRANSFER_WIN_TO_CURRENT.name,
                        resultAmount = moveAmount,
                    )
                )
                moveAmount
            }
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        database.withTransaction {
            val current = dao.getWalletOnce() ?: WalletEntity()
            dao.upsertWallet(current.copy(hapticsEnabled = enabled))
        }
    }

    suspend fun clearHistory() {
        dao.clearHistory()
    }

    suspend fun resetWallets() {
        database.withTransaction {
            val current = dao.getWalletOnce() ?: WalletEntity()
            dao.upsertWallet(
                WalletEntity(
                    currentBalance = WalletEntity.DEFAULT_STARTING_BALANCE,
                    winBalance = 0L,
                    totalSpins = 0,
                    highestWin = 0L,
                    hapticsEnabled = current.hapticsEnabled,
                )
            )
            dao.insertHistory(
                SpinRecordEntity(
                    type = TransactionType.RESET.name,
                    resultAmount = WalletEntity.DEFAULT_STARTING_BALANCE,
                )
            )
        }
    }
}
