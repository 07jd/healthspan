package com.pdm.healthspan.data.local.preferences

data class Preferences(
    // Daily step objective
    val dailyStepObjective: Int = default.dailyStepObjective,

    // If null don't bother the user
    val reminderToMoveMinutes: Int? = default.reminderToMoveMinutes,

    // Time range that we can notify user
    // Offset is stored in a pair of long representing the minutes since 0:00
    val reminderToMoveTimeRange: Pair<Int, Int> = default.reminderToMoveTimeRange,

    val setupDone: Boolean = false
) {
    companion object {
        val default = Preferences(
            dailyStepObjective = 5000,
            reminderToMoveMinutes = null,
            reminderToMoveTimeRange = 10*60 to 21*60
        )
    }
}

