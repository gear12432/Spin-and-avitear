package com.example.ui.andarbahar

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.teenpatti.PlayingCard

private val AbGoldLight = Color(0xFFFFF2A6)
private val AbGold = Color(0xFFFFC93C)
private val AbGoldDeep = Color(0xFFB57600)
private val AbEmeraldDark = Color(0xFF063C1A)
private val AbEmeraldMid = Color(0xFF0B5C28)

/**
 * Center Queen / Joker Card Box inspired by the uploaded reference image:
 * ornate double-gold emerald frame holding the face-up royal Queen card.
 */
@Composable
internal fun QueenCenterCardBox(
    queenCard: PlayingCard,
    isDealing: Boolean,
    hasMatch: Boolean,
    modifier: Modifier = Modifier,
) {
    val pulseTransition = rememberInfiniteTransition(label = "queen_box_pulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (hasMatch) 420 else 950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "queen_glow_alpha",
    )

    val borderColor = if (hasMatch) Color(0xFFFFEA00) else AbGold.copy(alpha = glowAlpha)

    Box(
        modifier = modifier
            .shadow(
                elevation = if (isDealing || hasMatch) 14.dp else 8.dp,
                shape = RoundedCornerShape(12.dp),
                ambientColor = AbGold,
                spotColor = AbGold,
            )
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF042D14), AbEmeraldMid, AbEmeraldDark),
                ),
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(AbGoldLight, borderColor, AbGoldDeep, AbGoldLight)),
                shape = RoundedCornerShape(12.dp),
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Inner delicate filigree border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .border(
                    width = 0.9.dp,
                    color = AbGold.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(8.dp),
                )
                .padding(horizontal = 4.dp, vertical = 4.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top stars + QUEEN header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "★",
                        color = AbGoldLight,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        text = "QUEEN",
                        color = AbGoldLight,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.9.sp,
                        maxLines = 1,
                    )
                    Text(
                        text = "★",
                        color = AbGoldLight,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                    )
                }

                // Face-up Royal Queen Card
                RoyalQueenCardFace(
                    card = queenCard,
                    highlighted = hasMatch,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 3.dp)
                        .fillMaxWidth(0.84f),
                )

                // Bottom caption matching reference image style
                Text(
                    text = if (isDealing) "DEALING..." else if (hasMatch) "MATCHED!" else "QUEEN DECIDES",
                    color = if (hasMatch) Color(0xFFFFEA00) else AbGoldLight.copy(alpha = 0.92f),
                    fontSize = 7.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun RoyalQueenCardFace(
    card: PlayingCard,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val suitColor = if (card.suit.isRed) Color(0xFFC81E1E) else Color(0xFF111827)

    Surface(
        modifier = modifier.shadow(6.dp, RoundedCornerShape(7.dp)),
        shape = RoundedCornerShape(7.dp),
        color = Color(0xFFFFFBF0),
        border = BorderStroke(
            width = if (highlighted) 2.2.dp else 1.4.dp,
            brush = Brush.linearGradient(
                if (highlighted) listOf(Color(0xFFFFEA00), AbGold, Color(0xFFFFEA00))
                else listOf(AbGoldLight, AbGold, AbGoldDeep),
            ),
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle ornate inner gold frame
            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                drawRoundRect(
                    color = AbGoldDeep.copy(alpha = 0.45f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx()),
                )

                // Royal crown illustration centered in the card face
                val cx = size.width / 2f
                val cy = size.height * 0.48f
                val crownW = size.width * 0.54f
                val crownH = size.height * 0.28f
                val left = cx - crownW / 2f
                val right = cx + crownW / 2f
                val bottom = cy + crownH * 0.46f
                val top = cy - crownH * 0.52f

                val crown = Path().apply {
                    moveTo(left, bottom)
                    lineTo(left - crownW * 0.06f, top + crownH * 0.34f)
                    lineTo(left + crownW * 0.26f, cy + crownH * 0.02f)
                    lineTo(cx, top)
                    lineTo(right - crownW * 0.26f, cy + crownH * 0.02f)
                    lineTo(right + crownW * 0.06f, top + crownH * 0.34f)
                    lineTo(right, bottom)
                    close()
                }
                drawPath(
                    crown,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFEA70), Color(0xFFF5A623), Color(0xFFB76E00)),
                        startY = top,
                        endY = bottom,
                    ),
                )
                drawPath(crown, color = Color(0xFF7A4100), style = Stroke(width = 1.dp.toPx()))
                // Center jewel inside crown
                drawCircle(
                    color = suitColor,
                    radius = (crownW * 0.11f).coerceAtLeast(2.5f),
                    center = Offset(cx, bottom - crownH * 0.24f),
                )
                // Tips
                drawCircle(Color(0xFFFFF59D), radius = 2.dp.toPx(), center = Offset(cx, top))
                drawCircle(Color(0xFFFFF59D), radius = 1.6.dp.toPx(), center = Offset(left - crownW * 0.05f, top + crownH * 0.34f))
                drawCircle(Color(0xFFFFF59D), radius = 1.6.dp.toPx(), center = Offset(right + crownW * 0.05f, top + crownH * 0.34f))
                // Base band
                drawRoundRect(
                    color = Color(0xFF7A4100),
                    topLeft = Offset(left, bottom - crownH * 0.12f),
                    size = Size(crownW, crownH * 0.13f),
                    cornerRadius = CornerRadius(2f, 2f),
                )
            }

            // Top-left Q & suit
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 5.dp, top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Q",
                    color = suitColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 12.sp,
                )
                Text(
                    text = card.suit.symbol,
                    color = suitColor,
                    fontSize = 10.sp,
                    lineHeight = 10.sp,
                )
            }

            // Bottom center royal suit emblem
            Text(
                text = card.suit.symbol,
                color = suitColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp),
            )

            // Bottom-right inverted Q
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 5.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = card.suit.symbol,
                    color = suitColor,
                    fontSize = 9.sp,
                    lineHeight = 9.sp,
                )
                Text(
                    text = "Q",
                    color = suitColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 11.sp,
                )
            }
        }
    }
}

