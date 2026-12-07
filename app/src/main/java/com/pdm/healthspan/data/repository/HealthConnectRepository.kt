package com.pdm.healthspan.data.repository

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.LocalDate
import java.time.Period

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

    // Return null when fails to read due to invalid client, permissions or IO error
//    suspend fun getRecordData(type: BiometricType, start: Instant, end: Instant?): List<Steps>? {
//        // Invalid client
//        if (client == null) return null
//
//        val client = client!!
//        try {
//            val range = if(end == null) TimeRangeFilter.after(start.toJavaInstant())
//                        else TimeRangeFilter.between(start.toJavaInstant(), end.toJavaInstant())
//
//            return when(type) {
//                // AVG BPM entre X & Y
//                BiometricType.BPM -> {
//                    val data = client.readRecords(
//                        ReadRecordsRequest<HeartRateRecord>(range)
//                    ).records
//
//                    data.map { record ->
//                        val bpmAVG = record.samples
//                            .takeIf { samples -> samples.isNotEmpty() }
//                            ?.map { sample -> sample.beatsPerMinute }
//                            ?.average()
//                            ?: 0
//
//                        Steps(
//                            id = 0,
//                            start = record.startTime.toKotlinInstant(),
//                            end = record.endTime.toKotlinInstant(),
//                            //zone = record.startZoneOffset,
//                            type = type,
//                            value = bpmAVG.toFloat()
//                        )
//                    }
//                }
//                // Value em ms
//                BiometricType.HRV -> {
//                    val data = client.readRecords(
//                        ReadRecordsRequest<HeartRateVariabilityRmssdRecord>(range)
//                    ).records
//
//                    data.map { record ->
//                        Steps(
//                            id = 0,
//                            start = record.time.toKotlinInstant(),
//                            end = record.time.toKotlinInstant(),
//                            type = type,
//                            value = record.heartRateVariabilityMillis.toFloat()
//                        )
//                    }
//                }
//                BiometricType.RR -> {
//                    val data = client.readRecords(
//                        ReadRecordsRequest<RespiratoryRateRecord>(range)
//                    ).records
//
//                    data.map { record ->
//                        Steps(
//                            id = 0,
//                            start = record.time.toKotlinInstant(),
//                            end = record.time.toKotlinInstant(),
//                            type = type,
//                            value = record.rate.toFloat()
//                        )
//                    }
//                }
//                // Value em %
//                BiometricType.SPO2 -> {
//                    val data = client.readRecords(
//                        ReadRecordsRequest<OxygenSaturationRecord>(range)
//                    ).records
//
//                    data.map { record ->
//                        Steps(
//                            id = 0,
//                            start = record.time.toKotlinInstant(),
//                            end = record.time.toKotlinInstant(),
//                            type = type,
//                            value = record.percentage.value.toFloat()
//                        )
//                    }
//                }
//                BiometricType.STEPS -> {
//                    val data = client.readRecords(
//                        ReadRecordsRequest<StepsRecord>(range)
//                    ).records
//
//                    data.map { record ->
//                        Steps(
//                            id = 0,
//                            start = record.startTime.toKotlinInstant(),
//                            end = record.endTime.toKotlinInstant(),
//                            type = type,
//                            value = record.count.toFloat()
//                        )
//                    }
//                }
//                // Value em M
//                BiometricType.DISTANCE -> {
//                    val data = client.readRecords(
//                        ReadRecordsRequest<DistanceRecord>(range)
//                    ).records
//
//                    data.map { record ->
//                        Steps(
//                            id = 0,
//                            start = record.startTime.toKotlinInstant(),
//                            end = record.endTime.toKotlinInstant(),
//                            type = type,
//                            value = record.distance.inMeters.toFloat()
//                        )
//                    }
//                }
//            }
//        } catch (e: Exception) {
//            println("Failed to read record data, ${e.message}")
//            return null
//        }
//    }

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
}