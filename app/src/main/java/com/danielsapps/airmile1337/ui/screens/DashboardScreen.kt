package com.danielsapps.airmile1337.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.ui.text.input.KeyboardType
import java.util.Locale
import java.util.Date
import java.text.SimpleDateFormat
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.model.DvirInspectionEntity
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import androidx.compose.foundation.clickable
import com.danielsapps.airmile1337.ui.components.BaseOfOperationsCard
import com.danielsapps.airmile1337.ui.components.CountdownTimerCard
import com.danielsapps.airmile1337.ui.components.CountrySelectionDialog
import com.danielsapps.airmile1337.ui.components.LanguageSelectionDialog
import com.danielsapps.airmile1337.ui.components.SignInDialog
import com.danielsapps.airmile1337.ui.components.SignOutDialog
import com.danielsapps.airmile1337.ui.components.SamsungPriorityGuidanceDialog
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.BlueTransit
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.theme.ViolationRed
import com.danielsapps.airmile1337.ui.theme.WarningOrange
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel
import java.time.LocalDate
import java.time.ZoneId

/**
 * Load counter card with accessible plus and minus buttons that syncs directly with the payroll week record.
 */
@Composable
fun ShiftLoadCounterCard(
    currentShiftLoads: Int,
    perLoadPayRate: Double,
    strings: com.danielsapps.airmile1337.util.AppStrings,
    dynamicCardPadding: androidx.compose.ui.unit.Dp,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("shift_load_counter_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dynamicCardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AmberSafety500.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = AmberSafety500,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.loadCounterTitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = AmberSafety500
                        )
                        Text(
                            text = strings.loadCounterSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (perLoadPayRate > 0.0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldOnDuty.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = String.format(Locale.US, strings.loadCounterRatePerLoadFormat, perLoadPayRate),
                            color = EmeraldOnDuty,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            androidx.compose.material3.HorizontalDivider(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Minus button with minimum 48dp touch target
                FilledTonalIconButton(
                    onClick = onDecrement,
                    enabled = currentShiftLoads > 0,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("shift_load_decrement")
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = strings.loadCounterDecrement,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Tappable count display to also allow direct number entry
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onEditClick)
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .testTag("shift_load_count_display")
                ) {
                    Text(
                        text = "$currentShiftLoads",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 38.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.loadCounterUnit.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (perLoadPayRate > 0.0) {
                        val est = currentShiftLoads * perLoadPayRate
                        Text(
                            text = String.format(Locale.US, strings.loadCounterEstimatedPayFormat, est),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = EmeraldOnDuty
                        )
                    }
                }

                // Plus button with minimum 48dp touch target
                FilledIconButton(
                    onClick = onIncrement,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = AmberSafety500),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("shift_load_increment")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = strings.loadCounterIncrement,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

/**
 * Isolated live countdown timer section to prevent 1-second ticks from recomposing the entire DashboardScreen.
 */
@Composable
fun LiveShiftCountdownSection(
    viewModel: ShortHaulViewModel,
    activeShift: ShortHaulShiftEntity,
    driverSettings: com.danielsapps.airmile1337.data.model.DriverSettingsEntity,
    is16HourExemptionEligible: Boolean
) {
    val complianceState by viewModel.complianceState.collectAsStateWithLifecycle()
    val elapsedMillis by viewModel.elapsedShiftMillis.collectAsStateWithLifecycle()
    val remainingMillis by viewModel.remaining14hMillis.collectAsStateWithLifecycle()
    val remaining16hMillis by viewModel.remaining16hWindowMillis.collectAsStateWithLifecycle()
    val isUsing16hNow = !driverSettings.isCanada() && is16HourExemptionEligible && elapsedMillis > (14L * 60 * 60 * 1000L)

    CountdownTimerCard(
        signInTimeMillis = activeShift.signInTimeMillis,
        remainingMillis = remainingMillis,
        elapsedMillis = elapsedMillis,
        complianceState = complianceState,
        driverSettings = driverSettings,
        remaining16hMillis = remaining16hMillis,
        is16HourExemptionActive = isUsing16hNow
    )
}

/**
 * Isolated break/pause card so live break durations only trigger recompositions inside this card.
 */
@Composable
fun ShiftBreakPauseCard(
    viewModel: ShortHaulViewModel,
    activeShift: ShortHaulShiftEntity,
    driverSettings: com.danielsapps.airmile1337.data.model.DriverSettingsEntity,
    strings: com.danielsapps.airmile1337.util.AppStrings,
    dynamicCardPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val isCurrentlyOnBreak = activeShift.isOnBreak
    val elapsedMillis by if (isCurrentlyOnBreak) {
        viewModel.elapsedShiftMillis.collectAsStateWithLifecycle()
    } else {
        remember { mutableStateOf(0L) }
    }
    val nowForBreak = remember(elapsedMillis) { System.currentTimeMillis() }
    val totalBreakMinutesNow = activeShift.getTotalBreakMinutesAt(nowForBreak)
    val requiredRestHrs = driverSettings.getRequiredRestHours()
    val maxBreakBeforeResetMins = (requiredRestHrs * 60) - 1
    val breakHrs = totalBreakMinutesNow / 60
    val breakMins = totalBreakMinutesNow % 60
    val breakFormatted = if (breakHrs > 0) "${breakHrs}h ${breakMins}m" else "${breakMins}m"
    val maxBreakFormatted = "${maxBreakBeforeResetMins / 60}h ${maxBreakBeforeResetMins % 60}m"
    val remainingBreakBeforeResetMins = (maxBreakBeforeResetMins - totalBreakMinutesNow).coerceAtLeast(0)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("shift_break_pause_card"),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentlyOnBreak) AmberSafety500.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (isCurrentlyOnBreak) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dynamicCardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isCurrentlyOnBreak) strings.breakInProgressTitle else strings.intraShiftBreaksTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = if (isCurrentlyOnBreak) AmberSafety500 else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (driverSettings.isCanada()) {
                            strings.breakCardSubtitleCanada
                        } else {
                            strings.breakCardSubtitleUs
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("shift_break_duration_badge")
                ) {
                    Text(
                        text = String.format(Locale.US, strings.breakDurationMaxFormat, breakFormatted, maxBreakFormatted),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = AmberSafety500
                    )
                }
            }

            // Maximum Break Limit & Regulatory Guidance Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("shift_break_max_limit_info"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (driverSettings.isCanada()) {
                        String.format(Locale.US, strings.breakMaxLimitInfoCanadaFormat, maxBreakFormatted, requiredRestHrs)
                    } else {
                        String.format(Locale.US, strings.breakMaxLimitInfoUsFormat, maxBreakFormatted, requiredRestHrs)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = String.format(Locale.US, strings.breakTimeLeftFormat, remainingBreakBeforeResetMins / 60, remainingBreakBeforeResetMins % 60),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = if (remainingBreakBeforeResetMins <= 60) WarningOrange else EmeraldOnDuty
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { viewModel.toggleActiveShiftBreak() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCurrentlyOnBreak) EmeraldOnDuty else AmberSafety500
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("toggle_shift_break_button")
                ) {
                    Text(
                        text = if (isCurrentlyOnBreak) strings.resumeOnDutyButton else strings.startOffDutyBreakButton,
                        fontWeight = FontWeight.Bold,
                        color = if (isCurrentlyOnBreak) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.adjustActiveShiftBreakMinutes(15) },
                    enabled = totalBreakMinutesNow < maxBreakBeforeResetMins,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("add_15m_break_button")
                ) {
                    Text("+15m", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { viewModel.adjustActiveShiftBreakMinutes(30) },
                    enabled = totalBreakMinutesNow < maxBreakBeforeResetMins,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("add_30m_break_button")
                ) {
                    Text("+30m", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { viewModel.adjustActiveShiftBreakMinutes(60) },
                    enabled = totalBreakMinutesNow < maxBreakBeforeResetMins,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("add_60m_break_button")
                ) {
                    Text("+1h", fontWeight = FontWeight.Bold)
                }

                if (activeShift.offDutyBreakMinutes > 0) {
                    OutlinedButton(
                        onClick = { viewModel.adjustActiveShiftBreakMinutes(-15) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("sub_15m_break_button")
                    ) {
                        Text("-15m", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: ShortHaulViewModel,
    onNavigateToDvir: () -> Unit,
    onNavigateToDailySummary: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenDotInspection: () -> Unit = {}
) {
    val activeShift by viewModel.activeShift.collectAsStateWithLifecycle()
    val driverSettings by viewModel.driverSettings.collectAsStateWithLifecycle()
    val isSettingsLoaded by viewModel.isSettingsLoaded.collectAsStateWithLifecycle()
    val allDvirs by viewModel.allDvirs.collectAsStateWithLifecycle()
    val restCheck by viewModel.restCompliance.collectAsStateWithLifecycle()
    val preceding7Days by viewModel.preceding7Days.collectAsStateWithLifecycle()
    val lastAutoSaveMillis by viewModel.lastAutoSaveMillis.collectAsStateWithLifecycle()
    val isAutoSaving by viewModel.isAutoSaving.collectAsStateWithLifecycle()
    val allFuelEntries by viewModel.allFuelEntries.collectAsStateWithLifecycle()
    val geofenceStatus by viewModel.geofenceStatus.collectAsStateWithLifecycle()
    val is16HourExemptionEligible by viewModel.is16HourExemptionEligible.collectAsStateWithLifecycle()
    val exemption8in30DaysCount by viewModel.exemption8in30DaysCount.collectAsStateWithLifecycle()

    var showSignInDialog by remember { mutableStateOf(false) }
    var showIncompleteRestWarningDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showQuickFuelDialog by remember { mutableStateOf(false) }
    var showCountrySelectionDialog by remember { mutableStateOf(false) }
    var showLanguageSelectionDialog by remember { mutableStateOf(false) }
    var trailerDvirToView by remember { mutableStateOf<DvirInspectionEntity?>(null) }
    var trailerForNewDvir by remember { mutableStateOf<String?>(null) }
    val strings = remember(driverSettings.appLanguage) {
        com.danielsapps.airmile1337.util.AppLocalization.getStrings(driverSettings.appLanguage)
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    var isNotificationGranted by remember {
        mutableStateOf(com.danielsapps.airmile1337.util.BackupStorageHelper.isNotificationPermissionGranted(context))
    }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        isNotificationGranted = granted
        if (granted) {
            val shift = activeShift
            val isOnDuty = shift != null && shift.status == ShortHaulShiftEntity.STATUS_ON_DUTY
            if (isOnDuty && driverSettings.persistentNotificationEnabled) {
                com.danielsapps.airmile1337.util.DutyForegroundService.start(
                    context = context,
                    forceEnable = true,
                    profileId = driverSettings.id,
                    truckNumber = shift.truckNumber.ifBlank { driverSettings.defaultTruckNumber },
                    baseOfOperations = shift.baseOfOperations.ifBlank { driverSettings.defaultBaseOfOperations },
                    signInTimeMillis = shift.signInTimeMillis,
                    appLanguage = driverSettings.appLanguage
                )
            }
        }
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                isNotificationGranted = com.danielsapps.airmile1337.util.BackupStorageHelper.isNotificationPermissionGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var showDismissDialog by remember { mutableStateOf(false) }
    var dismissAcknowledgmentChecked by remember { mutableStateOf(false) }

    val isOnDuty = activeShift != null && activeShift?.status == ShortHaulShiftEntity.STATUS_ON_DUTY
    val hasRequiredProfile = driverSettings.driverName.isNotBlank() && driverSettings.defaultBaseOfOperations.isNotBlank()

    // Check if pre-trip DVIR was logged since start of shift instead of midnight
    val hasDvirThisShift = remember(activeShift, allDvirs) {
        if (activeShift != null) {
            val shiftStart = activeShift!!.signInTimeMillis
            allDvirs.any { dvir ->
                dvir.shiftId == activeShift!!.id || dvir.timestampMillis >= shiftStart
            }
        } else false
    }
    val showDvirRedWarning = remember(isOnDuty, hasDvirThisShift, driverSettings.dvirWarningEnabled) {
        isOnDuty && !hasDvirThisShift && driverSettings.dvirWarningEnabled
    }

    // Pay period & load count synchronization with Payroll tab (anchored to Home Terminal time zone)
    val shiftDateEpochDay = activeShift?.dateEpochDay ?: LocalDate.now(driverSettings.resolveTerminalZoneId()).toEpochDay()
    val (currentWeekStartEpochDay, currentDayIndex) = remember(shiftDateEpochDay, driverSettings) {
        viewModel.getPayPeriodDayInfo(shiftDateEpochDay)
    }
    val currentWeekRecord by viewModel.getPayWeekRecordFlow(currentWeekStartEpochDay)
        .collectAsStateWithLifecycle(initialValue = null)
    val currentShiftLoads = remember(currentWeekRecord, currentDayIndex) {
        currentWeekRecord?.getLoadCounts()?.getOrElse(currentDayIndex) { 0 } ?: 0
    }
    var showEditLoadDialog by remember { mutableStateOf(false) }
    var editLoadInput by remember { mutableStateOf("") }

    var showProfileSwitcherDialog by remember { mutableStateOf(false) }
    var showProfileMergeDialog by remember { mutableStateOf(false) }

    if (showProfileSwitcherDialog) {
        com.danielsapps.airmile1337.ui.components.ProfileSwitcherDialog(
            viewModel = viewModel,
            onDismiss = { showProfileSwitcherDialog = false },
            onOpenMergeDialog = { showProfileMergeDialog = true }
        )
    }

    if (showProfileMergeDialog) {
        com.danielsapps.airmile1337.ui.components.ProfileMergeDialog(
            viewModel = viewModel,
            onDismiss = { showProfileMergeDialog = false },
            onMergeCompleted = { /* merge complete */ }
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val availableHeight = maxHeight
        val isCompact = availableHeight < 760.dp
        val isUltraCompact = availableHeight < 620.dp

        val dynamicCardPadding = when {
            isUltraCompact -> 8.dp
            isCompact -> 10.dp
            else -> 14.dp
        }
        val dynamicSpacing = when {
            isUltraCompact -> 6.dp
            isCompact -> 8.dp
            else -> 12.dp
        }
        val dynamicOuterPadding = when {
            isUltraCompact -> 8.dp
            isCompact -> 10.dp
            else -> 14.dp
        }
        val dynamicButtonHeight = when {
            isUltraCompact -> 40.dp
            isCompact -> 44.dp
            else -> 48.dp
        }
        val dynamicStatusTextSize = when {
            isUltraCompact -> 18.sp
            isCompact -> 20.sp
            else -> 24.sp
        }
        val dynamicHoursTextSize = when {
            isUltraCompact -> 20.sp
            isCompact -> 23.sp
            else -> 28.sp
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(dynamicOuterPadding),
            verticalArrangement = Arrangement.spacedBy(dynamicSpacing)
        ) {
        // Shared Tablet Mode: Active Driver Profile Card
        if (!isOnDuty && driverSettings.isMultiProfileEnabled) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_active_driver_profile_card"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AmberSafety500.copy(alpha = 0.12f)
                ),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AmberSafety500),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = driverSettings.driverName.ifBlank { String.format(strings.activeDriverChipFormat, driverSettings.id) },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.statusOffDuty,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showProfileSwitcherDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("dashboard_switch_driver_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = AmberSafety500
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.switchDriverButton,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Pinned Notification Permission Rationale Banner
        if (!isNotificationGranted && !driverSettings.notificationReminderDismissed) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notification_permission_rationale_banner"),
                colors = CardDefaults.cardColors(containerColor = AmberSafety500.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = AmberSafety500,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = strings.notificationPermissionBannerTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { showDismissDialog = true },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("banner_dismiss_icon_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = strings.notificationDismissButton, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }

                    Text(
                        text = strings.notificationPermissionBannerDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text("• ", fontWeight = FontWeight.Bold, color = AmberSafety500)
                            Text(strings.notificationOngoingShiftBullet, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Row(verticalAlignment = Alignment.Top) {
                            Text("• ", fontWeight = FontWeight.Bold, color = AmberSafety500)
                            Text(strings.notificationBackupBullet, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    com.danielsapps.airmile1337.util.BackupStorageHelper.openAppNotificationSettings(context)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("banner_enable_notifications_button")
                        ) {
                            Text(strings.notificationEnableButton, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { showDismissDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("banner_dismiss_button")
                        ) {
                            Text(strings.notificationDismissButton)
                        }
                    }
                }
            }
        }

        // Warning in RED at the top if DVIR not logged for that day and currently on duty
        if (showDvirRedWarning) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dvir_missing_red_warning_banner"),
                colors = CardDefaults.cardColors(containerColor = ViolationRed.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ViolationRed))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = ViolationRed,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.dvirMissingShiftWarningTitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            ),
                            color = ViolationRed
                        )
                        Text(
                            text = if (driverSettings.isCanada()) {
                                strings.dvirMissingShiftWarningCanada
                            } else {
                                strings.dvirMissingShiftWarningUs
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onNavigateToDvir,
                            colors = ButtonDefaults.buttonColors(containerColor = ViolationRed),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("banner_log_dvir_button")
                        ) {
                            Text(
                                text = strings.dvirCompletePreTripNowButton,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        // Setup Required Prompt Banner (shown when required fields are missing before beginning)
        if (!isOnDuty && !hasRequiredProfile) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("required_profile_prompt_banner"),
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
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.dashboardProfileSetupRequiredTitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            ),
                            color = AmberSafety500
                        )
                        Text(
                            text = String.format(strings.dashboardProfileSetupRequiredMessageFormat, driverSettings.getRegulationCitation()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onNavigateToSettings,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("banner_complete_setup_button")
                        ) {
                            Text(
                                text = strings.dashboardCompleteRequiredSetupButton,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        // Carrier & Driver Identity Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dynamicCardPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(
                        text = driverSettings.carrierName.ifBlank { strings.dashboardMotorCarrierFallback },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val driverSubtitle = buildList {
                        if (driverSettings.usdotNumber.isNotBlank()) add(driverSettings.usdotNumber)
                        if (driverSettings.driverName.isNotBlank()) add(String.format(strings.backupImportDriverFormat, driverSettings.driverName))
                    }.joinToString(" • ").ifBlank { strings.dashboardProfileNotConfigured }
                    Text(
                        text = driverSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Interactive Badges (Roadside Inspection Shield, Language & Jurisdiction)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AmberSafety500.copy(alpha = 0.16f))
                            .border(1.dp, AmberSafety500, RoundedCornerShape(8.dp))
                            .clickable { onOpenDotInspection() }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("dashboard_dot_inspection_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = strings.roadsideInspectionTitle,
                                tint = AmberSafety500,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (driverSettings.isCanada()) "NSC" else "DOT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = AmberSafety500
                            )
                        }
                    }

                    val langOption = remember(driverSettings.appLanguage) {
                        com.danielsapps.airmile1337.util.AppLocalization.getAllLanguages(context).find {
                            it.code.equals(driverSettings.appLanguage, ignoreCase = true)
                        }
                    }
                    val langBadgeText = if (langOption != null) {
                        "${langOption.flagEmoji} ${langOption.code.take(2).uppercase(Locale.US)}"
                    } else {
                        when (driverSettings.appLanguage) {
                            "es" -> "🇲🇽 ES"
                            "fr" -> "🇨🇦 FR"
                            "ro" -> "🇷🇴 RO"
                            "zh" -> "🇨🇳 ZH"
                            "pa" -> "🇨🇦 PA"
                            "tl" -> "🇵🇭 TL"
                            "vi" -> "🇻🇳 VI"
                            else -> "🇺🇸 EN"
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .clickable { showLanguageSelectionDialog = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("language_mode_badge")
                    ) {
                        Text(
                            text = langBadgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (driverSettings.isCanada())
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                else
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                1.dp,
                                if (driverSettings.isCanada()) MaterialTheme.colorScheme.primary else AmberSafety500.copy(alpha = 0.6f),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { showCountrySelectionDialog = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("country_mode_badge")
                    ) {
                        Text(
                            text = if (driverSettings.isCanada()) "🇨🇦 160KM" else "🇺🇸 150MI",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (driverSettings.isCanada()) MaterialTheme.colorScheme.primary else AmberSafety500
                        )
                    }
                }
            }
        }

        // Active Status Hero Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("status_hero_card"),
            colors = CardDefaults.cardColors(
                containerColor = if (isOnDuty) EmeraldOnDuty.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(
                    if (isOnDuty) EmeraldOnDuty else MaterialTheme.colorScheme.surfaceVariant
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dynamicCardPadding),
                verticalArrangement = Arrangement.spacedBy(dynamicSpacing)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (isOnDuty) EmeraldOnDuty else MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.currentShiftDutyStatus.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isOnDuty) "${strings.statusOnDuty} (${strings.activeBadge})" else strings.statusOffDuty,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = dynamicStatusTextSize),
                            color = if (isOnDuty) EmeraldOnDuty else MaterialTheme.colorScheme.onSurface
                        )
                        if (isOnDuty) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .testTag("auto_save_status_indicator")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = strings.backgroundStatusSaveActive,
                                    tint = EmeraldOnDuty,
                                    modifier = Modifier.size(12.dp)
                                )
                                val autoSaveText = if (isAutoSaving) {
                                    strings.statusSaving
                                } else if (lastAutoSaveMillis > 0L) {
                                    val secondsAgo = ((System.currentTimeMillis() - lastAutoSaveMillis) / 1000L).coerceAtLeast(0)
                                    when {
                                        secondsAgo < 60 -> strings.backgroundStatusSavedJustNow
                                        secondsAgo < 3600 -> {
                                            val mins = (secondsAgo / 60).coerceAtLeast(1)
                                            String.format(strings.backgroundStatusSavedMinAgo, mins)
                                        }
                                        else -> {
                                            val hours = secondsAgo / 3600
                                            val remMins = (secondsAgo % 3600) / 60
                                            String.format(strings.backgroundStatusSavedHrsMinAgo, hours, remMins)
                                        }
                                    }
                                } else {
                                    strings.backgroundStatusSaveActive
                                }
                                Text(
                                    text = autoSaveText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = EmeraldOnDuty.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }

                // Primary Action Button (Promoted to the top of the Current Shift Duty Status module)
                if (isOnDuty) {
                    Button(
                        onClick = { showSignOutDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = dynamicButtonHeight)
                            .testTag("header_sign_out_button")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.actionSignOut.uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            if (!hasRequiredProfile) {
                                onNavigateToSettings()
                            } else {
                                viewModel.refreshComplianceData()
                                val nowMillis = System.currentTimeMillis()
                                val lastSignOut = restCheck.lastSignOutTimeMillis
                                val requiredRestMins = driverSettings.getRequiredRestHours() * 60L
                                val liveOffDutyMins = if (lastSignOut != null) {
                                    ((nowMillis - lastSignOut) / 60_000L).coerceAtLeast(0L)
                                } else {
                                    requiredRestMins
                                }
                                val isRestCompliantNow = lastSignOut == null || liveOffDutyMins >= requiredRestMins
                                if (!isRestCompliantNow) {
                                    showIncompleteRestWarningDialog = true
                                } else {
                                    showSignInDialog = true
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnDuty),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = dynamicButtonHeight)
                            .testTag("header_sign_in_button")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.actionSignIn.uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiary
                        )
                    }
                }

                // Prominent Rest Incomplete Notification placed directly within the Sign-In module
                if (!isOnDuty && !restCheck.compliant) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(WarningOrange.copy(alpha = 0.15f))
                            .border(1.dp, WarningOrange, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("header_rest_incomplete_warning"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = WarningOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = strings.restPeriodIncomplete,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = WarningOrange
                                )
                                Text(
                                    text = String.format(strings.restRequiredBeforeNextShift, driverSettings.getRequiredRestHours()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(WarningOrange)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = String.format(strings.restTimeLeft, restCheck.remainingRestFormatted),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                    }
                }

                // 16-Hour Shift Availability Status Row (Green Check or Red X)
                val statusColor16h = if (is16HourExemptionEligible) EmeraldOnDuty else ViolationRed
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(statusColor16h.copy(alpha = 0.12f))
                        .border(1.dp, statusColor16h.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("shift_16h_availability_badge"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (is16HourExemptionEligible) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = if (is16HourExemptionEligible) strings.shift16hAvailableTitle else strings.shift16hUnavailableTitle,
                            tint = statusColor16h,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (is16HourExemptionEligible) {
                                    strings.shift16hAvailableTitle
                                } else {
                                    strings.shift16hUnavailableTitle
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = statusColor16h
                            )
                            Text(
                                text = if (driverSettings.isCanada()) {
                                    if (is16HourExemptionEligible) {
                                        strings.shift16hAvailableDescCanada
                                    } else {
                                        strings.shift16hUnavailableDescCanada
                                    }
                                } else {
                                    if (is16HourExemptionEligible) {
                                        strings.shift16hAvailableDescUs
                                    } else {
                                        strings.shift16hUnavailableDescUs
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(statusColor16h.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (is16HourExemptionEligible) strings.shift16hBadgeYes else strings.shift16hBadgeNo,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = statusColor16h
                        )
                    }
                }

                // Active Duty Notification Reminder Chip
                if (isOnDuty && !isNotificationGranted) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AmberSafety500.copy(alpha = 0.12f))
                            .border(1.dp, AmberSafety500.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .clickable {
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU && !driverSettings.notificationReminderDismissed) {
                                    permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    com.danielsapps.airmile1337.util.BackupStorageHelper.openAppNotificationSettings(context)
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("shift_notification_warning_chip"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.notificationDisabledReminderChip,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AmberSafety500,
                            modifier = Modifier.weight(1f)
                        )
                        if (!driverSettings.notificationReminderDismissed) {
                            IconButton(
                                onClick = { showDismissDialog = true },
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("dismiss_notification_chip_button")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = strings.notificationDismissButton, tint = AmberSafety500, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                // Quick Fuel Fill Action Button (Driver-togglable on Fuel tab)
                if (driverSettings.quickFuelFillOnDashboard) {
                    OutlinedButton(
                        onClick = { showQuickFuelDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("dashboard_quick_fuel_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AmberSafety500
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, AmberSafety500)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalGasStation,
                            contentDescription = null,
                            tint = AmberSafety500,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.fuelLogFillUpButton,
                            fontWeight = FontWeight.Bold,
                            color = AmberSafety500
                        )
                    }
                }
            }
        }

        // Live Shift Countdown Clock (Promoted above the fold right beneath Hero Status when On-Duty!)
        if (isOnDuty && activeShift != null) {
            LiveShiftCountdownSection(
                viewModel = viewModel,
                activeShift = activeShift!!,
                driverSettings = driverSettings,
                is16HourExemptionEligible = is16HourExemptionEligible
            )
        }

        // PRECEDING 7 DAYS TOTAL HOURS (ALWAYS DISPLAYED ON THE SHIFT TAB)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("shift_preceding_7_days_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dynamicCardPadding),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AmberSafety500.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = AmberSafety500,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        val daysCountVal = if (driverSettings.isCanada()) 14 else 7
                        Text(
                            text = String.format(strings.rollingDaysTitle, daysCountVal).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(strings.activeShiftDaysLogged, preceding7Days.rollingDaysCount) + " (" + (if (driverSettings.isCanada()) strings.nscCycle1ShortLabel else "§ 395.1(e)(1)(iv)") + ")",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                androidx.compose.material3.HorizontalDivider(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (driverSettings.isCanada()) strings.dutyHours14DayLabel else strings.dutyHours7DayLabel,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = preceding7Days.rollingWindowFormatted,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = dynamicHoursTextSize
                        ),
                        color = AmberSafety500
                    )
                }

                // Weekly Cycle Cap (60h/7d, 70h/8d US, or 70h/7d Canada) & 34h/36h Reset Status
                androidx.compose.material3.HorizontalDivider(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weekly_cycle_limit_section"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format(Locale.US, strings.cycleLimitPrefixFormat, driverSettings.getCycleLabel(strings)),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        if (preceding7Days.hasCycleReset) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldOnDuty.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = String.format(Locale.US, strings.cycleResetAppliedFormat, driverSettings.getCycleResetHours()),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                    color = EmeraldOnDuty,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { preceding7Days.cycleProgressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = when {
                            preceding7Days.remainingCycleMinutes <= 120 -> ViolationRed
                            preceding7Days.remainingCycleMinutes <= 360 -> WarningOrange
                            else -> EmeraldOnDuty
                        },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = String.format(Locale.US, strings.cycleUsedFormat, preceding7Days.cycleUsedFormatted, driverSettings.getEffectiveCycleMaxMinutes() / 60),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(Locale.US, strings.cycleRemainingFormat, preceding7Days.remainingCycleFormatted),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (preceding7Days.remainingCycleMinutes <= 120) ViolationRed else EmeraldOnDuty
                        )
                    }
                }
            }
        }

        // Active Shift Details or Off Duty Rest Card
        if (isOnDuty && activeShift != null) {
            ShiftBreakPauseCard(
                viewModel = viewModel,
                activeShift = activeShift!!,
                driverSettings = driverSettings,
                strings = strings,
                dynamicCardPadding = dynamicCardPadding
            )

            // LOAD COUNTER CARD (Only visible when Load Counter Module is enabled in Settings)
            if (driverSettings.enableLoadCounter) {
                ShiftLoadCounterCard(
                    currentShiftLoads = currentShiftLoads,
                    perLoadPayRate = driverSettings.perLoadPayRate,
                    strings = strings,
                    dynamicCardPadding = dynamicCardPadding,
                    onIncrement = {
                        viewModel.adjustActiveShiftLoadCount(+1, shiftDateEpochDay)
                    },
                    onDecrement = {
                        viewModel.adjustActiveShiftLoadCount(-1, shiftDateEpochDay)
                    },
                    onEditClick = {
                        editLoadInput = currentShiftLoads.toString()
                        showEditLoadDialog = true
                    }
                )
            }

            // Spot on main page to add trailers used that shift with an ongoing list for that shift and enter button (Positioned above geofencing)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shift_trailers_used_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.trailersUsedShift.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    val shiftTrailers = activeShift!!.getAllTrailersList()
                    if (shiftTrailers.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (t in shiftTrailers) {
                                val matchingTrailerDvir = allDvirs.firstOrNull { dvir ->
                                    dvir.shiftId == activeShift!!.id && (
                                        dvir.trailerNumber.equals(t, ignoreCase = true) ||
                                        dvir.trailerNumber.split(",").any { tr -> tr.trim().equals(t, ignoreCase = true) }
                                    )
                                }
                                val hasTrailerDvir = matchingTrailerDvir != null
                                val isWarningEnabled = driverSettings.dvirWarningEnabled

                                val badgeColor = when {
                                    !isWarningEnabled -> MaterialTheme.colorScheme.onSurfaceVariant
                                    hasTrailerDvir -> EmeraldOnDuty
                                    else -> ViolationRed
                                }
                                val badgeBg = when {
                                    !isWarningEnabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    hasTrailerDvir -> EmeraldOnDuty.copy(alpha = 0.15f)
                                    else -> ViolationRed.copy(alpha = 0.15f)
                                }
                                val badgeIcon = when {
                                    !isWarningEnabled -> Icons.Default.LocalShipping
                                    hasTrailerDvir -> Icons.Default.CheckCircle
                                    else -> Icons.Default.Warning
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(badgeBg)
                                        .border(1.dp, badgeColor, RoundedCornerShape(8.dp))
                                        .clickable {
                                            if (hasTrailerDvir) {
                                                trailerDvirToView = matchingTrailerDvir
                                            } else {
                                                trailerForNewDvir = t
                                            }
                                        }
                                        .padding(start = 8.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
                                        .testTag("shift_trailer_badge_$t"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = badgeIcon,
                                        contentDescription = if (hasTrailerDvir) strings.dvirTrailerPassedNotice else strings.dvirTrailerMissingAlert,
                                        tint = badgeColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = String.format(strings.dashboardTrailerPrefix, t),
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    IconButton(
                                        onClick = { viewModel.removeTrailerFromActiveShift(t) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("remove_trailer_active_$t")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = String.format(strings.removeTrailerFromShiftDescFormat, t),
                                            tint = badgeColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = strings.noTrailersLoggedShift,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    var newShiftTrailerInput by remember { mutableStateOf("") }
                    var saveTrailerToFleetList by remember { mutableStateOf(false) }
                    var trailerDropdownExpanded by remember { mutableStateOf(false) }
                    val savedTrailersList = remember(driverSettings.savedTrailers) { driverSettings.getSavedTrailersList() }
                    val unaddedSavedTrailers = savedTrailersList.filter { !shiftTrailers.contains(it) }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newShiftTrailerInput,
                            onValueChange = { newShiftTrailerInput = it },
                            placeholder = { Text(strings.trailerSelectOrEnterPlaceholder) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_shift_trailer"),
                            singleLine = true
                        )

                        if (unaddedSavedTrailers.isNotEmpty()) {
                            Box {
                                OutlinedButton(
                                    onClick = { trailerDropdownExpanded = true },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("button_trailer_select_menu")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = strings.selectSavedTrailerDesc,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = strings.dvirVehicleTypeTrailer,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }

                                DropdownMenu(
                                    expanded = trailerDropdownExpanded,
                                    onDismissRequest = { trailerDropdownExpanded = false }
                                ) {
                                    unaddedSavedTrailers.forEach { savedTrailer ->
                                        DropdownMenuItem(
                                            text = { Text("${strings.dvirVehicleTypeTrailer}: $savedTrailer") },
                                            onClick = {
                                                newShiftTrailerInput = savedTrailer
                                                trailerDropdownExpanded = false
                                            },
                                            modifier = Modifier.testTag("select_saved_trailer_$savedTrailer")
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (newShiftTrailerInput.isNotBlank()) {
                                    viewModel.addTrailerToActiveShift(newShiftTrailerInput, saveTrailerToFleetList)
                                    newShiftTrailerInput = ""
                                    trailerDropdownExpanded = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("button_enter_shift_trailer")
                        ) {
                            Text(strings.enterButton, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = saveTrailerToFleetList,
                            onCheckedChange = { saveTrailerToFleetList = it },
                            colors = CheckboxDefaults.colors(checkedColor = AmberSafety500)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.save,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 8-in-30 Days Exemption & Geofencing Radar Card (Strictly optional, hidden when disabled)
            if (driverSettings.geofencingEnabled) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("geofence_perimeter_radar_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(
                            if (geofenceStatus.isExceeded) ViolationRed else BlueTransit
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dynamicCardPadding),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Title & Layer Tag (Stacked to allow full width for layer title)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = null,
                                    tint = if (geofenceStatus.isExceeded) ViolationRed else BlueTransit,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.radarCardTitle.uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Layer Tag
                            val layerColor = when (geofenceStatus.layer) {
                                com.danielsapps.airmile1337.util.GeofenceLayer.LAYER_1_TERMINAL_HUB -> EmeraldOnDuty
                                com.danielsapps.airmile1337.util.GeofenceLayer.LAYER_2_SAFE_CORRIDOR -> BlueTransit
                                com.danielsapps.airmile1337.util.GeofenceLayer.LAYER_3_BUFFER -> AmberSafety500
                                com.danielsapps.airmile1337.util.GeofenceLayer.LAYER_4_EXCEEDED -> ViolationRed
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(layerColor.copy(alpha = 0.15f))
                                    .border(1.dp, layerColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = String.format(Locale.US, strings.radarLayerBadgeFormat, geofenceStatus.layer.layerNumber, geofenceStatus.layer.localizedTitle(strings).uppercase()),
                                    color = layerColor,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        // Distance & Statutory Boundary Info (Full-width stacked layout to prevent right-hand text wrapping)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "${geofenceStatus.distanceMiles} ${geofenceStatus.distanceUnit}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (geofenceStatus.isExceeded) ViolationRed else MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "${strings.radarDistanceLabel} ${(activeShift?.baseOfOperations?.ifBlank { driverSettings.defaultBaseOfOperations } ?: driverSettings.defaultBaseOfOperations).ifBlank { strings.designatedHomeTerminal }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(strings.dashboardStatutoryLimitFormat, geofenceStatus.maxRadiusMiles, geofenceStatus.distanceUnit, if (driverSettings.isCanada()) "SOR/2005-313" else "49 CFR § 395.1"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Layer & Ping Interval Details
                        val layerDetail = when (geofenceStatus.layer) {
                            com.danielsapps.airmile1337.util.GeofenceLayer.LAYER_1_TERMINAL_HUB -> strings.radarLayer1Title
                            com.danielsapps.airmile1337.util.GeofenceLayer.LAYER_2_SAFE_CORRIDOR -> strings.radarLayer2Title
                            com.danielsapps.airmile1337.util.GeofenceLayer.LAYER_3_BUFFER -> strings.radarLayer3Title
                            com.danielsapps.airmile1337.util.GeofenceLayer.LAYER_4_EXCEEDED -> strings.radarLayer4Title
                        }
                        Text(
                            text = layerDetail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (geofenceStatus.deviceLat != 0.0) {
                            Text(
                                text = String.format(Locale.US, strings.radarGpsPositionTerminalFormat,
                                    geofenceStatus.deviceLat, Math.abs(geofenceStatus.deviceLng),
                                    driverSettings.terminalLatitude, Math.abs(driverSettings.terminalLongitude)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // 8-in-30 Days Exemption Status
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Column {
                                Text(
                                    text = String.format(strings.exemption8in30Status, exemption8in30DaysCount),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (exemption8in30DaysCount > 8) ViolationRed else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (exemption8in30DaysCount > 8) strings.exemption8in30Warning else strings.exemption8in30Safe,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (exemption8in30DaysCount > 8) ViolationRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Manual GPS Ping Controls (Status & Button separated for layout stability)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = String.format(strings.dashboardGeofenceStatusFormat, geofenceStatus.localizedStatus(strings)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Button(
                                onClick = { viewModel.triggerManualGpsPing() },
                                colors = ButtonDefaults.buttonColors(containerColor = BlueTransit),
                                shape = RoundedCornerShape(8.dp),
                                enabled = !geofenceStatus.isPinging,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("button_manual_gps_ping")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (geofenceStatus.isPinging) strings.radarPingingText else strings.radarPingButton,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Base of Operations Card
            BaseOfOperationsCard(
                baseOfOperations = activeShift!!.baseOfOperations,
                truckNumber = activeShift!!.truckNumber,
                trailerNumber = activeShift!!.trailerNumber,
                startOdometer = activeShift!!.startOdometer,
                is150AirMileConfirmed = activeShift!!.is150AirMileConfirmed,
                distanceUnit = driverSettings.getDistanceUnit(),
                regulationCitation = driverSettings.getRegulationCitation(),
                exemptionLabel = driverSettings.getExemptionRadiusLabel(strings),
                appLanguage = driverSettings.appLanguage
            )
        } else {
            // OFF DUTY VIEW: Required Rest Status
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rest_compliance_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dynamicCardPadding)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format(Locale.US, strings.restCardHeaderFormat, driverSettings.getRequiredRestHours()),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (restCheck.compliant) EmeraldOnDuty.copy(alpha = 0.15f) else WarningOrange.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (restCheck.compliant) strings.compliantBadge.uppercase() else strings.restInProgressBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (restCheck.compliant) EmeraldOnDuty else WarningOrange
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = restCheck.formatOffDutyHours(strings),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (restCheck.compliant) EmeraldOnDuty else WarningOrange
                    )

                    Text(
                        text = if (restCheck.compliant) {
                            String.format(Locale.US, strings.restCompliantDescFormat, driverSettings.getRequiredRestHours(), driverSettings.getRegulationCitation())
                        } else {
                            String.format(Locale.US, strings.restInProgressDescFormat, driverSettings.getRequiredRestHours(), driverSettings.getRegulationCitation())
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

    // Pre-Login Incomplete 10-Hour Break Warning Dialog
    if (showIncompleteRestWarningDialog) {
        val requiredRestHours = driverSettings.getRequiredRestHours()
        val lastShift = restCheck.lastShift
        val nowMillis = System.currentTimeMillis()
        val context = LocalContext.current
        val lastSignInFormatted = lastShift?.let { com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(it.signInTimeMillis, driverSettings.timeFormatPref, context) } ?: "—"
        val lastSignOutFormatted = restCheck.lastSignOutTimeMillis?.let { com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(it, driverSettings.timeFormatPref, context) } ?: "—"
        val remaining14hOnLastShiftFormatted = remember(lastShift, nowMillis) {
            if (lastShift != null) {
                val elapsedSinceStartMillis = (nowMillis - lastShift.signInTimeMillis).coerceAtLeast(0L)
                val remMillis = (14L * 60 * 60 * 1000L - elapsedSinceStartMillis).coerceAtLeast(0L)
                val hrs = remMillis / (1000 * 60 * 60)
                val mins = (remMillis / (1000 * 60)) % 60
                "${hrs}h ${mins}m"
            } else {
                "0h 0m"
            }
        }

        AlertDialog(
            onDismissRequest = { showIncompleteRestWarningDialog = false },
            modifier = Modifier.testTag("incomplete_rest_warning_dialog"),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = WarningOrange,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = String.format(Locale.US, strings.incompleteRestDialogTitleFormat, requiredRestHours),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(WarningOrange.copy(alpha = 0.12f))
                            .border(1.dp, WarningOrange.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = String.format(Locale.US, strings.incompleteRestElapsedFormat, restCheck.formatOffDutyHours(strings)),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = WarningOrange
                            )
                            Text(
                                text = String.format(Locale.US, strings.incompleteRestRemainingFormat, restCheck.remainingRestFormatted, requiredRestHours),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (lastShift != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = strings.lastShiftSummaryTitle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AmberSafety500
                                )
                                Text(
                                    text = String.format(Locale.US, strings.lastShiftStartedSignedOutFormat, lastSignInFormatted, lastSignOutFormatted),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = String.format(Locale.US, strings.lastShiftRemaining14hFormat, remaining14hOnLastShiftFormatted),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldOnDuty
                                )
                            }
                        }
                    }

                    Text(
                        text = String.format(Locale.US, strings.incompleteRestPromptFormat, requiredRestHours, lastSignOutFormatted),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (lastShift != null) {
                        Button(
                            onClick = {
                                viewModel.continueLastShift()
                                showIncompleteRestWarningDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnDuty),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("continue_last_shift_button")
                        ) {
                            Text(
                                text = strings.continueLastShiftButton,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            showIncompleteRestWarningDialog = false
                            showSignInDialog = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("proceed_new_shift_anyway_button")
                        ) {
                        Text(
                            text = strings.proceedNewShiftAnywayButton,
                            fontWeight = FontWeight.Bold,
                            color = WarningOrange,
                            textAlign = TextAlign.Center
                        )
                    }

                    TextButton(
                        onClick = { showIncompleteRestWarningDialog = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cancel_incomplete_rest_dialog_button")
                    ) {
                        Text(
                            text = strings.cancelStayOffDutyButton,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        )
    }

    // Sign In Modal Dialog
    if (showSignInDialog) {
        SignInDialog(
            defaultBaseOfOperations = driverSettings.defaultBaseOfOperations,
            defaultTruckNumber = driverSettings.defaultTruckNumber,
            defaultTrailerNumber = driverSettings.defaultTrailerNumber,
            savedTrailers = driverSettings.getSavedTrailersList(),
            defaultStartOdometer = viewModel.getLastEndingOdometer(),
            restCheck = restCheck,
            driverSettings = driverSettings,
            onDismiss = { showSignInDialog = false },
            onConfirmSignIn = { baseOfOps, truck, trailer, odo, confirmed150, notes, saveTrailerToList ->
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU && !isNotificationGranted) {
                    permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
                viewModel.signIn(baseOfOps, truck, trailer, odo, confirmed150, notes)
                if (baseOfOps.isNotBlank()) {
                    viewModel.updateDefaultBaseOfOperations(baseOfOps)
                }
                if (saveTrailerToList && trailer.isNotBlank()) {
                    viewModel.saveTrailerToSettingsList(trailer)
                }
                showSignInDialog = false
            }
        )
    }

    // Sign Out Modal Dialog
    if (showSignOutDialog && activeShift != null) {
        val elapsedForSignOut by viewModel.elapsedShiftMillis.collectAsStateWithLifecycle()
        SignOutDialog(
            activeShift = activeShift!!,
            elapsedMillis = elapsedForSignOut,
            driverSettings = driverSettings,
            onDismiss = { showSignOutDialog = false },
            onConfirmSignOut = { endOdo, notes ->
                viewModel.signOut(endOdo, notes, replaceUserNotes = true)
                showSignOutDialog = false
            }
        )
    }

    // Manual Language or Country Dialogs when triggered from Dashboard header
    if (isSettingsLoaded) {
        if (showLanguageSelectionDialog) {
            LanguageSelectionDialog(
                initialLanguage = driverSettings.appLanguage,
                onConfirm = { selectedLang ->
                    viewModel.updateDriverSettings(
                        driverSettings.copy(
                            appLanguage = selectedLang,
                            hasPromptedLanguageSelection = true
                        )
                    )
                    showLanguageSelectionDialog = false
                },
                onDismiss = { showLanguageSelectionDialog = false }
            )
        } else if (showCountrySelectionDialog) {
            CountrySelectionDialog(
                initialCountry = driverSettings.countryMode,
                appLanguage = driverSettings.appLanguage,
                onConfirm = { selectedCountry ->
                    viewModel.setCountryMode(selectedCountry)
                    showCountrySelectionDialog = false
                },
                onDismiss = { showCountrySelectionDialog = false }
            )
        } else if (!driverSettings.hasPromptedInitialSetup) {
            com.danielsapps.airmile1337.ui.components.FirstLaunchSetupWizardDialog(
                currentSettings = driverSettings,
                onSaveSettings = { updated ->
                    viewModel.updateDriverSettings(updated)
                },
                onSkip = {
                    viewModel.updateDriverSettings(
                        driverSettings.copy(
                            hasPromptedLanguageSelection = true,
                            hasPromptedCountrySelection = true,
                            hasPromptedInitialSetup = true,
                            hasSeenAppFeatures = true
                        )
                    )
                },
                onAcquireGpsLocation = {
                    viewModel.acquireCurrentGpsLocation()
                }
            )
        }
    }

    // Quick Fuel Fill Dialog Popup
    if (showQuickFuelDialog) {
        val context = androidx.compose.ui.platform.LocalContext.current
        com.danielsapps.airmile1337.ui.components.FuelFillDialog(
            driverSettings = driverSettings,
            existingEntries = allFuelEntries,
            initialTruckNumber = activeShift?.truckNumber ?: driverSettings.defaultTruckNumber,
            onDismiss = { showQuickFuelDialog = false },
            onSave = { odo, qty, price, station, city, dateEpoch, metric, truck, notes ->
                viewModel.addFuelEntry(
                    odometer = odo,
                    quantity = qty,
                    pricePerUnit = price,
                    stationName = station,
                    cityState = city,
                    dateEpochDay = dateEpoch,
                    isMetric = metric,
                    truckNumber = truck,
                    notes = notes
                )
                showQuickFuelDialog = false
                android.widget.Toast.makeText(context, strings.fuelFillUpRecorded, android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Dismissal Acknowledgment Dialog
    if (showDismissDialog) {
        AlertDialog(
            onDismissRequest = {
                showDismissDialog = false
                dismissAcknowledgmentChecked = false
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = AmberSafety500)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.notificationDismissDialogTitle, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.notificationDismissDialogMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .clickable { dismissAcknowledgmentChecked = !dismissAcknowledgmentChecked }
                            .padding(8.dp)
                            .testTag("notification_dismiss_checkbox_row")
                    ) {
                        Checkbox(
                            checked = dismissAcknowledgmentChecked,
                            onCheckedChange = { dismissAcknowledgmentChecked = it },
                            colors = CheckboxDefaults.colors(checkedColor = AmberSafety500),
                            modifier = Modifier.testTag("notification_dismiss_checkbox")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.notificationDismissCheckbox,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissNotificationReminder()
                        showDismissDialog = false
                        dismissAcknowledgmentChecked = false
                    },
                    enabled = dismissAcknowledgmentChecked,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("confirm_dismiss_notification_button")
                ) {
                    Text(strings.notificationDismissConfirmButton, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showDismissDialog = false
                        dismissAcknowledgmentChecked = false
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("cancel_dismiss_notification_button")
                ) {
                    Text(strings.notificationDismissCancelButton)
                }
            }
        )
    }

    // View Details Dialog for Completed Trailer DVIR
    if (trailerDvirToView != null) {
        val dvir = trailerDvirToView!!
        AlertDialog(
            onDismissRequest = { trailerDvirToView = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = EmeraldOnDuty)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.dvirViewDetailsTitle, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${strings.dvirVehicleTypeLabel}: ${strings.dvirVehicleTypeTrailer} (${dvir.trailerNumber})",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = String.format(strings.dvirInspectionHeaderFormat, dvir.normalizedType),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = String.format(strings.dashboardGeofenceStatusFormat, if (dvir.isSatisfactory) strings.dashboardTrailerDvirStatusSatisfactory else strings.dashboardTrailerDvirStatusDefects),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (dvir.isSatisfactory) EmeraldOnDuty else ViolationRed
                    )
                    if (dvir.defectsSummary.isNotBlank()) {
                        Text(
                            text = String.format(strings.dashboardTrailerDvirDefectsLabelFormat, dvir.defectsSummary),
                            style = MaterialTheme.typography.bodySmall,
                            color = ViolationRed
                        )
                    }
                    Text(
                        text = String.format(strings.dashboardTrailerDvirSignatureLabelFormat, dvir.driverSignature.ifBlank { driverSettings.driverName }),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { trailerDvirToView = null },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("close_trailer_dvir_details_button")
                ) {
                    Text(strings.close, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Quick Form Dialog for Missing Trailer DVIR
    if (trailerForNewDvir != null) {
        val targetTrailer = trailerForNewDvir!!
        var selectedType by remember { mutableStateOf(DvirInspectionEntity.TYPE_PRE_TRIP) }
        var isSatisfactory by remember { mutableStateOf(true) }
        var defectsText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { trailerForNewDvir = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null, tint = AmberSafety500)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(String.format(strings.dashboardTrailerDvirTitleFormat, targetTrailer), fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = String.format(strings.dashboardTrailerDvirDescFormat, targetTrailer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { selectedType = DvirInspectionEntity.TYPE_PRE_TRIP },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedType == DvirInspectionEntity.TYPE_PRE_TRIP) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = strings.dashboardTrailerPreTripButton,
                                color = if (selectedType == DvirInspectionEntity.TYPE_PRE_TRIP) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Button(
                            onClick = { selectedType = DvirInspectionEntity.TYPE_POST_TRIP },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedType == DvirInspectionEntity.TYPE_POST_TRIP) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = strings.dashboardTrailerPostTripButton,
                                color = if (selectedType == DvirInspectionEntity.TYPE_POST_TRIP) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .clickable { isSatisfactory = !isSatisfactory }
                            .padding(8.dp)
                    ) {
                        Checkbox(
                            checked = isSatisfactory,
                            onCheckedChange = { isSatisfactory = it },
                            colors = CheckboxDefaults.colors(checkedColor = EmeraldOnDuty)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSatisfactory) strings.noDefectsFound else strings.defectsNoted,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = if (isSatisfactory) EmeraldOnDuty else ViolationRed
                        )
                    }

                    if (!isSatisfactory) {
                        OutlinedTextField(
                            value = defectsText,
                            onValueChange = { defectsText = it },
                            label = { Text(strings.defectsDescription) },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveDvir(
                            inspectionType = selectedType,
                            truckNumber = "",
                            trailerNumber = targetTrailer,
                            odometer = 0,
                            isSatisfactory = isSatisfactory,
                            defectsSummary = if (isSatisfactory) "" else defectsText,
                            failedItems = emptyList(),
                            driverSignature = driverSettings.driverName,
                            vehicleType = DvirInspectionEntity.VEHICLE_TRAILER
                        )
                        trailerForNewDvir = null
                        android.widget.Toast.makeText(context, strings.dvirTrailerPassedNotice, android.widget.Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnDuty),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("save_trailer_dvir_button")
                ) {
                    Text(strings.saveTrailerDvir, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { trailerForNewDvir = null },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Manual Edit Load Dialog
    if (showEditLoadDialog) {
        AlertDialog(
            onDismissRequest = { showEditLoadDialog = false },
            title = {
                Text(
                    text = strings.loadCounterEditTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.loadCounterEditPrompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = editLoadInput,
                        onValueChange = { if (it.all { ch -> ch.isDigit() }) editLoadInput = it },
                        label = { Text(strings.loadCounterUnit) },
                        placeholder = { Text("$currentShiftLoads") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shift_load_manual_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = editLoadInput.toIntOrNull() ?: currentShiftLoads
                        viewModel.setActiveShiftLoadCount(parsed, shiftDateEpochDay)
                        showEditLoadDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    modifier = Modifier.testTag("shift_load_manual_save")
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditLoadDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
}
}
