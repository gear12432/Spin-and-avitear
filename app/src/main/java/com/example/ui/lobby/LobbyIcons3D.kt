package com.example.ui.lobby

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BlossomPink
import com.example.ui.theme.BlossomPinkDeep
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.JalsaMagenta
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalPurpleBright
import com.example.ui.theme.SapphireAccent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Glossy 3D Gold Coin with rim bevel and star emblem. */
@Composable
fun GoldCoin3DIcon(modifier: Modifier = Modifier.size(28.dp)) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GoldBright, GoldPrimary, GoldDeep),
                center = Offset(c.x - r * 0.25f, c.y - r * 0.25f),
                radius = r * 1.4f,
            ),
            radius = r,
            center = c,
        )
        drawCircle(
            color = Color(0xFF7D4B00),
            radius = r * 0.78f,
            center = c,
            style = Stroke(width = r * 0.14f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D), GoldPrimary, GoldDeep),
                center = Offset(c.x - r * 0.2f, c.y - r * 0.2f),
                radius = r,
            ),
            radius = r * 0.68f,
            center = c,
        )
        val star = Path()
        for (i in 0 until 10) {
            val ang = (i * 36.0 - 90.0) * PI / 180.0
            val sr = if (i % 2 == 0) r * 0.36f else r * 0.16f
            val x = c.x + (sr * cos(ang)).toFloat()
            val y = c.y + (sr * sin(ang)).toFloat()
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()
        drawPath(star, color = Color(0xFF6B3E00))
        // Specular glint
        drawCircle(Color.White.copy(alpha = 0.6f), radius = r * 0.13f, center = Offset(c.x - r * 0.32f, c.y - r * 0.32f))
    }
}

/** Decorative flower-framed stylized 3D portrait avatar. */
@Composable
fun ProfileFlowerAvatar3D(modifier: Modifier = Modifier.size(48.dp)) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f
        // Outer pink blossom petals
        val petalCount = 8
        for (i in 0 until petalCount) {
            val ang = (i * (360.0 / petalCount)) * PI / 180.0
            val px = c.x + (r * 0.64f * cos(ang)).toFloat()
            val py = c.y + (r * 0.64f * sin(ang)).toFloat()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFB2C9), BlossomPink, BlossomPinkDeep),
                    center = Offset(px - r * 0.08f, py - r * 0.08f),
                    radius = r * 0.35f,
                ),
                radius = r * 0.28f,
                center = Offset(px, py),
            )
        }
        // Gold inner ring
        drawCircle(
            brush = Brush.linearGradient(listOf(GoldBright, GoldPrimary, GoldDeep)),
            radius = r * 0.72f,
            center = c,
        )
        // Dark emerald portrait backdrop
        drawCircle(
            brush = Brush.verticalGradient(listOf(Color(0xFF1D4E5F), Color(0xFF0A2431))),
            radius = r * 0.62f,
            center = c,
        )
        // Stylized golden crown-wearing adventurer silhouette
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE0BD), Color(0xFFE0A97B)),
                center = Offset(c.x - r * 0.08f, c.y - r * 0.14f),
                radius = r * 0.32f,
            ),
            radius = r * 0.21f,
            center = Offset(c.x, c.y - r * 0.06f),
        )
        // Shoulders jacket
        drawArc(
            brush = Brush.verticalGradient(listOf(GoldPrimary, Color(0xFF1A5E63))),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(c.x - r * 0.42f, c.y + r * 0.10f),
            size = Size(r * 0.84f, r * 0.62f),
        )
        // Little gold crown on head
        val crown = Path().apply {
            moveTo(c.x - r * 0.18f, c.y - r * 0.22f)
            lineTo(c.x - r * 0.22f, c.y - r * 0.40f)
            lineTo(c.x - r * 0.08f, c.y - r * 0.30f)
            lineTo(c.x, c.y - r * 0.44f)
            lineTo(c.x + r * 0.08f, c.y - r * 0.30f)
            lineTo(c.x + r * 0.22f, c.y - r * 0.40f)
            lineTo(c.x + r * 0.18f, c.y - r * 0.22f)
            close()
        }
        drawPath(crown, brush = Brush.verticalGradient(listOf(GoldBright, GoldDeep)))
    }
}

