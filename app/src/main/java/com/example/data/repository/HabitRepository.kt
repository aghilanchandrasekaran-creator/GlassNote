package com.example.data.repository

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import com.example.data.local.GlassNoteDatabase
import com.example.data.local.HabitDao
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.WidgetPreferences
import com.example.data.local.WidgetPreferencesStore
import com.example.model.CalendarMarkStyle
import com.example.model.StrikeoutStyle
import com.example.util.HabitDateUtils
import com.example.widget.GlassNoteHabitWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class HabitRepository(
    private val appContext: Context,
    private val habitDao: HabitDao,
    private val preferencesStore: WidgetPreferencesStore,
    private val onHabitWidgetSyncRequested: suspend (Context) -> Unit = { ctx ->
        syncAllHabitWidgets(ctx)
        runCatching { TaskRepository.syncAllTaskWidgets(ctx) }
    },
) {
    val habitsFlow: Flow<List<HabitEntity>> = habitDao.observeAllHabits()
    val logsFlow: Flow<List<HabitLogEntity>> = habitDao.observeAllLogs()
    val preferencesFlow: Flow<WidgetPreferences> = preferencesStore.preferencesFlow

    suspend fun getAllHabitsOnce(): List<HabitEntity> = habitDao.getAllHabitsOnce()

    suspend fun getAllLogsOnce(): List<HabitLogEntity> = habitDao.getAllLogsOnce()

    suspend fun getHabitById(habitId: Long): HabitEntity? = habitDao.getHabitById(habitId)

    suspend fun getPreferencesOnce(): WidgetPreferences = preferencesStore.getPreferencesOnce()

    suspend fun addHabit(rawTitle: String): Boolean {
        val trimmed = TaskRepository.sanitizeTitle(rawTitle)
        if (trimmed.isEmpty()) return false
        habitDao.insertHabit(HabitEntity(title = trimmed))
        syncWidgets()
        return true
    }

    suspend fun updateHabitTitle(habitId: Long, rawTitle: String): Boolean {
        val trimmed = TaskRepository.sanitizeTitle(rawTitle)
        if (trimmed.isEmpty()) return false
        habitDao.updateHabitTitle(habitId, trimmed)
        syncWidgets()
        return true
    }

    suspend fun deleteHabit(habitId: Long) {
        habitDao.deleteHabitById(habitId)
        syncWidgets()
    }

    /** Toggles completion for [dateKey] (YYYYMMDD). Returns `true` if now completed. */
    suspend fun toggleHabitForDate(
        habitId: Long,
        dateKey: Int = HabitDateUtils.todayDateKey(),
    ): Boolean {
        val existing = habitDao.getLog(habitId, dateKey)
        val nowCompleted = if (existing != null) {
            habitDao.deleteLog(habitId, dateKey)
            false
        } else {
            habitDao.insertLog(HabitLogEntity(habitId = habitId, dateKey = dateKey))
            true
        }
        syncWidgets()
        return nowCompleted
    }

    /** Idempotently marks [habitId] completed for today. Returns pair of (habit, wasNewlyCompleted), or null if not found. */
    suspend fun completeHabitForToday(habitId: Long): Pair<HabitEntity, Boolean>? {
        val habit = habitDao.getHabitById(habitId) ?: return null
        val today = HabitDateUtils.todayDateKey()
        val existing = habitDao.getLog(habitId, today)
        if (existing != null) {
            return habit to false
        }
        habitDao.insertLog(HabitLogEntity(habitId = habitId, dateKey = today))
        syncWidgets()
        return habit to true
    }

    suspend fun isHabitCompletedForDate(
        habitId: Long,
        dateKey: Int = HabitDateUtils.todayDateKey(),
    ): Boolean = habitDao.getLog(habitId, dateKey) != null

    suspend fun setCalendarMarkStyle(style: CalendarMarkStyle) {
        preferencesStore.setCalendarMarkStyle(style)
    }

    suspend fun setWidgetTransparency(percent: Int) {
        preferencesStore.setWidgetTransparency(percent)
        syncWidgets()
    }

    suspend fun setStrikeoutStyle(style: StrikeoutStyle) {
        preferencesStore.setStrikeoutStyle(style)
        syncWidgets()
    }

    suspend fun setHabitCelebrationEnabled(enabled: Boolean) {
        preferencesStore.setHabitCelebrationEnabled(enabled)
        syncWidgets()
    }

    suspend fun toggleHabitWidgetMinimized(): Boolean {
        val newState = preferencesStore.toggleHabitWidgetMinimized()
        syncWidgets()
        return newState
    }

    private suspend fun syncWidgets() {
        withContext(Dispatchers.IO) {
            runCatching { onHabitWidgetSyncRequested(appContext) }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: HabitRepository? = null

        suspend fun syncAllHabitWidgets(ctx: Context) {
            val widget = GlassNoteHabitWidget()
            val manager = GlanceAppWidgetManager(ctx)
            val glanceIds = manager.getGlanceIds(GlassNoteHabitWidget::class.java)
            for (glanceId in glanceIds) {
                updateAppWidgetState(ctx, glanceId) { prefs ->
                    val currentRev = prefs[GlassNoteHabitWidget.KEY_SYNC_REVISION] ?: 0L
                    prefs[GlassNoteHabitWidget.KEY_SYNC_REVISION] = currentRev + 1L
                }
                widget.update(ctx, glanceId)
            }
        }

        fun getInstance(context: Context): HabitRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: run {
                    val appContext = context.applicationContext
                    val db = GlassNoteDatabase.getInstance(appContext)
                    val prefs = WidgetPreferencesStore(appContext)
                    HabitRepository(
                        appContext = appContext,
                        habitDao = db.habitDao(),
                        preferencesStore = prefs,
                    ).also { INSTANCE = it }
                }
            }
        }
    }
}
