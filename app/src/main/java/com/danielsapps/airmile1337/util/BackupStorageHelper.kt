package com.danielsapps.airmile1337.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import com.danielsapps.airmile1337.R
import java.io.InputStream
import java.io.OutputStream

/**
 * Manages Storage Access Framework (SAF) folder permissions, document writes,
 * and completion notifications for unified manual and scheduled backups.
 */
object BackupStorageHelper {

    const val BACKUP_NOTIFICATION_CHANNEL_ID = "1337_automated_backups"
    private const val NOTIFICATION_ID = 133702

    fun takePersistablePermission(context: Context, treeUri: Uri) {
        try {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(treeUri, flags)
        } catch (_: Exception) {
            // Permission grant handled gracefully
        }
    }

    fun getFolderDisplayName(context: Context, treeUriString: String, languageCode: String? = null): String {
        val strings = AppLocalization.getStrings(languageCode ?: "en")
        if (treeUriString.isBlank()) return strings.storageNotConfigured
        return try {
            val treeUri = treeUriString.toUri()
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            val cursor = context.contentResolver.query(
                docUri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )
            val resolvedName = cursor?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) c.getString(idx) else null
                } else null
            }
            if (!resolvedName.isNullOrBlank()) {
                resolvedName
            } else {
                val path = treeUri.path ?: treeUriString
                path.substringAfterLast(":").substringAfterLast("/")
            }
        } catch (_: Exception) {
            strings.storageSelectedFolder
        }
    }

    fun saveFileToUserBackupFolder(
        context: Context,
        folderUriString: String,
        fileName: String,
        mimeType: String,
        writeAction: (OutputStream) -> Unit
    ): Uri? {
        if (folderUriString.isBlank()) return null
        return try {
            val treeUri = folderUriString.toUri()
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            val targetUri = DocumentsContract.createDocument(
                context.contentResolver,
                parentDocUri,
                mimeType,
                fileName
            ) ?: return null

            context.contentResolver.openOutputStream(targetUri)?.use { outStream ->
                writeAction(outStream)
            }
            targetUri
        } catch (_: Exception) {
            null
        }
    }

    fun copyUriToUserBackupFolder(
        context: Context,
        folderUriString: String,
        sourceUri: Uri,
        destinationFileName: String,
        mimeType: String
    ): Uri? {
        if (folderUriString.isBlank()) return null
        return try {
            val treeUri = folderUriString.toUri()
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            val targetUri = DocumentsContract.createDocument(
                context.contentResolver,
                parentDocUri,
                mimeType,
                destinationFileName
            ) ?: return null

            context.contentResolver.openInputStream(sourceUri)?.use { input: InputStream ->
                context.contentResolver.openOutputStream(targetUri)?.use { output: OutputStream ->
                    input.copyTo(output)
                }
            }
            targetUri
        } catch (_: Exception) {
            null
        }
    }

    fun ensureNotificationChannel(context: Context, appLanguage: String = "en") {
        val strings = AppLocalization.getStrings(appLanguage, context)
        val name = strings.notifChannelBackupName
        val descriptionText = strings.notifChannelBackupDesc
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel(BACKUP_NOTIFICATION_CHANNEL_ID, name, importance).apply {
            description = descriptionText
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.createNotificationChannel(channel)
    }

    fun showBackupCompletedNotification(
        context: Context,
        title: String,
        message: String,
        fileUri: Uri?,
        mimeType: String = "application/octet-stream",
        appLanguage: String = "en"
    ) {
        ensureNotificationChannel(context, appLanguage)
        val strings = AppLocalization.getStrings(appLanguage, context)

        val builder = NotificationCompat.Builder(context, BACKUP_NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_duty)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        if (fileUri != null) {
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(fileUri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val pendingViewIntent = PendingIntent.getActivity(
                context,
                0,
                viewIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, fileUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val pendingShareIntent = PendingIntent.getActivity(
                context,
                1,
                Intent.createChooser(shareIntent, strings.storageShareBackupChooserTitle),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            builder.setContentIntent(pendingViewIntent)
            builder.addAction(0, strings.notifActionShareSend, pendingShareIntent)
        }

        try {
            val manager = NotificationManagerCompat.from(context)
            manager.notify(NOTIFICATION_ID, builder.build())
        } catch (_: SecurityException) {
            // Notification permission gracefully handled
        }
    }

    fun isNotificationPermissionGranted(context: Context): Boolean {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) {
            return false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionGranted = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!permissionGranted) return false
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val channel = notificationManager?.getNotificationChannel(DutyNotificationHelper.getActiveChannelId(context))
        if (channel != null && (channel.importance == NotificationManager.IMPORTANCE_NONE)) {
            return false
        }
        return true
    }

    fun openAppNotificationSettings(context: Context) {
        try {
            val intent = Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val fallbackIntent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {
                // Best effort
            }
        }
    }

    fun isBatteryOptimizationIgnored(context: Context): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
        return powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: true
    }

    fun openBatteryOptimizationSettings(context: Context) {
        try {
            val intent = Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val fallbackIntent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {
                // Best effort
            }
        }
    }
}
