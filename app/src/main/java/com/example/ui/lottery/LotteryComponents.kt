package com.example.ui.lottery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.FsGameHistory
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val LotGoldHighlight = Color(0xFFFFFBCC)
private val LotGoldLight = Color(0xFFFFEB5C)
private val LotGold = Color(0xFFFFB800)
private val LotGoldDeep = Color(0xFFB45309)
private val LotGoldDark = Color(0xFF78350F)

private val LotRoyalBlueTop = Color(0xFF1458E8)
private val LotRoyalBlueMid = Color(0xFF0734A6)
private val LotRoyalBlueBot = Color(0xFF021C69)

private val LotCrimsonTop = Color(0xFFFF2F2F)
private val LotCrimsonBot = Color(0xFFB80000)

private val LotGreenRim = Color(0xFFB8FF85)
private val LotGreenTop = Color(0xFF5BF531)
private val LotGreenMid = Color(0xFF1FB922)
private val LotGreenBot = Color(0xFF0B7D14)
private val LotGreenEdge = Color(0xFF064C0D)

/**
 * Festive glossy Family Lottery Hero Banner using OutfitFontFamily, 3D crown,
 * red/gold marquee crest, 1-3-5 glossy glass balls, and Big Rewards ribbon.
 */
@Composable
internal fun FamilyLotteryHeroBanner(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left: 3D Crown + Glossy "Family Lottery" emblem + 1 3 5 glossy glass balls
            Column(
                modifier = Modifier.weight(1.38f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                RoyalCrown3DGraphic(modifier = Modifier.size(width = 66.dp, height = 34.dp))

                Box(
                    modifier = Modifier
                        .offset(y = (-6).dp)
                        .shadow(12.dp, RoundedCornerShape(18.dp), ambientColor = Color(0xFFFFB800), spotColor = Color(0xFFFFB800))
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFFF3A3A), Color(0xFFC81010), Color(0xFF7B0505)),
                            ),
                        )
                        .border(
                            width = 2.8.dp,
                            brush = Brush.verticalGradient(listOf(LotGoldHighlight, LotGold, LotGoldDeep, LotGoldLight)),
                            shape = RoundedCornerShape(18.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    // Subtle glossy sheen across top of crest
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.White.copy(alpha = 0.25f),
                                    0.42f to Color.White.copy(alpha = 0.04f),
                                    1f to Color.Transparent,
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        OutlinedDisplayText(
                            text = "Family",
                            fontSize = 27.sp,
                            fillBrush = Brush.verticalGradient(listOf(Color(0xFFFFFFB8), Color(0xFFFFD426), Color(0xFFF59E0B))),
                            strokeColor = Color(0xFF5A0A00),
                            strokeWidth = 6f,
                        )
                        Box(modifier = Modifier.offset(y = (-4).dp)) {
                            OutlinedDisplayText(
                                text = "Lottery",
                                fontSize = 26.sp,
                                fillBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFDBEAFE), Color(0xFF60A5FA))),
                                strokeColor = Color(0xFF0A2E8A),
                                strokeWidth = 6.5f,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .offset(y = (-3).dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF991B1B), Color(0xFFDC2626), Color(0xFF991B1B))))
                                .border(1.dp, LotGoldLight.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 10.dp, vertical = 1.5.dp),
                        ) {
                            Text(
                                text = "Play • Win • Together",
                                fontFamily = OutfitFontFamily,
                                color = Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }

                // 3 High-Gloss 3D Lottery Balls: 1 (red), 3 (blue), 5 (green)
                Row(
                    modifier = Modifier.offset(y = (-11).dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlossyLotteryBall3D("1", Color(0xFFFF6B6B), Color(0xFFE11D1D), Color(0xFF7F0000))
                    GlossyLotteryBall3D("3", Color(0xFF70B8FF), Color(0xFF1D62F0), Color(0xFF0B2778))
                    GlossyLotteryBall3D("5", Color(0xFF6EFF7A), Color(0xFF16A324), Color(0xFF064E0D))
                }
            }

            // Right: Sparkling "Big Rewards!" tilted glossy badge
            Column(
                modifier = Modifier
                    .weight(0.92f)
                    .padding(end = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Star5PointGraphic(
                        color = LotGoldHighlight,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-10).dp, y = (-6).dp)
                            .size(18.dp),
                    )
                    Star5PointGraphic(
                        color = LotGoldLight,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 8.dp, y = 6.dp)
                            .size(15.dp),
                    )
                    Box(
                        modifier = Modifier
                            .rotate(-6f)
                            .shadow(12.dp, RoundedCornerShape(15.dp))
                            .clip(RoundedCornerShape(15.dp))
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFFFFB300), Color(0xFFDC2626), Color(0xFF8C0909))),
                            )
                            .border(2.2.dp, Brush.verticalGradient(listOf(LotGoldHighlight, LotGold)), RoundedCornerShape(15.dp))
                            .padding(horizontal = 13.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            RoyalCrown3DGraphic(modifier = Modifier.size(width = 30.dp, height = 16.dp))
                            OutlinedDisplayText(
                                text = "Big",
                                fontSize = 19.sp,
                                fillBrush = Brush.verticalGradient(listOf(Color(0xFFFFFFB8), Color(0xFFFFC107))),
                                strokeColor = Color(0xFF5A0A00),
                                strokeWidth = 4f,
                            )
                            OutlinedDisplayText(
                                text = "Rewards!",
                                fontSize = 15.5.sp,
                                fillBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFF59D))),
                                strokeColor = Color(0xFF5A0A00),
                                strokeWidth = 3.5f,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OutlinedDisplayText(
    text: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fillBrush: Brush,
    strokeColor: Color,
    strokeWidth: Float,
) {
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = OutfitFontFamily,
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                color = strokeColor,
                drawStyle = Stroke(width = strokeWidth, join = StrokeJoin.Round),
                shadow = Shadow(Color.Black.copy(alpha = 0.55f), Offset(0f, 3f), 5f),
            ),
            lineHeight = fontSize,
            maxLines = 1,
        )
        Text(
            text = text,
            style = TextStyle(
                fontFamily = OutfitFontFamily,
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                brush = fillBrush,
            ),
            lineHeight = fontSize,
            maxLines = 1,
        )
    }
}

