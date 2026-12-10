package com.pdm.healthspan.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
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

    companion object {
        const val DATABASE_FILE = "data"
        @Volatile private var instance: com.pdm.healthspan.data.local.Database? = null

        fun get(context: Context): com.pdm.healthspan.data.local.Database =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    com.pdm.healthspan.data.local.Database::class.java,
                    DATABASE_FILE
                ).build().also { instance = it }
            }
    }
}