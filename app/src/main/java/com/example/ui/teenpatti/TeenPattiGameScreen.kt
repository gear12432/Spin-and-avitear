package com.example.ui.teenpatti

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private const val BOOT_AMOUNT = 10L
private const val TURN_DURATION_MS = 5000L

@Composable
fun TeenPattiGameScreen(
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
    DisposableEffect(Unit) { onDispose { /* AudioTrack auto-releases after short clips */ } }

    val initialPlayers = remember(userName) {
        listOf(
            TeenPattiPlayer(0, userName.ifBlank { "You" }, true, totalBalance, Color(0xFF059669)),
            TeenPattiPlayer(1, "Priya", false, 1850L, Color(0xFFDB2777)), // Immediate left of user (SIDESHOW!)
            TeenPattiPlayer(2, "Aarav", false, 2400L, Color(0xFF2563EB)), // Upper-left
            TeenPattiPlayer(3, "Rohan", false, 3100L, Color(0xFF7C3AED)), // Upper-right
            TeenPattiPlayer(4, "Neha", false, 1620L, Color(0xFFEA580C)),  // Lower-right
        )
    }

    var players by remember { mutableStateOf(initialPlayers) }
    LaunchedEffect(totalBalance) {
        players = players.map { p -> if (p.isUser) p.copy(balance = totalBalance) else p }
    }

    var phase by remember { mutableStateOf(TeenPattiPhase.WAITING) }
    var roundNumber by remember { mutableIntStateOf(1) }
    var activeSeatIndex by remember { mutableIntStateOf(0) }
    var turnProgress by remember { mutableFloatStateOf(1f) }
    var potAmount by remember { mutableLongStateOf(0L) }
    var currentBlindStake by remember { mutableLongStateOf(BOOT_AMOUNT) }
    var userTotalInvested by remember { mutableLongStateOf(0L) }
    var statusBanner by remember { mutableStateOf("Starting Round...") }
    var showRecordsDialog by remember { mutableStateOf(false) }
    var showLightning by remember { mutableStateOf(false) }
    var sideshowPair by remember { mutableStateOf(0 to 1) }
    var revealAllCards by remember { mutableStateOf(false) }
    var twoPlayerShowCountdownSec by remember { mutableIntStateOf(0) }
    var winnerDialogInfo by remember { mutableStateOf<WinnerDialogInfo?>(null) }
    var turnTriggerId by remember { mutableIntStateOf(0) }
    var coinSeqId by remember { mutableLongStateOf(1L) }

    val flyingCoins = remember { mutableStateListOf<FlyingCoinEvent>() }
    val boardCoins = remember { mutableStateListOf<BoardCoin>() }
    val dealAnim = remember { Animatable(0f) }

    // Effective stake the logged-in user must pay right now (2x when SEEN!)
    val userPlayer = players.firstOrNull { it.isUser } ?: players.first()
    val effectiveUserBet = if (userPlayer.isSeen) currentBlindStake * 2L else currentBlindStake
    val activePlayers = players.filter { !it.isPacked }
    val canSideshow = phase == TeenPattiPhase.PLAYING &&
        activeSeatIndex == 0 &&
        !userPlayer.isPacked &&
        activePlayers.size > 2

    fun spawnCoin(fromSeat: Int, amount: Long) {
        coinSeqId += 1L
        val id = coinSeqId
        val tx = (Random.nextFloat() * 2f - 1f) * 0.92f
        val ty = (Random.nextFloat() * 2f - 1f) * 0.88f
        val rot = (Random.nextFloat() * 44f - 22f)
        val event = FlyingCoinEvent(id, fromSeat, amount, targetOffsetX = tx, targetOffsetY = ty)
        flyingCoins.add(event)
        soundEngine.playCoinSound()
        scope.launch {
            delay(680L)
            flyingCoins.removeAll { it.id == id }
            // Keep the landed golden star coin VISIBLE on the board (cap visual stack at 42 coins)
            if (boardCoins.size >= 42) {
                boardCoins.removeAt(0)
            }
            boardCoins.add(BoardCoin(id = id, offsetXFraction = tx, offsetYFraction = ty, rotationDeg = rot, amount = amount))
        }
    }

    fun nextActiveSeat(fromSeat: Int, currentList: List<TeenPattiPlayer>): Int {
        for (step in 1..5) {
            val candidate = (fromSeat + step) % 5
            if (!currentList[candidate].isPacked) return candidate
        }
        return fromSeat
    }

    // Immediate next active clockwise seat (for User seat 0, targets Seat 1 Priya or next active left neighbor)
    fun sideshowTargetSeat(fromSeat: Int, currentList: List<TeenPattiPlayer>): Int? {
        for (step in 1..4) {
            val candidate = (fromSeat + step) % 5
            if (!currentList[candidate].isPacked) return candidate
        }
        return null
    }

    fun finishRoundWithWinner(winnerSeat: Int, reason: String) {
        if (phase == TeenPattiPhase.SHOWDOWN) return
        phase = TeenPattiPhase.SHOWDOWN
        revealAllCards = true
        showLightning = false
        twoPlayerShowCountdownSec = 0

        val wonPot = potAmount
        val winner = players.getOrNull(winnerSeat)
        val handLabel = winner?.let { TeenPattiRules.evaluateHand(it.cards).category.title }.orEmpty()

        val updatedPlayers = players.map { p ->
            if (p.seatIndex == winnerSeat) {
                p.copy(
                    isWinner = true,
                    balance = if (p.isUser) p.balance else p.balance + wonPot,
                    lastAction = "WON ₹$wonPot",
                )
            } else p
        }
        players = updatedPlayers

        val resolvedWinner = updatedPlayers.firstOrNull { it.seatIndex == winnerSeat }
        if (resolvedWinner != null) {
            winnerDialogInfo = WinnerDialogInfo(
                winner = resolvedWinner,
                wonAmount = wonPot,
                handLabel = handLabel.ifBlank { "BEST HAND" },
                reason = reason,
            )
        }

        if (winner?.isUser == true) {
            soundEngine.playWinFanfare()
            latestCreditWin(userTotalInvested, wonPot, 2)
            latestRecordHistory("Teen Patti", userTotalInvested, handLabel.ifBlank { "WIN" }, wonPot, "WIN")
            statusBanner = "YOU WIN ₹$wonPot! ($handLabel)"
        } else {
            soundEngine.playWinFanfare()
            if (userTotalInvested > 0L) {
                latestRecordHistory("Teen Patti", userTotalInvested, handLabel.ifBlank { "LOSS" }, 0L, "LOSS")
            }
            statusBanner = "${winner?.name ?: "Player"} Wins ₹$wonPot ($reason)"
        }

        val currentRoundAtWin = roundNumber
        scope.launch {
            delay(4200L)
            if (roundNumber == currentRoundAtWin && phase == TeenPattiPhase.SHOWDOWN) {
                winnerDialogInfo = null
                roundNumber += 1
            }
        }
    }

    fun advanceTurn(afterSeat: Int, updatedList: List<TeenPattiPlayer>) {
        val remaining = updatedList.filter { !it.isPacked }
        if (remaining.size <= 1) {
            val winSeat = remaining.firstOrNull()?.seatIndex ?: afterSeat
            finishRoundWithWinner(winSeat, "All Others Packed")
            return
        }
        activeSeatIndex = nextActiveSeat(afterSeat, updatedList)
        turnProgress = 1f
        turnTriggerId += 1
    }

    fun packPlayer(seatIndex: Int, reason: String = "PACK") {
        soundEngine.playPackSound()
        val updated = players.map { p ->
            if (p.seatIndex == seatIndex) p.copy(isPacked = true, lastAction = reason) else p
        }
        players = updated
        if (seatIndex == activeSeatIndex) {
            advanceTurn(seatIndex, updated)
        } else {
            val remaining = updated.filter { !it.isPacked }
            if (remaining.size <= 1) {
                finishRoundWithWinner(remaining.first().seatIndex, "All Others Packed")
            }
        }
    }

    fun playUserChaal() {
        if (phase != TeenPattiPhase.PLAYING || activeSeatIndex != 0 || userPlayer.isPacked) return
        val payAmt = effectiveUserBet
        if (payAmt > latestBalance) {
            latestShowMessage("Insufficient balance! Tap + to add coins.")
            return
        }
        scope.launch {
            val ok = latestPlaceBet(payAmt)
            if (!ok) {
                latestShowMessage("Insufficient balance! Tap + to add coins.")
                return@launch
            }
            userTotalInvested += payAmt
            potAmount += payAmt
            spawnCoin(0, payAmt)
            val updated = players.map { p ->
                if (p.isUser) {
                    p.copy(
                        lastAction = if (p.isSeen) "CHAAL ₹$payAmt" else "BLIND ₹$payAmt",
                        lastBetAmount = payAmt,
                    )
                } else p
            }
            players = updated
            statusBanner = "You played ${if (userPlayer.isSeen) "CHAAL" else "BLIND"} ₹$payAmt"
            advanceTurn(0, updated)
        }
    }

    fun triggerShowOnCards() {
        if (userPlayer.isPacked || phase != TeenPattiPhase.PLAYING) return
        if (!userPlayer.isSeen) {
            soundEngine.playCardFlipSound()
            players = players.map { p ->
                if (p.isUser) p.copy(isSeen = true, lastAction = "SEEN") else p
            }
            val handName = TeenPattiRules.evaluateHand(userPlayer.cards).category.title
            statusBanner = "Cards Shown: $handName (2x Chaal: ₹${currentBlindStake * 2L})"
        } else if (activePlayers.size == 2) {
            // Final 2-player Showdown!
            val other = activePlayers.firstOrNull { !it.isUser } ?: return
            val payAmt = currentBlindStake * 2L
            if (payAmt > latestBalance) {
                latestShowMessage("Need ₹$payAmt for Final Show!")
                return
            }
            scope.launch {
                val ok = latestPlaceBet(payAmt)
                if (!ok) return@launch
                userTotalInvested += payAmt
                potAmount += payAmt
                spawnCoin(0, payAmt)
                val myRank = TeenPattiRules.evaluateHand(userPlayer.cards)
                val oppRank = TeenPattiRules.evaluateHand(other.cards)
                val winnerSeat = if (myRank >= oppRank) 0 else other.seatIndex
                finishRoundWithWinner(winnerSeat, "Showdown!")
            }
        }
    }

    fun executeSideshowBattle(challengerSeat: Int, targetSeat: Int, betPaidByChallenger: Long) {
        val challenger = players.getOrNull(challengerSeat) ?: return
        val target = players.getOrNull(targetSeat) ?: return
        scope.launch {
            // Reveal challenger as SEEN and trigger 4-color electric lightning between BOTH players!
            players = players.map { p ->
                if (p.seatIndex == challengerSeat) p.copy(isSeen = true, lastAction = "SIDESHOW") else p
            }

            sideshowPair = challengerSeat to targetSeat
            phase = TeenPattiPhase.SIDESHOW_ANIM
            showLightning = true
            soundEngine.playLightningSideshowSound()
            val cLabel = if (challenger.isUser) "You" else challenger.name
            val tLabel = if (target.isUser) "You" else target.name
            statusBanner = "⚡ $cLabel SIDESHOW vs $tLabel..."
            delay(1750L)
            showLightning = false

            val cRank = TeenPattiRules.evaluateHand(challenger.cards)
            val tRank = TeenPattiRules.evaluateHand(target.cards)
            val loserSeat = if (cRank > tRank) targetSeat else challengerSeat
            val winnerSeat = if (loserSeat == challengerSeat) targetSeat else challengerSeat
            val loserName = if (loserSeat == 0) "You" else players.getOrNull(loserSeat)?.name ?: "Player"
            val updated = players.map { p ->
                when (p.seatIndex) {
                    loserSeat -> p.copy(isPacked = true, lastAction = "LOST SHOW")
                    winnerSeat -> p.copy(lastAction = "WON SHOW")
                    else -> p
                }
            }
            players = updated
            statusBanner = "⚡ $loserName packed after Sideshow!"
            phase = TeenPattiPhase.PLAYING
            advanceTurn(challengerSeat, updated)
        }
    }

    fun triggerSideshow() {
        if (!canSideshow) return
        val targetSeat = sideshowTargetSeat(0, players) ?: return
        val targetPlayer = players.getOrNull(targetSeat) ?: return
        val payAmt = if (userPlayer.isSeen) currentBlindStake * 2L else currentBlindStake
        if (payAmt > latestBalance) {
            latestShowMessage("Insufficient balance for Sideshow (₹$payAmt)!")
            return
        }
        scope.launch {
            val ok = latestPlaceBet(payAmt)
            if (!ok) return@launch
            userTotalInvested += payAmt
            potAmount += payAmt
            spawnCoin(0, payAmt)
            executeSideshowBattle(challengerSeat = 0, targetSeat = targetSeat, betPaidByChallenger = payAmt)
        }
    }

    // Start new round: Queen deals 3 cards to all 5 players + ₹10 boot coin flies from every player to center pot!
    LaunchedEffect(roundNumber) {
        phase = TeenPattiPhase.DEALING
        revealAllCards = false
        showLightning = false
        twoPlayerShowCountdownSec = 0
        winnerDialogInfo = null
        boardCoins.clear()
        flyingCoins.clear()
        currentBlindStake = BOOT_AMOUNT
        potAmount = 0L
        userTotalInvested = 0L
        activeSeatIndex = 0
        turnProgress = 1f
        statusBanner = "Round #$roundNumber • Queen Dealing..."

        val deck = TeenPattiRules.createShuffledDeck()
        val dealtPlayers = players.mapIndexed { idx, p ->
            val hand = deck.subList(idx * 3, idx * 3 + 3)
            val nextBal = if (p.isUser) latestBalance else (p.balance - BOOT_AMOUNT).coerceAtLeast(250L)
            p.copy(
                cards = hand,
                isSeen = false,
                isPacked = false,
                isWinner = false,
                balance = nextBal,
                lastAction = "BOOT ₹$BOOT_AMOUNT",
                lastBetAmount = BOOT_AMOUNT,
            )
        }
        players = dealtPlayers

        // Deduct real ₹10 boot from logged-in user (if balance allows, otherwise inform & still demo seat)
        if (latestBalance >= BOOT_AMOUNT) {
            if (latestPlaceBet(BOOT_AMOUNT)) {
                userTotalInvested = BOOT_AMOUNT
            }
        } else {
            latestShowMessage("Low balance! Tap + to add coins (playing ₹10 boot preview).")
        }

        // Smooth sequential dealing wave from Queen + flying ₹10 boot coins from ALL 5 players!
        dealAnim.snapTo(0f)
        soundEngine.playCardFlipSound()
        dealtPlayers.forEach { seat ->
            spawnCoin(seat.seatIndex, BOOT_AMOUNT)
            potAmount += BOOT_AMOUNT
            delay(130L)
        }
        dealAnim.animateTo(1f, animationSpec = tween(durationMillis = 820))
        dealAnim.snapTo(0f)

        phase = TeenPattiPhase.PLAYING
        activeSeatIndex = 0
        turnProgress = 1f
        turnTriggerId += 1
        statusBanner = "Your Turn (5s) • Tap SHOW or CHAAL"
    }

    // Automatic 10-second SHOW countdown whenever exactly 2 active players remain in the round
    val activeCount = activePlayers.size
    LaunchedEffect(roundNumber, activeCount) {
        if (activeCount != 2 || (phase != TeenPattiPhase.PLAYING && phase != TeenPattiPhase.SIDESHOW_ANIM)) {
            twoPlayerShowCountdownSec = 0
            return@LaunchedEffect
        }
        for (sec in 10 downTo 1) {
            if (phase == TeenPattiPhase.SHOWDOWN || phase == TeenPattiPhase.DEALING) {
                twoPlayerShowCountdownSec = 0
                return@LaunchedEffect
            }
            twoPlayerShowCountdownSec = sec
            delay(1000L)
        }
        twoPlayerShowCountdownSec = 0
        if (phase != TeenPattiPhase.SHOWDOWN) {
            val remainingTwo = players.filter { !it.isPacked }
            if (remainingTwo.size == 2) {
                val p1 = remainingTwo[0]
                val p2 = remainingTwo[1]
                val r1 = TeenPattiRules.evaluateHand(p1.cards)
                val r2 = TeenPattiRules.evaluateHand(p2.cards)
                val winnerSeat = if (r1 >= r2) p1.seatIndex else p2.seatIndex
                finishRoundWithWinner(winnerSeat, "Auto Showdown (10s)")
            } else if (remainingTwo.size == 1) {
                finishRoundWithWinner(remainingTwo.first().seatIndex, "All Others Packed")
            }
        }
    }

    // Strict 5-second turn countdown timer (auto-packs on 0s; AI bots act naturally)
    LaunchedEffect(turnTriggerId, phase) {
        if (phase != TeenPattiPhase.PLAYING) return@LaunchedEffect
        val seat = activeSeatIndex
        val current = players.getOrNull(seat) ?: return@LaunchedEffect
        if (current.isPacked) {
            advanceTurn(seat, players)
            return@LaunchedEffect
        }

        val startMs = System.currentTimeMillis()
        val aiActAtMs = if (!current.isUser) Random.nextLong(1150L, 2650L) else Long.MAX_VALUE
        var aiActed = false

        while (phase == TeenPattiPhase.PLAYING && activeSeatIndex == seat) {
            val elapsed = System.currentTimeMillis() - startMs
            turnProgress = (1f - elapsed.toFloat() / TURN_DURATION_MS.toFloat()).coerceIn(0f, 1f)

            if (!current.isUser && !aiActed && elapsed >= aiActAtMs) {
                aiActed = true
                val strength = TeenPattiRules.evaluateHand(current.cards).category.strength
                val targetForSideshow = sideshowTargetSeat(seat, players)
                val aliveCount = players.count { !it.isPacked }
                val canBotSideshow = aliveCount > 2 && targetForSideshow != null && potAmount >= BOOT_AMOUNT * 5L
                val botSideshowChance = if (current.isSeen) 0.44f else 0.30f

                if (canBotSideshow && Random.nextFloat() < botSideshowChance) {
                    val payAmt = if (current.isSeen) currentBlindStake * 2L else currentBlindStake
                    potAmount += payAmt
                    spawnCoin(seat, payAmt)
                    players = players.map { p ->
                        if (p.seatIndex == seat) {
                            p.copy(
                                isSeen = true,
                                balance = (p.balance - payAmt).coerceAtLeast(100L),
                                lastAction = "SIDESHOW ₹$payAmt",
                                lastBetAmount = payAmt,
                            )
                        } else p
                    }
                    executeSideshowBattle(
                        challengerSeat = seat,
                        targetSeat = targetForSideshow!!,
                        betPaidByChallenger = payAmt,
                    )
                    return@LaunchedEffect
                }

                val willPack = (strength == 1 && Random.nextFloat() < 0.20f && aliveCount > 2)
                if (willPack) {
                    statusBanner = "${current.name} packed"
                    packPlayer(seat, "PACK")
                } else {
                    val willSee = !current.isSeen && Random.nextFloat() < 0.42f
                    val payAmt = if (willSee || current.isSeen) currentBlindStake * 2L else currentBlindStake
                    potAmount += payAmt
                    spawnCoin(seat, payAmt)
                    val updated = players.map { p ->
                        if (p.seatIndex == seat) {
                            p.copy(
                                isSeen = p.isSeen || willSee,
                                balance = (p.balance - payAmt).coerceAtLeast(100L),
                                lastAction = if (p.isSeen || willSee) "CHAAL ₹$payAmt" else "BLIND ₹$payAmt",
                                lastBetAmount = payAmt,
                            )
                        } else p
                    }
                    players = updated
                    statusBanner = "${current.name} played ${if (willSee || current.isSeen) "CHAAL" else "BLIND"} ₹$payAmt"
                    advanceTurn(seat, updated)
                }
                return@LaunchedEffect
            }

            if (elapsed >= TURN_DURATION_MS) {
                statusBanner = "${if (current.isUser) "You" else current.name} timed out — Auto PACK!"
                packPlayer(seat, "TIME PACK")
                return@LaunchedEffect
            }
            delay(45L)
        }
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
                            Color(0xAA03120B),
                            Color(0x55041B11),
                            Color(0xDD020E08),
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
            // Compact Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBackToLobby,
                    modifier = Modifier.testTag("teen_patti_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = TpGold,
                    )
                }

                // Balance Capsule with + Add Money button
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
                                .testTag("teen_patti_add_money_button"),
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

            // Status Strip
            // Status Strip (shows live 10s auto-SHOW countdown when exactly 2 active players remain!)
            val statusDisplayText = if (twoPlayerShowCountdownSec > 0) {
                "⚡ Final 2 Players • Auto SHOW in ${twoPlayerShowCountdownSec}s"
            } else {
                statusBanner
            }
            val statusBorderColor = if (twoPlayerShowCountdownSec > 0) {
                Color(0xFFFFEA00)
            } else {
                TpGold.copy(alpha = 0.65f)
            }
            val statusBgColor = if (twoPlayerShowCountdownSec > 0) {
                Color(0xEE4C1D95)
            } else {
                Color(0xCC061C12)
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 4.dp)
                    .testTag("teen_patti_status_banner"),
                shape = RoundedCornerShape(999.dp),
                color = statusBgColor,
                border = BorderStroke(1.dp, statusBorderColor),
            ) {
                Text(
                    text = statusDisplayText,
                    color = if (twoPlayerShowCountdownSec > 0) Color.White else Color(0xFFFEF08A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                )
            }

            // MAIN PLAYABLE TEEN PATTI BOARD STAGE
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                val boardW = constraints.maxWidth.toFloat()
                val boardH = constraints.maxHeight.toFloat()

                // Emerald Felt Oval Table with 3D Mahogany & Gold Rim
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val padX = size.width * 0.09f
                    val padTop = size.height * 0.12f
                    val padBottom = size.height * 0.14f
                    val tw = size.width - padX * 2f
                    val th = size.height - padTop - padBottom

                    // Outer dark shadow
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.6f),
                        topLeft = Offset(padX - 6f, padTop + 8f),
                        size = Size(tw + 12f, th + 12f),
                        cornerRadius = CornerRadius(tw * 0.45f, th * 0.25f),
                    )
                    // Mahogany wood & gold outer rail
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF6B3410), Color(0xFF3E1C07), Color(0xFF5C2D0C)),
                        ),
                        topLeft = Offset(padX, padTop),
                        size = Size(tw, th),
                        cornerRadius = CornerRadius(tw * 0.45f, th * 0.25f),
                    )
                    // Emerald felt inner surface
                    val rim = 11.dp.toPx()
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            listOf(TpFeltCenter, TpEmerald, TpEmeraldDeep),
                            center = Offset(size.width / 2f, size.height * 0.44f),
                            radius = tw * 0.65f,
                        ),
                        topLeft = Offset(padX + rim, padTop + rim),
                        size = Size(tw - rim * 2f, th - rim * 2f),
                        cornerRadius = CornerRadius(tw * 0.42f, th * 0.23f),
                    )
                    // Inner ornate gold pinstripe
                    drawRoundRect(
                        color = TpGold.copy(alpha = 0.55f),
                        topLeft = Offset(padX + rim + 10.dp.toPx(), padTop + rim + 10.dp.toPx()),
                        size = Size(tw - (rim + 10.dp.toPx()) * 2f, th - (rim + 10.dp.toPx()) * 2f),
                        cornerRadius = CornerRadius(tw * 0.39f, th * 0.21f),
                        style = Stroke(width = 1.6.dp.toPx()),
                    )
                }

                // TOP CENTER: QUEEN DEALER (Deals 3 cards to all 5 players)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .shadow(10.dp, CircleShape)
                            .clip(CircleShape)
                            .border(2.5.dp, TpGold, CircleShape),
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
                        border = BorderStroke(1.dp, TpGold),
                        modifier = Modifier.offset(y = (-6).dp),
                    ) {
                        Text(
                            text = "QUEEN",
                            color = TpGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp),
                        )
                    }
                }

                // PERSISTENT GOLDEN STAR COIN STACK (stays clearly visible on the board below the POT badge!)
                BoardCoinPileLayer(coins = boardCoins)

                // CENTER POT BADGE (positioned right above the visible coin pile so zero coins hide!)
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = (-64).dp)
                        .shadow(8.dp, RoundedCornerShape(999.dp)),
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xEE042919),
                    border = BorderStroke(1.8.dp, TpGold),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_teen_patti_coin),
                            contentDescription = "Pot coins",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "POT AMOUNT",
                                color = Color(0xFFA7F3D0),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "₹$potAmount",
                                color = TpGold,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                            )
                        }
                    }
                }

                // 2 LEFT PLAYERS (Aarav upper-left, Priya lower-left next to User)
                players.getOrNull(2)?.let { p ->
                    TeenPattiPlayerSeat(
                        player = p,
                        isActiveTurn = phase == TeenPattiPhase.PLAYING && activeSeatIndex == p.seatIndex,
                        turnProgress = if (activeSeatIndex == p.seatIndex) turnProgress else 0f,
                        revealAllCards = revealAllCards,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 6.dp, top = maxHeight * 0.13f),
                    )
                }
                players.getOrNull(1)?.let { p ->
                    TeenPattiPlayerSeat(
                        player = p,
                        isActiveTurn = phase == TeenPattiPhase.PLAYING && activeSeatIndex == p.seatIndex,
                        turnProgress = if (activeSeatIndex == p.seatIndex) turnProgress else 0f,
                        revealAllCards = revealAllCards,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 6.dp, bottom = maxHeight * 0.24f),
                    )
                }

                // 2 RIGHT PLAYERS (Rohan upper-right, Neha lower-right)
                players.getOrNull(3)?.let { p ->
                    TeenPattiPlayerSeat(
                        player = p,
                        isActiveTurn = phase == TeenPattiPhase.PLAYING && activeSeatIndex == p.seatIndex,
                        turnProgress = if (activeSeatIndex == p.seatIndex) turnProgress else 0f,
                        revealAllCards = revealAllCards,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 6.dp, top = maxHeight * 0.13f),
                    )
                }
                players.getOrNull(4)?.let { p ->
                    TeenPattiPlayerSeat(
                        player = p,
                        isActiveTurn = phase == TeenPattiPhase.PLAYING && activeSeatIndex == p.seatIndex,
                        turnProgress = if (activeSeatIndex == p.seatIndex) turnProgress else 0f,
                        revealAllCards = revealAllCards,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = maxHeight * 0.24f),
                    )
                }

                // BOTTOM CENTER: LOGGED-IN USER (with small SHOW button directly on top of the 3 taash cards!)
                TeenPattiPlayerSeat(
                    player = userPlayer,
                    isActiveTurn = phase == TeenPattiPhase.PLAYING && activeSeatIndex == 0,
                    turnProgress = if (activeSeatIndex == 0) turnProgress else 0f,
                    revealAllCards = revealAllCards,
                    showButtonOnCards = phase == TeenPattiPhase.PLAYING &&
                        !userPlayer.isPacked &&
                        (!userPlayer.isSeen || activePlayers.size == 2),
                    onShowCardsClick = ::triggerShowOnCards,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp),
                )

                // Animated Dealing Cards Wave from Queen
                DealingCardsAnimationOverlay(
                    dealWaveProgress = dealAnim.value,
                    activeSeats = listOf(0, 1, 2, 3, 4),
                )

                // Animated Flying Custom Golden Star Coins from every player to the center board pile
                FlyingCoinAnimationLayer(coins = flyingCoins)

                // Multicolor Electric Lightning Sideshow Effect (between ANY 2 competing players!)
                SideshowLightningOverlay(
                    isActive = showLightning,
                    fromSeat = sideshowPair.first,
                    toSeat = sideshowPair.second,
                )
            }

            // SINGLE-LINE BOTTOM ACTION BAR: [PACK] [− ₹Amount +] [SIDESHOW] [CHAAL/BLIND]
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xEE07140E),
                border = BorderStroke(1.dp, TpGold.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // 1. PACK Button (Compact Red)
                    Button(
                        onClick = { if (phase == TeenPattiPhase.PLAYING && !userPlayer.isPacked) packPlayer(0, "PACK") },
                        enabled = phase == TeenPattiPhase.PLAYING && activeSeatIndex == 0 && !userPlayer.isPacked,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC2626),
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("teen_patti_pack_button"),
                    ) {
                        Text(
                            text = "PACK",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    // 2. Compact Amount Stepper (− ₹Amount +) with zero wasted blank space
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF111D16),
                        border = BorderStroke(1.dp, TpGold.copy(alpha = 0.7f)),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(0.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 28.dp, height = 48.dp)
                                    .clickable {
                                        if (currentBlindStake > BOOT_AMOUNT) {
                                            currentBlindStake = (currentBlindStake / 2L).coerceAtLeast(BOOT_AMOUNT)
                                        }
                                    }
                                    .testTag("teen_patti_minus_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Remove,
                                    contentDescription = "Decrease stake",
                                    tint = TpGold,
                                    modifier = Modifier.size(16.dp),
                                )
                            }

                            Column(
                                modifier = Modifier.padding(horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = if (userPlayer.isSeen) "2X" else "BLIND",
                                    color = if (userPlayer.isSeen) Color(0xFF93C5FD) else Color(0xFF6EE7B7),
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 8.sp,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "₹$effectiveUserBet",
                                    color = TpGold,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Black,
                                    lineHeight = 14.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(width = 28.dp, height = 48.dp)
                                    .clickable {
                                        val doubled = (currentBlindStake * 2L).coerceAtMost(5000L)
                                        currentBlindStake = doubled
                                    }
                                    .testTag("teen_patti_plus_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "Double stake",
                                    tint = TpGold,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    // 3. SIDESHOW Button (Single-line inline electric purple button!)
                    Button(
                        onClick = ::triggerSideshow,
                        enabled = canSideshow,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF7C3AED),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF1F2937),
                            disabledContentColor = Color(0xFF6B7280),
                        ),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("teen_patti_sideshow_button"),
                    ) {
                        Icon(
                            Icons.Rounded.Bolt,
                            contentDescription = "Sideshow lightning",
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "SIDESHOW",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // 4. CHAAL / BLIND Button (Compact Green + plays coin sound!)
                    Button(
                        onClick = ::playUserChaal,
                        enabled = phase == TeenPattiPhase.PLAYING && activeSeatIndex == 0 && !userPlayer.isPacked,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF16A34A),
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("teen_patti_chaal_button"),
                    ) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = if (userPlayer.isSeen) "CHAAL" else "BLIND",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        // Royal Queen Winner Congratulations Dialog
        winnerDialogInfo?.let { info ->
            QueenWinnerDialog(
                info = info,
                onNextRound = {
                    winnerDialogInfo = null
                    roundNumber += 1
                },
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
