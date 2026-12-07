package com.pdm.healthspan.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pdm.healthspan.ui.components.CircleGraph
import com.pdm.healthspan.ui.components.StepsStreakCard
import com.pdm.healthspan.ui.components.WeeklyDataBarChart

@Composable
fun Home(
    parentPadding: PaddingValues,
    uiState: HomeState,
    onEvent: (HomeEvent) -> Unit
) {
    PullToRefreshBox(
        isRefreshing = uiState.refreshing,
        onRefresh = { onEvent(HomeEvent.Refresh) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(parentPadding)
                .padding(horizontal = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            CircleGraph(
                data = uiState.stepsToday to uiState.stepsObjective
            )

            StepsStreakCard(
                quantity = uiState.stepsStreak,
                todayIsDone = (uiState.stepsToday >= uiState.stepsObjective)
            )

            WeeklyDataBarChart(
                data = uiState.stepsData,
                objective = uiState.stepsObjective,
                onNextWeek = { onEvent(HomeEvent.NextWeek) },
                onPreviousWeek = { onEvent(HomeEvent.PreviousWeek) },
                onResetToCurrentWeek = { onEvent(HomeEvent.CurrentWeek) }
            )
        }
    }
}