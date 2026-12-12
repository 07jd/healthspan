package com.pdm.healthspan.data.repository

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Length
import com.pdm.healthspan.data.local.exercise.toHealthConnectType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneOffset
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

    private data class TimeData(val start: Instant, val end: Instant, val startOffset: ZoneOffset, val endOffset: ZoneOffset)
    private fun transformTimeData(data: TrackingData): TimeData {
        val start = data.start.toJavaInstant()
        val end   = data.end!!.toJavaInstant()

        val startOffset = data.zone.rules.getOffset(start)
        val endOffset   = data.zone.rules.getOffset(end)

        return TimeData(start, end, startOffset, endOffset)
    }

    fun createExerciseRecord(data: TrackingData): ExerciseSessionRecord {
        val time = transformTimeData(data)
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

    fun createStepRecord(data: TrackingData): StepsRecord {
        val time = transformTimeData(data)
        return StepsRecord(
            startTime = time.start,
            startZoneOffset = time.startOffset,
            endTime = time.end,
            endZoneOffset = time.endOffset,
            count = data.steps?.toLong() ?: 0L,
            metadata = Metadata.manualEntry()
        )
    }

    fun createDistanceRecord(data: TrackingData): DistanceRecord {
        val time = transformTimeData(data)
        return DistanceRecord(
            startTime = time.start,
            startZoneOffset = time.startOffset,
            endTime = time.end,
            endZoneOffset = time.endOffset,
            distance = Length.meters(data.distance?.toDouble() ?: 0.toDouble()),
            metadata = Metadata.manualEntry()
        )
    }

    // Returns UUID of the exercise inserted
    // On success returns: Pair<ExerciseUUID; (associated data UUIDS)>
    // On failure returns: null
    suspend fun insertExercise(
        exercise: ExerciseSessionRecord,
        steps: StepsRecord? = null,
        distance: DistanceRecord? = null
    ): Pair<String, List<String>>? {
        try {
            val client = client!!
            val toInsert = buildList {
                add(exercise)
                if (steps != null) add(steps)
                if (distance != null) add(distance)
            }

            val result = withContext(Dispatchers.IO) { client.insertRecords(toInsert) }
            return result.recordIdsList[0] to result.recordIdsList.drop(1)
        }catch (_: Exception) {
            return null
        }
    }
}