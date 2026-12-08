package com.pdm.healthspan.data.local.exercise

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.health.connect.client.records.ExerciseSessionRecord
import com.pdm.healthspan.R

enum class ExerciseType {
    WALK,
    RUN
}

@StringRes
fun ExerciseType.toStringRes(): Int = when(this) {
    ExerciseType.WALK -> R.string.walk
    ExerciseType.RUN -> R.string.run
}

@DrawableRes
fun ExerciseType.toIconRes(): Int = when(this) {
    ExerciseType.WALK -> R.drawable.ic_person_walking
    ExerciseType.RUN -> R.drawable.ic_running_fill_round
}

fun ExerciseType.toHealthConnectType(): Int = when(this) {
    ExerciseType.WALK -> ExerciseSessionRecord.EXERCISE_TYPE_WALKING
    ExerciseType.RUN -> ExerciseSessionRecord.EXERCISE_TYPE_RUNNING
}