/** Category 1: Glossy 3D Heart. */
@Composable
fun Heart3DIcon(modifier: Modifier = Modifier.size(30.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.86f)
            cubicTo(w * 0.12f, h * 0.62f, w * 0.05f, h * 0.26f, w * 0.28f, h * 0.16f)
            cubicTo(w * 0.40f, h * 0.11f, w * 0.48f, h * 0.20f, w * 0.5f, h * 0.28f)
            cubicTo(w * 0.52f, h * 0.20f, w * 0.60f, h * 0.11f, w * 0.72f, h * 0.16f)
            cubicTo(w * 0.95f, h * 0.26f, w * 0.88f, h * 0.62f, w * 0.5f, h * 0.86f)
            close()
        }
        drawPath(
            path,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF8FAB), Color(0xFFE63946), Color(0xFF8B0A1A)),
                center = Offset(w * 0.36f, h * 0.30f),
                radius = w * 0.65f,
            ),
        )
        drawPath(path, color = Color(0xFFFFCCD5).copy(alpha = 0.75f), style = Stroke(width = 2f))
        drawOval(
            color = Color.White.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.23f, h * 0.25f),
            size = Size(w * 0.18f, h * 0.11f),
        )
    }
}

/** Category 2: Glossy 3D 777 Slots icon. */
@Composable
fun Slots777Icon3D(modifier: Modifier = Modifier.size(32.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Outer metallic gold housing
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(GoldBright, GoldPrimary, GoldDeep)),
            topLeft = Offset(w * 0.04f, h * 0.18f),
            size = Size(w * 0.92f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.16f),
        )
        drawRoundRect(
            color = Color(0xFF2B0A16),
            topLeft = Offset(w * 0.10f, h * 0.26f),
            size = Size(w * 0.80f, h * 0.48f),
            cornerRadius = CornerRadius(w * 0.11f),
        )
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FFE57F")
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = h * 0.36f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setShadowLayer(4f, 0f, 2f, android.graphics.Color.parseColor("#C70039"))
        }
        drawContext.canvas.nativeCanvas.drawText("777", w * 0.5f, h * 0.63f, p)
    }
}

/** Category 3: Glossy 3D Shark / Fish icon. */
@Composable
fun SharkFishIcon3D(modifier: Modifier = Modifier.size(32.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Tail
        val tail = Path().apply {
            moveTo(w * 0.26f, h * 0.52f)
            lineTo(w * 0.05f, h * 0.28f)
            lineTo(w * 0.14f, h * 0.52f)
            lineTo(w * 0.05f, h * 0.76f)
            close()
        }
        drawPath(tail, brush = Brush.horizontalGradient(listOf(Color(0xFF0077B6), CyanGlow)))
        // Dorsal fin
        val fin = Path().apply {
            moveTo(w * 0.42f, h * 0.32f)
            lineTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.62f, h * 0.32f)
            close()
        }
        drawPath(fin, brush = Brush.verticalGradient(listOf(CyanGlow, Color(0xFF023E8A))))
        // Body
        val body = Path().apply {
            moveTo(w * 0.18f, h * 0.52f)
            quadraticTo(w * 0.50f, h * 0.18f, w * 0.92f, h * 0.50f)
            quadraticTo(w * 0.55f, h * 0.86f, w * 0.18f, h * 0.52f)
            close()
        }
        drawPath(
            body,
            brush = Brush.verticalGradient(
                colors = listOf(CyanGlow, SapphireAccent, Color(0xFF005A8D)),
            ),
        )
        drawOval(
            color = Color.White.copy(alpha = 0.75f),
            topLeft = Offset(w * 0.42f, h * 0.32f),
            size = Size(w * 0.26f, h * 0.09f),
        )
        // Eye
        drawCircle(Color(0xFF05131E), radius = w * 0.055f, center = Offset(w * 0.74f, h * 0.45f))
        drawCircle(Color.White, radius = w * 0.022f, center = Offset(w * 0.75f, h * 0.43f))
    }
}

