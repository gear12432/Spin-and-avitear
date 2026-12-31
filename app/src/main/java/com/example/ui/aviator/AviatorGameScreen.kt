package com.example.ui.aviator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.example.firebase.AviatorSequenceParser
import com.example.firebase.FsAviatorControl
import com.example.firebase.FsGameHistory
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private val AvBgBlack = Color(0xFF000000)
private val AvPanelBg = Color(0xFF151618)
private val AvPanelBorder = Color(0xFF2B2E33)
private val AvDarkTrack = Color(0xFF090A0C)
private val AvActiveTab = Color(0xFF424448)
private val AvPresetChip = Color(0xFF2A2C30)
private val AvPresetBorder = Color(0xFF393C42)
private val AvGreenBtnTop = Color(0xFF53DA09)
private val AvGreenBtnMid = Color(0xFF32AD00)
private val AvGreenBtnBottom = Color(0xFF218600)
private val AvGreenBtnLip = Color(0xFF155700)
private val AvCancelRedTop = Color(0xFFF04A4A)
private val AvCancelRedBottom = Color(0xFFC82828)
private val AvCancelRedLip = Color(0xFF7E1515)
private val AvCashOutTop = Color(0xFFFFB526)
private val AvCashOutBottom = Color(0xFFE07A00)
private val AvCashOutLip = Color(0xFF8C4900)
private val AvAxisBlue = Color(0xFF28A9E0)
private val AvCurveRed = Color(0xFFFF1228)
private val AvCurveFillTop = Color(0x9C990012)
private val AvCurveFillBottom = Color(0x364A0008)
private val AvMultBlue = Color(0xFF38B6FF)
private val AvMultPurple = Color(0xFFB86BFF)
private val AvMultGold = Color(0xFFFACC15)
private val AvRayDark = Color(0xFF0F1113)
private val AvRayLight = Color(0xFF24272B)
private val AvGlowMagenta = Color(0xFF7A2D6E)
private val AvEmeraldBorder = Color(0xFF47F3B5)

private enum class AviatorRoundPhase { WAITING, FLYING, FLEW_AWAY }
private enum class AviatorBetTab { BET, AUTO }

private data class AviatorPanelState(
    val selectedTab: AviatorBetTab,
    val betAmount: Long,
    val autoBetEnabled: Boolean = false,
    val autoCashOutEnabled: Boolean = false,
    val autoCashOutTarget: Double = 1.25,
    val queuedForNextRound: Boolean = false,
    val activeInRound: Boolean = false,
    val cashedOutAt: Double? = null,
)

private fun generateCrashPoint(): Double {
    val r = Random.nextDouble()
    return when {
        r < 0.08 -> 1.01 + Random.nextDouble() * 0.14
        r < 0.56 -> 1.15 + Random.nextDouble().pow(1.35) * 1.65
        r < 0.88 -> 2.15 + Random.nextDouble().pow(1.55) * 4.50
        else -> 6.00 + Random.nextDouble().pow(2.0) * 14.00
    }.coerceIn(1.01, 25.00)
}

private fun rememberSequenceFromControl(control: FsAviatorControl?): List<Double> {
    if (control == null || !control.autoSmallEnabled) return emptyList()
    return AviatorSequenceParser.parseCsv(control.sequenceCsv)
}

private fun formatMult(value: Double): String = String.format(Locale.US, "%.2fx", value)
private fun formatMoney(value: Long): String = String.format(Locale.US, "%.2f", value.toDouble())
private fun formatMoneyDouble(value: Double): String = String.format(Locale.US, "%.2f", value)
private fun multiplierColor(value: Double): Color = historyPillColor(value)

