package com.pdm.healthspan.ui.exercises

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.exercise.ExerciseType
import com.pdm.healthspan.data.local.exercise.toIconRes
import com.pdm.healthspan.data.local.exercise.toStringRes
import com.pdm.healthspan.ui.components.HorizontalCard
import com.pdm.healthspan.ui.components.TopBarText
import com.pdm.healthspan.ui.exercises.activity.ExerciseActivity

@Composable
fun Exercises(parentPadding: PaddingValues) {
    val context = LocalContext.current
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
            ExerciseType.entries.forEach {
                HorizontalCard(
                    iconRes = it.toIconRes(),
                    iconDescriptionRes = it.toStringRes(),
                    labelRes = it.toStringRes(),
                    onClick = {
                        val intent = Intent(context, ExerciseActivity::class.java)
                        intent.putExtra("EXERCISE_TYPE", it.ordinal)

                        exerciseActivityLauncher.launch(intent)
                    }
                )
            }
        }
    }
}