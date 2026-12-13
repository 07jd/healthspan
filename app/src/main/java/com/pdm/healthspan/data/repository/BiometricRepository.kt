package com.pdm.healthspan.data.repository

import com.pdm.healthspan.data.local.exercise.ExerciseDao
import com.pdm.healthspan.data.local.steps.Source
import com.pdm.healthspan.data.local.steps.Steps
import com.pdm.healthspan.data.local.steps.StepsDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant

class BiometricRepository(
    private val healthConnectRepository: HealthConnectRepository,
    private val exerciseDao: ExerciseDao,
    private val stepsDao: StepsDao
) {
    // Cache results 2 days or older that come from health connect
    private val cacheDaysOffset = 2L

    // Gets steps from this week
    // [TODAY-6 DAYS ... TODAY]
    suspend fun getWeeklySteps(reference: LocalDate = LocalDate.now()) : List<Pair<LocalDate, Int>> {
        return withContext(Dispatchers.IO) {
            val zone = ZoneId.systemDefault()
            val start = reference.minusDays(6)
            val cacheLimit = reference.minusDays(cacheDaysOffset)
            val week = (0L..<7L).map { start.plusDays(it) }

            // Cached steps from health connect
            val cachedSteps = stepsDao.getAllByRange(
                start = start.plusDays(4).atStartOfDay(zone).toInstant().toKotlinInstant(),
                end = cacheLimit.atStartOfDay(zone).toInstant().toKotlinInstant()
            )
                .filter { it.source == Source.HEALTH_CONNECT }
                .associate {
                    it.start.toJavaInstant().atZone(zone).toLocalDate() to it.value.toInt()
                }

            // Steps registered by the app
            val appSteps = stepsDao.getAllByRange(
                start = start.atStartOfDay(zone).toInstant().toKotlinInstant(),
                end = reference.atStartOfDay(zone).toInstant().toKotlinInstant()
            )
                .filter { it.source == Source.APP }
                .associate {
                    it.end.toJavaInstant().atZone(zone).toLocalDate() to it.value.toInt()
                }

            // Get missing days
            val missingDays = week.filter { it !in cachedSteps }
            var dataFromConnect: Map<LocalDate, Long> = emptyMap()
            try {
                dataFromConnect = healthConnectRepository.getStepsPerDay(missingDays.first(), reference) ?: emptyMap()

                // Data to cache
                val dataToCache = missingDays
                    .filter { !it.isAfter(cacheLimit) }
                    .map { day ->
                        val instant = day.atStartOfDay(zone).toInstant().toKotlinInstant()
                        Steps(
                            id = 0,
                            start = instant,
                            end = instant,
                            value = (dataFromConnect[day] ?: 0L).toFloat(),
                            source = Source.HEALTH_CONNECT
                        )
                    }

                if (dataToCache.isNotEmpty()) stepsDao.insertAll(dataToCache)
            } catch (e: Exception) {
                println("Failed to get data from health connect!")
                e.printStackTrace()
            }

            week.map { day ->
                val cachedConnectVal = (cachedSteps[day] ?: 0)
                val cachedAppVal = (appSteps[day] ?: 0)
                val stepsFromConnect = (dataFromConnect[day]?.toInt() ?: 0)

                day to (cachedConnectVal + cachedAppVal + stepsFromConnect)
            }
        }
    }

    // Get steps taken today
    suspend fun getDailySteps(reference: LocalDate = LocalDate.now()) : Int {
        return withContext(Dispatchers.IO) {
            val zone = ZoneId.systemDefault()

            val cachedSteps = stepsDao.getAllByRange(
                start = reference.atStartOfDay(zone).toInstant().toKotlinInstant(),
                end = reference.plusDays(1).atStartOfDay(zone).toInstant().toKotlinInstant()
            )
                .filter { it.source == Source.APP }
                .sumOf { it.value.toInt() }

            var connectSteps = 0
            try {
                connectSteps = healthConnectRepository.getStepsPerDay(start = reference)?.toList()?.sumOf { it.second.toInt() }
                               ?: 0
            }catch (e: Exception) {
                e.printStackTrace()
            }

            (cachedSteps + connectSteps)
        }
    }

    // Returns the streak number of steps over the given objective
    suspend fun getStepsStreak(objective: Int, today: LocalDate = LocalDate.now()) : Int {
        var weekOffset = 0L
        var streak = 0
        var streakBroken = false

        while (!streakBroken) {
            val data = getWeeklySteps(today.minusWeeks(weekOffset))

            (0..<7).reversed().forEach {
                val objectiveDone = (data[it].second >= objective)

                when {
                    // Today's objective is not done, but don't break the streak over this
                    !objectiveDone && weekOffset.toInt() == 0 && it == 6 -> {}
                    !objectiveDone -> streakBroken = true
                    else -> streak += 1
                }
            }

            weekOffset += 1
        }

        return streak
    }

    suspend fun syncExercises() {
        val db = withContext(Dispatchers.IO) {
            exerciseDao.getNotSynced()
        }
        val toInsert = db.filter { it.uuid == null }

        toInsert.forEach { data ->
            val time      = healthConnectRepository.transformTimeData(data)
            val exercise  = healthConnectRepository.createExerciseRecord(time, data)
            val distance  = healthConnectRepository.createDistanceRecord(time, data)
            val steps     = healthConnectRepository.createStepRecord(time, data)
            val elevation = healthConnectRepository.createElevationRecord(time, data)

            val [uuid, dataUUID] = healthConnectRepository.insertExercise(
                exercise = exercise,
                distance = distance,
                steps = steps,
                elevation = elevation
            ) ?: (null to null)

            val updatedData = data.copy(
                uuid = uuid,
                associatedDataUUID = dataUUID ?: emptyList()
            )

            withContext(Dispatchers.IO) {
                exerciseDao.update(updatedData)
            }
        }
    }

    suspend fun wipeCache() {
        withContext(Dispatchers.IO) {
            val data = stepsDao.getAllBySource(source = Source.HEALTH_CONNECT)
            stepsDao.delete(data)
        }
    }

    // Workers call this when an exercise is finished
    suspend fun processExercise(iData: TrackingData) {
        // If all data is blank ignore
        if (iData.distance         == null  &&
            iData.steps            == null  &&
            iData.initialElevation == null
        ) return

        var data      = healthConnectRepository.dataToExercise(iData)
        val time      = healthConnectRepository.transformTimeData(iData)
        val exercise  = healthConnectRepository.createExerciseRecord(time, data)
        val distance  = healthConnectRepository.createDistanceRecord(time, data)
        val steps     = healthConnectRepository.createStepRecord(time, data)
        val elevation = healthConnectRepository.createElevationRecord(time, data)

        val [uuid, dataUUID] = healthConnectRepository.insertExercise(
            exercise = exercise,
            distance = distance,
            steps = steps,
            elevation = elevation
        ) ?: (null to null)


        data = data.copy(
            uuid = uuid,
            associatedDataUUID = dataUUID ?: emptyList()
        )

        withContext(Dispatchers.IO) {
            exerciseDao.insert(data)
        }
    }
}