@Composable
private fun GlossyLotteryBall3D(
    number: String,
    lightColor: Color,
    midColor: Color,
    darkColor: Color,
) {
    Box(
        modifier = Modifier
            .size(37.dp)
            .shadow(8.dp, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            // 3D sphere shading
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lightColor, midColor, darkColor),
                    center = Offset(size.width * 0.36f, size.height * 0.28f),
                    radius = r * 1.18f,
                ),
                radius = r,
                center = center,
            )
            // Subtle white rim ring
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = r - 1.dp.toPx(),
                center = center,
                style = Stroke(width = 1.2.dp.toPx()),
            )
            // Inner ivory number circle
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, Color(0xFFF1F5F9), Color(0xFFCBD5E1)),
                    center = Offset(size.width * 0.45f, size.height * 0.40f),
                    radius = r * 0.65f,
                ),
                radius = r * 0.56f,
                center = center,
            )
            // Top glass specular oval highlight
            drawOval(
                color = Color.White.copy(alpha = 0.55f),
                topLeft = Offset(size.width * 0.24f, size.height * 0.08f),
                size = Size(size.width * 0.46f, size.height * 0.22f),
            )
        }
        Text(
            text = number,
            fontFamily = OutfitFontFamily,
            color = midColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

/**
 * High-quality 3D golden crown with shaded prongs, pearl tips, and ruby/emerald/sapphire jewels.
 */
@Composable
internal fun RoyalCrown3DGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Crown body silhouette
        val crown = Path().apply {
            moveTo(w * 0.13f, h * 0.88f)
            lineTo(w * 0.05f, h * 0.30f)
            lineTo(w * 0.31f, h * 0.55f)
            lineTo(w * 0.50f, h * 0.13f)
            lineTo(w * 0.69f, h * 0.55f)
            lineTo(w * 0.95f, h * 0.30f)
            lineTo(w * 0.87f, h * 0.88f)
            close()
        }
        drawPath(
            crown,
            brush = Brush.verticalGradient(
                listOf(LotGoldHighlight, LotGoldLight, LotGold, LotGoldDeep),
            ),
        )
        // Left bevel highlight facet
        val leftFacet = Path().apply {
            moveTo(w * 0.16f, h * 0.84f)
            lineTo(w * 0.10f, h * 0.38f)
            lineTo(w * 0.32f, h * 0.59f)
            lineTo(w * 0.49f, h * 0.20f)
            lineTo(w * 0.49f, h * 0.84f)
            close()
        }
        drawPath(leftFacet, color = Color.White.copy(alpha = 0.22f))
        drawPath(crown, color = LotGoldDark, style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round))

        // Base royal band
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(LotGoldDeep, LotGoldLight, LotGold, LotGoldDeep)),
            topLeft = Offset(w * 0.12f, h * 0.72f),
            size = Size(w * 0.76f, h * 0.20f),
            cornerRadius = CornerRadius(h * 0.08f, h * 0.08f),
        )
        drawRoundRect(
            color = LotGoldDark,
            topLeft = Offset(w * 0.12f, h * 0.72f),
            size = Size(w * 0.76f, h * 0.20f),
            cornerRadius = CornerRadius(h * 0.08f, h * 0.08f),
            style = Stroke(width = 0.9.dp.toPx()),
        )

        // Pearl / gold ball tips
        val tipR = (w * 0.068f).coerceAtLeast(1.8f)
        listOf(Offset(w * 0.06f, h * 0.27f), Offset(w * 0.50f, h * 0.12f), Offset(w * 0.94f, h * 0.27f)).forEach { pt ->
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, LotGoldLight, LotGoldDeep), center = pt - Offset(tipR * 0.3f, tipR * 0.3f), radius = tipR * 1.4f),
                radius = tipR,
                center = pt,
            )
            drawCircle(color = LotGoldDark, radius = tipR, center = pt, style = Stroke(width = 0.8.dp.toPx()))
        }

        // Center red diamond jewel + side gems
        val rubyR = (w * 0.072f).coerceAtLeast(2f)
        drawCircle(color = Color(0xFFDC2626), radius = rubyR, center = Offset(w * 0.50f, h * 0.60f))
        drawCircle(color = Color(0xFFFFB4B4), radius = rubyR * 0.35f, center = Offset(w * 0.48f, h * 0.57f))
        drawCircle(color = Color(0xFF22C55E), radius = rubyR * 0.58f, center = Offset(w * 0.28f, h * 0.82f))
        drawCircle(color = Color(0xFF3B82F6), radius = rubyR * 0.58f, center = Offset(w * 0.72f, h * 0.82f))
        drawCircle(color = Color(0xFFEF4444), radius = rubyR * 0.58f, center = Offset(w * 0.50f, h * 0.82f))
    }
}

