package com.example.ui.diamond777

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.firebase.FsGameHistory
import com.example.ui.aviator.AviatorEmeraldMenuPopup
import com.example.ui.aviator.AviatorRecordsTableOverlay
import com.example.ui.aviator.AviatorSupportDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

private val BET_STEPS = listOf(1L, 2L, 5L, 10L, 20L, 50L, 100L, 500L, 1000L)

private data class SpinEvaluation(
    val winAmount: Long,
    val winningLineIndex: Int?,
    val winningCells: Set<Pair<Int, Int>>, // (reelCol 0..2, row 0..2)
    val label: String,
    val triggersRespin: Boolean,
    val multiplierApplied: Int,
)

private fun pickWeightedSymbol(allowMultiplier: Boolean): SlotSymbol {
    val pool = if (allowMultiplier) SlotSymbol.entries else SlotSymbol.entries.filter {
        it != SlotSymbol.MULT_2X && it != SlotSymbol.MULT_5X
    }
    val totalWeight = pool.sumOf { it.baseWeight }
    var roll = Random.nextInt(totalWeight)
    for (s in pool) {
        roll -= s.baseWeight
        if (roll < 0) return s
    }
    return SlotSymbol.GREEN_BAR
}

private fun randomReelGrid(): List<List<SlotSymbol>> = List(3) { col ->
    List(3) { pickWeightedSymbol(allowMultiplier = col == 1) }
}

private fun evaluateGrid(grid: List<List<SlotSymbol>>, betAmount: Long): SpinEvaluation {
    // 5 paylines: (rowCol0, rowCol1, rowCol2), mapped to display line index 0..4 matching diagram
    val paylines = listOf(
        Triple(0, listOf(0, 1, 2), Color(0xFFD9531E)), // 4th line diag ↘
        Triple(1, listOf(0, 0, 0), Color(0xFF1D6CE0)), // 2nd line top
        Triple(2, listOf(1, 1, 1), Color(0xFF1EA32E)), // 1st line center
        Triple(3, listOf(2, 2, 2), Color(0xFF9C1EC9)), // 3rd line bottom
        Triple(4, listOf(2, 1, 0), Color(0xFFD12626)), // 5th line diag ↗
    )

    val centerMid = grid[1][1]
    val centerMult = when (centerMid) {
        SlotSymbol.MULT_5X -> 5
        SlotSymbol.MULT_2X -> 2
        else -> 1
    }

    fun isWildMult(s: SlotSymbol) = s == SlotSymbol.MULT_2X || s == SlotSymbol.MULT_5X
    fun isSeven(s: SlotSymbol) = s == SlotSymbol.RED_7 || s == SlotSymbol.BLUE_7 || isWildMult(s)
    fun isBar(s: SlotSymbol) = s == SlotSymbol.GOLD_BAR3 || s == SlotSymbol.PURPLE_BAR2 || s == SlotSymbol.GREEN_BAR || isWildMult(s)

    var bestPayout = 0.0
    var bestLine: Int? = null
    var bestCells: Set<Pair<Int, Int>> = emptySet()
    var bestLabel = ""

    for ((lineIdx, rows, _) in paylines) {
        val s0 = grid[0][rows[0]]
        val s1 = grid[1][rows[1]]
        val s2 = grid[2][rows[2]]
        val trio = listOf(s0, s1, s2)
        val nonWild = trio.filterNot(::isWildMult)
        val multBoost = when {
            SlotSymbol.MULT_5X in trio -> 5.0
            SlotSymbol.MULT_2X in trio -> 2.0
            else -> 1.0
        }

        val baseFactor = when {
            nonWild.isEmpty() -> 10.0
            nonWild.all { it == SlotSymbol.RED_7 } -> 5.0
            nonWild.all { it == SlotSymbol.BLUE_7 } -> 4.0
            nonWild.all { it == SlotSymbol.GOLD_BAR3 } -> 3.0
            nonWild.all { it == SlotSymbol.PURPLE_BAR2 } -> 2.0
            nonWild.all { it == SlotSymbol.GREEN_BAR } -> 1.0
            trio.all(::isSeven) -> 2.0
            trio.all(::isBar) -> 0.5
            else -> 0.0
        }

        val payout = betAmount * baseFactor * multBoost
        if (payout > bestPayout) {
            bestPayout = payout
            bestLine = lineIdx
            bestCells = setOf(0 to rows[0], 1 to rows[1], 2 to rows[2])
            bestLabel = when {
                baseFactor >= 5.0 -> "RED 777"
                baseFactor >= 4.0 -> "BLUE 777"
                baseFactor >= 3.0 -> "TRIPLE BAR"
                baseFactor >= 2.0 -> if (trio.all(::isSeven)) "ANY 777" else "DOUBLE BAR"
                baseFactor >= 1.0 -> "BAR WIN"
                else -> "ANY BAR"
            }
        }
    }

    val winLong = bestPayout.toLong().coerceAtLeast(if (bestPayout > 0.0) 1L else 0L)
    return SpinEvaluation(
        winAmount = winLong,
        winningLineIndex = bestLine,
        winningCells = bestCells,
        label = bestLabel,
        triggersRespin = centerMult > 1,
        multiplierApplied = centerMult,
    )
}

