package com.pdm.healthspan.data.local.exercise

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import java.util.TimeZone
import kotlin.time.Instant

@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val start: Instant,
    val end: Instant,
    val zone: TimeZone = TimeZone.getDefault(),
    val type: ExerciseType,
    val distance: Float,
    val steps: Int
)

@Dao
interface ExerciseDao {
    @Insert
    suspend fun insert(data: Exercise): Long

    @Insert
    suspend fun insertAll(data: List<Exercise>)

    @Update
    suspend fun update(data: Exercise)

    @Delete
    suspend fun delete(data: Exercise)

    @Query("SELECT * FROM exercises ORDER BY start DESC")
    suspend fun getAll(): List<Exercise>

    @Query("SELECT * FROM exercises WHERE type = :type ORDER BY start DESC")
    suspend fun getAllByType(type: ExerciseType): List<Exercise>

    @Query("""
        SELECT * FROM exercises
        WHERE start >= :start 
        AND `end` <= :end
        ORDER BY start DESC
    """)
    suspend fun getAllByRange(start: Instant, end: Instant): List<Exercise>
}
