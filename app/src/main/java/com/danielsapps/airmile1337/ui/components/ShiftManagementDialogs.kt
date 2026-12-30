package com.danielsapps.airmile1337.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.AlertDialog
import java.util.Calendar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.model.DvirInspectionEntity
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.theme.ViolationRed
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

@Composable
fun ShiftDetailsDialog(
    shift: ShortHaulShiftEntity,
    dvirs: List<DvirInspectionEntity>,
    driverSettings: DriverSettingsEntity? = null,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormatter = remember { SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.US) }
    val timeFormatter = remember { SimpleDateFormat("h:mm a", Locale.US) }

    val isCanada = driverSettings?.isCanada() == true
    val distUnit = driverSettings?.getDistanceUnit() ?: "mi"
    val strings = remember(driverSettings?.appLanguage) {
        com.danielsapps.airmile1337.util.AppLocalization.getStrings(driverSettings?.appLanguage ?: "en")
    }

    val context = LocalContext.current
    val pref = driverSettings?.timeFormatPref ?: com.danielsapps.airmile1337.data.model.DriverSettingsEntity.TIME_FORMAT_SYSTEM
    val startStr = com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(shift.signInTimeMillis, pref, context)
    val endStr = if (shift.signOutTimeMillis != null) com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(shift.signOutTimeMillis, pref, context) else strings.shiftInProgressOnDuty
    val isOffDutyShift = shift.isOffDutyShift()
    val displayMins = if (isOffDutyShift) {
        val outTime = shift.signOutTimeMillis ?: System.currentTimeMillis()
        ((outTime - shift.signInTimeMillis) / 60_000L).toInt().coerceAtLeast(0)
    } else {
        shift.totalOnDutyMinutes
    }
    val hours = displayMins / 60
    val minutes = displayMins % 60
    val is14hCompliant = shift.isCompliant14h(isCanada)
    val is16hExemptionUsed = shift.is16hExemptionUsed(isCanada)
    val isCompliant = shift.isShiftCompliant(isCanada)
    val miles = (shift.endOdometer - shift.startOdometer).coerceAtLeast(0)
    val allTrailers = shift.getAllTrailersList()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.shiftDetailsCardTitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        ),
                        color = AmberSafety500
                    )
                    Text(
                        text = dateFormatter.format(Date(shift.signInTimeMillis)),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isCompliant) EmeraldOnDuty.copy(alpha = 0.2f) else ViolationRed.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (shift.status == ShortHaulShiftEntity.STATUS_ON_DUTY) strings.shiftDetailsStatusOnDuty
                        else if (is14hCompliant) strings.shiftDetailsStatusCompliant
                        else if (is16hExemptionUsed) strings.shiftDetailsStatusCompliant16h
                        else if (shift.windowElapsedMinutes > ShortHaulShiftEntity.MAX_16H_SHIFT_MINUTES || shift.totalOnDutyMinutes > ShortHaulShiftEntity.MAX_16H_SHIFT_MINUTES) strings.shiftDetailsStatusExceeded16h
                        else strings.shiftDetailsStatusExceeded14h,
                        color = if (shift.status == ShortHaulShiftEntity.STATUS_ON_DUTY || isCompliant) EmeraldOnDuty else ViolationRed,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Carrier & Equipment Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (shift.carrierName.isNotBlank() || shift.usdotNumber.isNotBlank()) {
                            val cLabel = driverSettings?.getCarrierNumberLabel(strings) ?: strings.pdfCarrierNumberUsLabel
                            Text(
                                text = String.format(strings.shiftDetailsCarrierHeaderFormat, shift.carrierName.ifBlank { strings.pdfNotSpecified }, cLabel, shift.usdotNumber.ifBlank { strings.baseUnitNa }),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = if (isCanada) String.format(strings.shiftDetailsHomeTerminalFormat, shift.baseOfOperations) else String.format(strings.shiftDetailsPrimaryTerminalFormat, shift.baseOfOperations),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(strings.shiftDetailsTruckFormat, shift.truckNumber.ifBlank { strings.baseUnitNa }),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(strings.shiftDetailsTrailersFormat, if (allTrailers.isNotEmpty()) allTrailers.joinToString(", ") else strings.shiftDetailsNone),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(strings.shiftDetailsOdometerFormat, shift.startOdometer, shift.endOdometer, miles, distUnit),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Duty Timings Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = String.format(strings.shiftDetailsDutyRecordTitleFormat, driverSettings?.getRegulationCitation() ?: "§ 395.1(e)(1)"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AmberSafety500
                        )
                        Text(
                            text = String.format(strings.shiftDetailsReportingTimeInFormat, startStr),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = String.format(strings.shiftDetailsReleaseTimeOutFormat, endStr),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isOffDutyShift) String.format(strings.shiftDetailsTotalOffDutyTimeFormat, hours, minutes, displayMins)
                                   else String.format(strings.shiftDetailsTotalOnDutyTimeFormat, hours, minutes, shift.totalOnDutyMinutes),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isOffDutyShift) MaterialTheme.colorScheme.onSurfaceVariant else if (isCompliant) EmeraldOnDuty else ViolationRed
                        )
                        if (is16hExemptionUsed) {
                            Text(
                                text = strings.shiftDetailsExemptionStatus16h,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldOnDuty
                            )
                        }
                    }
                }

                // Associated DVIRs Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = String.format(strings.shiftDetailsAttachedDvirTitleFormat, driverSettings?.getDvirStandardLabel(strings) ?: strings.pdfDvirStandardUsLabel),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AmberSafety500
                        )
                        if (dvirs.isEmpty()) {
                            Text(
                                text = strings.shiftDetailsNoDvirsLinked,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            dvirs.forEach { dvir ->
                                val dTime = timeFormatter.format(Date(dvir.timestampMillis))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${dvir.localizedType(strings)} ($dTime)",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (dvir.isSatisfactory) strings.shiftDetailsDvirPassSatisfactory else strings.shiftDetailsDvirDefectsNoted,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (dvir.isSatisfactory) EmeraldOnDuty else ViolationRed
                                    )
                                }
                            }
                        }
                    }
                }

                val userNotesText = shift.userNotes
                val generatedNotesText = shift.getLocalizedGeneratedNotes(
                    strings = strings,
                    includeOffDutyLabel = shift.isOffDutyShift()
                )
                if (userNotesText.isNotBlank() || generatedNotesText.isNotBlank()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shift_details_notes_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (userNotesText.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = strings.shiftDetailsRemarksNotesTitle,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AmberSafety500
                                    )
                                    Text(
                                        text = userNotesText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            if (generatedNotesText.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = strings.exportSectionNotes.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (userNotesText.isNotBlank()) MaterialTheme.colorScheme.primary else AmberSafety500
                                    )
                                    Text(
                                        text = generatedNotesText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.edit)
                }

                Button(
                    onClick = onDelete,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ViolationRed)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.delete)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

