package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SpinRecordEntity
import com.example.data.SpinWinRepository
import com.example.data.TransactionType
import com.example.data.WalletEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

val WHEEL_MULTIPLIERS = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9)
val PRESET_BET_AMOUNTS = listOf(10L, 20L, 50L, 100L, 200L, 500L, 1000L, 2000L)
val PRESET_ADD_MONEY_AMOUNTS = listOf(100L, 500L, 1000L, 2000L, 5000L)

const val MAX_ADD_MONEY_AMOUNT = 100_000L

data class SpinResult(
    val betAmount: Long,
    val multiplier: Int,
    val winAmount: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val transactionId: String = com.example.ui.util.CurrencyFormatter.formatTransactionId(timestamp),
    val isJackpot: Boolean = multiplier == 9,
)

data class SpinAnimationRequest(
    val id: Long,
    val targetRotationDegrees: Float,
    val betAmount: Long,
    val targetMultiplier: Int,
)

sealed interface SpinPhase {
    data object Idle : SpinPhase
    data class Spinning(val request: SpinAnimationRequest) : SpinPhase
    data class Result(val spinResult: SpinResult) : SpinPhase
}

data class SpinWinUiState(
    val isLoading: Boolean = true,
    val currentBalance: Long = WalletEntity.DEFAULT_STARTING_BALANCE,
    val winBalance: Long = 0L,
    val totalSpins: Int = 0,
    val highestWin: Long = 0L,
    val hapticsEnabled: Boolean = true,
    val betAmountText: String = "100",
    val betError: String? = null,
    val phase: SpinPhase = SpinPhase.Idle,
    val lastResult: SpinResult? = null,
    val history: List<SpinRecordEntity> = emptyList(),
    val showAddMoneyDialog: Boolean = false,
    val showHistorySheet: Boolean = false,
    val showResetDialog: Boolean = false,
    val confettiTriggerId: Long = 0L,
) {
    val totalAvailableBalance: Long
        get() = currentBalance + winBalance

    val usingWinBalance: Boolean
        get() {
            val amount = parsedBetAmount ?: 0L
            return winBalance > 0L && (currentBalance == 0L || amount > currentBalance) && amount <= totalAvailableBalance
        }

    val parsedBetAmount: Long?
        get() = betAmountText.trim().toLongOrNull()

    val isSpinning: Boolean
        get() = phase is SpinPhase.Spinning

    val canSpin: Boolean
        get() {
            val amount = parsedBetAmount ?: return false
            return !isSpinning && amount > 0L && amount <= totalAvailableBalance
        }
}

sealed interface SpinWinEvent {
    data class ShowMessage(val message: String) : SpinWinEvent
}

