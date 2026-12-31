package com.example.ui.diamond777

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal enum class SlotSymbol(
    val id: String,
    val baseWeight: Int,
) {
    RED_7("red_7", 12),
    BLUE_7("blue_7", 15),
    GOLD_BAR3("bar_3", 14),
    PURPLE_BAR2("bar_2", 18),
    GREEN_BAR("bar_1", 26),
    MULT_2X("2x", 10),
    MULT_5X("5x", 5),
}

internal val DiamondNeonCyan = Color(0xFF33E8FF)
internal val DiamondNeonPink = Color(0xFFFF40D5)
internal val DiamondCabinetPurple = Color(0xFF28055E)
internal val DiamondCabinetDeep = Color(0xFF140233)
internal val DiamondGoldText = Color(0xFFFFE56D)
internal val DiamondEmeraldBorder = Color(0xFF47F3B5)

private fun formatBalanceValue(amount: Long): String = String.format(Locale.US, "%.2f", amount.toDouble())

/**
 * Exact Top Bar matching reference Screenshot:
 * Pink-crowned player avatar | Emerald Grid | Crimson-gold Balance Pill + Emerald '+' | Emerald Clock | Emerald Menu/Close
 */
@Composable
internal fun Diamond777TopBar(
    totalBalance: Long,
    menuOpen: Boolean,
    onLobbyClick: () -> Unit,
    onAddMoneyClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onMenuClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.62f))
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Left: Crowned pink avatar + emerald Grid button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFFFF9BD7), Color(0xFFCC2B86), Color(0xFF6B0F47)),
                        ),
                    )
                    .border(2.dp, Color(0xFFFF88CE), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Player avatar",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }

            DiamondEmeraldSquareButton(
                onClick = onLobbyClick,
                contentDescription = "Back to Lobby",
                testTag = "diamond_lobby_button",
            ) {
                Icon(Icons.Rounded.GridView, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
            }
        }

        // Center: Deep crimson gold-rimmed balance pill with gold coin & emerald "+"
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.Transparent,
            border = BorderStroke(1.5.dp, Color(0xFFFFD86B)),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 6.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF6E0E14), Color(0xFF3A0408), Color(0xFF1F0103)),
                    ),
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFFF099), Color(0xFFF5A623), Color(0xFF9E5600)),
                            ),
                        )
                        .border(1.2.dp, Color(0xFFFFF4B8), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "₹",
                        color = Color(0xFF633200),
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                    )
                }

                Text(
                    text = formatBalanceValue(totalBalance),
                    color = DiamondGoldText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    modifier = Modifier.testTag("diamond_balance_text"),
                )

                Surface(
                    onClick = onAddMoneyClick,
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(1.4.dp, Color(0xFFFFE57F)),
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF4BE83A), Color(0xFF159B0B)),
                            ),
                        )
                        .testTag("diamond_add_money_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Coins", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Right: Clock History & Menu/Close emerald buttons
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DiamondEmeraldSquareButton(
                onClick = onHistoryClick,
                contentDescription = "Betting Records",
                testTag = "diamond_history_button",
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
            }
            DiamondEmeraldSquareButton(
                onClick = onMenuClick,
                contentDescription = if (menuOpen) "Close Menu" else "Open Menu",
                testTag = "diamond_menu_button",
            ) {
                Icon(
                    if (menuOpen) Icons.Rounded.Close else Icons.Rounded.Menu,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun DiamondEmeraldSquareButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = Color.Transparent,
        border = BorderStroke(1.3.dp, DiamondEmeraldBorder),
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF15966B), Color(0xFF07563D), Color(0xFF0E7C56)),
                ),
            )
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(11.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
                        ),
                    ),
            )
            content()
        }
    }
}

/**
 * Draw a glowing small 3D arcade LED bulb (outer colored halo + saturated body + crisp white specular dot).
 */
internal fun DrawScope.draw3DLedDot(
    center: Offset,
    coreRadius: Float,
    color: Color,
    intensity: Float,
) {
    val alpha = intensity.coerceIn(0.22f, 1f)
    // Soft outer neon halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.55f * alpha), Color.Transparent),
            center = center,
            radius = coreRadius * 2.9f,
        ),
        radius = coreRadius * 2.9f,
        center = center,
    )
    // Saturated bulb body
    drawCircle(
        color = color.copy(alpha = 0.35f + 0.65f * alpha),
        radius = coreRadius,
        center = center,
    )
    // Crisp white specular 3D highlight bead
    drawCircle(
        color = Color.White.copy(alpha = 0.92f * alpha),
        radius = coreRadius * 0.42f,
        center = Offset(center.x - coreRadius * 0.28f, center.y - coreRadius * 0.28f),
    )
}