/**
 * Exact glossy slot tabs bar: Morning (active gold pill) | Night | Evening | More (violet glossy pill)
 */
@Composable
internal fun LotterySlotTabsBar(
    selectedSlot: LotteryDrawSlot,
    onSelectSlot: (LotteryDrawSlot) -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Glossy deep navy capsule holding Morning | Night | Evening
        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .shadow(8.dp, RoundedCornerShape(999.dp))
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF0A44B8), Color(0xFF04226E), Color(0xFF021647))))
                .border(1.8.dp, Color(0xFF60A5FA), RoundedCornerShape(999.dp))
                .padding(3.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LotteryDrawSlot.entries.forEach { slot ->
                    val active = slot == selectedSlot
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (active) Brush.verticalGradient(
                                    listOf(Color(0xFFFFF8A3), Color(0xFFFFD600), Color(0xFFF59E0B)),
                                ) else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)),
                            )
                            .border(
                                width = if (active) 1.5.dp else 0.dp,
                                color = if (active) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(999.dp),
                            )
                            .clickable { onSelectSlot(slot) }
                            .testTag("lottery_tab_${slot.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (active) {
                            // Top glossy glass highlight on active gold tab
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(0.45f)
                                    .align(Alignment.TopCenter)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.35f)),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        ) {
                            when (slot) {
                                LotteryDrawSlot.MORNING -> Sun3DTabIcon(isActive = active, modifier = Modifier.size(20.dp))
                                LotteryDrawSlot.NIGHT -> Moon3DTabIcon(modifier = Modifier.size(18.dp))
                                LotteryDrawSlot.EVENING -> EveningSun3DTabIcon(modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = slot.label,
                                fontFamily = OutfitFontFamily,
                                color = if (active) Color(0xFF241100) else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Glossy Purple "More" pill button matching reference screenshot
        Box(
            modifier = Modifier
                .height(48.dp)
                .shadow(8.dp, RoundedCornerShape(999.dp))
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFC084FC), Color(0xFF9333EA), Color(0xFF5B21B6))))
                .border(1.6.dp, Color(0xFFE9D5FF), RoundedCornerShape(999.dp))
                .clickable(onClick = onMoreClick)
                .testTag("lottery_more_button"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.White.copy(alpha = 0.32f),
                            0.45f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.16f),
                        ),
                    ),
            )
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.FormatListBulleted,
                    contentDescription = "More & History",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "More",
                    fontFamily = OutfitFontFamily,
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Black,
                )
            }
        }
    }
}

