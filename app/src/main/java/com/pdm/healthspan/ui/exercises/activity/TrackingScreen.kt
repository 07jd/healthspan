package com.pdm.healthspan.ui.exercises.activity

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.exercise.toIconRes
import com.pdm.healthspan.data.repository.TrackingData
import com.pdm.healthspan.ui.components.MetricCard
import com.pdm.healthspan.workers.SensorTrackingService
import kotlinx.coroutines.delay
import java.time.Instant
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaInstant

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


    val start = state.start.toJavaInstant()
    var now by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(start) {
        while (true) {
            now = Instant.now()
            delay(1.seconds.inWholeMilliseconds.milliseconds)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center
        ) {
            // Exercise type icon
            Box(
                modifier = Modifier
                    .weight(.5f)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(percent = 10))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(state.type.toIconRes()),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.fillMaxSize().padding(22.dp)
                    )
                }
            }

            // General info
            Box(
                modifier = Modifier
                    .weight(.5f)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Timer
                    Column(
                        verticalArrangement = Arrangement.Top,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val totalSeconds = java.time.Duration.between(start, now).seconds.coerceAtLeast(0)
                        val text = "%02d:%02d:%02d".format(
                            totalSeconds / 3600,
                            (totalSeconds % 3600) / 60,
                            totalSeconds % 60
                        )

                        Text(
                            text = text,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Buttons to end/discard
                    Column(
                        verticalArrangement = Arrangement.Center
                    ) {
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { context.startService(endExerciseIntent) }
                        ) {
                            Text(stringResource(R.string.end))
                        }

                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { context.startService(endExerciseIntent) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            )
                        ) {
                            Text(stringResource(R.string.discard))
                        }
                    }
                }
            }
        }

        // Data info
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp, Alignment.Top)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Steps
                MetricCard(
                    modifier = Modifier.weight(.5f),
                    label = R.string.steps,
                    value = if(state.steps == null) "--"
                            else "${state.steps}"
                )

                // Distance
                MetricCard(
                    modifier = Modifier.weight(.5f),
                    label = R.string.distance,
                    value = if(state.distance == null) "--"
                    else "${state.distance}m"
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Elevation
                MetricCard(
                    modifier = Modifier.weight(.5f),
                    label = R.string.elevation,
                    value = if(state.elevation == null) "--"
                    else "${state.elevation}m"
                )

                // Elevation dif
                val elevationDif = remember(state) {
                    if (state.initialElevation == null) "--"
                    else
                        (state.initialElevation - (state.elevation ?: state.initialElevation)).toString()
                }

                MetricCard(
                    modifier = Modifier.weight(.5f),
                    label = R.string.elevation_diff,
                    value = elevationDif
                )
            }
        }
    }
}