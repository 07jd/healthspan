package com.pdm.healthspan.data.local.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PreferencesManager(
    private val context: Context
) {
    val dailyStepObjective: Flow<Int> = context.appDataStore.data.map { preferences ->
        preferences[PreferencesKeys.dailyStepObjective] ?: Preferences.default.dailyStepObjective
    }

    val reminderToMoveMinutes: Flow<Int?> = context.appDataStore.data.map { preferences ->
        val value = preferences[PreferencesKeys.reminderToMoveMinutes]

        if (value == null || value <= 0) {
            null
        } else {
            value
        }
    }

    val reminderToMoveTimeRange: Flow<Pair<Int, Int>> = context.appDataStore.data.map { preferences ->
        preferences[PreferencesKeys.reminderToMoveTimeRange]?.split(",")?.let { ranges ->
            try {
                ranges[0].toInt() to ranges[1].toInt()
            } catch (_: Exception) {
                Preferences.default.reminderToMoveTimeRange
            }
        } ?: Preferences.default.reminderToMoveTimeRange
    }

    val setupDone: Flow<Boolean> = context.appDataStore.data.map { preferences ->
        preferences[PreferencesKeys.setupDone] ?: false
    }

    suspend fun setSetup(state: Boolean) {
        context.appDataStore.edit { preferences ->
            preferences[PreferencesKeys.setupDone] = state
        }
    }

    suspend fun setReminderToMoveMinutes(state: Int?) {
        context.appDataStore.edit { preferences ->
            preferences[PreferencesKeys.reminderToMoveMinutes] = state ?: -1
        }
    }

    suspend fun setReminderToMoveTimeRange(range: Pair<Int, Int>) {
        context.appDataStore.edit { preferences ->
            preferences[PreferencesKeys.reminderToMoveTimeRange] = "${range.first},${range.second}"
        }
    }

    suspend fun setDailyStepObjective(objective: Int) {
        context.appDataStore.edit { preferences ->
            preferences[PreferencesKeys.dailyStepObjective] = objective
        }
    }
}