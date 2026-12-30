package com.danielsapps.airmile1337.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.ui.components.BackupImportTargetDialog
import com.danielsapps.airmile1337.ui.components.PdfLanguageSelector
import com.danielsapps.airmile1337.ui.components.UnifiedPdfExportDialog
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.theme.ViolationRed
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel
import com.danielsapps.airmile1337.util.AppLocalization
import com.danielsapps.airmile1337.util.BackupPreview
import com.danielsapps.airmile1337.util.BackupRestoreManager
import com.danielsapps.airmile1337.util.BackupStorageHelper
import com.danielsapps.airmile1337.util.CombinedExportOptions
import com.danielsapps.airmile1337.util.CombinedFileGenerator
import com.danielsapps.airmile1337.util.ExportManager
import com.danielsapps.airmile1337.util.ExportedFileInfo
import com.danielsapps.airmile1337.util.PdfExportDateScope
import com.danielsapps.airmile1337.util.PdfExportPreset
import com.danielsapps.airmile1337.util.RestoreOptions
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExportDataScreen(
    viewModel: ShortHaulViewModel,
    modifier: Modifier = Modifier,
    exportManager: ExportManager = viewModel.exportManager
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val currentSettings by viewModel.driverSettings.collectAsState()
    val allProfiles by viewModel.allDriverProfiles.collectAsState()
    val activeProfileId by viewModel.activeProfileId.collectAsState()
    val exportedFiles by exportManager.exportedFiles.collectAsState()
    val allFuelEntries by viewModel.allFuelEntries.collectAsState()

    val currentStrings = remember(currentSettings.appLanguage) {
        AppLocalization.getStrings(currentSettings.appLanguage, context)
    }

    var backupStatusMessage by remember { mutableStateOf<String?>(null) }
    var backupErrorMessage by remember { mutableStateOf<String?>(null) }
    var showUnifiedPdfDialog by rememberSaveable { mutableStateOf(false) }
    var csvExportLang by rememberSaveable { mutableStateOf(AppLocalization.LANGUAGE_EN) }
    var csvDateScope by rememberSaveable { mutableStateOf(PdfExportDateScope.ALL_RECORDS) }
    var csvCustomStartEpochDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var csvCustomEndEpochDay by rememberSaveable { mutableStateOf<Long?>(null) }
    var csvCustomRangeTitle by rememberSaveable { mutableStateOf<String?>(null) }
    val terminalZone = remember(currentSettings) { currentSettings.resolveTerminalZoneId() }
    val today = remember(terminalZone) { LocalDate.now(terminalZone) }
    val currentYearMonth = remember(today) { YearMonth.from(today) }
    val csvMonthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US) }
    var csvSelectedSpecificMonth by remember { mutableStateOf(currentYearMonth) }
    var showCsvMonthPickerDialog by remember { mutableStateOf(false) }
    var csvStartDateStr by remember { mutableStateOf(today.minusDays(14).toString()) }
    var csvEndDateStr by remember { mutableStateOf(today.toString()) }
    var csvDateParseError by remember { mutableStateOf<String?>(null) }
    var isExportingCsv by remember { mutableStateOf(false) }
    var isSavingCsvToFolder by remember { mutableStateOf(false) }

    var pendingRestorePreview by remember { mutableStateOf<BackupPreview?>(null) }
    var pendingRestoreSafetyBackup by remember { mutableStateOf(true) }
    var pendingRestoreMerge by remember { mutableStateOf(true) }
    var pendingRestoreSettings by remember { mutableStateOf(true) }
    var pendingImportCreateNew by remember { mutableStateOf(false) }
    var pendingImportNewName by remember { mutableStateOf("") }
    var selectedProfileIdsForBackup by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var backupPdfLang by rememberSaveable { mutableStateOf(AppLocalization.LANGUAGE_EN) }

    var isSavingBakToFolder by remember { mutableStateOf(false) }
    var isRunningScheduledNow by remember { mutableStateOf(false) }
    var showAutoPurgeConfirmDialog by remember { mutableStateOf(false) }
    var isExecutingPurgeBackup by remember { mutableStateOf(false) }

    var fileToDelete by remember { mutableStateOf<ExportedFileInfo?>(null) }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri: Uri? ->
        if (treeUri != null) {
            BackupStorageHelper.takePersistablePermission(context, treeUri)
            val displayName = BackupStorageHelper.getFolderDisplayName(context, treeUri.toString(), currentSettings.appLanguage)
            viewModel.updateBackupFolder(treeUri, displayName)
            backupStatusMessage = String.format(currentStrings.backupStatusStorageFolderSetFormat, displayName)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Handled */ }

    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                backupStatusMessage = null
                backupErrorMessage = null
                val result = exportManager.createBackupToUri(context, uri)
                result.onSuccess { count ->
                    backupStatusMessage = String.format(currentStrings.backupStatusCreatedSuccessFormat, count, "")
                }.onFailure { ex ->
                    backupErrorMessage = ex.message ?: currentStrings.backupErrorSaveFileFailed
                }
            }
        }
    }

    val preRestoreSafetyBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { safetyUri: Uri? ->
        val previewToRestore = pendingRestorePreview
        if (safetyUri != null && previewToRestore != null) {
            coroutineScope.launch {
                backupStatusMessage = null
                backupErrorMessage = null
                val safetyResult = exportManager.createBackupToUri(context, safetyUri)
                if (safetyResult.isSuccess) {
                    val restoreResult = exportManager.executeRestore(
                        context = context,
                        preview = previewToRestore,
                        options = RestoreOptions(
                            backupCurrentFirst = true,
                            mergeRecords = pendingRestoreMerge,
                            restoreSettings = pendingRestoreSettings
                        ),
                        createAsNewProfile = pendingImportCreateNew,
                        newProfileName = pendingImportNewName
                    )
                    pendingRestorePreview = null
                    restoreResult.onSuccess { count ->
                        backupStatusMessage = String.format(currentStrings.backupStatusSafetyBackupRestoredFormat, count)
                    }.onFailure { ex ->
                        backupErrorMessage = String.format(currentStrings.backupErrorSafetyBackupFailedFormat, ex.message ?: "")
                    }
                } else {
                    backupErrorMessage = currentStrings.backupErrorSafetySaveFailed
                }
            }
        } else if (safetyUri == null) {
            backupErrorMessage = currentStrings.backupErrorSafetyCancelled
        }
    }

    val restoreFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                backupStatusMessage = null
                backupErrorMessage = null
                val result = exportManager.inspectBackupFromUri(context, uri)
                result.onSuccess { preview ->
                    pendingRestorePreview = preview
                    pendingRestoreSafetyBackup = true
                    pendingRestoreMerge = true
                    pendingRestoreSettings = true
                }.onFailure { ex ->
                    backupErrorMessage = ex.message ?: currentStrings.backupErrorInspectFileFailed
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("export_data_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = currentStrings.exportTabTitle,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = currentStrings.exportTabSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (backupStatusMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(EmeraldOnDuty.copy(alpha = 0.15f))
                    .border(1.dp, EmeraldOnDuty, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldOnDuty, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = backupStatusMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = EmeraldOnDuty,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { backupStatusMessage = null }, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Default.Close, contentDescription = currentStrings.close, tint = EmeraldOnDuty, modifier = Modifier.size(16.dp))
                }
            }
        }

        if (backupErrorMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ViolationRed.copy(alpha = 0.15f))
                    .border(1.dp, ViolationRed, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Close, contentDescription = null, tint = ViolationRed, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = backupErrorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = ViolationRed,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { backupErrorMessage = null }, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Default.Close, contentDescription = currentStrings.close, tint = ViolationRed, modifier = Modifier.size(16.dp))
                }
            }
        }

        // =========================================================================
        // SECTION 1: CREATE REPORTS & BACKUPS
        // =========================================================================
        Text(
            text = currentStrings.exportSectionCreateTitle,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
            color = AmberSafety500,
            modifier = Modifier.testTag("export_section_create_header")
        )

        // 1A. Unified PDF Report Card (opens popup with presets, checkboxes, date scope, and language)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("export_all_records_pdf_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AmberSafety500.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStrings.exportUnifiedPdfCardTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = currentStrings.exportUnifiedPdfCardSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        backupStatusMessage = null
                        backupErrorMessage = null
                        showUnifiedPdfDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("open_unified_pdf_dialog_button")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStrings.exportCreatePdfButton,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // 1B. Fuel & Mileage Spreadsheet (.CSV) Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("export_fuel_csv_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TableChart,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStrings.exportFuelSpreadsheetTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = currentStrings.exportFuelSpreadsheetSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                PdfLanguageSelector(
                    selectedLang = csvExportLang,
                    onLangSelected = { csvExportLang = it },
                    label = currentStrings.auditExportLanguageLabel
                )

                Text(
                    text = currentStrings.exportDateRangeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                    color = AmberSafety500
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val csvMonthLabel = if (csvDateScope == PdfExportDateScope.SPECIFIC_MONTH && !csvCustomRangeTitle.isNullOrBlank()) {
                        csvCustomRangeTitle!!
                    } else {
                        currentStrings.rangeChooseMonth
                    }
                    listOf(
                        PdfExportDateScope.ALL_RECORDS to currentStrings.exportScopeAllRecords,
                        PdfExportDateScope.CURRENT_MONTH to currentStrings.exportScopeCurrentMonth,
                        PdfExportDateScope.PREVIOUS_MONTH to currentStrings.exportScopePreviousMonth,
                        PdfExportDateScope.PAST_30_DAYS to currentStrings.rangePast30Days,
                        PdfExportDateScope.LAST_6_MONTHS to currentStrings.exportScopeLast6Months,
                        PdfExportDateScope.SPECIFIC_MONTH to csvMonthLabel,
                        PdfExportDateScope.CUSTOM_RANGE to currentStrings.exportScopeCustomRange
                    ).forEach { (scope, label) ->
                        val isSelected = csvDateScope == scope
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (scope == PdfExportDateScope.SPECIFIC_MONTH) {
                                    showCsvMonthPickerDialog = true
                                } else {
                                    csvDateScope = scope
                                    csvCustomRangeTitle = null
                                }
                                csvDateParseError = null
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberSafety500,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("csv_scope_${scope.name.lowercase()}")
                        )
                    }
                }

                if (csvDateScope == PdfExportDateScope.CUSTOM_RANGE) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = csvStartDateStr,
                            onValueChange = {
                                csvStartDateStr = it
                                csvDateParseError = null
                            },
                            label = { Text(currentStrings.startDateField) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("csv_custom_start_date")
                        )
                        OutlinedTextField(
                            value = csvEndDateStr,
                            onValueChange = {
                                csvEndDateStr = it
                                csvDateParseError = null
                            },
                            label = { Text(currentStrings.endDateField) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("csv_custom_end_date")
                        )
                    }
                    csvDateParseError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = ViolationRed
                        )
                    }
                }

                fun resolveCsvDateBounds(): Triple<Long?, Long?, String?>? {
                    if (csvDateScope != PdfExportDateScope.CUSTOM_RANGE) {
                        return Triple(csvCustomStartEpochDay, csvCustomEndEpochDay, csvCustomRangeTitle)
                    }
                    return try {
                        val startParsed = LocalDate.parse(csvStartDateStr.trim())
                        val endParsed = LocalDate.parse(csvEndDateStr.trim())
                        if (startParsed.isAfter(endParsed)) {
                            csvDateParseError = currentStrings.complianceStartBeforeEndError
                            null
                        } else {
                            csvDateParseError = null
                            Triple(startParsed.toEpochDay(), endParsed.toEpochDay(), null)
                        }
                    } catch (_: Exception) {
                        csvDateParseError = currentStrings.complianceInvalidDateFormatError
                        null
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (allFuelEntries.isEmpty()) {
                                Toast.makeText(context, currentStrings.fuelNoEntriesToExport, Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (isExportingCsv || isSavingCsvToFolder) return@Button
                            val bounds = resolveCsvDateBounds() ?: return@Button
                            coroutineScope.launch {
                                try {
                                    isExportingCsv = true
                                    backupStatusMessage = null
                                    backupErrorMessage = null
                                    val uri = exportManager.generateFuelCsv(
                                        context = context,
                                        exportLanguage = csvExportLang,
                                        dateScope = csvDateScope,
                                        customStartEpochDay = bounds.first,
                                        customEndEpochDay = bounds.second,
                                        customRangeTitle = bounds.third
                                    )
                                    val exportStrings = AppLocalization.getStrings(csvExportLang, context)
                                    CombinedFileGenerator.shareFile(
                                        context = context,
                                        uri = uri,
                                        mimeType = "text/csv",
                                        subject = exportStrings.fuelShareSpreadsheetTitle,
                                        chooserTitle = exportStrings.fuelShareSpreadsheetTitle
                                    )
                                } catch (e: Exception) {
                                    backupErrorMessage = String.format(Locale.US, currentStrings.fuelExportError, e.message ?: "")
                                } finally {
                                    isExportingCsv = false
                                }
                            }
                        },
                        enabled = !isExportingCsv && !isSavingCsvToFolder,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("export_fuel_csv_button")
                    ) {
                        Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentStrings.fuelExportCsvButton,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    if (currentSettings.backupFolderUri.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                if (allFuelEntries.isEmpty()) {
                                    Toast.makeText(context, currentStrings.fuelNoEntriesToExport, Toast.LENGTH_SHORT).show()
                                    return@OutlinedButton
                                }
                                if (isExportingCsv || isSavingCsvToFolder) return@OutlinedButton
                                val bounds = resolveCsvDateBounds() ?: return@OutlinedButton
                                coroutineScope.launch {
                                    try {
                                        isSavingCsvToFolder = true
                                        backupStatusMessage = null
                                        backupErrorMessage = null
                                        val saved = exportManager.saveFuelCsvToUserFolder(
                                            context = context,
                                            exportLanguage = csvExportLang,
                                            dateScope = csvDateScope,
                                            customStartEpochDay = bounds.first,
                                            customEndEpochDay = bounds.second,
                                            customRangeTitle = bounds.third
                                        )
                                        if (saved != null) {
                                            backupStatusMessage = String.format(
                                                currentStrings.exportCsvSavedFolderSuccessFormat,
                                                currentSettings.backupFolderDisplayName
                                            )
                                        }
                                    } catch (e: Exception) {
                                        backupErrorMessage = String.format(Locale.US, currentStrings.fuelExportError, e.message ?: "")
                                    } finally {
                                        isSavingCsvToFolder = false
                                    }
                                }
                            },
                            enabled = !isExportingCsv && !isSavingCsvToFolder,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AmberSafety500),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("save_fuel_csv_to_folder_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSavingCsvToFolder) currentStrings.backupSavingButton else currentStrings.exportSaveCsvToFolderButton,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AmberSafety500
                            )
                        }
                    }
                }
            }
        }

        // 1C. Manual Database Backups (.bak) & Restore Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("backup_restore_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStrings.settingsBackupManualTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = currentStrings.settingsBackupManualSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (currentSettings.isMultiProfileEnabled) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentStrings.backupSelectProfilesTitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                                color = AmberSafety500
                            )
                            TextButton(
                                onClick = {
                                    selectedProfileIdsForBackup = if (selectedProfileIdsForBackup.size == allProfiles.size) {
                                        emptySet()
                                    } else {
                                        allProfiles.map { it.id }.toSet()
                                    }
                                }
                            ) {
                                Text(
                                    text = if (selectedProfileIdsForBackup.size == allProfiles.size) currentStrings.backupDeselectAllButton else currentStrings.backupSelectAllButton,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberSafety500
                                )
                            }
                        }

                        allProfiles.forEach { p ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedProfileIdsForBackup = if (selectedProfileIdsForBackup.contains(p.id)) {
                                            selectedProfileIdsForBackup - p.id
                                        } else {
                                            selectedProfileIdsForBackup + p.id
                                        }
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = selectedProfileIdsForBackup.contains(p.id) || (selectedProfileIdsForBackup.isEmpty() && p.id == activeProfileId),
                                    onCheckedChange = { isChecked ->
                                        val base = if (selectedProfileIdsForBackup.isEmpty()) setOf(activeProfileId) else selectedProfileIdsForBackup
                                        selectedProfileIdsForBackup = if (isChecked) base + p.id else base - p.id
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = AmberSafety500)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = p.driverName.ifBlank { String.format(currentStrings.activeDriverChipFormat, p.id) } + if (p.id == activeProfileId) currentStrings.backupProfileActiveSuffix else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        PdfLanguageSelector(
                            selectedLang = backupPdfLang,
                            onLangSelected = { backupPdfLang = it },
                            label = currentStrings.auditExportLanguageLabel
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (isSavingBakToFolder) return@Button
                            backupStatusMessage = null
                            backupErrorMessage = null
                            if (currentSettings.isMultiProfileEnabled) {
                                val targetIds = if (selectedProfileIdsForBackup.isEmpty()) listOf(activeProfileId) else selectedProfileIdsForBackup.toList()
                                if (currentSettings.backupFolderUri.isNotBlank()) {
                                    isSavingBakToFolder = true
                                    exportManager.backupSelectedProfiles(
                                        profileIds = targetIds,
                                        context = context,
                                        includePdf = true,
                                        exportLanguage = backupPdfLang
                                    ) { count, _ ->
                                        isSavingBakToFolder = false
                                        backupStatusMessage = String.format(currentStrings.backupStatusProfilesExportedFormat, count, currentSettings.backupFolderDisplayName)
                                    }
                                } else {
                                    backupLauncher.launch(BackupRestoreManager.generateProfileBackupFileName(currentSettings.driverName))
                                }
                            } else {
                                if (currentSettings.backupFolderUri.isNotBlank()) {
                                    coroutineScope.launch {
                                        isSavingBakToFolder = true
                                        val uri = exportManager.saveManualBackupArchiveToUserFolder(context)
                                        isSavingBakToFolder = false
                                        if (uri != null) {
                                            backupStatusMessage = String.format(currentStrings.backupStatusFolderSavedFormat, currentSettings.backupFolderDisplayName, "")
                                        } else {
                                            backupLauncher.launch(BackupRestoreManager.generateDefaultBackupFileName())
                                        }
                                    }
                                } else {
                                    backupLauncher.launch(BackupRestoreManager.generateDefaultBackupFileName())
                                }
                            }
                        },
                        enabled = !isSavingBakToFolder,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("create_backup_button"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isSavingBakToFolder) currentStrings.backupSavingButton else if (currentSettings.backupFolderUri.isNotBlank()) currentStrings.backupSaveBakToFolderButton else currentStrings.backupCreateBakButton,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            backupStatusMessage = null
                            backupErrorMessage = null
                            restoreFilePickerLauncher.launch(arrayOf("*/*", "application/octet-stream"))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("restore_backup_button"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, AmberSafety500)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = currentStrings.backupRestoreBakButton,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            color = AmberSafety500
                        )
                    }
                }
            }
        }

        // 1D. Separate Most Recent File Views by File Type
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exported_files_manager_card"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = currentStrings.exportedFilesTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentStrings.exportedFilesSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = { exportManager.refreshExportedFiles() },
                    modifier = Modifier.testTag("refresh_exported_files_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = currentStrings.refreshActionDesc,
                        tint = AmberSafety500
                    )
                }
            }

            if (exportedFiles.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = currentStrings.noExportedFilesFound,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(16.dp)
                            .testTag("exported_files_empty_text")
                    )
                }
            } else {
                val mostRecentByType = remember(exportedFiles) {
                    exportedFiles
                        .groupBy { fileInfo ->
                            val type = fileInfo.fileType.uppercase(Locale.US)
                            when {
                                type.contains("PDF") || fileInfo.name.endsWith(".pdf", ignoreCase = true) -> "PDF"
                                type.contains("CSV") || fileInfo.name.endsWith(".csv", ignoreCase = true) -> "CSV"
                                type.contains("BAK") || fileInfo.name.endsWith(".bak", ignoreCase = true) -> "BAK"
                                else -> "OTHER"
                            }
                        }
                        .mapValues { (_, list) -> list.maxByOrNull { it.lastModifiedMillis } ?: list.first() }
                }

                val categoryConfig = listOf(
                    Triple("PDF", currentStrings.exportedCategoryPdf, Icons.Default.PictureAsPdf),
                    Triple("CSV", currentStrings.exportedCategoryCsv, Icons.Default.TableChart),
                    Triple("BAK", currentStrings.exportedCategoryBak, Icons.Default.Save),
                    Triple("OTHER", currentStrings.exportedCategoryOther, Icons.Default.Folder)
                )

                categoryConfig.forEach { (catKey, catTitle, catIcon) ->
                    val mostRecentFile = mostRecentByType[catKey]
                    if (mostRecentFile != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recent_file_card_${catKey.lowercase(Locale.US)}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = catIcon,
                                        contentDescription = null,
                                        tint = AmberSafety500,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = catTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                ExportedFileCardItem(
                                    fileInfo = mostRecentFile,
                                    catKey = catKey,
                                    catIcon = catIcon,
                                    strings = currentStrings,
                                    onOpen = {
                                        try {
                                            val mime = when {
                                                mostRecentFile.name.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
                                                mostRecentFile.name.endsWith(".csv", ignoreCase = true) -> "text/csv"
                                                else -> "application/octet-stream"
                                            }
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(mostRecentFile.uri, mime)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            backupErrorMessage = String.format(currentStrings.backupErrorCannotOpenFileFormat, e.message ?: "")
                                        }
                                    },
                                    onShare = {
                                        try {
                                            val mime = when {
                                                mostRecentFile.name.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
                                                mostRecentFile.name.endsWith(".csv", ignoreCase = true) -> "text/csv"
                                                else -> "application/octet-stream"
                                            }
                                            CombinedFileGenerator.shareFile(
                                                context = context,
                                                uri = mostRecentFile.uri,
                                                mimeType = mime,
                                                subject = mostRecentFile.name,
                                                chooserTitle = currentStrings.fileShareButton
                                            )
                                        } catch (e: Exception) {
                                            backupErrorMessage = String.format(currentStrings.backupErrorCannotShareFileFormat, e.message ?: "")
                                        }
                                    },
                                    onDelete = { fileToDelete = mostRecentFile }
                                )
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // SECTION 2: BACKUP SETUP & AUTOMATION
        // =========================================================================
        Text(
            text = currentStrings.exportSectionSetupTitle,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
            color = AmberSafety500,
            modifier = Modifier
                .padding(top = 4.dp)
                .testTag("export_section_setup_header")
        )

        // 2A. Backup Storage Location & Automatic Scheduled Backups Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("backup_storage_folder_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Folder, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStrings.backupLocationTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = currentStrings.backupLocationSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (currentSettings.backupFolderDisplayName.isNotBlank()) {
                            "${currentStrings.backupFolderConfiguredPrefix}${currentSettings.backupFolderDisplayName}"
                        } else {
                            currentStrings.backupFolderNotConfigured
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = if (currentSettings.backupFolderDisplayName.isNotBlank()) AmberSafety500 else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { folderPickerLauncher.launch(null) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("choose_backup_folder_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (currentSettings.backupFolderDisplayName.isNotBlank()) currentStrings.changeBackupFolderButton else currentStrings.chooseBackupFolderButton,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Scheduled Backup Settings
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scheduled_backup_card"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currentStrings.scheduledBackupTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = currentStrings.scheduledBackupSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("OFF", currentStrings.scheduledFreqOff, !currentSettings.scheduledBackupEnabled),
                            Triple("WEEKLY", currentStrings.scheduledFreqWeekly, currentSettings.scheduledBackupEnabled && currentSettings.scheduledBackupFrequency == "WEEKLY"),
                            Triple("MONTHLY", currentStrings.scheduledFreqMonthly, currentSettings.scheduledBackupEnabled && currentSettings.scheduledBackupFrequency == "MONTHLY")
                        ).forEach { (freqKey, label, isSelected) ->
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    val enabled = freqKey != "OFF"
                                    viewModel.updateDriverSettings(
                                        currentSettings.copy(
                                            scheduledBackupEnabled = enabled,
                                            scheduledBackupFrequency = if (enabled) freqKey else currentSettings.scheduledBackupFrequency
                                        )
                                    )
                                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberSafety500,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    if (currentSettings.scheduledBackupEnabled) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = currentStrings.backupIncludeScheduledLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = currentSettings.scheduledBackupIncludeBak,
                                    onCheckedChange = {
                                        viewModel.updateDriverSettings(currentSettings.copy(scheduledBackupIncludeBak = it))
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = AmberSafety500)
                                )
                                Text(
                                    text = currentStrings.includeBakCheckbox,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = currentSettings.scheduledBackupIncludePdf,
                                    onCheckedChange = {
                                        viewModel.updateDriverSettings(currentSettings.copy(scheduledBackupIncludePdf = it))
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = AmberSafety500)
                                )
                                Text(
                                    text = currentStrings.includePdfCheckbox,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (currentSettings.isMultiProfileEnabled) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = currentStrings.backupProfilesAutoBackupLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                allProfiles.forEach { p ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.toggleProfileAutoBackup(p.id, !p.isAutoBackupEnabled)
                                            }
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = p.isAutoBackupEnabled,
                                            onCheckedChange = { isChecked ->
                                                viewModel.toggleProfileAutoBackup(p.id, isChecked)
                                            },
                                            colors = CheckboxDefaults.colors(checkedColor = AmberSafety500)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = p.driverName.ifBlank { String.format(currentStrings.activeDriverChipFormat, p.id) } + if (p.id == activeProfileId) currentStrings.backupProfileActiveSuffix else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val lastBackupStr = if (currentSettings.lastScheduledBackupMillis > 0L) {
                                SimpleDateFormat("MMM d, yyyy h:mm a", Locale.US).format(Date(currentSettings.lastScheduledBackupMillis))
                            } else {
                                currentStrings.neverBackedUp
                            }
                            Text(
                                text = "${currentStrings.lastScheduledBackupPrefix}$lastBackupStr",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedButton(
                                onClick = {
                                    if (!isRunningScheduledNow) {
                                        coroutineScope.launch {
                                            isRunningScheduledNow = true
                                            val result = exportManager.runScheduledBackupNow(context)
                                            isRunningScheduledNow = false
                                            val savedPart = if (result.bakSaved && result.pdfSaved) currentStrings.backupSavedBackupAndPdf else if (result.pdfSaved) currentStrings.backupSavedPdfReport else currentStrings.backupSavedBackup
                                            backupStatusMessage = String.format(currentStrings.backupStatusScheduledSuccessFormat, savedPart)
                                        }
                                    }
                                },
                                enabled = !isRunningScheduledNow,
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("run_scheduled_backup_now_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isRunningScheduledNow) currentStrings.backupRunningButton else currentStrings.backupRunNowButton,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2B. Auto-Purge Old Records (>8 Months)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = currentStrings.autoPurgeTitle,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = currentStrings.autoPurgeSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = currentSettings.autoPurge8MonthsEnabled,
                onCheckedChange = { checked ->
                    if (checked) {
                        showAutoPurgeConfirmDialog = true
                    } else {
                        viewModel.updateDriverSettings(currentSettings.copy(autoPurge8MonthsEnabled = false))
                        backupStatusMessage = currentStrings.autoPurgeDisabledToast
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = EmeraldOnDuty,
                    checkedBorderColor = EmeraldOnDuty,
                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.testTag("toggle_auto_purge_8_months")
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Unified PDF Export Options Popup Dialog
    if (showUnifiedPdfDialog) {
        UnifiedPdfExportDialog(
            exportManager = exportManager,
            driverSettings = currentSettings,
            strings = currentStrings,
            initialOptions = CombinedExportOptions.forPreset(
                preset = PdfExportPreset.AUDIT_COMPLIANCE,
                isCanada = currentSettings.isCanada(),
                exportLanguage = AppLocalization.LANGUAGE_EN
            ),
            onSuccessMessage = { msg -> backupStatusMessage = msg },
            onErrorMessage = { err -> backupErrorMessage = err },
            onDismiss = { showUnifiedPdfDialog = false }
        )
    }

    // CSV Specific Month Picker Dialog
    if (showCsvMonthPickerDialog) {
        AlertDialog(
            onDismissRequest = { showCsvMonthPickerDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(currentStrings.selectMonth, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (0..11).forEach { monthsAgo ->
                        val ym = currentYearMonth.minusMonths(monthsAgo.toLong())
                        val isSelected = csvSelectedSpecificMonth == ym && csvDateScope == PdfExportDateScope.SPECIFIC_MONTH
                        val formattedMonth = ym.format(csvMonthFormatter)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) AmberSafety500.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                                .clickable {
                                    csvSelectedSpecificMonth = ym
                                    csvDateScope = PdfExportDateScope.SPECIFIC_MONTH
                                    csvCustomStartEpochDay = ym.atDay(1).toEpochDay()
                                    csvCustomEndEpochDay = ym.atEndOfMonth().toEpochDay()
                                    csvCustomRangeTitle = formattedMonth
                                    csvDateParseError = null
                                    showCsvMonthPickerDialog = false
                                }
                                .padding(12.dp)
                                .testTag("csv_month_option_${ym}")
                        ) {
                            Text(
                                text = formattedMonth,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) AmberSafety500 else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCsvMonthPickerDialog = false }) {
                    Text(currentStrings.close, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // Dialog: Restore Configuration & Import Target Selection
    if (pendingRestorePreview != null) {
        val preview = pendingRestorePreview!!
        BackupImportTargetDialog(
            preview = preview,
            isMultiProfileEnabled = currentSettings.isMultiProfileEnabled,
            currentDriverName = currentSettings.driverName,
            strings = currentStrings,
            onConfirmImport = { createAsNew, newName, merge, restoreSettings ->
                pendingImportCreateNew = createAsNew
                pendingImportNewName = newName
                pendingRestoreMerge = merge
                pendingRestoreSettings = restoreSettings

                if (pendingRestoreSafetyBackup) {
                    preRestoreSafetyBackupLauncher.launch(BackupRestoreManager.generateSafetyBackupFileName())
                } else {
                    coroutineScope.launch {
                        val restoreResult = exportManager.executeRestore(
                            context = context,
                            preview = preview,
                            options = RestoreOptions(
                                backupCurrentFirst = false,
                                mergeRecords = merge,
                                restoreSettings = restoreSettings
                            ),
                            createAsNewProfile = createAsNew,
                            newProfileName = newName
                        )
                        pendingRestorePreview = null
                        restoreResult.onSuccess { count ->
                            backupStatusMessage = String.format(currentStrings.backupStatusRestoreCompletedFormat, count)
                        }.onFailure { ex ->
                            backupErrorMessage = String.format(currentStrings.backupErrorRestoreFailedFormat, ex.message ?: "")
                        }
                    }
                }
            },
            onDismiss = { pendingRestorePreview = null }
        )
    }

    // Auto-Purge 8 Months Confirmation & Safety Backup Dialog
    if (showAutoPurgeConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showAutoPurgeConfirmDialog = false },
            icon = {
                Icon(Icons.Default.Warning, contentDescription = null, tint = ViolationRed, modifier = Modifier.size(36.dp))
            },
            title = {
                Text(
                    text = currentStrings.autoPurgeDialogTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = currentStrings.autoPurgeDialogWarning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AmberSafety500.copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = currentStrings.autoPurgeBackupOffer,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = AmberSafety500,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            isExecutingPurgeBackup = true
                            if (currentSettings.backupFolderUri.isNotBlank()) {
                                exportManager.saveManualBackupArchiveToUserFolder(context)
                            }
                            viewModel.updateDriverSettings(currentSettings.copy(autoPurge8MonthsEnabled = true))
                            val purgeResult = viewModel.purgeRecordsOlderThan8Months()
                            isExecutingPurgeBackup = false
                            showAutoPurgeConfirmDialog = false
                            backupStatusMessage = "${currentStrings.autoPurgeSuccessToast} (${purgeResult.totalPurged})"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    enabled = !isExecutingPurgeBackup
                ) {
                    Text(currentStrings.autoPurgeBackupAndEnable, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showAutoPurgeConfirmDialog = false }) {
                        Text(currentStrings.hideCancelButton)
                    }
                    TextButton(
                        onClick = {
                            coroutineScope.launch {
                                viewModel.updateDriverSettings(currentSettings.copy(autoPurge8MonthsEnabled = true))
                                val purgeResult = viewModel.purgeRecordsOlderThan8Months()
                                showAutoPurgeConfirmDialog = false
                                backupStatusMessage = "${currentStrings.autoPurgeSuccessToast} (${purgeResult.totalPurged})"
                            }
                        }
                    ) {
                        Text(currentStrings.autoPurgeEnableOnly, color = ViolationRed)
                    }
                }
            }
        )
    }

    // Dialog: Confirm File Deletion from Exported Files Manager
    val fileTarget = fileToDelete
    if (fileTarget != null) {
        AlertDialog(
            onDismissRequest = { fileToDelete = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = ViolationRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(currentStrings.fileDeleteConfirmTitle, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = String.format(currentStrings.fileDeleteConfirmMessage, fileTarget.name),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        exportManager.deleteExportedFile(fileTarget)
                        fileToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ViolationRed),
                    modifier = Modifier.testTag("confirm_delete_file_button")
                ) {
                    Text(
                        text = if (fileTarget.isMissing) currentStrings.fileRemoveFromListButton else currentStrings.fileDeleteButton,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { fileToDelete = null }) {
                    Text(currentStrings.hideCancelButton)
                }
            }
        )
    }
}

@Composable
private fun ExportedFileCardItem(
    fileInfo: ExportedFileInfo,
    catKey: String,
    catIcon: androidx.compose.ui.graphics.vector.ImageVector,
    strings: com.danielsapps.airmile1337.util.AppStrings,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exported_file_item_${fileInfo.name}"),
        colors = CardDefaults.cardColors(
            containerColor = if (fileInfo.isMissing) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            1.dp,
            if (fileInfo.isMissing) ViolationRed.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = catIcon,
                        contentDescription = null,
                        tint = if (fileInfo.isMissing) MaterialTheme.colorScheme.outline else AmberSafety500,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = fileInfo.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (fileInfo.isMissing) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = when (catKey) {
                                    "BAK" -> AmberSafety500.copy(alpha = 0.2f)
                                    "PDF" -> EmeraldOnDuty.copy(alpha = 0.2f)
                                    "CSV" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                },
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = catKey,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 9.sp),
                                    color = when (catKey) {
                                        "BAK" -> AmberSafety500
                                        "PDF" -> EmeraldOnDuty
                                        "CSV" -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "${fileInfo.formattedSize} • ${fileInfo.formattedDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (fileInfo.isMissing) {
                    Surface(
                        color = ViolationRed.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, ViolationRed.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = strings.fileMissingLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ViolationRed,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!fileInfo.isMissing) {
                    TextButton(
                        onClick = onOpen,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("open_file_${fileInfo.name}")
                    ) {
                        Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(14.dp), tint = AmberSafety500)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.fileOpenButton, style = MaterialTheme.typography.labelSmall, color = AmberSafety500)
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    TextButton(
                        onClick = onShare,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("share_file_${fileInfo.name}")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp), tint = AmberSafety500)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.fileShareButton, style = MaterialTheme.typography.labelSmall, color = AmberSafety500)
                    }

                    Spacer(modifier = Modifier.width(4.dp))
                }

                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("delete_file_${fileInfo.name}")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp), tint = ViolationRed)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (fileInfo.isMissing) strings.fileRemoveFromListButton else strings.fileDeleteButton,
                        style = MaterialTheme.typography.labelSmall,
                        color = ViolationRed
                    )
                }
            }
        }
    }
}
