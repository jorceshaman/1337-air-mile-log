package com.danielsapps.airmile1337.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import com.danielsapps.airmile1337.ui.components.ProfilePinDialog
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel
import com.danielsapps.airmile1337.util.AppLocalization
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DotInspectionScreen(
    viewModel: ShortHaulViewModel,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current

    val activeShift by viewModel.activeShift.collectAsState()
    val allShifts by viewModel.allShifts.collectAsState()
    val driverSettings by viewModel.driverSettings.collectAsState()
    val preceding7Days by viewModel.preceding7Days.collectAsState()
    val allDvirs by viewModel.allDvirs.collectAsState()

    val terminalZone = remember(driverSettings) { driverSettings.resolveTerminalZoneId() }
    val todayEpochDay = remember(terminalZone) { java.time.LocalDate.now(terminalZone).toEpochDay() }

    // Fallback-aware resolution for Carrier, USDOT/NSC, Driver, and Terminal so inspection view is never blank
    val carrierProfiles = remember(driverSettings) { viewModel.getCarrierProfilesList(driverSettings) }
    val activeCarrierProfile = remember(carrierProfiles, driverSettings.activeCarrierIndex) {
        carrierProfiles.getOrNull(driverSettings.activeCarrierIndex) ?: carrierProfiles.firstOrNull()
    }
    val todayCompletedShifts = remember(allShifts, todayEpochDay) {
        allShifts.filter {
            it.dateEpochDay == todayEpochDay &&
                it.status == ShortHaulShiftEntity.STATUS_OFF_DUTY &&
                it.totalOnDutyMinutes > 0
        }.sortedByDescending { it.signInTimeMillis }
    }
    val displayShift = activeShift ?: todayCompletedShifts.firstOrNull()
    val mostRecentShift = remember(allShifts) {
        allShifts.firstOrNull { it.totalOnDutyMinutes > 0 || it.carrierName.isNotBlank() || it.baseOfOperations.isNotBlank() }
    }

    // Dedicated in-view inspection language defaulting to English (en), independent of appLanguage
    var inspectionLang by remember { mutableStateOf(AppLocalization.LANGUAGE_EN) }
    val strings = remember(inspectionLang) {
        AppLocalization.getStrings(inspectionLang)
    }
    val driverStrings = remember(driverSettings.appLanguage) {
        AppLocalization.getStrings(driverSettings.appLanguage)
    }

    val resolvedCarrierName = remember(displayShift, driverSettings, activeCarrierProfile, mostRecentShift, strings) {
        listOfNotNull(
            displayShift?.carrierName,
            driverSettings.carrierName,
            activeCarrierProfile?.carrierName,
            mostRecentShift?.carrierName
        ).firstOrNull { it.isNotBlank() } ?: strings.pdfNotSpecified
    }
    val resolvedUsdotNumber = remember(displayShift, driverSettings, activeCarrierProfile, mostRecentShift, strings) {
        listOfNotNull(
            displayShift?.usdotNumber,
            driverSettings.usdotNumber,
            activeCarrierProfile?.usdotNumber,
            mostRecentShift?.usdotNumber
        ).firstOrNull { it.isNotBlank() } ?: strings.pdfNotSpecified
    }
    val resolvedDriverName = remember(driverSettings, strings) {
        driverSettings.driverName.ifBlank { strings.pdfNotSpecified }
    }
    val resolvedTerminalLocation = remember(displayShift, driverSettings, activeCarrierProfile, mostRecentShift, strings) {
        listOfNotNull(
            displayShift?.baseOfOperations,
            driverSettings.defaultBaseOfOperations,
            activeCarrierProfile?.baseOfOperations,
            mostRecentShift?.baseOfOperations
        ).firstOrNull { it.isNotBlank() } ?: strings.pdfNotSpecified
    }

    val recentInspectionDvirs = remember(allDvirs, displayShift, driverSettings.countryMode, todayEpochDay, terminalZone) {
        val daysLookback = if (driverSettings.isCanada()) 14L else 7L
        val cutoffMillis = java.time.LocalDate.ofEpochDay(todayEpochDay - daysLookback)
            .atStartOfDay(terminalZone)
            .toInstant()
            .toEpochMilli()
        allDvirs.filter { dvir ->
            (displayShift != null && dvir.shiftId == displayShift.id) || dvir.timestampMillis >= cutoffMillis
        }
    }

    var showExitConfirmDialog by remember { mutableStateOf(false) }
    var showExitPinDialog by remember { mutableStateOf(false) }

    val requestExitInspection = {
        if (onNavigateBack != null) {
            if (driverSettings.isPinRequiredForInspectionExit()) {
                showExitPinDialog = true
            } else {
                showExitConfirmDialog = true
            }
        }
    }

    // Intercept system back button in Officer Lock Mode so an inspecting officer cannot accidentally exit to personal tabs
    BackHandler(enabled = onNavigateBack != null) {
        requestExitInspection()
    }

    if (showExitPinDialog && onNavigateBack != null) {
        ProfilePinDialog(
            title = driverStrings.unlockDriverModeTitle,
            subtitle = driverStrings.unlockDriverModePinSubtitle,
            expectedPin = driverSettings.pinCode,
            strings = driverStrings,
            onDismiss = { showExitPinDialog = false },
            onPinConfirmed = {
                showExitPinDialog = false
                onNavigateBack()
            }
        )
    }

    if (showExitConfirmDialog && onNavigateBack != null) {
        AlertDialog(
            onDismissRequest = { showExitConfirmDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = driverStrings.exitInspectionConfirmTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            },
            text = {
                Text(
                    text = driverStrings.exitInspectionConfirmPrompt,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirmDialog = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    modifier = Modifier.testTag("confirm_exit_inspection_button")
                ) {
                    Text(
                        text = driverStrings.unlockDriverViewButton,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExitConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_exit_inspection_button")
                ) {
                    Text(driverStrings.stayInInspectionModeButton)
                }
            }
        )
    }

    val timeFormatter = remember(terminalZone) { DateTimeFormatter.ofPattern("h:mm a", Locale.US).withZone(terminalZone) }
    val dateFormatter = remember(terminalZone) { DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US).withZone(terminalZone) }
    val shiftDateFormatter = remember(terminalZone) { DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US).withZone(terminalZone) }
    val dvirReportDateFormatter = remember(terminalZone) { DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US).withZone(terminalZone) }
    val dvirCardDateFormatter = remember(terminalZone) { DateTimeFormatter.ofPattern("EEE, MMM d • h:mm a", Locale.US).withZone(terminalZone) }
    val precedingCardDateFormatter = remember(terminalZone) { DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US).withZone(terminalZone) }
    val inspectionDate = remember(dateFormatter) { dateFormatter.format(Instant.now()) }

    // Formatted text report built lazily when copied or shared so 1Hz timer ticks don't rebuild the screen
    fun buildOfficialReportText(elapsedMillis: Long): String = buildString {
        appendLine("==================================================")
        if (driverSettings.isCanada()) {
            appendLine(strings.nscRoadsideModeTitle)
            appendLine(strings.nscExemptionTimeRecord)
        } else {
            appendLine(strings.dotRoadsideModeTitle)
            appendLine(strings.dotExemptionTimeRecord)
        }
        appendLine("==================================================")
        appendLine(String.format(strings.dotReportCarrierHeaderFormat, resolvedCarrierName))
        appendLine("${driverSettings.getCarrierNumberLabel(strings)}: $resolvedUsdotNumber")
        appendLine(String.format(strings.dotReportDriverHeaderFormat, resolvedDriverName))
        appendLine(String.format(strings.dotReportDateHeaderFormat, inspectionDate, terminalZone.id))
        appendLine("${strings.primaryTerminalLocation}: $resolvedTerminalLocation")
        appendLine("--------------------------------------------------")
        appendLine("${strings.currentShiftDutyStatus}:")
        if (displayShift != null) {
            val isShiftActive = activeShift != null && displayShift.id == activeShift!!.id
            val startStr = timeFormatter.format(Instant.ofEpochMilli(displayShift.signInTimeMillis))
            val endStr = if (displayShift.signOutTimeMillis != null) {
                timeFormatter.format(Instant.ofEpochMilli(displayShift.signOutTimeMillis))
            } else {
                strings.statusOnDuty
            }
            val totalMins = if (isShiftActive) {
                (elapsedMillis / (1000 * 60)).toInt()
            } else {
                todayCompletedShifts.sumOf { it.totalOnDutyMinutes }.takeIf { it > 0 } ?: displayShift.totalOnDutyMinutes
            }
            val elapsedHrs = totalMins / 60
            val elapsedMins = totalMins % 60
            appendLine("${strings.actionSignIn}: $startStr")
            appendLine("${strings.actionSignOut}: $endStr")
            appendLine("${strings.totalDutyHours}: ${elapsedHrs}h ${elapsedMins}m")
            appendLine("${strings.primaryTerminalLocation}: ${displayShift.baseOfOperations.ifBlank { resolvedTerminalLocation }}")
            appendLine("${strings.truckTrailerLabel}: ${displayShift.truckNumber.ifBlank { driverSettings.defaultTruckNumber.ifBlank { "N/A" } }} / ${displayShift.getAllTrailersList().joinToString(", ").ifBlank { "N/A" }}")
            appendLine("${strings.startOdometerLabel}: ${displayShift.startOdometer} ${driverSettings.getDistanceUnit()}")
            appendLine("${driverSettings.getExemptionRadiusLabel(strings)}: ${strings.complianceGood}")
        } else {
            appendLine("${strings.statusOffDuty} ${strings.dotReportNoOnDutyShiftToday}")
        }
        appendLine("--------------------------------------------------")
        val daysLabel = String.format(Locale.US, strings.precedingDaysTitle, if (driverSettings.isCanada()) 14 else 7)
        appendLine("$daysLabel:")
        if (preceding7Days.shifts.isEmpty()) {
            appendLine(strings.noPrecedingRecords)
        } else {
            preceding7Days.shifts.forEach { shift ->
                val sDate = shiftDateFormatter.format(Instant.ofEpochMilli(shift.signInTimeMillis))
                val sStart = timeFormatter.format(Instant.ofEpochMilli(shift.signInTimeMillis))
                val sEnd = if (shift.signOutTimeMillis != null) timeFormatter.format(Instant.ofEpochMilli(shift.signOutTimeMillis)) else "—"
                val hours = shift.totalOnDutyMinutes / 60
                val mins = shift.totalOnDutyMinutes % 60
                val dutyStr = if (shift.totalOnDutyMinutes == 0) strings.statusOffDuty else "${hours}h ${mins}m"
                appendLine(String.format(strings.dotReportPrecedingShiftLineFormat, sDate, sStart, sEnd, dutyStr, shift.baseOfOperations))
            }
        }
        appendLine(String.format(strings.dotReportPrecedingTotalFormat, preceding7Days.totalHoursFormatted))
        appendLine(String.format(strings.dotReportPrecedingCycleFormat, driverSettings.getCycleLabel(strings), preceding7Days.cycleUsedFormatted, preceding7Days.remainingCycleFormatted))
        appendLine("--------------------------------------------------")
        appendLine("${driverSettings.getDvirStandardLabel(strings)}:")
        if (recentInspectionDvirs.isEmpty()) {
            appendLine(strings.dotReportNoDvirsLogged)
        } else {
            recentInspectionDvirs.forEach { dvir ->
                val dDate = dvirReportDateFormatter.format(Instant.ofEpochMilli(dvir.timestampMillis))
                val cond = when {
                    dvir.isSatisfactory -> strings.dotReportConditionSatisfactory
                    dvir.isDefectResolved -> String.format(strings.dotReportConditionResolvedFormat, dvir.repairStatus, dvir.repairCertifiedBy)
                    else -> String.format(strings.dotReportConditionDefectsNotedFormat, dvir.failedItems.ifBlank { dvir.defectsSummary })
                }
                appendLine("$dDate | ${dvir.normalizedType} | ${String.format(strings.dotReportTruckTrailerFormat, dvir.truckNumber, dvir.trailerNumber.ifBlank { "N/A" })} | $cond")
            }
        }
        appendLine("==================================================")
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Officer Lock Mode Top Bar & Driver Exit Control
        if (onNavigateBack != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { requestExitInspection() }
                            .padding(end = 8.dp)
                            .testTag("exit_inspection_mode_button")
                    ) {
                        IconButton(onClick = { requestExitInspection() }) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.backToSettings, tint = AmberSafety500)
                        }
                        Text(
                            text = strings.backToSettings,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = AmberSafety500
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldOnDuty.copy(alpha = 0.15f))
                            .border(1.dp, EmeraldOnDuty.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("officer_lock_active_badge")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = EmeraldOnDuty,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.officerLockActiveBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = EmeraldOnDuty
                        )
                    }
                }
            }
        }

        // Roadside Inspection Badge Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("dot_inspection_header"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AmberSafety500.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = AmberSafety500,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (driverSettings.isCanada()) strings.nscRoadsideModeTitle else strings.dotRoadsideModeTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (driverSettings.isCanada()) strings.nscExemptionTimeRecord else strings.dotExemptionTimeRecord,
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberSafety500
                        )
                    }
                }
            }
        }

        // Dedicated Language Selection for Officer
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dot_inspection_language_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = AmberSafety500,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.inspectionLanguageLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.inspectionLanguageNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    com.danielsapps.airmile1337.ui.components.PdfLanguageSelector(
                        selectedLang = inspectionLang,
                        onLangSelected = { inspectionLang = it }
                    )
                }
            }
        }

        // Carrier & Driver Official Identification Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.officialIdTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(strings.carrierNameHeader, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Text(resolvedCarrierName, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("${driverSettings.getCarrierNumberLabel(strings)}:", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Text(resolvedUsdotNumber, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(strings.driverNamePrompt, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Text(resolvedDriverName, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.surfaceVariant)

                    Column {
                        Text(
                            text = if (driverSettings.isCanada()) strings.dotDesignatedHomeTerminalLabel else strings.dotPrimaryTerminalLabel,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = resolvedTerminalLocation,
                            fontWeight = FontWeight.SemiBold,
                            color = AmberSafety500,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = String.format(strings.dotHomeTerminalTzFormat, terminalZone.id),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Today's Shift Timecard Card
        item {
            val isShiftActive = activeShift != null
            val hasTodayShift = displayShift != null
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(
                        when {
                            isShiftActive -> EmeraldOnDuty
                            hasTodayShift -> AmberSafety500
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.dotTodaysTimecardTitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        isShiftActive -> EmeraldOnDuty.copy(alpha = 0.2f)
                                        hasTodayShift -> AmberSafety500.copy(alpha = 0.2f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = when {
                                    isShiftActive -> strings.dotStatusOnDutyActive
                                    hasTodayShift -> strings.dotStatusReleasedToday
                                    else -> strings.statusOffDuty
                                },
                                color = when {
                                    isShiftActive -> EmeraldOnDuty
                                    hasTodayShift -> AmberSafety500
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    if (displayShift != null) {
                        val startStr = timeFormatter.format(Instant.ofEpochMilli(displayShift.signInTimeMillis))
                        val endStr = if (displayShift.signOutTimeMillis != null) {
                            timeFormatter.format(Instant.ofEpochMilli(displayShift.signOutTimeMillis))
                        } else {
                            strings.dotPendingReleaseActive
                        }
                        val fallbackTotalMins = todayCompletedShifts.sumOf { it.totalOnDutyMinutes }.takeIf { it > 0 }
                            ?: displayShift.totalOnDutyMinutes
                        val truckDisplay = displayShift.truckNumber.ifBlank { driverSettings.defaultTruckNumber.ifBlank { "N/A" } }
                        val trailersDisplay = displayShift.getAllTrailersList().joinToString(", ").ifBlank {
                            driverSettings.defaultTrailerNumber.ifBlank { "N/A" }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(strings.reportingTimePrompt, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            Text(startStr, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(strings.releaseTimePrompt, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            Text(endStr, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
                        }

                        ActiveShiftElapsedTimecardRow(
                            viewModel = viewModel,
                            isShiftActive = isShiftActive,
                            fallbackMinutes = fallbackTotalMins,
                            label = strings.totalOnDutyTimePrompt
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = when {
                                    displayShift.is16hExemptionUsed() -> strings.dotShiftComplianceStatusLabel
                                    driverSettings.isCanada() -> strings.dotCanadaLimitLabel
                                    else -> strings.dotUsLimitLabel
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(if (displayShift.is16hExemptionUsed()) strings.shiftDetailsStatusCompliant16h else strings.compliantBadge, fontWeight = FontWeight.Bold, color = EmeraldOnDuty, style = MaterialTheme.typography.bodyMedium)
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text("${strings.truckTrailerLabel}:", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            Text("$truckDisplay / $trailersDisplay", fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
                        }

                        if (displayShift.startOdometer > 0) {
                            val odoStr = if (displayShift.endOdometer > displayShift.startOdometer) {
                                "${displayShift.startOdometer} → ${displayShift.endOdometer} ${driverSettings.getDistanceUnit()}"
                            } else {
                                "${displayShift.startOdometer} ${driverSettings.getDistanceUnit()}"
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text("${strings.startOdometerLabel}:", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text(odoStr, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        val breakMins = displayShift.getTotalBreakMinutesAt()
                        if (breakMins > 0) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(strings.offDutyBreaksHeader, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text("${breakMins}m", fontWeight = FontWeight.Bold, color = AmberSafety500, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        Text(
                            text = strings.dotOffDutyTodayDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Roadside Vehicle Inspection Reports (DVIRs - § 396.11 / NSC Standard 13)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dot_inspection_dvir_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = driverSettings.getDvirStandardLabel(strings).uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (recentInspectionDvirs.isEmpty()) {
                        Text(
                            text = strings.dotNoDvirsInWindow,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        recentInspectionDvirs.forEach { dvir ->
                            val dDate = dvirCardDateFormatter.format(Instant.ofEpochMilli(dvir.timestampMillis))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "${dvir.localizedType(strings)} • ${dvir.truckNumber.ifBlank { strings.baseUnitNa }}" +
                                            if (dvir.trailerNumber.isNotBlank()) " / ${dvir.trailerNumber}" else "",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$dDate • ${dvir.driverSignature}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (!dvir.isSatisfactory) {
                                        val defectDetails = dvir.defectsSummary.ifBlank { dvir.failedItems }
                                        if (defectDetails.isNotBlank()) {
                                            Text(
                                                text = defectDetails,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (dvir.isDefectResolved) {
                                            val notesSuffix = if (dvir.repairNotes.isNotBlank()) " — ${dvir.repairNotes}" else ""
                                            Text(
                                                text = "${if (dvir.repairStatus == com.danielsapps.airmile1337.data.model.DvirInspectionEntity.REPAIR_STATUS_NOT_NEEDED) strings.dvirRepairUnnecessary else strings.dvirDefectsCorrected}: ${dvir.repairCertifiedBy}$notesSuffix",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = EmeraldOnDuty
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = when {
                                        dvir.isSatisfactory -> strings.dotDvirBadgeSafe
                                        dvir.isDefectResolved -> strings.dotDvirBadgeRepaired
                                        else -> strings.dotDvirBadgeDefect
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (dvir.isDefectResolved) EmeraldOnDuty else AmberSafety500
                                )
                            }
                        }
                    }
                }
            }
        }

        // Preceding Days Table
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = String.format(Locale.US, strings.precedingDaysTitle, if (driverSettings.isCanada()) 14 else 7).uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (preceding7Days.shifts.isEmpty()) {
                        Text(
                            text = strings.noPrecedingRecords,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        preceding7Days.shifts.forEach { shift ->
                            val sDate = precedingCardDateFormatter.format(Instant.ofEpochMilli(shift.signInTimeMillis))
                            val sStart = timeFormatter.format(Instant.ofEpochMilli(shift.signInTimeMillis))
                            val sEnd = if (shift.signOutTimeMillis != null) timeFormatter.format(Instant.ofEpochMilli(shift.signOutTimeMillis)) else "—"
                            val hours = shift.totalOnDutyMinutes / 60
                            val mins = shift.totalOnDutyMinutes % 60

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(sDate, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("$sStart - $sEnd", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (shift.is16hExemptionUsed()) {
                                            Text(strings.dotReportExemptionBadge16h, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldOnDuty)
                                        }
                                    }
                                }
                                Text(
                                    text = if (shift.totalOnDutyMinutes == 0) strings.statusOffDuty else "${hours}h ${mins}m",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                                    color = if (shift.totalOnDutyMinutes == 0) MaterialTheme.colorScheme.onSurfaceVariant else AmberSafety500
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.surfaceVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format(Locale.US, strings.dotTotalDutyDaysFormat, if (driverSettings.isCanada()) 14 else 7),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = preceding7Days.totalHoursFormatted,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = AmberSafety500
                        )
                    }
                }
            }
        }

        // Action Buttons: Share & Copy (PDF generation consolidated into the Export tab)
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                            clipboard?.setPrimaryClip(ClipData.newPlainText(strings.dotReportClipboardLabel, buildOfficialReportText(viewModel.elapsedShiftMillis.value)))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("copy_report_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.copyReportTextButton, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
                    }

                    OutlinedButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, if (driverSettings.isCanada()) String.format(strings.dotShareSubjectCanadaFormat, driverSettings.driverName) else String.format(strings.dotShareSubjectUsFormat, driverSettings.driverName))
                                putExtra(Intent.EXTRA_TEXT, buildOfficialReportText(viewModel.elapsedShiftMillis.value))
                            }
                            context.startActivity(Intent.createChooser(shareIntent, if (driverSettings.isCanada()) strings.dotShareChooserTitleCanada else strings.dotShareChooserTitleUs))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("share_report_button"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.shareReportTextButton, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ActiveShiftElapsedTimecardRow(
    viewModel: ShortHaulViewModel,
    isShiftActive: Boolean,
    fallbackMinutes: Int,
    label: String
) {
    val elapsedMillis by viewModel.elapsedShiftMillis.collectAsState()
    val totalMins = if (isShiftActive) {
        (elapsedMillis / (1000 * 60)).toInt()
    } else {
        fallbackMinutes
    }
    val elapsedHrs = totalMins / 60
    val elapsedMins = totalMins % 60
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        Text("${elapsedHrs}h ${elapsedMins}m", fontWeight = FontWeight.ExtraBold, color = EmeraldOnDuty, style = MaterialTheme.typography.bodyMedium)
    }
}
