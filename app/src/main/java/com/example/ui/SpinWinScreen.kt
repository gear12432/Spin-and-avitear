package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.audio.Spin567AudioManager
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AddMoneyDialog
import com.example.ui.components.BetControlPanel
import com.example.ui.components.ConfettiBurst
import com.example.ui.components.DualWalletRow
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.HistoryRowItem
import com.example.ui.components.ResetWalletsDialog
import com.example.ui.components.SpinWheel
import com.example.ui.components.WinResultDialog
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MidnightBgBottom
import com.example.ui.theme.MidnightBgMid
import com.example.ui.theme.MidnightBgTop
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SpinPhase
import com.example.ui.viewmodel.SpinWinEvent
import com.example.ui.viewmodel.SpinWinUiState
import com.example.ui.viewmodel.SpinWinViewModel
import kotlin.random.Random

@Composable
fun SpinWinRoute(
    viewModel: SpinWinViewModel,
    onBack: () -> Unit = {},
    onAddMoneyClick: () -> Unit = viewModel::openAddMoneyDialog,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val audioManager = remember(context) { Spin567AudioManager(context.applicationContext) }

    DisposableEffect(audioManager) {
        onDispose {
            audioManager.releaseAll()
        }
    }

    LaunchedEffect(uiState.isSpinning) {
        if (!uiState.isSpinning) {
            audioManager.stopSpinSound()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is SpinWinEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    SpinWinScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onBetAmountChanged = viewModel::onBetAmountChanged,
        onPresetBetSelected = viewModel::onPresetBetSelected,
        onSpinClick = {
            if (uiState.canSpin) {
                audioManager.playSpinSound()
            }
            viewModel.onSpinClicked()
        },
        onSpinFinished = viewModel::onSpinAnimationFinished,
        onAddMoneyClick = onAddMoneyClick,
        onAddMoneyDismiss = viewModel::dismissAddMoneyDialog,
        onAddMoneyConfirm = viewModel::addMoney,
        onTransferWinClick = viewModel::transferWinToCurrent,
        onToggleHaptics = viewModel::toggleHaptics,
        onOpenHistory = viewModel::openHistorySheet,
        onDismissHistory = viewModel::dismissHistorySheet,
        onClearHistory = viewModel::clearHistory,
        onOpenReset = viewModel::openResetDialog,
        onDismissReset = viewModel::dismissResetDialog,
        onConfirmReset = viewModel::resetWallets,
        onDismissResult = viewModel::dismissResultDialog,
    )
}

@Composable
private fun SpinWinScreen(
    uiState: SpinWinUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onBetAmountChanged: (String) -> Unit,
    onPresetBetSelected: (Long) -> Unit,
    onSpinClick: () -> Unit,
    onSpinFinished: (com.example.ui.viewmodel.SpinAnimationRequest) -> Unit,
    onAddMoneyClick: () -> Unit,
    onAddMoneyDismiss: () -> Unit,
    onAddMoneyConfirm: (Long) -> Unit,
    onTransferWinClick: () -> Unit,
    onToggleHaptics: () -> Unit,
    onOpenHistory: () -> Unit,
    onDismissHistory: () -> Unit,
    onClearHistory: () -> Unit,
    onOpenReset: () -> Unit,
    onDismissReset: () -> Unit,
    onConfirmReset: () -> Unit,
    onDismissResult: () -> Unit,
) {
    val activeSpinRequest = (uiState.phase as? SpinPhase.Spinning)?.request

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightBgTop, MidnightBgMid, MidnightBgBottom),
                ),
            ),
    ) {
        // Subtle Ambient Starlight Dust
        StarlightBackdrop()

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                val isWideLayout = maxWidth >= 720.dp

                if (isWideLayout) {
                    // Adaptive Expanded / Tablet Split Layout
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            SpinWinTopBar(
                                hapticsEnabled = uiState.hapticsEnabled,
                                isSpinning = uiState.isSpinning,
                                onBack = onBack,
                                onToggleHaptics = onToggleHaptics,
                                onOpenHistory = onOpenHistory,
                                onOpenReset = onOpenReset,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SpinWheel(
                                isSpinning = uiState.isSpinning,
                                spinRequest = activeSpinRequest,
                                hapticsEnabled = uiState.hapticsEnabled,
                                onSpinFinished = onSpinFinished,
                                wheelItems = uiState.wheelItems,
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(max = 520.dp)
                                    .padding(12.dp),
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
                        ) {
                            DualWalletRow(
                                currentBalance = uiState.currentBalance,
                                winBalance = uiState.winBalance,
                                isSpinning = uiState.isSpinning,
                                onAddMoneyClick = onAddMoneyClick,
                                onTransferWinClick = onTransferWinClick,
                            )

                            BetControlPanel(
                                betAmountText = uiState.betAmountText,
                                parsedBetAmount = uiState.parsedBetAmount,
                                totalAvailableBalance = uiState.totalAvailableBalance,
                                usingWinBalance = uiState.usingWinBalance,
                                betError = uiState.betError,
                                isSpinning = uiState.isSpinning,
                                canSpin = uiState.canSpin,
                                onBetAmountChanged = onBetAmountChanged,
                                onPresetBetSelected = onPresetBetSelected,
                                onAddMoneyClick = onAddMoneyClick,
                                onSpinClick = onSpinClick,
                            )

                            if (uiState.history.isNotEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = SurfaceCard.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, SurfaceBorder.copy(alpha = 0.55f)),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "Recent Activity",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextSecondary,
                                        )
                                        uiState.history.take(3).forEach { record ->
                                            HistoryRowItem(record = record)
                                        }
                                    }
                                }
                            }

                            Text(
                                text = stringResource(R.string.virtual_coins_note),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                } else {
                    // Compact Portrait Mobile Layout — Fits TopBar + Wallets + Wheel + Bet Panel + SPIN NOW cleanly with zero clipping
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        SpinWinTopBar(
                            hapticsEnabled = uiState.hapticsEnabled,
                            isSpinning = uiState.isSpinning,
                            onBack = onBack,
                            onToggleHaptics = onToggleHaptics,
                            onOpenHistory = onOpenHistory,
                            onOpenReset = onOpenReset,
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        DualWalletRow(
                            currentBalance = uiState.currentBalance,
                            winBalance = uiState.winBalance,
                            isSpinning = uiState.isSpinning,
                            onAddMoneyClick = onAddMoneyClick,
                            onTransferWinClick = onTransferWinClick,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Hero Spin Wheel sized to keep the full bet box & SPIN NOW button clearly visible
                        SpinWheel(
                            isSpinning = uiState.isSpinning,
                            spinRequest = activeSpinRequest,
                            hapticsEnabled = uiState.hapticsEnabled,
                            onSpinFinished = onSpinFinished,
                            wheelItems = uiState.wheelItems,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 335.dp),
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        BetControlPanel(
                            betAmountText = uiState.betAmountText,
                            parsedBetAmount = uiState.parsedBetAmount,
                            totalAvailableBalance = uiState.totalAvailableBalance,
                            usingWinBalance = uiState.usingWinBalance,
                            betError = uiState.betError,
                            isSpinning = uiState.isSpinning,
                            canSpin = uiState.canSpin,
                            onBetAmountChanged = onBetAmountChanged,
                            onPresetBetSelected = onPresetBetSelected,
                            onAddMoneyClick = onAddMoneyClick,
                            onSpinClick = onSpinClick,
                            modifier = Modifier.widthIn(max = 520.dp),
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = stringResource(R.string.virtual_coins_note),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }

        // Celebration Confetti Overlay when a spin lands
        ConfettiBurst(triggerId = uiState.confettiTriggerId)
    }

    // Dialogs & Sheets
    if (uiState.showAddMoneyDialog) {
        AddMoneyDialog(
            currentBalance = uiState.currentBalance,
            onDismiss = onAddMoneyDismiss,
            onAddMoney = onAddMoneyConfirm,
        )
    }

    val resultPhase = uiState.phase as? SpinPhase.Result
    if (resultPhase != null) {
        WinResultDialog(
            result = resultPhase.spinResult,
            onDismiss = onDismissResult,
        )
    }

    if (uiState.showHistorySheet) {
        HistoryBottomSheet(
            history = uiState.history,
            totalSpins = uiState.totalSpins,
            highestWin = uiState.highestWin,
            onClearHistory = onClearHistory,
            onDismiss = onDismissHistory,
        )
    }

    if (uiState.showResetDialog) {
        ResetWalletsDialog(
            onDismiss = onDismissReset,
            onConfirmReset = onConfirmReset,
        )
    }
}

@Composable
private fun SpinWinTopBar(
    hapticsEnabled: Boolean,
    isSpinning: Boolean,
    onBack: () -> Unit,
    onToggleHaptics: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenReset: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("spin_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = GoldBright,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                    ),
                    color = GoldBright,
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleHaptics,
                modifier = Modifier.testTag("toggle_haptics_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Vibration,
                    contentDescription = stringResource(R.string.haptics_toggle_description),
                    tint = if (hapticsEnabled) GoldBright else TextMuted,
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(
                onClick = onOpenHistory,
                modifier = Modifier.testTag("open_history_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = stringResource(R.string.history_content_description),
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
            IconButton(
                onClick = onOpenReset,
                enabled = !isSpinning,
                modifier = Modifier.testTag("open_reset_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = stringResource(R.string.reset_wallet_description),
                    tint = if (!isSpinning) TextSecondary else TextMuted,
                    modifier = Modifier.size(23.dp),
                )
            }
        }
    }
}

@Composable
private fun StarlightBackdrop() {
    val stars = remember {
        val rng = Random(42)
        List(38) {
            Triple(rng.nextFloat(), rng.nextFloat(), 1.2f + rng.nextFloat() * 2.4f)
        }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Subtle radial glow near the upper-middle wheel zone
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF1F3860).copy(alpha = 0.45f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.42f),
                radius = size.minDimension * 0.72f,
            ),
            radius = size.minDimension * 0.72f,
            center = Offset(size.width * 0.5f, size.height * 0.42f),
        )
        stars.forEachIndexed { idx, (fx, fy, radius) ->
            drawCircle(
                color = if (idx % 3 == 0) GoldBright.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.16f),
                radius = radius,
                center = Offset(size.width * fx, size.height * fy),
            )
        }
    }
}
