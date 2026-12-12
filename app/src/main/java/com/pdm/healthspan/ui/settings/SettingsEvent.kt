package com.pdm.healthspan.ui.settings

sealed interface SettingsEvent {
    object SetReminderToMoveTimeToDefault: SettingsEvent
    object SetReminderToMoveTimeToDisabled: SettingsEvent
    data class SetStepGoal(val value: Int): SettingsEvent
    data class SetMoveTimeout(val value: Int): SettingsEvent
    data class SetTimeRange(val value: Pair<Int, Int>): SettingsEvent
}