package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.HabitEntity
import com.example.data.local.WidgetPreferences
import com.example.data.repository.HabitRepository
import com.example.model.CalendarMarkStyle
import com.example.model.StrikeoutStyle
import com.example.util.HabitDateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HabitItemUi(
    val habit: HabitEntity,
    val isDoneToday: Boolean,
    val currentStreak: Int,
    val completedDateKeys: Set<Int>,
)

data class HabitTrackerUiState(
    val habits: List<HabitItemUi> = emptyList(),
    val selectedHabitId: Long? = null,
    val logsByDateKey: Map<Int, Set<Long>> = emptyMap(),
    val displayedYear: Int = HabitDateUtils.yearOf(HabitDateUtils.todayDateKey()),
    val displayedMonth: Int = HabitDateUtils.monthOf(HabitDateUtils.todayDateKey()),
    val todayKey: Int = HabitDateUtils.todayDateKey(),
    val preferences: WidgetPreferences = WidgetPreferences(),
    val isLoaded: Boolean = false,
) {
    val doneTodayCount: Int get() = habits.count { it.isDoneToday }
    val selectedHabit: HabitItemUi? get() = habits.firstOrNull { it.habit.id == selectedHabitId }
}

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HabitRepository.getInstance(application)
    private val todayKey = HabitDateUtils.todayDateKey()
    private val selectedHabitIdFlow = MutableStateFlow<Long?>(null)
    private val displayedMonthFlow = MutableStateFlow(
        HabitDateUtils.yearOf(todayKey) to HabitDateUtils.monthOf(todayKey)
    )

    val uiState: StateFlow<HabitTrackerUiState> = combine(
        repository.habitsFlow,
        repository.logsFlow,
        repository.preferencesFlow,
        selectedHabitIdFlow,
        displayedMonthFlow,
    ) { habits, logs, prefs, selectedId, (year, month) ->
        val logsByHabit = logs.groupBy({ it.habitId }, { it.dateKey })
        val logsByDate = logs.groupBy({ it.dateKey }, { it.habitId }).mapValues { it.value.toSet() }
        val activeToday = HabitDateUtils.todayDateKey()

        val habitItems = habits.map { habit ->
            val completedSet = logsByHabit[habit.id]?.toSet().orEmpty()
            HabitItemUi(
                habit = habit,
                isDoneToday = activeToday in completedSet,
                currentStreak = HabitDateUtils.currentStreak(completedSet, activeToday),
                completedDateKeys = completedSet,
            )
        }

        val resolvedSelectedId = if (selectedId != null && habitItems.any { it.habit.id == selectedId }) {
            selectedId
        } else {
            null
        }

        HabitTrackerUiState(
            habits = habitItems,
            selectedHabitId = resolvedSelectedId,
            logsByDateKey = logsByDate,
            displayedYear = year,
            displayedMonth = month,
            todayKey = activeToday,
            preferences = prefs,
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HabitTrackerUiState(),
    )

    fun selectHabit(habitId: Long?) {
        selectedHabitIdFlow.value = habitId
    }

    fun shiftMonth(deltaMonths: Int) {
        val (year, month) = displayedMonthFlow.value
        displayedMonthFlow.value = HabitDateUtils.shiftMonth(year, month, deltaMonths)
    }

    fun addHabit(title: String) {
        viewModelScope.launch {
            repository.addHabit(title)
        }
    }

    fun updateHabitTitle(habitId: Long, title: String) {
        viewModelScope.launch {
            repository.updateHabitTitle(habitId, title)
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            if (selectedHabitIdFlow.value == habitId) {
                selectedHabitIdFlow.value = null
            }
            repository.deleteHabit(habitId)
        }
    }

    fun toggleHabitForDate(habitId: Long, dateKey: Int = HabitDateUtils.todayDateKey()) {
        viewModelScope.launch {
            repository.toggleHabitForDate(habitId, dateKey)
        }
    }

    fun setCalendarMarkStyle(style: CalendarMarkStyle) {
        viewModelScope.launch {
            repository.setCalendarMarkStyle(style)
        }
    }

    fun setWidgetTransparency(percent: Int) {
        viewModelScope.launch {
            repository.setWidgetTransparency(percent)
        }
    }

    fun setStrikeoutStyle(style: StrikeoutStyle) {
        viewModelScope.launch {
            repository.setStrikeoutStyle(style)
        }
    }

    fun setHabitCelebrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHabitCelebrationEnabled(enabled)
        }
    }

    fun toggleHabitWidgetMinimized() {
        viewModelScope.launch {
            repository.toggleHabitWidgetMinimized()
        }
    }
}