/**
 * Animated small dot 3D LED matrix strip directly beneath the DIAMOND 777 marquee arch.
 */
@Composable
internal fun DiamondDotMatrixRow(
    chasePhase: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp),
    ) {
        val cols = 28
        val rows = 3
        val stepX = size.width / cols
        val stepY = size.height / (rows + 0.6f)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val isCenterGap = c in 10..17 && r < 2
                if (isCenterGap) continue
                val isLeft = c < cols / 2
                val baseColor = if (isLeft) Color(0xFF00E5FF) else Color(0xFFE040FB)
                val wave = 0.5f + 0.5f * sin((c * 0.55f + r * 0.8f + chasePhase * 6.283f).toDouble()).toFloat()
                draw3DLedDot(
                    center = Offset((c + 0.5f) * stepX, (r + 0.7f) * stepY),
                    coreRadius = 2.0.dp.toPx(),
                    color = baseColor,
                    intensity = 0.28f + 0.72f * wave,
                )
            }
        }
    }
}

/**
 * Paytable card matching reference Screenshot:
 * Left: Triple BAR (3), Double BAR (2), Single BAR (1)
 * Right: Red 777 (5), Blue 777 (4), Any 3 7s (2), Any 3 BARs (0.5)
 */
@Composable
internal fun Diamond777PaytableCard(
    betAmount: Long,
    modifier: Modifier = Modifier,
) {
    val multStr = { factor: Double ->
        val raw = factor
        if (raw % 1.0 == 0.0) raw.toInt().toString() else String.format(Locale.US, "%.1f", raw)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF2E0860), Color(0xFF190339)),
                ),
            )
            .border(1.dp, Color(0xFF7B2FF7), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Left column: BAR payouts
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            PaytableBarRow(barLevel = 3, scoreText = "0000${multStr(3.0)}")
            PaytableBarRow(barLevel = 2, scoreText = "0000${multStr(2.0)}")
            PaytableBarRow(barLevel = 1, scoreText = "0000${multStr(1.0)}")
        }

        // Divider line
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(60.dp)
                .background(Color(0xFF6A23CC).copy(alpha = 0.6f)),
        )

        // Right column: 777 & Any 3 payouts
        Column(
            modifier = Modifier.weight(1.12f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                PaytableMini7Group("7 7 7", Color(0xFFFF243D), "5", Modifier.weight(1f))
                Spacer(modifier = Modifier.width(6.dp))
                PaytableMini7Group("7 7 7", Color(0xFF3E7BFF), "4", Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                PaytableMiniAnyGroup("7 7", "Any 3", "2", Color(0xFFFFD54F), Modifier.weight(1f))
                Spacer(modifier = Modifier.width(6.dp))
                PaytableMiniAnyGroup("BAR", "Any 3", "0.5", Color(0xFF52E564), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PaytableBarRow(barLevel: Int, scoreText: String) {
    val barColor = when (barLevel) {
        3 -> Color(0xFFFFAE2B)
        2 -> Color(0xFFE040FB)
        else -> Color(0xFF38D44A)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(3) {
                Column(
                    modifier = Modifier
                        .width(24.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.Black)
                        .border(0.8.dp, barColor, RoundedCornerShape(2.dp))
                        .padding(vertical = 1.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (barLevel >= 2) "BAR\nBAR" else "BAR",
                        color = barColor,
                        fontSize = if (barLevel >= 2) 5.5.sp else 7.sp,
                        lineHeight = 5.5.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        DigitalScoreChip(scoreText.takeLast(1).padStart(5, ' '), Modifier.width(56.dp))
    }
}

@Composable
private fun PaytableMini7Group(label: String, tint: Color, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (tint == Color(0xFFFF243D)) {
            Image(
                painter = painterResource(R.drawable.ic_pukaar_777),
                contentDescription = "777 payout badge",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(16.dp)
                    .fillMaxWidth(0.9f),
            )
        } else {
            Image(
                painter = painterResource(R.drawable.ic_pukaar_777),
                contentDescription = "Blue 777 payout badge",
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(Color(0xFF42A5F5), blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop),
                modifier = Modifier
                    .height(16.dp)
                    .fillMaxWidth(0.9f),
            )
        }
        DigitalScoreChip(value, Modifier.fillMaxWidth())
    }
}

@Composable
private fun PaytableMiniAnyGroup(label: String, sub: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$label · $sub",
            color = tint,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
        DigitalScoreChip(value, Modifier.fillMaxWidth())
    }
}

@Composable
private fun DigitalScoreChip(value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(14.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xFF0A0A0D))
            .border(0.6.dp, Color(0xFF423A58), RoundedCornerShape(3.dp))
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Text(
            text = value,
            color = DiamondGoldText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
        )
    }
}

/**
 * Exact middle Neon Multiplier / Respin 5-Payline Diagram matching reference Screenshot!
 */
@Composable
internal fun MultiplierRespinDiagram(
    betAmount: Long,
    winningLineIndex: Int?,
    respinGlowActive: Boolean,
    chasePhase: Float,
    modifier: Modifier = Modifier,
) {
    val linePays = listOf(
        Triple("4TH LINE", Color(0xFFD9531E), 1000L),
        Triple("2ND LINE", Color(0xFF1D6CE0), 200L),
        Triple("1ST LINE", Color(0xFF1EA32E), 100L),
        Triple("3RD LINE", Color(0xFF9C1EC9), 300L),
        Triple("5TH LINE", Color(0xFFD12626), 500L),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0C2B96), Color(0xFF07164F), Color(0xFF0B2378)),
                ),
            )
            .border(
                width = if (respinGlowActive) 2.dp else 1.2.dp,
                color = if (respinGlowActive) Color(0xFFFFE56D) else DiamondNeonCyan.copy(alpha = 0.8f),
                shape = RoundedCornerShape(8.dp),
            )
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header: MULTIPLIER ON CENTER REEL TRIGGERS Respin
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "MULTIPLIER",
                color = Color(0xFF53F2FF),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
            )
            Text(
                text = "ON CENTER REEL\nTRIGGERS",
                color = Color.White,
                fontSize = 6.8.sp,
                lineHeight = 7.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Respin",
                color = if (respinGlowActive) Color(0xFFFFE56D) else Color(0xFFFF8CF6),
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left: 4TH, 2ND, 1ST, 3RD, 5TH LINE badges
            Column(
                modifier = Modifier.weight(0.28f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                linePays.forEachIndexed { idx, (label, color, _) ->
                    val highlighted = winningLineIndex == idx
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(17.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color.copy(alpha = if (highlighted) 1f else 0.72f))
                            .border(
                                width = if (highlighted) 1.4.dp else 0.8.dp,
                                color = if (highlighted) Color.White else Color(0xFFFFE082).copy(alpha = 0.75f),
                                shape = RoundedCornerShape(3.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Center: 3x3 glossy 2x / 5x / 2x medallions connected by neon payline wires
            Box(
                modifier = Modifier
                    .weight(0.44f)
                    .height(92.dp)
                    .padding(horizontal = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Payline colored connector wires behind medallions
                    drawLine(Color(0xFFFF8A33), Offset(0f, h * 0.14f), Offset(w, h * 0.84f), strokeWidth = 2.dp.toPx())
                    drawLine(Color(0xFF42A5F5), Offset(0f, h * 0.32f), Offset(w, h * 0.32f), strokeWidth = 2.dp.toPx())
                    drawLine(Color(0xFF4CEB5A), Offset(0f, h * 0.50f), Offset(w, h * 0.50f), strokeWidth = 2.dp.toPx())
                    drawLine(Color(0xFFE040FB), Offset(0f, h * 0.68f), Offset(w, h * 0.68f), strokeWidth = 2.dp.toPx())
                    drawLine(Color(0xFFFFE066), Offset(0f, h * 0.86f), Offset(w, h * 0.16f), strokeWidth = 2.dp.toPx())
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    repeat(3) { rowIdx ->
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            MiniMultiplierMedallion(isFiveX = false, glow = respinGlowActive && rowIdx == 1, chasePhase = chasePhase)
                            MiniMultiplierMedallion(isFiveX = true, glow = respinGlowActive || (rowIdx == 1), chasePhase = chasePhase)
                            MiniMultiplierMedallion(isFiveX = false, glow = respinGlowActive && rowIdx == 1, chasePhase = chasePhase)
                        }
                    }
                }
            }

            // Right: PAYS purple header + dynamic payout bars
            Column(
                modifier = Modifier.weight(0.28f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(Color(0xFFA044FF)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("PAYS", color = Color(0xFFFFE56D), fontSize = 9.sp, fontWeight = FontWeight.Black)
                }
                val payLabels = listOf("1K", "200", "100", "300", "500")
                payLabels.forEachIndexed { idx, base ->
                    val scaled = when {
                        betAmount <= 1L -> base
                        else -> {
                            val n = when (idx) {
                                0 -> 1000L * betAmount
                                1 -> 200L * betAmount
                                2 -> 100L * betAmount
                                3 -> 300L * betAmount
                                else -> 500L * betAmount
                            }
                            if (n >= 1000L) "${n / 1000L}K" else n.toString()
                        }
                    }
                    val color = linePays[idx].second
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color.copy(alpha = 0.28f))
                            .border(0.7.dp, color, RoundedCornerShape(3.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = scaled,
                            color = DiamondGoldText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniMultiplierMedallion(isFiveX: Boolean, glow: Boolean, chasePhase: Float) {
    val bgBrush = if (isFiveX) {
        Brush.radialGradient(listOf(Color(0xFFFFD54F), Color(0xFFE50914), Color(0xFF7D0008)))
    } else {
        Brush.radialGradient(listOf(Color(0xFFCEFF7A), Color(0xFF1BB82E), Color(0xFF0A5213)))
    }
    val pulseScale = if (glow) 0.5f + 0.5f * sin(chasePhase * 12.566f) else 0f
    Box(
        modifier = Modifier
            .size(27.dp)
            .clip(CircleShape)
            .background(bgBrush)
            .border(
                width = if (glow) 1.5.dp else 1.dp,
                color = if (pulseScale > 0.5f) Color.White else Color(0xFFFFF099),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (isFiveX) "5x" else "2x",
            color = Color(0xFFFFF7B8),
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

/**
 * Glossy arcade 3D slot symbol rendered cleanly on Canvas + Compose for each reel cell.
 */
@Composable
internal fun SlotSymbolCell(
    symbol: SlotSymbol,
    isWinningCell: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isWinningCell) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFE56D).copy(alpha = 0.22f))
                    .border(1.6.dp, Color(0xFFFFE56D), RoundedCornerShape(10.dp)),
            )
        }

        when (symbol) {
            SlotSymbol.RED_7 -> GlossySevenSymbol(isRed = true)
            SlotSymbol.BLUE_7 -> GlossySevenSymbol(isRed = false)
            SlotSymbol.GREEN_BAR -> GlossyBarSymbol(lines = 1, Color(0xFF28D646), Color(0xFF0A5218))
            SlotSymbol.PURPLE_BAR2 -> GlossyBarSymbol(lines = 2, Color(0xFFE040FB), Color(0xFF560A6B))
            SlotSymbol.GOLD_BAR3 -> GlossyBarSymbol(lines = 3, Color(0xFFFFB526), Color(0xFF7D3F00))
            SlotSymbol.MULT_2X -> ReelMultiplierMedallion(isFiveX = false)
            SlotSymbol.MULT_5X -> ReelMultiplierMedallion(isFiveX = true)
        }
    }
}

@Composable
private fun GlossySevenSymbol(isRed: Boolean) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_pukaar_seven),
            contentDescription = if (isRed) "Red 7" else "Blue 7",
            contentScale = ContentScale.Fit,
            colorFilter = if (isRed) null else ColorFilter.tint(Color(0xFF1F7BFF), blendMode = androidx.compose.ui.graphics.BlendMode.Modulate),
            modifier = Modifier
                .fillMaxHeight(0.96f)
                .padding(vertical = 1.dp),
        )
        if (!isRed) {
            // Subtle crisp blue rim overlay keeping bright sheen
            Image(
                painter = painterResource(R.drawable.ic_pukaar_seven),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(Color(0xFF42C8FF).copy(alpha = 0.55f), blendMode = androidx.compose.ui.graphics.BlendMode.SrcAtop),
                modifier = Modifier
                    .fillMaxHeight(0.96f)
                    .padding(vertical = 1.dp),
            )
        }
    }
}

@Composable
private fun GlossyBarSymbol(lines: Int, borderColor: Color, deepColor: Color) {
    if (lines == 1) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_pukaar_bar),
                contentDescription = "BAR symbol",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .fillMaxHeight(0.76f),
            )
        }
        return
    }
    Column(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.verticalGradient(listOf(borderColor, deepColor, Color(0xFF050A06))),
            )
            .border(1.8.dp, borderColor, RoundedCornerShape(6.dp))
            .padding(vertical = 4.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        repeat(lines) {
            Text(
                text = "BAR",
                color = Color.White,
                fontSize = if (lines == 2) 13.sp else 10.sp,
                lineHeight = if (lines == 2) 13.sp else 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
            )
        }
    }
}

