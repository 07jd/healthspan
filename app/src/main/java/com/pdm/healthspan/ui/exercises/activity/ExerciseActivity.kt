package com.pdm.healthspan.ui.exercises.activity

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.exercise.ExerciseType
import com.pdm.healthspan.data.local.exercise.toStringRes
import com.pdm.healthspan.ui.components.PermissionCard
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

                var hasNoticationPermission by remember {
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

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        Box(modifier = Modifier.statusBarsPadding()) {
                            TopBarText(exerciseType.toStringRes())
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp),
                                verticalArrangement = Arrangement.Top,
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = stringResource(R.string.permissions),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                            }

                            Box(contentAlignment = Alignment.Center) {
                                HorizontalDivider(modifier = Modifier.fillMaxWidth())
                            }

                            // Notification
                            PermissionCard(
                                manifestPermission = if(Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) ""
                                                     else Manifest.permission.POST_NOTIFICATIONS,
                                hasPermission = hasNoticationPermission,
                                permissionNameRes = R.string.grant_notification_permission,
                                permissionUsage = R.string.grant_notification_usage,
                                onActivityResult = { hasNoticationPermission = it }
                            )

                            // Location
                            PermissionCard(
                                manifestPermission = Manifest.permission.ACCESS_FINE_LOCATION,
                                hasPermission = hasLocationPermission,
                                permissionNameRes = R.string.grant_location_permission,
                                permissionUsage = R.string.grant_location_usage,
                                onActivityResult = { hasLocationPermission = it }
                            )

                            // Steps
                            PermissionCard(
                                manifestPermission = Manifest.permission.ACTIVITY_RECOGNITION,
                                hasPermission = hasStepPermission,
                                permissionNameRes = R.string.grant_step_permission,
                                permissionUsage = R.string.grant_step_usage,
                                onActivityResult = { hasStepPermission = it }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .padding(bottom = 12.dp)
                        ) {
                            Button(
                                modifier = Modifier.fillMaxSize(),
                                onClick = {
                                    // TODO: launch exercise
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.start),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}