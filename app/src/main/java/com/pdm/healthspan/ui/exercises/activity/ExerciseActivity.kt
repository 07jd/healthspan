package com.pdm.healthspan.ui.exercises.activity

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.exercise.ExerciseType
import com.pdm.healthspan.data.local.exercise.toStringRes
import com.pdm.healthspan.data.repository.TrackingRepository
import com.pdm.healthspan.ui.components.TopBarText
import com.pdm.healthspan.ui.theme.HealthspanTheme
import com.pdm.healthspan.workers.SensorTrackingService

private fun hasPermission(ctx: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(
        ctx, permission
    ) == PackageManager.PERMISSION_GRANTED

@Composable
private fun ErrorDialog(
    @StringRes errorStringRes: Int,
    onAcknowledge: () -> Unit
) {
    Dialog(
        onDismissRequest = { onAcknowledge() }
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
                        text = stringResource(R.string.error),
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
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
                    Text(
                        text = stringResource(errorStringRes),
                        fontSize = 18.sp,
                        softWrap = true,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Start,
                        lineHeight = 24.sp
                    )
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
                    Button(
                        onClick = { onAcknowledge() }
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

class ExerciseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HealthspanTheme {
                val context = LocalContext.current
                val uiState by TrackingRepository.uiState.collectAsStateWithLifecycle()
                val started = uiState.tracking
                val exerciseType = when(uiState.tracking) {
                    true  -> uiState.type
                    false -> ExerciseType.entries.getOrNull(intent.getIntExtra("EXERCISE_TYPE", 0))
                             ?: ExerciseType.entries.first()
                }

                var errorDialogOpen by rememberSaveable { mutableStateOf(false) }
                var errorDialogMessageRes by rememberSaveable { mutableIntStateOf(R.string.error) }

                var hasNotificationPermission by remember {
                    mutableStateOf(
                        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                        hasPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    )
                }

                var hasLocationPermission by remember {
                    mutableStateOf(
                        hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    )
                }

                var hasStepPermission by remember {
                    mutableStateOf(
                        hasPermission(context, Manifest.permission.ACTIVITY_RECOGNITION)
                    )
                }

                LaunchedEffect(uiState) {
                    if (uiState.end == null) return@LaunchedEffect
                    val result = Intent().apply {
                        putExtra("RESULT", uiState.toString())
                    }

                    setResult(RESULT_OK, result)
                    TrackingRepository.reset()
                    finish()
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        Box(modifier = Modifier.statusBarsPadding()) {
                            TopBarText(exerciseType.toStringRes())
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(8.dp)
                    ) {
                        // Show error dialog
                        if (errorDialogOpen) {
                            ErrorDialog(
                                errorStringRes = errorDialogMessageRes,
                                onAcknowledge = { errorDialogOpen = false }
                            )
                        }

                        AnimatedContent(
                            targetState = started
                        ) { exerciseStarted ->
                            when(exerciseStarted) {
                                true -> TrackingScreen(
                                    state = uiState,
                                    usingGpsDistance = hasLocationPermission
                                )
                                false -> PermissionScreen(
                                    hasNotificationPermission,
                                    hasLocationPermission,
                                    hasStepPermission,
                                    { hasNotificationPermission = it },
                                    { hasLocationPermission = it },
                                    { hasStepPermission = it },
                                    onStart = {
                                        when {
                                            !hasNotificationPermission -> {
                                                errorDialogMessageRes = R.string.error_missing_notification_permission
                                                errorDialogOpen = true
                                            }
                                            !hasLocationPermission && !hasStepPermission -> {
                                                errorDialogMessageRes = R.string.error_missing_location_or_step_permission
                                                errorDialogOpen = true
                                            }
                                            else -> {
                                                val intent = Intent(context, SensorTrackingService::class.java)
                                                    .putExtra("EXERCISE_TYPE", exerciseType.ordinal)

                                                ContextCompat.startForegroundService(context, intent)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}