@Composable
private fun Sun3DTabIcon(isActive: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.25f
        val rayColor = if (isActive) Color(0xFFEA580C) else Color(0xFFFFD600)
        for (i in 0 until 8) {
            val angle = (i * 45.0) * PI / 180.0
            val p1 = Offset(c.x + cos(angle).toFloat() * r * 1.25f, c.y + sin(angle).toFloat() * r * 1.25f)
            val p2 = Offset(c.x + cos(angle).toFloat() * r * 1.85f, c.y + sin(angle).toFloat() * r * 1.85f)
            drawLine(rayColor, p1, p2, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF59D), Color(0xFFFF9800), Color(0xFFEA580C)),
                center = c - Offset(r * 0.25f, r * 0.25f),
                radius = r * 1.4f,
            ),
            radius = r,
            center = c,
        )
    }
}

@Composable
private fun Moon3DTabIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val moon = Path().apply {
            moveTo(w * 0.62f, h * 0.12f)
            cubicTo(w * 0.20f, h * 0.16f, w * 0.14f, h * 0.78f, w * 0.60f, h * 0.88f)
            cubicTo(w * 0.74f, h * 0.90f, w * 0.84f, h * 0.82f, w * 0.86f, h * 0.76f)
            cubicTo(w * 0.48f, h * 0.82f, w * 0.36f, h * 0.36f, w * 0.66f, h * 0.14f)
            close()
        }
        drawPath(
            moon,
            brush = Brush.linearGradient(listOf(Color(0xFFFFF8A3), Color(0xFFFFC107), Color(0xFFF59E0B))),
        )
    }
}

@Composable
private fun EveningSun3DTabIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.24f
        for (i in 0 until 8) {
            val angle = (i * 45.0) * PI / 180.0
            val p1 = Offset(c.x + cos(angle).toFloat() * r * 1.25f, c.y + sin(angle).toFloat() * r * 1.25f)
            val p2 = Offset(c.x + cos(angle).toFloat() * r * 1.90f, c.y + sin(angle).toFloat() * r * 1.90f)
            drawLine(Color(0xFFFBBF24), p1, p2, strokeWidth = 1.9.dp.toPx(), cap = StrokeCap.Round)
        }
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFF59D), Color(0xFFFBBF24), Color(0xFFEA580C)),
                center = c - Offset(r * 0.25f, r * 0.25f),
                radius = r * 1.35f,
            ),
            radius = r,
            center = c,
        )
        drawCircle(color = Color(0xFFB45309), radius = r, center = c, style = Stroke(width = 0.8.dp.toPx()))
    }
}

/**
 * Exact glossy double-gold-bordered white Lottery Ticket Card matching the reference image!
 * - Royal blue top bar with 3D crown, outlined gold "Spin 567", and crimson countdown pill
 * - Warm ivory-to-cream body with 3D Golden Trophy + Laurel Wreath, bold red ₹Prize, dashed divider, bold Ticket No/Date
 * - 3D glossy emerald green "Play for ₹..." pill button with top specular sheen & bottom bevel
 */
