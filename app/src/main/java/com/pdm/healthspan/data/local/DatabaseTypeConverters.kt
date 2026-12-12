package com.pdm.healthspan.data.local

import android.util.Base64
import androidx.room.TypeConverter
import com.pdm.healthspan.data.repository.PositionData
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

    @TypeConverter
    fun fromPositionDataList(value: List<PositionData>?): String? {
        if (value == null) return null
        if (value.isEmpty()) return ""

        return value
            .map {
                "${it.time},${it.lat},${it.lon},${it.altitude},${it.accuracy},${it.speed}"
            }
            .joinToString(";") {
                Base64.encodeToString(it.toByteArray(), Base64.NO_WRAP)
            }
    }

    @TypeConverter
    fun toPositionDataList(value: String?): List<PositionData>? {
        if (value == null) return null
        if (value.isEmpty()) return emptyList()

        return value
            .split(";")
            .map {
                val decoded = String(Base64.decode(it.toByteArray(), Base64.NO_WRAP), Charsets.UTF_8).split(",")

                PositionData(
                    time = decoded[0].toLong(),
                    lat = decoded[1].toDouble(),
                    lon = decoded[2].toDouble(),
                    altitude = decoded[3].toDoubleOrNull(),
                    accuracy = decoded[4].toFloat(),
                    speed = decoded[5].toFloatOrNull()
                )
            }
    }
}