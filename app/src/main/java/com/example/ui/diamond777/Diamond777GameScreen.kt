package com.example.ui.diamond777

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import com.example.audio.Spin567AudioManager
import com.example.ui.components.WinResultDialog
import com.example.ui.viewmodel.SpinResult
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.firebase.FsGameHistory
import com.example.firebase.FsPukaarUserStats
import com.example.ui.aviator.AviatorEmeraldMenuPopup
import com.example.ui.aviator.AviatorRecordsTableOverlay
import com.example.ui.aviator.AviatorSupportDialog
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sin

private val BET_STEPS = PukaarGameEngine.BET_STEPS

@Composable
fun Diamond777GameScreen(
    totalBalance: Long,
    configuredRtpPercent: Double = PukaarGameEngine.DEFAULT_RTP_PERCENT,
    myPukaarStats: FsPukaarUserStats = FsPukaarUserStats(),
    soundEnabled: Boolean = true,
    unreadInboxCount: Int = 0,
    myGameHistory: List<FsGameHistory> = emptyList(),
    onBackToLobby: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onToggleSound: () -> Unit = {},
    onSendSupportMessage: suspend (String) -> Boolean = { false },
    onPlacePukaarBet: suspend (txId: String, betAmount: Long) -> Result<Pair<Long, Long>>,
    onSettlePukaarSpin: suspend (
        txId: String,
        betAmount: Long,
        reelGrid: String,
        winningPayline: String,
        winningLabel: String,
        multiplier: String,
        winAmount: Long,
        isFreeRespin: Boolean,
        configuredRtp: Double,
    ) -> Result<Pair<Long, Long>>,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val latestBalance by rememberUpdatedState(totalBalance)
    val latestRtp by rememberUpdatedState(configuredRtpPercent.coerceIn(PukaarGameEngine.MIN_RTP_PERCENT, PukaarGameEngine.MAX_RTP_PERCENT))
    val latestPlaceBet by rememberUpdatedState(onPlacePukaarBet)
    val latestSettleSpin by rememberUpdatedState(onSettlePukaarSpin)
    val latestShowMessage by rememberUpdatedState(onShowMessage)

    val cyclePrefs = remember(context, isInspection) {
        if (isInspection) null else context.getSharedPreferences("pukaar_cycle_prefs", Context.MODE_PRIVATE)
    }
    var cycleState by remember(cyclePrefs) {
        val raw = cyclePrefs?.getString("cycle_v1", null)
        mutableStateOf(PukaarGameEngine.WinLossCycleState.parse(raw))
    }

    // Live Cloud Firestore-backed economy snapshot (tracks paid spins, total bets, total payouts)
    // Enforces 80% Admin Profit / max 20% User Payout budget immediately with zero lag.
    var localEconomy by remember {
        mutableStateOf(
            PukaarGameEngine.EconomySnapshot(
                paidSpins = myPukaarStats.paidSpinCount,
                totalBets = myPukaarStats.totalBets,
                totalPayouts = myPukaarStats.totalPayouts,
            ),
        )
    }
    LaunchedEffect(myPukaarStats.paidSpinCount, myPukaarStats.totalBets, myPukaarStats.totalPayouts) {
        if (myPukaarStats.totalBets > localEconomy.totalBets || myPukaarStats.paidSpinCount > localEconomy.paidSpins) {
            localEconomy = PukaarGameEngine.EconomySnapshot(
                paidSpins = myPukaarStats.paidSpinCount,
                totalBets = myPukaarStats.totalBets,
                totalPayouts = myPukaarStats.totalPayouts,
            )
            if (myPukaarStats.paidSpinCount > cycleState.spinCount) {
                val syncedCycle = cycleState.copy(spinCount = myPukaarStats.paidSpinCount)
                cycleState = syncedCycle
                cyclePrefs?.edit()?.putString("cycle_v1", syncedCycle.serialize())?.apply()
            }
        }
    }

    // Optimistic balance delta for zero-lag balance updates while Firestore transactions settle in background
    var pendingBalanceDelta by remember { mutableLongStateOf(0L) }
    val displayedBalance = (totalBalance + pendingBalanceDelta).coerceAtLeast(0L)
    val latestDisplayedBalance by rememberUpdatedState(displayedBalance)

    // Strictly ordered background ledger chain so Firestore transactions never collide on users/{uid}
    var lastLedgerJob by remember { mutableStateOf<Job?>(null) }

    var betIndex by remember { mutableIntStateOf(0) }
    val betAmount = BET_STEPS[betIndex]

    var reelGrid by remember {
        mutableStateOf(
            listOf(
                listOf(SlotSymbol.BLUE_7, SlotSymbol.MULT_2X, SlotSymbol.BLUE_7),
                listOf(SlotSymbol.PURPLE_BAR2, SlotSymbol.GREEN_BAR, SlotSymbol.GOLD_BAR3),
                listOf(SlotSymbol.RED_7, SlotSymbol.MULT_5X, SlotSymbol.RED_7),
            ),
        )
    }
    // Smooth vertical scroll strips (index 0..2). Each strip contains spinning filler symbols ending in final 3 symbols.
    var reelStrips by remember { mutableStateOf(reelGrid) }
    val reelOffsets = remember { List(3) { Animatable(0f) } }

    var isSpinning by remember { mutableStateOf(false) }
    var spinInFlight by remember { mutableStateOf(false) }
    var autoSpinEnabled by remember { mutableStateOf(false) }
    var turboEnabled by remember { mutableStateOf(false) }
    var lastWinAmount by remember { mutableLongStateOf(0L) }
    var winBannerText by remember { mutableStateOf<String?>(null) }
    var winnerDialogData by remember { mutableStateOf<PukaarWinDialogData?>(null) }
    var winningLineIndex by remember { mutableStateOf<Int?>(null) }
    var winningCells by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    var respinActive by remember { mutableStateOf(false) }
    var pendingFreeRespin by remember { mutableStateOf(false) }

    var showHistoryOverlay by remember { mutableStateOf(false) }
    var showMenuPopup by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var musicEnabled by remember { mutableStateOf(true) }

    val soundEngine = remember { Diamond777SoundEngine() }
    val spinAudioManager = remember(context) { Spin567AudioManager(context.applicationContext) }
    LaunchedEffect(soundEnabled) { soundEngine.setSoundEnabled(soundEnabled) }
    DisposableEffect(spinAudioManager) {
        onDispose {
            soundEngine.release()
            spinAudioManager.releaseAll()
        }
    }

    // Continuous smooth 3D LED light chase animation (0f..1f)
    val infiniteTransition = rememberInfiniteTransition(label = "diamond_led_chase")
    val chasePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "led_phase",
    )

    val recentMultipliers = remember(myGameHistory) {
        val fromCloud = myGameHistory
            .filter { it.gameName.contains("pukaar", true) || it.gameName.contains("777", true) }
            .take(10)
            .mapNotNull { it.multiplier.replace("x", "", true).toDoubleOrNull() }
        fromCloud.ifEmpty { listOf(5.0, 2.0, 1.0, 4.0, 0.5, 2.0, 3.0, 10.0, 1.0, 5.0) }
    }

    fun executeSpin(isFreeRespin: Boolean = false) {
        // Strict guard preventing multiple simultaneous spin requests
        if (isSpinning || spinInFlight) return
        val activeBet = betAmount
        if (!isFreeRespin && activeBet > latestDisplayedBalance) {
            autoSpinEnabled = false
            latestShowMessage("Insufficient balance! Tap + to add coins.")
            return
        }

        val txId = PukaarGameEngine.newTransactionId()
        val activeRtp = latestRtp

        // 0ms instant UI start: lock spin, clear old win highlights, and apply optimistic bet deduction
        spinInFlight = true
        isSpinning = true
        respinActive = isFreeRespin
        winningLineIndex = null
        winningCells = emptySet()
        winnerDialogData = null
        winBannerText = if (isFreeRespin) "FREE RESPIN!" else null
        lastWinAmount = 0L
        if (soundEnabled) {
            spinAudioManager.playSpinSound()
        }

        if (!isFreeRespin) {
            pendingBalanceDelta -= activeBet
        }

        // Instant outcome selection combining:
        // 1) Exact 4-band cycle (1-4: 1 win, 5-10: 1 win, 11-20: 1 win, 21-50: 3 wins; 51+: 80% loss / 20% win)
        // 2) Live Cloud Firestore 80% Admin Profit / max 20% User Payout budget check
        val (shouldWin, nextCycleState) = if (isFreeRespin) {
            val freeWin = PukaarGameEngine.nextSpinDecision(cycleState, winRatePercent = 20).first
            freeWin to cycleState
        } else {
            PukaarGameEngine.nextSpinDecision(
                state = cycleState,
                winRatePercent = PukaarGameEngine.DEFAULT_WIN_RATE_PERCENT,
            )
        }
        val activeEconomy = localEconomy
        val finalGrid = PukaarGameEngine.generateBudgetedOutcomeGrid(
            shouldWin = shouldWin,
            betAmount = activeBet,
            economy = activeEconomy,
            targetRtpPercent = activeRtp,
        )
        val previewEval = PukaarGameEngine.evaluateGrid(finalGrid, activeBet)
        if (!isFreeRespin) {
            cycleState = nextCycleState
            cyclePrefs?.edit()?.putString("cycle_v1", nextCycleState.serialize())?.apply()
            localEconomy = activeEconomy.copy(
                paidSpins = activeEconomy.paidSpins + 1,
                totalBets = activeEconomy.totalBets + activeBet,
                totalPayouts = activeEconomy.totalPayouts + previewEval.winAmount,
            )
        } else if (previewEval.winAmount > 0L) {
            localEconomy = activeEconomy.copy(
                totalPayouts = activeEconomy.totalPayouts + previewEval.winAmount,
            )
        }

        // Snappy smooth vertical scrolling strips — starts immediately on tap!
        val fillerCounts = if (turboEnabled) listOf(6, 9, 12) else listOf(10, 14, 18)
        val durationsMs = if (turboEnabled) listOf(300, 420, 540) else listOf(520, 720, 920)
        val previousGrid = reelGrid
        val newStrips = List(3) { col ->
            val fillers = List(fillerCounts[col]) {
                PukaarGameEngine.pickWeightedSymbol(allowMultiplier = col == 1, targetRtpPercent = activeRtp)
            }
            // Strip goes top -> bottom: [final 3] + [fillers] + [previous 3] so scrolling downward reveals final 3!
            finalGrid[col] + fillers + previousGrid[col]
        }
        reelStrips = newStrips

        val priorLedgerJob = lastLedgerJob

        scope.launch {
            // Fire atomic Firestore bet debit CONCURRENTLY in background so reels NEVER wait on network
            val betDeferred = if (!isFreeRespin) {
                async {
                    priorLedgerJob?.join()
                    latestPlaceBet(txId, activeBet)
                }
            } else {
                null
            }

            // Snap each reel cleanly to previous 3 rows on frame 0
            for (col in 0..2) {
                reelOffsets[col].snapTo((newStrips[col].size - 3).toFloat())
            }

            val tickJob = launch {
                val maxDur = durationsMs.last().toLong()
                var elapsed = 0L
                val stepMs = if (turboEnabled) 55L else 70L
                while (elapsed < maxDur - 90L) {
                    soundEngine.playSpinTick()
                    delay(stepMs)
                    elapsed += stepMs
                }
            }

            // Smooth staggered vertical scroll stops
            coroutineScope {
                for (col in 0..2) {
                    launch {
                        reelOffsets[col].animateTo(
                            targetValue = 0f,
                            animationSpec = tween(
                                durationMillis = durationsMs[col],
                                easing = FastOutSlowInEasing,
                            ),
                        )
                        soundEngine.playReelStop()
                    }
                }
            }
            tickJob.cancel()
            spinAudioManager.stopSpinSound()

            // Lock visible grid cleanly to final 3 rows
            reelGrid = finalGrid
            reelStrips = finalGrid
            for (col in 0..2) {
                reelOffsets[col].snapTo(0f)
            }

            // Verify background bet debit (usually already completed while reels spun!)
            var balanceAfterBet = latestDisplayedBalance
            if (betDeferred != null) {
                val betResult = betDeferred.await()
                if (betResult.isFailure) {
                    // Revert optimistic bet deduction, cycle step, and economy snapshot on server failure
                    pendingBalanceDelta += activeBet
                    localEconomy = activeEconomy
                    cycleState = cycleState.copy(spinCount = (cycleState.spinCount - 1).coerceAtLeast(0))
                    cyclePrefs?.edit()?.putString("cycle_v1", cycleState.serialize())?.apply()
                    autoSpinEnabled = false
                    isSpinning = false
                    spinInFlight = false
                    respinActive = false
                    val msg = betResult.exceptionOrNull()?.localizedMessage ?: "Unable to place bet. Check connection."
                    latestShowMessage(msg)
                    return@launch
                } else {
                    // Server balance now reflects bet debit; remove this bet's optimistic delta
                    pendingBalanceDelta += activeBet
                    betResult.getOrNull()?.let { (cur, win) -> balanceAfterBet = cur + win }
                }
            }

            // Evaluate all 5 paylines immediately
            val eval = PukaarGameEngine.evaluateGrid(finalGrid, activeBet)
            winningLineIndex = eval.winningLineIndex
            winningCells = eval.winningCells
            lastWinAmount = eval.winAmount

            val multDisplay = if (eval.winAmount > 0L) "${eval.multiplierApplied}x" else "0x"
            val expectedFinalBalance = (balanceAfterBet + eval.winAmount).coerceAtLeast(0L)

            // Instant Winner Dialog & fanfare (0ms wait — do NOT block UI on Firestore settle round-trip!)
            if (eval.winAmount > 0L) {
                pendingBalanceDelta += eval.winAmount
                winBannerText = "${eval.label}  +₹${eval.winAmount}"
                soundEngine.playWinFanfare(bigWin = eval.winAmount >= activeBet * 5L)
                winnerDialogData = PukaarWinDialogData(
                    combinationLabel = eval.label,
                    paylineName = eval.winningPaylineName,
                    multiplierApplied = eval.multiplierApplied,
                    winAmount = eval.winAmount,
                    betAmount = if (isFreeRespin) 0L else activeBet,
                    finalBalance = expectedFinalBalance,
                    txId = txId,
                    isFreeRespin = isFreeRespin,
                )
            } else {
                winBannerText = null
            }

            // Settle atomically in background (duplicate payout guard + immutable spin & wallet ledger records)
            val prevBeforeSettle = lastLedgerJob
            val settleJob = scope.launch {
                if (isFreeRespin) prevBeforeSettle?.join()
                val settleResult = latestSettleSpin(
                    txId,
                    if (isFreeRespin) 0L else activeBet,
                    PukaarGameEngine.encodeGrid(finalGrid),
                    eval.winningPaylineName,
                    eval.label,
                    multDisplay,
                    eval.winAmount,
                    isFreeRespin,
                    activeRtp,
                )
                if (eval.winAmount > 0L) {
                    pendingBalanceDelta -= eval.winAmount
                }
                if (settleResult.isSuccess) {
                    val balPair = settleResult.getOrNull()
                    if (balPair != null && winnerDialogData?.txId == txId) {
                        winnerDialogData = winnerDialogData?.copy(finalBalance = balPair.first + balPair.second)
                    }
                } else {
                    latestShowMessage("Network issue saving spin result. Check history before retrying.")
                }
            }
            lastLedgerJob = settleJob

            isSpinning = false
            spinInFlight = false

            if (eval.triggersRespin && !isFreeRespin) {
                respinActive = true
                winBannerText = "${eval.multiplierApplied}x RESPIN!"
                soundEngine.playRespinChime()
                if (winnerDialogData != null) {
                    pendingFreeRespin = true
                } else {
                    delay(450L)
                    executeSpin(isFreeRespin = true)
                    return@launch
                }
            }

            respinActive = false
            if (autoSpinEnabled && winnerDialogData == null && expectedFinalBalance >= activeBet) {
                delay(if (turboEnabled) 260L else 480L)
                if (autoSpinEnabled && winnerDialogData == null) executeSpin(isFreeRespin = false)
            } else if (autoSpinEnabled && expectedFinalBalance < activeBet) {
                autoSpinEnabled = false
                latestShowMessage("Auto Spin stopped • Low balance")
            }
        }
    }

    val previewBg = if (LocalInspectionMode.current) painterResource(R.drawable.img_casino_hall_bg_1798367039466) else null
    val previewLogo = if (LocalInspectionMode.current) painterResource(R.drawable.img_diamond_777_marquee_1798367039029) else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0018)),
    ) {
        // Blurred luxury casino hall interior background
        AsyncImage(
            model = R.drawable.img_casino_hall_bg_1798367039466,
            contentDescription = "Casino hall background",
            placeholder = previewBg,
            error = previewBg,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle dark vignette for neon contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color(0xFF0B0022).copy(alpha = 0.45f),
                            Color(0xFF060012).copy(alpha = 0.85f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Diamond777TopBar(
                totalBalance = displayedBalance,
                menuOpen = showMenuPopup,
                onLobbyClick = onBackToLobby,
                onAddMoneyClick = onAddMoneyClick,
                onHistoryClick = {
                    showMenuPopup = false
                    showHistoryOverlay = !showHistoryOverlay
                },
                onMenuClick = {
                    showHistoryOverlay = false
                    showMenuPopup = !showMenuPopup
                },
            )

            Box(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Main Neon Arcade Cabinet Container framed with cyan/purple 3D rails
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // 1. Marquee Header with 3D Chasing Small LED Bulb Arch
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            AsyncImage(
                                model = R.drawable.img_diamond_777_marquee_1798367039029,
                                contentDescription = "Diamond 777 marquee header",
                                placeholder = previewLogo,
                                error = previewLogo,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(148.dp)
                                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                            )
                            // Chasing small dot 3D bulbs arched over header
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                val count = 19
                                for (i in 0 until count) {
                                    val t = i.toFloat() / (count - 1)
                                    val x = size.width * (0.04f + 0.92f * t)
                                    val archY = size.height * (0.28f - 0.24f * sin(t * Math.PI).toFloat())
                                    val wave = 0.4f + 0.6f * (0.5f + 0.5f * sin((i * 0.7f - chasePhase * 6.283f).toDouble()).toFloat())
                                    val bulbColor = when (i % 3) {
                                        0 -> Color(0xFFFF45E8)
                                        1 -> Color(0xFF47F0FF)
                                        else -> Color(0xFFFFE56D)
                                    }
                                    draw3DLedDot(Offset(x, archY), 2.7.dp.toPx(), bulbColor, wave)
                                }
                            }
                        }

                        // Cabinet Neon Side-Framed Body
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFF28055E), Color(0xFF140333), Color(0xFF19064A)),
                                    ),
                                )
                                .border(
                                    width = 2.2.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFFE040FB), DiamondNeonCyan, Color(0xFF3A7BFF)),
                                    ),
                                    shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            // Small dot 3D LED matrix strip directly beneath marquee
                            DiamondDotMatrixRow(chasePhase = chasePhase)

                            // Paytable card
                            Diamond777PaytableCard(betAmount = betAmount)

                            // 5-Line Multiplier / Respin diagram
                            MultiplierRespinDiagram(
                                betAmount = betAmount,
                                winningLineIndex = winningLineIndex,
                                respinGlowActive = respinActive,
                                chasePhase = chasePhase,
                            )

                            // 3-Reel Metallic Cylindrical Window framed with Small 3D Blue LED Dots
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(216.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1B1040))
                                    .border(2.dp, DiamondNeonCyan, RoundedCornerShape(12.dp)),
                            ) {
                                // White/silver metallic curved drum background
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color(0xFF7B839B),
                                                    Color(0xFFDDE4F0),
                                                    Color(0xFFFFFFFF),
                                                    Color(0xFFE8EEF8),
                                                    Color(0xFF7D859C),
                                                ),
                                            ),
                                        ),
                                ) {
                                    val rowHeightDp = 65.33.dp
                                    val rowHeightPx = with(LocalDensity.current) { rowHeightDp.toPx() }
                                    for (col in 0..2) {
                                        val strip = reelStrips[col]
                                        val scrollRowOffset = reelOffsets[col].value
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clipToBounds(),
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .wrapContentHeight(unbounded = true, align = Alignment.Top)
                                                    .graphicsLayer {
                                                        translationY = -scrollRowOffset * rowHeightPx
                                                    },
                                            ) {
                                                strip.forEachIndexed { rowIdx, sym ->
                                                    val isWin = !isSpinning && (col to rowIdx) in winningCells
                                                    SlotSymbolCell(
                                                        symbol = sym,
                                                        isWinningCell = isWin,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(rowHeightDp),
                                                    )
                                                }
                                            }
                                            // Cylindrical top & bottom shadow vignette
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            0f to Color.Black.copy(alpha = 0.42f),
                                                            0.16f to Color.Transparent,
                                                            0.84f to Color.Transparent,
                                                            1f to Color.Black.copy(alpha = 0.48f),
                                                        ),
                                                    ),
                                            )
                                        }
                                        if (col < 2) {
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .fillMaxHeight()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(Color(0xFF4F2B99), Color(0xFFFFFFFF), Color(0xFF4F2B99)),
                                                        ),
                                                    ),
                                            )
                                        }
                                    }
                                }

                                // Diagonal & horizontal payline overlay wires inside reel window
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                ) {
                                    val w = size.width
                                    val h = size.height
                                    val lines = listOf(
                                        Triple(0, Offset(0f, h * 0.16f) to Offset(w, h * 0.84f), Color(0xFFFF8A33)),
                                        Triple(1, Offset(0f, h * 0.17f) to Offset(w, h * 0.17f), Color(0xFF42A5F5)),
                                        Triple(2, Offset(0f, h * 0.50f) to Offset(w, h * 0.50f), Color(0xFF4CEB5A)),
                                        Triple(3, Offset(0f, h * 0.83f) to Offset(w, h * 0.83f), Color(0xFFE040FB)),
                                        Triple(4, Offset(0f, h * 0.84f) to Offset(w, h * 0.16f), Color(0xFFFFE066)),
                                    )
                                    lines.forEach { (idx, pair, c) ->
                                        val isWinner = winningLineIndex == idx
                                        drawLine(
                                            color = if (isWinner) c else c.copy(alpha = 0.18f),
                                            start = pair.first,
                                            end = pair.second,
                                            strokeWidth = if (isWinner) 4.dp.toPx() else 1.2.dp.toPx(),
                                        )
                                    }
                                }

                                // Animated Small Dot 3D LED Bulb Frame surrounding the 3 reels!
                                ReelFrame3DLedDots(
                                    chasePhase = chasePhase,
                                    isWinning = lastWinAmount > 0L || respinActive,
                                    modifier = Modifier.fillMaxSize(),
                                )

                                // Glowing Win / Respin Banner over center reel
                                if (winBannerText != null) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFF1A0038).copy(alpha = 0.92f),
                                        border = BorderStroke(2.dp, Color(0xFFFFE56D)),
                                        shadowElevation = 10.dp,
                                        modifier = Modifier.align(Alignment.Center),
                                    ) {
                                        Text(
                                            text = winBannerText.orEmpty(),
                                            color = Color(0xFFFFE56D),
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
                                        )
                                    }
                                }
                            }

                            // Glowing 3D diamond facet bar below the reels
                            BottomDiamondFacetBar(chasePhase = chasePhase)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Bottom Curved Sparkling Arcade Console + Exact Controls Row
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF3E0A78), Color(0xFF1A0644), Color(0xFF0A0224)),
                                ),
                            )
                            .border(
                                width = 1.6.dp,
                                color = Color(0xFFC06BFF).copy(alpha = 0.7f),
                                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                            ),
                    ) {
                        // Twinkling small 3D light dot sparkles on console background
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp),
                        ) {
                            val stars = listOf(
                                0.08f to 0.25f, 0.16f to 0.65f, 0.24f to 0.18f, 0.34f to 0.50f,
                                0.44f to 0.22f, 0.55f to 0.40f, 0.64f to 0.18f, 0.76f to 0.46f,
                                0.86f to 0.22f, 0.93f to 0.58f,
                            )
                            stars.forEachIndexed { idx, (fx, fy) ->
                                val tw = 0.3f + 0.7f * (0.5f + 0.5f * sin((idx * 1.3f + chasePhase * 6.283f).toDouble()).toFloat())
                                draw3DLedDot(Offset(size.width * fx, size.height * fy), 1.6.dp.toPx(), Color(0xFFE0B0FF), tw)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            // Auto Spin button (left glossy emerald)
                            Surface(
                                onClick = {
                                    soundEngine.playButtonClick()
                                    autoSpinEnabled = !autoSpinEnabled
                                    if (autoSpinEnabled && !isSpinning) executeSpin(false)
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.6.dp, if (autoSpinEnabled) Color(0xFFFFE56D) else Color(0xFF6EFFB8)),
                                modifier = Modifier
                                    .width(58.dp)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            if (autoSpinEnabled) listOf(Color(0xFFF5A623), Color(0xFFB35E00))
                                            else listOf(Color(0xFF28E04A), Color(0xFF0A8A2A)),
                                        ),
                                    )
                                    .testTag("diamond_auto_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Autorenew,
                                        contentDescription = "Auto Spin",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }

                            // Center: TOTAL BET digital control with cyan "-" and "+" buttons
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "TOTAL BET",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp,
                                )
                                Row(
                                    modifier = Modifier
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.Black)
                                        .border(1.dp, Color(0xFF33E8FF).copy(alpha = 0.7f), RoundedCornerShape(6.dp)),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CyanStepButton(Icons.Rounded.Remove, "Decrease bet") {
                                        if (!isSpinning && betIndex > 0) {
                                            soundEngine.playButtonClick()
                                            betIndex -= 1
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(68.dp)
                                            .fillMaxHeight(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = betAmount.toString(),
                                            color = Color.White,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.testTag("diamond_bet_amount"),
                                        )
                                    }
                                    CyanStepButton(Icons.Rounded.Add, "Increase bet") {
                                        if (!isSpinning && betIndex < BET_STEPS.lastIndex) {
                                            soundEngine.playButtonClick()
                                            betIndex += 1
                                        }
                                    }
                                }
                            }

                            // Turbo 1.0X / 2.0X button
                            Surface(
                                onClick = {
                                    soundEngine.playButtonClick()
                                    turboEnabled = !turboEnabled
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.3.dp, if (turboEnabled) Color(0xFFFFE56D) else Color(0xFF7BE8FF)),
                                modifier = Modifier
                                    .width(46.dp)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            if (turboEnabled) listOf(Color(0xFFAA42FF), Color(0xFF560A9C))
                                            else listOf(Color(0xFF28B5FF), Color(0xFF0A66D6)),
                                        ),
                                    )
                                    .testTag("diamond_turbo_button"),
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ElectricBolt,
                                        contentDescription = "Turbo Speed",
                                        tint = if (turboEnabled) Color(0xFFFFE56D) else Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = if (turboEnabled) "2.0X" else "1.0X",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                    )
                                }
                            }

                            // Giant Neon Green SPIN button
                            Surface(
                                onClick = {
                                    soundEngine.playButtonClick()
                                    if (!isSpinning) executeSpin(false)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Transparent,
                                border = BorderStroke(2.dp, Color(0xFFC8FF99)),
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            if (isSpinning) listOf(Color(0xFFFFC233), Color(0xFFD96E00))
                                            else listOf(Color(0xFF5EF01C), Color(0xFF1BB800), Color(0xFF0E7A00)),
                                        ),
                                    )
                                    .testTag("diamond_spin_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = when {
                                            respinActive -> "RESPIN"
                                            isSpinning -> "..."
                                            else -> "SPIN"
                                        },
                                        color = Color.White,
                                        fontSize = if (respinActive) 18.sp else 26.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.8.sp,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }

                // Scrim for overlays
                if (showHistoryOverlay || showMenuPopup) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = if (showHistoryOverlay) 0.58f else 0.25f))
                            .clickable {
                                showHistoryOverlay = false
                                showMenuPopup = false
                            },
                    )
                }

                // Live emerald Betting Records / Historical Results table
                AviatorRecordsTableOverlay(
                    visible = showHistoryOverlay,
                    recentMultipliers = recentMultipliers,
                    myGameHistory = myGameHistory,
                    onDismiss = { showHistoryOverlay = false },
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                // Emerald Menu Popup (Exit, Rules, Music, Sounds, 24h Support, Inbox)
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
                            .padding(top = 2.dp, end = 8.dp),
                    )
                }
            }
        }
    }

    if (showRulesDialog) {
        val edge = 100.0 - latestRtp
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = Color(0xFF180830),
            title = {
                Text("Pukaar 777 Rules & Fairness", color = DiamondGoldText, fontWeight = FontWeight.Black)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Match 3 symbols across any of the 5 glowing paylines to win.", color = Color.White, fontSize = 13.sp)
                    Text("• Red 777: 5× | Blue 777: 4× | Triple BAR: 3× | Double BAR: 2× | Any 3 7s: 2× | BAR: 1× | Any 3 BARs: 0.5×.", color = Color.White, fontSize = 12.5.sp)
                    Text("• 2x or 5x multiplies eligible payout AND triggers a FREE Respin when landing center!", color = DiamondNeonCyan, fontSize = 12.5.sp)
                    Text(
                        "• Randomized Cycle Logic: 1–4 (1 Win / 3 Loss) • 5–10 (1 Win / 5 Loss) • 11–20 (1 Win / 9 Loss) • 21–50 (3 Win / 27 Loss) • Ongoing: 20% Win / 80% Loss.",
                        color = DiamondGoldText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "• Cloud Firestore 80/20 Economy: Cumulative payouts are capped at 20% of total bets (80% Admin revenue target).",
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.5.sp,
                    )
                    Text("• All spins use SecureRandom with atomic Firestore ledger tracking.", color = Color(0xFFCBD5E1), fontSize = 11.5.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showRulesDialog = false }) {
                    Text("OK", color = DiamondEmeraldBorder, fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    if (showSupportDialog) {
        AviatorSupportDialog(
            onDismiss = { showSupportDialog = false },
            onSendMessage = onSendSupportMessage,
            onShowMessage = latestShowMessage,
        )
    }

    winnerDialogData?.let { winData ->
        WinResultDialog(
            result = SpinResult(
                betAmount = winData.betAmount,
                multiplier = winData.multiplierApplied.coerceAtLeast(1),
                winAmount = winData.winAmount,
                transactionId = winData.txId,
                isJackpot = winData.winAmount >= winData.betAmount.coerceAtLeast(1L) * 5L,
            ),
            onDismiss = {
                winnerDialogData = null
                if (pendingFreeRespin) {
                    pendingFreeRespin = false
                    executeSpin(isFreeRespin = true)
                }
            },
        )
    }
}

@Composable
private fun CyanStepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(34.dp)
            .fillMaxHeight()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF33C8FF), Color(0xFF0A6AD6))),
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}
