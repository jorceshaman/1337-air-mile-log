package com.danielsapps.airmile1337.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.ViolationRed
import com.danielsapps.airmile1337.util.AppLocalization
import com.danielsapps.airmile1337.util.AppStrings
import com.danielsapps.airmile1337.util.CombinedExportOptions
import com.danielsapps.airmile1337.util.CombinedFileGenerator
import com.danielsapps.airmile1337.util.ExportManager
import com.danielsapps.airmile1337.util.PdfExportDateScope
import com.danielsapps.airmile1337.util.PdfExportPreset
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun resolvePresetLabel(preset: PdfExportPreset, strings: AppStrings): String = when (preset) {
    PdfExportPreset.AUDIT_COMPLIANCE -> strings.exportPresetAudit
    PdfExportPreset.MASTER_BACKUP -> strings.exportPresetMaster
    PdfExportPreset.HOS_TIMECARDS -> strings.exportPresetHos
    PdfExportPreset.FUEL_REPORT -> strings.exportPresetFuel
    PdfExportPreset.CUSTOM -> strings.exportPresetCustom
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnifiedPdfExportDialog(
    exportManager: ExportManager,
    driverSettings: DriverSettingsEntity,
    strings: AppStrings,
    initialOptions: CombinedExportOptions = CombinedExportOptions.forPreset(
        preset = PdfExportPreset.AUDIT_COMPLIANCE,
        isCanada = driverSettings.isCanada(),
        exportLanguage = AppLocalization.LANGUAGE_EN
    ),
    onSuccessMessage: (String) -> Unit,
    onErrorMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isCanada = driverSettings.isCanada()
    val terminalZone = remember(driverSettings) { driverSettings.resolveTerminalZoneId() }
    val today = remember(terminalZone) { LocalDate.now(terminalZone) }
    val currentYearMonth = remember(today) { YearMonth.from(today) }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US) }

    var options by remember(initialOptions) { mutableStateOf(initialOptions) }
    var selectedSpecificMonth by remember(initialOptions) { mutableStateOf(currentYearMonth) }
    var showMonthPickerDialog by remember { mutableStateOf(false) }
    var startDateStr by remember(initialOptions) {
        mutableStateOf(
            LocalDate.ofEpochDay(initialOptions.customStartEpochDay ?: today.minusDays(14).toEpochDay()).toString()
        )
    }
    var endDateStr by remember(initialOptions) {
        mutableStateOf(
            LocalDate.ofEpochDay(initialOptions.customEndEpochDay ?: today.toEpochDay()).toString()
        )
    }
    var dateParseError by remember { mutableStateOf<String?>(null) }
    var isGeneratingShare by remember { mutableStateOf(false) }
    var isSavingToFolder by remember { mutableStateOf(false) }

    fun resolveFinalOptions(): CombinedExportOptions? {
        if (!options.hasAnySectionSelected) return null
        if (options.dateScope == PdfExportDateScope.CUSTOM_RANGE) {
            return try {
                val startParsed = LocalDate.parse(startDateStr.trim())
                val endParsed = LocalDate.parse(endDateStr.trim())
                if (startParsed.isAfter(endParsed)) {
                    dateParseError = strings.complianceStartBeforeEndError
                    null
                } else {
                    dateParseError = null
                    options.copy(
                        customStartEpochDay = startParsed.toEpochDay(),
                        customEndEpochDay = endParsed.toEpochDay(),
                        customRangeTitle = null
                    )
                }
            } catch (_: Exception) {
                dateParseError = strings.complianceInvalidDateFormatError
                null
            }
        }
        dateParseError = null
        return options
    }

    AlertDialog(
        onDismissRequest = {
            if (!isGeneratingShare && !isSavingToFolder) onDismiss()
        },
        modifier = Modifier.testTag("unified_pdf_export_dialog"),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.exportDialogTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Text(
                    text = strings.exportDialogSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Presets
                Text(
                    text = strings.exportPresetLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                    color = AmberSafety500
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        PdfExportPreset.AUDIT_COMPLIANCE to strings.exportPresetAudit,
                        PdfExportPreset.MASTER_BACKUP to strings.exportPresetMaster,
                        PdfExportPreset.HOS_TIMECARDS to strings.exportPresetHos,
                        PdfExportPreset.FUEL_REPORT to strings.exportPresetFuel,
                        PdfExportPreset.CUSTOM to strings.exportPresetCustom
                    ).forEach { (preset, label) ->
                        val isSelected = options.preset == preset
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                options = if (preset == PdfExportPreset.CUSTOM) {
                                    options.copy(preset = PdfExportPreset.CUSTOM)
                                } else {
                                    CombinedExportOptions.forPreset(
                                        preset = preset,
                                        isCanada = isCanada,
                                        exportLanguage = options.exportLanguage
                                    )
                                }
                                dateParseError = null
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberSafety500,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("pdf_preset_${preset.name.lowercase()}")
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // 2. Section Checkboxes
                Text(
                    text = strings.exportSectionsLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                    color = AmberSafety500
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SectionCheckboxRow(
                        label = strings.exportSectionHos,
                        checked = options.includeHosTimecards,
                        testTag = "export_check_hos",
                        onToggle = { checked ->
                            options = options.copy(
                                preset = PdfExportPreset.CUSTOM,
                                includeHosTimecards = checked,
                                includeNotesAndBreaks = if (!checked) false else options.includeNotesAndBreaks
                            )
                        }
                    )
                    SectionCheckboxRow(
                        label = strings.exportSectionNotes,
                        checked = options.includeNotesAndBreaks && options.includeHosTimecards,
                        enabled = options.includeHosTimecards,
                        testTag = "export_check_notes",
                        onToggle = { checked ->
                            options = options.copy(
                                preset = PdfExportPreset.CUSTOM,
                                includeNotesAndBreaks = checked
                            )
                        }
                    )
                    SectionCheckboxRow(
                        label = strings.exportSectionDvir,
                        checked = options.includeDvirInspections,
                        testTag = "export_check_dvir",
                        onToggle = { checked ->
                            options = options.copy(
                                preset = PdfExportPreset.CUSTOM,
                                includeDvirInspections = checked
                            )
                        }
                    )
                    SectionCheckboxRow(
                        label = strings.exportSectionPay,
                        checked = options.includePaySummaries,
                        testTag = "export_check_pay",
                        onToggle = { checked ->
                            options = options.copy(
                                preset = PdfExportPreset.CUSTOM,
                                includePaySummaries = checked
                            )
                        }
                    )
                    SectionCheckboxRow(
                        label = strings.exportSectionFuel,
                        checked = options.includeFuelLogs,
                        testTag = "export_check_fuel",
                        onToggle = { checked ->
                            options = options.copy(
                                preset = PdfExportPreset.CUSTOM,
                                includeFuelLogs = checked
                            )
                        }
                    )
                }

                if (!options.hasAnySectionSelected) {
                    Text(
                        text = strings.exportMinSectionWarning,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = ViolationRed,
                        modifier = Modifier.testTag("export_min_section_warning")
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // 3. Date Scope
                Text(
                    text = strings.exportDateRangeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                    color = AmberSafety500
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val specificMonthLabel = if (options.dateScope == PdfExportDateScope.SPECIFIC_MONTH && !options.customRangeTitle.isNullOrBlank()) {
                        options.customRangeTitle!!
                    } else {
                        strings.rangeChooseMonth
                    }
                    listOf(
                        PdfExportDateScope.PAST_7_DAYS to strings.exportScopePast7Days,
                        PdfExportDateScope.PAST_14_DAYS to strings.exportScopePast14Days,
                        PdfExportDateScope.PAST_30_DAYS to strings.rangePast30Days,
                        PdfExportDateScope.CURRENT_MONTH to strings.exportScopeCurrentMonth,
                        PdfExportDateScope.PREVIOUS_MONTH to strings.exportScopePreviousMonth,
                        PdfExportDateScope.SPECIFIC_MONTH to specificMonthLabel,
                        PdfExportDateScope.LAST_6_MONTHS to strings.exportScopeLast6Months,
                        PdfExportDateScope.CUSTOM_RANGE to strings.exportScopeCustomRange,
                        PdfExportDateScope.ALL_RECORDS to strings.exportScopeAllRecords
                    ).forEach { (scope, label) ->
                        val isSelected = options.dateScope == scope
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (scope == PdfExportDateScope.SPECIFIC_MONTH) {
                                    showMonthPickerDialog = true
                                } else {
                                    options = options.copy(
                                        preset = PdfExportPreset.CUSTOM,
                                        dateScope = scope,
                                        customRangeTitle = null
                                    )
                                }
                                dateParseError = null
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
                            modifier = Modifier.testTag("pdf_scope_${scope.name.lowercase()}")
                        )
                    }
                }

                if (options.dateScope == PdfExportDateScope.CUSTOM_RANGE) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = startDateStr,
                            onValueChange = {
                                startDateStr = it
                                dateParseError = null
                            },
                            label = { Text(strings.startDateField) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unified_pdf_custom_start_date")
                        )
                        OutlinedTextField(
                            value = endDateStr,
                            onValueChange = {
                                endDateStr = it
                                dateParseError = null
                            },
                            label = { Text(strings.endDateField) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unified_pdf_custom_end_date")
                        )
                        dateParseError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = ViolationRed
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // 4. Report Language
                PdfLanguageSelector(
                    selectedLang = options.exportLanguage,
                    onLangSelected = { lang ->
                        options = options.copy(exportLanguage = lang)
                    },
                    label = strings.auditExportLanguageLabel
                )
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isGeneratingShare || isSavingToFolder) return@Button
                            val finalOptions = resolveFinalOptions() ?: return@Button
                            coroutineScope.launch {
                                try {
                                    isGeneratingShare = true
                                    val uri = exportManager.generateCombinedPdf(context, finalOptions)
                                    val exportStrings = AppLocalization.getStrings(finalOptions.exportLanguage, context)
                                    val scopeTitle = CombinedFileGenerator.resolveDateScopeTitle(
                                        scope = finalOptions.dateScope,
                                        strings = exportStrings,
                                        customRangeTitle = finalOptions.customRangeTitle,
                                        customStartEpochDay = finalOptions.customStartEpochDay,
                                        customEndEpochDay = finalOptions.customEndEpochDay
                                    )
                                    val exportPresetLabel = resolvePresetLabel(finalOptions.preset, exportStrings)
                                    val subject = String.format(
                                        exportStrings.exportPdfShareSubjectFormat,
                                        "$exportPresetLabel ($scopeTitle)"
                                    )
                                    CombinedFileGenerator.shareFile(
                                        context = context,
                                        uri = uri,
                                        mimeType = "application/pdf",
                                        subject = subject,
                                        chooserTitle = exportStrings.exportPdfShareChooserTitle
                                    )
                                    isGeneratingShare = false
                                    val uiPresetLabel = resolvePresetLabel(finalOptions.preset, strings)
                                    onSuccessMessage(String.format(strings.exportPdfPresetSuccessFormat, uiPresetLabel))
                                    onDismiss()
                                } catch (e: Exception) {
                                    isGeneratingShare = false
                                    onErrorMessage(String.format(strings.exportPdfErrorFormat, e.message ?: ""))
                                }
                            }
                        },
                        enabled = options.hasAnySectionSelected && !isGeneratingShare && !isSavingToFolder,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 46.dp)
                            .testTag("export_all_records_pdf_button")
                    ) {
                        if (isGeneratingShare) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.exportGeneratingPdf,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall
                            )
                        } else {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.sharePdfButton,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    if (driverSettings.backupFolderUri.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                if (isGeneratingShare || isSavingToFolder) return@OutlinedButton
                                val finalOptions = resolveFinalOptions() ?: return@OutlinedButton
                                coroutineScope.launch {
                                    try {
                                        isSavingToFolder = true
                                        exportManager.saveCombinedPdfToUserFolder(context, finalOptions)
                                        isSavingToFolder = false
                                        val uiPresetLabel = resolvePresetLabel(finalOptions.preset, strings)
                                        onSuccessMessage(
                                            String.format(
                                                strings.exportPdfPresetSavedFolderSuccessFormat,
                                                uiPresetLabel,
                                                driverSettings.backupFolderDisplayName
                                            )
                                        )
                                        onDismiss()
                                    } catch (e: Exception) {
                                        isSavingToFolder = false
                                        onErrorMessage(String.format(strings.exportPdfErrorFormat, e.message ?: ""))
                                    }
                                }
                            },
                            enabled = options.hasAnySectionSelected && !isGeneratingShare && !isSavingToFolder,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AmberSafety500),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("save_master_pdf_to_folder_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSavingToFolder) strings.backupSavingButton else strings.saveToBackupFolderButton,
                                color = AmberSafety500,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    enabled = !isGeneratingShare && !isSavingToFolder,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(strings.cancel)
                }
            }
        }
    )

    if (showMonthPickerDialog) {
        AlertDialog(
            onDismissRequest = { showMonthPickerDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(strings.selectMonth, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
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
                        val isSelected = selectedSpecificMonth == ym && options.dateScope == PdfExportDateScope.SPECIFIC_MONTH
                        val formattedMonth = ym.format(monthFormatter)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) AmberSafety500.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                                .clickable {
                                    selectedSpecificMonth = ym
                                    options = options.copy(
                                        preset = PdfExportPreset.CUSTOM,
                                        dateScope = PdfExportDateScope.SPECIFIC_MONTH,
                                        customStartEpochDay = ym.atDay(1).toEpochDay(),
                                        customEndEpochDay = ym.atEndOfMonth().toEpochDay(),
                                        customRangeTitle = formattedMonth
                                    )
                                    dateParseError = null
                                    showMonthPickerDialog = false
                                }
                                .padding(12.dp)
                                .testTag("pdf_month_option_${ym}")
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
                TextButton(onClick = { showMonthPickerDialog = false }) {
                    Text(strings.close, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun SectionCheckboxRow(
    label: String,
    checked: Boolean,
    testTag: String,
    enabled: Boolean = true,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled) { onToggle(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onToggle,
            colors = CheckboxDefaults.colors(checkedColor = AmberSafety500),
            modifier = Modifier.testTag(testTag)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.weight(1f)
        )
    }
}
