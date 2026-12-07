package com.pdm.healthspan.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.pdm.healthspan.data.local.steps.Steps
import com.pdm.healthspan.data.local.steps.StepsDao
import com.pdm.healthspan.data.local.exercise.Exercise
import com.pdm.healthspan.data.local.exercise.ExerciseDao

@Database(
    version = 1,
    exportSchema = false,
    entities = [
        Exercise::class,
        Steps::class
    ]
)
@TypeConverters(DatabaseTypeConverters::class)
abstract class Database : RoomDatabase() {
    abstract val exerciseDao: ExerciseDao
    abstract val stepsDao: StepsDao
}