/** Category 4: Glossy 3D Rocket icon. */
@Composable
fun RocketIcon3D(modifier: Modifier = Modifier.size(32.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        rotate(degrees = 32f, pivot = Offset(w * 0.5f, h * 0.5f)) {
            // Flame
            val flame = Path().apply {
                moveTo(w * 0.41f, h * 0.74f)
                lineTo(w * 0.5f, h * 0.96f)
                lineTo(w * 0.59f, h * 0.74f)
                close()
            }
            drawPath(flame, brush = Brush.verticalGradient(listOf(GoldBright, Color(0xFFFF6D00), Color(0xFFD50000))))
            // Fins
            val leftFin = Path().apply {
                moveTo(w * 0.35f, h * 0.54f)
                lineTo(w * 0.20f, h * 0.72f)
                lineTo(w * 0.37f, h * 0.72f)
                close()
            }
            val rightFin = Path().apply {
                moveTo(w * 0.65f, h * 0.54f)
                lineTo(w * 0.80f, h * 0.72f)
                lineTo(w * 0.63f, h * 0.72f)
                close()
            }
            drawPath(leftFin, color = Color(0xFFE53935))
            drawPath(rightFin, color = Color(0xFFB71C1C))
            // Hull
            val hull = Path().apply {
                moveTo(w * 0.5f, h * 0.10f)
                cubicTo(w * 0.68f, h * 0.28f, w * 0.68f, h * 0.58f, w * 0.62f, h * 0.74f)
                lineTo(w * 0.38f, h * 0.74f)
                cubicTo(w * 0.32f, h * 0.58f, w * 0.32f, h * 0.28f, w * 0.5f, h * 0.10f)
                close()
            }
            drawPath(hull, brush = Brush.horizontalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFFEBEE), Color(0xFFFF8A80))))
            // Nose cone
            val nose = Path().apply {
                moveTo(w * 0.5f, h * 0.10f)
                quadraticTo(w * 0.60f, h * 0.20f, w * 0.62f, h * 0.30f)
                lineTo(w * 0.38f, h * 0.30f)
                quadraticTo(w * 0.40f, h * 0.20f, w * 0.5f, h * 0.10f)
                close()
            }
            drawPath(nose, brush = Brush.verticalGradient(listOf(Color(0xFFFF5252), Color(0xFFB71C1C))))
            // Window
            drawCircle(GoldPrimary, radius = w * 0.10f, center = Offset(w * 0.5f, h * 0.48f))
            drawCircle(CyanGlow, radius = w * 0.068f, center = Offset(w * 0.5f, h * 0.48f))
        }
    }
}

/** Category 5: Glossy 3D Playing Cards & Casino Table icon. */
@Composable
fun CasinoCardsIcon3D(modifier: Modifier = Modifier.size(32.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Green felt base arc
        drawOval(
            brush = Brush.verticalGradient(listOf(EmeraldAccent, EmeraldDeep)),
            topLeft = Offset(w * 0.06f, h * 0.62f),
            size = Size(w * 0.88f, h * 0.30f),
        )
        // Left card
        rotate(degrees = -16f, pivot = Offset(w * 0.38f, h * 0.52f)) {
            drawRoundRect(
                color = Color(0xFFF5F5F5),
                topLeft = Offset(w * 0.22f, h * 0.16f),
                size = Size(w * 0.38f, h * 0.56f),
                cornerRadius = CornerRadius(w * 0.08f),
            )
            drawRoundRect(
                color = Color(0xFFD32F2F),
                topLeft = Offset(w * 0.22f, h * 0.16f),
                size = Size(w * 0.38f, h * 0.56f),
                cornerRadius = CornerRadius(w * 0.08f),
                style = Stroke(width = 2f),
            )
            drawCircle(Color(0xFFD32F2F), radius = w * 0.07f, center = Offset(w * 0.41f, h * 0.44f))
        }
        // Right card
        rotate(degrees = 14f, pivot = Offset(w * 0.62f, h * 0.52f)) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE0E7FF))),
                topLeft = Offset(w * 0.42f, h * 0.16f),
                size = Size(w * 0.38f, h * 0.56f),
                cornerRadius = CornerRadius(w * 0.08f),
            )
            drawRoundRect(
                color = GoldPrimary,
                topLeft = Offset(w * 0.42f, h * 0.16f),
                size = Size(w * 0.38f, h * 0.56f),
                cornerRadius = CornerRadius(w * 0.08f),
                style = Stroke(width = 2.5f),
            )
            val diamond = Path().apply {
                moveTo(w * 0.61f, h * 0.32f)
                lineTo(w * 0.69f, h * 0.44f)
                lineTo(w * 0.61f, h * 0.56f)
                lineTo(w * 0.53f, h * 0.44f)
                close()
            }
            drawPath(diamond, color = Color(0xFF1A237E))
        }
    }
}

