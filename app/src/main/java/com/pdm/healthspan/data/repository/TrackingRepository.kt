package com.pdm.healthspan.data.repository

import com.pdm.healthspan.data.local.exercise.ExerciseType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.ZoneId
import kotlin.time.Clock
import kotlin.time.Instant

data class TrackingData(
    val tracking: Boolean = false,
    val start: Instant = Clock.System.now(),
    val end: Instant? = null,
    val zone: ZoneId = ZoneId.systemDefault(),
    val type: ExerciseType = ExerciseType.entries.first(),
    val distance: Float = 0f,
    val steps: Int = 0
)

object TrackingRepository {
    private val _state = MutableStateFlow(TrackingData())
    val uiState = _state.asStateFlow()

    fun update(newState: (TrackingData) -> TrackingData) {
        _state.update(newState)
    }

    fun reset() {
        _state.update { TrackingData() }
    }
}