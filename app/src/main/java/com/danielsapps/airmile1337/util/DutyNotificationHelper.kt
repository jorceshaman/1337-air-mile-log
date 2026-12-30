package com.danielsapps.airmile1337.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.danielsapps.airmile1337.MainActivity
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity

object DutyNotificationHelper {
    const val CHANNEL_ID = "airmile1337_duty_channel_v10"
    const val SERVICE_CHANNEL_ID = "airmile1337_duty_service_channel"
    const val NOTIFICATION_ID = 1001
    const val TEST_NOTIFICATION_ID = 1002
    const val SERVICE_NOTIFICATION_ID = 9999

    @Volatile
    private var lastConfiguredLanguage: String? = null

    @Volatile
    private var lastConfiguredServiceLanguage: String? = null

    @Volatile
    private var legacyChannelsPurged: Boolean = false

    fun getActiveChannelId(context: Context): String = CHANNEL_ID

    fun isSamsungDevice(): Boolean = Build.MANUFACTURER.equals("samsung", ignoreCase = true)

    fun openChannelSettings(context: Context) {
        try {
            val intent = Intent(android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                putExtra(android.provider.Settings.EXTRA_CHANNEL_ID, getActiveChannelId(context))
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            BackupStorageHelper.openAppNotificationSettings(context)
        }
    }

    fun openSystemFilterNotificationSettings(context: Context) {
        try {
            val intent = Intent().apply {
                setClassName("com.android.settings", "com.android.settings.Settings\$ConfigureNotificationSettingsActivity")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val fallbackIntent = Intent("android.settings.NOTIFICATION_SETTINGS").apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {
                openChannelSettings(context)
            }
        }
    }

    fun createNotificationChannel(context: Context, appLanguage: String = "en") {
        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val existing = notificationManager.getNotificationChannel(CHANNEL_ID)
        if (existing != null && lastConfiguredLanguage == appLanguage) return

        val strings = AppLocalization.getStrings(appLanguage, context)
        val name = strings.notifChannelDutyName
        val descriptionText = strings.notifChannelDutyDesc
        val importance = NotificationManager.IMPORTANCE_HIGH

        // Purge legacy cached channels once per process lifetime
        if (!legacyChannelsPurged) {
            legacyChannelsPurged = true
            try {
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v2")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v3")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v4")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v5")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v6")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v7")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v7_alt")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v8")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v8_alt")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v9")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v9_alt")
                notificationManager.deleteNotificationChannel("airmile1337_duty_channel_v10_alt")
            } catch (_: Exception) {
            }
        }

        val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
            description = descriptionText
            setShowBadge(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            enableVibration(false)
            setSound(null, null)
        }
        notificationManager.createNotificationChannel(channel)
        lastConfiguredLanguage = appLanguage
    }

    fun createServiceNotificationChannel(context: Context, appLanguage: String = "en") {
        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (notificationManager.getNotificationChannel(SERVICE_CHANNEL_ID) != null && lastConfiguredServiceLanguage == appLanguage) return

        val strings = AppLocalization.getStrings(appLanguage, context)
        val channel = NotificationChannel(
            SERVICE_CHANNEL_ID,
            strings.notifChannelServiceName,
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = strings.notifChannelServiceDesc
            setShowBadge(false)
            lockscreenVisibility = android.app.Notification.VISIBILITY_SECRET
            enableVibration(false)
            setSound(null, null)
        }
        notificationManager.createNotificationChannel(channel)
        lastConfiguredServiceLanguage = appLanguage
    }

    fun buildServicePlaceholderNotification(
        context: Context,
        appLanguage: String = "en"
    ): android.app.Notification {
        createServiceNotificationChannel(context, appLanguage)
        val strings = AppLocalization.getStrings(appLanguage, context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val iconRes = try {
            if (com.danielsapps.airmile1337.R.drawable.ic_stat_duty != 0) com.danielsapps.airmile1337.R.drawable.ic_stat_duty
            else com.danielsapps.airmile1337.R.mipmap.ic_launcher
        } catch (_: Throwable) {
            com.danielsapps.airmile1337.R.mipmap.ic_launcher
        }

        return NotificationCompat.Builder(context, SERVICE_CHANNEL_ID)
            .setSmallIcon(iconRes)
            .setContentTitle(strings.notifServiceEngineTitle)
            .setContentText(strings.notifServiceEngineDesc)
            .setStyle(NotificationCompat.BigTextStyle().bigText(strings.notifServiceEngineBigText))
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .setAutoCancel(false)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }

    fun openLockScreenNotificationSettings(context: Context) {
        try {
            val intent = Intent("android.settings.LOCK_SCREEN_SETTINGS").apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            openChannelSettings(context)
        }
    }

    fun buildOnDutyNotification(
        context: Context,
        shift: ShortHaulShiftEntity,
        elapsedMinutes: Int,
        truckNumber: String,
        subStatus: String? = null,
        appLanguage: String = "en"
    ): android.app.Notification {
        createNotificationChannel(context, appLanguage)
        val strings = AppLocalization.getStrings(appLanguage, context)

        val hours = elapsedMinutes / 60
        val minutes = elapsedMinutes % 60
        val remainingMin = (14 * 60 - elapsedMinutes).coerceAtLeast(0)
        val remHours = remainingMin / 60
        val remMin = remainingMin % 60

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val truckStr = try {
            if (truckNumber.isNotBlank()) String.format(strings.notifDutyTruckFormat, truckNumber) else strings.notifTruckUnitActive
        } catch (_: Exception) {
            if (truckNumber.isNotBlank()) "Truck: $truckNumber" else "Truck Active"
        }

        val contentText = try {
            String.format(strings.notifDutyContentFormat, truckStr, hours, minutes, remHours, remMin)
        } catch (_: Exception) {
            "$truckStr • On-Duty: ${hours}h ${minutes}m • Rem: ${remHours}h ${remMin}m"
        }

        val baseLabel = try {
            strings.basePrimaryTerminalFallback
        } catch (_: Exception) {
            "Home Terminal"
        }

        val bigTextBody = buildString {
            append(contentText)
            append("\n$baseLabel: ").append(shift.baseOfOperations)
            if (!subStatus.isNullOrBlank()) {
                append("\n").append(String.format(strings.notifGpsPrefixFormat, subStatus))
            }
        }

        val title = try {
            strings.notifShiftActive14hTitle
        } catch (_: Exception) {
            "Active Shift • 14-Hour Window"
        }

        val channelId = getActiveChannelId(context)
        val iconRes = try {
            if (com.danielsapps.airmile1337.R.drawable.ic_stat_duty != 0) com.danielsapps.airmile1337.R.drawable.ic_stat_duty
            else com.danielsapps.airmile1337.R.mipmap.ic_launcher
        } catch (_: Throwable) {
            com.danielsapps.airmile1337.R.mipmap.ic_launcher
        }

        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(iconRes)
            .setContentTitle(title)
            .setContentText(contentText)
            .setSubText(subStatus)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigTextBody))
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(false)
            .setOngoing(false)
            .setContentIntent(pendingIntent)
            .build()
    }

    fun buildTestAlertNotification(
        context: Context,
        appLanguage: String = "en"
    ): android.app.Notification {
        createNotificationChannel(context, appLanguage)
        val strings = AppLocalization.getStrings(appLanguage, context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = getActiveChannelId(context)
        val iconRes = try {
            if (com.danielsapps.airmile1337.R.drawable.ic_stat_duty != 0) com.danielsapps.airmile1337.R.drawable.ic_stat_duty
            else com.danielsapps.airmile1337.R.mipmap.ic_launcher
        } catch (_: Throwable) {
            com.danielsapps.airmile1337.R.mipmap.ic_launcher
        }

        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(iconRes)
            .setContentTitle(strings.notifTestAlertTitle)
            .setContentText(strings.notifTestAlertDesc)
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(strings.notifTestAlertBigText)
            )
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setOngoing(false)
            .setContentIntent(pendingIntent)
            .build()
    }

    fun postOnDutyNotification(
        context: Context,
        shift: ShortHaulShiftEntity,
        elapsedMinutes: Int? = null,
        truckNumber: String? = null,
        subStatus: String? = null,
        appLanguage: String = "en"
    ) {
        try {
            if (!BackupStorageHelper.isNotificationPermissionGranted(context)) return
            val now = System.currentTimeMillis()
            val effectiveElapsed = elapsedMinutes ?: (((now - shift.signInTimeMillis) / 60_000L).toInt().coerceAtLeast(0))
            val effectiveTruck = truckNumber ?: shift.truckNumber
            val notif = buildOnDutyNotification(
                context = context,
                shift = shift,
                elapsedMinutes = effectiveElapsed,
                truckNumber = effectiveTruck,
                subStatus = subStatus,
                appLanguage = appLanguage
            )
            val mgr = NotificationManagerCompat.from(context)
            mgr.notify(NOTIFICATION_ID, notif)
        } catch (_: SecurityException) {
        } catch (e: Throwable) {
            android.util.Log.e("DutyNotificationHelper", "postOnDutyNotification error", e)
        }
    }

    fun cancelOnDutyNotification(context: Context) {
        try {
            val manager = NotificationManagerCompat.from(context)
            manager.cancel(NOTIFICATION_ID)
            manager.cancel(SERVICE_NOTIFICATION_ID)
        } catch (_: Exception) {
            // Ignore
        }
    }
}