@Composable
internal fun LotteryTicketCard(
    ticket: LotteryTicketOffer,
    remainingSeconds: Long,
    isBooked: Boolean,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Double-beveled metallic gold frame matching reference screenshot
    Box(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(15.dp), ambientColor = Color(0xFF001A5C), spotColor = Color(0xFF001A5C))
            .clip(RoundedCornerShape(15.dp))
            .background(
                Brush.verticalGradient(
                    listOf(LotGoldHighlight, LotGold, Color(0xFFD97706), LotGoldLight, LotGoldDeep),
                ),
            )
            .padding(2.6.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.5.dp),
            color = Color.Transparent,
            border = BorderStroke(0.9.dp, Color(0xFF78350F).copy(alpha = 0.45f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.White,
                            0.65f to Color(0xFFFFFDF0),
                            1f to Color(0xFFFFF3C2),
                        ),
                    ),
            ) {
                // Top Royal Sapphire Header: 3D Crown + Outlined Gold "Spin 567" | Glossy Red Timer Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(LotRoyalBlueTop, LotRoyalBlueMid, LotRoyalBlueBot)),
                        ),
                ) {
                    // Subtle glossy sheen across top half of blue header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent)),
                            ),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 5.dp, vertical = 4.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            RoyalCrown3DGraphic(modifier = Modifier.size(width = 20.dp, height = 14.dp))
                            Text(
                                text = ticket.brandTitle,
                                style = TextStyle(
                                    fontFamily = OutfitFontFamily,
                                    brush = Brush.verticalGradient(listOf(LotGoldHighlight, LotGoldLight, LotGold)),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Black,
                                    shadow = Shadow(Color(0xFF020C30), Offset(0f, 1.5f), 2.5f),
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        // Glossy crimson-red countdown pill
                        Row(
                            modifier = Modifier
                                .shadow(3.dp, RoundedCornerShape(999.dp))
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.verticalGradient(listOf(LotCrimsonTop, LotCrimsonBot)))
                                .border(0.9.dp, Color(0xFFFFB4B4), RoundedCornerShape(999.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(10.dp),
                            )
                            Text(
                                text = LotteryCatalog.formatCountdown(remainingSeconds),
                                fontFamily = OutfitFontFamily,
                                color = Color.White,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Thin gleaming gold accent rule under blue header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.2.dp)
                        .background(Brush.horizontalGradient(listOf(LotGoldDeep, LotGoldLight, LotGoldDeep))),
                )

                // Middle Body: 3D Trophy Cup w/ Laurel Wreath | 1st Prize ₹10,000 | dashed line | Ticket No & Date
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 5.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GoldenTrophy3DGraphic(modifier = Modifier.size(width = 34.dp, height = 38.dp))

                    Column(
                        modifier = Modifier
                            .weight(1.15f)
                            .padding(horizontal = 1.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "1st Prize",
                            fontFamily = OutfitFontFamily,
                            color = Color(0xFF0C2366),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            lineHeight = 10.sp,
                        )
                        Text(
                            text = "₹%,d".format(ticket.prizeAmount),
                            style = TextStyle(
                                fontFamily = OutfitFontFamily,
                                brush = Brush.verticalGradient(listOf(Color(0xFFEF1D1D), Color(0xFF9F0000))),
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Black,
                                shadow = Shadow(Color(0x337F0000), Offset(0f, 1f), 1.5f),
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 16.sp,
                        )
                    }

                    // Crisp dashed ticket perforation divider
                    Canvas(
                        modifier = Modifier
                            .width(1.2.dp)
                            .height(36.dp),
                    ) {
                        drawLine(
                            color = Color(0xFFBCA980),
                            start = Offset(0f, 0f),
                            end = Offset(0f, size.height),
                            strokeWidth = 1.1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f)),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Ticket No.",
                            fontFamily = OutfitFontFamily,
                            color = Color(0xFF0F172A),
                            fontSize = 7.2.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            lineHeight = 8.sp,
                        )
                        Text(
                            text = ticket.ticketNumber,
                            fontFamily = OutfitFontFamily,
                            color = Color(0xFF000000),
                            fontSize = 7.2.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 9.sp,
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = "Date",
                            fontFamily = OutfitFontFamily,
                            color = Color(0xFF334155),
                            fontSize = 6.8.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            lineHeight = 8.sp,
                        )
                        Text(
                            text = ticket.drawDateLabel,
                            fontFamily = OutfitFontFamily,
                            color = Color(0xFF0F172A),
                            fontSize = 7.2.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            lineHeight = 8.5.sp,
                        )
                    }
                }

                // Bottom 3D Glossy Emerald-Green "Play for ₹..." Pill Button (Blue when booked)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 6.dp, bottom = 6.dp)
                        .height(35.dp)
                        .shadow(4.dp, RoundedCornerShape(999.dp))
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isBooked) Color(0xFF0F2C6E) else LotGreenEdge)
                        .padding(bottom = 2.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.verticalGradient(
                                if (isBooked) listOf(Color(0xFF60A5FA), Color(0xFF2563EB), Color(0xFF1D4ED8))
                                else listOf(LotGreenTop, LotGreenMid, LotGreenBot),
                            ),
                        )
                        .border(
                            width = 1.2.dp,
                            color = if (isBooked) Color(0xFFDBEAFE) else LotGreenRim,
                            shape = RoundedCornerShape(999.dp),
                        )
                        .clickable(onClick = onPlayClick)
                        .testTag("lottery_play_${ticket.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    // Glossy curved white glass highlight across upper half
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.46f)
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 8.dp, vertical = 1.5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.28f)),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(horizontal = 6.dp),
                    ) {
                        if (isBooked) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        } else {
                            RoundedPlayTriangleGraphic(modifier = Modifier.size(11.dp))
                        }
                        Text(
                            text = if (isBooked) "Booked • Buy Again" else "Play for ₹%,d".format(ticket.entryPrice),
                            style = TextStyle(
                                fontFamily = OutfitFontFamily,
                                color = Color.White,
                                fontSize = 11.2.sp,
                                fontWeight = FontWeight.Black,
                                shadow = Shadow(Color.Black.copy(alpha = 0.45f), Offset(0f, 1.5f), 2f),
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundedPlayTriangleGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.14f, h * 0.10f)
            lineTo(w * 0.92f, h * 0.50f)
            lineTo(w * 0.14f, h * 0.90f)
            close()
        }
        drawPath(path, Color.White)
        drawPath(path, Color.White, style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round))
    }
}

