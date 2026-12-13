package com.pdm.healthspan.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdm.healthspan.data.repository.BiometricRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.time.Duration.Companion.seconds

class HomeViewModel(
    dailyStepObjective: Flow<Int>,
    private val biometricRepository: BiometricRepository
) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())

    private val stepsStreak = dailyStepObjective
        .distinctUntilChanged()
        .map { biometricRepository.getStepsStreak(it) }

    val uiState = combine(
        _state,
        dailyStepObjective,
        stepsStreak
    ) { state, stepsObjective, stepsStreak ->
        state.copy(
            stepsObjective = stepsObjective,
            stepsStreak = stepsStreak
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5.seconds.inWholeMilliseconds),
        initialValue = HomeState()
    )

    init {
        viewModelScope.launch {
            refreshData(updateRefresh = false)
            biometricRepository.syncExercises()
        }
    }

    // Returns oldest date of the associated weekly step data
    private fun getOldestDate() : LocalDate {
        return _state.value.stepsData.maxOfOrNull { it.first } ?: LocalDate.now()
    }

    private fun refreshData(updateRefresh: Boolean = true) {
        viewModelScope.launch {
            if (updateRefresh) _state.update { it.copy(refreshing = true) }
            if (updateRefresh) biometricRepository.wipeCache()

            val reference = getOldestDate()
            val weeklySteps = biometricRepository.getWeeklySteps(reference)
            val dailySteps = biometricRepository.getDailySteps()

            biometricRepository.syncExercises()
            _state.update {
                it.copy(
                    refreshing = false,
                    stepsToday = dailySteps,
                    stepsData = weeklySteps
                )
            }
        }
    }

    fun onEvent(event: HomeEvent) {
        viewModelScope.launch {
            when(event) {
                HomeEvent.CurrentWeek -> {
                    _state.update {
                        it.copy(
                            stepsData = biometricRepository.getWeeklySteps()
                        )
                    }
                }
                HomeEvent.PreviousWeek, HomeEvent.NextWeek -> {
                    val oldest = getOldestDate()
                    val newReference = if(event is HomeEvent.NextWeek) {
                        oldest.plusDays(7)
                    } else {
                        oldest.minusDays(7)
                    }

                    val data = biometricRepository.getWeeklySteps(newReference)

                    _state.update { it.copy(stepsData = data) }
                }
                HomeEvent.Refresh -> refreshData()
            }
        }
    }
}