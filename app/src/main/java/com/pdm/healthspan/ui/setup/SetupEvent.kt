package com.pdm.healthspan.ui.setup

sealed interface SetupEvent {
    data class SetStepGoal(val data: Int): SetupEvent
    data class SetMoveTimeout(val data: Int?): SetupEvent
    data class SetTimeRange(val data: Pair<Int, Int>): SetupEvent
    object Finish: SetupEvent
}