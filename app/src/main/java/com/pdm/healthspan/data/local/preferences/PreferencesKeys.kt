package com.pdm.healthspan.data.local.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.appDataStore by preferencesDataStore(
    name = "preferences"
)

object PreferencesKeys {
    val dailyStepObjective = intPreferencesKey("dailyStepObjective")
    val reminderToMoveMinutes = intPreferencesKey("reminderToMoveMinutes")
    val reminderToMoveTimeRange = stringPreferencesKey("reminderToMoveTimeRange")
    val setupDone = booleanPreferencesKey("setupDone")
}