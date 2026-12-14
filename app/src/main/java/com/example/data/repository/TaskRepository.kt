package com.example.data.repository

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import com.example.data.local.GlassNoteDatabase
import com.example.data.local.TodoTaskDao
import com.example.data.local.TodoTaskEntity
import com.example.data.local.WidgetPreferences
import com.example.data.local.WidgetPreferencesStore
import com.example.model.GlassThemePreset
import com.example.widget.GlassNoteWidget
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val appContext: Context,
    private val taskDao: TodoTaskDao,
    private val preferencesStore: WidgetPreferencesStore,
    private val onWidgetSyncRequested: suspend (Context) -> Unit = { ctx ->
        val widget = GlassNoteWidget()
        val manager = GlanceAppWidgetManager(ctx)
        val glanceIds = manager.getGlanceIds(GlassNoteWidget::class.java)
        for (glanceId in glanceIds) {
            updateAppWidgetState(ctx, glanceId) { prefs ->
                val currentRev = prefs[GlassNoteWidget.KEY_SYNC_REVISION] ?: 0L
                prefs[GlassNoteWidget.KEY_SYNC_REVISION] = currentRev + 1L
            }
            widget.update(ctx, glanceId)
        }
    },
) {
    val tasksFlow: Flow<List<TodoTaskEntity>> = taskDao.observeAllTasks()
    val preferencesFlow: Flow<WidgetPreferences> = preferencesStore.preferencesFlow

    suspend fun getAllTasksOnce(): List<TodoTaskEntity> = taskDao.getAllTasksOnce()

    suspend fun getTaskById(taskId: Long): TodoTaskEntity? = taskDao.getTaskById(taskId)

    suspend fun getPreferencesOnce(): WidgetPreferences = preferencesStore.getPreferencesOnce()

    suspend fun addTask(rawTitle: String): Boolean {
        val trimmed = rawTitle.trim()
        if (trimmed.isEmpty()) return false
        taskDao.insertTask(TodoTaskEntity(title = trimmed))
        syncWidgets()
        return true
    }

    suspend fun toggleTask(taskId: Long) {
        val current = taskDao.getTaskById(taskId) ?: return
        taskDao.setTaskCompleted(taskId, !current.isCompleted)
        syncWidgets()
    }

    suspend fun updateTask(taskId: Long, rawTitle: String, isCompleted: Boolean): Boolean {
        val trimmed = rawTitle.trim()
        if (trimmed.isEmpty()) return false
        taskDao.updateTask(taskId, trimmed, isCompleted)
        syncWidgets()
        return true
    }

    suspend fun deleteTask(taskId: Long) {
        taskDao.deleteTaskById(taskId)
        syncWidgets()
    }

    suspend fun clearCompletedTasks() {
        taskDao.clearCompletedTasks()
        syncWidgets()
    }

    suspend fun setTheme(preset: GlassThemePreset) {
        preferencesStore.setTheme(preset)
        syncWidgets()
    }

    suspend fun toggleWidgetMinimized(): Boolean {
        val newState = preferencesStore.toggleWidgetMinimized()
        syncWidgets()
        return newState
    }

    suspend fun setWidgetMinimized(minimized: Boolean) {
        preferencesStore.setWidgetMinimized(minimized)
        syncWidgets()
    }

    suspend fun setShowCompletedInWidget(show: Boolean) {
        preferencesStore.setShowCompletedInWidget(show)
        syncWidgets()
    }

    private suspend fun syncWidgets() {
        runCatching { onWidgetSyncRequested(appContext) }
    }

    companion object {
        @Volatile
        private var INSTANCE: TaskRepository? = null

        fun getInstance(context: Context): TaskRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: run {
                    val appContext = context.applicationContext
                    val db = GlassNoteDatabase.getInstance(appContext)
                    val prefs = WidgetPreferencesStore(appContext)
                    TaskRepository(
                        appContext = appContext,
                        taskDao = db.todoTaskDao(),
                        preferencesStore = prefs,
                    ).also { INSTANCE = it }
                }
            }
        }
    }
}
