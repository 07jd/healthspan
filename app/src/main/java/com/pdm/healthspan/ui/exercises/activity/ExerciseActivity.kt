package com.pdm.healthspan.ui.exercises.activity

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.exercise.ExerciseType
import com.pdm.healthspan.data.local.exercise.toPermissionNameStringRes
import com.pdm.healthspan.data.local.exercise.toStringRes
import com.pdm.healthspan.data.repository.TrackingRepository
import com.pdm.healthspan.ui.components.TopBarText
import com.pdm.healthspan.ui.theme.HealthspanTheme
import com.pdm.healthspan.workers.SensorTrackingService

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

                var missingNotificationPermissionDialog by rememberSaveable { mutableStateOf(false) }
                var missingPermissionsDialogOpen by rememberSaveable { mutableStateOf(false) }
                var missingPermissionsStringRes by rememberSaveable { mutableStateOf(listOf(R.string.error)) }

                if (missingNotificationPermissionDialog) {
                    MissingNotificationPermissionDialog { missingNotificationPermissionDialog = false }
                } else if (missingPermissionsDialogOpen) {
                    MissingPermissionsDialog(missingPermissionsStringRes) { missingPermissionsDialogOpen = false }
                }

                // End activity
                LaunchedEffect(uiState) {
                    if (uiState.end == null) return@LaunchedEffect
                    val result = Intent()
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
                        AnimatedContent(
                            targetState = started
                        ) { exerciseStarted ->
                            when(exerciseStarted) {
                                true -> TrackingScreen(uiState)
                                false -> PermissionScreen(
                                    type    = uiState.type,
                                    onStart = {
                                        val notificationPermission = Build.VERSION.SDK_INT <= 33 || hasPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                                        val requiredPermissions = uiState.type.permissions
                                            .map { it to hasPermission(context, it) }
                                            .filter { !it.second }

                                        when {
                                            !notificationPermission          -> missingNotificationPermissionDialog = true
                                            requiredPermissions.isNotEmpty() -> {
                                                missingPermissionsStringRes  = requiredPermissions.map { it.first.toPermissionNameStringRes() }
                                                missingPermissionsDialogOpen = true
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