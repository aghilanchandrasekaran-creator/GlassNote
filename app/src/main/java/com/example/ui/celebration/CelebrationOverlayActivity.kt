package com.example.ui.celebration

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.glance.action.ActionParameters
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.WidgetPreferences
import com.example.data.repository.HabitRepository
import com.example.data.repository.TaskRepository
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.TaskTag
import com.example.ui.components.AnimatedGlassCheckbox
import com.example.ui.components.CelebrationEvent
import com.example.ui.components.ConfettiBurstCanvas
import com.example.ui.components.MotivationalWinBanner
import com.example.ui.components.StrikeoutTaskTitle
import com.example.ui.theme.GlassNoteTheme
import com.example.ui.theme.glass
import com.example.util.HabitDateUtils
import com.example.util.LauncherIconManager
import com.example.util.SoundEffectPlayer
import com.example.util.StrikeoutHaptics
import kotlinx.coroutines.delay

class CelebrationOverlayActivity : ComponentActivity() {

    private var taskIdState = mutableLongStateOf(-1L)
    private var habitIdState = mutableLongStateOf(-1L)
    private var isHabitModeState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
        WindowCompat.setDecorFitsSystemWindows(window, false)
        applyIntent(intent)

        val repository = TaskRepository.getInstance(applicationContext)
        val habitRepository = HabitRepository.getInstance(applicationContext)

