package com.example.ui.teenpatti

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal val TpGold = Color(0xFFFFD54F)
internal val TpGoldDeep = Color(0xFFB47B00)
internal val TpTimerYellow = Color(0xFFFFEA00)
internal val TpEmerald = Color(0xFF0A6B44)
internal val TpEmeraldDeep = Color(0xFF043B24)
internal val TpFeltCenter = Color(0xFF158A58)
internal val TpCrimson = Color(0xFFB91C1C)

@Composable
internal fun TeenPattiCardView(
    card: PlayingCard?,
    faceUp: Boolean,
    width: Dp = 32.dp,
    height: Dp = 46.dp,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .size(width = width, height = height)
            .shadow(4.dp, RoundedCornerShape(6.dp)),
        shape = RoundedCornerShape(6.dp),
        color = if (faceUp && card != null) Color(0xFFFFFBF2) else Color(0xFF881337),
        border = BorderStroke(
            width = 1.1.dp,
            color = if (faceUp && card != null) Color(0xFFE2E8F0) else TpGold,
        ),
    ) {
        if (faceUp && card != null) {
            val ink = if (card.suit.isRed) Color(0xFFDC2626) else Color(0xFF111827)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 3.dp, vertical = 2.dp),
            ) {
                Column(
                    modifier = Modifier.align(Alignment.TopStart),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = card.rankLabel,
                        color = ink,
                        fontSize = if (width >= 40.dp) 12.sp else 9.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = if (width >= 40.dp) 12.sp else 9.sp,
                    )
                    Text(
                        text = card.suit.symbol,
                        color = ink,
                        fontSize = if (width >= 40.dp) 10.sp else 8.sp,
                        lineHeight = if (width >= 40.dp) 10.sp else 8.sp,
                    )
                }
                Text(
                    text = card.suit.symbol,
                    color = ink,
                    fontSize = if (width >= 40.dp) 20.sp else 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        } else {
            // Ornate royal crimson & gold card back pattern
            Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF9F1239), Color(0xFF581C87), Color(0xFF881337)),
                    ),
                )
                drawRect(
                    color = TpGold.copy(alpha = 0.85f),
                    style = Stroke(width = 1.6f),
                )
                val cx = size.width / 2f
                val cy = size.height / 2f
                val diamond = Path().apply {
                    moveTo(cx, size.height * 0.2f)
                    lineTo(size.width * 0.8f, cy)
                    lineTo(cx, size.height * 0.8f)
                    lineTo(size.width * 0.2f, cy)
                    close()
                }
                drawPath(diamond, color = TpGold.copy(alpha = 0.45f))
                drawPath(diamond, color = TpGold, style = Stroke(width = 1.2f))
                drawCircle(color = TpGold, radius = 2.6f, center = Offset(cx, cy))
            }
        }
    }
}

