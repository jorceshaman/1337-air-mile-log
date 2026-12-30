package com.danielsapps.airmile1337.util

import android.content.Context
import android.net.Uri
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.repository.ShortHaulRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ScheduledBackupExecutionResult(
    val bakSaved: Boolean,
    val pdfSaved: Boolean,
    val bakUri: Uri?,
    val pdfUri: Uri?,
    val recordsPurged: Int,
    val profileCount: Int = 1
)

object ScheduledBackupManager {

    private const val ONE_DAY_MILLIS = 24L * 60 * 60 * 1000
    const val WEEKLY_INTERVAL_MILLIS = 7L * ONE_DAY_MILLIS
    const val MONTHLY_INTERVAL_MILLIS = 30L * ONE_DAY_MILLIS

    fun shouldRunScheduledBackup(settings: DriverSettingsEntity, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!settings.scheduledBackupEnabled) return false
        val interval = if (settings.scheduledBackupFrequency == "MONTHLY") MONTHLY_INTERVAL_MILLIS else WEEKLY_INTERVAL_MILLIS
        return (nowMillis - settings.lastScheduledBackupMillis) >= interval
    }

    suspend fun executeScheduledBackup(
        context: Context,
        repository: ShortHaulRepository,
        settings: DriverSettingsEntity
    ): ScheduledBackupExecutionResult {
        val allProfiles = repository.getAllProfilesDirect()
        val targetProfiles = if (settings.isMultiProfileEnabled) {
            val enrolled = allProfiles.filter { it.isAutoBackupEnabled }
            if (enrolled.isNotEmpty()) enrolled else listOf(settings)
        } else {
            listOf(settings)
        }

        val dateStamp = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
        var firstSavedBakUri: Uri? = null
        var firstSavedPdfUri: Uri? = null
        var totalBakSaved = 0
        var totalPdfSaved = 0

        for (profile in targetProfiles) {
            val shifts = repository.getAllShiftsForBackup(profile.id)
            val dvirs = repository.getAllDvirsForBackup(profile.id)
            val fuelEntries = repository.getAllFuelEntries(profile.id)
            val payRecords = repository.getAllPayWeekRecords(profile.id)

            val nameTag = if (profile.driverName.isNotBlank()) {
                "_" + profile.driverName.trim().replace(Regex("[^a-zA-Z0-9_]"), "_").take(20)
            } else if (settings.isMultiProfileEnabled) {
                "_Profile${profile.id}"
            } else ""

            // 1. Generate & Save .bak file for this profile
            if (settings.scheduledBackupIncludeBak) {
                val bakFileName = "1337_Auto_Backup${nameTag}_$dateStamp.bak"
                var profileBakUri: Uri? = null

                if (settings.backupFolderUri.isNotBlank()) {
                    profileBakUri = BackupStorageHelper.saveFileToUserBackupFolder(
                        context = context,
                        folderUriString = settings.backupFolderUri,
                        fileName = bakFileName,
                        mimeType = "application/octet-stream"
                    ) { outStream ->
                        BackupRestoreManager.createBackup(
                            outputStream = outStream,
                            settings = profile,
                            shifts = shifts,
                            dvirs = dvirs,
                            context = context,
                            fuelEntries = fuelEntries,
                            payRecords = payRecords
                        )
                    }
                }

                // Fallback to app documents directory if custom folder not selected or failed
                if (profileBakUri == null) {
                    val backupsDir = File(context.getExternalFilesDir(null) ?: context.filesDir, "backups")
                    if (!backupsDir.exists()) backupsDir.mkdirs()
                    val fallbackFile = File(backupsDir, bakFileName)
                    withContext(Dispatchers.IO) {
                        FileOutputStream(fallbackFile).use { outStream ->
                            BackupRestoreManager.createBackup(
                                outputStream = outStream,
                                settings = profile,
                                shifts = shifts,
                                dvirs = dvirs,
                                context = context,
                                fuelEntries = fuelEntries,
                                payRecords = payRecords
                            )
                        }
                    }
                    profileBakUri = Uri.fromFile(fallbackFile)
                }

                totalBakSaved++
                if (firstSavedBakUri == null) firstSavedBakUri = profileBakUri
            }

            // 2. Generate & Save Master PDF report for this profile
            if (settings.scheduledBackupIncludePdf) {
                val pdfFileName = "1337_Auto_Master_Backup${nameTag}_$dateStamp.pdf"
                val tempPdfUri = CombinedFileGenerator.generatePdf(
                    context = context,
                    settings = profile,
                    shifts = shifts,
                    dvirs = dvirs,
                    fuelEntries = fuelEntries,
                    payRecords = payRecords,
                    options = CombinedExportOptions.forPreset(
                        preset = PdfExportPreset.MASTER_BACKUP,
                        isCanada = profile.isCanada(),
                        exportLanguage = settings.appLanguage
                    )
                )

                var profilePdfUri: Uri? = null
                if (settings.backupFolderUri.isNotBlank()) {
                    profilePdfUri = BackupStorageHelper.copyUriToUserBackupFolder(
                        context = context,
                        folderUriString = settings.backupFolderUri,
                        sourceUri = tempPdfUri,
                        destinationFileName = pdfFileName,
                        mimeType = "application/pdf"
                    )
                    if (profilePdfUri != null) {
                        // Clean up temporary cache file once copied to user's backup folder
                        val tempName = tempPdfUri.lastPathSegment
                        if (!tempName.isNullOrBlank()) {
                            File(File(context.cacheDir, "reports"), tempName).delete()
                        }
                    }
                }
                if (profilePdfUri == null) {
                    profilePdfUri = tempPdfUri
                }

                totalPdfSaved++
                if (firstSavedPdfUri == null) firstSavedPdfUri = profilePdfUri
            }
        }

        // 3. Auto-Purge check after scheduled backup
        var purgedCount = 0
        if (settings.autoPurge8MonthsEnabled) {
            val purgeResult = repository.purgeRecordsOlderThan8Months()
            purgedCount = purgeResult.totalPurged
        }

        // 4. Update settings with new timestamp
        val updatedSettings = settings.copy(
            lastScheduledBackupMillis = System.currentTimeMillis(),
            lastAutoPurgeMillis = if (settings.autoPurge8MonthsEnabled) System.currentTimeMillis() else settings.lastAutoPurgeMillis
        )
        repository.updateDriverSettings(updatedSettings)

        // 5. Post Android completion notification
        val strings = AppLocalization.getStrings(settings.appLanguage, context)
        val notificationUri = firstSavedPdfUri ?: firstSavedBakUri
        val notificationMime = if (firstSavedPdfUri != null) "application/pdf" else "application/octet-stream"
        val folderLabel = BackupStorageHelper.getFolderDisplayName(context, settings.backupFolderUri, settings.appLanguage)
        val fileTypesSummary = when {
            settings.scheduledBackupIncludeBak && settings.scheduledBackupIncludePdf -> strings.notifBackupBakAndPdfSummary
            settings.scheduledBackupIncludePdf -> strings.notifBackupPdfOnlySummary
            else -> strings.notifBackupBakOnlySummary
        }
        val profileCountStr = if (targetProfiles.size > 1) {
            String.format(Locale.US, strings.scheduledBackupDriverProfilesCountFormat, targetProfiles.size)
        } else ""
        val cleanedRecordsStr = if (purgedCount > 0) String.format(strings.notifBackupCleanedRecordsFormat, purgedCount) else ""
        val message = String.format(strings.notifBackupCompletedMessageFormat, fileTypesSummary, profileCountStr, folderLabel, cleanedRecordsStr)

        BackupStorageHelper.showBackupCompletedNotification(
            context = context,
            title = strings.notifBackupCompletedTitle,
            message = message,
            fileUri = notificationUri,
            mimeType = notificationMime,
            appLanguage = settings.appLanguage
        )

        return ScheduledBackupExecutionResult(
            bakSaved = totalBakSaved > 0,
            pdfSaved = totalPdfSaved > 0,
            bakUri = firstSavedBakUri,
            pdfUri = firstSavedPdfUri,
            recordsPurged = purgedCount,
            profileCount = targetProfiles.size
        )
    }
}
