package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Midnight Obsidian, Emerald Jungle & Gold Casino-Luxe Palette
val MidnightBgTop = Color(0xFF061621)
val MidnightBgMid = Color(0xFF092329)
val MidnightBgBottom = Color(0xFF041118)

val SurfaceCard = Color(0xFF0B2A2B)
val SurfaceCardElevated = Color(0xFF103738)
val SurfaceBorder = Color(0xFF1F6B68)

val GoldPrimary = Color(0xFFFFC845)
val GoldBright = Color(0xFFFFE57F)
val GoldDeep = Color(0xFFC78412)
val GoldContainer = Color(0xFF3A280A)

val EmeraldAccent = Color(0xFF28E07B)
val EmeraldDeep = Color(0xFF0A6C42)
val EmeraldPanelTop = Color(0xFF0E442F)
val EmeraldPanelBottom = Color(0xFF07261A)
val EmeraldContainer = Color(0xFF0C3626)

val CyanGlow = Color(0xFF39E6FF)
val CyanLabel = Color(0xFF7CF0FF)
val TealGlass = Color(0xCC062832)

val RoyalPurple = Color(0xFF6B21A8)
val RoyalPurpleDeep = Color(0xFF2D0A4E)
val RoyalPurpleBright = Color(0xFFC084FC)
val JalsaMagenta = Color(0xFFE040FB)

val AviatorBlueTop = Color(0xFF29B6F6)
val AviatorBlueBottom = Color(0xFF0277BD)
val AviatorRedGlow = Color(0xFFFF3B30)
val AviatorDarkBg = Color(0xFF1C0506)

val NavBrownTop = Color(0xFF3A2310)
val NavBrownBottom = Color(0xFF1B0F06)

val SapphireAccent = Color(0xFF4CA5FF)
val SapphireContainer = Color(0xFF0E2B44)

val CoralError = Color(0xFFFF5E5E)
val BadgeRed = Color(0xFFEF233C)
val BlossomPink = Color(0xFFFF75A0)
val BlossomPinkDeep = Color(0xFFD81B60)

val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFFB3D1D6)
val TextMuted = Color(0xFF6F959C)

// 9 High-Contrast Jewel-Tone Wheel Slice Pairs (Lucky Wheel 1x..9x)
data class WheelSlicePalette(
    val outer: Color,
    val inner: Color,
    val text: Color = Color.White,
)

val WheelSlicePalettes = listOf(
    WheelSlicePalette(outer = Color(0xFFE53935), inner = Color(0xFF9A1B1E)),
    WheelSlicePalette(outer = Color(0xFF1E88E5), inner = Color(0xFF0D47A1)),
    WheelSlicePalette(outer = Color(0xFF00B87C), inner = Color(0xFF006B47)),
    WheelSlicePalette(outer = Color(0xFFFF9800), inner = Color(0xFFC65102)),
    WheelSlicePalette(outer = Color(0xFF8E24AA), inner = Color(0xFF4A148C)),
    WheelSlicePalette(outer = Color(0xFF00ACC1), inner = Color(0xFF006064)),
    WheelSlicePalette(outer = Color(0xFFEC407A), inner = Color(0xFF9C1347)),
    WheelSlicePalette(outer = Color(0xFF3949AB), inner = Color(0xFF1A237E)),
    WheelSlicePalette(outer = Color(0xFFFFCA28), inner = Color(0xFFD68900), text = Color(0xFF1D1402)),
)
