package com.pdm.healthspan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pdm.healthspan.ui.AppScreen
import com.pdm.healthspan.ui.AppViewModel
import com.pdm.healthspan.ui.setup.SetupScreen
import com.pdm.healthspan.ui.setup.SetupViewModel
import com.pdm.healthspan.ui.theme.HealthspanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HealthspanTheme {
                val context = LocalContext.current
                val mainViewModel = viewModel { AppViewModel(context) }
                val preferences by mainViewModel.preferences.collectAsStateWithLifecycle(null)

                when {
                    preferences == null -> Box(modifier = Modifier.fillMaxSize())
                    preferences != null && !preferences!!.setupDone -> {
                        val setupViewModel = viewModel {
                            SetupViewModel(
                                mainViewModel.preferencesManager
                            )
                        }

                        SetupScreen(setupViewModel::onEvent, mainViewModel.healthConnect.desiredPermissions, preferences!!)
                    }
                    else -> AppScreen(mainViewModel, preferences!!)
                }
            }
        }
    }
}
