package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CalendarMarkStyle
import com.example.model.GlassThemePreset
import com.example.model.StrikeoutStyle
import com.example.model.WidgetCornerStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.glassNoteDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "glass_note_preferences"
)

data class WidgetPreferences(
    val themePreset: GlassThemePreset = GlassThemePreset.AMBER_STICKY,
    val isWidgetMinimized: Boolean = false,
    val showCompletedInWidget: Boolean = true,
    val widgetTransparency: Int = 20,
    val minimizedCornerStyle: WidgetCornerStyle = WidgetCornerStyle.ROUND,
    val expandedCornerStyle: WidgetCornerStyle = WidgetCornerStyle.ROUND,
    val strikeoutStyle: StrikeoutStyle = StrikeoutStyle.REGULAR,
    val completionCelebrationEnabled: Boolean = true,
    val strikeoutVibrationEnabled: Boolean = true,
    val completionSoundEnabled: Boolean = true,
    val isLightMode: Boolean = false,
    val calendarMarkStyle: CalendarMarkStyle = CalendarMarkStyle.GREEN_FILL,
    val isHabitWidgetMinimized: Boolean = false,
    val habitCelebrationEnabled: Boolean = true,
)

class WidgetPreferencesStore(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("selected_theme_id")
        val WIDGET_MINIMIZED = booleanPreferencesKey("is_widget_minimized")
        val SHOW_COMPLETED_IN_WIDGET = booleanPreferencesKey("show_completed_in_widget")
        val WIDGET_TRANSPARENCY = intPreferencesKey("widget_transparency_percent")
        val MINIMIZED_CORNER_ID = stringPreferencesKey("minimized_corner_style_id")
        val EXPANDED_CORNER_ID = stringPreferencesKey("expanded_corner_style_id")
        val STRIKEOUT_STYLE_ID = stringPreferencesKey("strikeout_style_id")
        val COMPLETION_CELEBRATION_ENABLED = booleanPreferencesKey("completion_celebration_enabled")
        val STRIKEOUT_VIBRATION_ENABLED = booleanPreferencesKey("strikeout_vibration_enabled")
        val COMPLETION_SOUND_ENABLED = booleanPreferencesKey("completion_sound_enabled")
        val IS_LIGHT_MODE = booleanPreferencesKey("is_light_mode")
        val CALENDAR_MARK_STYLE_ID = stringPreferencesKey("habit_calendar_mark_style_id")
        val HABIT_WIDGET_MINIMIZED = booleanPreferencesKey("is_habit_widget_minimized")
        val HABIT_CELEBRATION_ENABLED = booleanPreferencesKey("habit_completion_celebration_enabled")
    }

    val preferencesFlow: Flow<WidgetPreferences> = context.glassNoteDataStore.data.map { prefs ->
        val rawTransparency = prefs[Keys.WIDGET_TRANSPARENCY] ?: 20
        WidgetPreferences(
            themePreset = GlassThemePreset.fromId(prefs[Keys.THEME_ID]),
            isWidgetMinimized = prefs[Keys.WIDGET_MINIMIZED] ?: false,
            showCompletedInWidget = prefs[Keys.SHOW_COMPLETED_IN_WIDGET] ?: true,
            widgetTransparency = rawTransparency.coerceIn(0, 100),
            minimizedCornerStyle = WidgetCornerStyle.fromId(prefs[Keys.MINIMIZED_CORNER_ID]),
            expandedCornerStyle = WidgetCornerStyle.fromId(prefs[Keys.EXPANDED_CORNER_ID]),
            strikeoutStyle = StrikeoutStyle.fromId(prefs[Keys.STRIKEOUT_STYLE_ID]),
            completionCelebrationEnabled = prefs[Keys.COMPLETION_CELEBRATION_ENABLED] ?: true,
            strikeoutVibrationEnabled = prefs[Keys.STRIKEOUT_VIBRATION_ENABLED] ?: true,
            completionSoundEnabled = prefs[Keys.COMPLETION_SOUND_ENABLED] ?: true,
            isLightMode = prefs[Keys.IS_LIGHT_MODE] ?: false,
            calendarMarkStyle = CalendarMarkStyle.fromId(prefs[Keys.CALENDAR_MARK_STYLE_ID]),
            isHabitWidgetMinimized = prefs[Keys.HABIT_WIDGET_MINIMIZED] ?: false,
            habitCelebrationEnabled = prefs[Keys.HABIT_CELEBRATION_ENABLED] ?: true,
        )
    }

    suspend fun getPreferencesOnce(): WidgetPreferences = preferencesFlow.first()

    suspend fun setTheme(preset: GlassThemePreset) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.THEME_ID] = preset.id
        }
    }

    suspend fun toggleWidgetMinimized(): Boolean {
        var newValue = false
        context.glassNoteDataStore.edit { prefs ->
            val current = prefs[Keys.WIDGET_MINIMIZED] ?: false
            newValue = !current
            prefs[Keys.WIDGET_MINIMIZED] = newValue
        }
        return newValue
    }

    suspend fun setShowCompletedInWidget(show: Boolean) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.SHOW_COMPLETED_IN_WIDGET] = show
        }
    }

    suspend fun setWidgetTransparency(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.WIDGET_TRANSPARENCY] = clamped
        }
    }

    suspend fun setMinimizedCornerStyle(style: WidgetCornerStyle) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.MINIMIZED_CORNER_ID] = style.id
        }
    }

    suspend fun setExpandedCornerStyle(style: WidgetCornerStyle) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.EXPANDED_CORNER_ID] = style.id
        }
    }

    suspend fun setStrikeoutStyle(style: StrikeoutStyle) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.STRIKEOUT_STYLE_ID] = style.id
        }
    }

    suspend fun setCompletionCelebrationEnabled(enabled: Boolean) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.COMPLETION_CELEBRATION_ENABLED] = enabled
        }
    }

    suspend fun setStrikeoutVibrationEnabled(enabled: Boolean) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.STRIKEOUT_VIBRATION_ENABLED] = enabled
        }
    }

    suspend fun setCompletionSoundEnabled(enabled: Boolean) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.COMPLETION_SOUND_ENABLED] = enabled
        }
    }

    suspend fun setLightMode(isLight: Boolean) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.IS_LIGHT_MODE] = isLight
        }
    }

    suspend fun setCalendarMarkStyle(style: CalendarMarkStyle) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.CALENDAR_MARK_STYLE_ID] = style.id
        }
    }

    suspend fun toggleHabitWidgetMinimized(): Boolean {
        var newValue = false
        context.glassNoteDataStore.edit { prefs ->
            val current = prefs[Keys.HABIT_WIDGET_MINIMIZED] ?: false
            newValue = !current
            prefs[Keys.HABIT_WIDGET_MINIMIZED] = newValue
        }
        return newValue
    }

    suspend fun setHabitCelebrationEnabled(enabled: Boolean) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.HABIT_CELEBRATION_ENABLED] = enabled
        }
    }
}
