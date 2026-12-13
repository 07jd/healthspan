package com.pdm.healthspan.data.local.steps

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlin.time.Instant

@Dao
interface StepsDao {
    @Insert
    suspend fun insert(data: Steps): Long

    @Insert
    suspend fun insertAll(data: List<Steps>)

    @Update
    suspend fun update(data: Steps)

    @Delete
    suspend fun delete(data: Steps)

    @Delete
    suspend fun delete(data: List<Steps>)

    @Query("SELECT * FROM steps ORDER BY start DESC")
    suspend fun getAll(): List<Steps>

    @Query("SELECT * FROM steps WHERE source = :source ORDER BY start DESC")
    suspend fun getAllBySource(source: Source): List<Steps>

    @Query("""
        SELECT * FROM steps
        WHERE start >= :start 
        AND `end` <= :end
        ORDER BY start DESC
    """)
    suspend fun getAllByRange(start: Instant, end: Instant): List<Steps>

    @Query("""
        SELECT * FROM steps
        WHERE start >= :start 
        AND `end` <= :end
        AND source = :source
        ORDER BY start DESC
    """)
    suspend fun getAllByRangeAndSource(source: Source, start: Instant, end: Instant): List<Steps>

    @Query("""
        SELECT * FROM steps
        WHERE start = :start
        AND `end` = :end
        AND source = :source
        ORDER BY start DESC
        LIMIT 1
    """)
    suspend fun get(source: Source, start: Instant, end: Instant): Steps?
}