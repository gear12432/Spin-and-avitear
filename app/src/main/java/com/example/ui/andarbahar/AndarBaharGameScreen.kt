package com.example.ui.andarbahar

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.firebase.FsGameHistory
import com.example.ui.aviator.AviatorRecordsTableOverlay
import com.example.ui.components.WinResultDialog
import com.example.ui.teenpatti.CardSuit
import com.example.ui.teenpatti.PlayingCard
import com.example.ui.teenpatti.TeenPattiSoundEngine
import com.example.ui.viewmodel.SpinResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private val AbGoldText = Color(0xFFFFE57F)
private val AbGoldBorder = Color(0xFFFFCA28)
private val AbAndarRed = Color(0xFFDC2626)
private val AbBaharBlue = Color(0xFF2563EB)
private val AbSidePurple = Color(0xFF7E22CE)

private data class FlyingCardState(
    val card: PlayingCard,
    val targetSide: AndarBaharSide,
    val targetStackIndex: Int,
    val isMatch: Boolean,
)

@Composable
internal fun AndarBaharGameScreen(
    totalBalance: Long,
    soundEnabled: Boolean,
    myGameHistory: List<FsGameHistory>,
    onBackToLobby: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onToggleSound: () -> Unit,
    onPlaceBet: suspend (Long) -> Boolean,
    onCreditWin: (betAmount: Long, winAmount: Long, multiplierInt: Int) -> Unit,
    onRecordRoundHistory: (gameName: String, bet: Long, multiplierStr: String, resultAmount: Long, status: String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val soundEngine = remember { TeenPattiSoundEngine() }
    LaunchedEffect(soundEnabled) {
        soundEngine.setSoundEnabled(soundEnabled)
    }

    // Selected poker chip (user explicitly requested ₹10 selected by default)
    var selectedChip by remember { mutableLongStateOf(AndarBaharRules.DEFAULT_CHIP_AMOUNT) }

    // Pending bets for the active/upcoming round (deducted atomically when DEAL is tapped)
    var andarBet by remember { mutableLongStateOf(0L) }
    var baharBet by remember { mutableLongStateOf(0L) }
    val sideBets = remember { mutableStateMapOf<AndarBaharSideBet, Long>() }

    // Round & animation state
    var phase by remember { mutableStateOf(AndarBaharPhase.IDLE) }
    var centerQueen by remember { mutableStateOf(PlayingCard(CardSuit.HEARTS, AndarBaharRules.QUEEN_RANK)) }
    val andarCards = remember { mutableStateListOf<PlayingCard>() }
    val baharCards = remember { mutableStateListOf<PlayingCard>() }
    var winningSide by remember { mutableStateOf<AndarBaharSide?>(null) }
    var lastRoundOutcomeText by remember { mutableStateOf<String?>(null) }
    var lastRoundWon by remember { mutableStateOf<Boolean?>(null) }
    var winDialogResult by remember { mutableStateOf<SpinResult?>(null) }
    var showHistory by remember { mutableStateOf(false) }
    var sessionStats by remember { mutableStateOf(AndarBaharSessionStats()) }
    var roundCountdown by remember { mutableIntStateOf(10) }

    // Smooth flying card animation driver (0f = Center Queen, 1f = Target ANDAR/BAHAR box)
    var flyingCard by remember { mutableStateOf<FlyingCardState?>(null) }
    val flyProgress = remember { Animatable(0f) }

    val totalPendingBet = andarBet + baharBet + sideBets.values.sum()
    val displayedWallet = if (phase == AndarBaharPhase.DEALING) {
        totalBalance
    } else {
        (totalBalance - totalPendingBet).coerceAtLeast(0L)
    }

    val andarBaharHistory = remember(myGameHistory) {
        myGameHistory.filter { it.gameName.equals("Andar Bahar", ignoreCase = true) }
    }

    // Handle system Back cleanly
    BackHandler {
        when {
            winDialogResult != null -> winDialogResult = null
            showHistory -> showHistory = false
            else -> onBackToLobby()
        }
    }

    // Helper: add chip bet safely checking available balance
    fun placeChipOnMainSide(side: AndarBaharSide) {
        if (phase == AndarBaharPhase.DEALING) return
        if (phase == AndarBaharPhase.RESULT) {
            // Prepare fresh table cleanly when user places next bet
            andarCards.clear()
            baharCards.clear()
            winningSide = null
            lastRoundOutcomeText = null
            lastRoundWon = null
            andarBet = 0L
            baharBet = 0L
            sideBets.clear()
            phase = AndarBaharPhase.IDLE
        }
        val remaining = (totalBalance - (andarBet + baharBet + sideBets.values.sum())).coerceAtLeast(0L)
        if (selectedChip > remaining) {
            onShowMessage("Insufficient wallet balance. Tap + to add coins.")
            return
        }
        if (side == AndarBaharSide.ANDAR) {
            andarBet += selectedChip
        } else {
            baharBet += selectedChip
        }
        soundEngine.playCoinSound()
    }

    fun placeChipOnSideBet(sideBet: AndarBaharSideBet) {
        if (phase == AndarBaharPhase.DEALING) return
        if (phase == AndarBaharPhase.RESULT) {
            andarCards.clear()
            baharCards.clear()
            winningSide = null
            lastRoundOutcomeText = null
            lastRoundWon = null
            andarBet = 0L
            baharBet = 0L
            sideBets.clear()
            phase = AndarBaharPhase.IDLE
        }
        val remaining = (totalBalance - (andarBet + baharBet + sideBets.values.sum())).coerceAtLeast(0L)
        if (selectedChip > remaining) {
            onShowMessage("Insufficient wallet balance. Tap + to add coins.")
            return
        }
        sideBets[sideBet] = (sideBets[sideBet] ?: 0L) + selectedChip
        soundEngine.playCoinSound()
    }

    fun clearPendingBets() {
        if (phase == AndarBaharPhase.DEALING) return
        andarBet = 0L
        baharBet = 0L
        sideBets.clear()
        soundEngine.playPackSound()
    }

    fun startDealRound(allowNoBet: Boolean = false) {
        if (phase == AndarBaharPhase.DEALING) return

        // If user is on RESULT screen, reset cards first for a quick re-deal if bets exist
        if (phase == AndarBaharPhase.RESULT) {
            andarCards.clear()
            baharCards.clear()
            winningSide = null
            lastRoundOutcomeText = null
            lastRoundWon = null
            phase = AndarBaharPhase.IDLE
            if (!allowNoBet && andarBet + baharBet + sideBets.values.sum() == 0L) {
                onShowMessage("Select ANDAR or BAHAR to place your bet!")
                return
            }
        }

        val currentAndar = andarBet
        val currentBahar = baharBet
        val currentSideBets = sideBets.toMap()
        val totalBet = currentAndar + currentBahar + currentSideBets.values.sum()

        if (totalBet <= 0L && !allowNoBet) {
            onShowMessage("Tap ANDAR or BAHAR box to place a bet first!")
            return
        }
        if (totalBet > totalBalance) {
            if (!allowNoBet) {
                onShowMessage("Insufficient balance! Tap + to add coins.")
                return
            }
        }

        val hasRealBet = totalBet in 1L..totalBalance
        phase = AndarBaharPhase.DEALING
        scope.launch {
            if (hasRealBet && !onPlaceBet(totalBet)) {
                phase = AndarBaharPhase.IDLE
                roundCountdown = 10
                onShowMessage("Unable to deduct bet. Please check your wallet.")
                return@launch
            }

            // Start crisp card dealing round
            andarCards.clear()
            baharCards.clear()
            winningSide = null
            lastRoundOutcomeText = null
            lastRoundWon = null

            val preferredSide = if (hasRealBet) {
                AndarBaharRules.decidePreferredWinningSide(
                    andarBet = currentAndar,
                    baharBet = currentBahar,
                    stats = sessionStats,
                )
            } else null
            val roundPlan = AndarBaharRules.createRoundPlan(preferredWinningSide = preferredSide)
            centerQueen = roundPlan.centerQueenCard

            delay(220L)
            for (step in roundPlan.steps) {
                val targetStackIndex = if (step.side == AndarBaharSide.ANDAR) {
                    andarCards.size
                } else {
                    baharCards.size
                }
                flyingCard = FlyingCardState(
                    card = step.card,
                    targetSide = step.side,
                    targetStackIndex = targetStackIndex,
                    isMatch = step.isMatch,
                )
                soundEngine.playCardFlipSound()
                flyProgress.snapTo(0f)
                flyProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 440,
                        easing = FastOutSlowInEasing,
                    ),
                )
                if (step.side == AndarBaharSide.ANDAR) {
                    andarCards.add(step.card)
                } else {
                    baharCards.add(step.card)
                }
                flyingCard = null
                delay(if (step.isMatch) 360L else 170L)
            }

            // Round settled!
            winningSide = roundPlan.winningSide
            andarBet = 0L
            baharBet = 0L
            sideBets.clear()
            phase = AndarBaharPhase.RESULT

            if (!hasRealBet) {
                lastRoundWon = null
                lastRoundOutcomeText = "${roundPlan.winningSide.label} WINS • Next round in 10s"
                return@launch
            }

            val settlement = AndarBaharRules.settleBets(
                plan = roundPlan,
                andarBet = currentAndar,
                baharBet = currentBahar,
                sideBets = currentSideBets,
            )

            // Update balanced session stats
            sessionStats = sessionStats.afterRound(
                betAmount = settlement.totalBet,
                payout = settlement.totalPayout,
            )

            if (settlement.isWin) {
                val effectiveMult = (settlement.totalPayout / settlement.totalBet.coerceAtLeast(1L))
                    .toInt()
                    .coerceAtLeast(2)
                onCreditWin(settlement.totalBet, settlement.totalPayout, effectiveMult)
                onRecordRoundHistory(
                    "Andar Bahar",
                    settlement.totalBet,
                    "${roundPlan.winningSide.label} ${effectiveMult}x",
                    settlement.totalPayout,
                    "WIN",
                )
                soundEngine.playBigWinSound()
                lastRoundWon = true
                lastRoundOutcomeText = "${roundPlan.winningSide.label} WINS • +₹%,d".format(settlement.totalPayout)
                winDialogResult = SpinResult(
                    betAmount = settlement.totalBet,
                    multiplier = effectiveMult,
                    winAmount = settlement.totalPayout,
                    isJackpot = settlement.wonSideBets.any { it.multiplier >= 9L },
                )
            } else {
                onRecordRoundHistory(
                    "Andar Bahar",
                    settlement.totalBet,
                    roundPlan.winningSide.label,
                    0L,
                    "LOSE",
                )
                soundEngine.playLoseTone()
                lastRoundWon = false
                lastRoundOutcomeText = "${roundPlan.winningSide.label} WINS • Better luck next round!"
            }
        }
    }

    // Automatic 10-second round countdown timer — starts the game automatically at 0!
    LaunchedEffect(phase, winDialogResult) {
        when (phase) {
            AndarBaharPhase.IDLE -> {
                roundCountdown = 10
                while (roundCountdown > 0 && phase == AndarBaharPhase.IDLE) {
                    if (roundCountdown <= 3 && soundEnabled) {
                        soundEngine.playCountdownTickSound(urgent = true)
                    }
                    delay(1_000L)
                    roundCountdown -= 1
                }
                if (phase == AndarBaharPhase.IDLE && roundCountdown <= 0) {
                    startDealRound(allowNoBet = true)
                }
            }
            AndarBaharPhase.RESULT -> {
                if (winDialogResult == null) {
                    delay(2_200L)
                    if (phase == AndarBaharPhase.RESULT && winDialogResult == null) {
                        andarCards.clear()
                        baharCards.clear()
                        winningSide = null
                        lastRoundOutcomeText = null
                        lastRoundWon = null
                        phase = AndarBaharPhase.IDLE
                    }
                }
            }
            AndarBaharPhase.DEALING -> Unit
        }
    }

    // Gentle pulse glow when a winning side or DEAL button is highlighted
    val infinite = rememberInfiniteTransition(label = "ab_ui_pulse")
    val winGlow by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(540, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ab_win_glow",
    )

    // Full-screen rich dark wood/emerald container (centers nicely on tablets/foldables)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF281104), Color(0xFF042D14), Color(0xFF1F0C02)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            val w = maxWidth
            val h = maxHeight
            val density = LocalDensity.current
            val wPx = with(density) { w.toPx() }
            val hPx = with(density) { h.toPx() }

            // 1. Uploaded Full-Bleed Andar Bahar Background Artwork
            Image(
                painter = painterResource(R.drawable.bg_andar_bahar),
                contentDescription = "Andar Bahar Table",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )

            // 2. Top-Left Back Button Overlay (aligned over built-in golden arrow circle)
            Box(
                modifier = Modifier
                    .offset(x = w * 0.01f, y = h * 0.004f)
                    .size(width = (w * 0.145f).coerceAtLeast(48.dp), height = (h * 0.064f).coerceAtLeast(48.dp))
                    .clip(CircleShape)
                    .clickable(onClick = onBackToLobby)
                    .testTag("andar_bahar_back_button"),
            )

            // 3. Top-Right Wallet Balance Value inside the golden dark pill
            Box(
                modifier = Modifier
                    .offset(x = w * 0.720f, y = h * 0.011f)
                    .size(width = w * 0.172f, height = h * 0.032f)
                    .testTag("andar_bahar_wallet_balance"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = AndarBaharRules.formatCompactRupees(displayedWallet),
                    style = TextStyle(
                        color = AbGoldText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        shadow = Shadow(Color.Black, Offset(0f, 1.5f), 3f),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }

            // 4. Top-Right Green "+" Add Money button hitbox
            Box(
                modifier = Modifier
                    .offset(x = w * 0.878f, y = h * 0.003f)
                    .size(width = (w * 0.115f).coerceAtLeast(48.dp), height = (h * 0.056f).coerceAtLeast(48.dp))
                    .clip(CircleShape)
                    .clickable(onClick = onAddMoneyClick)
                    .testTag("andar_bahar_add_money_button"),
            )

            // 4b. Glowing 10-Second Auto-Start Countdown Timer Pill
            Box(
                modifier = Modifier
                    .offset(y = h * 0.214f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                val isUrgent = phase == AndarBaharPhase.IDLE && roundCountdown <= 3
                Row(
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(999.dp))
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                when {
                                    phase == AndarBaharPhase.DEALING -> listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
                                    isUrgent -> listOf(Color(0xFFDC2626), Color(0xFF7F1D1D))
                                    else -> listOf(Color(0xFF0F3D27), Color(0xFF062014))
                                },
                            ),
                        )
                        .border(
                            width = 1.6.dp,
                            color = if (isUrgent) Color(0xFFFFD54F).copy(alpha = winGlow) else AbGoldBorder,
                            shape = RoundedCornerShape(999.dp),
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .testTag("andar_bahar_timer_badge"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = "Round Timer",
                        tint = if (isUrgent) Color(0xFFFFF59D) else AbGoldText,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = when (phase) {
                            AndarBaharPhase.IDLE -> "Starts in ${roundCountdown}s"
                            AndarBaharPhase.DEALING -> "Dealing..."
                            AndarBaharPhase.RESULT -> "Next round soon"
                        },
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                    )
                }
            }

            // 5. Left RED ANDAR Bet Box & Dealt Card Drop Zone
            val andarBoxW = w * 0.330f
            val andarBoxH = h * 0.205f
            val isAndarWinner = winningSide == AndarBaharSide.ANDAR
            Box(
                modifier = Modifier
                    .offset(x = w * 0.016f, y = h * 0.264f)
                    .size(width = andarBoxW, height = andarBoxH)
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (isAndarWinner || andarBet > 0L) {
                            Modifier.border(
                                width = if (isAndarWinner) 3.dp else 2.dp,
                                color = if (isAndarWinner) Color(0xFFFFEA00).copy(alpha = winGlow) else AbGoldBorder,
                                shape = RoundedCornerShape(12.dp),
                            )
                        } else Modifier,
                    )
                    .clickable { placeChipOnMainSide(AndarBaharSide.ANDAR) }
                    .testTag("andar_bahar_bet_andar"),
            ) {
                // Stacked dealt cards inside the Left ANDAR box
                if (andarCards.isNotEmpty()) {
                    DealtCardStack(
                        cards = andarCards,
                        cardW = andarBoxW * 0.42f,
                        cardH = andarBoxH * 0.48f,
                        winningMatch = isAndarWinner,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(bottom = 18.dp),
                    )
                }

                // Live card count pill (top-left) when dealing/result
                if (andarCards.isNotEmpty()) {
                    MiniLabelBadge(
                        text = "${andarCards.size} ${if (andarCards.size == 1) "card" else "cards"}",
                        bgColor = Color.Black.copy(alpha = 0.72f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                    )
                }

                // Placed bet chip badge
                if (andarBet > 0L) {
                    PlacedBetPill(
                        amount = andarBet,
                        containerColor = AbAndarRed,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp),
                    )
                }

                // Winner crown/flash pill at bottom inside ANDAR box
                if (isAndarWinner) {
                    MiniLabelBadge(
                        text = "★ WINNER ★",
                        bgColor = Color(0xFFEAB308),
                        textColor = Color(0xFF1F1200),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 26.dp),
                    )
                }
            }

            // 6. CENTER QUEEN CARD BOX (matched to uploaded reference image!)
            val centerW = w * 0.272f
            val centerH = h * 0.202f
            QueenCenterCardBox(
                queenCard = centerQueen,
                isDealing = phase == AndarBaharPhase.DEALING,
                hasMatch = winningSide != null,
                modifier = Modifier
                    .offset(x = w * 0.364f, y = h * 0.264f)
                    .size(width = centerW, height = centerH)
                    .testTag("andar_bahar_center_queen"),
            )

            // 7. Right BLUE BAHAR Bet Box & Dealt Card Drop Zone
            val baharBoxW = w * 0.330f
            val baharBoxH = h * 0.205f
            val isBaharWinner = winningSide == AndarBaharSide.BAHAR
            Box(
                modifier = Modifier
                    .offset(x = w * 0.654f, y = h * 0.264f)
                    .size(width = baharBoxW, height = baharBoxH)
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (isBaharWinner || baharBet > 0L) {
                            Modifier.border(
                                width = if (isBaharWinner) 3.dp else 2.dp,
                                color = if (isBaharWinner) Color(0xFFFFEA00).copy(alpha = winGlow) else AbGoldBorder,
                                shape = RoundedCornerShape(12.dp),
                            )
                        } else Modifier,
                    )
                    .clickable { placeChipOnMainSide(AndarBaharSide.BAHAR) }
                    .testTag("andar_bahar_bet_bahar"),
            ) {
                // Stacked dealt cards inside the Right BAHAR box
                if (baharCards.isNotEmpty()) {
                    DealtCardStack(
                        cards = baharCards,
                        cardW = baharBoxW * 0.42f,
                        cardH = baharBoxH * 0.48f,
                        winningMatch = isBaharWinner,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(bottom = 18.dp),
                    )
                }

                // Live card count pill (top-left) when dealing/result
                if (baharCards.isNotEmpty()) {
                    MiniLabelBadge(
                        text = "${baharCards.size} ${if (baharCards.size == 1) "card" else "cards"}",
                        bgColor = Color.Black.copy(alpha = 0.72f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                    )
                }

                // Placed bet chip badge
                if (baharBet > 0L) {
                    PlacedBetPill(
                        amount = baharBet,
                        containerColor = AbBaharBlue,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp),
                    )
                }

                // Winner crown/flash pill at bottom inside BAHAR box
                if (isBaharWinner) {
                    MiniLabelBadge(
                        text = "★ WINNER ★",
                        bgColor = Color(0xFFEAB308),
                        textColor = Color(0xFF1F1200),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 26.dp),
                    )
                }
            }

            // 8. 2×4 Poker Chips Grid (aligned directly over background chips, ₹10 selected by default!)
            val chipCols = listOf(0.022f, 0.264f, 0.506f, 0.748f)
            val chipW = w * 0.228f
            val chipH = h * 0.088f

            // Row 1: ₹10, ₹50, ₹100, ₹500
            AndarBaharRules.chipValuesRow1.forEachIndexed { idx, value ->
                val isSelected = selectedChip == value
                Box(
                    modifier = Modifier
                        .offset(x = w * chipCols[idx], y = h * 0.520f)
                        .size(width = chipW, height = chipH)
                        .clip(CircleShape)
                        .clickable {
                            selectedChip = value
                            soundEngine.playCoinSound()
                        }
                        .testTag("andar_bahar_chip_$value"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        ChipSelectionRing(modifier = Modifier.fillMaxSize())
                    }
                }
            }

            // Row 2: ₹1, ₹5, ₹20, ₹200
            AndarBaharRules.chipValuesRow2.forEachIndexed { idx, value ->
                val isSelected = selectedChip == value
                Box(
                    modifier = Modifier
                        .offset(x = w * chipCols[idx], y = h * 0.613f)
                        .size(width = chipW, height = chipH)
                        .clip(CircleShape)
                        .clickable {
                            selectedChip = value
                            soundEngine.playCoinSound()
                        }
                        .testTag("andar_bahar_chip_$value"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        ChipSelectionRing(modifier = Modifier.fillMaxSize())
                    }
                }
            }

            // 9. Side Bets Bar (4 clickable slots over purple artwork box)
            val sideBetOrder = listOf(
                AndarBaharSideBet.ANDAR_PAIR,
                AndarBaharSideBet.BAHAR_PAIR,
                AndarBaharSideBet.ANDAR_SEQUENCE,
                AndarBaharSideBet.BAHAR_SEQUENCE,
            )
            Row(
                modifier = Modifier
                    .offset(x = w * 0.025f, y = h * 0.718f)
                    .size(width = w * 0.950f, height = h * 0.098f),
            ) {
                sideBetOrder.forEach { sb ->
                    val placed = sideBets[sb] ?: 0L
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(8.dp))
                            .then(
                                if (placed > 0L) {
                                    Modifier.border(
                                        1.6.dp,
                                        AbGoldBorder,
                                        RoundedCornerShape(8.dp),
                                    )
                                } else Modifier,
                            )
                            .clickable { placeChipOnSideBet(sb) }
                            .testTag("andar_bahar_side_${sb.name.lowercase()}"),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        if (placed > 0L) {
                            PlacedBetPill(
                                amount = placed,
                                containerColor = AbSidePurple,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                }
            }

            // 10. Status / Pending Bet & Clear pill floating subtly between Side Bets and DEAL
            if (lastRoundOutcomeText != null && phase == AndarBaharPhase.RESULT) {
                Box(
                    modifier = Modifier
                        .offset(y = h * 0.800f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = lastRoundOutcomeText.orEmpty(),
                        color = if (lastRoundWon == true) Color(0xFFFFEA00) else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .shadow(6.dp, RoundedCornerShape(999.dp))
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (lastRoundWon == true) Color(0xFF14532D).copy(alpha = 0.95f)
                                else Color(0xFF7F1D1D).copy(alpha = 0.95f),
                            )
                            .border(1.2.dp, AbGoldBorder, RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 3.dp),
                    )
                }
            } else if (totalPendingBet > 0L && phase == AndarBaharPhase.IDLE) {
                Box(
                    modifier = Modifier
                        .offset(y = h * 0.801f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .shadow(6.dp, RoundedCornerShape(999.dp))
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF111827).copy(alpha = 0.90f))
                            .border(1.2.dp, AbGoldBorder, RoundedCornerShape(999.dp))
                            .clickable(onClick = ::clearPendingBets)
                            .padding(horizontal = 11.dp, vertical = 3.dp)
                            .testTag("andar_bahar_clear_bets_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = "Bet: ₹%,d".format(totalPendingBet),
                            color = AbGoldText,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Text(text = "•", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear bets",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "Clear",
                            color = Color(0xFFFCA5A5),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // 11. Big Golden DEAL Button Hitbox
            Box(
                modifier = Modifier
                    .offset(x = w * 0.205f, y = h * 0.822f)
                    .size(width = w * 0.590f, height = h * 0.082f)
                    .clip(RoundedCornerShape(28.dp))
                    .then(
                        if (totalPendingBet > 0L && phase == AndarBaharPhase.IDLE) {
                            Modifier.border(
                                2.4.dp,
                                Color(0xFFFFF59D).copy(alpha = winGlow),
                                RoundedCornerShape(28.dp),
                            )
                        } else Modifier,
                    )
                    .clickable(enabled = phase != AndarBaharPhase.DEALING) { startDealRound(allowNoBet = false) }
                    .testTag("andar_bahar_deal_button"),
                contentAlignment = Alignment.Center,
            ) {
                if (phase == AndarBaharPhase.DEALING) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "DEALING...",
                            color = AbGoldText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                        )
                    }
                }
            }

            // 12. Bottom-Left Sound Toggle Button
            Box(
                modifier = Modifier
                    .offset(x = w * 0.01f, y = h * 0.912f)
                    .size(width = (w * 0.165f).coerceAtLeast(48.dp), height = (h * 0.080f).coerceAtLeast(48.dp))
                    .clip(CircleShape)
                    .clickable(onClick = onToggleSound)
                    .testTag("andar_bahar_sound_button"),
                contentAlignment = Alignment.Center,
            ) {
                if (!soundEnabled) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFB91C1C).copy(alpha = 0.92f))
                            .border(1.4.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeOff,
                            contentDescription = "Sound muted",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            // 13. Bottom-Right Trophy / History Button
            Box(
                modifier = Modifier
                    .offset(x = w * 0.825f, y = h * 0.912f)
                    .size(width = (w * 0.165f).coerceAtLeast(48.dp), height = (h * 0.080f).coerceAtLeast(48.dp))
                    .clip(CircleShape)
                    .clickable { showHistory = true }
                    .testTag("andar_bahar_history_button"),
            )

            // 14. SMOOTH FLYING CARD ANIMATION LAYER (flies from Center Queen -> Left ANDAR / Right BAHAR)
            val activeFly = flyingCard
            if (activeFly != null) {
                val p = flyProgress.value
                val startX = wPx * 0.50f
                val startY = hPx * 0.365f
                val endX = if (activeFly.targetSide == AndarBaharSide.ANDAR) wPx * 0.180f else wPx * 0.820f
                val endY = hPx * 0.352f
                val arcLift = with(density) { 42.dp.toPx() } * sin(p * PI).toFloat()

                val curX = startX + (endX - startX) * p
                val curY = startY + (endY - startY) * p - arcLift

                val flyCardW = w * 0.138f
                val flyCardH = h * 0.098f
                val flyWPx = with(density) { flyCardW.toPx() }
                val flyHPx = with(density) { flyCardH.toPx() }

                val rotY = (1f - p) * 180f
                val isFaceUp = p >= 0.45f
                val tiltDeg = (if (activeFly.targetSide == AndarBaharSide.ANDAR) -1f else 1f) * (1f - p) * 18f
                val scale = 0.86f + 0.24f * sin(p * PI).toFloat() + 0.14f * p

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (curX - flyWPx / 2f).roundToInt(),
                                y = (curY - flyHPx / 2f).roundToInt(),
                            )
                        }
                        .graphicsLayer {
                            rotationY = if (isFaceUp) 180f - rotY else rotY
                            rotationZ = tiltDeg
                            scaleX = scale
                            scaleY = scale
                            cameraDistance = 12f * density.density
                        },
                ) {
                    AndarBaharCardView(
                        card = activeFly.card,
                        faceUp = isFaceUp,
                        width = flyCardW,
                        height = flyCardH,
                        isMatchedCard = activeFly.isMatch && isFaceUp,
                    )
                }
            }

            // 15. Recent History Overlay (Trophy button)
            AnimatedVisibility(
                visible = showHistory,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.65f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { showHistory = false },
                        )
                        .padding(horizontal = 14.dp, vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AviatorRecordsTableOverlay(
                        visible = showHistory,
                        recentMultipliers = emptyList(),
                        myGameHistory = andarBaharHistory,
                        onDismiss = { showHistory = false },
                    )
                }
            }
        }
    }

    // 16. Celebratory Win Result Dialog (same Spin Win dialog used across the app!)
    winDialogResult?.let { result ->
        WinResultDialog(
            result = result,
            onDismiss = {
                winDialogResult = null
                if (phase == AndarBaharPhase.RESULT) {
                    andarCards.clear()
                    baharCards.clear()
                    winningSide = null
                    lastRoundOutcomeText = null
                    lastRoundWon = null
                    phase = AndarBaharPhase.IDLE
                }
            },
        )
    }
}

