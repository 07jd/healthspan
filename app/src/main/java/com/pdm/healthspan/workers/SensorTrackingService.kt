package com.pdm.healthspan.workers

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.pdm.healthspan.R
import com.pdm.healthspan.data.local.Database
import com.pdm.healthspan.data.local.exercise.ExerciseType
import com.pdm.healthspan.data.local.exercise.toStringRes
import com.pdm.healthspan.data.repository.BiometricRepository
import com.pdm.healthspan.data.repository.HealthConnectRepository
import com.pdm.healthspan.data.repository.PositionData
import com.pdm.healthspan.data.repository.TrackingData
import com.pdm.healthspan.data.repository.TrackingRepository
import com.pdm.healthspan.ui.exercises.activity.ExerciseActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.time.Clock

class SensorTrackingService : Service(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private lateinit var fusedLocation: FusedLocationProviderClient
    private lateinit var biometricRepository: BiometricRepository

    private var hasLocationPermission: Boolean = false
    private var hasStepPermission: Boolean = false

    private var lastLocation: Location? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var exerciseType: ExerciseType = ExerciseType.entries.first()

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        fusedLocation = LocationServices.getFusedLocationProviderClient(this)

        val db = Database.get(this)
        biometricRepository = BiometricRepository(
            healthConnectRepository = HealthConnectRepository(this),
            exerciseDao = db.exerciseDao,
            stepsDao = db.stepsDao
        )
    }

    // Stop listening to sensors before quiting
    override fun onDestroy() {
        sensorManager.unregisterListener(this)
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // START_STICKY == system recreates service if closed by lacking resources etc...
        //      _NOT_STICKY = doesn't recreate
        if (intent?.action == STOP_SERVICE_ACTION) {
            stopTracking()
            return START_NOT_STICKY
        } else if (intent?.action == CANCEL_SERVICE_ACTION) {
            stopTracking(processData = false)
            return START_NOT_STICKY
        }

        // Get exercise type
        val passedType = ExerciseType.entries.getOrNull(intent?.getIntExtra("EXERCISE_TYPE", 0) ?: 0)
                   ?: ExerciseType.entries.first()

        exerciseType = passedType
        startTracking()
        return START_STICKY
    }

    private fun startTracking() {
        startLocationUpdatesIfPermitted()

        hasStepPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED

        val hasStepDetectionPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED

        var serviceType = 0
        if(hasStepDetectionPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) serviceType = serviceType or ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
        if(hasLocationPermission) serviceType = serviceType or ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
        if (serviceType == 0) {
            println("No permissions")
            stopSelf()
            return
        }

        startForeground(
            NOTIFICATION_ID,
            createNotification(),
            serviceType
        )

        // Update state
        TrackingRepository.update {
            TrackingData(
                start = Clock.System.now(),
                tracking = true,
                type = exerciseType,
                usedStepSensor = hasStepPermission,
                usedLocationSensor = hasLocationPermission
            )
        }

        // Lock cpu
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        @SuppressLint("WakelockTimeout") // THe lock is released on stop or on destroy so it's ok to ignore the warning
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "app:healthspan_tracking"
        ).apply { acquire() }

        // Register sensor listener
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR).let { sensor ->
            if(sensor == null) {
                TrackingRepository.update { it.copy(usedStepSensor = false) }
            } else {
                sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            }
        }
    }

    private fun stopTracking(processData: Boolean = true) {
        sensorManager.unregisterListener(this)
        fusedLocation.removeLocationUpdates(locationCallback)

        val data = TrackingRepository.uiState.value.copy(tracking = false, end = Clock.System.now())
        TrackingRepository.update { data }

        // Send data to be processed
        if (processData) {
            serviceScope.launch {
                biometricRepository.processExercise(data)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }

        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    override fun onBind(intent: Intent?): IBinder? { return null }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }

    override fun onSensorChanged(event: SensorEvent?) {
        // Only sensor to listen is the step sensor
        if (event == null || event.sensor.type != Sensor.TYPE_STEP_DETECTOR) return

        TrackingRepository.update {
            it.copy(
                steps = (it.steps ?: 0) + 1
            )
        }
    }

    // Location logic
    private fun startLocationUpdatesIfPermitted() {
        hasLocationPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasLocationPermission) return

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            LOCATION_UPDATE_INTERVAL
        )
            .setMinUpdateDistanceMeters(LOCATION_MIN_UPDATE_DISTANCE)
            .build()

        fusedLocation.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(data: LocationResult) {
            for (location in data.locations) {
                if (location.accuracy > 15f) continue // inaccurate

                val prev = lastLocation
                if(prev == null) {
                    lastLocation = location
                    continue
                }

                val distance = prev.distanceTo(location)
                val dt = (location.elapsedRealtimeNanos - prev.elapsedRealtimeNanos) / 1e9f // ns em s
                if (dt <= 0) continue

                val speed = if(location.hasSpeed()) location.speed
                            else distance/dt
                val filter = maxOf(LOCATION_MIN_UPDATE_DISTANCE, location.accuracy, prev.accuracy)

                when {
                    speed < .5f -> lastLocation = location       // parado
                    distance < filter -> {}                      // noise
                    distance > 100f   -> lastLocation = location // pulo enorme
                    else -> {
                        val elevation = if(location.hasAltitude()) location.altitude else null
                        TrackingRepository.update {
                            it.copy(
                                initialElevation = it.initialElevation ?: elevation?.toFloat(),
                                elevation = it.elevation ?: elevation?.toFloat(),
                                distance = (it.distance ?: 0f) + distance,
                                positions = it.positions + PositionData(
                                    time = location.time,
                                    lat = location.latitude,
                                    lon = location.longitude,
                                    altitude = elevation,
                                    accuracy = location.accuracy,
                                    speed = speed
                                )
                            )
                        }

                        lastLocation = location
                    }
                }
            }
        }
    }

    // Notification logic
    private fun createNotification(): Notification {
        // Create channel
        val channel = NotificationChannel(
            CHANNEL_ID,
            "tracking",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        // Create notification
        val stopIntent = PendingIntent.getService(
            this,
            0,
            Intent(this, SensorTrackingService::class.java).setAction(STOP_SERVICE_ACTION),
            PendingIntent.FLAG_IMMUTABLE
        )

        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, ExerciseActivity::class.java).apply {
                putExtra("ONGOING_EXERCISE", true)
                putExtra("EXERCISE_TYPE", exerciseType.ordinal)

                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.exercise_ongoing, getString(exerciseType.toStringRes())))
            .setSmallIcon(R.drawable.ic_logo_color)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.finish), stopIntent)
            .setOngoing(true)
            .build()
    }

    companion object {
        // Location stuff
        const val LOCATION_UPDATE_INTERVAL = 3 * 1000L /* 2.5s */
        const val LOCATION_MIN_UPDATE_DISTANCE = 1.5f  /* 1.5m */

        // Service stuff
        const val STOP_SERVICE_ACTION = "STOP_SERVICE_ACTION"
        const val CANCEL_SERVICE_ACTION = "CANCEL_SERVICE_ACTION"


        // Notification stuff
        const val CHANNEL_ID = "tracking_channel"
        const val NOTIFICATION_ID = 1
    }
}