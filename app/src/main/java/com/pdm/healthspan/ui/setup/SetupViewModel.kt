package com.pdm.healthspan.ui.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdm.healthspan.data.local.preferences.PreferencesManager
import kotlinx.coroutines.launch

class SetupViewModel(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    fun onEvent(event: SetupEvent) {
        viewModelScope.launch {
            when(event) {
                SetupEvent.Finish -> preferencesManager.setSetup(true)
                is SetupEvent.SetMoveTimeout -> preferencesManager.setReminderToMoveMinutes(event.data)
                is SetupEvent.SetStepGoal -> preferencesManager.setDailyStepObjective(event.data)
                is SetupEvent.SetTimeRange -> preferencesManager.setReminderToMoveTimeRange(event.data)
            }
        }
    }
}