@Composable
fun AviatorGameScreen(
    totalBalance: Long,
    soundEnabled: Boolean = true,
    unreadInboxCount: Int = 0,
    myGameHistory: List<FsGameHistory> = emptyList(),
    aviatorControl: FsAviatorControl? = null,
    onPublishLiveState: (status: String, multiplier: Double, roundNumber: Int) -> Unit = { _, _, _ -> },
    onSyncActiveBet: (betAmount: Long, status: String, roundNumber: Int) -> Unit = { _, _, _ -> },
    onClearActiveBet: () -> Unit = {},
    onBackToLobby: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onToggleSound: () -> Unit = {},
    onSendSupportMessage: suspend (String) -> Boolean = { false },
    onPlaceBet: suspend (Long) -> Boolean,
    onRefundBet: (Long) -> Unit,
    onCreditWin: (betAmount: Long, winAmount: Long, multInt: Int) -> Unit,
    onRecordRoundHistory: (gameName: String, betAmount: Long, multiplier: String, resultAmount: Long, status: String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val latestBalance by rememberUpdatedState(totalBalance)
    val latestControl by rememberUpdatedState(aviatorControl)
    val latestPublishLive by rememberUpdatedState(onPublishLiveState)
    val latestSyncBet by rememberUpdatedState(onSyncActiveBet)
    val latestClearBet by rememberUpdatedState(onClearActiveBet)
    val latestPlaceBet by rememberUpdatedState(onPlaceBet)
    val latestRefundBet by rememberUpdatedState(onRefundBet)
    val latestCreditWin by rememberUpdatedState(onCreditWin)
    val latestRecordHistory by rememberUpdatedState(onRecordRoundHistory)
    val latestShowMessage by rememberUpdatedState(onShowMessage)

    var lastConsumedManualToken by remember { mutableStateOf(aviatorControl?.manualCrashToken ?: 0L) }
    var lastConsumedInstantToken by remember { mutableStateOf(aviatorControl?.instantCrashToken ?: 0L) }
    var forceInstantCrash by remember { mutableStateOf(false) }

    var phase by remember { mutableStateOf(AviatorRoundPhase.WAITING) }
    var currentMultiplier by remember { mutableDoubleStateOf(1.00) }
    var targetCrashPoint by remember { mutableDoubleStateOf(generateCrashPoint()) }
    var elapsedSeconds by remember { mutableFloatStateOf(0f) }
    var waitingProgress by remember { mutableFloatStateOf(1f) }
    var rayRotation by remember { mutableFloatStateOf(0f) }
    var propellerAngle by remember { mutableFloatStateOf(0f) }
    var roundNumber by remember { mutableIntStateOf(1) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showHistoryDropdown by remember { mutableStateOf(false) }
    var showMenuPopup by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var musicEnabled by remember { mutableStateOf(true) }
    var cashOutToast by remember { mutableStateOf<CashOutToastData?>(null) }

    LaunchedEffect(cashOutToast?.token) {
        if (cashOutToast != null) {
            delay(2_000L)
            cashOutToast = null
        }
    }

    val recentMultipliers = remember {
        mutableStateListOf(
            1.59, 1.02, 4.50, 1.76, 3.81, 13.69,
            15.06, 1.14, 1.06, 30.04, 1.75, 1.35,
            12.39, 1.91, 7.89, 1.62, 3.09, 2.47,
            1.41, 2.04, 1.50, 1.83, 3.32, 1.09,
        )
    }

    var panel1 by remember {
        mutableStateOf(AviatorPanelState(selectedTab = AviatorBetTab.BET, betAmount = 2L))
    }
    var panel2 by remember {
        mutableStateOf(
            AviatorPanelState(
                selectedTab = AviatorBetTab.AUTO,
                betAmount = 3L,
                autoCashOutTarget = 1.25,
            ),
        )
    }

    val soundEngine = remember { AviatorSoundEngine() }

    LaunchedEffect(soundEnabled) {
        soundEngine.setSoundEnabled(soundEnabled)
    }

    // React immediately when Admin adds a manual crash override or presses CRASH button in Firestore
    LaunchedEffect(
        aviatorControl?.manualCrashToken,
        aviatorControl?.manualCrashOverride,
        aviatorControl?.instantCrashToken,
    ) {
        val ctrl = aviatorControl ?: return@LaunchedEffect

        // Instant CRASH button pressed by Admin
        if (ctrl.instantCrashToken > lastConsumedInstantToken) {
            lastConsumedInstantToken = ctrl.instantCrashToken
            if (phase == AviatorRoundPhase.FLYING) {
                targetCrashPoint = currentMultiplier.coerceAtLeast(1.01)
                forceInstantCrash = true
            }
            return@LaunchedEffect
        }

        // Scheduled / Manual multiplier override entered by Admin
        if (ctrl.manualCrashOverride > 0.0 && ctrl.manualCrashToken > lastConsumedManualToken) {
            val safeTarget = ctrl.manualCrashOverride.coerceIn(1.01, 1000.0)
            if (phase == AviatorRoundPhase.FLYING) {
                lastConsumedManualToken = ctrl.manualCrashToken
                if (currentMultiplier >= safeTarget) {
                    targetCrashPoint = currentMultiplier
                    forceInstantCrash = true
                } else {
                    targetCrashPoint = safeTarget
                }
            }
        }
    }

    var hasSyncedLiveBet by remember { mutableStateOf(false) }

    // Sync total queued/active customer bet amount to Firestore for Admin live counter
    LaunchedEffect(
        panel1.queuedForNextRound,
        panel1.activeInRound,
        panel1.betAmount,
        panel2.queuedForNextRound,
        panel2.activeInRound,
        panel2.betAmount,
        roundNumber,
    ) {
        val activeSum = (if (panel1.activeInRound) panel1.betAmount else 0L) +
            (if (panel2.activeInRound) panel2.betAmount else 0L)
        val queuedSum = (if (panel1.queuedForNextRound) panel1.betAmount else 0L) +
            (if (panel2.queuedForNextRound) panel2.betAmount else 0L)
        when {
            activeSum > 0L -> {
                hasSyncedLiveBet = true
                latestSyncBet(activeSum, "ACTIVE", roundNumber)
            }
            queuedSum > 0L -> {
                hasSyncedLiveBet = true
                latestSyncBet(queuedSum, "QUEUED", roundNumber)
            }
            hasSyncedLiveBet -> {
                hasSyncedLiveBet = false
                latestClearBet()
            }
        }
    }

    // Refund queued bets safely, clear live bet doc & release audio resources when leaving Aviator
    DisposableEffect(Unit) {
        onDispose {
            soundEngine.release()
            latestClearBet()
            if (panel1.queuedForNextRound) latestRefundBet(panel1.betAmount)
            if (panel2.queuedForNextRound) latestRefundBet(panel2.betAmount)
        }
    }

    fun tryCashOut(panelIndex: Int, overrideMultiplier: Double? = null) {
        if (phase != AviatorRoundPhase.FLYING) return
        val panel = if (panelIndex == 1) panel1 else panel2
        if (!panel.activeInRound || panel.cashedOutAt != null) return
        val mult = (overrideMultiplier ?: currentMultiplier).coerceIn(1.00, targetCrashPoint)
        val payout = (panel.betAmount * mult).toLong().coerceAtLeast(panel.betAmount)
        val updated = panel.copy(activeInRound = false, cashedOutAt = mult)
        if (panelIndex == 1) panel1 = updated else panel2 = updated
        soundEngine.playCashOutSound()
        latestCreditWin(panel.betAmount, payout, mult.toInt().coerceAtLeast(1))
        latestRecordHistory("Aviator Game", panel.betAmount, formatMult(mult), payout, "CASHOUT")
        cashOutToast = CashOutToastData(
            multiplier = mult,
            payout = payout,
            token = System.currentTimeMillis() + panelIndex,
        )
    }

    fun toggleBetButton(panelIndex: Int) {
        val panel = if (panelIndex == 1) panel1 else panel2
        when {
            panel.activeInRound && phase == AviatorRoundPhase.FLYING -> tryCashOut(panelIndex)
            panel.queuedForNextRound -> {
                latestRefundBet(panel.betAmount)
                val updated = panel.copy(queuedForNextRound = false)
                if (panelIndex == 1) panel1 = updated else panel2 = updated
                latestShowMessage("Bet cancelled • ₹${panel.betAmount} refunded")
            }
            else -> {
                if (panel.betAmount <= 0L) {
                    latestShowMessage("Enter a valid bet amount")
                    return
                }
                if (panel.betAmount > latestBalance) {
                    latestShowMessage("Insufficient balance! Tap + to add coins.")
                    return
                }
                scope.launch {
                    val ok = latestPlaceBet(panel.betAmount)
                    if (!ok) {
                        latestShowMessage("Insufficient balance! Tap + to add coins.")
                        return@launch
                    }
                    val currentPanel = if (panelIndex == 1) panel1 else panel2
                    val updated = currentPanel.copy(queuedForNextRound = true, cashedOutAt = null)
                    if (panelIndex == 1) panel1 = updated else panel2 = updated
                    latestShowMessage("Bet ₹${currentPanel.betAmount} placed for next round!")
                }
            }
        }
    }

    // Smooth real-time Aviator round loop (25 fps flight curve synced with Admin Firestore controls)
    LaunchedEffect(roundNumber) {
        phase = AviatorRoundPhase.WAITING
        currentMultiplier = 1.00
        elapsedSeconds = 0f
        forceInstantCrash = false

        val ctrl = latestControl
        val parsedSeq = rememberSequenceFromControl(ctrl)
        targetCrashPoint = when {
            ctrl != null && ctrl.manualCrashOverride > 0.0 && ctrl.manualCrashToken > lastConsumedManualToken -> {
                lastConsumedManualToken = ctrl.manualCrashToken
                ctrl.manualCrashOverride.coerceIn(1.01, 1000.0)
            }
            ctrl != null && ctrl.autoSmallEnabled && parsedSeq.isNotEmpty() -> {
                parsedSeq[(roundNumber - 1).coerceAtLeast(0) % parsedSeq.size]
            }
            else -> generateCrashPoint()
        }
        latestPublishLive("WAITING", 1.00, roundNumber)

        val waitSteps = 28
        for (i in waitSteps downTo 0) {
            waitingProgress = i.toFloat() / waitSteps.toFloat()
            delay(100L)
        }

        // Auto-place bets cleanly right before takeoff (reads latest balance & toggle state)
        if (panel1.autoBetEnabled && !panel1.queuedForNextRound && latestBalance >= panel1.betAmount) {
            if (latestPlaceBet(panel1.betAmount)) {
                panel1 = panel1.copy(queuedForNextRound = true, cashedOutAt = null)
            }
        }
        if (panel2.autoBetEnabled && !panel2.queuedForNextRound && latestBalance >= panel2.betAmount) {
            if (latestPlaceBet(panel2.betAmount)) {
                panel2 = panel2.copy(queuedForNextRound = true, cashedOutAt = null)
            }
        }

        panel1 = if (panel1.queuedForNextRound) {
            panel1.copy(queuedForNextRound = false, activeInRound = true, cashedOutAt = null)
        } else {
            panel1.copy(activeInRound = false, cashedOutAt = null)
        }
        panel2 = if (panel2.queuedForNextRound) {
            panel2.copy(queuedForNextRound = false, activeInRound = true, cashedOutAt = null)
        } else {
            panel2.copy(activeInRound = false, cashedOutAt = null)
        }

        phase = AviatorRoundPhase.FLYING
        latestPublishLive("FLYING", 1.00, roundNumber)
        soundEngine.startFlightSound()
        var t = 0f
        var frameCount = 0
        while (true) {
            delay(40L)
            t += 0.04f
            frameCount += 1
            elapsedSeconds = t
            rayRotation = (rayRotation + 0.35f) % 360f
            propellerAngle = (propellerAngle + 42f) % 360f

            val computed = exp(0.145 * t.toDouble()).coerceAtLeast(1.00)
            currentMultiplier = min(computed, targetCrashPoint)
            soundEngine.updateMultiplierPitch(currentMultiplier)

            // Publish live flying multiplier periodically (~480ms) for Admin live monitor
            if (frameCount % 12 == 0) {
                latestPublishLive("FLYING", currentMultiplier, roundNumber)
            }

            // Exact Auto Cash Out check
            if (panel1.activeInRound && panel1.autoCashOutEnabled && currentMultiplier >= panel1.autoCashOutTarget) {
                tryCashOut(1, overrideMultiplier = panel1.autoCashOutTarget.coerceAtMost(targetCrashPoint))
            }
            if (panel2.activeInRound && panel2.autoCashOutEnabled && currentMultiplier >= panel2.autoCashOutTarget) {
                tryCashOut(2, overrideMultiplier = panel2.autoCashOutTarget.coerceAtMost(targetCrashPoint))
            }

            if (forceInstantCrash || computed >= targetCrashPoint) {
                currentMultiplier = targetCrashPoint
                break
            }
        }

        phase = AviatorRoundPhase.FLEW_AWAY
        latestPublishLive("CRASHED", targetCrashPoint, roundNumber)
        soundEngine.playCrashSound()
        recentMultipliers.add(0, targetCrashPoint)
        if (recentMultipliers.size > 48) recentMultipliers.removeAt(recentMultipliers.lastIndex)

        if (panel1.activeInRound) {
            latestRecordHistory("Aviator Game", panel1.betAmount, formatMult(targetCrashPoint), 0L, "LOSS")
            panel1 = panel1.copy(activeInRound = false)
        }
        if (panel2.activeInRound) {
            latestRecordHistory("Aviator Game", panel2.betAmount, formatMult(targetCrashPoint), 0L, "LOSS")
            panel2 = panel2.copy(activeInRound = false)
        }

        delay(2200L)
        roundNumber += 1
    }

    val latestCashOutLabel = remember(panel1.cashedOutAt, panel2.cashedOutAt) {
        val c1 = panel1.cashedOutAt
        val c2 = panel2.cashedOutAt
        when {
            c2 != null -> "You @ ${formatMult(c2)}"
            c1 != null -> "You @ ${formatMult(c1)}"
            else -> null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AvBgBlack),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
        AviatorTopBar(
            totalBalance = totalBalance,
            menuOpen = showMenuPopup,
            onAddMoneyClick = onAddMoneyClick,
            onLobbyClick = onBackToLobby,
            onHistoryClick = {
                showMenuPopup = false
                showHistoryDropdown = false
                showHistoryDialog = !showHistoryDialog
            },
            onMenuClick = {
                showHistoryDropdown = false
                showHistoryDialog = false
                showMenuPopup = !showMenuPopup
            },
        )

        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                AviatorMultiplierRibbon(
                    multipliers = recentMultipliers,
                    onHistoryClick = {
                        showMenuPopup = false
                        showHistoryDropdown = !showHistoryDropdown
                    },
                )

                // Clean dark breather gap between ribbon and graph card matching reference
                Spacer(modifier = Modifier.height(22.dp))

                AviatorFlightGraphCard(
                    phase = phase,
                    multiplier = currentMultiplier,
                    elapsedSeconds = elapsedSeconds,
                    waitingProgress = waitingProgress,
                    rayRotation = rayRotation,
                    propellerAngle = propellerAngle,
                    crashPoint = targetCrashPoint,
                    cashOutTag = latestCashOutLabel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(244.dp),
                )

                // Balanced dark gap between graph card and dual bet boxes
                Spacer(modifier = Modifier.height(18.dp))

                AviatorBetPanelCard(
                    state = panel1,
                    phase = phase,
                    currentMultiplier = currentMultiplier,
                    testTagPrefix = "aviator_panel1",
                    onTabChange = { tab -> panel1 = panel1.copy(selectedTab = tab) },
                    onAmountChange = { next -> panel1 = panel1.copy(betAmount = next.coerceIn(1L, 100_000L)) },
                    onToggleAutoBet = { panel1 = panel1.copy(autoBetEnabled = !panel1.autoBetEnabled) },
                    onToggleAutoCashOut = { panel1 = panel1.copy(autoCashOutEnabled = it) },
                    onAutoCashOutStep = { delta ->
                        panel1 = panel1.copy(
                            autoCashOutTarget = (((panel1.autoCashOutTarget + delta) * 100.0).roundToInt() / 100.0)
                                .coerceIn(1.01, 100.00),
                        )
                    },
                    onAutoCashOutValueChange = { value ->
                        panel1 = panel1.copy(autoCashOutTarget = value.coerceIn(1.01, 100.00))
                    },
                    onPrimaryClick = { toggleBetButton(1) },
                )

                Spacer(modifier = Modifier.height(12.dp))

                AviatorBetPanelCard(
                    state = panel2,
                    phase = phase,
                    currentMultiplier = currentMultiplier,
                    testTagPrefix = "aviator_panel2",
                    onTabChange = { tab -> panel2 = panel2.copy(selectedTab = tab) },
                    onAmountChange = { next -> panel2 = panel2.copy(betAmount = next.coerceIn(1L, 100_000L)) },
                    onToggleAutoBet = { panel2 = panel2.copy(autoBetEnabled = !panel2.autoBetEnabled) },
                    onToggleAutoCashOut = { panel2 = panel2.copy(autoCashOutEnabled = it) },
                    onAutoCashOutStep = { delta ->
                        panel2 = panel2.copy(
                            autoCashOutTarget = (((panel2.autoCashOutTarget + delta) * 100.0).roundToInt() / 100.0)
                                .coerceIn(1.01, 100.00),
                        )
                    },
                    onAutoCashOutValueChange = { value ->
                        panel2 = panel2.copy(autoCashOutTarget = value.coerceIn(1.01, 100.00))
                    },
                    onPrimaryClick = { toggleBetButton(2) },
                )

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Tap-outside scrim for dropdowns/popups/records overlay
            if (showHistoryDropdown || showMenuPopup || showHistoryDialog) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (showHistoryDialog) 0.58f else 0.25f))
                        .clickable {
                            showHistoryDropdown = false
                            showMenuPopup = false
                            showHistoryDialog = false
                        },
                )
            }

            // Exact "History of the round" 6-column dropdown overlay (without bottom caption)
            AviatorRoundHistoryOverlay(
                visible = showHistoryDropdown,
                multipliers = recentMultipliers,
                onDismiss = { showHistoryDropdown = false },
                modifier = Modifier.align(Alignment.TopCenter),
            )

            // Exact emerald scrollable Betting Records / Historical Results overlay matching Screenshot 4
            AviatorRecordsTableOverlay(
                visible = showHistoryDialog,
                recentMultipliers = recentMultipliers,
                myGameHistory = myGameHistory,
                onDismiss = { showHistoryDialog = false },
                modifier = Modifier.align(Alignment.TopCenter),
            )

            // Exact Emerald Menu Popup
            if (showMenuPopup) {
                AviatorEmeraldMenuPopup(
                    musicEnabled = musicEnabled,
                    soundEnabled = soundEnabled,
                    unreadInboxCount = unreadInboxCount,
                    onExitClick = {
                        showMenuPopup = false
                        onBackToLobby()
                    },
                    onRulesClick = {
                        showMenuPopup = false
                        showRulesDialog = true
                    },
                    onToggleMusic = {
                        musicEnabled = !musicEnabled
                        latestShowMessage(if (musicEnabled) "Music ON" else "Music OFF")
                    },
                    onToggleSound = {
                        onToggleSound()
                        latestShowMessage(if (!soundEnabled) "Sounds ON" else "Sounds OFF")
                    },
                    onSupportClick = {
                        showMenuPopup = false
                        showSupportDialog = true
                    },
                    onInboxClick = {
                        showMenuPopup = false
                        onOpenNotifications()
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 10.dp),
                )
            }
        }
        }

        // Top Frosted-Glass Cash Out Toast (slides in from top, auto-hides after 2 seconds)
        AnimatedVisibility(
            visible = cashOutToast != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 10.dp, start = 16.dp, end = 16.dp),
        ) {
            cashOutToast?.let { toast ->
                AviatorGlassCashOutToast(
                    multiplier = toast.multiplier,
                    payout = toast.payout,
                )
            }
        }
    }

    if (showRulesDialog) {
        AviatorRulesDialog(onDismiss = { showRulesDialog = false })
    }

    if (showSupportDialog) {
        AviatorSupportDialog(
            onDismiss = { showSupportDialog = false },
            onSendMessage = onSendSupportMessage,
            onShowMessage = latestShowMessage,
        )
    }
}

