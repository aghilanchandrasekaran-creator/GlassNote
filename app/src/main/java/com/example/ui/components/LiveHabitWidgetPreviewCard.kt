package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.WidgetCornerStyle
import com.example.ui.theme.glass
import com.example.ui.viewmodel.HabitItemUi

@Composable
fun LiveHabitWidgetPreviewCard(
    theme: GlassThemePreset,
    widgetTransparency: Int,
    minimizedCornerStyle: WidgetCornerStyle,
    expandedCornerStyle: WidgetCornerStyle,
    strikeoutStyle: StrikeoutStyle,
    habits: List<HabitItemUi>,
    isMinimized: Boolean,
    celebrationEnabled: Boolean,
    onToggleMinimized: () -> Unit,
    onToggleHabitToday: (Long) -> Unit,
    onSelectHabit: (Long) -> Unit,
    onQuickAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val doneGreen = if (palette.isLight) Color(0xFF16A34A) else Color(0xFF4ADE80)
    val activeCorner = if (isMinimized) minimizedCornerStyle else expandedCornerStyle
    val outerCornerDp by animateDpAsState(
        targetValue = activeCorner.outerCornerDp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "habit_preview_outer_corner",
    )
    val innerCornerDp by animateDpAsState(
        targetValue = activeCorner.innerCornerDp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "habit_preview_inner_corner",
    )

    val targetFillAlpha = ((1f - widgetTransparency.coerceIn(0, 100) / 100f) * 0.96f).coerceIn(0f, 0.96f)
    val animatedFillAlpha by animateFloatAsState(
        targetValue = targetFillAlpha,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "habit_preview_fill_alpha",
    )
    val animatedBorder by animateColorAsState(
        targetValue = theme.borderColor(palette.isLight),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "habit_preview_border",
    )
    val animatedAccent by animateColorAsState(
        targetValue = theme.accentColor(palette.isLight),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "habit_preview_accent",
    )
    val animatedFill = theme.glassFillColor(palette.isLight).copy(alpha = animatedFillAlpha)

    val doneTodayCount = remember(habits) { habits.count { it.isDoneToday } }
    val shape = RoundedCornerShape(outerCornerDp)
    val innerShape = RoundedCornerShape(innerCornerDp)

    val surfaceSheenBrush = remember(animatedAccent) {
        Brush.verticalGradient(
            colors = listOf(
                animatedAccent.copy(alpha = 0.13f),
                Color.Transparent,
            )
        )
    }

    if (isMinimized) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (habits.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(animatedFill)
                        .background(surfaceSheenBrush)
                        .border(width = 1.4.dp, color = animatedBorder, shape = shape)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(24.dp)
                            .clip(CircleShape)
                            .background(animatedAccent),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    ) {
                        Text(
                            text = "No habits yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "TAP + TO CREATE",
                            style = MaterialTheme.typography.labelSmall,
                            color = animatedAccent,
                            maxLines = 1,
                        )
                    }
                    HabitPreviewActionButtons(
                        isMinimized = true,
                        animatedAccent = animatedAccent,
                        onToggleMinimized = onToggleMinimized,
                        onQuickAddClick = onQuickAddClick,
                    )
                }
            } else {
                habits.take(3).forEachIndexed { index, item ->
                    key(item.habit.id) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(animatedFill)
                                .background(surfaceSheenBrush)
                                .border(width = 1.4.dp, color = animatedBorder, shape = shape)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable { onToggleHabitToday(item.habit.id) },
                                contentAlignment = Alignment.Center,
                            ) {
                                AnimatedGlassCheckbox(
                                    checked = item.isDoneToday,
                                    accentColor = doneGreen,
                                    celebrationEnabled = celebrationEnabled,
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelectHabit(item.habit.id) }
                                    .horizontalScroll(rememberScrollState())
                                    .padding(start = 2.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            ) {
                                StrikeoutTaskTitle(
                                    text = item.habit.title,
                                    isCompleted = item.isDoneToday,
                                    strikeoutStyle = strikeoutStyle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (item.isDoneToday) palette.textMuted else palette.textPrimary,
                                    strikeColor = doneGreen,
                                    celebrationEnabled = celebrationEnabled,
                                )
                            }
                            if (item.currentStreak > 0) {
                                Text(
                                    text = "${item.currentStreak}d",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (item.isDoneToday) doneGreen else animatedAccent,
                                    modifier = Modifier.padding(end = 6.dp),
                                )
                            }
                            if (index == 0) {
                                HabitPreviewActionButtons(
                                    isMinimized = true,
                                    animatedAccent = animatedAccent,
                                    onToggleMinimized = onToggleMinimized,
                                    onQuickAddClick = onQuickAddClick,
                                )
                            }
                        }
                    }
                }
                if (habits.size > 3) {
                    Text(
                        text = "+${habits.size - 3} more stacked bars on home screen",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted,
                        modifier = Modifier.padding(start = 10.dp),
                    )
                }
            }
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(animatedFill)
            .background(surfaceSheenBrush)
            .border(width = 1.4.dp, color = animatedBorder, shape = shape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(innerShape)
                    .background(palette.pillBackground)
                    .border(
                        width = 0.75.dp,
                        color = animatedBorder.copy(alpha = 0.55f),
                        shape = innerShape,
                    )
                    .clickable(onClick = onQuickAddClick)
                    .padding(horizontal = 12.dp)
                    .testTag("habit_preview_quick_add_button"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ui_add),
                    contentDescription = stringResource(R.string.cd_add_habit),
                    tint = animatedAccent,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "New habit…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (habits.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$doneTodayCount/${habits.size} TODAY",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (doneTodayCount == habits.size) doneGreen else animatedAccent,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onToggleMinimized)
                    .testTag("habit_preview_minimize_toggle"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(palette.pillBackground)
                        .border(
                            width = 0.85.dp,
                            color = palette.pillBorder,
                            shape = RoundedCornerShape(11.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ui_expand_less),
                        contentDescription = stringResource(R.string.cd_minimize_widget),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }

        Column(modifier = Modifier.padding(top = 12.dp)) {
            if (habits.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(innerShape)
                        .background(palette.pillBackground)
                        .border(
                            width = 0.85.dp,
                            color = palette.pillBorder,
                            shape = innerShape,
                        )
                        .clickable(onClick = onQuickAddClick)
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Tap above to create your first daily habit widget row",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    habits.take(3).forEach { item ->
                        key(item.habit.id) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(innerShape)
                                    .background(palette.pillBackground)
                                    .border(
                                        width = 0.85.dp,
                                        color = palette.pillBorder,
                                        shape = innerShape,
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .clickable { onToggleHabitToday(item.habit.id) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AnimatedGlassCheckbox(
                                        checked = item.isDoneToday,
                                        accentColor = doneGreen,
                                        celebrationEnabled = celebrationEnabled,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onSelectHabit(item.habit.id) }
                                        .horizontalScroll(rememberScrollState())
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                ) {
                                    StrikeoutTaskTitle(
                                        text = item.habit.title,
                                        isCompleted = item.isDoneToday,
                                        strikeoutStyle = strikeoutStyle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (item.isDoneToday) palette.textMuted else palette.textPrimary,
                                        strikeColor = doneGreen,
                                        celebrationEnabled = celebrationEnabled,
                                    )
                                }
                                if (item.currentStreak > 0) {
                                    Text(
                                        text = "${item.currentStreak}d",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (item.isDoneToday) doneGreen else animatedAccent,
                                        modifier = Modifier.padding(end = 10.dp),
                                    )
                                }
                            }
                        }
                    }
                    if (habits.size > 3) {
                        Text(
                            text = "+${habits.size - 3} more scrollable on home screen",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted,
                            modifier = Modifier.padding(start = 6.dp, top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitPreviewActionButtons(
    isMinimized: Boolean,
    animatedAccent: Color,
    onToggleMinimized: () -> Unit,
    onQuickAddClick: () -> Unit,
) {
    val palette = MaterialTheme.glass
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleMinimized)
                .testTag("habit_preview_minimize_toggle"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(palette.pillBackground)
                    .border(
                        width = 0.85.dp,
                        color = palette.pillBorder,
                        shape = RoundedCornerShape(11.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(
                        if (isMinimized) R.drawable.ic_ui_expand_more else R.drawable.ic_ui_expand_less
                    ),
                    contentDescription = stringResource(
                        if (isMinimized) R.string.cd_maximize_widget else R.string.cd_minimize_widget
                    ),
                    tint = palette.textPrimary,
                    modifier = Modifier.size(19.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onQuickAddClick)
                .testTag("habit_preview_quick_add_button"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(animatedAccent.copy(alpha = 0.18f))
                    .border(
                        width = 0.85.dp,
                        color = animatedAccent.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(11.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ui_add),
                    contentDescription = stringResource(R.string.cd_add_habit),
                    tint = animatedAccent,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}
