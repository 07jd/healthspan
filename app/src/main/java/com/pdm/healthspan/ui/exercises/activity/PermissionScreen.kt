package com.pdm.healthspan.ui.exercises.activity

import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pdm.healthspan.R
import com.pdm.healthspan.ui.components.PermissionCard

@Composable
fun PermissionScreen(
    hasNotificationPermission: Boolean,
    hasLocationPermission: Boolean,
    hasStepPermission: Boolean,
    onNotificationPermissionChange: (Boolean) -> Unit,
    onLocationPermissionChange: (Boolean) -> Unit,
    onStepPermissionChange: (Boolean) -> Unit,
    onStart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top)
    ) {
        // Subtitle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top),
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

        Column(
            modifier = Modifier.weight(.9f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Notification
            PermissionCard(
                manifestPermission = if(Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) ""
                else Manifest.permission.POST_NOTIFICATIONS,
                hasPermission = hasNotificationPermission,
                permissionNameRes = R.string.grant_notification_permission,
                permissionUsage = R.string.grant_notification_usage,
                onActivityResult = { onNotificationPermissionChange(it) }
            )

            // Location
            PermissionCard(
                manifestPermission = Manifest.permission.ACCESS_FINE_LOCATION,
                hasPermission = hasLocationPermission,
                permissionNameRes = R.string.grant_location_permission,
                permissionUsage = R.string.grant_location_usage,
                onActivityResult = { onLocationPermissionChange(it) }
            )

            // Steps
            PermissionCard(
                manifestPermission = Manifest.permission.ACTIVITY_RECOGNITION,
                hasPermission = hasStepPermission,
                permissionNameRes = R.string.grant_step_permission,
                permissionUsage = R.string.grant_step_usage,
                onActivityResult = { onStepPermissionChange(it) }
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
                onClick = { onStart() }
            ) {
                Text(
                    text = stringResource(R.string.start),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}