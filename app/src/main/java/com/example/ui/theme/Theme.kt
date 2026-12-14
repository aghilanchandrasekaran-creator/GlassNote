package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.model.GlassThemePreset

private val GlassNoteShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun GlassNoteTheme(
    activePreset: GlassThemePreset = GlassThemePreset.AMBER_STICKY,
    content: @Composable () -> Unit,
) {
    val colorScheme = darkColorScheme(
        primary = activePreset.accentColor,
        onPrimary = activePreset.badgeTextColor,
        secondary = activePreset.accentColor.copy(alpha = 0.85f),
        onSecondary = activePreset.badgeTextColor,
        background = ObsidianBackground,
        onBackground = TextPrimary,
        surface = ObsidianSurface,
        onSurface = TextPrimary,
        surfaceVariant = ObsidianSurfaceVariant,
        onSurfaceVariant = TextSecondary,
        outline = activePreset.borderColor,
        outlineVariant = GlassBorderSubtle,
        error = DangerRose,
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GlassNoteTypography,
        shapes = GlassNoteShapes,
        content = content,
    )
}
