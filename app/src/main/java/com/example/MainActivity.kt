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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.quickadd.QuickAddActivity
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.GlassNoteTheme
import com.example.ui.viewmodel.TaskViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isLightMode = uiState.preferences.isLightMode
            var isPeekingHomeScreen by remember { mutableStateOf(false) }
            var hasActivatedPeek by remember { mutableStateOf(false) }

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
                HomeScreen(
                    uiState = uiState,
                    onAddTask = viewModel::addTask,
                    onToggleTask = viewModel::toggleTask,
                    onEditTask = { taskId ->
                        com.example.util.LauncherIconManager.suppressNextBackgroundSwitch()
                        startActivity(
                            Intent(this, QuickAddActivity::class.java).apply {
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
                        com.example.util.LauncherIconManager.suppressNextBackgroundSwitch()
                        startActivity(Intent(this, QuickAddActivity::class.java))
                    },
                )
            }
        }
    }
}
