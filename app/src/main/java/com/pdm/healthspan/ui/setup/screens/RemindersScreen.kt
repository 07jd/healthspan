package com.pdm.healthspan.ui.setup.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.preferences.Preferences
import com.pdm.healthspan.ui.components.IntInputDialog
import com.pdm.healthspan.ui.components.SettingCard
import com.pdm.healthspan.ui.components.SettingSection
import com.pdm.healthspan.ui.components.SettingTextCard
import com.pdm.healthspan.ui.components.TimeInputDialog
import com.pdm.healthspan.ui.setup.SetupEvent

@Composable
fun RemindersScreen(
    preferences: Preferences,
    onEvent: (SetupEvent) -> Unit
) {
    var reminderTimeoutDialog by rememberSaveable { mutableStateOf(false) }
    var timePickerDialog by rememberSaveable { mutableStateOf(false) }
    var isEndTime by rememberSaveable { mutableStateOf(false) }

    if (reminderTimeoutDialog) {
        IntInputDialog(
            titleRes = R.string.reminder_timeout,
            valueRange = (1..23),
            initialValue = preferences.reminderToMoveMinutes?.div(60),
            onConfirm = { onEvent(SetupEvent.SetMoveTimeout(it*60)); reminderTimeoutDialog = false },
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

                onEvent(SetupEvent.SetTimeRange(newRange))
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
        modifier = Modifier.fillMaxSize().padding(12.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top)
    ) {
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
                                onEvent(SetupEvent.SetMoveTimeout(3*60))
                            } else {
                                onEvent(SetupEvent.SetMoveTimeout(null))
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
    }
}