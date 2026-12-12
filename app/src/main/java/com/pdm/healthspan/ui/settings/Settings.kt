package com.pdm.healthspan.ui.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.health.connect.client.HealthConnectClient
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.preferences.Preferences
import com.pdm.healthspan.ui.components.IntInputDialog
import com.pdm.healthspan.ui.components.SettingCard
import com.pdm.healthspan.ui.components.SettingSection
import com.pdm.healthspan.ui.components.SettingTextCard
import com.pdm.healthspan.ui.components.TimeInputDialog
import com.pdm.healthspan.ui.components.TopBarText
import java.text.NumberFormat

@Composable
fun Settings(
    parentPadding: PaddingValues,
    preferences: Preferences,
    healthConnectPresent: Boolean,
    onEvent: (SettingsEvent) -> Unit
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(parentPadding),
        topBar = { TopBarText(R.string.settings) }
    ) { innerPadding ->
        var stepObjectiveDialog by rememberSaveable { mutableStateOf(false) }
        var reminderTimeoutDialog by rememberSaveable { mutableStateOf(false) }

        // Time picker
        var timePickerDialog by rememberSaveable { mutableStateOf(false) }
        var isEndTime by rememberSaveable { mutableStateOf(false) }

        if (stepObjectiveDialog) {
            IntInputDialog(
                initialValue = preferences.dailyStepObjective,
                onConfirm = { onEvent(SettingsEvent.SetStepGoal(it)); stepObjectiveDialog = false },
                onDismiss = { stepObjectiveDialog = false },
                titleRes = R.string.step_goal,
                valueRange = (250..100_000),
                unit = stringResource(R.string.steps)
            )
        }

        if (reminderTimeoutDialog) {
            IntInputDialog(
                titleRes = R.string.reminder_timeout,
                valueRange = (1..23),
                initialValue = preferences.reminderToMoveMinutes?.div(60),
                onConfirm = { onEvent(SettingsEvent.SetMoveTimeout(it*60)); reminderTimeoutDialog = false },
                onDismiss = { reminderTimeoutDialog = false},
                unit = "h"
            )
        }

        if (timePickerDialog) {
            TimeInputDialog(
                titleRes = if (isEndTime) R.string.end_past else R.string.start_past,
                onDismiss = { timePickerDialog = false },
                onConfirm = {
                    val newRange = if (isEndTime) {
                        preferences.reminderToMoveTimeRange.first to it
                    } else {
                        it to preferences.reminderToMoveTimeRange.second
                    }

                    onEvent(SettingsEvent.SetTimeRange(newRange))
                    timePickerDialog = false
                },
                initialValue = if(isEndTime) preferences.reminderToMoveTimeRange.second
                               else preferences.reminderToMoveTimeRange.first,
                referenceValue = if (isEndTime) preferences.reminderToMoveTimeRange.first
                                 else preferences.reminderToMoveTimeRange.second,
                shouldBeAfter = isEndTime
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top)
        ) {
            // Health connect
            val context = LocalContext.current
            var hasToDownloadApp by remember { mutableStateOf(!healthConnectPresent) }

            // Health connect
            SettingSection(
                textRes = R.string.health_connect
            ) {
                SettingCard(
                    iconRes = R.drawable.ic_health_connect,
                    text = stringResource(R.string.health_connect),
                    rightSideContent = null,
                    onClick = {
                        val intent = if (hasToDownloadApp) {
                            val packageName = "com.google.android.apps.healthdata"
                            Intent(
                                Intent.ACTION_VIEW,
                                "https://play.google.com/store/apps/details?id=$packageName".toUri()
                            )
                        } else {
                            Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)
                                .putExtra(Intent.EXTRA_PACKAGE_NAME, context.packageName)
                        }

                        try {
                            context.startActivity(intent)
                            hasToDownloadApp = false
                        } catch (e: ActivityNotFoundException) {
                            e.printStackTrace()
                            hasToDownloadApp = true
                        }
                    }
                )
            }

            // Steps
            SettingSection(
                textRes = R.string.steps
            ) {
                // Step goal
                SettingTextCard(
                    leftText  = stringResource(R.string.step_goal),
                    rightText = NumberFormat.getInstance().format(preferences.dailyStepObjective),
                    onClick   = { stepObjectiveDialog = true }
                )
            }

            // Reminder
            SettingSection(
                textRes = R.string.reminders,
                bottomDivider = false
            ) {
                // Reminder to move
                SettingCard(
                    text = stringResource(R.string.reminder_to_move),
                    rightSideContent = {
                        Switch(
                            checked = preferences.reminderToMoveMinutes != null,
                            onCheckedChange = {
                                if (it) {
                                    onEvent(SettingsEvent.SetReminderToMoveTimeToDefault)
                                } else {
                                    onEvent(SettingsEvent.SetReminderToMoveTimeToDisabled)
                                }
                            }
                        )
                    }
                )

                // Move timeout
                SettingTextCard(
                    leftText = stringResource(R.string.reminder_to_move_timeout),
                    rightText = if(preferences.reminderToMoveMinutes == null) "----"
                    else {
                        val hours = preferences.reminderToMoveMinutes / 60
                        "${hours}h"
                    },
                    onClick = { reminderTimeoutDialog = true }
                )
            }

            // Reminder time ranges
            SettingSection(
                textRes = R.string.reminder_to_move_timerange,
                bottomDivider = false
            ) {
                val times = remember(preferences.reminderToMoveTimeRange) {
                    val startHour = preferences.reminderToMoveTimeRange.first / 60
                    val startMinute = preferences.reminderToMoveTimeRange.first - startHour*60

                    val endHour = preferences.reminderToMoveTimeRange.second / 60
                    val endMinute = preferences.reminderToMoveTimeRange.second - endHour*60

                    val formating = "%02d:%02d"

                    formating.format(startHour, startMinute) to
                    formating.format(endHour, endMinute)
                }

                // Start
                SettingTextCard(
                    leftText = stringResource(R.string.start_past),
                    rightText = times.first,
                    onClick = { timePickerDialog = true; isEndTime = false }
                )

                // End
                SettingTextCard(
                    leftText = stringResource(R.string.end_past),
                    rightText = times.second,
                    onClick = { timePickerDialog = true; isEndTime = true }
                )
            }

            // Padding for scrolling
            Spacer(modifier = Modifier.height(50.dp))
        }
    }
}