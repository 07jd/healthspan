package com.pdm.healthspan.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.pdm.healthspan.data.local.Database
import com.pdm.healthspan.data.local.preferences.Preferences
import com.pdm.healthspan.data.local.preferences.PreferencesManager
import com.pdm.healthspan.data.repository.BiometricRepository
import com.pdm.healthspan.data.repository.HealthConnectRepository
import com.pdm.healthspan.workers.MoveNotificationScheduler
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class AppViewModel(context: Context) : ViewModel() {
    private val database =
        Room.databaseBuilder<Database>(context.applicationContext, Database.DATABASE_FILE)
            .setDriver(AndroidSQLiteDriver())
            .build()

    // Preferences
    val preferencesManager = PreferencesManager(context)
    val preferences = combine(
        preferencesManager.dailyStepObjective,
        preferencesManager.reminderToMoveMinutes,
        preferencesManager.reminderToMoveTimeRange,
        preferencesManager.setupDone
    ) { dailyStepObjective, reminderToMoveMinutes, reminderToMoveTimeRange, setup ->
        Preferences(
            dailyStepObjective = dailyStepObjective,
            reminderToMoveMinutes = reminderToMoveMinutes,
            reminderToMoveTimeRange = reminderToMoveTimeRange,
            setupDone = setup
        )
    }

    // Repositories
    val healthConnect = HealthConnectRepository(context)
    val biometricRepository = BiometricRepository(
        healthConnectRepository = healthConnect,
        exerciseDao = database.exerciseDao,
        stepsDao = database.stepsDao
    )

    init {
        viewModelScope.launch {
            preferencesManager
                .reminderToMoveMinutes
                .distinctUntilChanged()
                .collect { time ->
                    MoveNotificationScheduler.update(context, time)
                }
        }
    }
}