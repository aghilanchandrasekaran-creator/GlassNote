package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CalendarMarkStyle
import com.example.ui.theme.glass
import com.example.ui.viewmodel.HabitItemUi
import com.example.util.HabitDateUtils

private val DAY_LABELS = listOf("S", "M", "T", "W", "T", "F", "S")

@Composable
fun HabitCalendarCard(
    habits: List<HabitItemUi>,
    selectedHabitId: Long?,
    logsByDateKey: Map<Int, Set<Long>>,
    displayedYear: Int,
    displayedMonth: Int,
    todayKey: Int,
    markStyle: CalendarMarkStyle,
    accentColor: Color,
    onSelectHabit: (Long?) -> Unit,
    onShiftMonth: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val doneGreen = if (palette.isLight) Color(0xFF16A34A) else Color(0xFF22C55E)
    val doneGreenSoft = if (palette.isLight) Color(0x2616A34A) else Color(0x3322C55E)
    val cardShape = remember { RoundedCornerShape(20.dp) }

    val selectedHabit = remember(habits, selectedHabitId) {
        habits.firstOrNull { it.habit.id == selectedHabitId }
    }

    val daysInMonth = remember(displayedYear, displayedMonth) {
        HabitDateUtils.daysInMonth(displayedYear, displayedMonth)
    }
    val startOffset = remember(displayedYear, displayedMonth) {
        HabitDateUtils.firstDayOfWeekOffset(displayedYear, displayedMonth)
    }
    val monthCompletedCount = remember(habits, selectedHabit, logsByDateKey, displayedYear, displayedMonth) {
        if (selectedHabit != null) {
            HabitDateUtils.monthlyCompletionCount(selectedHabit.completedDateKeys, displayedYear, displayedMonth)
        } else {
            val totalHabits = habits.size
            if (totalHabits == 0) {
                0
            } else {
                val prefix = displayedYear * 100 + displayedMonth
                logsByDateKey.entries.count { (dateKey, doneIds) ->
                    dateKey / 100 == prefix && doneIds.size >= totalHabits
                }
            }
        }
    }
    val displayedStreak = remember(habits, selectedHabit, logsByDateKey, todayKey) {
        if (selectedHabit != null) {
            selectedHabit.currentStreak
        } else {
            val totalHabits = habits.size
            if (totalHabits == 0) {
                0
            } else {
                val allDoneDays = logsByDateKey.entries
                    .filter { it.value.size >= totalHabits }
                    .map { it.key }
                    .toSet()
                HabitDateUtils.currentStreak(allDoneDays, todayKey)
            }
        }
    }
    val totalCheckIns = remember(habits, selectedHabit, logsByDateKey) {
        if (selectedHabit != null) {
            selectedHabit.completedDateKeys.size
        } else {
            logsByDateKey.values.sumOf { it.size }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(palette.glassSurface)
            .border(1.dp, palette.glassBorderSubtle, cardShape)
            .padding(vertical = 14.dp)
            .testTag("habit_calendar_card"),
    ) {
        // Month navigation header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = { onShiftMonth(-1) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("calendar_prev_month"),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ui_chevron_left),
                    contentDescription = stringResource(R.string.cd_prev_month),
                    tint = palette.textSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = HabitDateUtils.monthLabel(displayedYear, displayedMonth),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (selectedHabit != null) {
                        "DAILY HISTORY • ${selectedHabit.habit.title}"
                    } else if (habits.isEmpty()) {
                        "ADD A HABIT TO START TRACKING"
                    } else {
                        "ALL HABITS OVERVIEW"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = { onShiftMonth(1) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("calendar_next_month"),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ui_chevron_right),
                    contentDescription = stringResource(R.string.cd_next_month),
                    tint = palette.textSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        // Habit selector pills for inspecting a single habit or All Habits
        if (habits.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "all_habits_chip") {
                    CalendarFilterChip(
                        label = "All",
                        selected = selectedHabitId == null,
                        accentColor = accentColor,
                        onClick = { onSelectHabit(null) },
                        modifier = Modifier.testTag("calendar_filter_all"),
                    )
                }
                items(
                    items = habits,
                    key = { it.habit.id },
                ) { item ->
                    CalendarFilterChip(
                        label = item.habit.title,
                        selected = selectedHabitId == item.habit.id,
                        accentColor = accentColor,
                        onClick = { onSelectHabit(item.habit.id) },
                        modifier = Modifier.testTag("calendar_filter_${item.habit.id}"),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Day-of-week header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        ) {
            DAY_LABELS.forEach { day ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Calendar grid
        val totalCells = startOffset + daysInMonth
        val rows = (totalCells + 6) / 7
        val activeHabitIds = remember(habits) { habits.map { it.habit.id }.toSet() }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (rowIndex in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (colIndex in 0 until 7) {
                        val cellIndex = rowIndex * 7 + colIndex
                        val dayNum = cellIndex - startOffset + 1
                        if (dayNum < 1 || dayNum > daysInMonth) {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val dateKey = HabitDateUtils.toDateKey(displayedYear, displayedMonth, dayNum)
                            val isToday = dateKey == todayKey
                            val isFuture = dateKey > todayKey
                            val doneCountForDay = logsByDateKey[dateKey]
                                ?.count { it in activeHabitIds } ?: 0
                            val isComplete = if (selectedHabit != null) {
                                dateKey in selectedHabit.completedDateKeys
                            } else {
                                activeHabitIds.isNotEmpty() && doneCountForDay >= activeHabitIds.size
                            }
                            val isPartial = selectedHabit == null && !isComplete && doneCountForDay > 0

                            CalendarDayCell(
                                dayNumber = dayNum,
                                isComplete = isComplete,
                                isPartial = isPartial,
                                isToday = isToday,
                                isFuture = isFuture,
                                markStyle = markStyle,
                                accentColor = accentColor,
                                doneGreen = doneGreen,
                                doneGreenSoft = doneGreenSoft,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .testTag("calendar_day_$dateKey"),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Summary stats row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CalendarStatPill(
                label = "Streak",
                value = "${displayedStreak}d",
                accentColor = if (displayedStreak > 0) doneGreen else accentColor,
                modifier = Modifier.weight(1f),
            )
            CalendarStatPill(
                label = "This Month",
                value = "$monthCompletedCount",
                accentColor = accentColor,
                modifier = Modifier.weight(1f),
            )
            CalendarStatPill(
                label = "Check-ins",
                value = "$totalCheckIns",
                accentColor = palette.textPrimary,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CalendarFilterChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val shape = remember { RoundedCornerShape(10.dp) }
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(shape)
            .background(if (selected) accentColor.copy(alpha = 0.18f) else palette.pillBackground)
            .border(
                width = if (selected) 1.25.dp else 0.8.dp,
                color = if (selected) accentColor else palette.glassBorderSubtle,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) accentColor else palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    isComplete: Boolean,
    isPartial: Boolean,
    isToday: Boolean,
    isFuture: Boolean,
    markStyle: CalendarMarkStyle,
    accentColor: Color,
    doneGreen: Color,
    doneGreenSoft: Color,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val shape = remember { RoundedCornerShape(10.dp) }

    val showGreenFill = isComplete && (markStyle == CalendarMarkStyle.GREEN_FILL || markStyle == CalendarMarkStyle.BOTH)
    val showCrossOut = isComplete && (markStyle == CalendarMarkStyle.CROSSED_OUT || markStyle == CalendarMarkStyle.BOTH)

    val bgColor = when {
        showGreenFill && markStyle == CalendarMarkStyle.GREEN_FILL -> doneGreen
        showGreenFill && markStyle == CalendarMarkStyle.BOTH -> doneGreenSoft
        isComplete && markStyle == CalendarMarkStyle.CROSSED_OUT -> palette.pillBackground
        isPartial -> doneGreen.copy(alpha = 0.12f)
        else -> Color.Transparent
    }
    val borderColor = when {
        isToday -> accentColor
        showGreenFill && markStyle == CalendarMarkStyle.BOTH -> doneGreen.copy(alpha = 0.65f)
        isComplete && markStyle == CalendarMarkStyle.CROSSED_OUT -> accentColor.copy(alpha = 0.35f)
        isPartial -> doneGreen.copy(alpha = 0.32f)
        else -> Color.Transparent
    }
    val textColor = when {
        showGreenFill && markStyle == CalendarMarkStyle.GREEN_FILL -> Color.White
        showGreenFill && markStyle == CalendarMarkStyle.BOTH -> doneGreen
        isComplete && markStyle == CalendarMarkStyle.CROSSED_OUT -> palette.textMuted
        isFuture -> palette.textMuted.copy(alpha = 0.4f)
        isToday -> accentColor
        else -> palette.textPrimary
    }
    val slashColor = if (markStyle == CalendarMarkStyle.BOTH) doneGreen else accentColor

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(if (isToday) 1.5.dp else 1.dp, borderColor, shape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = dayNumber.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isComplete || isToday) FontWeight.Bold else FontWeight.Medium
            ),
            color = textColor,
            maxLines = 1,
        )

        if (showCrossOut) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                drawLine(
                    color = slashColor.copy(alpha = 0.92f),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        } else if (isPartial) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(doneGreen),
            )
        }
    }
}

@Composable
private fun CalendarStatPill(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val shape = remember { RoundedCornerShape(12.dp) }
    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.pillBackground)
            .border(0.75.dp, palette.glassBorderSubtle, shape)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accentColor,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun CalendarMarkStyleSelector(
    selectedStyle: CalendarMarkStyle,
    accentColor: Color,
    onSelectStyle: (CalendarMarkStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val doneGreen = if (palette.isLight) Color(0xFF16A34A) else Color(0xFF22C55E)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.customize_calendar_style),
            style = MaterialTheme.typography.labelLarge,
            color = palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CalendarMarkStyle.entries.forEach { style ->
                val isSelected = style == selectedStyle
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) accentColor else palette.glassBorderSubtle,
                    label = "cal_style_border_${style.id}",
                )
                val pillShape = remember { RoundedCornerShape(12.dp) }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(62.dp)
                        .clip(pillShape)
                        .background(if (isSelected) accentColor.copy(alpha = 0.14f) else palette.pillBackground)
                        .border(if (isSelected) 1.5.dp else 1.dp, borderColor, pillShape)
                        .clickable { onSelectStyle(style) }
                        .padding(vertical = 7.dp, horizontal = 4.dp)
                        .testTag("calendar_mark_style_${style.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    val sampleShape = remember { RoundedCornerShape(7.dp) }
                    val sampleBg = when (style) {
                        CalendarMarkStyle.GREEN_FILL -> doneGreen
                        CalendarMarkStyle.CROSSED_OUT -> palette.surfaceVariant
                        CalendarMarkStyle.BOTH -> doneGreen.copy(alpha = 0.24f)
                    }
                    val sampleText = when (style) {
                        CalendarMarkStyle.GREEN_FILL -> Color.White
                        CalendarMarkStyle.CROSSED_OUT -> palette.textMuted
                        CalendarMarkStyle.BOTH -> doneGreen
                    }
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(sampleShape)
                            .background(sampleBg)
                            .then(
                                if (style == CalendarMarkStyle.BOTH) {
                                    Modifier.border(1.dp, doneGreen.copy(alpha = 0.65f), sampleShape)
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "12",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = sampleText,
                        )
                        if (style != CalendarMarkStyle.GREEN_FILL) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                                drawLine(
                                    color = if (style == CalendarMarkStyle.BOTH) doneGreen else accentColor,
                                    start = Offset(0f, size.height),
                                    end = Offset(size.width, 0f),
                                    strokeWidth = 1.9.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = style.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) palette.textPrimary else palette.textSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
