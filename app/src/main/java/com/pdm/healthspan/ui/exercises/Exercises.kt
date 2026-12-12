package com.pdm.healthspan.ui.exercises

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.exercise.ExerciseType
import com.pdm.healthspan.data.local.exercise.toIconRes
import com.pdm.healthspan.data.local.exercise.toStringRes
import com.pdm.healthspan.data.repository.TrackingRepository
import com.pdm.healthspan.ui.components.HorizontalCard
import com.pdm.healthspan.ui.components.TopBarText
import com.pdm.healthspan.ui.exercises.activity.ExerciseActivity

@Composable
fun Exercises(parentPadding: PaddingValues) {
    val context = LocalContext.current
    val trackingState by TrackingRepository.uiState.collectAsStateWithLifecycle()
    val exerciseActivityLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        println("exercise activity: $result")
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(parentPadding),
        topBar = { TopBarText(R.string.title_start_exercise) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(trackingState.tracking) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.exercise_ongoing,
                                stringResource(trackingState.type.toStringRes())
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )

                        Button(
                            onClick = {
                                val intent = Intent(context, ExerciseActivity::class.java)
                                exerciseActivityLauncher.launch(intent)
                            }
                        ) {
                            Text(stringResource(R.string.go_to))
                        }
                    }
                }
            }


            ExerciseType.entries.forEach {
                HorizontalCard(
                    iconRes = it.toIconRes(),
                    iconDescriptionRes = it.toStringRes(),
                    labelRes = it.toStringRes(),
                    onClick = {
                        if(trackingState.tracking) {
                            Toast.makeText(
                                context,
                                context.getString(
                                    R.string.exercise_ongoing,
                                    context.getString(trackingState.type.toStringRes())
                                ),
                                Toast.LENGTH_SHORT
                            )
                                .show()
                            return@HorizontalCard
                        }

                        val intent = Intent(context, ExerciseActivity::class.java)
                        intent.putExtra("EXERCISE_TYPE", it.ordinal)

                        exerciseActivityLauncher.launch(intent)
                    }
                )
            }
        }
    }
}