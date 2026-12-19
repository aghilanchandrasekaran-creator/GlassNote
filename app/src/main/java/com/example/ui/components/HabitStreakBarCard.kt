package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.glass
import com.example.ui.viewmodel.HabitItemUi
import com.example.util.HabitDateUtils
import java.util.Calendar

@Composable
fun HabitStreakBarCard(
    habits: List<HabitItemUi>,
    selectedHabitId: Long?,
    logsByDateKey: Map<Int, Set<Long>>,
    todayKey: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val doneGreen = if (palette.isLight) Color(0xFF16A34A) else Color(0xFF22C55E)
    val doneGreenSoft = if (palette.isLight) Color(0x2616A34A) else Color(0x2E22C55E)
    val cardShape = remember { RoundedCornerShape(20.dp) }

    val selectedHabit = remember(habits, selectedHabitId) {
        habits.firstOrNull { it.habit.id == selectedHabitId }
    }
    val activeHabitIds = remember(habits) { habits.map { it.habit.id }.toSet() }
    val doneTodayCount = remember(habits) { habits.count { it.isDoneToday } }
    val totalHabits = habits.size

    val activeStreak = remember(habits, selectedHabit, logsByDateKey, todayKey) {
        if (selectedHabit != null) {
            selectedHabit.currentStreak
        } else if (habits.isEmpty()) {
            0
        } else {
            val allDoneDays = logsByDateKey.entries
                .filter { (_, ids) -> ids.count { it in activeHabitIds } >= activeHabitIds.size }
                .map { it.key }
                .toSet()
            val fullStreak = HabitDateUtils.currentStreak(allDoneDays, todayKey)
            if (fullStreak > 0) fullStreak else habits.maxOfOrNull { it.currentStreak } ?: 0
        }
    }

    val progressTarget = when {
        totalHabits == 0 -> 0f
        selectedHabit != null -> if (selectedHabit.isDoneToday) 1f else 0f
        else -> (doneTodayCount.toFloat() / totalHabits.toFloat()).coerceIn(0f, 1f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "habit_streak_bar_progress",
    )

    val allDoneToday = totalHabits > 0 && doneTodayCount == totalHabits
    val barBrush = remember(accentColor, doneGreen, allDoneToday) {
        Brush.horizontalGradient(
            colors = if (allDoneToday) {
                listOf(doneGreen, Color(0xFF4ADE80))
            } else {
                listOf(accentColor, doneGreen)
            }
        )
    }

    val lastSevenDays = remember(todayKey) {
        val letters = arrayOf("", "S", "M", "T", "W", "T", "F", "S")
        val cal = Calendar.getInstance().apply {
            clear()
            set(
                HabitDateUtils.yearOf(todayKey),
                HabitDateUtils.monthOf(todayKey) - 1,
                HabitDateUtils.dayOf(todayKey),
            )
            add(Calendar.DAY_OF_YEAR, -6)
        }
        List(7) { idx ->
            val key = HabitDateUtils.toDateKey(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH),
            )
            val label = letters[cal.get(Calendar.DAY_OF_WEEK)]
            val isToday = idx == 6
            cal.add(Calendar.DAY_OF_YEAR, 1)
            Triple(key, label, isToday)
        }
    }

    val statusText = when {
        totalHabits == 0 -> "Add a habit below to start your streak"
        selectedHabit != null -> {
            if (selectedHabit.isDoneToday) "${selectedHabit.habit.title} locked in today"
            else "Check off ${selectedHabit.habit.title} today to keep the streak alive"
        }
        allDoneToday -> "All habits crushed today — streak safe!"
        doneTodayCount > 0 -> "$doneTodayCount of $totalHabits done today — keep pushing!"
        activeStreak > 0 -> "Don't break your $activeStreak-day streak today!"
        else -> "Complete today's habits to ignite your streak"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(palette.glassSurface)
            .border(
                width = 1.dp,
                color = if (allDoneToday) doneGreen.copy(alpha = 0.55f) else palette.glassBorderSubtle,
                shape = cardShape,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("habit_streak_bar_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (activeStreak > 0 || allDoneToday) doneGreenSoft else accentColor.copy(alpha = 0.14f))
                    .border(
                        width = 0.85.dp,
                        color = if (activeStreak > 0 || allDoneToday) doneGreen.copy(alpha = 0.5f) else accentColor.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(11.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ui_flame),
                    contentDescription = null,
                    tint = if (activeStreak > 0 || allDoneToday) doneGreen else accentColor,
                    modifier = Modifier.size(19.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (activeStreak > 0) "$activeStreak-day streak" else "Streak Bar",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allDoneToday) doneGreen else palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (totalHabits > 0) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (allDoneToday) doneGreenSoft else palette.pillBackground)
                        .border(
                            0.75.dp,
                            if (allDoneToday) doneGreen.copy(alpha = 0.55f) else palette.glassBorderSubtle,
                            CircleShape,
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "${(progressTarget * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (allDoneToday) doneGreen else accentColor,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main animated progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(palette.pillBackground)
                .border(0.6.dp, palette.glassBorderSubtle, CircleShape)
                .testTag("habit_streak_progress_bar"),
        ) {
            if (animatedProgress > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(barBrush),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Rolling 7-day consistency bar (read-only)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            lastSevenDays.forEach { (dateKey, dayLetter, isToday) ->
                val doneCount = logsByDateKey[dateKey]?.count { it in activeHabitIds } ?: 0
                val isComplete = if (selectedHabit != null) {
                    dateKey in selectedHabit.completedDateKeys
                } else {
                    activeHabitIds.isNotEmpty() && doneCount >= activeHabitIds.size
                }
                val isPartial = selectedHabit == null && !isComplete && doneCount > 0

                val chipBg = when {
                    isComplete -> doneGreen
                    isPartial -> doneGreenSoft
                    else -> palette.pillBackground
                }
                val chipBorder = when {
                    isToday -> accentColor
                    isComplete -> doneGreen
                    isPartial -> doneGreen.copy(alpha = 0.45f)
                    else -> palette.glassBorderSubtle
                }
                val textColor = when {
                    isComplete -> Color.White
                    isToday -> accentColor
                    isPartial -> doneGreen
                    else -> palette.textMuted
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(chipBg)
                        .border(if (isToday) 1.3.dp else 0.75.dp, chipBorder, RoundedCornerShape(10.dp))
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = dayLetter,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isToday || isComplete) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = textColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
