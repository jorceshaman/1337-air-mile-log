package com.danielsapps.airmile1337.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.danielsapps.airmile1337.MainActivity
import com.danielsapps.airmile1337.data.db.ShortHaulDatabase
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent) ?: return
        if (geofencingEvent.hasError()) return

        val triggeringGeofences = geofencingEvent.triggeringGeofences ?: emptyList()
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = ShortHaulDatabase.getDatabase(context)
                val rootSettings = db.shortHaulDao().getDriverSettingsDirect()
                val activeProfileId = rootSettings?.activeProfileId?.takeIf { it > 0 } ?: 1
                val settings = db.shortHaulDao().getDriverSettingsDirectById(activeProfileId) ?: rootSettings
                if (settings == null || !settings.geofencingEnabled) return@launch

                // Strict On-Duty Check: Do NOT process geofences or send notifications when OFF DUTY
                val activeShift = db.shortHaulDao().getActiveShiftDirect(settings.id)
                    ?: db.shortHaulDao().getAnyActiveShiftDirect()
                if (activeShift == null) return@launch

                // Ping GPS immediately before giving warning to confirm location
                val geofenceManager = GeofenceManager(context)
                val location = geofenceManager.acquireCurrentLocation() ?: return@launch

                val isCanada = settings.isCanada()
                val dist = if (isCanada) {
                    GeofenceManager.calculateDistanceInKm(
                        location.latitude,
                        location.longitude,
                        settings.terminalLatitude,
                        settings.terminalLongitude
                    )
                } else {
                    GeofenceManager.calculateDistanceInMiles(
                        location.latitude,
                        location.longitude,
                        settings.terminalLatitude,
                        settings.terminalLongitude
                    )
                }

                val layer = GeofenceManager.getGeofenceLayer(dist, isCanada)
                val strings = AppLocalization.getStrings(settings.appLanguage, context)
                val limitStr = if (isCanada) strings.geofenceLimitCanada else strings.geofenceLimitUs

                for (geofence in triggeringGeofences) {
                    when (geofence.requestId) {
                        GeofenceManager.GEOFENCE_BOUNDARY_ID -> {
                            if (layer == GeofenceLayer.LAYER_4_EXCEEDED) {
                                if (settings.geofenceNotifyLayer4Exceeded) {
                                    sendNotification(
                                        context = context,
                                        notificationId = 8001,
                                        title = strings.notifGeofenceExceededTitle,
                                        message = String.format(strings.notifGeofenceExceededMessageFormat, limitStr),
                                        appLanguage = settings.appLanguage
                                    )
                                }
                                if (activeShift.is150AirMileConfirmed) {
                                    db.shortHaulDao().updateShift(activeShift.copy(is150AirMileConfirmed = false))
                                }
                            }
                        }
                        GeofenceManager.GEOFENCE_BUFFER_ID -> {
                            if (layer == GeofenceLayer.LAYER_3_BUFFER && settings.geofenceNotifyLayer3Buffer) {
                                sendNotification(
                                    context = context,
                                    notificationId = 8002,
                                    title = strings.notifGeofenceApproachingTitle,
                                    message = String.format(strings.notifGeofenceApproachingMessageFormat, limitStr),
                                    appLanguage = settings.appLanguage
                                )
                            }
                        }
                    }
                }
            } finally {
                try {
                    pendingResult?.finish()
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun sendNotification(context: Context, notificationId: Int, title: String, message: String, appLanguage: String = "en") {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "short_haul_geofence_channel"

        val strings = AppLocalization.getStrings(appLanguage, context)
        val channel = NotificationChannel(
            channelId,
            strings.notifChannelGeofenceName,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = strings.notifChannelGeofenceDesc
            enableVibration(true)
        }
        nm.createNotificationChannel(channel)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        nm.notify(notificationId, notification)
    }
}
