package com.pdm.healthspan.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.preferences.Preferences
import com.pdm.healthspan.data.repository.HealthConnectStatus
import com.pdm.healthspan.ui.exercises.Exercises
import com.pdm.healthspan.ui.home.Home
import com.pdm.healthspan.ui.home.HomeViewModel
import com.pdm.healthspan.ui.settings.Settings
import com.pdm.healthspan.ui.settings.SettingsViewModel

private enum class Destination(
    @StringRes val label: Int,
    @DrawableRes val activeIcon: Int,
    @DrawableRes val inactiveIcon: Int
) {
    HOME(R.string.home,  R.drawable.ic_house_fill, R.drawable.ic_house),
    EXERCISES(R.string.exercises, R.drawable.ic_clipboard_heart_fill, R.drawable.ic_clipboard_heart),
    SETTINGS(R.string.settings, R.drawable.ic_gear_fill, R.drawable.ic_gear),
}

@Composable
fun AppScreen(
    viewModel: AppViewModel,
    preferences: Preferences
) {
    var currentDestination by rememberSaveable { mutableStateOf(Destination.HOME) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            Destination.entries.forEach {
                val isSelected = it == currentDestination

                item(
                    icon = {
                        AnimatedContent(
                            targetState = isSelected,
                            transitionSpec = { scaleIn() + fadeIn() togetherWith scaleOut() + fadeOut() }
                        ) { selected ->
                            Icon(
                                painter = painterResource(
                                    if(selected) {
                                        it.activeIcon
                                    } else {
                                        it.inactiveIcon
                                    }
                                ),
                                contentDescription = stringResource(it.label)
                            )
                        }
                    },
                    label = { Text(stringResource(it.label)) },
                    selected = isSelected,
                    onClick = { if(!isSelected) currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            AnimatedContent(
                targetState = currentDestination,
                transitionSpec = {
                    // Obs: Assumes items are displayed on the same order as the enum
                    val direction = if (targetState.ordinal > initialState.ordinal) { 1 } else { -1 }
                    slideInHorizontally { it * direction } togetherWith slideOutHorizontally { it * -direction }
                }
            ) { current ->
                when (current) {
                    Destination.HOME -> {
                        val homeViewModel = viewModel {
                            HomeViewModel(
                                viewModel.preferencesManager.dailyStepObjective,
                                viewModel.biometricRepository
                            )
                        }

                        val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
                        Home(
                            parentPadding = innerPadding,
                            uiState = uiState,
                            onEvent = homeViewModel::onEvent
                        )
                    }
                    Destination.EXERCISES -> {
                        Exercises(innerPadding)
                    }
                    Destination.SETTINGS -> {
                        val settingsViewModel = viewModel {
                            SettingsViewModel(viewModel.preferencesManager)
                        }

                        val healthConnectPresent = remember {
                            viewModel.healthConnect.validate() == HealthConnectStatus.OK
                        }

                        Settings(
                            parentPadding = innerPadding,
                            preferences = preferences,
                            healthConnectPresent = healthConnectPresent,
                            onEvent = settingsViewModel::onEvent
                        )
                    }
                }
            }
        }
    }
}