        setContent {
            val prefs by repository.preferencesFlow.collectAsStateWithLifecycle(
                initialValue = WidgetPreferences()
            )
            val taskId = taskIdState.longValue
            val habitId = habitIdState.longValue
            val isHabitMode = isHabitModeState.value

            var celebrationEvent by remember(isHabitMode, taskId, habitId) { mutableStateOf<CelebrationEvent?>(null) }
            var strikeAnimated by remember(isHabitMode, taskId, habitId) { mutableStateOf(false) }

            LaunchedEffect(isHabitMode, taskId, habitId) {
                if (isHabitMode && habitId > 0L) {
                    val result = habitRepository.completeHabitForToday(habitId)
                    if (result != null) {
                        val (habit, newlyCompleted) = result
                        val currentPrefs = habitRepository.getPreferencesOnce()
                        val today = HabitDateUtils.todayDateKey()
                        val allHabits = habitRepository.getAllHabitsOnce()
                        val allLogs = habitRepository.getAllLogsOnce()
                        val logsByHabit = allLogs.groupBy({ it.habitId }, { it.dateKey })
                        val doneTodayIds = allLogs.filter { it.dateKey == today }.map { it.habitId }.toSet()
                        val remaining = allHabits.count { it.id !in doneTodayIds }
                        val streak = HabitDateUtils.currentStreak(logsByHabit[habit.id]?.toSet().orEmpty(), today)
                        if (newlyCompleted) {
                            if (currentPrefs.strikeoutVibrationEnabled) {
                                StrikeoutHaptics.playStrikeoutFeel(applicationContext)
                            }
                            if (currentPrefs.completionSoundEnabled) {
                                SoundEffectPlayer.playCheckOffChime(applicationContext)
                            }
                        }
                        if (!currentPrefs.habitCelebrationEnabled) {
                            finishOverlay()
                            return@LaunchedEffect
                        }
                        celebrationEvent = CelebrationEvent(
                            eventId = System.nanoTime(),
                            taskTitle = habit.title,
                            tag = TaskTag.NONE,
                            remainingActiveCount = remaining,
                            isHabit = true,
                            streakDays = streak,
                        )
                        delay(110L)
                        strikeAnimated = true
                        delay(2500L)
                        finishOverlay()
                    } else {
                        delay(400L)
                        finishOverlay()
                    }
                } else if (taskId > 0L) {
                    val existing = repository.getTaskById(taskId)
                    val completedTask = repository.completeTask(taskId)
                    if (completedTask != null) {
                        val currentPrefs = repository.getPreferencesOnce()
                        val remaining = repository.getAllTasksOnce().count { !it.isCompleted }
                        if (existing?.isCompleted == false) {
                            if (currentPrefs.strikeoutVibrationEnabled) {
                                StrikeoutHaptics.playStrikeoutFeel(applicationContext)
                            }
                            if (currentPrefs.completionSoundEnabled) {
                                SoundEffectPlayer.playCheckOffChime(applicationContext)
                            }
                        }
                        if (!currentPrefs.completionCelebrationEnabled) {
                            finishOverlay()
                            return@LaunchedEffect
                        }
                        celebrationEvent = CelebrationEvent(
                            eventId = System.nanoTime(),
                            taskTitle = completedTask.title,
                            tag = completedTask.tag,
                            remainingActiveCount = remaining,
                        )
                        delay(110L)
                        strikeAnimated = true
                        delay(2500L)
                        finishOverlay()
                    } else {
                        delay(400L)
                        finishOverlay()
                    }
                } else {
                    delay(400L)
                    finishOverlay()
                }
            }

            GlassNoteTheme(
                activePreset = prefs.themePreset,
                isLightMode = prefs.isLightMode,
            ) {
                celebrationEvent?.let { event ->
                    WidgetCelebrationOverlayContent(
                        event = event,
                        isStruckOut = strikeAnimated,
                        theme = prefs.themePreset,
                        strikeoutStyle = prefs.strikeoutStyle,
                        onDismiss = { finishOverlay() },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyIntent(intent)
    }

    private fun applyIntent(intent: Intent?) {
        val isHabit = runCatching {
            intent?.getBooleanExtra(EXTRA_IS_HABIT, false) == true ||
                intent?.extras?.getBoolean(KEY_IS_HABIT.name, false) == true
        }.getOrDefault(false)
        isHabitModeState.value = isHabit
        taskIdState.longValue = extractLongExtra(intent, EXTRA_TASK_ID, KEY_TASK_ID.name)
        habitIdState.longValue = extractLongExtra(intent, EXTRA_HABIT_ID, KEY_HABIT_ID.name)
    }

    private fun finishOverlay() {
        LauncherIconManager.suppressNextBackgroundSwitch()
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, android.R.anim.fade_out)
    }

    private fun extractLongExtra(intent: Intent?, extraKey: String, paramKey: String): Long {
        if (intent == null) return -1L
        return runCatching {
            val direct = intent.getLongExtra(extraKey, -1L)
            if (direct > 0L) direct else (intent.extras?.getLong(paramKey, -1L) ?: -1L)
        }.getOrDefault(-1L)
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_celebration_task_id"
        const val EXTRA_IS_HABIT = "extra_celebration_is_habit"
        const val EXTRA_HABIT_ID = "extra_celebration_habit_id"
        val KEY_TASK_ID = ActionParameters.Key<Long>(EXTRA_TASK_ID)
        val KEY_IS_HABIT = ActionParameters.Key<Boolean>(EXTRA_IS_HABIT)
        val KEY_HABIT_ID = ActionParameters.Key<Long>(EXTRA_HABIT_ID)
    }
}

@Composable
private fun WidgetCelebrationOverlayContent(
    event: CelebrationEvent,
    isStruckOut: Boolean,
    theme: GlassThemePreset,
    strikeoutStyle: StrikeoutStyle,
    onDismiss: () -> Unit,
) {
    val palette = MaterialTheme.glass
    val accent = theme.accentColor(palette.isLight)
    val habitGreen = if (palette.isLight) Color(0xFF16A34A) else Color(0xFF4ADE80)
    val highlightColor = when {
        event.isHabit -> habitGreen
        event.tag != TaskTag.NONE -> event.tag.displayColor(palette.isLight)
        else -> accent
    }
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(event.eventId) {
        entered = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        ConfettiBurstCanvas(
            eventId = event.eventId,
            primaryAccent = accent,
            secondaryAccent = highlightColor,
            originYFraction = 0.28f,
            modifier = Modifier.fillMaxSize(),
        )

        AnimatedVisibility(
            visible = entered,
            enter = fadeIn() + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
            ),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 18.dp),
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MotivationalWinBanner(
                    event = event,
                    theme = theme,
                    onDismiss = onDismiss,
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Live animated strikeout pill echoing the completed widget task
                val pillShape = RoundedCornerShape(18.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(pillShape)
                        .background(theme.glassFillColor(palette.isLight).copy(alpha = 0.96f))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    highlightColor.copy(alpha = 0.14f),
                                    Color.Transparent,
                                )
                            )
                        )
                        .border(1.2.dp, theme.borderColor(palette.isLight), pillShape)
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                        .testTag("widget_celebration_strike_card"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (event.tag != TaskTag.NONE) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(18.dp)
                                .clip(CircleShape)
                                .background(event.tag.displayColor(palette.isLight)),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    AnimatedGlassCheckbox(
                        checked = isStruckOut,
                        accentColor = highlightColor,
                        celebrationEnabled = true,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    StrikeoutTaskTitle(
                        text = event.taskTitle,
                        isCompleted = isStruckOut,
                        strikeoutStyle = strikeoutStyle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                        ),
                        color = if (isStruckOut) palette.textMuted else palette.textPrimary,
                        strikeColor = highlightColor,
                        celebrationEnabled = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
