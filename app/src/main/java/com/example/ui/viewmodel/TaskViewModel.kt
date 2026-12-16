package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.TodoTaskEntity
import com.example.data.local.WidgetPreferences
import com.example.data.repository.TaskRepository
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.TaskTag
import com.example.model.WidgetCornerStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GlassNoteUiState(
    val tasks: List<TodoTaskEntity> = emptyList(),
    val filteredTasks: List<TodoTaskEntity> = emptyList(),
    val selectedFilterTag: TaskTag? = null,
    val tagCounts: Map<TaskTag, Int> = emptyMap(),
    val preferences: WidgetPreferences = WidgetPreferences(),
    val isLoaded: Boolean = false,
) {
    val activeCount: Int get() = tasks.count { !it.isCompleted }
    val completedCount: Int get() = tasks.count { it.isCompleted }
}

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TaskRepository.getInstance(application)
    private val selectedFilterTag = MutableStateFlow<TaskTag?>(null)

    val uiState: StateFlow<GlassNoteUiState> = combine(
        repository.tasksFlow,
        repository.preferencesFlow,
        selectedFilterTag,
    ) { tasks, prefs, filterTag ->
        val filtered = if (filterTag == null) {
            tasks
        } else {
            tasks.filter { it.tag == filterTag }
        }
        val counts = tasks.groupingBy { it.tag }.eachCount()
        GlassNoteUiState(
            tasks = tasks,
            filteredTasks = filtered,
            selectedFilterTag = filterTag,
            tagCounts = counts,
            preferences = prefs,
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GlassNoteUiState(),
    )

    fun selectFilterTag(tag: TaskTag?) {
        selectedFilterTag.value = tag
    }

    fun addTask(title: String, tag: TaskTag = TaskTag.NONE) {
        viewModelScope.launch {
            repository.addTask(title, tag)
        }
    }

    fun toggleTask(taskId: Long) {
        viewModelScope.launch {
            repository.toggleTask(taskId)
        }
    }

    fun updateTaskTag(taskId: Long, tag: TaskTag) {
        viewModelScope.launch {
            repository.updateTaskTag(taskId, tag)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun clearCompleted() {
        viewModelScope.launch {
            repository.clearCompletedTasks()
        }
    }

    fun selectTheme(preset: GlassThemePreset) {
        viewModelScope.launch {
            repository.setTheme(preset)
        }
    }

    fun toggleWidgetMinimized() {
        viewModelScope.launch {
            repository.toggleWidgetMinimized()
        }
    }

    fun setShowCompletedInWidget(show: Boolean) {
        viewModelScope.launch {
            repository.setShowCompletedInWidget(show)
        }
    }

    fun setWidgetTransparency(percent: Int) {
        viewModelScope.launch {
            repository.setWidgetTransparency(percent)
        }
    }

    fun selectMinimizedCornerStyle(style: WidgetCornerStyle) {
        viewModelScope.launch {
            repository.setMinimizedCornerStyle(style)
        }
    }

    fun selectExpandedCornerStyle(style: WidgetCornerStyle) {
        viewModelScope.launch {
            repository.setExpandedCornerStyle(style)
        }
    }

    fun selectStrikeoutStyle(style: StrikeoutStyle) {
        viewModelScope.launch {
            repository.setStrikeoutStyle(style)
        }
    }

    fun setCompletionCelebrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setCompletionCelebrationEnabled(enabled)
        }
    }

    fun setStrikeoutVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setStrikeoutVibrationEnabled(enabled)
        }
    }

    fun setCompletionSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setCompletionSoundEnabled(enabled)
        }
    }

    fun setLightMode(isLight: Boolean) {
        viewModelScope.launch {
            repository.setLightMode(isLight)
        }
    }
}
