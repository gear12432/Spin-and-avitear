package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val color: Color,
    val angleRad: Float,
    val speed: Float,
    val sizeW: Float,
    val sizeH: Float,
    val spinSpeed: Float,
    val initialRotation: Float,
)

private val ConfettiColors = listOf(
    Color(0xFFFFD54F),
    Color(0xFF22D38B),
    Color(0xFF4CA5FF),
    Color(0xFFFF6B6B),
    Color(0xFFCE93D8),
    Color(0xFFFFB74D),
    Color(0xFFFFFFFF),
)

@Composable
fun ConfettiBurst(
    triggerId: Long,
    modifier: Modifier = Modifier,
) {
    if (triggerId == 0L) return

    val progress = remember { Animatable(1f) }
    val pieces = remember(triggerId) {
        val rng = Random(triggerId * 31L)
        List(52) {
            ConfettiPiece(
                color = ConfettiColors[it % ConfettiColors.size],
                angleRad = (rng.nextFloat() * 360f * PI / 180.0).toFloat(),
                speed = 0.35f + rng.nextFloat() * 0.75f,
                sizeW = 10f + rng.nextFloat() * 14f,
                sizeH = 6f + rng.nextFloat() * 10f,
                spinSpeed = (rng.nextFloat() - 0.5f) * 720f,
                initialRotation = rng.nextFloat() * 360f,
            )
        }
    }

    LaunchedEffect(triggerId) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1500, easing = LinearEasing),
        )
    }

    val p = progress.value
    if (p >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val origin = Offset(size.width / 2f, size.height * 0.42f)
        val maxRadius = size.minDimension * 0.75f
        val gravity = size.height * 0.38f
        val alpha = (1f - (p * p)).coerceIn(0f, 1f)

        pieces.forEach { piece ->
            val distance = maxRadius * piece.speed * (1f - (1f - p) * (1f - p))
            val x = origin.x + cos(piece.angleRad) * distance
            val y = origin.y + sin(piece.angleRad) * distance + gravity * p * p
            val rotation = piece.initialRotation + piece.spinSpeed * p

            rotate(degrees = rotation, pivot = Offset(x, y)) {
                drawRect(
                    color = piece.color.copy(alpha = alpha),
                    topLeft = Offset(x - piece.sizeW / 2f, y - piece.sizeH / 2f),
                    size = Size(piece.sizeW, piece.sizeH),
                )
            }
        }
    }
}
