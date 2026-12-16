package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

enum class WidgetCornerStyle(
    val id: String,
    val displayName: String,
    val outerCornerDp: Dp,
    val innerCornerDp: Dp,
) {
    SHARP(
        id = "sharp",
        displayName = "Sharp",
        outerCornerDp = 4.dp,
        innerCornerDp = 3.dp,
    ),
    CRISP(
        id = "crisp",
        displayName = "Crisp",
        outerCornerDp = 11.dp,
        innerCornerDp = 8.dp,
    ),
    SOFT(
        id = "soft",
        displayName = "Soft",
        outerCornerDp = 18.dp,
        innerCornerDp = 13.dp,
    ),
    ROUND(
        id = "round",
        displayName = "Round",
        outerCornerDp = 26.dp,
        innerCornerDp = 17.dp,
    );

    companion object {
        fun fromId(id: String?): WidgetCornerStyle =
            entries.firstOrNull { it.id == id } ?: ROUND
    }
}

enum class StrikeoutStyle(
    val id: String,
    val displayName: String,
) {
    REGULAR(
        id = "regular",
        displayName = "Regular",
    ),
    SQUIGGLY(
        id = "squiggly",
        displayName = "Squiggly",
    ),
    ZIGZAG(
        id = "zigzag",
        displayName = "Zig-Zag",
    );

    companion object {
        fun fromId(id: String?): StrikeoutStyle =
            entries.firstOrNull { it.id == id } ?: REGULAR
    }
}