class SpinWinViewModel(
    private val repository: SpinWinRepository,
) : ViewModel() {

    private val localState = MutableStateFlow(LocalUiState())
    private val _uiState = MutableStateFlow(SpinWinUiState())
    val uiState: StateFlow<SpinWinUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SpinWinEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<SpinWinEvent> = _events.asSharedFlow()

    private var currentWheelAngle = 0f
    private var requestCounter = 0L

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        viewModelScope.launch {
            combine(
                repository.walletFlow,
                repository.historyFlow,
                localState,
            ) { wallet, history, local ->
                val lastSpinFromHistory = history.firstOrNull { it.type == TransactionType.SPIN.name }?.let {
                    SpinResult(
                        betAmount = it.betAmount,
                        multiplier = it.multiplier,
                        winAmount = it.resultAmount,
                    )
                }
                val parsedBet = local.betAmountText.trim().toLongOrNull()
                val liveError = computeLiveBetError(
                    betText = local.betAmountText,
                    parsedBet = parsedBet,
                    totalAvailable = wallet.currentBalance + wallet.winBalance,
                    isSpinning = local.phase is SpinPhase.Spinning,
                )
                SpinWinUiState(
                    isLoading = false,
                    currentBalance = wallet.currentBalance,
                    winBalance = wallet.winBalance,
                    totalSpins = wallet.totalSpins,
                    highestWin = wallet.highestWin,
                    hapticsEnabled = wallet.hapticsEnabled,
                    betAmountText = local.betAmountText,
                    betError = local.explicitBetError ?: liveError,
                    phase = local.phase,
                    lastResult = local.lastResult ?: lastSpinFromHistory,
                    history = history,
                    showAddMoneyDialog = local.showAddMoneyDialog,
                    showHistorySheet = local.showHistorySheet,
                    showResetDialog = local.showResetDialog,
                    confettiTriggerId = local.confettiTriggerId,
                )
            }.collect { combined ->
                _uiState.value = combined
            }
        }
    }

    private fun computeLiveBetError(
        betText: String,
        parsedBet: Long?,
        totalAvailable: Long,
        isSpinning: Boolean,
    ): String? {
        if (isSpinning || betText.isBlank()) return null
        if (parsedBet == null || parsedBet <= 0L) return "Enter a valid amount greater than ₹0"
        if (parsedBet > totalAvailable) return "Insufficient balance — tap Add Money to top up"
        return null
    }

    fun onBetAmountChanged(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(7)
        localState.update { it.copy(betAmountText = digitsOnly, explicitBetError = null) }
    }

    fun onPresetBetSelected(amount: Long) {
        localState.update { it.copy(betAmountText = amount.toString(), explicitBetError = null) }
    }

    fun onMaxBetSelected() {
        val total = _uiState.value.totalAvailableBalance
        if (total > 0L) {
            localState.update { it.copy(betAmountText = total.toString(), explicitBetError = null) }
        } else {
            openAddMoneyDialog()
        }
    }

    fun onSpinClicked() {
        val state = _uiState.value
        if (state.isSpinning) return

        val betAmount = state.parsedBetAmount
        if (betAmount == null || betAmount <= 0L) {
            localState.update { it.copy(explicitBetError = "Please enter a bet amount greater than ₹0") }
            return
        }
        if (betAmount > state.totalAvailableBalance) {
            localState.update { it.copy(explicitBetError = "Insufficient balance — add money first") }
            return
        }

        viewModelScope.launch {
            val deducted = repository.deductBet(betAmount)
            if (!deducted) {
                localState.update { it.copy(explicitBetError = "Insufficient balance — add money first") }
                return@launch
            }

            // Pick a fair slice index (0..8) mapped to multiplier (1..9)
            val targetSliceIndex = Random.nextInt(WHEEL_MULTIPLIERS.size)
            val targetMultiplier = WHEEL_MULTIPLIERS[targetSliceIndex]
            val targetRotation = computeTargetRotation(
                currentRotation = currentWheelAngle,
                targetSliceIndex = targetSliceIndex,
            )

            requestCounter += 1L
            val request = SpinAnimationRequest(
                id = requestCounter,
                targetRotationDegrees = targetRotation,
                betAmount = betAmount,
                targetMultiplier = targetMultiplier,
            )
            localState.update {
                it.copy(
                    phase = SpinPhase.Spinning(request),
                    explicitBetError = null,
                )
            }
        }
    }

    fun onSpinAnimationFinished(request: SpinAnimationRequest) {
        val currentPhase = localState.value.phase
        if (currentPhase !is SpinPhase.Spinning || currentPhase.request.id != request.id) return

        currentWheelAngle = request.targetRotationDegrees

        viewModelScope.launch {
            val winAmount = repository.creditSpinWin(
                betAmount = request.betAmount,
                multiplier = request.targetMultiplier,
            )
            val now = System.currentTimeMillis()
            val result = SpinResult(
                betAmount = request.betAmount,
                multiplier = request.targetMultiplier,
                winAmount = winAmount,
                timestamp = now,
                transactionId = com.example.ui.util.CurrencyFormatter.formatTransactionId(now),
            )
            localState.update {
                it.copy(
                    phase = SpinPhase.Result(result),
                    lastResult = result,
                    confettiTriggerId = it.confettiTriggerId + 1L,
                )
            }
        }
    }

    fun dismissResultDialog() {
        localState.update { it.copy(phase = SpinPhase.Idle) }
    }

    fun openAddMoneyDialog() {
        localState.update { it.copy(showAddMoneyDialog = true) }
    }

    fun dismissAddMoneyDialog() {
        localState.update { it.copy(showAddMoneyDialog = false) }
    }

    fun addMoney(amount: Long) {
        if (amount <= 0L) return
        val cappedAmount = amount.coerceAtMost(MAX_ADD_MONEY_AMOUNT)
        viewModelScope.launch {
            val added = repository.addMoneyToCurrent(cappedAmount)
            if (added) {
                localState.update { it.copy(showAddMoneyDialog = false, explicitBetError = null) }
                _events.emit(SpinWinEvent.ShowMessage("₹$cappedAmount added to Current Balance"))
            }
        }
    }

    fun transferWinToCurrent() {
        if (_uiState.value.isSpinning) return
        viewModelScope.launch {
            val moved = repository.transferWinToCurrent()
            if (moved > 0L) {
                _events.emit(SpinWinEvent.ShowMessage("₹$moved moved to Current Balance"))
            }
        }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        viewModelScope.launch {
            repository.setHapticsEnabled(next)
        }
    }

    fun openHistorySheet() {
        localState.update { it.copy(showHistorySheet = true) }
    }

    fun dismissHistorySheet() {
        localState.update { it.copy(showHistorySheet = false) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            localState.update { it.copy(lastResult = null) }
            _events.emit(SpinWinEvent.ShowMessage("Spin history cleared"))
        }
    }

    fun openResetDialog() {
        localState.update { it.copy(showResetDialog = true) }
    }

    fun dismissResetDialog() {
        localState.update { it.copy(showResetDialog = false) }
    }

    fun resetWallets() {
        viewModelScope.launch {
            repository.resetWallets()
            localState.update {
                it.copy(
                    showResetDialog = false,
                    phase = SpinPhase.Idle,
                    betAmountText = "100",
                    explicitBetError = null,
                    lastResult = null,
                )
            }
            _events.emit(SpinWinEvent.ShowMessage("Wallets reset to ₹${WalletEntity.DEFAULT_STARTING_BALANCE}"))
        }
    }

    fun applyCloudBalances(currentBalance: Long, winBalance: Long) {
        viewModelScope.launch {
            repository.setBalancesFromCloud(
                currentBalance = currentBalance,
                winBalance = winBalance,
            )
        }
    }

    suspend fun placeGameBet(betAmount: Long): Boolean {
        if (betAmount <= 0L) return false
        return repository.deductBet(betAmount)
    }

    fun creditGameWin(betAmount: Long, winAmount: Long, multiplierLabelInt: Int = 1) {
        viewModelScope.launch {
            repository.creditGameWin(
                betAmount = betAmount,
                winAmount = winAmount,
                multiplierLabelInt = multiplierLabelInt,
            )
        }
    }

    fun refundGameBet(betAmount: Long) {
        viewModelScope.launch {
            repository.refundGameBet(betAmount)
        }
    }

    companion object {
        private const val SLICE_COUNT = 9
        private const val SLICE_SWEEP = 360f / SLICE_COUNT
        private const val FULL_ROTATIONS = 6

        /**
         * Computes clockwise rotation angle so the top pointer (12 o'clock / -90 deg)
         * lands cleanly within the middle 50% of [targetSliceIndex].
         */
        fun computeTargetRotation(
            currentRotation: Float,
            targetSliceIndex: Int,
            randomJitterFraction: Float = Random.nextFloat() * 2f - 1f, // -1f..1f
        ): Float {
            val targetMod = ((360f - (targetSliceIndex + 0.5f) * SLICE_SWEEP) % 360f + 360f) % 360f
            val currentMod = ((currentRotation % 360f) + 360f) % 360f
            var delta = targetMod - currentMod
            if (delta <= 0f) delta += 360f
            val safeJitter = randomJitterFraction.coerceIn(-1f, 1f) * (SLICE_SWEEP * 0.25f)
            return currentRotation + (FULL_ROTATIONS * 360f) + delta + safeJitter
        }

        fun getSliceIndexUnderPointer(rotationDegrees: Float): Int {
            val pointerAngle = ((-rotationDegrees) % 360f + 360f) % 360f
            return (pointerAngle / SLICE_SWEEP).toInt().coerceIn(0, SLICE_COUNT - 1)
        }
    }

    private data class LocalUiState(
        val betAmountText: String = "100",
        val explicitBetError: String? = null,
        val phase: SpinPhase = SpinPhase.Idle,
        val lastResult: SpinResult? = null,
        val showAddMoneyDialog: Boolean = false,
        val showHistorySheet: Boolean = false,
        val showResetDialog: Boolean = false,
        val confettiTriggerId: Long = 0L,
    )
}

class SpinWinViewModelFactory(
    private val repository: SpinWinRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SpinWinViewModel::class.java)) {
            return SpinWinViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
