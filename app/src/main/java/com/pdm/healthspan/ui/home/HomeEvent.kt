package com.pdm.healthspan.ui.home

sealed interface HomeEvent {
    object NextWeek: HomeEvent
    object PreviousWeek: HomeEvent
    object CurrentWeek: HomeEvent
    object Refresh: HomeEvent
}