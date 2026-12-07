package com.pdm.healthspan.data.local.steps

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.TimeZone
import kotlin.time.Instant

enum class Source {
    APP,
    HEALTH_CONNECT
}

@Entity(tableName = "steps")
data class Steps(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val start: Instant,
    val end: Instant,
    val zone: TimeZone = TimeZone.getDefault(),
    val source: Source,
    val value: Float
)