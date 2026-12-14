package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.TodoTaskEntity
import com.example.data.local.WidgetPreferences
import com.example.data.repository.TaskRepository
import com.example.model.GlassThemePreset
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GlassNoteUiState(
    val tasks: List<TodoTaskEntity> = emptyList(),
    val preferences: WidgetPreferences = WidgetPreferences(),
    val isLoaded: Boolean = false,
) {
    val activeCount: Int get() = tasks.count { !it.isCompleted }
    val completedCount: Int get() = tasks.count { it.isCompleted }
}

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TaskRepository.getInstance(application)

    val uiState: StateFlow<GlassNoteUiState> = combine(
        repository.tasksFlow,
        repository.preferencesFlow,
    ) { tasks, prefs ->
        GlassNoteUiState(
            tasks = tasks,
            preferences = prefs,
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GlassNoteUiState(),
    )

    fun addTask(title: String) {
        viewModelScope.launch {
            repository.addTask(title)
        }
    }

    fun toggleTask(taskId: Long) {
        viewModelScope.launch {
            repository.toggleTask(taskId)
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
}