fun parseFlexibleTime(input: String, isAm: Boolean = true, is24Hour: Boolean = false): Pair<Int, Int>? {
    val clean = input.trim().replace(":", "").replace(" ", "")
    if (clean.isEmpty()) return null
    val digits = clean.filter { it.isDigit() }
    val (rawHour, min) = when (digits.length) {
        1 -> Pair(digits.toInt(), 0)
        2 -> Pair(digits.toInt(), 0)
        3 -> Pair(digits.substring(0, 1).toInt(), digits.substring(1).toInt())
        4 -> Pair(digits.substring(0, 2).toInt(), digits.substring(2).toInt())
        else -> return null
    }
    if (min !in 0..59) return null
    if (rawHour !in 0..23) return null

    val hour = if (is24Hour || rawHour >= 13) {
        rawHour
    } else if (rawHour == 12) {
        if (isAm) 0 else 12
    } else if (rawHour == 0) {
        0
    } else {
        if (isAm) rawHour else rawHour + 12
    }
    return Pair(hour, min)
}

fun updateEndDateDynamic(startDStr: String, startHStr: String, isSAm: Boolean, endHStr: String, isEAm: Boolean, is24h: Boolean): String {
    val sDate = try { LocalDate.parse(startDStr.trim()) } catch (_: Exception) { return startDStr }
    val sParsed = parseFlexibleTime(startHStr, isAm = isSAm, is24Hour = is24h) ?: return startDStr
    val eParsed = parseFlexibleTime(endHStr, isAm = isEAm, is24Hour = is24h) ?: return startDStr
    val sMins = sParsed.first * 60 + sParsed.second
    val eMins = eParsed.first * 60 + eParsed.second
    return if (eMins <= sMins) {
        sDate.plusDays(1).toString()
    } else {
        sDate.toString()
    }
}

