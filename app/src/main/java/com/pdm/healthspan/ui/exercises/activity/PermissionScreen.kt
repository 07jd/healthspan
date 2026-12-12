package com.pdm.healthspan.ui.exercises.activity

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.exercise.ExerciseType
import com.pdm.healthspan.data.local.exercise.toPermissionStringRes
import com.pdm.healthspan.data.local.exercise.toPermissionUsageStringRes
import com.pdm.healthspan.ui.components.PermissionCard

fun hasPermission(ctx: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(
        ctx, permission
    ) == PackageManager.PERMISSION_GRANTED

@Composable
fun PermissionScreen(
    type: ExerciseType,
    onStart: () -> Unit
) {
    val context = LocalContext.current
    var permissions by remember {
        mutableStateOf(
            buildMap {
                if(Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU) put(Manifest.permission.POST_NOTIFICATIONS, hasPermission(context, Manifest.permission.POST_NOTIFICATIONS))
                type.permissions.forEach { put(it, hasPermission(context, it)) }
            }
        )
    }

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
            // Notification (always needed)
            //      PS: Older versions of android don't need to ask permission
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU) {
                val notf = Manifest.permission.POST_NOTIFICATIONS
                PermissionCard(
                    manifestPermission = notf,
                    hasPermission = permissions[notf] ?: false,
                    permissionNameRes = notf.toPermissionStringRes(),
                    permissionUsage = notf.toPermissionUsageStringRes(),
                    onActivityResult = { permissions = permissions + (notf to it) }
                )
            }

            // List permissions needed by functionality
            type.permissions.forEach {
                PermissionCard(
                    manifestPermission = it,
                    hasPermission = permissions[it] ?: false,
                    permissionNameRes = it.toPermissionStringRes(),
                    permissionUsage = it.toPermissionUsageStringRes(),
                    onActivityResult = { newState -> permissions = permissions + (it to newState) }
                )
            }

            // No permissions needed
            if (type.permissions.isEmpty() && Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_permissions_needed),
                        textAlign = TextAlign.Center,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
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