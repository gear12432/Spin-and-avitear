package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SpinWinColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = Color(0xFF1F1600),
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldBright,
    secondary = EmeraldAccent,
    onSecondary = Color(0xFF002415),
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldAccent,
    tertiary = SapphireAccent,
    onTertiary = Color(0xFF001C36),
    tertiaryContainer = SapphireContainer,
    onTertiaryContainer = SapphireAccent,
    background = MidnightBgTop,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceBorder,
    outlineVariant = SurfaceBorder.copy(alpha = 0.55f),
    error = CoralError,
    onError = Color(0xFF2E0404),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SpinWinTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SpinWinColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
