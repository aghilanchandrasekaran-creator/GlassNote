package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.WidgetCornerStyle
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSheenTop
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CustomizeSectionCard(
    selectedTheme: GlassThemePreset,
    widgetTransparency: Int,
    minimizedCornerStyle: WidgetCornerStyle,
    expandedCornerStyle: WidgetCornerStyle,
    strikeoutStyle: StrikeoutStyle,
    onSelectTheme: (GlassThemePreset) -> Unit,
    onSelectTransparency: (Int) -> Unit,
    onSelectMinimizedCornerStyle: (WidgetCornerStyle) -> Unit,
    onSelectExpandedCornerStyle: (WidgetCornerStyle) -> Unit,
    onSelectStrikeoutStyle: (StrikeoutStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    var editingMinimizedCorners by rememberSaveable { mutableStateOf(true) }

    val animatedAccent by animateColorAsState(
        targetValue = selectedTheme.accentColor,
        label = "customize_accent",
    )
    val cardShape = remember { RoundedCornerShape(16.dp) }
    val sheenBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                GlassSheenTop.copy(alpha = 0.08f),
                Color.Transparent,
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(cardShape)
            .background(GlassSurface)
            .background(sheenBrush)
            .border(1.dp, GlassBorderSubtle, cardShape),
    ) {
        // Minimized rectangular box header (tap to expand/collapse)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .clickable { isExpanded = !isExpanded }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("customize_section_toggle"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(animatedAccent.copy(alpha = 0.16f))
                    .border(0.75.dp, animatedAccent.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = animatedAccent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            ) {
                Text(
                    text = "Customize",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${selectedTheme.displayName} • ${widgetTransparency}% Transparent • ${strikeoutStyle.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = animatedAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (isExpanded) "Collapse customize" else "Expand customize",
                tint = TextSecondary,
                modifier = Modifier.size(22.dp),
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 18.dp),
            ) {
                // 1. Color Theme (app icon updates cleanly on app exit)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.customize_color_theme),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    )
                    Text(
                        text = "Icon color syncs",
                        style = MaterialTheme.typography.labelSmall,
                        color = animatedAccent,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ThemePresetStrip(
                    selectedTheme = selectedTheme,
                    onSelectTheme = onSelectTheme,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                )

                Spacer(modifier = Modifier.height(18.dp))

                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    // 2. Home Screen Widget Transparency
                    WidgetTransparencyControl(
                        transparencyPercent = widgetTransparency,
                        accentColor = animatedAccent,
                        onSelectTransparency = onSelectTransparency,
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // 3. Edge Sharpness (label above full-width 50/50 segmented bar)
                    Text(
                        text = stringResource(R.string.customize_edge_sharpness),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x14FFFFFF))
                            .border(0.75.dp, GlassBorderSubtle, RoundedCornerShape(12.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CornerTargetTab(
                            label = "Minimized",
                            selected = editingMinimizedCorners,
                            accentColor = animatedAccent,
                            onClick = { editingMinimizedCorners = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("corner_target_minimized"),
                        )
                        CornerTargetTab(
                            label = "Maximized",
                            selected = !editingMinimizedCorners,
                            accentColor = animatedAccent,
                            onClick = { editingMinimizedCorners = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("corner_target_maximized"),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    val activeCornerStyle = if (editingMinimizedCorners) {
                        minimizedCornerStyle
                    } else {
                        expandedCornerStyle
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        WidgetCornerStyle.entries.forEach { corner ->
                            CornerStylePill(
                                cornerStyle = corner,
                                isSelected = corner == activeCornerStyle,
                                accentColor = animatedAccent,
                                onClick = {
                                    if (editingMinimizedCorners) {
                                        onSelectMinimizedCornerStyle(corner)
                                    } else {
                                        onSelectExpandedCornerStyle(corner)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 4. Strikeout Style (Regular / Squiggly / Zig-Zag)
                    Text(
                        text = stringResource(R.string.customize_strikeout_style),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StrikeoutStyle.entries.forEach { strike ->
                            StrikeoutStylePill(
                                strikeStyle = strike,
                                isSelected = strike == strikeoutStyle,
                                accentColor = animatedAccent,
                                onClick = { onSelectStrikeoutStyle(strike) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetTransparencyControl(
    transparencyPercent: Int,
    accentColor: Color,
    onSelectTransparency: (Int) -> Unit,
) {
    var sliderPosition by remember(transparencyPercent) {
        mutableFloatStateOf(transparencyPercent.toFloat())
    }
    var lastCommittedStep by remember(transparencyPercent) {
        mutableIntStateOf(((transparencyPercent + 5) / 10) * 10)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.customize_transparency),
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(accentColor.copy(alpha = 0.16f))
                .border(0.75.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Text(
                text = "${lastCommittedStep}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }

    Spacer(modifier = Modifier.height(4.dp))

    Slider(
        value = sliderPosition,
        onValueChange = { raw ->
            sliderPosition = raw
            val snapped = ((raw / 10f).roundToInt() * 10).coerceIn(0, 100)
            if (snapped != lastCommittedStep) {
                lastCommittedStep = snapped
                onSelectTransparency(snapped)
            }
        },
        valueRange = 0f..100f,
        steps = 9,
        colors = SliderDefaults.colors(
            thumbColor = accentColor,
            activeTrackColor = accentColor,
            inactiveTrackColor = Color(0x28FFFFFF),
            activeTickColor = Color.Transparent,
            inactiveTickColor = Color(0x40FFFFFF),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("transparency_slider"),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "Solid",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            maxLines = 1,
        )
        Text(
            text = "Frosted",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            maxLines = 1,
        )
        Text(
            text = "Clear",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            maxLines = 1,
        )
    }
}

@Composable
fun ThemePresetStrip(
    selectedTheme: GlassThemePreset,
    onSelectTheme: (GlassThemePreset) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
) {
    val pillShape = remember { RoundedCornerShape(16.dp) }
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(
            items = GlassThemePreset.entries,
            key = { it.id },
        ) { preset ->
            val isSelected = preset == selectedTheme
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.03f else 1f,
                animationSpec = spring(dampingRatio = 0.7f),
                label = "theme_pill_scale",
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) preset.accentColor else GlassBorderSubtle,
                label = "theme_pill_border",
            )

            Row(
                modifier = Modifier
                    .scale(scale)
                    .height(48.dp)
                    .clip(pillShape)
                    .background(if (isSelected) preset.accentColor.copy(alpha = 0.14f) else Color(0x12FFFFFF))
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = borderColor,
                        shape = pillShape,
                    )
                    .clickable { onSelectTheme(preset) }
                    .padding(horizontal = 14.dp)
                    .testTag("theme_preset_${preset.id}"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(preset.accentColor),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = preset.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) TextPrimary else TextSecondary,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun CornerTargetTab(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) accentColor.copy(alpha = 0.22f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) accentColor else TextMuted,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CornerStylePill(
    cornerStyle: WidgetCornerStyle,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pillRadius by animateDpAsState(
        targetValue = (cornerStyle.outerCornerDp / 2f).coerceIn(3.dp, 12.dp),
        label = "corner_pill_preview",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else GlassBorderSubtle,
        label = "corner_pill_border",
    )
    val pillShape = remember { RoundedCornerShape(12.dp) }

    Column(
        modifier = modifier
            .height(54.dp)
            .clip(pillShape)
            .background(if (isSelected) accentColor.copy(alpha = 0.14f) else Color(0x10FFFFFF))
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, pillShape)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag("corner_style_${cornerStyle.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .border(
                    width = 1.6.dp,
                    color = if (isSelected) accentColor else TextSecondary,
                    shape = RoundedCornerShape(pillRadius),
                ),
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = cornerStyle.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) TextPrimary else TextSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StrikeoutStylePill(
    strikeStyle: StrikeoutStyle,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else GlassBorderSubtle,
        label = "strike_pill_border",
    )
    val strokeColor = if (isSelected) accentColor else TextSecondary
    val pillShape = remember { RoundedCornerShape(12.dp) }

    Column(
        modifier = modifier
            .height(56.dp)
            .clip(pillShape)
            .background(if (isSelected) accentColor.copy(alpha = 0.14f) else Color(0x10FFFFFF))
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, pillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 7.dp)
            .testTag("strikeout_style_${strikeStyle.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .height(14.dp)
                .drawWithCache {
                    val midY = size.height / 2f
                    val strokeWidthPx = 1.8.dp.toPx()
                    val cachedPath = when (strikeStyle) {
                        StrikeoutStyle.REGULAR -> null
                        StrikeoutStyle.SQUIGGLY -> Path().apply {
                            val waveLength = 8.dp.toPx()
                            val amp = 2.6.dp.toPx()
                            moveTo(0f, midY)
                            var x = 2f
                            while (x <= size.width) {
                                lineTo(x, midY + sin((x / waveLength) * 2f * PI.toFloat()) * amp)
                                x += 2f
                            }
                        }
                        StrikeoutStyle.ZIGZAG -> Path().apply {
                            val step = 4.5.dp.toPx()
                            val amp = 2.8.dp.toPx()
                            moveTo(0f, midY)
                            var x = step
                            var up = true
                            while (x <= size.width) {
                                lineTo(x, if (up) midY - amp else midY + amp)
                                up = !up
                                x += step
                            }
                        }
                    }
                    onDrawBehind {
                        if (cachedPath == null) {
                            drawLine(
                                color = strokeColor,
                                start = Offset(0f, midY),
                                end = Offset(size.width, midY),
                                strokeWidth = strokeWidthPx,
                                cap = StrokeCap.Round,
                            )
                        } else {
                            drawPath(
                                path = cachedPath,
                                color = strokeColor,
                                style = Stroke(
                                    width = strokeWidthPx,
                                    cap = StrokeCap.Round,
                                    join = if (strikeStyle == StrikeoutStyle.SQUIGGLY) {
                                        StrokeJoin.Round
                                    } else {
                                        StrokeJoin.Miter
                                    },
                                ),
                            )
                        }
                    }
                },
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = strikeStyle.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) TextPrimary else TextSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
