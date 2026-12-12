package com.pdm.healthspan.data.repository

import com.pdm.healthspan.data.local.exercise.ExerciseType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.ZoneId
import kotlin.time.Clock
import kotlin.time.Instant

data class PositionData(
    val time: Long,
    val lat: Double,
    val lon: Double,
    val altitude: Double?,
    val accuracy: Float,
    val speed: Float?
)

data class TrackingData(
    // State
    val tracking: Boolean = false,

    // Time data
    val start: Instant = Clock.System.now(),
    val end: Instant? = null,
    val zone: ZoneId = ZoneId.systemDefault(),
    val type: ExerciseType = ExerciseType.entries.first(),

    // Raw Data
    val usedStepSensor: Boolean = false,
    val usedLocationSensor: Boolean = false,
    val positions: List<PositionData> = emptyList(),
    val steps: Int? = null, // Also used by UI

    // Data for UI
    val initialElevation: Float? = null,
    val elevation: Float? = null,
    val distance: Float? = null,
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