/**
 * High-quality 3D Metallic Golden Trophy Cup flanked by golden laurel leaves & specular sheen.
 */
@Composable
private fun GoldenTrophy3DGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Left & right golden laurel wreath leaves
        val leafColor = Color(0xFFF59E0B)
        listOf(
            Triple(w * 0.11f, h * 0.68f, -38f),
            Triple(w * 0.08f, h * 0.52f, -18f),
            Triple(w * 0.12f, h * 0.36f, 12f),
            Triple(w * 0.89f, h * 0.68f, 38f),
            Triple(w * 0.92f, h * 0.52f, 18f),
            Triple(w * 0.88f, h * 0.36f, -12f),
        ).forEach { (lx, ly, rot) ->
            rotate(degrees = rot, pivot = Offset(lx, ly)) {
                drawOval(
                    color = leafColor,
                    topLeft = Offset(lx - w * 0.045f, ly - h * 0.085f),
                    size = Size(w * 0.09f, h * 0.17f),
                )
            }
        }

        // Sculpted twin trophy handles
        drawCircle(
            color = LotGold,
            radius = w * 0.14f,
            center = Offset(w * 0.24f, h * 0.31f),
            style = Stroke(width = 2.6.dp.toPx()),
        )
        drawCircle(
            color = LotGoldDeep,
            radius = w * 0.14f,
            center = Offset(w * 0.24f, h * 0.31f),
            style = Stroke(width = 0.8.dp.toPx()),
        )
        drawCircle(
            color = LotGold,
            radius = w * 0.14f,
            center = Offset(w * 0.76f, h * 0.31f),
            style = Stroke(width = 2.6.dp.toPx()),
        )
        drawCircle(
            color = LotGoldDeep,
            radius = w * 0.14f,
            center = Offset(w * 0.76f, h * 0.31f),
            style = Stroke(width = 0.8.dp.toPx()),
        )

        // Trophy metallic bowl
        val bowl = Path().apply {
            moveTo(w * 0.23f, h * 0.10f)
            lineTo(w * 0.77f, h * 0.10f)
            cubicTo(w * 0.76f, h * 0.48f, w * 0.65f, h * 0.62f, w * 0.50f, h * 0.62f)
            cubicTo(w * 0.35f, h * 0.62f, w * 0.24f, h * 0.48f, w * 0.23f, h * 0.10f)
            close()
        }
        drawPath(
            bowl,
            brush = Brush.horizontalGradient(
                listOf(LotGoldDeep, LotGoldHighlight, LotGoldLight, LotGold, LotGoldDark),
                startX = w * 0.23f,
                endX = w * 0.77f,
            ),
        )
        drawPath(bowl, color = LotGoldDark, style = Stroke(width = 0.9.dp.toPx(), join = StrokeJoin.Round))

        // White vertical curved sheen on left of bowl
        drawLine(
            color = Color.White.copy(alpha = 0.75f),
            start = Offset(w * 0.35f, h * 0.18f),
            end = Offset(w * 0.38f, h * 0.48f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Rim lip ellipse
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(LotGoldDeep, LotGoldHighlight, LotGold)),
            topLeft = Offset(w * 0.20f, h * 0.08f),
            size = Size(w * 0.60f, h * 0.07f),
            cornerRadius = CornerRadius(4f, 4f),
        )

        // Stem & knurled collar
        drawRect(
            brush = Brush.horizontalGradient(listOf(LotGoldDeep, LotGoldHighlight, LotGold, LotGoldDark)),
            topLeft = Offset(w * 0.43f, h * 0.61f),
            size = Size(w * 0.14f, h * 0.17f),
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(LotGoldDeep, LotGoldLight, LotGoldDeep)),
            topLeft = Offset(w * 0.36f, h * 0.66f),
            size = Size(w * 0.28f, h * 0.06f),
            cornerRadius = CornerRadius(4f, 4f),
        )

        // Dark mahogany pedestal base with gold nameplate
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF92400E), Color(0xFF451A03))),
            topLeft = Offset(w * 0.26f, h * 0.77f),
            size = Size(w * 0.48f, h * 0.18f),
            cornerRadius = CornerRadius(3.5f, 3.5f),
        )
        drawRoundRect(
            color = LotGold,
            topLeft = Offset(w * 0.37f, h * 0.82f),
            size = Size(w * 0.26f, h * 0.07f),
            cornerRadius = CornerRadius(2f, 2f),
        )

        // Tiny bright sparkle dot on upper rim
        drawCircle(Color.White, radius = 1.6.dp.toPx(), center = Offset(w * 0.66f, h * 0.16f))
    }
}