/** Bottom Nav 1: Glossy 3D Gold Bank icon. */
@Composable
fun Bank3DIcon(modifier: Modifier = Modifier.size(34.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val roof = Path().apply {
            moveTo(w * 0.5f, h * 0.10f)
            lineTo(w * 0.08f, h * 0.36f)
            lineTo(w * 0.92f, h * 0.36f)
            close()
        }
        drawPath(roof, brush = Brush.verticalGradient(listOf(GoldBright, GoldPrimary, GoldDeep)))
        drawPath(roof, color = Color(0xFF5D3A00), style = Stroke(width = 1.8f))
        // 3 columns
        listOf(0.20f, 0.43f, 0.66f).forEach { leftFrac ->
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(GoldBright, Color(0xFFFFE082), GoldDeep)),
                topLeft = Offset(w * leftFrac, h * 0.40f),
                size = Size(w * 0.14f, h * 0.36f),
                cornerRadius = CornerRadius(w * 0.03f),
            )
        }
        // Steps base
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(GoldBright, GoldDeep)),
            topLeft = Offset(w * 0.10f, h * 0.77f),
            size = Size(w * 0.80f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.04f),
        )
    }
}

/** Bottom Nav 2: Glossy 3D Slot Machine icon. */
@Composable
fun SlotMachine3DIcon(modifier: Modifier = Modifier.size(34.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Side lever
        drawLine(
            color = GoldPrimary,
            start = Offset(w * 0.84f, h * 0.60f),
            end = Offset(w * 0.92f, h * 0.28f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round,
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFF8A80), Color(0xFFD50000))),
            radius = w * 0.09f,
            center = Offset(w * 0.92f, h * 0.24f),
        )
        // Machine body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE53935), Color(0xFF8E0000))),
            topLeft = Offset(w * 0.10f, h * 0.16f),
            size = Size(w * 0.72f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.14f),
        )
        drawRoundRect(
            color = GoldBright,
            topLeft = Offset(w * 0.10f, h * 0.16f),
            size = Size(w * 0.72f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.14f),
            style = Stroke(width = 2.5f),
        )
        // Reels window
        drawRoundRect(
            color = Color(0xFF1A0F24),
            topLeft = Offset(w * 0.19f, h * 0.34f),
            size = Size(w * 0.54f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.06f),
        )
        listOf(0.22f, 0.39f, 0.56f).forEach { rx ->
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFECB3))),
                topLeft = Offset(w * rx, h * 0.38f),
                size = Size(w * 0.14f, h * 0.22f),
                cornerRadius = CornerRadius(w * 0.03f),
            )
            drawCircle(Color(0xFFE53935), radius = w * 0.032f, center = Offset(w * (rx + 0.07f), h * 0.49f))
        }
        // Top bulb bar
        drawCircle(GoldBright, radius = w * 0.05f, center = Offset(w * 0.46f, h * 0.25f))
        drawCircle(CyanGlow, radius = w * 0.04f, center = Offset(w * 0.28f, h * 0.25f))
        drawCircle(CyanGlow, radius = w * 0.04f, center = Offset(w * 0.64f, h * 0.25f))
    }
}

/** Bottom Nav 3: Colorful 3D Lucky Wheel icon. */
@Composable
fun LuckyWheel3DIcon(modifier: Modifier = Modifier.size(38.dp)) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.44f
        val colors = listOf(
            Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFF00C853),
            Color(0xFFFFB300), Color(0xFF8E24AA), Color(0xFF00ACC1),
        )
        val sweep = 360f / colors.size
        drawCircle(brush = Brush.linearGradient(listOf(GoldBright, GoldDeep)), radius = r * 1.12f, center = c)
        colors.forEachIndexed { i, col ->
            drawArc(
                color = col,
                startAngle = i * sweep - 90f,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset(c.x - r * 0.94f, c.y - r * 0.94f),
                size = Size(r * 1.88f, r * 1.88f),
            )
        }
        drawCircle(GoldBright, radius = r * 0.28f, center = c)
        drawCircle(Color(0xFF5D3A00), radius = r * 0.28f, center = c, style = Stroke(width = 1.8f))
        // Top pointer
        val ptr = Path().apply {
            moveTo(c.x, c.y - r * 0.72f)
            lineTo(c.x - r * 0.20f, c.y - r * 1.24f)
            lineTo(c.x + r * 0.20f, c.y - r * 1.24f)
            close()
        }
        drawPath(ptr, color = GoldBright)
        drawPath(ptr, color = Color(0xFF5D3A00), style = Stroke(width = 1.5f))
    }
}