@Composable
private fun DealtCardStack(
    cards: List<PlayingCard>,
    cardW: Dp,
    cardH: Dp,
    winningMatch: Boolean,
    modifier: Modifier = Modifier,
) {
    // Show up to the latest 4 cards neatly fanned so the stack looks crisp inside the box
    val visible = if (cards.size <= 4) cards else cards.takeLast(4)
    val total = visible.size
    Box(
        modifier = modifier.size(width = cardW + 30.dp, height = cardH + 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        visible.forEachIndexed { idx, card ->
            val centeredOffset = ((idx - (total - 1) / 2f) * 9f).dp
            val tilt = (idx - (total - 1) / 2f) * 4.5f
            val isTopCard = idx == visible.lastIndex
            AndarBaharCardView(
                card = card,
                faceUp = true,
                width = cardW,
                height = cardH,
                isMatchedCard = isTopCard && winningMatch,
                modifier = Modifier
                    .offset(x = centeredOffset)
                    .rotate(tilt),
            )
        }
    }
}

@Composable
private fun MiniLabelBadge(
    text: String,
    bgColor: Color,
    textColor: Color = Color.White,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = textColor,
        fontSize = 8.5.sp,
        fontWeight = FontWeight.Black,
        maxLines = 1,
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(999.dp))
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .border(0.9.dp, AbGoldBorder, RoundedCornerShape(999.dp))
            .padding(horizontal = 6.dp, vertical = 1.5.dp),
    )
}
