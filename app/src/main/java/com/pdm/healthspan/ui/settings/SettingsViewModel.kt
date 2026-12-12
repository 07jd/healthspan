package com.pdm.healthspan.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdm.healthspan.data.local.preferences.PreferencesManager
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesManager: PreferencesManager
) : ViewModel() {
    val defaultReminderToMoveMinutes = 60 * 3

    fun onEvent(event: SettingsEvent) {
        viewModelScope.launch {
            when(event) {
                is SettingsEvent.SetMoveTimeout -> preferencesManager.setReminderToMoveMinutes(event.value)
                SettingsEvent.SetReminderToMoveTimeToDefault -> preferencesManager.setReminderToMoveMinutes(defaultReminderToMoveMinutes)
                is SettingsEvent.SetStepGoal -> preferencesManager.setDailyStepObjective(event.value)
                SettingsEvent.SetReminderToMoveTimeToDisabled -> preferencesManager.setReminderToMoveMinutes(null)
                is SettingsEvent.SetTimeRange -> preferencesManager.setReminderToMoveTimeRange(event.value)
            }
        }
    }
}