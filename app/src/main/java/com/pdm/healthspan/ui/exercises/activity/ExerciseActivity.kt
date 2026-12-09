package com.pdm.healthspan.ui.exercises.activity

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.pdm.healthspan.data.local.exercise.ExerciseType
import com.pdm.healthspan.data.local.exercise.toStringRes
import com.pdm.healthspan.ui.components.TopBarText
import com.pdm.healthspan.ui.theme.HealthspanTheme

fun hasPermission(ctx: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(
        ctx, permission
    ) == PackageManager.PERMISSION_GRANTED

class ExerciseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HealthspanTheme {
                val context = LocalContext.current
                val exerciseType = remember {
                    ExerciseType.entries.getOrNull(
                        intent.getIntExtra("EXERCISE_TYPE", 0)
                    )!!
                }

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

                var started by rememberSaveable { mutableStateOf(false) }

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
                                true -> TODO()
                                false -> PermissionScreen(
                                    hasNotificationPermission,
                                    hasLocationPermission,
                                    hasStepPermission,
                                    { hasNotificationPermission = it },
                                    { hasLocationPermission = it },
                                    { hasStepPermission = it },
                                    onStart = { started = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}