/**
 * Glowing curved marquee "Next Draw" banner with full-perimeter golden bulbs,
 * 3D golden/red megaphone icon, and floating corner stars matching the reference screenshot!
 */
@Composable
internal fun LotteryNextDrawMarquee(
    slot: LotteryDrawSlot,
    dateText: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Flanking floating golden stars
        Star5PointGraphic(
            color = LotGoldLight,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 2.dp, y = (-6).dp)
                .size(20.dp),
        )
        Star5PointGraphic(
            color = LotGoldLight,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-2).dp, y = (-6).dp)
                .size(20.dp),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .shadow(14.dp, RoundedCornerShape(30.dp), ambientColor = Color(0xFFFF6B00), spotColor = Color(0xFFFFB800))
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFFFF6B00), LotGoldLight, Color(0xFFFF4500), LotGold, Color(0xFFFF6B00))),
                )
                .padding(3.8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF7E1D9E), Color(0xFF420A6B), Color(0xFF2B0547))),
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                // Full glowing marquee bulb border
                Canvas(modifier = Modifier.matchParentSize()) {
                    val topCount = 13
                    for (i in 0..topCount) {
                        val x = size.width * (0.08f + 0.84f * i / topCount)
                        val r = if (i % 2 == 0) 2.2.dp.toPx() else 1.8.dp.toPx()
                        drawCircle(Color(0xFFFFB800).copy(alpha = 0.35f), radius = r * 2.1f, center = Offset(x, 0.5.dp.toPx()))
                        drawCircle(LotGoldHighlight, radius = r, center = Offset(x, 0.5.dp.toPx()))
                        drawCircle(Color(0xFFFFB800).copy(alpha = 0.35f), radius = r * 2.1f, center = Offset(x, size.height - 0.5.dp.toPx()))
                        drawCircle(LotGoldHighlight, radius = r, center = Offset(x, size.height - 0.5.dp.toPx()))
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Megaphone3DGraphic(modifier = Modifier.size(46.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Next Draw:",
                            style = TextStyle(
                                fontFamily = OutfitFontFamily,
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Black,
                                shadow = Shadow(Color.Black.copy(alpha = 0.6f), Offset(0f, 2f), 4f),
                            ),
                            lineHeight = 16.sp,
                        )
                        Text(
                            text = "$dateText, ${slot.drawTimeText}",
                            style = TextStyle(
                                fontFamily = OutfitFontFamily,
                                brush = Brush.verticalGradient(listOf(Color(0xFFFFFFB8), Color(0xFFFFD600))),
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Black,
                                shadow = Shadow(Color(0xFF1F0036), Offset(0f, 2f), 4f),
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Megaphone3DGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        rotate(degrees = -16f, pivot = Offset(w * 0.5f, h * 0.5f)) {
            // Handle
            drawRoundRect(
                color = Color(0xFFD97706),
                topLeft = Offset(w * 0.25f, h * 0.54f),
                size = Size(w * 0.14f, h * 0.30f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            // Back end cap
            drawCircle(color = Color(0xFFDC2626), radius = w * 0.12f, center = Offset(w * 0.20f, h * 0.50f))
            // Golden horn cone
            val cone = Path().apply {
                moveTo(w * 0.20f, h * 0.40f)
                lineTo(w * 0.72f, h * 0.16f)
                lineTo(w * 0.72f, h * 0.80f)
                lineTo(w * 0.20f, h * 0.60f)
                close()
            }
            drawPath(
                cone,
                brush = Brush.verticalGradient(listOf(LotGoldHighlight, LotGold, Color(0xFFEA580C))),
            )
            drawPath(cone, color = Color(0xFF991B1B), style = Stroke(width = 1.dp.toPx()))
            // Red front bell mouth
            drawOval(
                color = Color(0xFFB91C1C),
                topLeft = Offset(w * 0.62f, h * 0.16f),
                size = Size(w * 0.20f, h * 0.64f),
            )
            drawOval(
                color = LotGoldLight,
                topLeft = Offset(w * 0.62f, h * 0.16f),
                size = Size(w * 0.20f, h * 0.64f),
                style = Stroke(width = 1.4.dp.toPx()),
            )
            // Sound wave bursts
            drawLine(LotGoldHighlight, Offset(w * 0.86f, h * 0.34f), Offset(w * 0.96f, h * 0.26f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(LotGoldHighlight, Offset(w * 0.88f, h * 0.48f), Offset(w * 0.99f, h * 0.48f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(LotGoldHighlight, Offset(w * 0.86f, h * 0.62f), Offset(w * 0.96f, h * 0.70f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

@Composable
private fun Star5PointGraphic(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension * 0.48f
        val innerR = outerR * 0.44f
        val path = Path()
        for (i in 0 until 10) {
            val angle = (-90.0 + i * 36.0) * PI / 180.0
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + (sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color)
        drawPath(path, Color(0xFFB45309), style = Stroke(width = 0.8.dp.toPx()))
    }
}

/**
 * Clean royal-blue & gold History overlay showing purchased lottery tickets and past draws.
 */
@Composable
internal fun LotteryHistoryOverlay(
    visible: Boolean,
    purchasedTickets: List<PurchasedLotteryTicket>,
    remoteHistory: List<FsGameHistory>,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = 18.dp, vertical = 48.dp)
                .testTag("lottery_history_overlay"),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF062566),
                border = BorderStroke(2.2.dp, LotGold),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Lottery History",
                            fontFamily = OutfitFontFamily,
                            color = LotGoldLight,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    val timeFmt = remember { SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()) }

                    if (purchasedTickets.isEmpty() && remoteHistory.isEmpty()) {
                        Text(
                            text = "No tickets booked yet. Pick Morning, Night, or Evening and tap Play!",
                            fontFamily = OutfitFontFamily,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            purchasedTickets.reversed().forEach { item ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF0A3994),
                                    border = BorderStroke(1.dp, LotGold.copy(alpha = 0.65f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column {
                                            Text(
                                                text = "Ticket #${item.ticketNumber}",
                                                fontFamily = OutfitFontFamily,
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                            )
                                            Text(
                                                text = "${item.slotLabel} • ${timeFmt.format(Date(item.purchasedAtMs))}",
                                                fontFamily = OutfitFontFamily,
                                                color = Color(0xFFBFDBFE),
                                                fontSize = 11.sp,
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "₹%,d".format(item.entryPrice),
                                                fontFamily = OutfitFontFamily,
                                                color = LotGoldLight,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Black,
                                            )
                                            Text(
                                                text = "Prize ₹%,d".format(item.prizeAmount),
                                                fontFamily = OutfitFontFamily,
                                                color = Color(0xFF86EFAC),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }
                            remoteHistory.forEach { rec ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF082E78),
                                    border = BorderStroke(1.dp, Color(0xFF3B82F6)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column {
                                            Text(rec.gameName, fontFamily = OutfitFontFamily, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                            Text(rec.multiplier, fontFamily = OutfitFontFamily, color = Color(0xFF93C5FD), fontSize = 10.5.sp)
                                        }
                                        Text(
                                            text = "₹%,d • ${rec.status}".format(rec.betAmount),
                                            fontFamily = OutfitFontFamily,
                                            color = LotGoldLight,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