@Composable
private fun AviatorTopBar(
    totalBalance: Long,
    menuOpen: Boolean,
    onAddMoneyClick: () -> Unit,
    onLobbyClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onMenuClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF040B09), Color(0xFF082620), Color(0xFF0D3E34)),
                ),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Balance pill with gold coin + "+" button matching reference
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF0A0D0C),
                border = BorderStroke(1.2.dp, Color(0xFF566642)),
                modifier = Modifier.height(44.dp),
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFFFFEA75), Color(0xFFF5A623), Color(0xFF9E5600)),
                                ),
                            )
                            .border(1.4.dp, Color(0xFFFFF4B8), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "₹",
                            color = Color(0xFF633200),
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                        )
                    }

                    Text(
                        text = formatMoney(totalBalance),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .testTag("aviator_balance_text"),
                    )

                    Surface(
                        onClick = onAddMoneyClick,
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(1.6.dp, Color(0xFFF5CE5B)),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFFB56422), Color(0xFF6D330A)),
                                ),
                            )
                            .testTag("aviator_add_money_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add Money",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AviatorGlassIconButton(onLobbyClick, "Back to Lobby", "aviator_lobby_button") {
                    Icon(Icons.Rounded.GridView, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                AviatorGlassIconButton(onHistoryClick, "Round History", "aviator_history_button") {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                AviatorGlassIconButton(onMenuClick, if (menuOpen) "Close Menu" else "Open Menu", "aviator_menu_button") {
                    Icon(
                        if (menuOpen) Icons.Rounded.Close else Icons.Rounded.Menu,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
        // Subtle glowing mint-emerald bottom trim line under header bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF0A2E27), Color(0xFF39CFA0), Color(0xFF0A2E27)),
                    ),
                ),
        )
    }
}

@Composable
private fun AviatorGlassIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = Color.Transparent,
        border = BorderStroke(1.3.dp, AvEmeraldBorder),
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF149469), Color(0xFF07563D), Color(0xFF0E7C56)),
                ),
            )
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Top inner glass highlight strip
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                        ),
                    ),
            )
            content()
        }
    }
}