@Composable
internal fun TeenPattiPlayerSeat(
    player: TeenPattiPlayer,
    isActiveTurn: Boolean,
    turnProgress: Float, // 1f -> 0f over 5 seconds
    revealAllCards: Boolean,
    showButtonOnCards: Boolean = false,
    onShowCardsClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val avatarSize = if (player.isUser) 56.dp else 46.dp
    val cardW = if (player.isUser) 44.dp else 26.dp
    val cardH = if (player.isUser) 62.dp else 38.dp
    val alphaVal = if (player.isPacked) 0.48f else 1f
    val showCardsFaceUp = (player.isUser && player.isSeen) || (revealAllCards && !player.isPacked)

    Column(
        modifier = modifier.alpha(alphaVal),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        // For opponents, show small 3-card fan right beside/above avatar compactly
        if (!player.isUser && player.cards.isNotEmpty()) {
            Box(
                modifier = Modifier.size(width = cardW + 24.dp, height = cardH + 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                player.cards.forEachIndexed { idx, card ->
                    val offsetX = ((idx - 1) * 11).dp
                    val angle = (idx - 1) * 12f
                    TeenPattiCardView(
                        card = card,
                        faceUp = showCardsFaceUp,
                        width = cardW,
                        height = cardH,
                        modifier = Modifier
                            .offset(x = offsetX, y = if (idx == 1) (-2).dp else 1.dp)
                            .rotate(angle),
                    )
                }
            }
        }

        // Profile Circle with Gold Round Border + 5-Second Yellow Progress Ring
        Box(
            modifier = Modifier.size(avatarSize + 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 3.6.dp.toPx()
                val pad = strokeW / 2f + 1.dp.toPx()
                val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)

                // Always draw royal gold outer track
                drawCircle(
                    brush = Brush.linearGradient(
                        if (player.isWinner) {
                            listOf(Color(0xFFFFF59D), TpGold, Color(0xFFF59E0B))
                        } else if (isActiveTurn) {
                            listOf(TpTimerYellow, TpGold, Color(0xFFFFAB00))
                        } else {
                            listOf(TpGold.copy(alpha = 0.72f), TpGoldDeep.copy(alpha = 0.72f))
                        },
                    ),
                    radius = (size.minDimension / 2f) - pad,
                    style = Stroke(width = if (isActiveTurn || player.isWinner) strokeW else 2.2.dp.toPx()),
                )

                // Active 5-second yellow countdown progress arc
                if (isActiveTurn && !player.isPacked) {
                    val glowColor = if (turnProgress < 0.35f) Color(0xFFFF3D00) else TpTimerYellow
                    drawArc(
                        color = glowColor.copy(alpha = 0.32f),
                        startAngle = -90f,
                        sweepAngle = 360f * turnProgress.coerceIn(0f, 1f),
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeW + 5.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = glowColor,
                        startAngle = -90f,
                        sweepAngle = 360f * turnProgress.coerceIn(0f, 1f),
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeW + 1.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }

            // Inner Avatar Portrait
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                player.avatarColor.copy(alpha = 0.95f),
                                player.avatarColor.copy(alpha = 0.65f),
                                Color(0xFF0F172A),
                            ),
                        ),
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = player.name.take(1).uppercase(),
                    color = Color.White,
                    fontSize = if (player.isUser) 22.sp else 18.sp,
                    fontWeight = FontWeight.Black,
                )
            }

            // Status Tag Chip pinned to bottom of avatar
            val chipText = when {
                player.isWinner -> "WIN!"
                player.isPacked -> "PACK"
                player.isSeen -> "SEEN"
                else -> "BLIND"
            }
            val chipBg = when {
                player.isWinner -> Color(0xFFF59E0B)
                player.isPacked -> Color(0xFFDC2626)
                player.isSeen -> Color(0xFF2563EB)
                else -> Color(0xFF059669)
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = chipBg,
                border = BorderStroke(0.8.dp, Color.White),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 2.dp),
            ) {
                Text(
                    text = chipText,
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 10.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                )
            }
        }

        // Small name + balance plate
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xDD0A120E),
            border = BorderStroke(0.8.dp, if (isActiveTurn) TpTimerYellow else TpGold.copy(alpha = 0.5f)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = player.name,
                    color = Color.White,
                    fontSize = if (player.isUser) 10.sp else 9.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "₹${player.balance}",
                    color = TpGold,
                    fontSize = if (player.isUser) 10.sp else 8.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                )
            }
        }

        if (player.lastAction.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xCC111827),
                border = BorderStroke(0.7.dp, TpGold.copy(alpha = 0.45f)),
            ) {
                Text(
                    text = player.lastAction,
                    color = Color(0xFFFDE68A),
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    maxLines = 1,
                )
            }
        }

        // For logged-in user, display big crisp 3-card fan WITH small SHOW button directly on top of the cards!
        if (player.isUser && player.cards.isNotEmpty()) {
            Box(
                modifier = Modifier.size(width = 118.dp, height = 74.dp),
                contentAlignment = Alignment.Center,
            ) {
                player.cards.forEachIndexed { idx, card ->
                    val offsetX = ((idx - 1) * 28).dp
                    val angle = (idx - 1) * 10f
                    TeenPattiCardView(
                        card = card,
                        faceUp = showCardsFaceUp,
                        width = cardW,
                        height = cardH,
                        modifier = Modifier
                            .offset(x = offsetX, y = if (idx == 1) (-4).dp else 2.dp)
                            .rotate(angle),
                    )
                }

                // Small SHOW button directly on top of the user's 3 taash cards
                if (showButtonOnCards && !player.isPacked) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-6).dp)
                            .shadow(6.dp, RoundedCornerShape(999.dp))
                            .testTag("teen_patti_show_cards_button")
                            .clickable(onClick = onShowCardsClick),
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFF59E0B),
                        border = BorderStroke(1.5.dp, Color.White),
                    ) {
                        Text(
                            text = if (player.isSeen) "SHOW" else "SHOW",
                            color = Color(0xFF1F1600),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Normalized anchor positions (0f..1f) inside the Teen Patti table stage:
 * Dealer Queen = (0.50, 0.14)
 * Center Pot   = (0.50, 0.44)
 * Seat 0 User  = (0.50, 0.80)
 * Seat 1 Left2 = (0.17, 0.62)  <-- immediate left of user (SIDESHOW target!)
 * Seat 2 Left1 = (0.17, 0.30)
 * Seat 3 Right1= (0.83, 0.30)
 * Seat 4 Right2= (0.83, 0.62)
 */
internal fun seatNormalizedOffset(seatIndex: Int): Offset = when (seatIndex) {
    0 -> Offset(0.50f, 0.78f)
    1 -> Offset(0.17f, 0.60f)
    2 -> Offset(0.17f, 0.31f)
    3 -> Offset(0.83f, 0.31f)
    4 -> Offset(0.83f, 0.60f)
    else -> Offset(0.50f, 0.13f) // Queen Dealer
}

/**
 * Persistent golden star coin pile sitting visibly on the emerald felt table right beneath the
 * POT AMOUNT badge so coins never disappear/hide on the board!
 */
@Composable
internal fun BoardCoinPileLayer(
    coins: List<BoardCoin>,
    modifier: Modifier = Modifier,
) {
    if (coins.isEmpty()) return
    val coinPainter = painterResource(R.drawable.ic_teen_patti_coin)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        val pileCenterX = w * 0.50f
        val pileCenterY = h * 0.495f
        val spreadX = (w * 0.14f).coerceAtMost(58f * (w / 360f))
        val spreadY = (h * 0.048f).coerceAtMost(28f * (h / 560f))
        val coinPx = (24.dp)

        coins.forEach { coin ->
            val targetX = pileCenterX + coin.offsetXFraction * spreadX
            val targetY = pileCenterY + coin.offsetYFraction * spreadY
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (targetX - 12.dp.toPx()).roundToInt(),
                            (targetY - 12.dp.toPx()).roundToInt(),
                        )
                    }
                    .size(coinPx)
                    .graphicsLayer {
                        rotationZ = coin.rotationDeg
                        shadowElevation = 4.dp.toPx()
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
    }
}

@Composable
internal fun FlyingCoinAnimationLayer(
    coins: List<FlyingCoinEvent>,
    modifier: Modifier = Modifier,
) {
    if (coins.isEmpty()) return
    val coinPainter = painterResource(R.drawable.ic_teen_patti_coin)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        coins.forEach { coin ->
            KeyCoinFlight(coin = coin, boardW = w, boardH = h, coinPainter = coinPainter)
        }
    }
}

