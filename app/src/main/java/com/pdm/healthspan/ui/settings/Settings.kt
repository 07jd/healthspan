package com.pdm.healthspan.ui.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.net.toUri
import androidx.health.connect.client.HealthConnectClient
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.preferences.Preferences
import com.pdm.healthspan.ui.components.SettingCard
import com.pdm.healthspan.ui.components.SettingTextCard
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
        var showDailyStepObjectiveDialog by rememberSaveable { mutableStateOf(false) }
        var showReminderToMoveTimeRangeDialog by rememberSaveable { mutableStateOf(false) }
        var showReminderToMoveTimeOutDialog by rememberSaveable { mutableStateOf(false) }


        if (showDailyStepObjectiveDialog) {
            StepGoalDialog(
                currentValue = preferences.dailyStepObjective,
                onSubmit = { onEvent(SettingsEvent.SetStepGoal(it)); showDailyStepObjectiveDialog = false },
                onDismiss = { showDailyStepObjectiveDialog = false }
            )
        }

        // TODO: adicionar unidades de tempo M & H
        if (showReminderToMoveTimeOutDialog) {
            MoveTimeoutDialog(
                currentValue = preferences.reminderToMoveMinutes ?: (60 * 3),
                onSubmit = { onEvent(SettingsEvent.SetMoveTimeout(it)); showReminderToMoveTimeOutDialog = false },
                onDismiss = { showReminderToMoveTimeOutDialog = false}
            )
        }

        // TODO
        if (showReminderToMoveTimeRangeDialog) {
            showReminderToMoveTimeRangeDialog = false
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
            SettingCard(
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

            // Step goal
            SettingTextCard(
                leftText = stringResource(R.string.step_goal),
                rightText = NumberFormat.getInstance().format(preferences.dailyStepObjective),
                onClick = { showDailyStepObjectiveDialog = !showDailyStepObjectiveDialog }
            )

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
                            else NumberFormat.getInstance().format(preferences.reminderToMoveMinutes),
                onClick = { showReminderToMoveTimeOutDialog = !showReminderToMoveTimeOutDialog }
            )

            // Reminder to move timerange
            SettingCard(
                text = stringResource(R.string.reminder_to_move_timerange),
                onClick = { showReminderToMoveTimeRangeDialog = !showReminderToMoveTimeRangeDialog }
            )
        }
    }
}

@Composable
private fun StepGoalDialog(
    currentValue: Int,
    onSubmit: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(true) { onDismiss() }
    var input by remember { mutableStateOf(currentValue.toString()) }
    val minValue = 150

    Dialog(
        onDismissRequest = { onDismiss() }
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(.85f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.step_goal),
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { new ->
                            if (new.all(Char::isDigit)) {
                                input = new
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(
                        onClick = { onDismiss() }
                    ) {
                        Text(stringResource(R.string.back))
                    }
                    TextButton(
                        enabled = (input.toIntOrNull() ?: 0) > minValue,
                        onClick = { onSubmit(input.toInt()) }
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            }
        }
    }
}

@Composable
private fun MoveTimeoutDialog(
    currentValue: Int,
    onSubmit: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(true) { onDismiss() }
    var input by remember { mutableStateOf(currentValue.toString()) }
    val minValue = 60

    Dialog(
        onDismissRequest = { onDismiss() }
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(.85f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.reminder_to_move_timeout),
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { new ->
                            if (new.all(Char::isDigit)) {
                                input = new
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(
                        onClick = { onDismiss() }
                    ) {
                        Text(stringResource(R.string.back))
                    }
                    TextButton(
                        enabled = (input.toIntOrNull() ?: 0) > minValue,
                        onClick = { onSubmit(input.toInt()) }
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                }
            }
        }
    }
}