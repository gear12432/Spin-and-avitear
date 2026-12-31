package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.WheelSlicePalettes
import com.example.firebase.FsSpinWheelItem
import com.example.ui.viewmodel.SpinAnimationRequest
import com.example.ui.viewmodel.SpinWinViewModel
import com.example.ui.viewmodel.WHEEL_MULTIPLIERS
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val SpinDecelerationEasing = CubicBezierEasing(0.14f, 0.85f, 0.22f, 1f)

@Composable
fun SpinWheel(
    isSpinning: Boolean,
    spinRequest: SpinAnimationRequest?,
    hapticsEnabled: Boolean,
    onSpinFinished: (SpinAnimationRequest) -> Unit,
    modifier: Modifier = Modifier,
    wheelItems: List<FsSpinWheelItem> = emptyList(),
) {
    val activeSliceCount = if (wheelItems.isNotEmpty()) wheelItems.size else WHEEL_MULTIPLIERS.size
    val rotationAnim = remember { Animatable(0f) }
    val pointerKick = remember { Animatable(0f) }
    var lastSliceIndex by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val wheelDesc = stringResource(R.string.wheel_content_description)

    val outfitTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.outfit) ?: Typeface.DEFAULT_BOLD
    }

    // Marquee rim lights cycle faster while spinning
    val infiniteTransition = rememberInfiniteTransition(label = "marquee_lights")
    val bulbPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSpinning) 380 else 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bulb_phase",
    )

    val hubPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hub_pulse",
    )

    // Launch smooth physics-based wheel deceleration when a new spinRequest arrives
    LaunchedEffect(spinRequest?.id) {
        val req = spinRequest ?: return@LaunchedEffect
        lastSliceIndex = SpinWinViewModel.getSliceIndexUnderPointer(rotationAnim.value, activeSliceCount)
        rotationAnim.animateTo(
            targetValue = req.targetRotationDegrees,
            animationSpec = tween(
                durationMillis = 10_000,
                easing = SpinDecelerationEasing,
            ),
        ) {
            val idx = SpinWinViewModel.getSliceIndexUnderPointer(value, activeSliceCount)
            if (idx != lastSliceIndex) {
                lastSliceIndex = idx
                if (hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
        }
        if (hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        pointerKick.snapTo(0f)
        onSpinFinished(req)
    }

    // Trigger subtle pointer flap deflection on every slice peg crossing
    LaunchedEffect(lastSliceIndex, isSpinning) {
        if (isSpinning) {
            pointerKick.snapTo(-18f)
            pointerKick.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
            )
        }
    }

    val slicePaint = remember(outfitTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(outfitTypeface, Typeface.BOLD)
        }
    }
    val shadowTextPaint = remember(outfitTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(outfitTypeface, Typeface.BOLD)
            color = android.graphics.Color.argb(120, 0, 0, 0)
        }
    }
    val hubTextPaint = remember(outfitTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(outfitTypeface, Typeface.BOLD)
            color = Color(0xFF1F1600).toArgb()
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .semantics { contentDescription = wheelDesc },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
        ) {
            val canvasSize = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = canvasSize * 0.46f
            val wheelRadius = outerRadius * 0.89f
            val innerHubRadius = wheelRadius * 0.24f
            val sliceCount = activeSliceCount.coerceAtLeast(1)
            val sweepAngle = 360f / sliceCount

            // 1. Soft Ambient Halo Glow behind the wheel
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldPrimary.copy(alpha = if (isSpinning) 0.34f else 0.20f),
                        GoldDeep.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = outerRadius * 1.18f,
                ),
                radius = outerRadius * 1.18f,
                center = center,
            )

            // 2. Outer Drop Shadow Ring
            drawCircle(
                color = Color.Black.copy(alpha = 0.50f),
                radius = outerRadius * 1.03f,
                center = Offset(center.x, center.y + outerRadius * 0.03f),
            )

            // 3. Burnished Gold Metallic Bezel
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(GoldBright, GoldPrimary, GoldDeep, GoldBright),
                    start = Offset(center.x - outerRadius, center.y - outerRadius),
                    end = Offset(center.x + outerRadius, center.y + outerRadius),
                ),
                radius = outerRadius,
                center = center,
            )

            // Dark recessed track between bezel and slices
            drawCircle(
                color = Color(0xFF1A1307),
                radius = outerRadius * 0.945f,
                center = center,
            )

            // 4. Inner rotating wheel slices + pegs + labels
            rotate(degrees = rotationAnim.value, pivot = center) {
                val wheelTopLeft = Offset(center.x - wheelRadius, center.y - wheelRadius)
                val wheelArcSize = Size(wheelRadius * 2f, wheelRadius * 2f)

                for (i in 0 until sliceCount) {
                    val remoteItem = wheelItems.getOrNull(i)
                    val palette = WheelSlicePalettes[i % WheelSlicePalettes.size]
                    val parsedBaseColor = remoteItem?.let {
                        runCatching { Color(android.graphics.Color.parseColor(it.colorHex.trim())) }.getOrNull()
                    }
                    val innerColor = parsedBaseColor?.let {
                        Color(
                            red = (it.red * 1.18f).coerceAtMost(1f),
                            green = (it.green * 1.18f).coerceAtMost(1f),
                            blue = (it.blue * 1.18f).coerceAtMost(1f),
                            alpha = 1f,
                        )
                    } ?: palette.inner
                    val outerColor = parsedBaseColor ?: palette.outer
                    val sliceTextColor = if (parsedBaseColor != null) {
                        val lum = parsedBaseColor.red * 0.299f + parsedBaseColor.green * 0.587f + parsedBaseColor.blue * 0.114f
                        if (lum > 0.62f) Color(0xFF0F172A) else Color.White
                    } else palette.text
                    val sliceNumber = remoteItem?.number ?: WHEEL_MULTIPLIERS[i % WHEEL_MULTIPLIERS.size]
                    val startAngle = -90f + i * sweepAngle

                    // Jewel-tone radial gradient slice
                    drawArc(
                        brush = Brush.radialGradient(
                            colors = listOf(innerColor, outerColor),
                            center = center,
                            radius = wheelRadius,
                        ),
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        topLeft = wheelTopLeft,
                        size = wheelArcSize,
                    )

                    // Subtle glossy sheen arc near outer rim
                    drawArc(
                        color = Color.White.copy(alpha = 0.14f),
                        startAngle = startAngle + 2f,
                        sweepAngle = sweepAngle - 4f,
                        useCenter = false,
                        topLeft = Offset(center.x - wheelRadius * 0.92f, center.y - wheelRadius * 0.92f),
                        size = Size(wheelRadius * 1.84f, wheelRadius * 1.84f),
                        style = Stroke(width = wheelRadius * 0.08f, cap = StrokeCap.Butt),
                    )

                    // Divider gold line
                    val rad = (startAngle * PI / 180.0)
                    val endX = center.x + (wheelRadius * cos(rad)).toFloat()
                    val endY = center.y + (wheelRadius * sin(rad)).toFloat()
                    drawLine(
                        color = GoldBright.copy(alpha = 0.85f),
                        start = center,
                        end = Offset(endX, endY),
                        strokeWidth = wheelRadius * 0.014f,
                    )

                    // Multiplier label (1* .. 9* rendered cleanly as 1× .. 9× with crisp bold Outfit)
                    val midAngleDeg = startAngle + sweepAngle / 2f
                    val textRadius = wheelRadius * 0.65f
                    val midRad = (midAngleDeg * PI / 180.0)
                    val tx = center.x + (textRadius * cos(midRad)).toFloat()
                    val ty = center.y + (textRadius * sin(midRad)).toFloat()
                    val label = "${sliceNumber}×"

                    drawContext.canvas.nativeCanvas.save()
                    drawContext.canvas.nativeCanvas.translate(tx, ty)
                    drawContext.canvas.nativeCanvas.rotate(midAngleDeg + 90f)

                    val textSizePx = wheelRadius * (if (sliceCount > 10) 0.19f else 0.24f)
                    slicePaint.textSize = textSizePx
                    slicePaint.color = sliceTextColor.toArgb()
                    shadowTextPaint.textSize = textSizePx

                    val baselineOffset = (slicePaint.descent() + slicePaint.ascent()) / 2f
                    if (sliceTextColor == Color.White) {
                        drawContext.canvas.nativeCanvas.drawText(
                            label,
                            0f,
                            -baselineOffset + 3f,
                            shadowTextPaint,
                        )
                    }
                    drawContext.canvas.nativeCanvas.drawText(
                        label,
                        0f,
                        -baselineOffset,
                        slicePaint,
                    )

                    // Tiny star accent under top multiplier slice
                    if (sliceNumber == 9) {
                        drawStar(
                            cx = 0f,
                            cy = textSizePx * 0.62f,
                            outerR = wheelRadius * 0.048f,
                            innerR = wheelRadius * 0.022f,
                            color = Color(0xFF3E2700),
                        )
                    }
                    drawContext.canvas.nativeCanvas.restore()
                }

                // Metallic boundary studs at the outer rim of each slice
                for (i in 0 until sliceCount) {
                    val pegAngleRad = ((-90f + i * sweepAngle) * PI / 180.0)
                    val pegX = center.x + (wheelRadius * 0.965f * cos(pegAngleRad)).toFloat()
                    val pegY = center.y + (wheelRadius * 0.965f * sin(pegAngleRad)).toFloat()
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.4f),
                        radius = wheelRadius * 0.036f,
                        center = Offset(pegX, pegY + 2f),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, GoldPrimary, GoldDeep),
                            center = Offset(pegX - 2f, pegY - 2f),
                            radius = wheelRadius * 0.04f,
                        ),
                        radius = wheelRadius * 0.032f,
                        center = Offset(pegX, pegY),
                    )
                }
            }

            // Inner ring shadow around the wheel edge
            drawCircle(
                color = Color.Black.copy(alpha = 0.28f),
                radius = wheelRadius,
                center = center,
                style = Stroke(width = wheelRadius * 0.035f),
            )

            // 5. Chasing Marquee Bulbs along the Gold Bezel
            val bulbCount = 18
            val bulbRingRadius = outerRadius * 0.945f
            for (b in 0 until bulbCount) {
                val angleRad = (b * (360f / bulbCount) - 90f) * PI / 180.0
                val bx = center.x + (bulbRingRadius * cos(angleRad)).toFloat()
                val by = center.y + (bulbRingRadius * sin(angleRad)).toFloat()
                val isLit = ((b + (bulbPhase * bulbCount).toInt()) % 2 == 0)
                if (isLit) {
                    drawCircle(
                        color = GoldBright.copy(alpha = 0.45f),
                        radius = outerRadius * 0.048f,
                        center = Offset(bx, by),
                    )
                }
                drawCircle(
                    color = if (isLit) Color(0xFFFFF8E1) else Color(0xFF5D461A),
                    radius = outerRadius * 0.021f,
                    center = Offset(bx, by),
                )
            }

            // 6. Ornate Center Medallion Hub
            val animatedHubR = innerHubRadius * (if (isSpinning) 1f else hubPulse)
            drawCircle(
                color = Color.Black.copy(alpha = 0.45f),
                radius = innerHubRadius * 1.12f,
                center = Offset(center.x, center.y + innerHubRadius * 0.06f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF2B200B), Color(0xFF140E03)),
                    center = center,
                    radius = innerHubRadius * 1.08f,
                ),
                radius = innerHubRadius * 1.08f,
                center = center,
            )
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(GoldBright, GoldPrimary, GoldDeep, GoldBright),
                    start = Offset(center.x - animatedHubR, center.y - animatedHubR),
                    end = Offset(center.x + animatedHubR, center.y + animatedHubR),
                ),
                radius = animatedHubR * 0.92f,
                center = center,
            )
            hubTextPaint.textSize = innerHubRadius * 0.56f
            val hubBaseline = (hubTextPaint.descent() + hubTextPaint.ascent()) / 2f
            drawContext.canvas.nativeCanvas.drawText(
                "WIN",
                center.x,
                center.y - hubBaseline,
                hubTextPaint,
            )

            // 7. Top Golden Pointer Flap (deflects slightly as pegs tick past)
            val pointerWidth = outerRadius * 0.19f
            val pointerHeight = outerRadius * 0.25f
            val pivotY = center.y - outerRadius * 1.06f

            rotate(degrees = pointerKick.value, pivot = Offset(center.x, pivotY + pointerHeight * 0.18f)) {
                val shadowPath = Path().apply {
                    moveTo(center.x, pivotY + pointerHeight + 4f)
                    lineTo(center.x - pointerWidth * 0.55f, pivotY + pointerHeight * 0.28f + 4f)
                    lineTo(center.x + pointerWidth * 0.55f, pivotY + pointerHeight * 0.28f + 4f)
                    close()
                }
                drawPath(shadowPath, color = Color.Black.copy(alpha = 0.50f))

                val pointerPath = Path().apply {
                    moveTo(center.x, pivotY + pointerHeight)
                    lineTo(center.x - pointerWidth * 0.52f, pivotY + pointerHeight * 0.24f)
                    lineTo(center.x + pointerWidth * 0.52f, pivotY + pointerHeight * 0.24f)
                    close()
                }
                drawPath(
                    path = pointerPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(GoldBright, GoldPrimary, GoldDeep),
                        startY = pivotY,
                        endY = pivotY + pointerHeight,
                    ),
                )
                drawPath(
                    path = pointerPath,
                    color = Color(0xFF4A3100),
                    style = Stroke(width = 2.5f),
                )

                // Top circular jewel cap on the pointer
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, GoldPrimary, GoldDeep),
                        center = Offset(center.x - pointerWidth * 0.08f, pivotY + pointerHeight * 0.14f),
                        radius = pointerWidth * 0.34f,
                    ),
                    radius = pointerWidth * 0.28f,
                    center = Offset(center.x, pivotY + pointerHeight * 0.20f),
                )
                drawCircle(
                    color = Color(0xFF4A3100),
                    radius = pointerWidth * 0.28f,
                    center = Offset(center.x, pivotY + pointerHeight * 0.20f),
                    style = Stroke(width = 2f),
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(
    cx: Float,
    cy: Float,
    outerR: Float,
    innerR: Float,
    color: Color,
) {
    val path = Path()
    for (i in 0 until 10) {
        val angle = (i * 36.0 - 90.0) * PI / 180.0
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