@Composable
private fun AviatorMultiplierRibbon(
    multipliers: List<Double>,
    onHistoryClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            multipliers.forEach { value ->
                Text(
                    text = formatMult(value),
                    color = multiplierColor(value),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }
        }

        Surface(
            onClick = onHistoryClick,
            shape = RoundedCornerShape(999.dp),
            color = Color(0xFF1B1D21),
            border = BorderStroke(1.dp, Color(0xFF3E424A)),
            modifier = Modifier
                .height(30.dp)
                .testTag("aviator_ribbon_history_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = "History", tint = Color(0xFFE2E8F0), modifier = Modifier.size(16.dp))
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Color(0xFFE2E8F0), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun AviatorFlightGraphCard(
    phase: AviatorRoundPhase,
    multiplier: Double,
    elapsedSeconds: Float,
    waitingProgress: Float,
    rayRotation: Float,
    propellerAngle: Float,
    crashPoint: Double,
    cashOutTag: String?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .testTag("aviator_graph_card"),
        shape = RoundedCornerShape(14.dp),
        color = AvRayDark,
        border = BorderStroke(1.2.dp, Color(0xFF235947)),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val wDp = maxWidth
            val hDp = maxHeight
            val progress = (elapsedSeconds / 7.2f).coerceIn(0.06f, 1f)
            val curveEndXFrac = 0.09f + 0.72f * (0.18f + 0.82f * progress)
            val curveEndYFrac = 0.89f - 0.54f * (0.14f + 0.86f * progress.pow(1.04f))

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val origin = Offset(0f, h)

                // 1. Alternating radial sunburst rays from exact bottom-left corner
                val rayCount = 30
                val stepDeg = 360f / rayCount
                val radius = (w + h) * 1.2f
                for (i in 0 until rayCount) {
                    drawArc(
                        color = if (i % 2 == 0) AvRayLight else AvRayDark,
                        startAngle = i * stepDeg + rayRotation,
                        sweepAngle = stepDeg,
                        useCenter = true,
                        topLeft = Offset(origin.x - radius, origin.y - radius),
                        size = Size(radius * 2f, radius * 2f),
                    )
                }

                // 2. Soft centered magenta radial glow behind giant multiplier
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AvGlowMagenta.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(w * 0.50f, h * 0.45f),
                        radius = w * 0.44f,
                    ),
                    radius = w * 0.44f,
                    center = Offset(w * 0.50f, h * 0.45f),
                )

                // 3. Left axis sky-blue dots & bottom axis crisp white dots
                val leftDotX = w * 0.043f
                for (i in 0 until 9) {
                    drawCircle(
                        color = AvAxisBlue,
                        radius = 2.9.dp.toPx(),
                        center = Offset(leftDotX, h * (0.06f + i * 0.098f)),
                    )
                }
                val bottomDotY = h * 0.94f
                for (i in 0 until 9) {
                    drawCircle(
                        color = Color.White,
                        radius = 2.9.dp.toPx(),
                        center = Offset(w * (0.105f + i * 0.102f), bottomDotY),
                    )
                }

                // 4. Red exponential curve + crimson vertical-cutoff area fill + red propeller plane
                if (phase == AviatorRoundPhase.FLYING) {
                    val startX = w * 0.09f
                    val startY = h * 0.89f
                    val endX = w * curveEndXFrac
                    val endY = h * curveEndYFrac
                    val ctrlX = startX + (endX - startX) * 0.56f
                    val ctrlY = startY - (startY - endY) * 0.10f

                    val fillPath = Path().apply {
                        moveTo(startX, startY)
                        quadraticTo(ctrlX, ctrlY, endX, endY)
                        lineTo(endX, startY)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(AvCurveFillTop, AvCurveFillBottom),
                            startY = endY,
                            endY = startY,
                        ),
                    )

                    val curvePath = Path().apply {
                        moveTo(startX, startY)
                        quadraticTo(ctrlX, ctrlY, endX, endY)
                    }
                    drawPath(
                        path = curvePath,
                        color = AvCurveRed,
                        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
                    )

                    drawVintageRedPlane(tip = Offset(endX, endY), propAngle = propellerAngle)
                }
            }

            // Floating real user cashout tag anchored right under plane tip (only when user actually cashed out)
            if (phase == AviatorRoundPhase.FLYING && cashOutTag != null) {
                Text(
                    text = cashOutTag,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .offset {
                            val xPx = (wDp.toPx() * (curveEndXFrac - 0.10f)).roundToInt()
                            val yPx = (hDp.toPx() * (curveEndYFrac + 0.07f)).roundToInt()
                            IntOffset(xPx, yPx)
                        }
                        .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }

            // Giant bold centered multiplier matching reference screenshot
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                when (phase) {
                    AviatorRoundPhase.WAITING -> {
                        Text(
                            text = "WAITING FOR NEXT ROUND",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.2.sp,
                            ),
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { waitingProgress },
                            color = AvCurveRed,
                            trackColor = Color(0xFF2D3138),
                            modifier = Modifier
                                .width(180.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    }

                    AviatorRoundPhase.FLYING -> {
                        Text(
                            text = formatMult(multiplier),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 62.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-1.5).sp,
                                fontFeatureSettings = "tnum",
                            ),
                            color = Color.White,
                            modifier = Modifier.testTag("aviator_live_multiplier"),
                        )
                    }

                    AviatorRoundPhase.FLEW_AWAY -> {
                        Text(
                            text = "FLEW AWAY!",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                            ),
                            color = Color.White,
                        )
                        Text(
                            text = formatMult(crashPoint),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 56.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-1.2).sp,
                                fontFeatureSettings = "tnum",
                            ),
                            color = Color(0xFFFF3644),
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawVintageRedPlane(tip: Offset, propAngle: Float) {
    rotate(degrees = -14f, pivot = tip) {
        val s = 1.dp.toPx()
        val outline = Color(0xFF2A0004)
        // Main fuselage
        val bodyPath = Path().apply {
            moveTo(tip.x - 38f * s, tip.y - 2f * s)
            lineTo(tip.x + 28f * s, tip.y - 11f * s)
            lineTo(tip.x + 40f * s, tip.y)
            lineTo(tip.x + 26f * s, tip.y + 8f * s)
            lineTo(tip.x - 32f * s, tip.y + 6f * s)
            close()
        }
        drawPath(bodyPath, color = Color(0xFFEB0A26))
        drawPath(bodyPath, color = outline, style = Stroke(width = 1.5f * s))

        // Vertical tail fin
        val tail = Path().apply {
            moveTo(tip.x - 34f * s, tip.y)
            lineTo(tip.x - 45f * s, tip.y - 19f * s)
            lineTo(tip.x - 24f * s, tip.y - 4f * s)
            close()
        }
        drawPath(tail, color = Color(0xFFEB0A26))
        drawPath(tail, color = outline, style = Stroke(width = 1.5f * s))

        // Upper wing
        val wing = Path().apply {
            moveTo(tip.x - 6f * s, tip.y - 8f * s)
            lineTo(tip.x + 16f * s, tip.y - 22f * s)
            lineTo(tip.x + 24f * s, tip.y - 18f * s)
            lineTo(tip.x + 6f * s, tip.y - 6f * s)
            close()
        }
        drawPath(wing, color = Color(0xFFFF243D))
        drawPath(wing, color = outline, style = Stroke(width = 1.4f * s))

        // Subtle dark 'X' side mark matching reference silhouette
        drawLine(outline, Offset(tip.x + 6f * s, tip.y - 4f * s), Offset(tip.x + 14f * s, tip.y + 4f * s), strokeWidth = 1.8f * s)
        drawLine(outline, Offset(tip.x + 14f * s, tip.y - 4f * s), Offset(tip.x + 6f * s, tip.y + 4f * s), strokeWidth = 1.8f * s)

        // Spinning propeller blades at nose
        val propCenter = Offset(tip.x + 40f * s, tip.y)
        val bladeLen = 20f * s
        val rad = propAngle * (PI.toFloat() / 180f)
        val dx = cos(rad) * bladeLen * 0.25f
        val dy = sin(rad) * bladeLen
        drawLine(
            color = Color(0xFFFF3A52),
            start = Offset(propCenter.x - dx, propCenter.y - dy),
            end = Offset(propCenter.x + dx, propCenter.y + dy),
            strokeWidth = 3.2f * s,
            cap = StrokeCap.Round,
        )
        drawCircle(color = Color.White, radius = 3.2f * s, center = propCenter)
    }
}

