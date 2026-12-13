package com.pdm.healthspan.ui.setup.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.preferences.Preferences
import com.pdm.healthspan.ui.components.IntInputDialog
import com.pdm.healthspan.ui.components.SettingTextCard
import com.pdm.healthspan.ui.setup.SetupEvent
import java.text.NumberFormat

@Composable
fun ObjectivesScreen(
    preferences: Preferences,
    onEvent: (SetupEvent) -> Unit
) {
    var stepObjectiveDialog by rememberSaveable { mutableStateOf(false) }
    if (stepObjectiveDialog) {
        IntInputDialog(
            initialValue = preferences.dailyStepObjective,
            onConfirm = { onEvent(SetupEvent.SetStepGoal(it)); stepObjectiveDialog = false },
            onDismiss = { stepObjectiveDialog = false },
            titleRes = R.string.step_goal,
            valueRange = (250..100_000),
            unit = stringResource(R.string.steps)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top)
    ) {
        Text(
            text = stringResource(R.string.setup_steps_goal),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            style = MaterialTheme.typography.bodyLarge.copy(
                textIndent = TextIndent(firstLine = 12.sp)
            )
        )

        SettingTextCard(
            leftText  = stringResource(R.string.step_goal),
            rightText = NumberFormat.getInstance().format(preferences.dailyStepObjective),
            onClick   = { stepObjectiveDialog = true }
        )
    }
}