@Composable
private fun KeyCoinFlight(
    coin: FlyingCoinEvent,
    boardW: Float,
    boardH: Float,
    coinPainter: androidx.compose.ui.graphics.painter.Painter,
) {
    val progress = remember(coin.id) { Animatable(0f) }
    LaunchedEffect(coin.id) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 680))
    }
    if (progress.value >= 1f) return

    val from = seatNormalizedOffset(coin.fromSeatIndex)
    val pileCenterX = boardW * 0.50f
    val pileCenterY = boardH * 0.495f
    val spreadX = (boardW * 0.14f).coerceAtMost(58f * (boardW / 360f))
    val spreadY = (boardH * 0.048f).coerceAtMost(28f * (boardH / 560f))

    val p = progress.value
    val ease = 1f - (1f - p) * (1f - p)
    val sx = from.x * boardW
    val sy = from.y * boardH
    val ex = pileCenterX + coin.targetOffsetX * spreadX
    val ey = pileCenterY + coin.targetOffsetY * spreadY
    val arcLift = sin(p * Math.PI).toFloat() * 48f
    val x = sx + (ex - sx) * ease
    val y = sy + (ey - sy) * ease - arcLift
    val scale = 1.18f - 0.18f * ease

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    (x - 14.dp.toPx()).roundToInt(),
                    (y - 14.dp.toPx()).roundToInt(),
                )
            }
            .size(28.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = p * 360f
                shadowElevation = 8.dp.toPx()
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

@Composable
internal fun DealingCardsAnimationOverlay(
    dealWaveProgress: Float, // 0f -> 1f
    activeSeats: List<Int>,
    modifier: Modifier = Modifier,
) {
    if (dealWaveProgress <= 0f || dealWaveProgress >= 1f) return
    val queen = Offset(0.50f, 0.13f)

    Canvas(modifier = modifier.fillMaxSize()) {
        activeSeats.forEachIndexed { idx, seat ->
            val target = seatNormalizedOffset(seat)
            val delayOffset = idx * 0.08f
            val localP = ((dealWaveProgress - delayOffset) / 0.65f).coerceIn(0f, 1f)
            if (localP > 0f && localP < 1f) {
                val x = (queen.x + (target.x - queen.x) * localP) * size.width
                val y = (queen.y + (target.y - queen.y) * localP) * size.height
                drawCircle(
                    color = TpGold.copy(alpha = 0.25f),
                    radius = 18.dp.toPx(),
                    center = Offset(x, y),
                )
                drawRect(
                    color = Color(0xFF881337),
                    topLeft = Offset(x - 10.dp.toPx(), y - 14.dp.toPx()),
                    size = Size(20.dp.toPx(), 28.dp.toPx()),
                )
                drawRect(
                    color = TpGold,
                    topLeft = Offset(x - 10.dp.toPx(), y - 14.dp.toPx()),
                    size = Size(20.dp.toPx(), 28.dp.toPx()),
                    style = Stroke(width = 1.6.dp.toPx()),
                )
            }
        }
    }
}

/**
 * Spectacular multi-color electric lightning bolt + pulsing neon rings (4 cycling colors)
 * arcing dynamically between ANY two competing players (User OR any of the 4 AI players).
 */
@Composable
internal fun SideshowLightningOverlay(
    isActive: Boolean,
    fromSeat: Int = 0,
    toSeat: Int = 1,
    modifier: Modifier = Modifier,
) {
    if (!isActive) return

    val infinite = rememberInfiniteTransition(label = "sideshow_lightning")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "lightning_phase",
    )
    val ringPulse by infinite.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "lightning_ring_pulse",
    )

    val neonColors = listOf(
        Color(0xFF00F5FF), // Electric Cyan
        Color(0xFFFF2EEA), // Neon Magenta
        Color(0xFFA855F7), // Royal Violet
        Color(0xFFFFD700), // Blinding Gold
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val fromNorm = seatNormalizedOffset(fromSeat)
        val toNorm = seatNormalizedOffset(toSeat)
        val userPt = Offset(fromNorm.x * size.width, fromNorm.y * size.height)
        val leftPt = Offset(toNorm.x * size.width, toNorm.y * size.height)

        // Pulsing multi-color energy rings around BOTH players
        listOf(userPt, leftPt).forEachIndexed { ptIdx, center ->
            neonColors.forEachIndexed { cIdx, color ->
                val radius = (30.dp.toPx() + cIdx * 7.dp.toPx()) * ringPulse
                val alpha = (0.75f - cIdx * 0.14f).coerceAtLeast(0.20f)
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 2.6.dp.toPx()),
                )
            }
            // Electric spark spokes radiating around each ring
            for (s in 0 until 8) {
                val a = (s * 45.0 + phase * 360.0 + ptIdx * 20.0) * Math.PI / 180.0
                val innerR = 26.dp.toPx()
                val outerR = (42.dp.toPx() + ((s + (phase * 10).toInt()) % 3) * 8.dp.toPx())
                drawLine(
                    color = neonColors[(s + (phase * 4).toInt()) % neonColors.size],
                    start = Offset(center.x + (cos(a) * innerR).toFloat(), center.y + (sin(a) * innerR).toFloat()),
                    end = Offset(center.x + (cos(a) * outerR).toFloat(), center.y + (sin(a) * outerR).toFloat()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        // Jagged crackling lightning bolt with 4 layered neon strokes arcing between User & Left Player
        val dx = leftPt.x - userPt.x
        val dy = leftPt.y - userPt.y
        val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
        val nx = -dy / len
        val ny = dx / len
        val segments = 10

        neonColors.forEachIndexed { layerIdx, color ->
            val boltPath = Path().apply {
                moveTo(userPt.x, userPt.y)
                for (i in 1 until segments) {
                    val f = i.toFloat() / segments.toFloat()
                    val jitterWave = sin((f * 14f + phase * 22f + layerIdx * 1.9f).toDouble()).toFloat()
                    val offsetMag = jitterWave * (16.dp.toPx() + layerIdx * 4.dp.toPx())
                    val px = userPt.x + dx * f + nx * offsetMag
                    val py = userPt.y + dy * f + ny * offsetMag
                    lineTo(px, py)
                }
                lineTo(leftPt.x, leftPt.y)
            }
            drawPath(
                path = boltPath,
                color = color.copy(alpha = 0.85f),
                style = Stroke(
                    width = (7.dp.toPx() - layerIdx * 1.2.dp.toPx()).coerceAtLeast(2.dp.toPx()),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        // Blinding white core bolt right through the middle
        val corePath = Path().apply {
            moveTo(userPt.x, userPt.y)
            for (i in 1 until segments) {
                val f = i.toFloat() / segments.toFloat()
                val jitterWave = sin((f * 16f + phase * 25f).toDouble()).toFloat()
                val offsetMag = jitterWave * 12.dp.toPx()
                lineTo(userPt.x + dx * f + nx * offsetMag, userPt.y + dy * f + ny * offsetMag)
            }
            lineTo(leftPt.x, leftPt.y)
        }
        drawPath(
            path = corePath,
            color = Color.White,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
