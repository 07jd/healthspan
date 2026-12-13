package com.pdm.healthspan.data.repository

import android.content.Context
import android.location.Location
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ElevationGainedRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Length
import com.pdm.healthspan.data.local.exercise.Exercise
import com.pdm.healthspan.data.local.exercise.toHealthConnectType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneOffset
import java.util.TimeZone
import kotlin.time.toJavaInstant

enum class HealthConnectStatus {
    OK,
    NO_APP,
    OUTDATED_APP
}

class HealthConnectRepository(
    private val context: Context
) {
    private var client: HealthConnectClient? = null

    val desiredPermissions = buildSet {
        // Read
        add(HealthPermission.getReadPermission(StepsRecord::class))
        add(HealthPermission.getReadPermission(DistanceRecord::class))
        add(HealthPermission.PERMISSION_READ_HEALTH_DATA_HISTORY)
        add(HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND)

        // Write
        add(HealthPermission.getWritePermission(ExerciseSessionRecord::class))
        add(HealthPermission.getWritePermission(StepsRecord::class))
        add(HealthPermission.getWritePermission(DistanceRecord::class))
        add(HealthPermission.getWritePermission(ElevationGainedRecord::class))
    }

    init {
        client = try {
            HealthConnectClient.getOrCreate(context)
        } catch (e: Exception) {
            println("Failed to get HealthConnectClient, reason: ${e.message}")
            null
        }
    }

    // Returns availability of the sdk/client
    fun validate(): HealthConnectStatus {
        if (client != null)
            return HealthConnectStatus.OK

        if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_UNAVAILABLE)
            return HealthConnectStatus.NO_APP

        return HealthConnectStatus.OUTDATED_APP
    }


    // Returns null if fails the query
    suspend fun getStepsPerDay(
        start: LocalDate,
        end: LocalDate? = null
    ): Map<LocalDate, Long>? {
        if (client == null) return null

        val client = client!!
        val end = when {
            end == null -> LocalDate.now()
            else -> {
                if (end.isBefore(start))
                    return emptyMap()

                end
            }
        }

        val data = client.aggregateGroupByPeriod(
            AggregateGroupByPeriodRequest(
                metrics = setOf(StepsRecord.COUNT_TOTAL),
                timeRangeFilter = TimeRangeFilter.between(
                    start.atStartOfDay(),
                    end.plusDays(1).atStartOfDay()
                ),
                timeRangeSlicer = Period.ofDays(1)
            )
        )

        return data.associate {
            it.startTime.toLocalDate() to (it.result[StepsRecord.COUNT_TOTAL] ?: 0)
        }
    }

    data class TimeData(val start: Instant, val end: Instant, val startOffset: ZoneOffset, val endOffset: ZoneOffset)
    fun transformTimeData(data: TrackingData): TimeData {
        val start = data.start.toJavaInstant()
        val end   = data.end!!.toJavaInstant()

        val startOffset = data.zone.rules.getOffset(start)
        val endOffset   = data.zone.rules.getOffset(end)

        return TimeData(start, end, startOffset, endOffset)
    }

    fun transformTimeData(data: Exercise): TimeData {
        val start = data.start.toJavaInstant()
        val end   = data.end.toJavaInstant()

        val zoneId = data.zone.toZoneId()
        val startOffset = zoneId.rules.getOffset(start)
        val endOffset   = zoneId.rules.getOffset(end)

        return TimeData(start, end, startOffset, endOffset)
    }

    fun dataToExercise(data: TrackingData, id: Int = 0): Exercise {
        return Exercise(
            id = id,
            start = data.start,
            end = data.end!!,
            zone = TimeZone.getTimeZone(data.zone.id),
            type = data.type,
            steps = data.steps,
            positions = data.positions,
        )
    }

    fun createExerciseRecord(time: TimeData, data: Exercise): ExerciseSessionRecord {
        return ExerciseSessionRecord(
            startTime = time.start,
            startZoneOffset = time.startOffset,
            endTime = time.end,
            endZoneOffset = time.endOffset,
            metadata = Metadata.manualEntry(),
            exerciseType = data.type.toHealthConnectType(),
            title = data.type.toString()
        )
    }

    fun createStepRecord(time: TimeData, data: Exercise): StepsRecord? {
        if (data.steps == null) return null
        return StepsRecord(
            startTime = time.start,
            startZoneOffset = time.startOffset,
            endTime = time.end,
            endZoneOffset = time.endOffset,
            count = data.steps.toLong(),
            metadata = Metadata.manualEntry()
        )
    }

    fun createDistanceRecord(time: TimeData, data: Exercise): DistanceRecord? {
        if (data.positions.isNullOrEmpty()) return null

        fun calcDistance(a: PositionData, b: PositionData): Double {
            val res = FloatArray(1)
            Location.distanceBetween(
                a.lat,
                a.lon,
                b.lat,
                b.lon,
                res
            )

            return res.getOrNull(0)?.toDouble() ?: 0.0
        }

        return DistanceRecord(
            startTime = time.start,
            startZoneOffset = time.startOffset,
            endTime = time.end,
            endZoneOffset = time.endOffset,
            distance = Length.meters(
                data.positions.filter { it.accuracy <= 20f }
                    .zipWithNext(::calcDistance)
                    .sum()
            ),
            metadata = Metadata.manualEntry()
        )
    }

    fun createElevationRecord(time: TimeData, data: Exercise): ElevationGainedRecord? {
        val lastAltitude = data.positions?.lastOrNull { it.altitude != null }
        val initialAltitude = data.positions?.firstOrNull { it.altitude != null }
        if (initialAltitude == null || lastAltitude == null ) return null

        return ElevationGainedRecord(
            startTime = time.start,
            startZoneOffset = time.startOffset,
            endTime = time.end,
            endZoneOffset = time.endOffset,
            elevation = Length.meters(initialAltitude.altitude!! - lastAltitude.altitude!!),
            metadata = Metadata.manualEntry()
        )
    }

    // Returns UUID of the exercise inserted
    // On success returns: Pair<ExerciseUUID; (associated data UUIDS)>
    // On failure returns: null
    suspend fun insertExercise(
        exercise: ExerciseSessionRecord,
        steps: StepsRecord? = null,
        distance: DistanceRecord? = null,
        elevation: ElevationGainedRecord? = null
    ): Pair<String, List<String>>? {
        try {
            println("trying to put data into health connect")
            val client = client!!
            val toInsert = buildList {
                add(exercise)
                if (steps != null)     add(steps)
                if (distance != null)  add(distance)
                if (elevation != null) add(elevation)
            }

            val result = withContext(Dispatchers.IO) { client.insertRecords(toInsert) }
            return result.recordIdsList[0] to result.recordIdsList.drop(1)
        }catch (_: Exception) {
            return null
        }
    }
}