@Composable
fun Diamond777GameScreen(
    totalBalance: Long,
    soundEnabled: Boolean = true,
    unreadInboxCount: Int = 0,
    myGameHistory: List<FsGameHistory> = emptyList(),
    onBackToLobby: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onToggleSound: () -> Unit = {},
    onSendSupportMessage: suspend (String) -> Boolean = { false },
    onPlaceBet: suspend (Long) -> Boolean,
    onCreditWin: (betAmount: Long, winAmount: Long, multInt: Int) -> Unit,
    onRecordRoundHistory: (gameName: String, betAmount: Long, multiplier: String, resultAmount: Long, status: String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val latestBalance by rememberUpdatedState(totalBalance)
    val latestPlaceBet by rememberUpdatedState(onPlaceBet)
    val latestCreditWin by rememberUpdatedState(onCreditWin)
    val latestRecordHistory by rememberUpdatedState(onRecordRoundHistory)
    val latestShowMessage by rememberUpdatedState(onShowMessage)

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

    var isSpinning by remember { mutableStateOf(false) }
    var autoSpinEnabled by remember { mutableStateOf(false) }
    var turboEnabled by remember { mutableStateOf(false) }
    var lastWinAmount by remember { mutableLongStateOf(0L) }
    var winBannerText by remember { mutableStateOf<String?>(null) }
    var winningLineIndex by remember { mutableStateOf<Int?>(null) }
    var winningCells by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    var respinActive by remember { mutableStateOf(false) }

    var showHistoryOverlay by remember { mutableStateOf(false) }
    var showMenuPopup by remember { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var musicEnabled by remember { mutableStateOf(true) }

    val soundEngine = remember { Diamond777SoundEngine() }
    LaunchedEffect(soundEnabled) { soundEngine.setSoundEnabled(soundEnabled) }
    DisposableEffect(Unit) { onDispose { soundEngine.release() } }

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

    val recentMultipliers = remember { listOf(5.0, 2.0, 1.0, 4.0, 0.5, 2.0, 3.0, 10.0, 1.0, 5.0) }

    fun executeSpin(isFreeRespin: Boolean = false) {
        if (isSpinning) return
        if (!isFreeRespin && betAmount > latestBalance) {
            autoSpinEnabled = false
            latestShowMessage("Insufficient balance! Tap + to add coins.")
            return
        }

        scope.launch {
            if (!isFreeRespin) {
                val deducted = latestPlaceBet(betAmount)
                if (!deducted) {
                    autoSpinEnabled = false
                    latestShowMessage("Insufficient balance! Tap + to add coins.")
                    return@launch
                }
            }

            isSpinning = true
            respinActive = isFreeRespin
            winningLineIndex = null
            winningCells = emptySet()
            winBannerText = if (isFreeRespin) "FREE RESPIN!" else null
            lastWinAmount = 0L

            val finalGrid = randomReelGrid()
            val ticksPerReel = if (turboEnabled) 5 else 9
            val tickDelay = if (turboEnabled) 45L else 62L

            val lockedReels = BooleanArray(3)
            var tick = 0
            while (!lockedReels[2]) {
                delay(tickDelay)
                tick++
                if (tick % 2 == 0) soundEngine.playSpinTick()

                val next = List(3) { col ->
                    if (lockedReels[col]) finalGrid[col] else List(3) { pickWeightedSymbol(col == 1) }
                }
                reelGrid = next

                if (!lockedReels[0] && tick >= ticksPerReel) {
                    lockedReels[0] = true
                    soundEngine.playReelStop()
                    reelGrid = listOf(finalGrid[0], reelGrid[1], reelGrid[2])
                }
                if (!lockedReels[1] && tick >= ticksPerReel + (if (turboEnabled) 3 else 6)) {
                    lockedReels[1] = true
                    soundEngine.playReelStop()
                    reelGrid = listOf(finalGrid[0], finalGrid[1], reelGrid[2])
                }
                if (!lockedReels[2] && tick >= ticksPerReel + (if (turboEnabled) 6 else 12)) {
                    lockedReels[2] = true
                    soundEngine.playReelStop()
                    reelGrid = finalGrid
                }
            }

            val eval = evaluateGrid(finalGrid, betAmount)
            winningLineIndex = eval.winningLineIndex
            winningCells = eval.winningCells
            lastWinAmount = eval.winAmount

            if (eval.winAmount > 0L) {
                val multDisplay = "${eval.multiplierApplied}x"
                latestCreditWin(betAmount, eval.winAmount, eval.multiplierApplied)
                latestRecordHistory("Diamond 777", betAmount, multDisplay, eval.winAmount, "WIN")
                winBannerText = "${eval.label}  +₹${eval.winAmount}"
                soundEngine.playWinFanfare(bigWin = eval.winAmount >= betAmount * 5L)
            } else if (!isFreeRespin && !eval.triggersRespin) {
                latestRecordHistory("Diamond 777", betAmount, "0x", 0L, "LOSS")
                winBannerText = null
            }

            isSpinning = false

            if (eval.triggersRespin && !isFreeRespin) {
                respinActive = true
                winBannerText = "${eval.multiplierApplied}x RESPIN!"
                soundEngine.playRespinChime()
                delay(700L)
                executeSpin(isFreeRespin = true)
                return@launch
            }

            respinActive = false
            if (autoSpinEnabled && latestBalance >= betAmount) {
                delay(if (turboEnabled) 450L else 850L)
                if (autoSpinEnabled) executeSpin(isFreeRespin = false)
            } else if (autoSpinEnabled && latestBalance < betAmount) {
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
                totalBalance = totalBalance,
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
                                    for (col in 0..2) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight(),
                                        ) {
                                            Column(modifier = Modifier.fillMaxSize()) {
                                                for (row in 0..2) {
                                                    SlotSymbolCell(
                                                        symbol = reelGrid[col][row],
                                                        isWinningCell = (col to row) in winningCells,
                                                        modifier = Modifier.weight(1f),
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
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = Color(0xFF180830),
            title = {
                Text("Diamond 777 Rules", color = DiamondGoldText, fontWeight = FontWeight.Black)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Match 3 symbols across any of the 5 glowing paylines to win.", color = Color.White, fontSize = 13.sp)
                    Text("• Red 777 pays 5×, Blue 777 pays 4×, Triple BAR pays 3×, Double BAR 2×, Green BAR 1×.", color = Color.White, fontSize = 13.sp)
                    Text("• 2x or 5x on the center reel multiplies your win and triggers a FREE Respin!", color = DiamondNeonCyan, fontSize = 13.sp)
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
