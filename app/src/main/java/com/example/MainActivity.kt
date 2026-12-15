package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.quickadd.QuickAddActivity
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.GlassNoteTheme
import com.example.ui.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            GlassNoteTheme(activePreset = uiState.preferences.themePreset) {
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
                    onSelectMinimizedCornerStyle = viewModel::selectMinimizedCornerStyle,
                    onSelectExpandedCornerStyle = viewModel::selectExpandedCornerStyle,
                    onSelectStrikeoutStyle = viewModel::selectStrikeoutStyle,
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
