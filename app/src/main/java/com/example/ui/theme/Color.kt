package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

val ObsidianBackground = Color(0xFF090B10)
val ObsidianSurface = Color(0xFF11141C)
val ObsidianSurfaceVariant = Color(0xFF171B26)
val GlassSurface = Color(0xCC151923)
val GlassBorderSubtle = Color(0x26FFFFFF)
val GlassSheenTop = Color(0x1EFFFFFF)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)
val DangerRose = Color(0xFFFB7185)

@Immutable
data class GlassNotePalette(
    val isLight: Boolean,
    val canvasBackground: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val glassSurface: Color,
    val glassBorderSubtle: Color,
    val glassSheenTop: Color,
    val pillBackground: Color,
    val pillBorder: Color,
    val inactiveSwitchTrack: Color,
    val dockBackground: Color,
    val bannerBackground: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val checkIconOnFill: Color,
    val danger: Color,
)

val DarkGlassPalette = GlassNotePalette(
    isLight = false,
    canvasBackground = Color(0xFF090B10),
    surface = Color(0xFF11141C),
    surfaceVariant = Color(0xFF171B26),
    glassSurface = Color(0xCC151923),
    glassBorderSubtle = Color(0x26FFFFFF),
    glassSheenTop = Color(0x1EFFFFFF),
    pillBackground = Color(0x14FFFFFF),
    pillBorder = Color(0x28FFFFFF),
    inactiveSwitchTrack = Color(0x26FFFFFF),
    dockBackground = Color(0xEB12151E),
    bannerBackground = Color(0xF0111622),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    textMuted = Color(0xFF64748B),
    checkIconOnFill = Color(0xFF0A0C10),
    danger = Color(0xFFFB7185),
)

val LightGlassPalette = GlassNotePalette(
    isLight = true,
    canvasBackground = Color(0xFFF3F6FB),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE7EDF6),
    glassSurface = Color(0xE8FFFFFF),
    glassBorderSubtle = Color(0x1F0F172A),
    glassSheenTop = Color(0xCCFFFFFF),
    pillBackground = Color(0x100F172A),
    pillBorder = Color(0x1F0F172A),
    inactiveSwitchTrack = Color(0x220F172A),
    dockBackground = Color(0xF5FFFFFF),
    bannerBackground = Color(0xF7FFFFFF),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF64748B),
    checkIconOnFill = Color(0xFFFFFFFF),
    danger = Color(0xFFE11D48),
)
