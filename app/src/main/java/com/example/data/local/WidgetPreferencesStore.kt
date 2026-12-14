package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GlassThemePreset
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
)

class WidgetPreferencesStore(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("selected_theme_id")
        val WIDGET_MINIMIZED = booleanPreferencesKey("is_widget_minimized")
        val SHOW_COMPLETED_IN_WIDGET = booleanPreferencesKey("show_completed_in_widget")
    }

    val preferencesFlow: Flow<WidgetPreferences> = context.glassNoteDataStore.data.map { prefs ->
        WidgetPreferences(
            themePreset = GlassThemePreset.fromId(prefs[Keys.THEME_ID]),
            isWidgetMinimized = prefs[Keys.WIDGET_MINIMIZED] ?: false,
            showCompletedInWidget = prefs[Keys.SHOW_COMPLETED_IN_WIDGET] ?: true,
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
}
