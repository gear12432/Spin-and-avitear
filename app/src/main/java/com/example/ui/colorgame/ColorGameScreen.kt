package com.example.ui.colorgame

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.firebase.FsGameHistory
import com.example.ui.aviator.AviatorRecordsTableOverlay
import com.example.ui.teenpatti.PlayingCard
import com.example.ui.teenpatti.TeenPattiCardView
import com.example.ui.teenpatti.TeenPattiSoundEngine
import com.example.ui.teenpatti.TpEmerald
import com.example.ui.teenpatti.TpEmeraldDeep
import com.example.ui.teenpatti.TpFeltCenter
import com.example.ui.teenpatti.TpGold
import com.example.ui.teenpatti.TpTimerYellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private const val COLOR_BET_PHASE_MS = 10_000L
private const val COLOR_MIN_BET = 10L
private const val COLOR_MAX_BET = 10_000L

@Composable
fun ColorGameScreen(
    userName: String,
    totalBalance: Long,
    soundEnabled: Boolean = true,
    myGameHistory: List<FsGameHistory> = emptyList(),
    onBackToLobby: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onToggleSound: () -> Unit = {},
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

    val soundEngine = remember { TeenPattiSoundEngine() }
    LaunchedEffect(soundEnabled) { soundEngine.setSoundEnabled(soundEnabled) }

    var roundNumber by remember { mutableIntStateOf(1) }
    var phase by remember { mutableStateOf(ColorGamePhase.DEALING) }
    var dealerCards by remember { mutableStateOf<List<PlayingCard>>(emptyList()) }
    var winningOption by remember { mutableStateOf<ColorBetOption?>(null) }
    var countdownProgress by remember { mutableFloatStateOf(1f) }
    var countdownSeconds by remember { mutableIntStateOf(10) }
    var selectedBetAmount by remember { mutableLongStateOf(COLOR_MIN_BET) } // ₹10 default selected!
    var selectedBoxIndex by remember { mutableIntStateOf(-1) }
    var lastRoundResultBanner by remember { mutableStateOf<String?>(null) }
    var lastRoundWasWin by remember { mutableStateOf(false) }
    var winDialogInfo by remember { mutableStateOf<ColorWinDialogInfo?>(null) }
    var statusBanner by remember { mutableStateOf("Queen Dealing 3 Cards...") }
    var showRecordsDialog by remember { mutableStateOf(false) }
    var coinSeqId by remember { mutableLongStateOf(1L) }

    val userBets = remember { mutableStateListOf(0L, 0L, 0L, 0L, 0L, 0L) }
    val boxPoolCoins = remember { mutableStateListOf(0L, 0L, 0L, 0L, 0L, 0L) }
    val flyingCoins = remember { mutableStateListOf<ColorFlyingCoin>() }
    val recentOutcomes = remember { mutableStateListOf<ColorBetOption>() }
    val dealAnim = remember { Animatable(0f) }

    // Continuous neon win glow pulse when the winning box illuminates!
    val infinite = rememberInfiniteTransition(label = "color_win_glow")
    val winPulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "win_pulse",
    )

    fun launchFlyingCoin(targetBoxIndex: Int, amount: Long, isUserCoin: Boolean) {
        coinSeqId += 1L
        val id = coinSeqId
        flyingCoins.add(ColorFlyingCoin(id = id, targetBoxIndex = targetBoxIndex, isUserCoin = isUserCoin, amount = amount))
        if (isUserCoin) {
            soundEngine.playCoinSound()
        }
        scope.launch {
            delay(620L)
            flyingCoins.removeAll { it.id == id }
        }
    }

    fun placeUserBetOnBox(option: ColorBetOption) {
        if (phase != ColorGamePhase.BETTING) {
            latestShowMessage("Wait for next 10s betting round!")
            return
        }
        selectedBoxIndex = option.index
        val betAmt = selectedBetAmount
        if (betAmt > latestBalance) {
            latestShowMessage("Insufficient balance! Tap + to add coins.")
            return
        }
        scope.launch {
            val ok = latestPlaceBet(betAmt)
            if (!ok) {
                latestShowMessage("Insufficient balance! Tap + to add coins.")
                return@launch
            }
            userBets[option.index] = userBets[option.index] + betAmt
            boxPoolCoins[option.index] = boxPoolCoins[option.index] + betAmt
            launchFlyingCoin(targetBoxIndex = option.index, amount = betAmt, isUserCoin = true)
            statusBanner = "Placed ₹$betAmt on ${option.label} (${option.multiplier}x)"
        }
    }

    // Complete automated round loop: Deal -> 10s Betting + continuous coin animations -> Flip & Highlight Winner -> Next Round
    LaunchedEffect(roundNumber) {
        phase = ColorGamePhase.DEALING
        winningOption = null
        lastRoundResultBanner = null
        lastRoundWasWin = false
        winDialogInfo = null
        countdownProgress = 1f
        countdownSeconds = 10
        for (i in 0 until 6) {
            userBets[i] = 0L
            boxPoolCoins[i] = 0L
        }
        flyingCoins.clear()

        val hand = ColorBetOption.dealThreeCardHand()
        dealerCards = hand
        statusBanner = "Round #$roundNumber • Queen Placing 3 Cards..."

        dealAnim.snapTo(0f)
        soundEngine.playCardFlipSound()
        dealAnim.animateTo(1f, animationSpec = tween(durationMillis = 650))

        // 10-second live betting countdown with continuous flying coins from bottom-left corner into the 6 boxes!
        phase = ColorGamePhase.BETTING
        statusBanner = "Place your bets! 10s left"
        val startMs = System.currentTimeMillis()
        var nextAmbientCoinMs = 220L
        var lastTickedSec = -1

        while (true) {
            val elapsed = System.currentTimeMillis() - startMs
            val remainingMs = (COLOR_BET_PHASE_MS - elapsed).coerceAtLeast(0L)
            countdownProgress = (remainingMs.toFloat() / COLOR_BET_PHASE_MS.toFloat()).coerceIn(0f, 1f)
            val sec = ((remainingMs + 999L) / 1000L).toInt().coerceIn(0, 10)
            countdownSeconds = sec
            if (sec in 1..3 && sec != lastTickedSec) {
                lastTickedSec = sec
                soundEngine.playCountdownTickSound(urgent = sec == 1)
            }

            // Continuous ambient coins animating from the bottom-left user profile area into the 6 boxes
            if (elapsed >= nextAmbientCoinMs && remainingMs > 400L) {
                val targetIdx = Random.nextInt(6)
                val ambientAmt = listOf(10L, 20L, 50L, 100L).random()
                boxPoolCoins[targetIdx] = boxPoolCoins[targetIdx] + ambientAmt
                launchFlyingCoin(targetBoxIndex = targetIdx, amount = ambientAmt, isUserCoin = false)
                nextAmbientCoinMs = elapsed + Random.nextLong(240L, 480L)
            }

            if (remainingMs <= 0L) break
            delay(45L)
        }

        // 10 seconds complete -> Reveal Queen's 3 Cards & Highlight Winning Box!
        phase = ColorGamePhase.REVEALING
        soundEngine.playCardFlipSound()
        val winner = ColorBetOption.evaluateOption(hand)
        winningOption = winner
        recentOutcomes.add(0, winner)
        if (recentOutcomes.size > 12) recentOutcomes.removeAt(recentOutcomes.lastIndex)

        val totalUserBet = userBets.sum()
        val betOnWinner = userBets[winner.index]
        val payout = betOnWinner * winner.multiplier.toLong()

        if (payout > 0L) {
            soundEngine.playBigWinSound()
            lastRoundWasWin = true
            lastRoundResultBanner = "WIN! ${winner.label} ${winner.multiplier}x  •  +₹$payout"
            statusBanner = "🎉 YOU WON ₹$payout on ${winner.label} (${winner.multiplier}x)!"
            winDialogInfo = ColorWinDialogInfo(
                winningOption = winner,
                userName = userName.ifBlank { "You" },
                betAmount = betOnWinner,
                winAmount = payout,
            )
            latestCreditWin(totalUserBet, payout, winner.multiplier)
            latestRecordHistory("Color Game", totalUserBet, "${winner.multiplier}x", payout, "WIN")
        } else {
            lastRoundWasWin = false
            lastRoundResultBanner = "RESULT: ${winner.label} (${winner.multiplier}x)"
            statusBanner = "Queen Revealed: ${winner.label} (${winner.multiplier}x)"
            if (totalUserBet > 0L) {
                soundEngine.playLoseTone()
                latestRecordHistory("Color Game", totalUserBet, winner.label, 0L, "LOSS")
            }
        }

        delay(4200L)
        roundNumber += 1
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF06160E)),
    ) {
        // Luxury Indian casino hall background art
        Image(
            painter = painterResource(R.drawable.img_teen_patti_bg_1798379389092),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xBB03120B),
                            Color(0x66041B11),
                            Color(0xEE020E08),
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
            // Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBackToLobby,
                    modifier = Modifier.testTag("color_game_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = TpGold,
                    )
                }

                // Live Balance Pill with custom golden star coin
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xDD091A12),
                    border = BorderStroke(1.2.dp, TpGold),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 6.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_teen_patti_coin),
                            contentDescription = "Coins",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "₹$totalBalance",
                            color = TpGold,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16A34A))
                                .border(1.dp, Color.White, CircleShape)
                                .clickable(onClick = onAddMoneyClick)
                                .testTag("color_game_add_money_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add money", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onToggleSound) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "Toggle sound",
                            tint = TpGold,
                        )
                    }
                    IconButton(onClick = { showRecordsDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "Records",
                            tint = TpGold,
                        )
                    }
                }
            }

            // Recent Results Color Strip
            if (recentOutcomes.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "LAST: ",
                        color = Color(0xFFA7F3D0),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    recentOutcomes.take(8).forEach { outcome ->
                        Surface(
                            modifier = Modifier.padding(horizontal = 2.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = outcome.baseColor,
                            border = BorderStroke(0.8.dp, outcome.glowColor),
                        ) {
                            Text(
                                text = "${outcome.multiplier}x",
                                color = Color.White,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
            }

            // Status Pill
            Surface(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 4.dp)
                    .testTag("color_game_status_banner"),
                shape = RoundedCornerShape(999.dp),
                color = if (phase == ColorGamePhase.REVEALING && lastRoundWasWin) Color(0xEE14532D) else Color(0xCC061C12),
                border = BorderStroke(1.dp, if (phase == ColorGamePhase.REVEALING) Color(0xFFFFEA00) else TpGold.copy(alpha = 0.65f)),
            ) {
                Text(
                    text = statusBanner,
                    color = if (phase == ColorGamePhase.REVEALING && lastRoundWasWin) Color(0xFF86EFAC) else Color(0xFFFEF08A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                )
            }

            // MAIN PLAYABLE STAGE: Queen + 3-Card Board + 10s Progress Bar + 6 Single-Line Betting Boxes + Coin Animations
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val stageW = constraints.maxWidth.toFloat()
                val stageH = constraints.maxHeight.toFloat()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // TOP: QUEEN DEALER
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .shadow(12.dp, CircleShape)
                                .clip(CircleShape)
                                .border(2.6.dp, TpGold, CircleShape),
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_teen_patti_queen_1798379386381),
                                contentDescription = "Queen Dealer",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xEE4A148C),
                            border = BorderStroke(1.2.dp, TpGold),
                            modifier = Modifier.offset(y = (-8).dp),
                        ) {
                            Text(
                                text = "QUEEN • COLOR GAME",
                                color = TpGold,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                            )
                        }
                    }

                    // ROYAL UPLOADED CASINO TABLE BOARD WITH 3 CARDS + TIMER & PROGRESS BAR
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Uploaded emerald & illuminated mahogany casino table image
                        Image(
                            painter = painterResource(R.drawable.bg_color_game_table),
                            contentDescription = "Color Game Table",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 2.dp),
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 32.dp, vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            // QUEEN'S 3 CARDS ("TEEN TAASH") ON THE BOARD
                            Box(
                                modifier = Modifier
                                    .height(98.dp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                val faceUp = phase == ColorGamePhase.REVEALING
                                val scalePop = if (phase == ColorGamePhase.DEALING) 0.55f + 0.45f * dealAnim.value else 1f
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.scale(scalePop),
                                ) {
                                    (0..2).forEach { idx ->
                                        val card = dealerCards.getOrNull(idx)
                                        val winGlowScale = if (faceUp) 1.04f + 0.04f * winPulse else 1f
                                        TeenPattiCardView(
                                            card = card,
                                            faceUp = faceUp,
                                            width = 58.dp,
                                            height = 84.dp,
                                            modifier = Modifier
                                                .rotate((idx - 1) * 5f)
                                                .scale(winGlowScale),
                                        )
                                    }
                                }

                                // Result flash banner floating cleanly across revealed cards
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = phase == ColorGamePhase.REVEALING && lastRoundResultBanner != null,
                                    enter = fadeIn(),
                                    exit = fadeOut(),
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                ) {
                                    val winColor = winningOption?.glowColor ?: TpGold
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (lastRoundWasWin) Color(0xEE14532D) else Color(0xEE1F2937),
                                        border = BorderStroke(1.6.dp, winColor),
                                        modifier = Modifier
                                            .offset(y = 8.dp)
                                            .shadow(8.dp, RoundedCornerShape(999.dp)),
                                    ) {
                                        Text(
                                            text = lastRoundResultBanner.orEmpty(),
                                            color = if (lastRoundWasWin) Color(0xFFFEF08A) else Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // PROMINENT 10s TIMER BADGE + PROGRESS BAR INSIDE THE BOARD
                            val barColor = when {
                                phase == ColorGamePhase.REVEALING -> winningOption?.glowColor ?: TpGold
                                countdownSeconds <= 3 -> Color(0xFFFF3D00)
                                else -> TpTimerYellow
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                // Dedicated Countdown Timer Pill with Clock Icon
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (countdownSeconds <= 3 && phase == ColorGamePhase.BETTING) {
                                        Color(0xFF991B1B)
                                    } else {
                                        Color(0xEE041D12)
                                    },
                                    border = BorderStroke(1.4.dp, barColor),
                                    modifier = Modifier.testTag("color_game_timer_pill"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Timer,
                                            contentDescription = "Timer",
                                            tint = barColor,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = if (phase == ColorGamePhase.BETTING) "${countdownSeconds}s" else if (phase == ColorGamePhase.DEALING) "..." else "0s",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1,
                                        )
                                    }
                                }

                                // Smooth 10-Second Horizontal Progress Bar
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(16.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0xCC041A10))
                                        .border(1.3.dp, TpGold.copy(alpha = 0.9f), RoundedCornerShape(999.dp)),
                                ) {
                                    val fillFrac = if (phase == ColorGamePhase.REVEALING) 1f else countdownProgress
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(fraction = fillFrac.coerceIn(0f, 1f))
                                            .background(
                                                Brush.horizontalGradient(listOf(barColor, TpGold)),
                                            ),
                                    )
                                    Text(
                                        text = when (phase) {
                                            ColorGamePhase.DEALING -> "DEALING..."
                                            ColorGamePhase.BETTING -> "PLACE BETS • ${countdownSeconds}s"
                                            ColorGamePhase.REVEALING -> "SHOW: ${winningOption?.label?.uppercase().orEmpty()}"
                                        },
                                        color = Color(0xFF0B1410),
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        modifier = Modifier.align(Alignment.Center),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // 2-ROW × 3-COLUMN BETTING GRID (6 Boxes: 3 on Line 1, 3 on Line 2!)
                    // Line 1: High Card 2* | Pair 3* | Color 4*
                    // Line 2: Sequence 5*  | Pure Seq 6* | Trail 10*
                    val allOptions = ColorBetOption.entries
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(allOptions.subList(0, 3), allOptions.subList(3, 6)).forEach { rowOptions ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                rowOptions.forEach { option ->
                                    val isWinner = phase == ColorGamePhase.REVEALING && winningOption == option
                                    val isSelected = selectedBoxIndex == option.index
                                    val myBet = userBets[option.index]
                                    val poolVal = boxPoolCoins[option.index]

                                    ColorBetBox(
                                        option = option,
                                        myBetAmount = myBet,
                                        totalPoolCoins = poolVal,
                                        isSelected = isSelected,
                                        isWinner = isWinner,
                                        winPulse = winPulse,
                                        onClick = { placeUserBetOnBox(option) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(104.dp)
                                            .testTag("color_box_${option.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    }
                }

                // Flying Custom Golden Star Coins animating from bottom-left User Profile into the 6 boxes!
                ColorFlyingCoinLayer(
                    coins = flyingCoins,
                    stageW = stageW,
                    stageH = stageH,
                )
            }

            // BOTTOM BAR: Left User Profile Anchor + Quick Presets + Compact Amount Box (₹10 default, + doubles, - halves)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xEE07140E),
                border = BorderStroke(1.dp, TpGold.copy(alpha = 0.5f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Bottom-Left Corner: Logged-in User Profile (coins animate from here into the 6 boxes!)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.testTag("color_game_user_profile_anchor"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color(0xFF10B981), Color(0xFF047857), Color(0xFF022C22)),
                                    ),
                                )
                                .border(2.dp, TpGold, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = userName.ifBlank { "Y" }.take(1).uppercase(),
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                            )
                        }
                        Text(
                            text = userName.ifBlank { "You" }.take(8),
                            color = TpGold,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Quick Chip Buttons (₹10 selected by default!)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            listOf(10L, 50L, 100L, 500L).forEach { chip ->
                                val active = selectedBetAmount == chip
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(26.dp)
                                        .clickable {
                                            selectedBetAmount = chip
                                            soundEngine.playCoinSound()
                                        }
                                        .testTag("color_chip_$chip"),
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (active) TpGold else Color(0xFF112119),
                                    border = BorderStroke(1.dp, if (active) Color.White else TpGold.copy(alpha = 0.55f)),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "₹$chip",
                                            color = if (active) Color(0xFF1F1600) else TpGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        // Compact Amount Input Box with − (halve) & + (double!)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF111D16),
                            border = BorderStroke(1.2.dp, TpGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 44.dp, height = 42.dp)
                                        .clickable {
                                            selectedBetAmount = (selectedBetAmount / 2L).coerceAtLeast(COLOR_MIN_BET)
                                        }
                                        .testTag("color_bet_minus_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Halve bet", tint = TpGold, modifier = Modifier.size(18.dp))
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_teen_patti_coin),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "₹$selectedBetAmount",
                                        color = TpGold,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                    )
                                    Text(
                                        text = "TAP BOX",
                                        color = Color(0xFF6EE7B7),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(width = 44.dp, height = 42.dp)
                                        .clickable {
                                            selectedBetAmount = (selectedBetAmount * 2L).coerceAtMost(COLOR_MAX_BET)
                                        }
                                        .testTag("color_bet_plus_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Double bet", tint = TpGold, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Uploaded Royal Winner Dialog with big victory sound effect
        winDialogInfo?.let { info ->
            ColorGameWinnerDialog(
                info = info,
                onDismiss = { winDialogInfo = null },
            )
        }

        // Reuse existing emerald scrollable Betting Records overlay
        AviatorRecordsTableOverlay(
            visible = showRecordsDialog,
            myGameHistory = myGameHistory,
            recentMultipliers = emptyList(),
            onDismiss = { showRecordsDialog = false },
        )
    }
}

@Composable
private fun ColorBetBox(
    option: ColorBetOption,
    myBetAmount: Long,
    totalPoolCoins: Long,
    isSelected: Boolean,
    isWinner: Boolean,
    winPulse: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rainbowHighlight = when {
        isWinner -> Brush.verticalGradient(
            listOf(
                option.glowColor,
                TpGold,
                option.baseColor,
            ),
        )
        else -> Brush.verticalGradient(
            listOf(
                option.baseColor.copy(alpha = 0.95f),
                option.baseColor.copy(alpha = 0.72f),
                Color(0xFF0A1410),
            ),
        )
    }

    val borderColor = when {
        isWinner -> Color.Lerp(option.glowColor, Color.White, winPulse)
        isSelected || myBetAmount > 0L -> TpGold
        else -> option.glowColor.copy(alpha = 0.65f)
    }

    val scaleVal = if (isWinner) 1.04f + 0.04f * winPulse else 1f

    Surface(
        modifier = modifier
            .scale(scaleVal)
            .shadow(if (isWinner) 14.dp else 4.dp, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = Color.Transparent,
        border = BorderStroke(if (isWinner) 2.5.dp else if (myBetAmount > 0L) 1.8.dp else 1.dp, borderColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(rainbowHighlight)
                .padding(horizontal = 2.dp, vertical = 4.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Multiplier badge (2*, 3*, 4*, 5*, 6*, 10*)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isWinner) Color(0xFF1F1600) else Color(0x88000000),
                    border = BorderStroke(0.8.dp, if (isWinner) TpGold else Color.White.copy(alpha = 0.55f)),
                ) {
                    Text(
                        text = "${option.multiplier}*",
                        color = TpGold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
                    )
                }

                // Category label (crisp full label fits comfortably in 2x3 boxes!)
                Text(
                    text = option.label,
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 13.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                // Sample card numbers hint
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = Color(0x77000000),
                ) {
                    Text(
                        text = option.cardHint,
                        color = Color(0xFFFEF08A),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }

                // Coin pile value inside box (real user bet in gold if placed, else live animated coin total)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (myBetAmount > 0L) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = TpGold,
                            border = BorderStroke(0.8.dp, Color.White),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_teen_patti_coin),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(11.dp),
                                )
                                Text(
                                    text = "₹$myBetAmount",
                                    color = Color(0xFF1F1600),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                )
                            }
                        }
                    } else if (totalPoolCoins > 0L) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_teen_patti_coin),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "₹$totalPoolCoins",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    } else {
                        Text(
                            text = "₹0",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

private fun Color.Companion.Lerp(start: Color, stop: Color, fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (stop.red - start.red) * f,
        green = start.green + (stop.green - start.green) * f,
        blue = start.blue + (stop.blue - start.blue) * f,
        alpha = start.alpha + (stop.alpha - start.alpha) * f,
    )
}

@Composable
private fun ColorFlyingCoinLayer(
    coins: List<ColorFlyingCoin>,
    stageW: Float,
    stageH: Float,
) {
    if (coins.isEmpty()) return
    val coinPainter = painterResource(R.drawable.ic_teen_patti_coin)
    Box(modifier = Modifier.fillMaxSize()) {
        coins.forEach { coin ->
            ColorSingleCoinFlight(
                coin = coin,
                stageW = stageW,
                stageH = stageH,
                coinPainter = coinPainter,
            )
        }
    }
}

@Composable
private fun ColorSingleCoinFlight(
    coin: ColorFlyingCoin,
    stageW: Float,
    stageH: Float,
    coinPainter: androidx.compose.ui.graphics.painter.Painter,
) {
    val progress = remember(coin.id) { Animatable(0f) }
    LaunchedEffect(coin.id) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 580, easing = LinearEasing))
    }
    if (progress.value >= 1f) return

    // Starts directly from the bottom-left corner User Profile anchor and arcs into target box in the 2x3 grid!
    val sx = stageW * 0.08f
    val sy = stageH * 0.99f
    val col = coin.targetBoxIndex % 3
    val row = coin.targetBoxIndex / 3
    val boxCenterXFraction = (col + 0.5f) / 3f
    val boxCenterYFraction = if (row == 0) 0.66f else 0.87f
    val ex = stageW * boxCenterXFraction
    val ey = stageH * boxCenterYFraction
    val p = progress.value
    val ease = 1f - (1f - p) * (1f - p)
    val arc = sin(p * Math.PI).toFloat() * 54f
    val x = sx + (ex - sx) * ease
    val y = sy + (ey - sy) * ease - arc
    val sizeDp = if (coin.isUserCoin) 24.dp else 18.dp

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    (x - (sizeDp.toPx() / 2f)).roundToInt(),
                    (y - (sizeDp.toPx() / 2f)).roundToInt(),
                )
            }
            .size(sizeDp)
            .graphicsLayer {
                rotationZ = p * 360f
                shadowElevation = 6.dp.toPx()
            },
    ) {
        Image(
            painter = coinPainter,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