@Composable
private fun ReelMultiplierMedallion(isFiveX: Boolean) {
    val bg = if (isFiveX) {
        Brush.radialGradient(listOf(Color(0xFFFFE56D), Color(0xFFE6001E), Color(0xFF6B000A)))
    } else {
        Brush.radialGradient(listOf(Color(0xFFD9FF8C), Color(0xFF1BB82E), Color(0xFF074712)))
    }
    Box(
        modifier = Modifier
            .size(62.dp)
            .clip(CircleShape)
            .background(bg)
            .border(2.5.dp, Color(0xFFFFF2B0), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isFiveX) "5x" else "2x",
                color = Color(0xFFFFF8C4),
                fontSize = 24.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Black,
            )
            Text(
                text = if (isFiveX) "RESPIN" else "PAYS",
                color = Color.White,
                fontSize = 7.5.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

/**
 * Small dot 3D LED chasing bulb border framing the 3-reel cabinet (matches exact blue bulbs around screenshot!).
 */
@Composable
internal fun ReelFrame3DLedDots(
    chasePhase: Float,
    isWinning: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val topCount = 16
        val sideCount = 9
        val dotRadius = 2.4.dp.toPx()
        var idx = 0

        fun ledColor(step: Int): Color {
            if (isWinning) {
                return if ((step + (chasePhase * 12).toInt()) % 2 == 0) Color(0xFFFFE56D) else Color(0xFF33E8FF)
            }
            return Color(0xFF42C8FF)
        }

        fun ledIntensity(step: Int): Float {
            val wave = sin((step * 0.65f - chasePhase * 6.283f).toDouble()).toFloat()
            return if (isWinning) 0.55f + 0.45f * abs(wave) else 0.35f + 0.65f * (0.5f + 0.5f * wave)
        }

        // Top edge
        for (i in 0..topCount) {
            val x = w * (i.toFloat() / topCount)
            draw3DLedDot(Offset(x, 4.dp.toPx()), dotRadius, ledColor(idx), ledIntensity(idx))
            idx++
        }
        // Right edge
        for (i in 1 until sideCount) {
            val y = h * (i.toFloat() / sideCount)
            draw3DLedDot(Offset(w - 4.dp.toPx(), y), dotRadius, ledColor(idx), ledIntensity(idx))
            idx++
        }
        // Bottom edge
        for (i in topCount downTo 0) {
            val x = w * (i.toFloat() / topCount)
            draw3DLedDot(Offset(x, h - 4.dp.toPx()), dotRadius, ledColor(idx), ledIntensity(idx))
            idx++
        }
        // Left edge
        for (i in sideCount - 1 downTo 1) {
            val y = h * (i.toFloat() / sideCount)
            draw3DLedDot(Offset(4.dp.toPx(), y), dotRadius, ledColor(idx), ledIntensity(idx))
            idx++
        }
    }
}

/**
 * Row of glowing 3D diamond facets underneath the 3-reel cabinet (exact match to screenshot!).
 */
@Composable
internal fun BottomDiamondFacetBar(
    chasePhase: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp),
    ) {
        val count = 9
        val spacing = size.width / count
        val cy = size.height * 0.5f
        val rx = 10.dp.toPx()
        val ry = 7.dp.toPx()
        for (i in 0 until count) {
            val cx = (i + 0.5f) * spacing
            val wave = 0.45f + 0.55f * (0.5f + 0.5f * sin((i * 0.9f + chasePhase * 6.283f).toDouble()).toFloat())
            val p = Path().apply {
                moveTo(cx, cy - ry)
                lineTo(cx + rx, cy)
                lineTo(cx, cy + ry)
                lineTo(cx - rx, cy)
                close()
            }
            drawPath(p, color = Color(0xFF42C8FF).copy(alpha = 0.25f + 0.55f * wave))
            drawPath(p, color = Color(0xFFD6F5FF).copy(alpha = 0.8f * wave), style = Stroke(width = 1.dp.toPx()))
            // Tiny glowing diamond sparkle bead
            draw3DLedDot(Offset(cx, cy - ry * 0.15f), 1.6.dp.toPx(), Color(0xFF8CE8FF), wave)
        }
    }
}