@Composable
private fun Modifier.focusScrollToTop(
    containerCoordsProvider: () -> LayoutCoordinates?,
    scrollState: androidx.compose.foundation.ScrollState,
    coroutineScope: kotlinx.coroutines.CoroutineScope
): Modifier {
    var fieldCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    return this
        .onGloballyPositioned { fieldCoords = it }
        .onFocusChanged { focusState ->
            if (focusState.isFocused) {
                coroutineScope.launch {
                    val container = containerCoordsProvider()
                    val field = fieldCoords
                    if (container != null && field != null && container.isAttached && field.isAttached) {
                        val localY = container.localPositionOf(field, Offset.Zero).y
                        val targetScroll = (scrollState.value + localY - 12f).toInt().coerceAtLeast(0)
                        scrollState.animateScrollTo(targetScroll)
                    }
                }
            }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftEditOrAddDialog(
    initialShift: ShortHaulShiftEntity? = null,
    driverSettings: DriverSettingsEntity,
    savedTrailers: List<String>,
    appLanguage: String = driverSettings.appLanguage,
    onDismiss: () -> Unit,
    onSave: (ShortHaulShiftEntity) -> Unit
) {
    val isEditMode = initialShift != null
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var containerCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val timePatternStr = driverSettings.timeFormatPref
    val is24HourFormat = remember(context, timePatternStr) { 
        if (timePatternStr == DriverSettingsEntity.TIME_FORMAT_SYSTEM) {
            android.text.format.DateFormat.is24HourFormat(context)
        } else {
            timePatternStr == DriverSettingsEntity.TIME_FORMAT_24H
        }
    }
    val strings = remember(appLanguage) {
        com.danielsapps.airmile1337.util.AppLocalization.getStrings(appLanguage)
    }

    var isOffDutyDay by remember { mutableStateOf(initialShift?.isOffDutyShift() == true) }
    var truckNumber by remember { mutableStateOf(initialShift?.truckNumber ?: driverSettings.defaultTruckNumber) }
    var trailerNumber by remember { mutableStateOf(initialShift?.trailerNumber ?: driverSettings.defaultTrailerNumber) }
    var trailersUsed by remember { mutableStateOf(initialShift?.trailersUsed ?: "") }
    var trailerDropdownExpanded by remember { mutableStateOf(false) }
    var baseOfOperations by remember {
        mutableStateOf(
            initialShift?.baseOfOperations
                ?: driverSettings.defaultBaseOfOperations.ifBlank { "Home Terminal" }
        )
    }
    var startOdoStr by remember {
        mutableStateOf(if ((initialShift?.startOdometer ?: 0) > 0) initialShift!!.startOdometer.toString() else "")
    }
    var endOdoStr by remember {
        mutableStateOf(if ((initialShift?.endOdometer ?: 0) > 0) initialShift!!.endOdometer.toString() else "")
    }
    var notes by remember { mutableStateOf(initialShift?.userNotes ?: "") }
    var carrierName by remember { mutableStateOf(initialShift?.carrierName ?: driverSettings.carrierName) }
    var usdotNumber by remember { mutableStateOf(initialShift?.usdotNumber ?: driverSettings.usdotNumber) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val terminalZone = remember(driverSettings) { driverSettings.resolveTerminalZoneId() }
    val terminalTimeZone = remember(terminalZone) { java.util.TimeZone.getTimeZone(terminalZone) }
    val initialSignInCal = remember<Calendar>(initialShift?.signInTimeMillis, terminalTimeZone) {
        Calendar.getInstance(terminalTimeZone).apply {
            if (initialShift != null) timeInMillis = initialShift.signInTimeMillis
        }
    }
    val initialSignOutCal = remember<Calendar>(initialShift?.signOutTimeMillis, initialShift?.signInTimeMillis, initialShift?.totalOnDutyMinutes, terminalTimeZone) {
        Calendar.getInstance(terminalTimeZone).apply {
            if (initialShift != null) {
                timeInMillis = initialShift.signOutTimeMillis ?: (initialShift.signInTimeMillis + initialShift.totalOnDutyMinutes * 60_000L)
            }
        }
    }
    val initialSignInDate = remember(initialShift?.signInTimeMillis, terminalZone) {
        if (initialShift != null) {
            Instant.ofEpochMilli(initialShift.signInTimeMillis).atZone(terminalZone).toLocalDate()
        } else {
            LocalDate.now(terminalZone)
        }
    }
    val initialSignOutDate = remember(initialShift?.signOutTimeMillis, initialShift?.signInTimeMillis, initialShift?.totalOnDutyMinutes, terminalZone) {
        if (initialShift != null) {
            val millis = initialShift.signOutTimeMillis ?: (initialShift.signInTimeMillis + initialShift.totalOnDutyMinutes * 60_000L)
            Instant.ofEpochMilli(millis).atZone(terminalZone).toLocalDate()
        } else {
            LocalDate.now(terminalZone)
        }
    }

    val timePattern = remember(timePatternStr) {
        com.danielsapps.airmile1337.util.TimeFormatUtils.getTimePattern(timePatternStr, context)
    }
    val displayFormat = remember(timePattern, terminalTimeZone) {
        SimpleDateFormat(timePattern, Locale.US).apply { timeZone = terminalTimeZone }
    }

    var startDateStr by remember { mutableStateOf(initialSignInDate.toString()) }
    var endDateStr by remember { mutableStateOf(initialSignOutDate.toString()) }

    var startHourStr by remember {
        mutableStateOf(
            if (initialShift != null) {
                displayFormat.format(initialSignInCal.time).replace(Regex(" [a-zA-Z]+"), "")
            } else {
                if (is24HourFormat) "07:00" else "7:00"
            }
        )
    }
    var endHourStr by remember {
        mutableStateOf(
            if (initialShift != null) {
                displayFormat.format(initialSignOutCal.time).replace(Regex(" [a-zA-Z]+"), "")
            } else {
                if (is24HourFormat) "17:00" else "5:00"
            }
        )
    }
    var prevStartHourStr by remember { mutableStateOf("") }
    var prevEndHourStr by remember { mutableStateOf("") }
    var isStartAm by remember {
        mutableStateOf(
            if (initialShift != null) {
                initialSignInCal.get(Calendar.AM_PM) == Calendar.AM
            } else {
                true
            }
        )
    }
    var isEndAm by remember {
        mutableStateOf(
            if (initialShift != null) {
                initialSignOutCal.get(Calendar.AM_PM) == Calendar.AM
            } else {
                false
            }
        )
    }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val tagPrefix = if (isEditMode) "edit_shift" else "add_missing"

    val performSave = {
        try {
            if (isOffDutyDay) {
                val sDate = try { LocalDate.parse(startDateStr.trim()) } catch (_: Exception) { initialSignInDate }
                val midDayMillis = sDate.atTime(12, 0).atZone(terminalZone).toInstant().toEpochMilli()
                if (initialShift != null) {
                    val updated = initialShift.copy(
                        dateEpochDay = sDate.toEpochDay(),
                        signInTimeMillis = midDayMillis,
                        signOutTimeMillis = midDayMillis,
                        baseOfOperations = baseOfOperations.trim().ifBlank { "Home Terminal" },
                        truckNumber = "",
                        trailerNumber = "",
                        trailersUsed = "",
                        startOdometer = 0,
                        endOdometer = 0,
                        totalOnDutyMinutes = 0,
                        status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                        notes = notes.trim(),
                        generatedNotes = com.danielsapps.airmile1337.data.model.GeneratedShiftNotes.withOffDutySpan(
                            initialShift.effectiveGeneratedNotes,
                            "Off Duty"
                        ),
                        carrierName = carrierName.trim(),
                        usdotNumber = usdotNumber.trim()
                    )
                    onSave(updated)
                } else {
                    val newShift = ShortHaulShiftEntity(
                        driverProfileId = driverSettings.id,
                        dateEpochDay = sDate.toEpochDay(),
                        baseOfOperations = baseOfOperations.trim().ifBlank { "Home Terminal" },
                        signInTimeMillis = midDayMillis,
                        signOutTimeMillis = midDayMillis,
                        totalOnDutyMinutes = 0,
                        truckNumber = "",
                        trailerNumber = "",
                        trailersUsed = "",
                        carrierName = carrierName.trim(),
                        usdotNumber = usdotNumber.trim(),
                        startOdometer = 0,
                        endOdometer = 0,
                        is150AirMileConfirmed = true,
                        status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                        notes = notes.trim(),
                        generatedNotes = "Off Duty",
                        lastAutoSaveMillis = System.currentTimeMillis()
                    )
                    onSave(newShift)
                }
            } else {
                val sDate = try { LocalDate.parse(startDateStr.trim()) } catch (_: Exception) { initialSignInDate }
                var eDate = try { LocalDate.parse(endDateStr.trim()) } catch (_: Exception) { sDate }

                val sParsed = parseFlexibleTime(startHourStr, isAm = isStartAm, is24Hour = is24HourFormat) ?: Pair(7, 0)
                val eParsed = parseFlexibleTime(endHourStr, isAm = isEndAm, is24Hour = is24HourFormat) ?: Pair(17, 0)

                val (sH, sM) = sParsed
                val (eH, eM) = eParsed

                val startDateTime = sDate.atTime(sH, sM)
                var endDateTime = eDate.atTime(eH, eM)

                if (endDateTime.isBefore(startDateTime) || endDateTime.isEqual(startDateTime)) {
                    endDateTime = startDateTime.plusDays(1)
                    eDate = endDateTime.toLocalDate()
                }

                val zoneId = terminalZone
                val startMillis = startDateTime.atZone(zoneId).toInstant().toEpochMilli()
                val endMillis = endDateTime.atZone(zoneId).toInstant().toEpochMilli()

                val durationMinutes = ((endMillis - startMillis) / 60_000L).toInt().coerceAtLeast(1)
                val sOdo = startOdoStr.toIntOrNull() ?: (initialShift?.startOdometer ?: 0)
                val eOdo = endOdoStr.toIntOrNull() ?: (initialShift?.endOdometer ?: sOdo)

                if (initialShift != null) {
                    val finalStatus = if (initialShift.signOutTimeMillis == null && initialShift.status == ShortHaulShiftEntity.STATUS_ON_DUTY) {
                        ShortHaulShiftEntity.STATUS_ON_DUTY
                    } else {
                        ShortHaulShiftEntity.STATUS_OFF_DUTY
                    }
                    val netOnDutyMinutes = (durationMinutes - initialShift.offDutyBreakMinutes).coerceAtLeast(1)
                    val updatedGen = com.danielsapps.airmile1337.data.model.GeneratedShiftNotes.withBreakMinutes(
                        com.danielsapps.airmile1337.data.model.GeneratedShiftNotes.withoutOffDutySpan(initialShift.effectiveGeneratedNotes),
                        initialShift.offDutyBreakMinutes
                    )

                    val updated = initialShift.copy(
                        dateEpochDay = sDate.toEpochDay(),
                        baseOfOperations = baseOfOperations.trim().ifBlank { "Home Terminal" },
                        signInTimeMillis = startMillis,
                        signOutTimeMillis = endMillis,
                        truckNumber = truckNumber.trim(),
                        trailerNumber = trailerNumber.trim(),
                        trailersUsed = trailersUsed.trim(),
                        startOdometer = sOdo,
                        endOdometer = eOdo,
                        totalOnDutyMinutes = netOnDutyMinutes,
                        status = finalStatus,
                        notes = notes.trim(),
                        generatedNotes = updatedGen,
                        carrierName = carrierName.trim(),
                        usdotNumber = usdotNumber.trim()
                    )
                    onSave(updated)
                } else {
                    val newShift = ShortHaulShiftEntity(
                        driverProfileId = driverSettings.id,
                        dateEpochDay = sDate.toEpochDay(),
                        baseOfOperations = baseOfOperations.trim().ifBlank { "Home Terminal" },
                        signInTimeMillis = startMillis,
                        signOutTimeMillis = endMillis,
                        totalOnDutyMinutes = durationMinutes,
                        truckNumber = truckNumber.trim(),
                        trailerNumber = trailerNumber.trim(),
                        trailersUsed = trailersUsed.trim(),
                        carrierName = carrierName.trim(),
                        usdotNumber = usdotNumber.trim(),
                        startOdometer = sOdo,
                        endOdometer = eOdo,
                        is150AirMileConfirmed = true,
                        status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                        notes = notes.trim(),
                        generatedNotes = "",
                        lastAutoSaveMillis = System.currentTimeMillis()
                    )
                    onSave(newShift)
                }
            }
        } catch (_: Exception) {
            errorMessage = strings.shiftEditInvalidDateTimeError
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        ),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .imePadding()
            .padding(vertical = 16.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (isEditMode) strings.editShiftTitle else strings.addMissingShiftButton,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { containerCoordinates = it }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(bottom = 72.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                strings.offDutyDayLabel,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                strings.offDutyDayDescription,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Checkbox(
                            checked = isOffDutyDay,
                            onCheckedChange = { isOffDutyDay = it },
                            modifier = Modifier.testTag("${tagPrefix}_off_duty_checkbox")
                        )
                    }

                    if (!isOffDutyDay) {
                        if (isEditMode) {
                            Text(
                                text = strings.editShiftSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = if (driverSettings.isCanada()) {
                                    strings.addMissingShiftSubtitleCanada
                                } else {
                                    strings.addMissingShiftSubtitleUs
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = EmeraldOnDuty, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.offDutyDayHiddenInputsNotice,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    errorMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    OutlinedTextField(
                        value = startDateStr,
                        onValueChange = {
                            startDateStr = it
                            errorMessage = null
                            if (!isOffDutyDay) {
                                endDateStr = updateEndDateDynamic(it, startHourStr, isStartAm, endHourStr, isEndAm, is24HourFormat)
                            }
                        },
                        label = { Text(if (isOffDutyDay) strings.shiftDateField else strings.startDateField) },
                        trailingIcon = {
                            IconButton(onClick = { showStartDatePicker = true }) {
                                Icon(Icons.Default.CalendarToday, contentDescription = strings.selectStartDateDesc, tint = AmberSafety500)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope)
                            .testTag("${tagPrefix}_start_date"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = baseOfOperations,
                        onValueChange = { baseOfOperations = it },
                        label = { Text(strings.primaryTerminalLocation) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope)
                            .testTag("${tagPrefix}_base_of_ops"),
                        singleLine = true
                    )

                    if (!isOffDutyDay) {
                        // Start Time Row with inline AM/PM toggles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = startHourStr,
                                onValueChange = {
                                    startHourStr = it
                                    endDateStr = updateEndDateDynamic(startDateStr, it, isStartAm, endHourStr, isEndAm, is24HourFormat)
                                },
                                label = { Text(strings.startTimeField) },
                                trailingIcon = {
                                    IconButton(onClick = { showStartTimePicker = true }) {
                                        Icon(Icons.Default.AccessTime, contentDescription = strings.selectStartTimeDesc, tint = AmberSafety500)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope)
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) {
                                            prevStartHourStr = startHourStr
                                            startHourStr = ""
                                        } else {
                                            if (startHourStr.isBlank()) {
                                                startHourStr = prevStartHourStr
                                            } else {
                                                parseFlexibleTime(startHourStr, isStartAm, is24HourFormat)?.let { (h, m) ->
                                                    val displayH = if (is24HourFormat) h else (when (h % 12) { 0 -> 12 else -> h % 12 })
                                                    startHourStr = if (is24HourFormat) String.format(Locale.US, "%02d:%02d", displayH, m) else String.format(Locale.US, "%d:%02d", displayH, m)
                                                }
                                            }
                                            endDateStr = updateEndDateDynamic(startDateStr, startHourStr, isStartAm, endHourStr, isEndAm, is24HourFormat)
                                        }
                                    }
                                    .testTag("${tagPrefix}_start_time"),
                                singleLine = true
                            )
                            if (!is24HourFormat) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilterChip(
                                        selected = isStartAm,
                                        onClick = {
                                            isStartAm = true
                                            endDateStr = updateEndDateDynamic(startDateStr, startHourStr, true, endHourStr, isEndAm, is24HourFormat)
                                        },
                                        label = { Text(strings.shiftTimePeriodAm, style = MaterialTheme.typography.labelSmall) }
                                    )
                                    FilterChip(
                                        selected = !isStartAm,
                                        onClick = {
                                            isStartAm = false
                                            endDateStr = updateEndDateDynamic(startDateStr, startHourStr, false, endHourStr, isEndAm, is24HourFormat)
                                        },
                                        label = { Text(strings.shiftTimePeriodPm, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }

                        // End Time Row with inline AM/PM toggles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = endHourStr,
                                onValueChange = {
                                    endHourStr = it
                                    endDateStr = updateEndDateDynamic(startDateStr, startHourStr, isStartAm, it, isEndAm, is24HourFormat)
                                },
                                label = { Text(strings.endTimeField) },
                                trailingIcon = {
                                    IconButton(onClick = { showEndTimePicker = true }) {
                                        Icon(Icons.Default.AccessTime, contentDescription = strings.selectEndTimeDesc, tint = AmberSafety500)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope)
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) {
                                            prevEndHourStr = endHourStr
                                            endHourStr = ""
                                        } else {
                                            if (endHourStr.isBlank()) {
                                                endHourStr = prevEndHourStr
                                            } else {
                                                parseFlexibleTime(endHourStr, isEndAm, is24HourFormat)?.let { (h, m) ->
                                                    val displayH = if (is24HourFormat) h else (when (h % 12) { 0 -> 12 else -> h % 12 })
                                                    endHourStr = if (is24HourFormat) String.format(Locale.US, "%02d:%02d", displayH, m) else String.format(Locale.US, "%d:%02d", displayH, m)
                                                }
                                            }
                                            endDateStr = updateEndDateDynamic(startDateStr, startHourStr, isStartAm, endHourStr, isEndAm, is24HourFormat)
                                        }
                                    }
                                    .testTag("${tagPrefix}_end_time"),
                                singleLine = true
                            )
                            if (!is24HourFormat) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilterChip(
                                        selected = isEndAm,
                                        onClick = {
                                            isEndAm = true
                                            endDateStr = updateEndDateDynamic(startDateStr, startHourStr, isStartAm, endHourStr, true, is24HourFormat)
                                        },
                                        label = { Text(strings.shiftTimePeriodAm, style = MaterialTheme.typography.labelSmall) }
                                    )
                                    FilterChip(
                                        selected = !isEndAm,
                                        onClick = {
                                            isEndAm = false
                                            endDateStr = updateEndDateDynamic(startDateStr, startHourStr, isStartAm, endHourStr, false, is24HourFormat)
                                        },
                                        label = { Text(strings.shiftTimePeriodPm, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = endDateStr,
                            onValueChange = { endDateStr = it },
                            label = { Text(strings.endDateField) },
                            trailingIcon = {
                                IconButton(onClick = { showEndDatePicker = true }) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = strings.selectEndDateDesc, tint = AmberSafety500)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope)
                                .testTag("${tagPrefix}_end_date"),
                            singleLine = true
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = truckNumber,
                                onValueChange = { truckNumber = it },
                                label = { Text(strings.truckNumberField) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope)
                                    .testTag("${tagPrefix}_truck"),
                                singleLine = true
                            )
                            ExposedDropdownMenuBox(
                                expanded = trailerDropdownExpanded && savedTrailers.isNotEmpty(),
                                onExpandedChange = { trailerDropdownExpanded = it },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = trailerNumber,
                                    onValueChange = {
                                        trailerNumber = it
                                        trailerDropdownExpanded = true
                                    },
                                    label = { Text(strings.primaryTrailerLabel) },
                                    trailingIcon = {
                                        if (trailerNumber.isNotBlank()) {
                                            IconButton(
                                                onClick = { trailerNumber = "" },
                                                modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_primary_trailer_button")
                                            ) {
                                                Icon(Icons.Default.Close, contentDescription = strings.clearTrailerDesc, modifier = Modifier.size(16.dp))
                                            }
                                        } else if (savedTrailers.isNotEmpty()) {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = trailerDropdownExpanded)
                                        }
                                    },
                                    modifier = Modifier
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                                        .fillMaxWidth()
                                        .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope)
                                        .testTag("${tagPrefix}_trailer"),
                                    singleLine = true,
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                )

                                if (savedTrailers.isNotEmpty()) {
                                    ExposedDropdownMenu(
                                        expanded = trailerDropdownExpanded,
                                        onDismissRequest = { trailerDropdownExpanded = false }
                                    ) {
                                        savedTrailers.forEach { saved ->
                                            DropdownMenuItem(
                                                text = { Text(saved) },
                                                onClick = {
                                                    trailerNumber = saved
                                                    trailerDropdownExpanded = false
                                                },
                                                modifier = Modifier.testTag("${tagPrefix}_select_trailer_$saved")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = trailersUsed,
                            onValueChange = { trailersUsed = it },
                            label = { Text(strings.additionalTrailersLabel) },
                            trailingIcon = {
                                if (trailersUsed.isNotBlank()) {
                                    IconButton(
                                        onClick = { trailersUsed = "" },
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_additional_trailers_button")
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = strings.clearAdditionalTrailersDesc, modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope)
                                .testTag("${tagPrefix}_trailers_used"),
                            singleLine = true
                        )

                        if (trailerNumber.isNotBlank() || trailersUsed.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    trailerNumber = ""
                                    trailersUsed = ""
                                },
                                modifier = Modifier.fillMaxWidth().testTag("remove_all_trailers_button"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ViolationRed)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = ViolationRed)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.removeAllTrailersFromLog, fontWeight = FontWeight.Bold, color = ViolationRed)
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OdometerInputField(
                                value = startOdoStr,
                                onValueChange = { startOdoStr = it },
                                label = strings.startOdometerLabel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope)
                            )
                            OdometerInputField(
                                value = endOdoStr,
                                onValueChange = { endOdoStr = it },
                                label = strings.endOdometerLabel,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = carrierName,
                            onValueChange = { carrierName = it },
                            label = { Text(strings.carrierLabel) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = usdotNumber,
                            onValueChange = { usdotNumber = it },
                            label = { Text(usdotNumber.ifBlank { driverSettings.getCarrierNumberLabel(strings) }) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(strings.shiftNotesRouteSummaryField) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusScrollToTop({ containerCoordinates }, scrollState, coroutineScope),
                        maxLines = 3
                    )

                    val generatedPreview = initialShift?.getLocalizedGeneratedNotes(
                        strings = strings,
                        includeOffDutyLabel = isOffDutyDay
                    ).orEmpty()
                    if (generatedPreview.isNotBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = strings.exportSectionNotes.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AmberSafety500
                                )
                                Text(
                                    text = generatedPreview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = performSave,
                colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                modifier = Modifier.testTag(if (isEditMode) "save_edit_shift_button" else "save_missing_shift_button")
            ) {
                Text(
                    text = if (isEditMode) strings.saveChangesButton else strings.addShiftRecordButton,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )

    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                        startDateStr = date.toString()
                        if (!isOffDutyDay) {
                            endDateStr = updateEndDateDynamic(startDateStr, startHourStr, isStartAm, endHourStr, isEndAm, is24HourFormat)
                        }
                    }
                    showStartDatePicker = false
                }) { Text(strings.ok, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                        endDateStr = date.toString()
                    }
                    showEndDatePicker = false
                }) { Text(strings.ok, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) { Text(strings.cancel) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showStartTimePicker) {
        val currentStartParsed = parseFlexibleTime(startHourStr, isAm = isStartAm, is24Hour = is24HourFormat)
        val initHour = currentStartParsed?.first ?: (if (initialShift != null) initialSignInCal.get(Calendar.HOUR_OF_DAY) else 7)
        val initMin = currentStartParsed?.second ?: (if (initialShift != null) initialSignInCal.get(Calendar.MINUTE) else 0)
        val timePickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMin,
            is24Hour = is24HourFormat
        )
        AlertDialog(
            onDismissRequest = { showStartTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val h = timePickerState.hour
                    val m = timePickerState.minute
                    val newIsAm = h < 12
                    val displayH = if (is24HourFormat) h else (when (h % 12) { 0 -> 12 else -> h % 12 })
                    startHourStr = if (is24HourFormat) String.format(Locale.US, "%02d:%02d", displayH, m) else String.format(Locale.US, "%d:%02d", displayH, m)
                    isStartAm = newIsAm
                    endDateStr = updateEndDateDynamic(startDateStr, startHourStr, newIsAm, endHourStr, isEndAm, is24HourFormat)
                    showStartTimePicker = false
                }) { Text(strings.ok, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showStartTimePicker = false }) { Text(strings.cancel) }
            },
            text = { TimePicker(state = timePickerState) }
        )
    }

    if (showEndTimePicker) {
        val currentEndParsed = parseFlexibleTime(endHourStr, isAm = isEndAm, is24Hour = is24HourFormat)
        val initHour = currentEndParsed?.first ?: (if (initialShift != null) initialSignOutCal.get(Calendar.HOUR_OF_DAY) else 17)
        val initMin = currentEndParsed?.second ?: (if (initialShift != null) initialSignOutCal.get(Calendar.MINUTE) else 0)
        val timePickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMin,
            is24Hour = is24HourFormat
        )
        AlertDialog(
            onDismissRequest = { showEndTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val h = timePickerState.hour
                    val m = timePickerState.minute
                    val newIsAm = h < 12
                    val displayH = if (is24HourFormat) h else (when (h % 12) { 0 -> 12 else -> h % 12 })
                    endHourStr = if (is24HourFormat) String.format(Locale.US, "%02d:%02d", displayH, m) else String.format(Locale.US, "%d:%02d", displayH, m)
                    isEndAm = newIsAm
                    endDateStr = updateEndDateDynamic(startDateStr, startHourStr, isStartAm, endHourStr, newIsAm, is24HourFormat)
                    showEndTimePicker = false
                }) { Text(strings.ok, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEndTimePicker = false }) { Text(strings.cancel) }
            },
            text = { TimePicker(state = timePickerState) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditShiftDialog(
    shift: ShortHaulShiftEntity,
    savedTrailers: List<String>,
    appLanguage: String = "en",
    driverSettings: com.danielsapps.airmile1337.data.model.DriverSettingsEntity? = null,
    onDismiss: () -> Unit,
    onSave: (ShortHaulShiftEntity) -> Unit
) {
    val fallbackSettings = remember(driverSettings, shift, appLanguage) {
        driverSettings ?: DriverSettingsEntity(
            id = shift.driverProfileId,
            driverName = "",
            carrierName = shift.carrierName,
            usdotNumber = shift.usdotNumber,
            appLanguage = appLanguage
        )
    }
    ShiftEditOrAddDialog(
        initialShift = shift,
        driverSettings = fallbackSettings,
        savedTrailers = savedTrailers,
        appLanguage = driverSettings?.appLanguage ?: appLanguage,
        onDismiss = onDismiss,
        onSave = onSave
    )
}


@Composable
fun DeleteShiftConfirmDialog(
    shift: ShortHaulShiftEntity,
    appLanguage: String = "en",
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val strings = remember(appLanguage) {
        com.danielsapps.airmile1337.util.AppLocalization.getStrings(appLanguage)
    }
    val dateFormatter = remember { SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.US) }
    val dateStr = dateFormatter.format(Date(shift.signInTimeMillis))

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(Icons.Default.Warning, contentDescription = null, tint = ViolationRed, modifier = Modifier.size(36.dp))
        },
        title = {
            Text(
                text = strings.deleteRecordButton,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = String.format(strings.shiftDeleteConfirmMessageFormat, dateStr, shift.truckNumber),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(containerColor = ViolationRed),
                modifier = Modifier.testTag("confirm_delete_shift_button")
            ) {
                Text(strings.deleteRecordButton, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onError)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMissingLogDialog(
    driverSettings: DriverSettingsEntity,
    savedTrailers: List<String>,
    onDismiss: () -> Unit,
    onSave: (ShortHaulShiftEntity) -> Unit
) {
    ShiftEditOrAddDialog(
        initialShift = null,
        driverSettings = driverSettings,
        savedTrailers = savedTrailers,
        appLanguage = driverSettings.appLanguage,
        onDismiss = onDismiss,
        onSave = onSave
    )
}
