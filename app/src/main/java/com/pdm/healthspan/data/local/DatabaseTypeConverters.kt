package com.pdm.healthspan.data.local

import androidx.room.TypeConverter
import java.util.TimeZone
import kotlin.time.Instant

class DatabaseTypeConverters {
    @TypeConverter
    fun fromInstant(value: Instant): Long {
        return value.epochSeconds
    }

    @TypeConverter
    fun toInstant(value: Long): Instant {
        return Instant.fromEpochSeconds(value)
    }

    @TypeConverter
    fun fromTimezone(value: TimeZone): String {
        return value.toString()
    }

    @TypeConverter
    fun toTimezone(value: String): TimeZone {
        return TimeZone.getTimeZone(value)
    }
}