/**
 * Crisp playing card for dealt cards & flying card animation.
 */
@Composable
internal fun AndarBaharCardView(
    card: PlayingCard,
    faceUp: Boolean,
    width: Dp,
    height: Dp,
    isMatchedCard: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .size(width = width, height = height)
            .shadow(
                elevation = if (isMatchedCard) 12.dp else 5.dp,
                shape = RoundedCornerShape(6.dp),
                ambientColor = if (isMatchedCard) Color(0xFFFFEA00) else Color.Black,
                spotColor = if (isMatchedCard) Color(0xFFFFEA00) else Color.Black,
            ),
        shape = RoundedCornerShape(6.dp),
        color = if (faceUp) Color(0xFFFFFBF2) else Color(0xFF881337),
        border = BorderStroke(
            width = if (isMatchedCard) 2.2.dp else 1.2.dp,
            color = when {
                isMatchedCard -> Color(0xFFFFEA00)
                faceUp -> Color(0xFFD6D3D1)
                else -> AbGold
            },
        ),
    ) {
        if (faceUp) {
            val ink = if (card.suit.isRed) Color(0xFFDC2626) else Color(0xFF111827)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isMatchedCard) Color(0xFFFFFBEB) else Color(0xFFFFFBF2),
                    )
                    .padding(horizontal = 3.dp, vertical = 2.dp),
            ) {
                Column(
                    modifier = Modifier.align(Alignment.TopStart),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = card.rankLabel,
                        color = ink,
                        fontSize = if (width >= 40.dp) 12.sp else 10.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = if (width >= 40.dp) 12.sp else 10.sp,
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
                    fontSize = if (width >= 40.dp) 21.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center),
                )
                if (isMatchedCard) {
                    Text(
                        text = "MATCH",
                        color = Color(0xFFB45309),
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 1.dp),
                    )
                }
            }
        } else {
            // Royal card back
            Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF9F1239), Color(0xFF4C1D95), Color(0xFF881337)),
                    ),
                )
                drawRect(color = AbGold.copy(alpha = 0.85f), style = Stroke(width = 1.4f))
                val cx = size.width / 2f
                val cy = size.height / 2f
                val diamond = Path().apply {
                    moveTo(cx, size.height * 0.2f)
                    lineTo(size.width * 0.8f, cy)
                    lineTo(cx, size.height * 0.8f)
                    lineTo(size.width * 0.2f, cy)
                    close()
                }
                drawPath(diamond, color = AbGold.copy(alpha = 0.42f))
                drawPath(diamond, color = AbGold, style = Stroke(width = 1.1f))
                drawCircle(color = AbGoldLight, radius = 2.6f, center = Offset(cx, cy))
            }
        }
    }
}

/**
 * Glowing royal gold selection ring positioned directly over the active poker chip on the artwork.
 */
@Composable
internal fun ChipSelectionRing(
    modifier: Modifier = Modifier,
) {
    val pulse = rememberInfiniteTransition(label = "chip_select_ring")
    val alpha by pulse.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "chip_ring_alpha",
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.46f
            // Soft outer halo
            drawCircle(
                color = Color(0xFFFFEA00).copy(alpha = 0.26f * alpha),
                radius = radius + 4.dp.toPx(),
                style = Stroke(width = 6.dp.toPx()),
            )
            // Crisp double gold border
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(Color(0xFFFFF59D), Color(0xFFFFC107), Color(0xFFFFEA00), Color(0xFFFF9800), Color(0xFFFFF59D)),
                ),
                radius = radius,
                style = Stroke(width = 3.2.dp.toPx()),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.85f * alpha),
                radius = radius - 2.dp.toPx(),
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

/**
 * Compact golden chip badge showing total bet placed on ANDAR, BAHAR, or a Side Bet.
 */
@Composable
internal fun PlacedBetPill(
    amount: Long,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(999.dp))
            .clip(RoundedCornerShape(999.dp))
            .background(containerColor)
            .border(1.4.dp, AbGoldLight, RoundedCornerShape(999.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(AbGoldLight),
        )
        Text(
            text = AndarBaharRules.formatChipBadge(amount),
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
        )
    }
}
