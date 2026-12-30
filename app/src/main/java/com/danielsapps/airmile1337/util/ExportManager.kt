package com.danielsapps.airmile1337.util

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.repository.ShortHaulRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExportedFileInfo(
    val name: String,
    val path: String,
    val uri: Uri,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val isMissing: Boolean,
    val fileType: String // "PDF", "BAK", "CSV", "OTHER"
) {
    val formattedSize: String
        get() = if (sizeBytes > 1024 * 1024) String.format(Locale.US, "%.1f MB", sizeBytes / (1024.0 * 1024.0))
        else String.format(Locale.US, "%.1f KB", (sizeBytes / 1024.0).coerceAtLeast(0.1))

    val formattedDate: String
        get() = SimpleDateFormat("MMM d, yyyy h:mm a", Locale.US).format(Date(lastModifiedMillis))
}

/**
 * Isolated manager for all file exports (PDF, CSV), database backups (.bak),
 * backup inspection/restore, scheduled backups, and recent exported file tracking.
 * Shares the ViewModel's [ShortHaulRepository] instance so active-profile scoping stays synchronized.
 */
class ExportManager(
    private val application: Application,
    private val repository: ShortHaulRepository,
    private val scope: CoroutineScope,
    private val getDriverSettings: () -> DriverSettingsEntity,
    private val onDriverSettingsUpdated: (DriverSettingsEntity) -> Unit
) {
    private val _exportedFiles = MutableStateFlow<List<ExportedFileInfo>>(emptyList())
    val exportedFiles: StateFlow<List<ExportedFileInfo>> = _exportedFiles.asStateFlow()

    // --- PDF & CSV Report Generation ---

    suspend fun generateCombinedPdf(
        context: Context,
        options: CombinedExportOptions
    ): Uri = withContext(Dispatchers.IO) {
        val shifts = repository.getAllShiftsForBackup()
        val dvirs = repository.getAllDvirsForBackup()
        val fuelEntries = repository.getAllFuelEntries()
        val payRecords = repository.getAllPayWeekRecords()
        val settings = getDriverSettings()
        val uri = CombinedFileGenerator.generatePdf(
            context = context,
            settings = settings,
            shifts = shifts,
            dvirs = dvirs,
            fuelEntries = fuelEntries,
            payRecords = payRecords,
            options = options
        )
        refreshExportedFiles()
        uri
    }

    suspend fun saveCombinedPdfToUserFolder(
        context: Context,
        options: CombinedExportOptions
    ): Uri = withContext(Dispatchers.IO) {
        val tempPdfUri = generateCombinedPdf(context, options)
        val settings = getDriverSettings()
        if (settings.backupFolderUri.isNotBlank()) {
            val exportStrings = AppLocalization.getStrings(options.exportLanguage, context)
            val scopeTitle = CombinedFileGenerator.resolveDateScopeTitle(
                scope = options.dateScope,
                strings = exportStrings,
                customRangeTitle = options.customRangeTitle,
                customStartEpochDay = options.customStartEpochDay,
                customEndEpochDay = options.customEndEpochDay
            )
            val fileName = tempPdfUri.lastPathSegment
                ?.takeIf { it.endsWith(".pdf", ignoreCase = true) }
                ?: CombinedFileGenerator.buildPdfFileName(
                    isCanada = settings.isCanada(),
                    preset = options.preset,
                    scopeTitle = scopeTitle
                )
            val savedUri = BackupStorageHelper.copyUriToUserBackupFolder(
                context = context,
                folderUriString = settings.backupFolderUri,
                sourceUri = tempPdfUri,
                destinationFileName = fileName,
                mimeType = "application/pdf"
            )
            if (savedUri != null) {
                refreshExportedFiles()
                return@withContext savedUri
            }
        }
        tempPdfUri
    }

    suspend fun generateFuelCsv(
        context: Context,
        exportLanguage: String = AppLocalization.LANGUAGE_EN,
        dateScope: PdfExportDateScope = PdfExportDateScope.ALL_RECORDS,
        customStartEpochDay: Long? = null,
        customEndEpochDay: Long? = null,
        customRangeTitle: String? = null
    ): Uri = withContext(Dispatchers.IO) {
        val fuelEntries = repository.getAllFuelEntries()
        val settings = getDriverSettings()
        val uri = CombinedFileGenerator.generateFuelCsv(
            context = context,
            entries = fuelEntries,
            settings = settings,
            exportLanguage = exportLanguage,
            dateScope = dateScope,
            customStartEpochDay = customStartEpochDay,
            customEndEpochDay = customEndEpochDay,
            customRangeTitle = customRangeTitle
        )
        refreshExportedFiles()
        uri
    }

    suspend fun saveFuelCsvToUserFolder(
        context: Context,
        exportLanguage: String = AppLocalization.LANGUAGE_EN,
        dateScope: PdfExportDateScope = PdfExportDateScope.ALL_RECORDS,
        customStartEpochDay: Long? = null,
        customEndEpochDay: Long? = null,
        customRangeTitle: String? = null
    ): Uri? = withContext(Dispatchers.IO) {
        val tempCsvUri = generateFuelCsv(
            context = context,
            exportLanguage = exportLanguage,
            dateScope = dateScope,
            customStartEpochDay = customStartEpochDay,
            customEndEpochDay = customEndEpochDay,
            customRangeTitle = customRangeTitle
        )
        val settings = getDriverSettings()
        if (settings.backupFolderUri.isNotBlank()) {
            val dateStamp = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
            val fileName = tempCsvUri.lastPathSegment
                ?.takeIf { it.endsWith(".csv", ignoreCase = true) }
                ?: "1337_Fuel_Log_$dateStamp.csv"
            val savedUri = BackupStorageHelper.copyUriToUserBackupFolder(
                context = context,
                folderUriString = settings.backupFolderUri,
                sourceUri = tempCsvUri,
                destinationFileName = fileName,
                mimeType = "text/csv"
            )
            if (savedUri != null) {
                refreshExportedFiles()
                return@withContext savedUri
            }
        }
        null
    }

    // --- Backup & Restore Operations ---

    suspend fun createBackupToUri(
        context: Context,
        uri: Uri,
        targetProfileId: Int = repository.activeProfileId
    ): Result<Int> = withContext(Dispatchers.IO) {
        val settings = repository.getDriverSettingsDirect(targetProfileId)
        val shifts = repository.getAllShiftsForBackup(targetProfileId)
        val dvirs = repository.getAllDvirsForBackup(targetProfileId)
        val fuelEntries = repository.getAllFuelEntries(targetProfileId)
        val payRecords = repository.getAllPayWeekRecords(targetProfileId)
        BackupRestoreManager.writeBackupToUri(
            context = context,
            uri = uri,
            settings = settings,
            shifts = shifts,
            dvirs = dvirs,
            fuelEntries = fuelEntries,
            payRecords = payRecords
        )
    }

    suspend fun inspectBackupFromUri(context: Context, uri: Uri): Result<BackupPreview> =
        withContext(Dispatchers.IO) {
            BackupRestoreManager.inspectBackupFromUri(context, uri)
        }

    suspend fun executeRestore(
        @Suppress("UNUSED_PARAMETER") context: Context? = null,
        preview: BackupPreview,
        options: RestoreOptions,
        targetProfileId: Int = repository.activeProfileId,
        createAsNewProfile: Boolean = false,
        newProfileName: String? = null
    ): Result<Int> {
        return try {
            val count = repository.restoreData(
                importedShifts = preview.shifts,
                importedDvirs = preview.dvirs,
                importedSettings = preview.settings,
                merge = options.mergeRecords,
                restoreSettings = options.restoreSettings,
                targetProfileId = targetProfileId,
                createAsNewProfile = createAsNewProfile,
                newProfileName = newProfileName,
                importedFuelEntries = preview.fuelEntries,
                importedPayRecords = preview.payRecords
            )
            if (options.restoreSettings && preview.settings != null) {
                onDriverSettingsUpdated(repository.getDriverSettingsDirect())
            }
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun backupSelectedProfiles(
        profileIds: List<Int>,
        context: Context,
        includePdf: Boolean = true,
        exportLanguage: String = AppLocalization.LANGUAGE_EN,
        onResult: (Int, String) -> Unit
    ) {
        scope.launch {
            val (backedUpCount, message) = withContext(Dispatchers.IO) {
                var count = 0
                val dateStamp = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
                val settings = getDriverSettings()

                for (pId in profileIds) {
                    val profile = repository.getDriverSettingsDirect(pId)
                    val shifts = repository.getAllShiftsForBackup(pId)
                    val dvirs = repository.getAllDvirsForBackup(pId)
                    val fuel = repository.getAllFuelEntries(pId)
                    val pay = repository.getAllPayWeekRecords(pId)

                    val nameTag = if (profile.driverName.isNotBlank()) {
                        "_" + profile.driverName.trim().replace(Regex("[^a-zA-Z0-9_]"), "_").take(20)
                    } else "_Profile$pId"

                    val bakFileName = "1337_Backup${nameTag}_$dateStamp.bak"
                    var bakUri: Uri? = null

                    if (settings.backupFolderUri.isNotBlank()) {
                        bakUri = BackupStorageHelper.saveFileToUserBackupFolder(
                            context = context,
                            folderUriString = settings.backupFolderUri,
                            fileName = bakFileName,
                            mimeType = "application/octet-stream"
                        ) { out ->
                            BackupRestoreManager.createBackup(
                                outputStream = out,
                                settings = profile,
                                shifts = shifts,
                                dvirs = dvirs,
                                context = context,
                                fuelEntries = fuel,
                                payRecords = pay
                            )
                        }
                    }

                    if (bakUri == null) {
                        val backupsDir = File(context.getExternalFilesDir(null) ?: context.filesDir, "backups")
                        if (!backupsDir.exists()) backupsDir.mkdirs()
                        val f = File(backupsDir, bakFileName)
                        FileOutputStream(f).use { out ->
                            BackupRestoreManager.createBackup(
                                outputStream = out,
                                settings = profile,
                                shifts = shifts,
                                dvirs = dvirs,
                                context = context,
                                fuelEntries = fuel,
                                payRecords = pay
                            )
                        }
                    }
                    count++

                    if (includePdf) {
                        val pdfFileName = "1337_Master_Backup${nameTag}_$dateStamp.pdf"
                        val tempPdf = CombinedFileGenerator.generatePdf(
                            context = context,
                            settings = profile,
                            shifts = shifts,
                            dvirs = dvirs,
                            fuelEntries = fuel,
                            payRecords = pay,
                            options = CombinedExportOptions.forPreset(
                                preset = PdfExportPreset.MASTER_BACKUP,
                                isCanada = profile.isCanada(),
                                exportLanguage = exportLanguage
                            )
                        )
                        if (settings.backupFolderUri.isNotBlank()) {
                            BackupStorageHelper.copyUriToUserBackupFolder(
                                context = context,
                                folderUriString = settings.backupFolderUri,
                                sourceUri = tempPdf,
                                destinationFileName = pdfFileName,
                                mimeType = "application/pdf"
                            )
                        }
                    }
                }
                val exportStrings = AppLocalization.getStrings(exportLanguage, context)
                count to String.format(exportStrings.backupStatusProfilesExportedFormat, count)
            }
            refreshExportedFiles()
            onResult(backedUpCount, message)
        }
    }

    suspend fun saveManualBackupArchiveToUserFolder(context: Context): Uri? = withContext(Dispatchers.IO) {
        val settings = repository.getDriverSettingsDirect()
        val shifts = repository.getAllShiftsForBackup()
        val dvirs = repository.getAllDvirsForBackup()
        val fuelEntries = repository.getAllFuelEntries()
        val payRecords = repository.getAllPayWeekRecords()
        val fileName = BackupRestoreManager.generateDefaultBackupFileName()

        if (settings.backupFolderUri.isNotBlank()) {
            val savedUri = BackupStorageHelper.saveFileToUserBackupFolder(
                context = context,
                folderUriString = settings.backupFolderUri,
                fileName = fileName,
                mimeType = "application/octet-stream"
            ) { outStream ->
                BackupRestoreManager.createBackup(
                    outputStream = outStream,
                    settings = settings,
                    shifts = shifts,
                    dvirs = dvirs,
                    context = context,
                    fuelEntries = fuelEntries,
                    payRecords = payRecords
                )
            }
            if (savedUri != null) {
                refreshExportedFiles()
                return@withContext savedUri
            }
        }
        null
    }

    suspend fun writeAutoSaveRollingBackup(settings: DriverSettingsEntity) {
        if (!settings.isAutoBackupEnabled) return
        withContext(Dispatchers.IO) {
            try {
                val shifts = repository.getAllShiftsForBackup(settings.id)
                val dvirs = repository.getAllDvirsForBackup(settings.id)
                val fuelEntries = repository.getAllFuelEntries(settings.id)
                val payRecords = repository.getAllPayWeekRecords(settings.id)
                val backupsDir = File(application.getExternalFilesDir(null) ?: application.filesDir, "backups")
                if (!backupsDir.exists()) backupsDir.mkdirs()
                val autoFile = File(backupsDir, "1337_AutoSave_Latest_Profile${settings.id}.bak")
                FileOutputStream(autoFile).use { outStream ->
                    BackupRestoreManager.createBackup(
                        outputStream = outStream,
                        settings = settings,
                        shifts = shifts,
                        dvirs = dvirs,
                        context = application,
                        fuelEntries = fuelEntries,
                        payRecords = payRecords
                    )
                }
                refreshExportedFiles()
            } catch (_: Exception) {
                // Ignore IO errors in headless unit test environments
            }
        }
    }

    suspend fun createPreMergeSafetyBackup(
        context: Context,
        sourceId: Int,
        destinationId: Int,
        sourceProfile: DriverSettingsEntity
    ) {
        withContext(Dispatchers.IO) {
            try {
                val backupsDir = File(context.getExternalFilesDir(null) ?: context.filesDir, "backups")
                if (!backupsDir.exists()) backupsDir.mkdirs()
                val creationStamp = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
                val safetyFile = File(backupsDir, "1337_PreMerge_Backup_${sourceId}_into_${destinationId}_${creationStamp}.bak")
                val sourceShifts = repository.getAllShiftsForBackup(sourceId)
                val sourceDvirs = repository.getAllDvirsForBackup(sourceId)
                val sourceFuel = repository.getAllFuelEntries(sourceId)
                val sourcePay = repository.getAllPayWeekRecords(sourceId)
                FileOutputStream(safetyFile).use { out ->
                    BackupRestoreManager.createBackup(
                        outputStream = out,
                        settings = sourceProfile,
                        shifts = sourceShifts,
                        dvirs = sourceDvirs,
                        context = context,
                        fuelEntries = sourceFuel,
                        payRecords = sourcePay
                    )
                }
                refreshExportedFiles()
            } catch (_: Exception) {
            }
        }
    }

    suspend fun runScheduledBackupNow(context: Context): ScheduledBackupExecutionResult =
        withContext(Dispatchers.IO) {
            val result = ScheduledBackupManager.executeScheduledBackup(context, repository, getDriverSettings())
            refreshExportedFiles()
            result
        }

    suspend fun runStartupScheduledBackupIfDue(settings: DriverSettingsEntity, nowMillis: Long = System.currentTimeMillis()) {
        if (ScheduledBackupManager.shouldRunScheduledBackup(settings, nowMillis)) {
            ScheduledBackupManager.executeScheduledBackup(application, repository, settings)
        }
        refreshExportedFiles()
    }

    // --- Exported Files Manager ---

    fun refreshExportedFiles() {
        scope.launch {
            val files = withContext(Dispatchers.IO) {
                val list = mutableListOf<ExportedFileInfo>()
                val directories = listOf(
                    File(application.cacheDir, "exports"),
                    File(application.cacheDir, "reports"),
                    File(application.getExternalFilesDir(null) ?: application.filesDir, "backups")
                )

                for (dir in directories) {
                    if (!dir.exists() || !dir.isDirectory) continue
                    dir.listFiles()?.forEach { file ->
                        if (file.isFile) {
                            val exists = file.exists() && file.length() > 0
                            val uri = try {
                                FileProvider.getUriForFile(
                                    application,
                                    "${application.packageName}.fileprovider",
                                    file
                                )
                            } catch (_: Exception) {
                                Uri.fromFile(file)
                            }
                            val ext = file.extension.uppercase(Locale.US)
                            val fileType = when {
                                ext.contains("PDF") -> "PDF"
                                ext.contains("BAK") -> "BAK"
                                ext.contains("CSV") -> "CSV"
                                else -> "OTHER"
                            }
                            list.add(
                                ExportedFileInfo(
                                    name = file.name,
                                    path = file.absolutePath,
                                    uri = uri,
                                    sizeBytes = file.length(),
                                    lastModifiedMillis = file.lastModified(),
                                    isMissing = !exists,
                                    fileType = fileType
                                )
                            )
                        }
                    }
                }

                list.distinctBy { it.path }.sortedByDescending { it.lastModifiedMillis }
            }
            _exportedFiles.value = files
        }
    }

    fun deleteExportedFile(file: ExportedFileInfo) {
        scope.launch {
            withContext(Dispatchers.IO) {
                try {
                    val f = File(file.path)
                    if (f.exists()) {
                        f.delete()
                    }
                } catch (_: Exception) {
                }
            }
            refreshExportedFiles()
        }
    }
}
