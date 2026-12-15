package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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
        )
    }

    suspend fun getPreferencesOnce(): WidgetPreferences = preferencesFlow.first()

    suspend fun setTheme(preset: GlassThemePreset) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.THEME_ID] = preset.id
        }
    }

    suspend fun setWidgetMinimized(minimized: Boolean) {
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.WIDGET_MINIMIZED] = minimized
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
        val snapped = ((percent.coerceIn(0, 100) + 5) / 10) * 10
        context.glassNoteDataStore.edit { prefs ->
            prefs[Keys.WIDGET_TRANSPARENCY] = snapped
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
}
