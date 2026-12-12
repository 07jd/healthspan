package com.pdm.healthspan.data.local.exercise

import android.Manifest
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.health.connect.client.records.ExerciseSessionRecord
import com.pdm.healthspan.R

private val locationOrStep = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACTIVITY_RECOGNITION)
private val location       = listOf(Manifest.permission.ACCESS_FINE_LOCATION)

@StringRes
fun String.toPermissionStringRes(): Int = when(this) {
    Manifest.permission.POST_NOTIFICATIONS -> R.string.grant_notification_permission
    Manifest.permission.ACCESS_FINE_LOCATION -> R.string.grant_location_permission
    Manifest.permission.ACTIVITY_RECOGNITION -> R.string.grant_step_permission
    else -> error("Invalid manifest permission: $this")
}

@StringRes
fun String.toPermissionUsageStringRes(): Int = when(this) {
    Manifest.permission.POST_NOTIFICATIONS -> R.string.grant_notification_usage
    Manifest.permission.ACCESS_FINE_LOCATION -> R.string.grant_location_usage
    Manifest.permission.ACTIVITY_RECOGNITION -> R.string.grant_step_usage
    else -> error("Invalid manifest permission: $this")
}

@StringRes
fun String.toPermissionNameStringRes(): Int = when(this) {
    Manifest.permission.POST_NOTIFICATIONS -> R.string.notifications
    Manifest.permission.ACCESS_FINE_LOCATION -> R.string.localization
    Manifest.permission.ACTIVITY_RECOGNITION -> R.string.steps
    else -> error("Invalid manifest permission: $this")
}

enum class ExerciseType(
    val permissions: List<String> = emptyList() // User must provide at least ONE of these to use this func
) {
    WALK(locationOrStep),
    RUN(locationOrStep),
    HIKING(locationOrStep),
    SKATING(location),
    BIKING(locationOrStep)
}

@StringRes
fun ExerciseType.toStringRes(): Int = when(this) {
    ExerciseType.WALK -> R.string.walk
    ExerciseType.RUN -> R.string.run
    ExerciseType.HIKING -> R.string.hiking
    ExerciseType.SKATING -> R.string.skating
    ExerciseType.BIKING -> R.string.biking
}

@DrawableRes
fun ExerciseType.toIconRes(): Int = when(this) {
    ExerciseType.WALK -> R.drawable.ic_person_walking
    ExerciseType.RUN -> R.drawable.ic_running_fill_round
    ExerciseType.HIKING -> R.drawable.ic_hiking
    ExerciseType.SKATING -> R.drawable.ic_skating
    ExerciseType.BIKING -> R.drawable.ic_biking
}

fun ExerciseType.toHealthConnectType(): Int = when(this) {
    ExerciseType.WALK -> ExerciseSessionRecord.EXERCISE_TYPE_WALKING
    ExerciseType.RUN -> ExerciseSessionRecord.EXERCISE_TYPE_RUNNING
    ExerciseType.HIKING -> ExerciseSessionRecord.EXERCISE_TYPE_HIKING
    ExerciseType.SKATING -> ExerciseSessionRecord.EXERCISE_TYPE_SKATING
    ExerciseType.BIKING -> ExerciseSessionRecord.EXERCISE_TYPE_BIKING
}