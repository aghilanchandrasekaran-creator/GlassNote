package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class GlassThemePreset(
    val id: String,
    val displayName: String,
    val accentColor: Color,
    val accentGlowColor: Color,
    val borderColor: Color,
    val glassFillColor: Color,
    val badgeTextColor: Color,
    @DrawableRes val widgetBackgroundRes: Int,
) {
    AMBER_STICKY(
        id = "amber_sticky",
        displayName = "Amber Sticky",
        accentColor = Color(0xFFFACC15),
        accentGlowColor = Color(0x33FACC15),
        borderColor = Color(0x99FACC15),
        glassFillColor = Color(0xCC15140F),
        badgeTextColor = Color(0xFF1A1604),
        widgetBackgroundRes = R.drawable.widget_bg_amber,
    ),
    OBSIDIAN(
        id = "obsidian",
        displayName = "Obsidian",
        accentColor = Color(0xFFE2E8F0),
        accentGlowColor = Color(0x24E2E8F0),
        borderColor = Color(0x66CBD5E1),
        glassFillColor = Color(0xCC101319),
        badgeTextColor = Color(0xFF0B0E14),
        widgetBackgroundRes = R.drawable.widget_bg_obsidian,
    ),
    SAGE_MINT(
        id = "sage_mint",
        displayName = "Sage Mint",
        accentColor = Color(0xFF34D399),
        accentGlowColor = Color(0x2E34D399),
        borderColor = Color(0x8C34D399),
        glassFillColor = Color(0xCC0E1614),
        badgeTextColor = Color(0xFF041A12),
        widgetBackgroundRes = R.drawable.widget_bg_mint,
    ),
    LAVENDER(
        id = "lavender",
        displayName = "Lavender",
        accentColor = Color(0xFFA78BFA),
        accentGlowColor = Color(0x2EA78BFA),
        borderColor = Color(0x8CA78BFA),
        glassFillColor = Color(0xCC14111D),
        badgeTextColor = Color(0xFF120926),
        widgetBackgroundRes = R.drawable.widget_bg_lavender,
    ),
    CORAL_BLUSH(
        id = "coral_blush",
        displayName = "Coral Note",
        accentColor = Color(0xFFFB7185),
        accentGlowColor = Color(0x2EFB7185),
        borderColor = Color(0x8CFB7185),
        glassFillColor = Color(0xCC181014),
        badgeTextColor = Color(0xFF26060D),
        widgetBackgroundRes = R.drawable.widget_bg_coral,
    ),
    SKY_FROST(
        id = "sky_frost",
        displayName = "Sky Frost",
        accentColor = Color(0xFF38BDF8),
        accentGlowColor = Color(0x2E38BDF8),
        borderColor = Color(0x8C38BDF8),
        glassFillColor = Color(0xCC0E141C),
        badgeTextColor = Color(0xFF041724),
        widgetBackgroundRes = R.drawable.widget_bg_sky,
    );

    companion object {
        fun fromId(id: String?): GlassThemePreset =
            entries.firstOrNull { it.id == id } ?: AMBER_STICKY
    }
}
