package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map

class SpinWinRepository(
    private val database: SpinWinDatabase,
) {
    private val dao = database.spinWinDao()

    private val _walletDeltas = MutableSharedFlow<Pair<Long, Long>>(extraBufferCapacity = 64)
    val walletDeltas: SharedFlow<Pair<Long, Long>> = _walletDeltas.asSharedFlow()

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

    suspend fun setBalancesFromCloud(currentBalance: Long, winBalance: Long) {
        database.withTransaction {
            val current = dao.getWalletOnce() ?: WalletEntity()
            dao.upsertWallet(
                current.copy(
                    currentBalance = currentBalance.coerceAtLeast(0L),
                    winBalance = winBalance.coerceAtLeast(0L),
                ),
            )
        }
    }

    suspend fun deductBet(betAmount: Long): Boolean {
        var delta: Pair<Long, Long>? = null
        val ok = database.withTransaction {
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
                delta = -fromCurrent to -fromWin
                true
            }
        }
        delta?.let { _walletDeltas.emit(it) }
        return ok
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
        if (winAmount > 0L) _walletDeltas.emit(0L to winAmount)
        return winAmount
    }

    suspend fun creditGameWin(betAmount: Long, winAmount: Long, multiplierLabelInt: Int = 1): Long {
        val safeWin = winAmount.coerceAtLeast(0L)
        database.withTransaction {
            val current = dao.getWalletOnce() ?: WalletEntity()
            dao.upsertWallet(
                current.copy(
                    winBalance = current.winBalance + safeWin,
                    totalSpins = current.totalSpins + 1,
                    highestWin = maxOf(current.highestWin, safeWin),
                )
            )
            dao.insertHistory(
                SpinRecordEntity(
                    type = TransactionType.SPIN.name,
                    betAmount = betAmount.coerceAtLeast(0L),
                    multiplier = multiplierLabelInt.coerceAtLeast(1),
                    resultAmount = safeWin,
                )
            )
        }
        if (safeWin > 0L) _walletDeltas.emit(0L to safeWin)
        return safeWin
    }

    suspend fun refundGameBet(betAmount: Long) {
        if (betAmount <= 0L) return
        database.withTransaction {
            val current = dao.getWalletOnce() ?: WalletEntity()
            dao.upsertWallet(
                current.copy(currentBalance = current.currentBalance + betAmount)
            )
        }
        _walletDeltas.emit(betAmount to 0L)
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
        _walletDeltas.emit(amount to 0L)
        return true
    }

    suspend fun transferWinToCurrent(amount: Long? = null): Long {
        val moved = database.withTransaction {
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
        if (moved > 0L) _walletDeltas.emit(moved to -moved)
        return moved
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
        var delta: Pair<Long, Long>? = null
        database.withTransaction {
            val current = dao.getWalletOnce() ?: WalletEntity()
            delta = (WalletEntity.DEFAULT_STARTING_BALANCE - current.currentBalance) to (-current.winBalance)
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
        delta?.let { if (it.first != 0L || it.second != 0L) _walletDeltas.emit(it) }
    }
}
