package com.pdm.healthspan.ui.setup.screens

import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.exercise.toPermissionStringRes
import com.pdm.healthspan.data.local.exercise.toPermissionUsageStringRes
import com.pdm.healthspan.ui.components.PermissionCard
import com.pdm.healthspan.ui.exercises.activity.hasPermission

private val permissionsList = buildList {
    if(Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
    add(Manifest.permission.ACCESS_FINE_LOCATION)
    add(Manifest.permission.ACTIVITY_RECOGNITION)
}

@Composable
fun PermissionsScreen() {
    val context = LocalContext.current
    var permissions: Map<String, Boolean> by remember {
        mutableStateOf(
            buildMap {
                if(Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU) put(Manifest.permission.POST_NOTIFICATIONS, hasPermission(context, Manifest.permission.POST_NOTIFICATIONS))
                permissionsList.forEach { put(it, hasPermission(context, it)) }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top)
    ) {
        Box {
            Text(
                text = stringResource(R.string.setup_permissions),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                style = MaterialTheme.typography.bodyLarge.copy(
                    textIndent = TextIndent(firstLine = 12.sp)
                )
            )
        }

        permissionsList.forEach {
            PermissionCard(
                manifestPermission = it,
                hasPermission = permissions[it] ?: false,
                permissionNameRes = it.toPermissionStringRes(),
                permissionUsage = it.toPermissionUsageStringRes(),
                onActivityResult = { newState -> permissions = permissions + (it to newState) }
            )
        }
    }
}