package com.danielsapps.airmile1337.util

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.danielsapps.airmile1337.data.db.ShortHaulDatabase
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class DutyForegroundService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private var updateJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        try {
            DutyNotificationHelper.createNotificationChannel(applicationContext)
            DutyNotificationHelper.createServiceNotificationChannel(applicationContext)
        } catch (_: Throwable) {
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopForegroundService(explicitStop = true)
            return START_NOT_STICKY
        }

        val forceEnable = intent?.getBooleanExtra(EXTRA_FORCE_ENABLE, false) == true
        val profileIdExtra = intent?.getIntExtra(EXTRA_PROFILE_ID, -1) ?: -1
        val truckExtra = intent?.getStringExtra(EXTRA_TRUCK_NUMBER).orEmpty()
        val baseExtra = intent?.getStringExtra(EXTRA_BASE_OF_OPS).orEmpty()
        val signInTimeExtra = intent?.getLongExtra(EXTRA_SIGN_IN_TIME, -1L) ?: -1L
        val langExtra = intent?.getStringExtra(EXTRA_APP_LANGUAGE) ?: "en"

        // Immediately invoke startForeground with crash-proof wrapper to satisfy API 34+ contract
        // without ANY blocking database calls on the Main Thread.
        try {
            val now = System.currentTimeMillis()
            val effectiveSignIn = if (signInTimeExtra > 0L) signInTimeExtra else now
            val elapsedMinutes = ((now - effectiveSignIn) / 60_000L).toInt().coerceAtLeast(0)
            val localEpochDay = java.time.Instant.ofEpochMilli(now)
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate()
                .toEpochDay()
            val displayShift = ShortHaulShiftEntity(
                dateEpochDay = localEpochDay,
                baseOfOperations = baseExtra.ifBlank { "Home Terminal" },
                signInTimeMillis = effectiveSignIn,
                truckNumber = truckExtra,
            )

            val placeholderNotification = DutyNotificationHelper.buildServicePlaceholderNotification(
                context = applicationContext,
                appLanguage = langExtra
            )

            val initialNotification = DutyNotificationHelper.buildOnDutyNotification(
                context = applicationContext,
                shift = displayShift,
                elapsedMinutes = elapsedMinutes,
                truckNumber = truckExtra,
                subStatus = null,
                appLanguage = langExtra,
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                try {
                    ServiceCompat.startForeground(
                        this,
                        DutyNotificationHelper.SERVICE_NOTIFICATION_ID,
                        placeholderNotification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                    )
                } catch (e: Throwable) {
                    android.util.Log.w("DutyForegroundService", "specialUse startForeground fallback", e)
                    try {
                        startForeground(DutyNotificationHelper.SERVICE_NOTIFICATION_ID, placeholderNotification)
                    } catch (e2: Throwable) {
                        android.util.Log.e("DutyForegroundService", "plain startForeground fallback failed", e2)
                    }
                }
            } else {
                try {
                    startForeground(DutyNotificationHelper.SERVICE_NOTIFICATION_ID, placeholderNotification)
                } catch (_: Throwable) {
                    ServiceCompat.startForeground(
                        this,
                        DutyNotificationHelper.SERVICE_NOTIFICATION_ID,
                        placeholderNotification,
                        0
                    )
                }
            }

            val manager = NotificationManagerCompat.from(applicationContext)
            try {
                manager.notify(DutyNotificationHelper.NOTIFICATION_ID, initialNotification)
            } catch (_: SecurityException) {
            }
        } catch (e: Throwable) {
            android.util.Log.e("DutyForegroundService", "startForeground fatal error", e)
        }

        startPeriodicUpdate(forceEnable, profileIdExtra, signInTimeExtra, truckExtra, baseExtra)
        return START_STICKY
    }

    private fun startPeriodicUpdate(
        forceEnable: Boolean = false,
        requestedProfileId: Int = -1,
        signInTimeExtra: Long = -1L,
        truckExtra: String = "",
        baseExtra: String = ""
    ) {
        updateJob?.cancel()
        updateJob = serviceScope.launch(Dispatchers.IO) {
            try {
                val db = ShortHaulDatabase.getDatabase(applicationContext)

                val baseSettings = db.shortHaulDao().getDriverSettingsDirectById(1)
                val resolvedProfileId = when {
                    requestedProfileId > 0 -> requestedProfileId
                    (baseSettings?.activeProfileId ?: 0) > 0 -> baseSettings!!.activeProfileId
                    else -> 1
                }

                var currentShift = db.shortHaulDao().getActiveShiftDirect(resolvedProfileId)
                    ?: db.shortHaulDao().getAnyActiveShiftDirect()

                // Allow brief asynchronous Room insertion window if started during sign-in
                var attempts = 0
                while (currentShift == null && (signInTimeExtra > 0L || forceEnable) && attempts < 6) {
                    delay(200.milliseconds)
                    currentShift = db.shortHaulDao().getActiveShiftDirect(resolvedProfileId)
                        ?: db.shortHaulDao().getAnyActiveShiftDirect()
                    attempts++
                }

                if (currentShift == null && signInTimeExtra > 0L) {
                    val zoneId = baseSettings?.resolveTerminalZoneId() ?: java.time.ZoneId.systemDefault()
                    currentShift = ShortHaulShiftEntity(
                        driverProfileId = resolvedProfileId,
                        dateEpochDay = java.time.LocalDate.now(zoneId).toEpochDay(),
                        baseOfOperations = baseExtra.ifBlank { baseSettings?.defaultBaseOfOperations ?: "Home Terminal" },
                        signInTimeMillis = signInTimeExtra,
                        truckNumber = truckExtra.ifBlank { baseSettings?.defaultTruckNumber.orEmpty() },
                        status = ShortHaulShiftEntity.STATUS_ON_DUTY
                    )
                }

                val activeProfileForShift = currentShift?.driverProfileId ?: resolvedProfileId
                var currentSettings = db.shortHaulDao().getDriverSettingsDirectById(activeProfileForShift)
                    ?: baseSettings

                val isExplicitlyDisabled = !forceEnable && currentSettings != null && !currentSettings.persistentNotificationEnabled
                val isExplicitlyOffDuty = currentShift != null && currentShift.status == ShortHaulShiftEntity.STATUS_OFF_DUTY

                if (isExplicitlyDisabled || isExplicitlyOffDuty) {
                    stopForegroundService(explicitStop = true)
                    return@launch
                }

                while (isActive) {
                    val freshShift = db.shortHaulDao().getActiveShiftDirect(activeProfileForShift)
                        ?: db.shortHaulDao().getAnyActiveShiftDirect()
                    if (freshShift != null) {
                        currentShift = freshShift
                    } else if (currentShift != null && currentShift.id > 0) {
                        val checkShift = db.shortHaulDao().getShiftById(currentShift.id)
                        if (checkShift != null && checkShift.status != ShortHaulShiftEntity.STATUS_ON_DUTY) {
                            stopForegroundService(explicitStop = true)
                            break
                        }
                    }
                    currentSettings = db.shortHaulDao().getDriverSettingsDirectById(activeProfileForShift)
                        ?: baseSettings

                    val currentIsDisabled = !forceEnable && currentSettings != null && !currentSettings.persistentNotificationEnabled
                    val currentIsOffDuty = currentShift != null && currentShift.status == ShortHaulShiftEntity.STATUS_OFF_DUTY

                    if (currentIsDisabled || currentIsOffDuty) {
                        stopForegroundService(explicitStop = true)
                        break
                    }

                    val shiftToDisplay = currentShift ?: run {
                        delay(1000.milliseconds)
                        continue
                    }

                    val currentTime = System.currentTimeMillis()
                    val breakMinutes = shiftToDisplay.getTotalBreakMinutesAt(currentTime)
                    val currentElapsedMinutes = (((currentTime - shiftToDisplay.signInTimeMillis) / 60_000L).toInt() - breakMinutes).coerceAtLeast(0)
                    val currentTruck = shiftToDisplay.truckNumber.ifBlank { currentSettings?.defaultTruckNumber.orEmpty() }

                    val notification = DutyNotificationHelper.buildOnDutyNotification(
                        context = applicationContext,
                        shift = shiftToDisplay,
                        elapsedMinutes = currentElapsedMinutes,
                        truckNumber = currentTruck,
                        subStatus = null,
                        appLanguage = currentSettings?.appLanguage ?: "en"
                    )

                    val manager = NotificationManagerCompat.from(applicationContext)
                    try {
                        manager.notify(DutyNotificationHelper.NOTIFICATION_ID, notification)
                    } catch (_: SecurityException) {
                    }

                    val intervalMins = (currentSettings?.persistentNotificationIntervalMinutes ?: 1).coerceIn(1, 60)
                    delay((intervalMins * 60_000L).milliseconds)
                }
            } catch (e: Throwable) {
                android.util.Log.e("DutyForegroundService", "Error in periodic update loop", e)
                // Do not kill or cancel the notification on transient database query or loop errors
            }
        }
    }

    private fun stopForegroundService(explicitStop: Boolean = false) {
        updateJob?.cancel()
        updateJob = null
        try {
            stopForeground(STOP_FOREGROUND_REMOVE)
            DutyNotificationHelper.cancelOnDutyNotification(applicationContext)
        } catch (_: Throwable) {
        }
        stopSelf()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        // Keep active foreground tracking alive across recent app list dismissals
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        // Do NOT cancel ongoing status bar notification here; system may recycle the service process
    }

    companion object {
        const val ACTION_START = "com.danielsapps.airmile1337.action.START_DUTY_SERVICE"
        const val ACTION_STOP = "com.danielsapps.airmile1337.action.STOP_DUTY_SERVICE"
        const val EXTRA_FORCE_ENABLE = "com.danielsapps.airmile1337.extra.FORCE_ENABLE"
        const val EXTRA_PROFILE_ID = "com.danielsapps.airmile1337.extra.PROFILE_ID"
        const val EXTRA_TRUCK_NUMBER = "com.danielsapps.airmile1337.extra.TRUCK_NUMBER"
        const val EXTRA_BASE_OF_OPS = "com.danielsapps.airmile1337.extra.BASE_OF_OPS"
        const val EXTRA_SIGN_IN_TIME = "com.danielsapps.airmile1337.extra.SIGN_IN_TIME"
        const val EXTRA_APP_LANGUAGE = "com.danielsapps.airmile1337.extra.APP_LANGUAGE"

        fun start(
            context: Context,
            forceEnable: Boolean = true,
            profileId: Int = -1,
            truckNumber: String? = null,
            baseOfOperations: String? = null,
            signInTimeMillis: Long = -1L,
            appLanguage: String? = null
        ) {
            val intent = Intent(context, DutyForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_FORCE_ENABLE, forceEnable)
                if (profileId > 0) putExtra(EXTRA_PROFILE_ID, profileId)
                if (!truckNumber.isNullOrBlank()) putExtra(EXTRA_TRUCK_NUMBER, truckNumber)
                if (!baseOfOperations.isNullOrBlank()) putExtra(EXTRA_BASE_OF_OPS, baseOfOperations)
                if (signInTimeMillis > 0L) putExtra(EXTRA_SIGN_IN_TIME, signInTimeMillis)
                if (!appLanguage.isNullOrBlank()) putExtra(EXTRA_APP_LANGUAGE, appLanguage)
            }
            try {
                ContextCompat.startForegroundService(context, intent)
            } catch (_: Throwable) {
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, DutyForegroundService::class.java).apply {
                action = ACTION_STOP
            }
            try {
                context.startService(intent)
            } catch (_: Throwable) {
            }
        }
    }
}
