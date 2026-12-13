package com.pdm.healthspan.ui.setup.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.pdm.healthspan.R
import com.pdm.healthspan.ui.components.SettingCard
import kotlinx.coroutines.launch

@Composable
fun HealthConnectScreen(permSet: Set<String>) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()


    var sdkStatus by remember {
        mutableIntStateOf(HealthConnectClient.getSdkStatus(context))
    }
    var client by remember {
        mutableStateOf(try { HealthConnectClient.getOrCreate(context) } catch (_: Exception) { null })
    }
    var permissions: Set<String>? by remember { mutableStateOf(null) }
    LaunchedEffect(client) {
        permissions = try {
            client!!.permissionController.getGrantedPermissions()
        } catch (_: Exception) {
            null
        }
    }

    // User goes/returns to/from market
    LifecycleResumeEffect(Unit) {
        sdkStatus = HealthConnectClient.getSdkStatus(context)
        try {
            if(client == null) client = HealthConnectClient.getOrCreate(context)
            scope.launch { permissions = client!!.permissionController.getGrantedPermissions() }
        } catch (_: Exception) {}
        onPauseOrDispose {  }
    }

    val connectPermsLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { given -> permissions = given }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top)
    ) {
        Text(
            text = stringResource(R.string.setup_health_connect),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            style = MaterialTheme.typography.bodyLarge.copy(
                textIndent = TextIndent(firstLine = 12.sp)
            )
        )

        SettingCard(
            iconRes = R.drawable.ic_health_connect,
            text = stringResource(R.string.health_connect),
            rightSideContent = null,
            onClick = {
                if (sdkStatus != HealthConnectClient.SDK_AVAILABLE) {
                    val packageName = "com.google.android.apps.healthdata"
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        "https://play.google.com/store/apps/details?id=$packageName".toUri()
                    )


                    try {
                        context.startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        e.printStackTrace()
                    }
                } else {
                    connectPermsLauncher.launch(permSet)
                }
            }
        )

        AnimatedContent(permissions) { perms ->
            val textId = when {
                perms == null -> {
                    stringResource(R.string.setup_download_health_connect)
                }
                perms.isEmpty() || perms.size == permSet.size -> { null }
                else -> {
                    stringResource(R.string.setup_health_connect_missing_perms)
                }
            }

            if (textId != null) {
                Text(
                    text = textId,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textIndent = TextIndent(firstLine = 10.sp)
                    ),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    softWrap = true
                )
            }
        }
    }
}