/** Bottom Nav 4: Gold Referral / Share Megaphone-Coins 3D icon. */
@Composable
fun Referral3DIcon(modifier: Modifier = Modifier.size(34.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Two golden coins orbiting
        drawCircle(
            brush = Brush.radialGradient(listOf(GoldBright, GoldPrimary, GoldDeep)),
            radius = w * 0.22f,
            center = Offset(w * 0.32f, h * 0.56f),
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(GoldBright, GoldPrimary, GoldDeep)),
            radius = w * 0.20f,
            center = Offset(w * 0.68f, h * 0.38f),
        )
        // Curved share arrow
        val arrow = Path().apply {
            moveTo(w * 0.16f, h * 0.76f)
            quadraticTo(w * 0.28f, h * 0.24f, w * 0.78f, h * 0.28f)
        }
        drawPath(arrow, color = CyanGlow, style = Stroke(width = w * 0.10f, cap = StrokeCap.Round))
        val tip = Path().apply {
            moveTo(w * 0.88f, h * 0.29f)
            lineTo(w * 0.66f, h * 0.12f)
            lineTo(w * 0.68f, h * 0.44f)
            close()
        }
        drawPath(tip, color = GoldBright)
    }
}

/** Header/Events: Glossy 3D Purple & Gold Gift Box icon. */
@Composable
fun GiftBox3DIcon(modifier: Modifier = Modifier.size(32.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Box base
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(RoyalPurpleBright, RoyalPurple, Color(0xFF3B0764))),
            topLeft = Offset(w * 0.14f, h * 0.40f),
            size = Size(w * 0.72f, h * 0.48f),
            cornerRadius = CornerRadius(w * 0.10f),
        )
        // Lid
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(JalsaMagenta, RoyalPurple)),
            topLeft = Offset(w * 0.08f, h * 0.26f),
            size = Size(w * 0.84f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.08f),
        )
        // Vertical gold ribbon
        drawRect(
            brush = Brush.horizontalGradient(listOf(GoldDeep, GoldBright, GoldDeep)),
            topLeft = Offset(w * 0.43f, h * 0.26f),
            size = Size(w * 0.14f, h * 0.62f),
        )
        // Bow loops
        drawOval(
            color = GoldBright,
            topLeft = Offset(w * 0.22f, h * 0.08f),
            size = Size(w * 0.28f, h * 0.20f),
            style = Stroke(width = w * 0.07f),
        )
        drawOval(
            color = GoldBright,
            topLeft = Offset(w * 0.50f, h * 0.08f),
            size = Size(w * 0.28f, h * 0.20f),
            style = Stroke(width = w * 0.07f),
        )
    }
}

/** Glossy 3D Green Settings Gear icon. */
@Composable
fun SettingsGear3DIcon(modifier: Modifier = Modifier.size(30.dp)) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.36f
        for (i in 0 until 8) {
            rotate(degrees = i * 45f, pivot = c) {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF81FFB0), EmeraldAccent, EmeraldDeep)),
                    topLeft = Offset(c.x - r * 0.24f, c.y - r * 1.24f),
                    size = Size(r * 0.48f, r * 0.50f),
                    cornerRadius = CornerRadius(r * 0.14f),
                )
            }
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF9AFFBF), EmeraldAccent, EmeraldDeep),
                center = Offset(c.x - r * 0.2f, c.y - r * 0.2f),
                radius = r * 1.3f,
            ),
            radius = r,
            center = c,
        )
        drawCircle(Color(0xFF06281C), radius = r * 0.44f, center = c)
        drawCircle(GoldBright, radius = r * 0.44f, center = c, style = Stroke(width = 2f))
    }
}
