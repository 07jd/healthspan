package com.pdm.healthspan.ui.exercises.activity

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.pdm.healthspan.data.repository.TrackingData
import com.pdm.healthspan.workers.SensorTrackingService

// TODO: Make it prettier
@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun TrackingScreen(
    state: TrackingData = TrackingData(
        tracking = true,
    )
) {
    val context = LocalContext.current
    val usingGpsDistance = false
    val endExerciseIntent = Intent(context, SensorTrackingService::class.java)
        .setAction(SensorTrackingService.STOP_SERVICE_ACTION)
    val cancelExerciseIntent = Intent(context, SensorTrackingService::class.java)
        .setAction(SensorTrackingService.CANCEL_SERVICE_ACTION)

    var exitExeciseDialog by rememberSaveable { mutableStateOf(false) }
    if (exitExeciseDialog) {
        ExitExerciseDialog(
            onDismiss = { exitExeciseDialog = false },
            onEnd     = { context.startService(endExerciseIntent) },
            onCancel  = { context.startService(cancelExerciseIntent) }
        )
    }

    BackHandler(true) {
        exitExeciseDialog = true
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        Text(text = "Tracking: ${state.tracking}")
        Text(text = "Steps: ${state.steps}")
        Text(text = if(usingGpsDistance) "Distance: ${state.distance}"
                    else "Distance: ~${state.distance}"
        )

        Button(
            onClick = { context.startService(endExerciseIntent) }
        ) {
            Text("Stop service")
        }
    }
}