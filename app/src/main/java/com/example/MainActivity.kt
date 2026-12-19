package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.glance.action.ActionParameters
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.GlassBottomNavBar
import com.example.ui.quickadd.QuickAddActivity
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.GlassNoteTheme
import com.example.ui.viewmodel.HabitViewModel
import com.example.ui.viewmodel.TaskViewModel
import com.example.util.LauncherIconManager
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: TaskViewModel by viewModels()
    private val habitViewModel: HabitViewModel by viewModels()
    private var activeTabState = mutableStateOf(TAB_TASKS)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        applyLaunchIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val habitUiState by habitViewModel.uiState.collectAsStateWithLifecycle()
            val isLightMode = uiState.preferences.isLightMode
            var isPeekingHomeScreen by remember { mutableStateOf(false) }
            var hasActivatedPeek by remember { mutableStateOf(false) }
            val activeTab = activeTabState.value

            LaunchedEffect(isLightMode) {
                val barStyle = if (isLightMode) {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
            }

            LaunchedEffect(isPeekingHomeScreen) {
                if (isPeekingHomeScreen) {
                    hasActivatedPeek = true
                    window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        runCatching { setTranslucent(true) }
                    }
                } else if (hasActivatedPeek) {
                    delay(260L)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        runCatching { setTranslucent(false) }
                    }
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
                }
            }

            GlassNoteTheme(
                activePreset = uiState.preferences.themePreset,
                isLightMode = isLightMode,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = {
                                val toHabits = targetState == TAB_HABITS
                                val enterSlide = slideInHorizontally(
                                    animationSpec = tween(240, easing = FastOutSlowInEasing),
                                    initialOffsetX = { fullWidth -> if (toHabits) fullWidth / 8 else -fullWidth / 8 },
                                )
                                val exitSlide = slideOutHorizontally(
                                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                                    targetOffsetX = { fullWidth -> if (toHabits) -fullWidth / 10 else fullWidth / 10 },
                                )
                                (fadeIn(tween(220, easing = FastOutSlowInEasing)) + enterSlide) togetherWith
                                    (fadeOut(tween(150, easing = FastOutSlowInEasing)) + exitSlide)
                            },
                            label = "main_tab_content",
                        ) { tab ->
                            if (tab == TAB_HABITS) {
                                HabitsScreen(
                                    uiState = habitUiState,
                                    onBackToTasks = { activeTabState.value = TAB_TASKS },
                                    onAddHabit = habitViewModel::addHabit,
                                    onToggleHabitForDate = habitViewModel::toggleHabitForDate,
                                    onSelectHabit = habitViewModel::selectHabit,
                                    onShiftMonth = habitViewModel::shiftMonth,
                                    onEditHabit = { habitId ->
                                        LauncherIconManager.suppressNextBackgroundSwitch()
                                        startActivity(
                                            Intent(this@MainActivity, QuickAddActivity::class.java).apply {
                                                putExtra(QuickAddActivity.EXTRA_IS_HABIT, true)
                                                putExtra(QuickAddActivity.EXTRA_HABIT_ID, habitId)
                                            }
                                        )
                                    },
                                    onDeleteHabit = habitViewModel::deleteHabit,
                                    onSelectCalendarMarkStyle = habitViewModel::setCalendarMarkStyle,
                                    onSelectTransparency = habitViewModel::setWidgetTransparency,
                                    onSelectStrikeoutStyle = habitViewModel::setStrikeoutStyle,
                                    onToggleHabitCelebration = habitViewModel::setHabitCelebrationEnabled,
                                    onToggleHabitWidgetMinimized = habitViewModel::toggleHabitWidgetMinimized,
                                    onTransparencyPeekChanged = { peeking -> isPeekingHomeScreen = peeking },
                                    onLaunchQuickAddHabitOverlay = {
                                        LauncherIconManager.suppressNextBackgroundSwitch()
                                        startActivity(
                                            Intent(this@MainActivity, QuickAddActivity::class.java).apply {
                                                putExtra(QuickAddActivity.EXTRA_IS_HABIT, true)
                                            }
                                        )
                                    },
                                )
                            } else {
                                HomeScreen(
                                    uiState = uiState,
                                    onAddTask = viewModel::addTask,
                                    onToggleTask = viewModel::toggleTask,
                                    onEditTask = { taskId ->
                                        LauncherIconManager.suppressNextBackgroundSwitch()
                                        startActivity(
                                            Intent(this@MainActivity, QuickAddActivity::class.java).apply {
                                                putExtra(QuickAddActivity.EXTRA_TASK_ID, taskId)
                                            }
                                        )
                                    },
                                    onUpdateTaskTag = viewModel::updateTaskTag,
                                    onSelectFilterTag = viewModel::selectFilterTag,
                                    onDeleteTask = viewModel::deleteTask,
                                    onClearCompleted = viewModel::clearCompleted,
                                    onSelectTheme = viewModel::selectTheme,
                                    onSelectTransparency = viewModel::setWidgetTransparency,
                                    onTransparencyPeekChanged = { peeking -> isPeekingHomeScreen = peeking },
                                    onSelectMinimizedCornerStyle = viewModel::selectMinimizedCornerStyle,
                                    onSelectExpandedCornerStyle = viewModel::selectExpandedCornerStyle,
                                    onSelectStrikeoutStyle = viewModel::selectStrikeoutStyle,
                                    onToggleCompletionCelebration = viewModel::setCompletionCelebrationEnabled,
                                    onToggleStrikeoutVibration = viewModel::setStrikeoutVibrationEnabled,
                                    onToggleCompletionSound = viewModel::setCompletionSoundEnabled,
                                    onSetLightMode = viewModel::setLightMode,
                                    onToggleWidgetMinimized = viewModel::toggleWidgetMinimized,
                                    onToggleShowCompletedInWidget = viewModel::setShowCompletedInWidget,
                                    onLaunchQuickAddOverlay = {
                                        LauncherIconManager.suppressNextBackgroundSwitch()
                                        startActivity(Intent(this@MainActivity, QuickAddActivity::class.java))
                                    },
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = !isPeekingHomeScreen,
                        enter = fadeIn(tween(200)),
                        exit = fadeOut(tween(140)),
                    ) {
                        GlassBottomNavBar(
                            activeTab = activeTab,
                            activePreset = uiState.preferences.themePreset,
                            onSelectTab = { newTab ->
                                isPeekingHomeScreen = false
                                activeTabState.value = newTab
                            },
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyLaunchIntent(intent)
    }

    private fun applyLaunchIntent(intent: Intent?) {
        val targetTab = runCatching { intent?.getStringExtra(EXTRA_START_TAB) }.getOrNull()
        if (targetTab == TAB_HABITS || targetTab == TAB_TASKS) {
            activeTabState.value = targetTab
        }
        val selectedHabitId = runCatching { intent?.getLongExtra(EXTRA_SELECT_HABIT_ID, -1L) ?: -1L }
            .getOrDefault(-1L)
        if (selectedHabitId > 0L) {
            activeTabState.value = TAB_HABITS
            habitViewModel.selectHabit(selectedHabitId)
        }
    }

    companion object {
        const val TAB_TASKS = "tasks"
        const val TAB_HABITS = "habits"

        const val EXTRA_START_TAB = "extra_start_tab"
        const val EXTRA_SELECT_HABIT_ID = "extra_select_habit_id"

        val KEY_START_TAB = ActionParameters.Key<String>(EXTRA_START_TAB)
        val KEY_SELECT_HABIT_ID = ActionParameters.Key<Long>(EXTRA_SELECT_HABIT_ID)
    }
}
