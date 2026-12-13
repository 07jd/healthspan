package com.pdm.healthspan.ui.setup

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.preferences.Preferences
import com.pdm.healthspan.ui.setup.screens.FinalScreen
import com.pdm.healthspan.ui.setup.screens.HealthConnectScreen
import com.pdm.healthspan.ui.setup.screens.ObjectivesScreen
import com.pdm.healthspan.ui.setup.screens.PermissionsScreen
import com.pdm.healthspan.ui.setup.screens.RemindersScreen
import com.pdm.healthspan.ui.setup.screens.WelcomeScreen

private enum class SetupScreen {
    WELCOME,
    PERMISSIONS,
    HEALTH_CONNECT,
    OBJECTIVES,
    REMINDERS,
    FINAL
}

@Composable
fun SetupScreen(
    onEvent: (SetupEvent) -> Unit,
    permSet: Set<String>,
    preferences: Preferences
) {
    var destination by rememberSaveable { mutableStateOf(SetupScreen.WELCOME) }
    fun nextScreen() {
        if (destination == SetupScreen.FINAL) {
            onEvent(SetupEvent.Finish)
        } else {
            destination = SetupScreen.entries[destination.ordinal+1]
        }
    }

    fun previousScreen() {
        if (destination.ordinal == 0) return
        destination = SetupScreen.entries[destination.ordinal-1]
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 60.dp)
            ) {
                Text(
                    text = stringResource(R.string.setup_title),
                    textAlign = TextAlign.Left,
                    fontSize = 45.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 50.sp,
                    style = MaterialTheme.typography.headlineLarge,
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                val progressAnimated by animateFloatAsState(
                    targetValue = destination.ordinal.toFloat() / (SetupScreen.entries.size.toFloat() - 1.0f),
                    animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec
                )

                LinearProgressIndicator(
                    progress = { progressAnimated },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    drawStopIndicator = {})
            }
        },
        bottomBar = {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .padding(bottom = 25.dp)
                    .padding(horizontal = 25.dp)
            ) {
                // This is to avoid buggy animation when one button expands
                val spaceBetweenButtons = 15.dp
                val backButtonWidth = maxWidth * 0.3f

                Row(modifier = Modifier.fillMaxSize()) {
                    Button(
                        modifier = Modifier
                            .fillMaxHeight()
                            .animateContentSize()
                            .width(
                                if (destination != SetupScreen.WELCOME) backButtonWidth
                                else 0.dp
                            ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ), onClick = {
                            previousScreen()
                        }
                    ) {
                        Text(stringResource(R.string.back))
                    }

                    Spacer(
                        modifier = Modifier
                            .animateContentSize()
                            .width(
                                if (destination != SetupScreen.WELCOME) spaceBetweenButtons
                                else 0.dp
                            )
                    )


                    // Next button
                    Button(
                        modifier = Modifier.fillMaxSize(),
                        onClick = { nextScreen() }
                    ) {
                        if (destination == SetupScreen.FINAL) {
                            Text(stringResource(R.string.end))
                        } else {
                            Text(stringResource(R.string.next))
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
            BackHandler(enabled = destination.ordinal > 0) { previousScreen() }

            AnimatedContent(
                targetState = destination,
                transitionSpec = {
                    val direction = if (targetState.ordinal > initialState.ordinal) { 1 } else { -1 }
                    slideInHorizontally { it * direction } togetherWith slideOutHorizontally { it * -direction }
                }
            ) { screen ->
                when(screen) {
                    SetupScreen.WELCOME -> WelcomeScreen()
                    SetupScreen.PERMISSIONS -> PermissionsScreen()
                    SetupScreen.HEALTH_CONNECT -> HealthConnectScreen(permSet)
                    SetupScreen.OBJECTIVES -> ObjectivesScreen(preferences) { onEvent(it) }
                    SetupScreen.REMINDERS -> RemindersScreen(preferences) { onEvent(it) }
                    SetupScreen.FINAL -> FinalScreen()
                }
            }
        }
    }
}