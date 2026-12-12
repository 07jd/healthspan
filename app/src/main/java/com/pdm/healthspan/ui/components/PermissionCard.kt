package com.pdm.healthspan.ui.components

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import com.pdm.healthspan.R

@Composable
fun PermissionCard(
    manifestPermission: String, // Manifest.permission.XXXX_YYYY_ZZZZ
    hasPermission: Boolean,
    @StringRes permissionNameRes: Int,
    @StringRes permissionUsage: Int? = null,
    onActivityResult: (Boolean) -> Unit,
    height: Dp = 80.dp,
    horizontalPadding: Dp = 0.dp
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val popupBlocked = !ActivityCompat.shouldShowRequestPermissionRationale(context as Activity, manifestPermission)
        if (popupBlocked && !granted) {
            Toast.makeText(context, R.string.change_permission_on_settings, Toast.LENGTH_SHORT).show()
        }

        onActivityResult(granted)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .padding(horizontal = horizontalPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = stringResource(permissionNameRes),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    softWrap = true,
                    fontSize = 16.sp
                )

                if (permissionUsage != null) {
                    Text(
                        text = stringResource(permissionUsage),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.Center,
                        softWrap = true,
                        fontSize = 12.sp
                    )
                }
            }

            AnimatedContent(targetState = hasPermission) { permissionGranted ->
                TextButton(
                    enabled = !permissionGranted,
                    onClick = {
                        try {
                            permissionLauncher.launch(manifestPermission)
                        } catch (e: Exception) {
                            println("Failed to ask for permission for $manifestPermission, reason: ${e.message}")
                        }
                    }
                ) {
                    Text(
                        text = stringResource(
                            if(permissionGranted) R.string.permission_given
                                 else R.string.permission_grant
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}