package com.danielsapps.airmile1337.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import com.danielsapps.airmile1337.ui.components.AddMissingLogDialog
import com.danielsapps.airmile1337.ui.components.DeleteShiftConfirmDialog
import com.danielsapps.airmile1337.ui.components.EditShiftDialog
import com.danielsapps.airmile1337.ui.components.ShiftDetailsDialog
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.theme.ViolationRed
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed interface LogMonthFilter {
    data object All : LogMonthFilter
    data class SpecificMonth(val yearMonth: YearMonth) : LogMonthFilter
    data object AllOlder : LogMonthFilter
}

/**
 * Logs tab: the full list of recorded shifts, grouped by month, with quick buttons
 * for Current and Previous months, plus a dropdown menu for any logs older than previous month.
 *
 * The [LazyColumn] is the root scroll container so header content scrolls away with the list
 * and can never squeeze the list to zero height (large font / display size, small screens).
 */
@Composable
fun LogsScreen(
    viewModel: ShortHaulViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allShifts by viewModel.allShifts.collectAsStateWithLifecycle()
    val allDvirs by viewModel.allDvirs.collectAsStateWithLifecycle()
    val driverSettings by viewModel.driverSettings.collectAsStateWithLifecycle()
    val strings = remember(driverSettings.appLanguage) {
        com.danielsapps.airmile1337.util.AppLocalization.getStrings(driverSettings.appLanguage, context)
    }

    val terminalZone = remember(driverSettings) { driverSettings.resolveTerminalZoneId() }
    val today = remember(terminalZone) { LocalDate.now(terminalZone) }
    val currentYearMonth = remember(today) { YearMonth.from(today) }
    val previousYearMonth = remember(currentYearMonth) { currentYearMonth.minusMonths(1) }

    var filter by remember { mutableStateOf<LogMonthFilter>(LogMonthFilter.All) }
    var olderDropdownExpanded by remember { mutableStateOf(false) }

    // Dialog state
    var shiftForDetails by remember { mutableStateOf<ShortHaulShiftEntity?>(null) }
    var shiftForEdit by remember { mutableStateOf<ShortHaulShiftEntity?>(null) }
    var shiftForDelete by remember { mutableStateOf<ShortHaulShiftEntity?>(null) }
    var showAddMissingDialog by remember { mutableStateOf(false) }

    // Newest first, grouped by calendar month of the shift date
    val sortedShifts = remember(allShifts) {
        allShifts.sortedWith(
            compareByDescending<ShortHaulShiftEntity> { it.dateEpochDay }
                .thenByDescending { it.signInTimeMillis }
        )
    }
    val shiftsByMonth: Map<YearMonth, List<ShortHaulShiftEntity>> = remember(sortedShifts) {
        sortedShifts.groupBy { YearMonth.from(LocalDate.ofEpochDay(it.dateEpochDay)) }
    }

    // Older months (any month older than previous month, newest to oldest)
    val olderMonths: List<YearMonth> = remember(shiftsByMonth, previousYearMonth) {
        shiftsByMonth.keys.filter { it < previousYearMonth }.sortedDescending()
    }
    val totalOnDutyDaysCount = remember(sortedShifts) {
        sortedShifts.filter { it.isWorkedShift() }.map { it.dateEpochDay }.distinct().size
    }
    val olderCount = remember(olderMonths, shiftsByMonth) {
        olderMonths.sumOf { ym ->
            shiftsByMonth[ym]?.filter { it.isWorkedShift() }?.map { it.dateEpochDay }?.distinct()?.size ?: 0
        }
    }
    val currentCount = remember(shiftsByMonth, currentYearMonth) {
        shiftsByMonth[currentYearMonth]?.filter { it.isWorkedShift() }?.map { it.dateEpochDay }?.distinct()?.size ?: 0
    }
    val previousCount = remember(shiftsByMonth, previousYearMonth) {
        shiftsByMonth[previousYearMonth]?.filter { it.isWorkedShift() }?.map { it.dateEpochDay }?.distinct()?.size ?: 0
    }

    // Reset to All if the selected older month was deleted
    val effectiveFilter = remember(filter, shiftsByMonth, previousYearMonth, olderMonths) {
        when (filter) {
            is LogMonthFilter.SpecificMonth -> {
                val ym = (filter as LogMonthFilter.SpecificMonth).yearMonth
                if (ym < previousYearMonth && !shiftsByMonth.containsKey(ym)) LogMonthFilter.All else filter
            }
            is LogMonthFilter.AllOlder -> {
                if (olderMonths.isEmpty()) LogMonthFilter.All else filter
            }
            else -> filter
        }
    }

    val visibleGroups = remember(shiftsByMonth, effectiveFilter, previousYearMonth) {
        when (effectiveFilter) {
            is LogMonthFilter.All -> shiftsByMonth
            is LogMonthFilter.SpecificMonth -> {
                val ym = effectiveFilter.yearMonth
                shiftsByMonth.filterKeys { it == ym }
            }
            is LogMonthFilter.AllOlder -> shiftsByMonth.filterKeys { it < previousYearMonth }
        }
    }
    val visibleShifts = remember(visibleGroups) { visibleGroups.values.flatten() }

    val totalMinutes = remember(visibleShifts) { visibleShifts.sumOf { it.totalOnDutyMinutes } }
    val totalDistance = remember(visibleShifts) { visibleShifts.sumOf { (it.endOdometer - it.startOdometer).coerceAtLeast(0) } }
    val distanceUnit = driverSettings.getDistanceUnit()

    val dateFormatter = remember(terminalZone) { DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US).withZone(terminalZone) }
    val monthHeaderFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US) }
    val monthChipFormatter = remember { DateTimeFormatter.ofPattern("MMM yyyy", Locale.US) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("logs_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
        // Header + Add Missing Log module
        item(key = "logs_header") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (driverSettings.isCanada()) strings.logsHeaderTitleCanada else strings.logsHeaderTitleUs,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = AmberSafety500
                    )
                    Text(
                        text = strings.logsSubtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = { showAddMissingDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_add_missing_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.addMissingShiftButton, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Quick month filter (All, Current, Previous) + Older Months Dropdown
        if (shiftsByMonth.isNotEmpty()) {
            item(key = "logs_month_filter") {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("logs_month_filter"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Quick Button: ALL
                    item(key = "filter_all") {
                        MonthFilterChip(
                            label = String.format(strings.exportedFilesTabAllCountFormat, totalOnDutyDaysCount),
                            selected = effectiveFilter is LogMonthFilter.All,
                            onClick = { filter = LogMonthFilter.All },
                            modifier = Modifier.testTag("logs_filter_chip_all")
                        )
                    }

                    // Quick Button: CURRENT MONTH
                    item(key = "filter_current") {
                        MonthFilterChip(
                            label = String.format(strings.logsFilterCurrentMonthFormat, currentYearMonth.format(monthChipFormatter), currentCount),
                            selected = effectiveFilter is LogMonthFilter.SpecificMonth && (effectiveFilter as LogMonthFilter.SpecificMonth).yearMonth == currentYearMonth,
                            onClick = { filter = LogMonthFilter.SpecificMonth(currentYearMonth) },
                            modifier = Modifier.testTag("logs_filter_chip_current")
                        )
                    }

                    // Quick Button: PREVIOUS MONTH
                    item(key = "filter_previous") {
                        MonthFilterChip(
                            label = String.format(strings.logsFilterPreviousMonthFormat, previousYearMonth.format(monthChipFormatter), previousCount),
                            selected = effectiveFilter is LogMonthFilter.SpecificMonth && (effectiveFilter as LogMonthFilter.SpecificMonth).yearMonth == previousYearMonth,
                            onClick = { filter = LogMonthFilter.SpecificMonth(previousYearMonth) },
                            modifier = Modifier.testTag("logs_filter_chip_previous")
                        )
                    }

                    // Dropdown: OLDER MONTHS
                    item(key = "filter_older") {
                        Box {
                            val isOlderSelected = effectiveFilter is LogMonthFilter.AllOlder ||
                                (effectiveFilter is LogMonthFilter.SpecificMonth && (effectiveFilter as LogMonthFilter.SpecificMonth).yearMonth < previousYearMonth)
                            val dropdownLabel = when {
                                effectiveFilter is LogMonthFilter.SpecificMonth && (effectiveFilter as LogMonthFilter.SpecificMonth).yearMonth < previousYearMonth ->
                                    "${(effectiveFilter as LogMonthFilter.SpecificMonth).yearMonth.format(monthChipFormatter)} (${shiftsByMonth[(effectiveFilter as LogMonthFilter.SpecificMonth).yearMonth]?.count { it.totalOnDutyMinutes > 0 } ?: 0})"
                                effectiveFilter is LogMonthFilter.AllOlder ->
                                    String.format(strings.logsFilterOlderCountFormat, olderCount)
                                olderMonths.isNotEmpty() ->
                                    String.format(strings.logsFilterOlderCountFormat, olderCount)
                                else ->
                                    strings.logsFilterOlderLabel
                            }

                            FilterChip(
                                selected = isOlderSelected,
                                onClick = { olderDropdownExpanded = true },
                                label = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = dropdownLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = strings.logsOlderMonthsDropdownDesc,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberSafety500,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("logs_filter_older_dropdown")
                            )

                            DropdownMenu(
                                expanded = olderDropdownExpanded,
                                onDismissRequest = { olderDropdownExpanded = false }
                            ) {
                                if (olderMonths.isEmpty()) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = String.format(strings.logsNoOlderThanFormat, previousYearMonth.format(monthChipFormatter)),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        onClick = { olderDropdownExpanded = false },
                                        enabled = false
                                    )
                                } else {
                                    if (olderMonths.size > 1) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = String.format(strings.logsAllOlderCountFormat, olderCount),
                                                    fontWeight = if (effectiveFilter is LogMonthFilter.AllOlder) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (effectiveFilter is LogMonthFilter.AllOlder) AmberSafety500 else MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            onClick = {
                                                filter = LogMonthFilter.AllOlder
                                                olderDropdownExpanded = false
                                            },
                                            modifier = Modifier.testTag("logs_older_menu_all")
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                                    }
                                    olderMonths.forEach { ym ->
                                        val count = shiftsByMonth[ym]?.count { it.totalOnDutyMinutes > 0 } ?: 0
                                        val isSelected = effectiveFilter is LogMonthFilter.SpecificMonth && (effectiveFilter as LogMonthFilter.SpecificMonth).yearMonth == ym
                                        DropdownMenuItem(
                                            text = {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = ym.format(monthHeaderFormatter),
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isSelected) AmberSafety500 else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Spacer(modifier = Modifier.width(16.dp))
                                                    Text(
                                                        text = if (count == 1) strings.logsCountSingle else String.format(strings.logsCountPluralFormat, count),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.CalendarMonth,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                    tint = if (isSelected) AmberSafety500 else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            },
                                            onClick = {
                                                filter = LogMonthFilter.SpecificMonth(ym)
                                                olderDropdownExpanded = false
                                            },
                                            modifier = Modifier.testTag("logs_older_menu_${ym}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Totals for the current filter
            item(key = "logs_totals") {
                val workedDaysCount = visibleShifts.filter { it.isWorkedShift() }.map { it.dateEpochDay }.distinct().size
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LogsStat(label = strings.logsStatOnDutyDays, value = "$workedDaysCount")
                    LogsStat(label = strings.statusOnDuty, value = "${totalMinutes / 60}h ${totalMinutes % 60}m", valueColor = AmberSafety500)
                    LogsStat(label = strings.logsStatDistance, value = "$totalDistance $distanceUnit")
                }
            }
        }

        if (visibleShifts.isEmpty()) {
            item(key = "logs_empty") {
                val emptyPrompt = when (effectiveFilter) {
                    is LogMonthFilter.All -> strings.logsEmptyAll
                    is LogMonthFilter.SpecificMonth -> String.format(strings.logsEmptyForMonthFormat, (effectiveFilter as LogMonthFilter.SpecificMonth).yearMonth.format(monthHeaderFormatter))
                    is LogMonthFilter.AllOlder -> String.format(strings.logsNoOlderThanFormat, previousYearMonth.format(monthHeaderFormatter))
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(emptyPrompt, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            visibleGroups.forEach { (ym, monthShifts) ->
                val monthMinutes = monthShifts.sumOf { it.totalOnDutyMinutes }
                stickyHeader(key = "month_$ym") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = ym.format(monthHeaderFormatter).uppercase(Locale.US),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                            color = AmberSafety500
                        )
                        val monthOnDutyCount = monthShifts.count { it.totalOnDutyMinutes > 0 }
                        Text(
                            text = "${if (monthOnDutyCount == 1) strings.logsCountSingle else String.format(strings.logsCountPluralFormat, monthOnDutyCount)} • ${monthMinutes / 60}h ${monthMinutes % 60}m",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(
                    items = monthShifts,
                    key = { it.id },
                    contentType = { "shift_row" }
                ) { shift ->
                    ShiftLogRow(
                        shift = shift,
                        dateText = dateFormatter.format(Instant.ofEpochMilli(shift.signInTimeMillis)),
                        startText = com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(shift.signInTimeMillis, driverSettings.timeFormatPref, context),
                        endText = shift.signOutTimeMillis?.let { com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(it, driverSettings.timeFormatPref, context) } ?: strings.statusOnDuty,
                        distanceUnit = distanceUnit,
                        isCanada = driverSettings.isCanada(),
                        timeFormatPref = driverSettings.timeFormatPref,
                        terminalZone = terminalZone,
                        onView = { shiftForDetails = shift },
                        onEdit = { shiftForEdit = shift },
                        onDelete = { shiftForDelete = shift },
                        strings = strings
                    )
                }
            }
        }
    }

        FloatingActionButton(
            onClick = { showAddMissingDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("logs_fab_add_shift"),
            containerColor = AmberSafety500,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = strings.addMissingShiftButton
            )
        }
    }

    // Shift Details Dialog
    shiftForDetails?.let { target ->
        ShiftDetailsDialog(
            shift = target,
            dvirs = allDvirs.filter { it.shiftId == target.id },
            driverSettings = driverSettings,
            onDismiss = { shiftForDetails = null },
            onEdit = {
                shiftForDetails = null
                shiftForEdit = target
            },
            onDelete = {
                shiftForDetails = null
                shiftForDelete = target
            }
        )
    }

    // Edit Shift Dialog
    shiftForEdit?.let { target ->
        EditShiftDialog(
            shift = target,
            savedTrailers = viewModel.getSavedTrailersList(),
            appLanguage = driverSettings.appLanguage,
            driverSettings = driverSettings,
            onDismiss = { shiftForEdit = null },
            onSave = { updatedShift ->
                viewModel.updateShift(updatedShift)
                shiftForEdit = null
            }
        )
    }

    // Delete Shift Confirmation Dialog
    shiftForDelete?.let { target ->
        DeleteShiftConfirmDialog(
            shift = target,
            onDismiss = { shiftForDelete = null },
            onConfirmDelete = {
                viewModel.deleteShift(target)
                shiftForDelete = null
            }
        )
    }

    // Add Missing / Past Shift Dialog
    if (showAddMissingDialog) {
        AddMissingLogDialog(
            driverSettings = driverSettings,
            savedTrailers = viewModel.getSavedTrailersList(),
            onDismiss = { showAddMissingDialog = false },
            onSave = { newShift ->
                viewModel.addManualShift(newShift)
                showAddMissingDialog = false
            }
        )
    }
}

@Composable
private fun MonthFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 1
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = AmberSafety500,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = modifier
    )
}

@Composable
private fun LogsStat(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
    }
}

@Composable
private fun ShiftLogRow(
    shift: ShortHaulShiftEntity,
    dateText: String,
    startText: String,
    endText: String,
    distanceUnit: String,
    isCanada: Boolean = false,
    timeFormatPref: String = "SYSTEM",
    terminalZone: java.time.ZoneId = java.time.ZoneId.systemDefault(),
    onView: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    strings: com.danielsapps.airmile1337.util.AppStrings
) {
    val isOnDuty = shift.status == ShortHaulShiftEntity.STATUS_ON_DUTY
    val isOffDuty = shift.isOffDutyShift()
    val is14hCompliant = shift.isCompliant14h(isCanada)
    val is16hExemptionUsed = shift.is16hExemptionUsed(isCanada)
    val isCompliant = shift.isShiftCompliant(isCanada)

    val context = LocalContext.current
    val nowMillis = System.currentTimeMillis()
    val todayEpochDay = java.time.LocalDate.now(terminalZone).toEpochDay()
    val isTodayOngoingOffDuty = isOffDuty && shift.dateEpochDay == todayEpochDay && (shift.signOutTimeMillis == null || shift.signOutTimeMillis > nowMillis)
    val effectiveEndMillis = if (isTodayOngoingOffDuty) nowMillis else (shift.signOutTimeMillis ?: nowMillis)

    val effectiveEndText = if (isTodayOngoingOffDuty) {
        com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(nowMillis, timeFormatPref, context)
    } else {
        endText
    }

    val displayMins = if (isOffDuty) {
        ((effectiveEndMillis - shift.signInTimeMillis) / 60_000L).toInt().coerceAtLeast(0)
    } else {
        shift.totalOnDutyMinutes
    }
    val hours = displayMins / 60
    val mins = displayMins % 60
    val distance = (shift.endOdometer - shift.startOdometer).coerceAtLeast(0)

    val statusLabel = when {
        isOnDuty -> strings.statusOnDuty.uppercase()
        isOffDuty -> strings.statusOffDuty.uppercase()
        is14hCompliant -> strings.ok
        is16hExemptionUsed -> strings.status16hExempt
        shift.windowElapsedMinutes > ShortHaulShiftEntity.MAX_16H_SHIFT_MINUTES || shift.totalOnDutyMinutes > ShortHaulShiftEntity.MAX_16H_SHIFT_MINUTES -> strings.shiftDetailsStatusExceeded16h
        else -> strings.shiftDetailsStatusExceeded14h
    }
    val statusColor = when {
        isOnDuty -> EmeraldOnDuty
        isOffDuty -> MaterialTheme.colorScheme.onSurfaceVariant
        isCompliant -> EmeraldOnDuty
        else -> ViolationRed
    }
    val statusBg = when {
        isOnDuty -> EmeraldOnDuty.copy(alpha = 0.2f)
        isOffDuty -> MaterialTheme.colorScheme.surfaceVariant
        isCompliant -> EmeraldOnDuty.copy(alpha = 0.12f)
        else -> ViolationRed.copy(alpha = 0.2f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onView)
            .testTag("log_row_${shift.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(10.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(MaterialTheme.colorScheme.surfaceVariant))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // Line 1: date + duration + status pill
            Row(
                modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${hours}h ${mins}m",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = if (isOffDuty) MaterialTheme.colorScheme.onSurfaceVariant else if (isCompliant) AmberSafety500 else ViolationRed,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusBg)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = statusLabel,
                        color = statusColor,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
            }

            // Line 2: time span
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$startText – $effectiveEndText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                if (is16hExemptionUsed) {
                    Text(
                        text = strings.logs16hExemptionUsedBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldOnDuty,
                        maxLines = 1
                    )
                }
            }

            // Line 3: base / truck / distance + actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(strings.logsTruckDistanceFormat, shift.baseOfOperations, shift.truckNumber, distance, distanceUnit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onView, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Default.Visibility, contentDescription = strings.details, tint = AmberSafety500, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onEdit, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Default.Edit, contentDescription = strings.edit, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = ViolationRed, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
