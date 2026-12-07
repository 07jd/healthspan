package com.pdm.healthspan.ui.home

import java.time.LocalDate

data class HomeState(
    val refreshing: Boolean = false,
    val stepsData: List<Pair<LocalDate, Int>> = emptyList(),
    val stepsObjective: Int = 5000,
    val stepsStreak: Int = 0,
    val stepsToday: Int = 0,
    val distanceToday: Int = 0
)