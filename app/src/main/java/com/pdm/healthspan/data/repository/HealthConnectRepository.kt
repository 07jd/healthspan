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