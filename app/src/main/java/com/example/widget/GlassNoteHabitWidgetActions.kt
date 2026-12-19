package com.example.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.example.data.repository.HabitRepository
import com.example.util.SoundEffectPlayer
import com.example.util.StrikeoutHaptics

class ToggleHabitTodayAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val habitId = parameters[KEY_HABIT_ID] ?: return
        val repository = HabitRepository.getInstance(context)
        val nowCompleted = repository.toggleHabitForDate(habitId)
        val prefs = repository.getPreferencesOnce()
        if (nowCompleted) {
            if (prefs.strikeoutVibrationEnabled) {
                StrikeoutHaptics.playStrikeoutFeel(context)
            }
            if (prefs.completionSoundEnabled) {
                SoundEffectPlayer.playCheckOffChime(context)
            }
        } else if (prefs.completionSoundEnabled) {
            SoundEffectPlayer.playUncheckTap(context)
        }
    }

    companion object {
        val KEY_HABIT_ID = ActionParameters.Key<Long>("habit_id")
    }
}

class ToggleMinimizeHabitWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        HabitRepository.getInstance(context).toggleHabitWidgetMinimized()
    }
}
