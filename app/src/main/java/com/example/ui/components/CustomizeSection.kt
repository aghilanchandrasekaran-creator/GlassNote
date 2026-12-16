package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.WidgetCornerStyle
import com.example.ui.theme.glass

@Composable
fun CustomizeSectionCard(
    selectedTheme: GlassThemePreset,
    isLightMode: Boolean,
    widgetTransparency: Int,
    minimizedCornerStyle: WidgetCornerStyle,
    expandedCornerStyle: WidgetCornerStyle,
    strikeoutStyle: StrikeoutStyle,
    completionCelebrationEnabled: Boolean,
    strikeoutVibrationEnabled: Boolean,
    completionSoundEnabled: Boolean,
    isScrubbingTransparency: Boolean,
    chromeAlpha: Float,
    onSetLightMode: (Boolean) -> Unit,
    onSelectTheme: (GlassThemePreset) -> Unit,
    onSelectTransparency: (Int) -> Unit,
    onTransparencyScrubChanged: (Boolean, Int) -> Unit,
    onTransparencyBoundsYChanged: (Float) -> Unit,
    onSelectMinimizedCornerStyle: (WidgetCornerStyle) -> Unit,
    onSelectExpandedCornerStyle: (WidgetCornerStyle) -> Unit,
    onSelectStrikeoutStyle: (StrikeoutStyle) -> Unit,
    onToggleCompletionCelebration: (Boolean) -> Unit,
    onToggleStrikeoutVibration: (Boolean) -> Unit,
    onToggleCompletionSound: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    var editingMinimizedCorners by rememberSaveable { mutableStateOf(true) }

    val animatedAccent by animateColorAsState(
        targetValue = selectedTheme.accentColor(isLightMode),
        label = "customize_accent",
    )
    val cardShape = remember { RoundedCornerShape(16.dp) }
    val sheenTopAlpha = if (palette.isLight) 0.55f else 0.08f
    val sheenBrush = Brush.verticalGradient(
        colors = listOf(
            palette.glassSheenTop.copy(alpha = sheenTopAlpha * chromeAlpha),
            Color.Transparent,
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(cardShape)
            .background(palette.glassSurface.copy(alpha = palette.glassSurface.alpha * chromeAlpha))
            .background(sheenBrush)
            .border(
                1.dp,
                palette.glassBorderSubtle.copy(alpha = palette.glassBorderSubtle.alpha * chromeAlpha),
                cardShape,
            ),
    ) {
        // Minimized rectangular box header (tap to expand/collapse)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = chromeAlpha }
                .heightIn(min = 58.dp)
                .clickable(enabled = !isScrubbingTransparency) { isExpanded = !isExpanded }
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
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${if (isLightMode) "Light" else "Dark"} • ${selectedTheme.displayName} • ${widgetTransparency}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = animatedAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (isExpanded) "Collapse customize" else "Expand customize",
                tint = palette.textSecondary,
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
                // 0. Appearance Mode (Dark / Light)
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .graphicsLayer { alpha = chromeAlpha },
                ) {
                    AppearanceModeSelector(
                        isLightMode = isLightMode,
                        accentColor = animatedAccent,
                        onSetLightMode = onSetLightMode,
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 1. Color Theme (app icon updates cleanly on app exit)
                Column(modifier = Modifier.graphicsLayer { alpha = chromeAlpha }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.customize_color_theme),
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textSecondary,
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
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Home Screen Widget Transparency (stays crisp & unshifted during scrub peek)
                Box(modifier = Modifier.padding(horizontal = 6.dp)) {
                    WidgetTransparencyControl(
                        transparencyPercent = widgetTransparency,
                        accentColor = animatedAccent,
                        isScrubbing = isScrubbingTransparency,
                        onScrubStateChanged = onTransparencyScrubChanged,
                        onSelectTransparency = onSelectTransparency,
                        onBoundsYChanged = onTransparencyBoundsYChanged,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .graphicsLayer { alpha = chromeAlpha },
                ) {
                    // 3. Edge Sharpness (label above full-width 50/50 segmented bar)
                    Text(
                        text = stringResource(R.string.customize_edge_sharpness),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.pillBackground)
                            .border(0.75.dp, palette.glassBorderSubtle, RoundedCornerShape(12.dp))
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
                        color = palette.textSecondary,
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

                    Spacer(modifier = Modifier.height(18.dp))

                    val badgeText = selectedTheme.badgeTextColor(isLightMode)

                    // 5. Completion Sound (with mute option)
                    CustomizeToggleRow(
                        icon = if (completionSoundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        title = stringResource(R.string.customize_sound_title),
                        subtitle = stringResource(
                            if (completionSoundEnabled) R.string.customize_sound_subtitle
                            else R.string.customize_sound_muted_subtitle
                        ),
                        enabled = completionSoundEnabled,
                        accentColor = animatedAccent,
                        badgeTextColor = badgeText,
                        switchTestTag = "toggle_completion_sound",
                        onToggle = onToggleCompletionSound,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 6. Strikeout Vibration (independent tactile toggle)
                    CustomizeToggleRow(
                        icon = Icons.Rounded.Vibration,
                        title = stringResource(R.string.customize_vibration_title),
                        subtitle = stringResource(R.string.customize_vibration_subtitle),
                        enabled = strikeoutVibrationEnabled,
                        accentColor = animatedAccent,
                        badgeTextColor = badgeText,
                        switchTestTag = "toggle_strikeout_vibration",
                        onToggle = onToggleStrikeoutVibration,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 7. Completion Celebration (confetti & motivational win note)
                    CustomizeToggleRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = stringResource(R.string.customize_celebration_title),
                        subtitle = stringResource(R.string.customize_celebration_subtitle),
                        enabled = completionCelebrationEnabled,
                        accentColor = animatedAccent,
                        badgeTextColor = badgeText,
                        switchTestTag = "toggle_completion_celebration",
                        onToggle = onToggleCompletionCelebration,
                    )
                }
            }
        }
    }
}
