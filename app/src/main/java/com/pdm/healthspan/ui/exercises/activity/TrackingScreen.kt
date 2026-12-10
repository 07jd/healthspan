package com.pdm.healthspan.ui.exercises.activity

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pdm.healthspan.R
import com.pdm.healthspan.data.repository.TrackingData
import com.pdm.healthspan.workers.SensorTrackingService

@Composable
private fun FinishExerciseDialog(
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = { onDismiss() }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(.95f)
                .clip(RoundedCornerShape(percent = 10))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.Top),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .height(76.dp)
                        .padding(top = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.end_exercise),
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        style = MaterialTheme.typography.labelLargeEmphasized
                    )
                }

                HorizontalDivider(modifier = Modifier.fillMaxWidth(.95f))

                Box(
                    modifier = Modifier
                        .height(80.dp)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                }


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .padding(end = 18.dp)
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onDismiss() }
                    ) {
                        Text(
                            text = stringResource(R.string.back)
                        )
                    }

                    Button(
                        onClick = { onCancel() }
                    ) {
                        Text(
                            text = stringResource(R.string.ok)
                        )
                    }
                }

            }
        }
    }
}

// TODO: Make it prettier
@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun TrackingScreen(
    usingGpsDistance: Boolean = true,
    state: TrackingData = TrackingData(
        tracking = true,
    )
) {
    val context = LocalContext.current
    val stopExerciseIntent = Intent(context, SensorTrackingService::class.java)
        .setAction(SensorTrackingService.STOP_SERVICE_ACTION)

    var showEndExerciseDialog by rememberSaveable { mutableStateOf(false) }
    BackHandler(true) {
        showEndExerciseDialog = true
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // End dialog
        if (showEndExerciseDialog) {
            FinishExerciseDialog(
                onDismiss = { showEndExerciseDialog = false },
                onCancel = { context.startService(stopExerciseIntent) }
            )
        }

        Text(text = "Tracking: ${state.tracking}")
        Text(text = "Steps: ${state.steps}")
        Text(text = if(usingGpsDistance) "Distance: ${state.distance}"
                    else "Distance: ~${state.distance}"
        )

        Button(
            onClick = { context.startService(stopExerciseIntent) }
        ) {
            Text("Stop service")
        }
    }
}