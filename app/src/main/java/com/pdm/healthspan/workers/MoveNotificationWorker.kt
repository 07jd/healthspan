package com.pdm.healthspan.workers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.pdm.healthspan.MainActivity
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.preferences.PreferencesManager
import kotlinx.coroutines.flow.first
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object MoveNotificationScheduler {
    private const val WORK_NAME = "move_reminder"

    fun update(context: Context, intervalMinutes: Int?) {
        val workManager = WorkManager.getInstance(context)

        if (intervalMinutes == null) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }

        val minutes = intervalMinutes.coerceIn(60, 24*60).toLong()
        val workRequest = PeriodicWorkRequestBuilder<MoveNotificationWorker>(
            repeatInterval = minutes,
            repeatIntervalTimeUnit = TimeUnit.MINUTES
        ).build()

        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }
}

class MoveNotificationWorker(
    private val context: Context,
    params: WorkerParameters
): CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val channelID = "move_reminder"
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(
            NotificationChannel(
                channelID,
                "Move reminder",
                NotificationManager.IMPORTANCE_LOW
            )
        )

        // Android 13 >= necessita de permissoes
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return Result.success()

        // Verificar se entre as horas q o utilizador permite
        val preferences = PreferencesManager(context)
        val [start, end] = preferences.reminderToMoveTimeRange.first()
        val now = LocalTime.now()
        val current = now.hour * 60 + now.minute
        if (current !in start..end) return Result.success()


        val launchAppIntent = Intent(
            context, MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pIntent = PendingIntent.getActivity(
            context,
            0,
            launchAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, channelID)
            .setSmallIcon(R.drawable.ic_logo_color)
            .setContentTitle(context.getString(R.string.notification_move_title))
            .setContentText(context.getString(R.string.notification_move_text))
            .setContentIntent(pIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)
        return Result.success()
    }
}