package com.pdm.healthspan.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.pdm.healthspan.data.local.Database
import com.pdm.healthspan.data.local.preferences.Preferences
import com.pdm.healthspan.data.local.preferences.PreferencesManager
import com.pdm.healthspan.data.repository.BiometricRepository
import com.pdm.healthspan.data.repository.HealthConnectRepository
import kotlinx.coroutines.flow.combine

class AppViewModel(context: Context) : ViewModel() {
    private val database =
        Room.databaseBuilder<Database>(context.applicationContext, "data")
            .setDriver(AndroidSQLiteDriver())
            .build()

    // Preferences
    val preferencesManager = PreferencesManager(context)
    val preferences = combine(
        preferencesManager.dailyStepObjective,
        preferencesManager.reminderToMoveMinutes,
        preferencesManager.reminderToMoveTimeRange
    ) { dailyStepObjective, reminderToMoveMinutes, reminderToMoveTimeRange ->
        Preferences(
            dailyStepObjective = dailyStepObjective,
            reminderToMoveMinutes = reminderToMoveMinutes,
            reminderToMoveTimeRange = reminderToMoveTimeRange,
        )
    }

    // Repositories
    val healthConnect = HealthConnectRepository(context)
    val biometricRepository = BiometricRepository(
        healthConnectRepository = healthConnect,
        stepsDao = database.stepsDao
    )

}