enum class GlassThemePreset(
    val id: String,
    val displayName: String,
    val accentColor: Color,
    val lightAccentColor: Color,
    val accentGlowColor: Color,
    val borderColor: Color,
    val glassFillColor: Color,
    val badgeTextColor: Color,
    val launcherAliasClassName: String,
    @DrawableRes private val bgSharpRes: Int,
    @DrawableRes private val bgCrispRes: Int,
    @DrawableRes private val bgSoftRes: Int,
    @DrawableRes private val bgRoundRes: Int,
) {
    AMBER_STICKY(
        id = "amber_sticky",
        displayName = "Amber Sticky",
        accentColor = Color(0xFFFACC15),
        lightAccentColor = Color(0xFFD97706),
        accentGlowColor = Color(0x33FACC15),
        borderColor = Color(0x99FACC15),
        glassFillColor = Color(0xFF0E131B),
        badgeTextColor = Color(0xFF1A1604),
        launcherAliasClassName = "com.example.LauncherAmberSticky",
        bgSharpRes = R.drawable.widget_bg_amber_sharp,
        bgCrispRes = R.drawable.widget_bg_amber_crisp,
        bgSoftRes = R.drawable.widget_bg_amber_soft,
        bgRoundRes = R.drawable.widget_bg_amber_round,
    ),
    OBSIDIAN(
        id = "obsidian",
        displayName = "Obsidian",
        accentColor = Color(0xFFE2E8F0),
        lightAccentColor = Color(0xFF334155),
        accentGlowColor = Color(0x24E2E8F0),
        borderColor = Color(0x66CBD5E1),
        glassFillColor = Color(0xFF0E131B),
        badgeTextColor = Color(0xFF0B0E14),
        launcherAliasClassName = "com.example.LauncherObsidian",
        bgSharpRes = R.drawable.widget_bg_obsidian_sharp,
        bgCrispRes = R.drawable.widget_bg_obsidian_crisp,
        bgSoftRes = R.drawable.widget_bg_obsidian_soft,
        bgRoundRes = R.drawable.widget_bg_obsidian_round,
    ),
    SAGE_MINT(
        id = "sage_mint",
        displayName = "Sage Mint",
        accentColor = Color(0xFF34D399),
        lightAccentColor = Color(0xFF059669),
        accentGlowColor = Color(0x2E34D399),
        borderColor = Color(0x8C34D399),
        glassFillColor = Color(0xFF0E131B),
        badgeTextColor = Color(0xFF041A12),
        launcherAliasClassName = "com.example.LauncherSageMint",
        bgSharpRes = R.drawable.widget_bg_mint_sharp,
        bgCrispRes = R.drawable.widget_bg_mint_crisp,
        bgSoftRes = R.drawable.widget_bg_mint_soft,
        bgRoundRes = R.drawable.widget_bg_mint_round,
    ),
    LAVENDER(
        id = "lavender",
        displayName = "Lavender",
        accentColor = Color(0xFFA78BFA),
        lightAccentColor = Color(0xFF7C3AED),
        accentGlowColor = Color(0x2EA78BFA),
        borderColor = Color(0x8CA78BFA),
        glassFillColor = Color(0xFF0E131B),
        badgeTextColor = Color(0xFF120926),
        launcherAliasClassName = "com.example.LauncherLavender",
        bgSharpRes = R.drawable.widget_bg_lavender_sharp,
        bgCrispRes = R.drawable.widget_bg_lavender_crisp,
        bgSoftRes = R.drawable.widget_bg_lavender_soft,
        bgRoundRes = R.drawable.widget_bg_lavender_round,
    ),
    CORAL_BLUSH(
        id = "coral_blush",
        displayName = "Coral Note",
        accentColor = Color(0xFFFB7185),
        lightAccentColor = Color(0xFFE11D48),
        accentGlowColor = Color(0x2EFB7185),
        borderColor = Color(0x8CFB7185),
        glassFillColor = Color(0xFF0E131B),
        badgeTextColor = Color(0xFF26060D),
        launcherAliasClassName = "com.example.LauncherCoralNote",
        bgSharpRes = R.drawable.widget_bg_coral_sharp,
        bgCrispRes = R.drawable.widget_bg_coral_crisp,
        bgSoftRes = R.drawable.widget_bg_coral_soft,
        bgRoundRes = R.drawable.widget_bg_coral_round,
    ),
    SKY_FROST(
        id = "sky_frost",
        displayName = "Sky Frost",
        accentColor = Color(0xFF38BDF8),
        lightAccentColor = Color(0xFF0284C7),
        accentGlowColor = Color(0x2E38BDF8),
        borderColor = Color(0x8C38BDF8),
        glassFillColor = Color(0xFF0E131B),
        badgeTextColor = Color(0xFF041724),
        launcherAliasClassName = "com.example.LauncherSkyFrost",
        bgSharpRes = R.drawable.widget_bg_sky_sharp,
        bgCrispRes = R.drawable.widget_bg_sky_crisp,
        bgSoftRes = R.drawable.widget_bg_sky_soft,
        bgRoundRes = R.drawable.widget_bg_sky_round,
    ),
    CRIMSON_EMBER(
        id = "crimson_ember",
        displayName = "Crimson",
        accentColor = Color(0xFFEF4444),
        lightAccentColor = Color(0xFFDC2626),
        accentGlowColor = Color(0x33EF4444),
        borderColor = Color(0x99EF4444),
        glassFillColor = Color(0xFF0E131B),
        badgeTextColor = Color(0xFF280505),
        launcherAliasClassName = "com.example.LauncherCrimson",
        bgSharpRes = R.drawable.widget_bg_crimson_sharp,
        bgCrispRes = R.drawable.widget_bg_crimson_crisp,
        bgSoftRes = R.drawable.widget_bg_crimson_soft,
        bgRoundRes = R.drawable.widget_bg_crimson_round,
    ),
    TANGERINE(
        id = "tangerine",
        displayName = "Tangerine",
        accentColor = Color(0xFFFB923C),
        lightAccentColor = Color(0xFFEA580C),
        accentGlowColor = Color(0x33FB923C),
        borderColor = Color(0x99FB923C),
        glassFillColor = Color(0xFF0E131B),
        badgeTextColor = Color(0xFF261103),
        launcherAliasClassName = "com.example.LauncherTangerine",
        bgSharpRes = R.drawable.widget_bg_tangerine_sharp,
        bgCrispRes = R.drawable.widget_bg_tangerine_crisp,
        bgSoftRes = R.drawable.widget_bg_tangerine_soft,
        bgRoundRes = R.drawable.widget_bg_tangerine_round,
    ),
    AQUA_TEAL(
        id = "aqua_teal",
        displayName = "Aqua Teal",
        accentColor = Color(0xFF2DD4BF),
        lightAccentColor = Color(0xFF0D9488),
        accentGlowColor = Color(0x2E2DD4BF),
        borderColor = Color(0x992DD4BF),
        glassFillColor = Color(0xFF0E131B),
        badgeTextColor = Color(0xFF031A18),
        launcherAliasClassName = "com.example.LauncherAquaTeal",
        bgSharpRes = R.drawable.widget_bg_teal_sharp,
        bgCrispRes = R.drawable.widget_bg_teal_crisp,
        bgSoftRes = R.drawable.widget_bg_teal_soft,
        bgRoundRes = R.drawable.widget_bg_teal_round,
    ),
    ORCHID_PINK(
        id = "orchid_pink",
        displayName = "Orchid",
        accentColor = Color(0xFFF472B6),
        lightAccentColor = Color(0xFFDB2777),
        accentGlowColor = Color(0x2EF472B6),
        borderColor = Color(0x99F472B6),
        glassFillColor = Color(0xFF0E131B),
        badgeTextColor = Color(0xFF260517),
        launcherAliasClassName = "com.example.LauncherOrchid",
        bgSharpRes = R.drawable.widget_bg_orchid_sharp,
        bgCrispRes = R.drawable.widget_bg_orchid_crisp,
        bgSoftRes = R.drawable.widget_bg_orchid_soft,
        bgRoundRes = R.drawable.widget_bg_orchid_round,
    );

    fun accentColor(isLightMode: Boolean): Color =
        if (isLightMode) lightAccentColor else accentColor

    fun accentGlowColor(isLightMode: Boolean): Color =
        if (isLightMode) lightAccentColor.copy(alpha = 0.16f) else accentGlowColor

    fun borderColor(isLightMode: Boolean): Color =
        if (isLightMode) lightAccentColor.copy(alpha = 0.45f) else borderColor

    fun glassFillColor(isLightMode: Boolean): Color =
        if (isLightMode) Color(0xFFFDFEFF) else glassFillColor

    fun badgeTextColor(isLightMode: Boolean): Color =
        if (isLightMode) Color(0xFFFFFFFF) else badgeTextColor

    @DrawableRes
    fun widgetFrameRes(cornerStyle: WidgetCornerStyle): Int = when (cornerStyle) {
        WidgetCornerStyle.SHARP -> bgSharpRes
        WidgetCornerStyle.CRISP -> bgCrispRes
        WidgetCornerStyle.SOFT -> bgSoftRes
        WidgetCornerStyle.ROUND -> bgRoundRes
    }

    companion object {
        fun fromId(id: String?): GlassThemePreset =
            entries.firstOrNull { it.id == id } ?: AMBER_STICKY

        @DrawableRes
        fun widgetFillRes(
            cornerStyle: WidgetCornerStyle,
            transparencyPercent: Int,
            isLightMode: Boolean = false,
        ): Int {
            val step = ((transparencyPercent.coerceIn(0, 100) + 5) / 10) * 10
            if (isLightMode) {
                return when (cornerStyle) {
                    WidgetCornerStyle.SHARP -> when (step) {
                        0 -> R.drawable.widget_fill_light_sharp_t0
                        10 -> R.drawable.widget_fill_light_sharp_t10
                        20 -> R.drawable.widget_fill_light_sharp_t20
                        30 -> R.drawable.widget_fill_light_sharp_t30
                        40 -> R.drawable.widget_fill_light_sharp_t40
                        50 -> R.drawable.widget_fill_light_sharp_t50
                        60 -> R.drawable.widget_fill_light_sharp_t60
                        70 -> R.drawable.widget_fill_light_sharp_t70
                        80 -> R.drawable.widget_fill_light_sharp_t80
                        90 -> R.drawable.widget_fill_light_sharp_t90
                        else -> R.drawable.widget_fill_light_sharp_t100
                    }
                    WidgetCornerStyle.CRISP -> when (step) {
                        0 -> R.drawable.widget_fill_light_crisp_t0
                        10 -> R.drawable.widget_fill_light_crisp_t10
                        20 -> R.drawable.widget_fill_light_crisp_t20
                        30 -> R.drawable.widget_fill_light_crisp_t30
                        40 -> R.drawable.widget_fill_light_crisp_t40
                        50 -> R.drawable.widget_fill_light_crisp_t50
                        60 -> R.drawable.widget_fill_light_crisp_t60
                        70 -> R.drawable.widget_fill_light_crisp_t70
                        80 -> R.drawable.widget_fill_light_crisp_t80
                        90 -> R.drawable.widget_fill_light_crisp_t90
                        else -> R.drawable.widget_fill_light_crisp_t100
                    }
                    WidgetCornerStyle.SOFT -> when (step) {
                        0 -> R.drawable.widget_fill_light_soft_t0
                        10 -> R.drawable.widget_fill_light_soft_t10
                        20 -> R.drawable.widget_fill_light_soft_t20
                        30 -> R.drawable.widget_fill_light_soft_t30
                        40 -> R.drawable.widget_fill_light_soft_t40
                        50 -> R.drawable.widget_fill_light_soft_t50
                        60 -> R.drawable.widget_fill_light_soft_t60
                        70 -> R.drawable.widget_fill_light_soft_t70
                        80 -> R.drawable.widget_fill_light_soft_t80
                        90 -> R.drawable.widget_fill_light_soft_t90
                        else -> R.drawable.widget_fill_light_soft_t100
                    }
                    WidgetCornerStyle.ROUND -> when (step) {
                        0 -> R.drawable.widget_fill_light_round_t0
                        10 -> R.drawable.widget_fill_light_round_t10
                        20 -> R.drawable.widget_fill_light_round_t20
                        30 -> R.drawable.widget_fill_light_round_t30
                        40 -> R.drawable.widget_fill_light_round_t40
                        50 -> R.drawable.widget_fill_light_round_t50
                        60 -> R.drawable.widget_fill_light_round_t60
                        70 -> R.drawable.widget_fill_light_round_t70
                        80 -> R.drawable.widget_fill_light_round_t80
                        90 -> R.drawable.widget_fill_light_round_t90
                        else -> R.drawable.widget_fill_light_round_t100
                    }
                }
            }
            return when (cornerStyle) {
                WidgetCornerStyle.SHARP -> when (step) {
                    0 -> R.drawable.widget_fill_sharp_t0
                    10 -> R.drawable.widget_fill_sharp_t10
                    20 -> R.drawable.widget_fill_sharp_t20
                    30 -> R.drawable.widget_fill_sharp_t30
                    40 -> R.drawable.widget_fill_sharp_t40
                    50 -> R.drawable.widget_fill_sharp_t50
                    60 -> R.drawable.widget_fill_sharp_t60
                    70 -> R.drawable.widget_fill_sharp_t70
                    80 -> R.drawable.widget_fill_sharp_t80
                    90 -> R.drawable.widget_fill_sharp_t90
                    else -> R.drawable.widget_fill_sharp_t100
                }
                WidgetCornerStyle.CRISP -> when (step) {
                    0 -> R.drawable.widget_fill_crisp_t0
                    10 -> R.drawable.widget_fill_crisp_t10
                    20 -> R.drawable.widget_fill_crisp_t20
                    30 -> R.drawable.widget_fill_crisp_t30
                    40 -> R.drawable.widget_fill_crisp_t40
                    50 -> R.drawable.widget_fill_crisp_t50
                    60 -> R.drawable.widget_fill_crisp_t60
                    70 -> R.drawable.widget_fill_crisp_t70
                    80 -> R.drawable.widget_fill_crisp_t80
                    90 -> R.drawable.widget_fill_crisp_t90
                    else -> R.drawable.widget_fill_crisp_t100
                }
                WidgetCornerStyle.SOFT -> when (step) {
                    0 -> R.drawable.widget_fill_soft_t0
                    10 -> R.drawable.widget_fill_soft_t10
                    20 -> R.drawable.widget_fill_soft_t20
                    30 -> R.drawable.widget_fill_soft_t30
                    40 -> R.drawable.widget_fill_soft_t40
                    50 -> R.drawable.widget_fill_soft_t50
                    60 -> R.drawable.widget_fill_soft_t60
                    70 -> R.drawable.widget_fill_soft_t70
                    80 -> R.drawable.widget_fill_soft_t80
                    90 -> R.drawable.widget_fill_soft_t90
                    else -> R.drawable.widget_fill_soft_t100
                }
                WidgetCornerStyle.ROUND -> when (step) {
                    0 -> R.drawable.widget_fill_round_t0
                    10 -> R.drawable.widget_fill_round_t10
                    20 -> R.drawable.widget_fill_round_t20
                    30 -> R.drawable.widget_fill_round_t30
                    40 -> R.drawable.widget_fill_round_t40
                    50 -> R.drawable.widget_fill_round_t50
                    60 -> R.drawable.widget_fill_round_t60
                    70 -> R.drawable.widget_fill_round_t70
                    80 -> R.drawable.widget_fill_round_t80
                    90 -> R.drawable.widget_fill_round_t90
                    else -> R.drawable.widget_fill_round_t100
                }
            }
        }

        @DrawableRes
        fun widgetItemRes(
            cornerStyle: WidgetCornerStyle,
            isLightMode: Boolean = false,
        ): Int = if (isLightMode) {
            when (cornerStyle) {
                WidgetCornerStyle.SHARP -> R.drawable.widget_item_light_sharp
                WidgetCornerStyle.CRISP -> R.drawable.widget_item_light_crisp
                WidgetCornerStyle.SOFT -> R.drawable.widget_item_light_soft
                WidgetCornerStyle.ROUND -> R.drawable.widget_item_light_round
            }
        } else {
            when (cornerStyle) {
                WidgetCornerStyle.SHARP -> R.drawable.widget_item_obsidian_sharp
                WidgetCornerStyle.CRISP -> R.drawable.widget_item_obsidian_crisp
                WidgetCornerStyle.SOFT -> R.drawable.widget_item_obsidian_soft
                WidgetCornerStyle.ROUND -> R.drawable.widget_item_obsidian_round
            }
        }

        @DrawableRes
        fun widgetAddBarRes(
            cornerStyle: WidgetCornerStyle,
            isLightMode: Boolean = false,
        ): Int = if (isLightMode) {
            when (cornerStyle) {
                WidgetCornerStyle.SHARP -> R.drawable.widget_add_light_sharp
                WidgetCornerStyle.CRISP -> R.drawable.widget_add_light_crisp
                WidgetCornerStyle.SOFT -> R.drawable.widget_add_light_soft
                WidgetCornerStyle.ROUND -> R.drawable.widget_add_light_round
            }
        } else {
            when (cornerStyle) {
                WidgetCornerStyle.SHARP -> R.drawable.widget_add_obsidian_sharp
                WidgetCornerStyle.CRISP -> R.drawable.widget_add_obsidian_crisp
                WidgetCornerStyle.SOFT -> R.drawable.widget_add_obsidian_soft
                WidgetCornerStyle.ROUND -> R.drawable.widget_add_obsidian_round
            }
        }

        @DrawableRes
        fun widgetIconPillRes(isLightMode: Boolean = false): Int =
            if (isLightMode) R.drawable.widget_icon_light else R.drawable.widget_icon_obsidian
    }
}
