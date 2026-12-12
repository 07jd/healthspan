package com.pdm.healthspan.data.local

import android.util.Base64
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

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return value
            .joinToString(";") {
                Base64.encodeToString(it.toByteArray(), Base64.NO_WRAP)
            }
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        if (value.isEmpty()) return emptyList()

        return value.split(";").map {
            String(Base64.decode(it.toByteArray(), Base64.NO_WRAP), Charsets.UTF_8)
        }
    }
}