@Composable
private fun AviatorBetPanelCard(
    state: AviatorPanelState,
    phase: AviatorRoundPhase,
    currentMultiplier: Double,
    testTagPrefix: String,
    onTabChange: (AviatorBetTab) -> Unit,
    onAmountChange: (Long) -> Unit,
    onToggleAutoBet: () -> Unit,
    onToggleAutoCashOut: (Boolean) -> Unit,
    onAutoCashOutStep: (Double) -> Unit,
    onAutoCashOutValueChange: (Double) -> Unit,
    onPrimaryClick: () -> Unit,
) {
    val isCashOut = state.activeInRound && phase == AviatorRoundPhase.FLYING
    val isCancel = state.queuedForNextRound

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_card"),
        shape = RoundedCornerShape(16.dp),
        color = AvPanelBg,
        border = BorderStroke(1.dp, AvPanelBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Centered Bet / Auto segmented pill switch
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = AvDarkTrack,
                border = BorderStroke(1.dp, Color(0xFF23252A)),
                modifier = Modifier
                    .width(214.dp)
                    .height(32.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp),
                ) {
                    listOf(AviatorBetTab.BET to "Bet", AviatorBetTab.AUTO to "Auto").forEach { (tab, label) ->
                        val selected = state.selectedTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) AvActiveTab else Color.Transparent)
                                .clickable { onTabChange(tab) }
                                .testTag("${testTagPrefix}_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (selected) Color.White else Color(0xFF8E939C),
                            )
                        }
                    }
                }
            }

            // Main Row: Left stepper + 2x2 presets | Right tall glossy action button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(0.45f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = AvDarkTrack,
                        border = BorderStroke(1.dp, Color(0xFF282B30)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            StepperCircleButton(
                                icon = Icons.Rounded.Remove,
                                contentDescription = "Decrease bet",
                                onClick = { onAmountChange(state.betAmount - 1L) },
                            )
                            Text(
                                text = formatMoney(state.betAmount),
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFeatureSettings = "tnum",
                                ),
                                modifier = Modifier.testTag("${testTagPrefix}_amount"),
                            )
                            StepperCircleButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Increase bet",
                                onClick = { onAmountChange(state.betAmount + 1L) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PresetBetChip(1L, Modifier.weight(1f)) { onAmountChange(1L) }
                        PresetBetChip(10L, Modifier.weight(1f)) { onAmountChange(10L) }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PresetBetChip(100L, Modifier.weight(1f)) { onAmountChange(100L) }
                        PresetBetChip(500L, Modifier.weight(1f)) { onAmountChange(500L) }
                    }
                }

                // Exact real-app glossy green white-bordered Bet button matching Screenshot 1
                val btnBrush = when {
                    isCashOut -> Brush.verticalGradient(listOf(AvCashOutTop, AvCashOutBottom))
                    isCancel -> Brush.verticalGradient(listOf(AvCancelRedTop, AvCancelRedBottom))
                    else -> Brush.verticalGradient(listOf(AvGreenBtnTop, AvGreenBtnMid, AvGreenBtnBottom))
                }
                val lipColor = when {
                    isCashOut -> AvCashOutLip
                    isCancel -> AvCancelRedLip
                    else -> AvGreenBtnLip
                }
                val borderRim = Color.White.copy(alpha = 0.90f)
                val primaryTextColor = Color.White

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(0.55f)
                        .height(102.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(lipColor)
                        .clickable(onClick = onPrimaryClick)
                        .testTag("${testTagPrefix}_action_button"),
                ) {
                    val isNarrow = maxWidth < 180.dp
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 2.5.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(btnBrush)
                            .border(1.5.dp, borderRim, RoundedCornerShape(16.dp))
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            when {
                                isCashOut -> {
                                    val payoutLabel = "₹${formatMoneyDouble(state.betAmount * currentMultiplier)}"
                                    Text(
                                        text = "Cash Out",
                                        fontSize = if (isNarrow) 23.sp else 26.sp,
                                        lineHeight = 28.sp,
                                        fontWeight = FontWeight.Black,
                                        color = primaryTextColor,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = payoutLabel,
                                        fontSize = when {
                                            payoutLabel.length >= 11 -> 20.sp
                                            payoutLabel.length >= 9 -> 24.sp
                                            else -> 28.sp
                                        },
                                        lineHeight = 30.sp,
                                        fontWeight = FontWeight.Black,
                                        color = primaryTextColor,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFeatureSettings = "tnum",
                                        ),
                                    )
                                }

                                isCancel -> {
                                    Text(
                                        text = "Cancel",
                                        fontSize = if (isNarrow) 26.sp else 30.sp,
                                        lineHeight = 32.sp,
                                        fontWeight = FontWeight.Black,
                                        color = primaryTextColor,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = "Waiting...",
                                        fontSize = 17.sp,
                                        lineHeight = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White.copy(alpha = 0.92f),
                                        maxLines = 1,
                                    )
                                }

                                else -> {
                                    val amountText = formatMoney(state.betAmount)
                                    val bigAmountSize = when {
                                        amountText.length >= 8 -> 20.sp
                                        amountText.length >= 7 -> 23.sp
                                        isNarrow -> 27.sp
                                        else -> 31.sp
                                    }
                                    Text(
                                        text = "Bet",
                                        fontSize = if (isNarrow) 19.sp else 21.sp,
                                        lineHeight = 23.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = primaryTextColor,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    fontSize = bigAmountSize,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White,
                                                ),
                                            ) {
                                                append(amountText)
                                            }
                                            withStyle(
                                                SpanStyle(
                                                    fontSize = if (isNarrow) 15.sp else 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                ),
                                            ) {
                                                append(" INR")
                                            }
                                        },
                                        maxLines = 1,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFeatureSettings = "tnum",
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Auto Row visible on Auto tab matching Panel 2 of reference screenshot
            if (state.selectedTab == AviatorBetTab.AUTO) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        onClick = onToggleAutoBet,
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.2.dp, AvEmeraldBorder),
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = if (state.autoBetEnabled) {
                                        listOf(Color(0xFF20AA74), Color(0xFF106A47))
                                    } else {
                                        listOf(Color(0xFF1E7152), Color(0xFF124734))
                                    },
                                ),
                            )
                            .testTag("${testTagPrefix}_auto_bet_button"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 22.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (state.autoBetEnabled) "Auto ON" else "Auto Bet",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Cash Out",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Switch(
                            checked = state.autoCashOutEnabled,
                            onCheckedChange = onToggleAutoCashOut,
                            modifier = Modifier
                                .scale(0.84f)
                                .testTag("${testTagPrefix}_auto_cashout_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF1EA362),
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color(0xFF42454A),
                                uncheckedBorderColor = Color.Transparent,
                                checkedBorderColor = Color.Transparent,
                            ),
                        )
                    }

                    val focusManager = LocalFocusManager.current
                    var autoInputText by remember {
                        mutableStateOf(String.format(java.util.Locale.US, "%.2f", state.autoCashOutTarget))
                    }
                    var isAutoInputFocused by remember { mutableStateOf(false) }

                    LaunchedEffect(state.autoCashOutTarget, isAutoInputFocused) {
                        if (!isAutoInputFocused) {
                            autoInputText = String.format(java.util.Locale.US, "%.2f", state.autoCashOutTarget)
                        }
                    }

                    fun commitAutoInput() {
                        val parsed = autoInputText.toDoubleOrNull()
                        val clamped = (parsed ?: state.autoCashOutTarget).coerceIn(1.01, 100.00)
                        onAutoCashOutValueChange(((clamped * 100.0).roundToInt() / 100.0))
                        autoInputText = String.format(java.util.Locale.US, "%.2f", clamped)
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = AvDarkTrack,
                        border = BorderStroke(
                            1.dp,
                            if (isAutoInputFocused) Color(0xFF4ADE80) else Color(0xFF282B30),
                        ),
                        modifier = Modifier.height(34.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            StepperCircleButton(
                                icon = Icons.Rounded.Remove,
                                contentDescription = "Decrease auto cash out",
                                onClick = {
                                    focusManager.clearFocus()
                                    onAutoCashOutStep(-0.10)
                                },
                                visualSizeDp = 24,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.widthIn(min = 42.dp, max = 56.dp),
                            ) {
                                BasicTextField(
                                    value = autoInputText,
                                    onValueChange = { raw ->
                                        val cleaned = buildString {
                                            var seenDot = false
                                            var decimals = 0
                                            for (ch in raw) {
                                                if (ch.isDigit()) {
                                                    if (!seenDot || decimals < 2) {
                                                        append(ch)
                                                        if (seenDot) decimals++
                                                    }
                                                } else if (ch == '.' && !seenDot) {
                                                    append(ch)
                                                    seenDot = true
                                                }
                                            }
                                        }.take(6)
                                        autoInputText = cleaned
                                        val parsed = cleaned.toDoubleOrNull()
                                        if (parsed != null && parsed in 1.01..100.00) {
                                            onAutoCashOutValueChange(((parsed * 100.0).roundToInt() / 100.0))
                                        }
                                    },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.labelLarge.copy(
                                        color = Color.White,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    cursorBrush = SolidColor(Color(0xFF4ADE80)),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Done,
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            commitAutoInput()
                                            focusManager.clearFocus()
                                        },
                                    ),
                                    modifier = Modifier
                                        .widthIn(min = 30.dp, max = 46.dp)
                                        .onFocusChanged { focusState ->
                                            val nowFocused = focusState.isFocused
                                            if (isAutoInputFocused && !nowFocused) {
                                                commitAutoInput()
                                            }
                                            isAutoInputFocused = nowFocused
                                        }
                                        .testTag("${testTagPrefix}_auto_cashout_input"),
                                )
                                Text(
                                    text = "x",
                                    color = Color(0xFFB5BAC4),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                            StepperCircleButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Increase auto cash out",
                                onClick = {
                                    focusManager.clearFocus()
                                    onAutoCashOutStep(0.10)
                                },
                                visualSizeDp = 24,
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class CashOutToastData(
    val multiplier: Double,
    val payout: Long,
    val token: Long,
)

@Composable
private fun AviatorGlassCashOutToast(
    multiplier: Double,
    payout: Long,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 390.dp)
            .shadow(16.dp, RoundedCornerShape(18.dp), ambientColor = Color(0xFF22C55E), spotColor = Color(0xFF22C55E))
            .testTag("aviator_cashout_glass_toast"),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.4.dp,
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF6EFFB0), Color(0xAAFFFFFF), Color(0xFFFFD54F)),
            ),
        ),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xE0104632),
                            Color(0xE606261B),
                        ),
                    ),
                )
                .padding(horizontal = 14.dp, vertical = 11.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A))))
                        .border(1.2.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Cashed out",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "You have cashed out!",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                    )
                    Text(
                        text = "Multiplier: ${formatMult(multiplier)}",
                        color = Color(0xFF9DF2C8),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFE57F), Color(0xFFF59E0B))))
                        .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "+₹%,d".format(payout),
                        color = Color(0xFF281300),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    visualSizeDp: Int = 28,
) {
    Box(
        modifier = Modifier
            .size((visualSizeDp + 4).dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(visualSizeDp.dp)
                .clip(CircleShape)
                .background(Color(0xFF2A2C30)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size((visualSizeDp * 0.58f).dp),
            )
        }
    }
}

@Composable
private fun PresetBetChip(
    amount: Long,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = AvPresetChip,
        border = BorderStroke(0.8.dp, AvPresetBorder),
        modifier = modifier.height(25.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = amount.toString(),
                color = Color(0xFFDDE1E7),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
            )
        }
    }
}
