package com.danielsapps.airmile1337.ui.screens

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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.model.MiscEarningItem
import com.danielsapps.airmile1337.data.model.PayWeekRecordEntity
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.BlueTransit
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel
import com.danielsapps.airmile1337.util.AppLocalization
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaydayScreen(
    viewModel: ShortHaulViewModel,
    modifier: Modifier = Modifier
) {
    val driverSettings by viewModel.driverSettings.collectAsState()
    val allShifts by viewModel.allShifts.collectAsState()
    val strings = remember(driverSettings.appLanguage) {
        AppLocalization.getStrings(driverSettings.appLanguage)
    }

    var selectedPeriodOffset by remember { mutableIntStateOf(0) } // 0 = current, -1 = last, -2 = 2 weeks ago, etc.

    val periodStart = remember(selectedPeriodOffset, driverSettings) {
        viewModel.getPeriodStartDate(selectedPeriodOffset)
    }
    val weekStartEpochDay = periodStart.toEpochDay()

    val currentWeekRecord by viewModel.getPayWeekRecordFlow(weekStartEpochDay)
        .collectAsState(initial = null)

    val paySummary = remember(
        selectedPeriodOffset,
        allShifts,
        driverSettings,
        currentWeekRecord
    ) {
        viewModel.calculatePayPeriod(selectedPeriodOffset, currentWeekRecord)
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US) }
    val dayDateFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US) }

    // Dropdown for pay calculation mode
    var modeDropdownExpanded by remember { mutableStateOf(false) }

    // Misc Pay input states
    var miscTitleText by remember { mutableStateOf("") }
    var miscAmountText by remember { mutableStateOf("") }

    // Settings config states
    var hourlyRateText by remember(driverSettings) {
        mutableStateOf(if (driverSettings.hourlyPayRate > 0) String.format(Locale.US, "%.2f", driverSettings.hourlyPayRate) else "")
    }
    var dailyRateText by remember(driverSettings) {
        mutableStateOf(if (driverSettings.dailyPayRate > 0) String.format(Locale.US, "%.2f", driverSettings.dailyPayRate) else "")
    }
    var perLoadRateText by remember(driverSettings) {
        mutableStateOf(if (driverSettings.perLoadPayRate > 0) String.format(Locale.US, "%.2f", driverSettings.perLoadPayRate) else "")
    }
    var weeklyOtEnabled by remember(driverSettings) { mutableStateOf(driverSettings.weeklyOvertimeEnabled) }
    var weeklyThresholdText by remember(driverSettings) {
        mutableStateOf(String.format(Locale.US, "%.1f", driverSettings.weeklyOvertimeThresholdHours))
    }
    var otMultiplierText by remember(driverSettings) {
        mutableStateOf(String.format(Locale.US, "%.2f", driverSettings.overtimeMultiplier))
    }
    var dailyOtEnabled by remember(driverSettings) { mutableStateOf(driverSettings.dailyOvertimeEnabled) }
    var dailyThresholdText by remember(driverSettings) {
        mutableStateOf(String.format(Locale.US, "%.1f", driverSettings.dailyOvertimeThresholdHours))
    }
    var netPayEstimationEnabled by remember(driverSettings) { mutableStateOf(driverSettings.netPayEstimationEnabled) }
    var manualHosOverrideEnabled by remember(driverSettings) { mutableStateOf(driverSettings.manualHosOverrideEnabled) }
    var federalTaxRateText by remember(driverSettings) {
        mutableStateOf(if (driverSettings.federalTaxRatePercent > 0.0) String.format(Locale.US, "%.2f", driverSettings.federalTaxRatePercent) else "")
    }
    var stateProvinceTaxRateText by remember(driverSettings) {
        mutableStateOf(if (driverSettings.stateProvinceTaxRatePercent > 0.0) String.format(Locale.US, "%.2f", driverSettings.stateProvinceTaxRatePercent) else "")
    }
    var cityTaxRateText by remember(driverSettings) {
        mutableStateOf(if (driverSettings.cityTaxRatePercent > 0.0) String.format(Locale.US, "%.2f", driverSettings.cityTaxRatePercent) else "")
    }
    var taxRatesSavedMessage by remember { mutableStateOf<String?>(null) }
    var saveFeedbackMessage by remember { mutableStateOf<String?>(null) }
    var showPaySettingsSheet by rememberSaveable { mutableStateOf(false) }
    var showHidePayConfirmDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mode Selector Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pay_calculation_mode_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.payCalculationMethodTitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = modeDropdownExpanded,
                    onExpandedChange = { modeDropdownExpanded = it },
                    modifier = Modifier.fillMaxWidth().testTag("pay_mode_dropdown_box")
                ) {
                    val currentModeLabel = when (driverSettings.payCalculationMode) {
                        DriverSettingsEntity.PAY_MODE_DAILY -> "${strings.dailyPayTitle} (${strings.dailyPayDesc})"
                        DriverSettingsEntity.PAY_MODE_PER_LOAD -> "${strings.perLoadPayTitle} (${strings.perLoadPayDesc})"
                        else -> "${strings.hourlyPayTitle} (${strings.hourlyPayDesc})"
                    }

                    OutlinedTextField(
                        value = currentModeLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.selectPayMethod) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modeDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("pay_mode_dropdown_input")
                    )

                    ExposedDropdownMenu(
                        expanded = modeDropdownExpanded,
                        onDismissRequest = { modeDropdownExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(strings.hourlyPayTitle, fontWeight = FontWeight.Bold)
                                    Text(strings.hourlyPayDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            onClick = {
                                viewModel.updateDriverSettings(driverSettings.copy(payCalculationMode = DriverSettingsEntity.PAY_MODE_HOURLY))
                                modeDropdownExpanded = false
                            },
                            modifier = Modifier.testTag("select_pay_mode_hourly")
                        )
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(strings.dailyPayTitle, fontWeight = FontWeight.Bold)
                                    Text(strings.dailyPayDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            onClick = {
                                viewModel.updateDriverSettings(driverSettings.copy(payCalculationMode = DriverSettingsEntity.PAY_MODE_DAILY))
                                modeDropdownExpanded = false
                            },
                            modifier = Modifier.testTag("select_pay_mode_daily")
                        )
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(strings.perLoadPayTitle, fontWeight = FontWeight.Bold)
                                    Text(strings.perLoadPayDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            onClick = {
                                viewModel.updateDriverSettings(driverSettings.copy(payCalculationMode = DriverSettingsEntity.PAY_MODE_PER_LOAD))
                                modeDropdownExpanded = false
                            },
                            modifier = Modifier.testTag("select_pay_mode_per_load")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                OutlinedButton(
                    onClick = { showPaySettingsSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("configure_pay_settings_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.paySettingsButton,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Hero Pay Period Summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("payday_hero_summary_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header & Week Range
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = strings.paydayHeroTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val rangeLabel = "${paySummary.startDate.format(dateFormatter)} — ${paySummary.endDate.format(dateFormatter)}"
                    Text(
                        text = rangeLabel,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Dedicated Unclipped Week Stepper Controls
                val weekLabel = when {
                    selectedPeriodOffset == 0 -> strings.payWeekCurrent
                    selectedPeriodOffset == -1 -> strings.payWeekOneAgo
                    selectedPeriodOffset < -1 -> String.format(strings.payWeeksAgo, -selectedPeriodOffset)
                    selectedPeriodOffset == 1 -> strings.payWeekOneAhead
                    else -> String.format(strings.payWeeksAhead, selectedPeriodOffset)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { selectedPeriodOffset -= 1 },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pay_prev_week_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.paydayPreviousWeek,
                            tint = AmberSafety500,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = weekLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center,
                        color = AmberSafety500,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                    )

                    IconButton(
                        onClick = { selectedPeriodOffset += 1 },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("pay_next_week_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = strings.payWeekOneAhead,
                            tint = AmberSafety500,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Quick Week Switcher Buttons (Horizontal scroll to allow full text without 1-letter wrapping)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        0 to strings.payWeekCurrent,
                        -1 to strings.payWeekOneAgo,
                        -2 to String.format(strings.payWeeksAgo, 2)
                    ).forEach { (offset, label) ->
                        val isSelected = selectedPeriodOffset == offset
                        Button(
                            onClick = { selectedPeriodOffset = offset },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                // Total Estimated Earnings Banner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.paydayEstimatedGross,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(Locale.US, "$%.2f", paySummary.totalGrossPay),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = AmberSafety500
                        )
                    }

                    // Mode indicator badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AmberSafety500.copy(alpha = 0.15f))
                            .border(1.dp, AmberSafety500, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        val badgeText = when (driverSettings.payCalculationMode) {
                            DriverSettingsEntity.PAY_MODE_DAILY -> String.format(Locale.US, strings.paySummaryDaysWorkedFormat, paySummary.daysWorked)
                            DriverSettingsEntity.PAY_MODE_PER_LOAD -> String.format(Locale.US, strings.paySummaryTotalLoadsFormat, paySummary.totalLoads)
                            else -> if (driverSettings.manualHosOverrideEnabled) {
                                String.format(Locale.US, strings.paySummaryManualHoursFormat, paySummary.totalDutyHours)
                            } else {
                                String.format(Locale.US, strings.paySummaryTotalHoursFormat, paySummary.totalDutyHours)
                            }
                        }
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AmberSafety500
                        )
                    }
                }

                // Sub-breakdown: Base Earnings + Misc (Stacked to avoid horizontal compression)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val baseDetail = when (driverSettings.payCalculationMode) {
                        DriverSettingsEntity.PAY_MODE_DAILY -> String.format(Locale.US, strings.payBreakdownDailyCalcFormat, paySummary.daysWorked, paySummary.dailyRate, paySummary.dailyEarnings)
                        DriverSettingsEntity.PAY_MODE_PER_LOAD -> String.format(Locale.US, strings.payBreakdownLoadCalcFormat, paySummary.totalLoads, paySummary.perLoadRate, paySummary.loadEarnings)
                        else -> String.format(Locale.US, strings.payBreakdownHourlyCalcFormat, paySummary.regularPay, paySummary.overtimePay)
                    }
                    Text(
                        text = baseDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (paySummary.miscEarningsTotal > 0.0) {
                        Text(
                            text = String.format(Locale.US, strings.payMiscHolidaySummaryFormat, paySummary.miscEarningsTotal),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldOnDuty
                        )
                    }
                }

                if (paySummary.netPayEstimationEnabled) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(EmeraldOnDuty.copy(alpha = 0.12f))
                            .border(1.dp, EmeraldOnDuty.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.estimatedNetPayLabel.uppercase(Locale.US),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldOnDuty
                            )
                            Text(
                                text = String.format(Locale.US, "$%.2f", paySummary.estimatedNetPay),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = EmeraldOnDuty
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = String.format(Locale.US, strings.payEstTaxesDeductionFormat, paySummary.totalEstimatedTaxes),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error
                            )
                            val taxPctTotal = paySummary.federalTaxRatePercent + paySummary.stateProvinceTaxRatePercent + paySummary.cityTaxRatePercent
                            Text(
                                text = String.format(Locale.US, strings.payCombinedTaxRateFormat, taxPctTotal),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Mode Specific Day-by-Day Section
        when (driverSettings.payCalculationMode) {
            DriverSettingsEntity.PAY_MODE_DAILY -> {
                DailyPayWeekSection(
                    periodStart = periodStart,
                    dayDateFormatter = dayDateFormatter,
                    currentWeekRecord = currentWeekRecord,
                    dailyRate = driverSettings.dailyPayRate,
                    shifts = allShifts,
                    onToggleDayWorked = { dayIndex, worked ->
                        viewModel.toggleDayWorked(weekStartEpochDay, dayIndex, worked)
                    },
                    strings = strings
                )
            }
            DriverSettingsEntity.PAY_MODE_PER_LOAD -> {
                PerLoadPayWeekSection(
                    periodStart = periodStart,
                    dayDateFormatter = dayDateFormatter,
                    currentWeekRecord = currentWeekRecord,
                    perLoadRate = driverSettings.perLoadPayRate,
                    onUpdateLoadCount = { dayIndex, count ->
                        viewModel.setDayLoadCount(weekStartEpochDay, dayIndex, count)
                    },
                    strings = strings
                )
            }
            else -> {
                HourlyPayWeekSection(
                    periodStart = periodStart,
                    paySummary = paySummary,
                    dayDateFormatter = dayDateFormatter,
                    currentWeekRecord = currentWeekRecord,
                    manualHosOverrideEnabled = driverSettings.manualHosOverrideEnabled,
                    onUpdateManualHours = { dayIndex, hours ->
                        viewModel.setDayManualHours(weekStartEpochDay, dayIndex, hours)
                    },
                    strings = strings
                )
            }
        }

        // Holiday / Miscellaneous Pay Card
        HolidayMiscPayCard(
            currentWeekRecord = currentWeekRecord,
            titleText = miscTitleText,
            amountText = miscAmountText,
            onTitleChange = { miscTitleText = it },
            onAmountChange = { miscAmountText = it },
            onAddMisc = {
                val amt = miscAmountText.toDoubleOrNull() ?: 0.0
                if (miscTitleText.isNotBlank() && amt > 0.0) {
                    viewModel.addMiscEarning(weekStartEpochDay, miscTitleText, amt)
                    miscTitleText = ""
                    miscAmountText = ""
                }
            },
            onDeleteMisc = { id ->
                viewModel.removeMiscEarning(weekStartEpochDay, id)
            },
            strings = strings
        )

        // Net Pay Estimation Section
        NetPayEstimationCard(
            netPayEnabled = netPayEstimationEnabled,
            onNetPayEnabledChange = { enabled ->
                netPayEstimationEnabled = enabled
                taxRatesSavedMessage = null
                val fedRate = federalTaxRateText.toDoubleOrNull() ?: driverSettings.federalTaxRatePercent
                val stateRate = stateProvinceTaxRateText.toDoubleOrNull() ?: driverSettings.stateProvinceTaxRatePercent
                val cityRate = cityTaxRateText.toDoubleOrNull() ?: driverSettings.cityTaxRatePercent
                viewModel.updateNetPayEstimationSettings(enabled, fedRate, stateRate, cityRate)
            },
            federalTaxRateText = federalTaxRateText,
            onFederalTaxRateChange = {
                federalTaxRateText = it
                taxRatesSavedMessage = null
            },
            stateProvinceTaxRateText = stateProvinceTaxRateText,
            onStateProvinceTaxRateChange = {
                stateProvinceTaxRateText = it
                taxRatesSavedMessage = null
            },
            cityTaxRateText = cityTaxRateText,
            onCityTaxRateChange = {
                cityTaxRateText = it
                taxRatesSavedMessage = null
            },
            onSaveTaxRates = {
                val fedRate = federalTaxRateText.toDoubleOrNull() ?: 0.0
                val stateRate = stateProvinceTaxRateText.toDoubleOrNull() ?: 0.0
                val cityRate = cityTaxRateText.toDoubleOrNull() ?: 0.0
                viewModel.updateNetPayEstimationSettings(netPayEstimationEnabled, fedRate, stateRate, cityRate)
                taxRatesSavedMessage = strings.taxRatesSavedFeedback
            },
            taxRatesSavedMessage = taxRatesSavedMessage,
            paySummary = paySummary,
            strings = strings
        )

        // Option to hide pay tab within the tab at the very bottom
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hide_pay_tab_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.hidePayTabButton,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.hidePayTabCardSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = { showHidePayConfirmDialog = true },
                    modifier = Modifier.testTag("hide_pay_tab_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(imageVector = Icons.Default.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = strings.hideConfirmButton, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Modal Bottom Sheet for Pay & Overtime Configuration
    if (showPaySettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPaySettingsSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Payments, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.paySettingsSheetTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { showPaySettingsSheet = false }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = strings.hideCancelButton)
                    }
                }

                // Rate Inputs for Hourly, Daily, and Per Load
                OutlinedTextField(
                    value = hourlyRateText,
                    onValueChange = {
                        hourlyRateText = it
                        saveFeedbackMessage = null
                    },
                    label = { Text(strings.paydayHourlyRateLabel) },
                    placeholder = { Text(strings.paydayHourlyRatePlaceholderText) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth().testTag("input_hourly_pay_rate"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = dailyRateText,
                        onValueChange = {
                            dailyRateText = it
                            saveFeedbackMessage = null
                        },
                        label = { Text(strings.dailyPayRateLabel) },
                        placeholder = { Text(strings.paydayFlatDayRatePlaceholder) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f).testTag("input_daily_pay_rate"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = perLoadRateText,
                        onValueChange = {
                            perLoadRateText = it
                            saveFeedbackMessage = null
                        },
                        label = { Text(strings.perLoadRateLabel) },
                        placeholder = { Text(strings.paydayPerDiemPlaceholder) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f).testTag("input_per_load_rate"),
                        singleLine = true
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                // Overtime Configuration (Applicable in Hourly mode)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.paydayWeeklyOtTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(strings.paydayWeeklyOtSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = weeklyOtEnabled,
                        onCheckedChange = {
                            weeklyOtEnabled = it
                            saveFeedbackMessage = null
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldOnDuty,
                            checkedBorderColor = EmeraldOnDuty,
                            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = otMultiplierText,
                        onValueChange = {
                            otMultiplierText = it
                            saveFeedbackMessage = null
                        },
                        label = { Text(strings.paydayOtMultiplierLabel) },
                        placeholder = { Text(strings.paydayDefaultOtMultiplierPlaceholder) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f).testTag("input_ot_multiplier"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = weeklyThresholdText,
                        onValueChange = {
                            weeklyThresholdText = it
                            saveFeedbackMessage = null
                        },
                        label = { Text(strings.paydayWeeklyThresholdLabel) },
                        placeholder = { Text(strings.paydayDefaultWeeklyHoursPlaceholder) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Daily Overtime Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.paydayDailyOtTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(strings.paydayDailyOtSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = dailyOtEnabled,
                        onCheckedChange = {
                            dailyOtEnabled = it
                            saveFeedbackMessage = null
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldOnDuty,
                            checkedBorderColor = EmeraldOnDuty,
                            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }

                if (dailyOtEnabled) {
                    OutlinedTextField(
                        value = dailyThresholdText,
                        onValueChange = {
                            dailyThresholdText = it
                            saveFeedbackMessage = null
                        },
                        label = { Text(strings.paydayDailyThresholdLabel) },
                        placeholder = { Text(strings.paydayDefaultDailyHoursPlaceholder) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                // Override HOS Hours (Manual Entry) Toggle in same spot as Overtime settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.manualHosOverrideTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(strings.manualHosOverrideSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = manualHosOverrideEnabled,
                        onCheckedChange = {
                            manualHosOverrideEnabled = it
                            saveFeedbackMessage = null
                        },
                        modifier = Modifier.testTag("toggle_manual_hos_override_sheet"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldOnDuty,
                            checkedBorderColor = EmeraldOnDuty,
                            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                // Net Pay Estimation Section in Settings Sheet
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.netPayEstimationTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(strings.netPayEstimationSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = netPayEstimationEnabled,
                        onCheckedChange = {
                            netPayEstimationEnabled = it
                            saveFeedbackMessage = null
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldOnDuty,
                            checkedBorderColor = EmeraldOnDuty,
                            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }

                // Disclaimer Note at Top of estimation options
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = strings.netPayEstimationDisclaimer,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (netPayEstimationEnabled) {
                    OutlinedTextField(
                        value = federalTaxRateText,
                        onValueChange = {
                            federalTaxRateText = it
                            saveFeedbackMessage = null
                        },
                        label = { Text(strings.federalTaxRateLabel) },
                        placeholder = { Text(strings.federalTaxRatePlaceholder) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = stateProvinceTaxRateText,
                            onValueChange = {
                                stateProvinceTaxRateText = it
                                saveFeedbackMessage = null
                            },
                            label = { Text(strings.stateProvinceTaxRateLabel) },
                            placeholder = { Text(strings.stateProvinceTaxRatePlaceholder) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = cityTaxRateText,
                            onValueChange = {
                                cityTaxRateText = it
                                saveFeedbackMessage = null
                            },
                            label = { Text(strings.cityTaxRateLabel) },
                            placeholder = { Text(strings.cityTaxRatePlaceholder) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                // Save Payday Settings Button
                Button(
                    onClick = {
                        val hRate = hourlyRateText.toDoubleOrNull() ?: driverSettings.hourlyPayRate
                        val dRate = dailyRateText.toDoubleOrNull() ?: driverSettings.dailyPayRate
                        val lRate = perLoadRateText.toDoubleOrNull() ?: driverSettings.perLoadPayRate
                        val multiplier = otMultiplierText.toDoubleOrNull() ?: 1.5
                        val weeklyThresh = weeklyThresholdText.toDoubleOrNull() ?: 40.0
                        val dailyThresh = dailyThresholdText.toDoubleOrNull() ?: 8.0
                        val fedRate = federalTaxRateText.toDoubleOrNull() ?: driverSettings.federalTaxRatePercent
                        val stateRate = stateProvinceTaxRateText.toDoubleOrNull() ?: driverSettings.stateProvinceTaxRatePercent
                        val cityRate = cityTaxRateText.toDoubleOrNull() ?: driverSettings.cityTaxRatePercent

                        viewModel.updateDriverSettings(
                            driverSettings.copy(
                                hourlyPayRate = hRate,
                                dailyPayRate = dRate,
                                perLoadPayRate = lRate,
                                weeklyOvertimeEnabled = weeklyOtEnabled,
                                weeklyOvertimeThresholdHours = weeklyThresh,
                                overtimeMultiplier = multiplier,
                                dailyOvertimeEnabled = dailyOtEnabled,
                                dailyOvertimeThresholdHours = dailyThresh,
                                netPayEstimationEnabled = netPayEstimationEnabled,
                                federalTaxRatePercent = fedRate,
                                stateProvinceTaxRatePercent = stateRate,
                                cityTaxRatePercent = cityRate,
                                manualHosOverrideEnabled = manualHosOverrideEnabled
                            )
                        )
                        saveFeedbackMessage = strings.paydaySavedFeedback
                        showPaySettingsSheet = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("save_payday_settings_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.paydaySaveButton,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                if (saveFeedbackMessage != null) {
                    Text(
                        text = saveFeedbackMessage!!,
                        color = EmeraldOnDuty,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }

    // Confirmation Dialog for Hiding the Pay Tab
    if (showHidePayConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showHidePayConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.VisibilityOff,
                    contentDescription = null,
                    tint = AmberSafety500,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = strings.hidePayTabDialogTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = strings.hidePayTabDialogMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showHidePayConfirmDialog = false
                        viewModel.updateDriverSettings(driverSettings.copy(showPayTab = false))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    modifier = Modifier.testTag("confirm_hide_pay_tab_button")
                ) {
                    Text(
                        text = strings.hideConfirmButton,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showHidePayConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_hide_pay_tab_button")
                ) {
                    Text(strings.hideCancelButton)
                }
            }
        )
    }
}

/**
 * Daily Pay Mode: Shows checkmarks for days worked for each day of the week with dates.
 */
@Composable
private fun DailyPayWeekSection(
    periodStart: LocalDate,
    dayDateFormatter: DateTimeFormatter,
    currentWeekRecord: PayWeekRecordEntity?,
    dailyRate: Double,
    shifts: List<com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity>,
    onToggleDayWorked: (dayIndex: Int, worked: Boolean) -> Unit,
    strings: com.danielsapps.airmile1337.util.AppStrings
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_pay_week_card"),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.payDaysWorkedDailyPayTitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = AmberSafety500
                )
                Text(
                    text = String.format(Locale.US, strings.payRatePerDayFormat, dailyRate),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = strings.payDaysWorkedInstruction,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            for (dayIndex in 0..6) {
                val dayDate = periodStart.plusDays(dayIndex.toLong())
                val hasShiftRecorded = shifts.any { it.dateEpochDay == dayDate.toEpochDay() && !it.isOffDutyShift() }

                // If record exists, use mask, else fallback to whether shift was recorded
                val isWorked = if (currentWeekRecord != null && currentWeekRecord.daysWorkedMask > 0) {
                    currentWeekRecord.isDayWorked(dayIndex)
                } else {
                    hasShiftRecorded
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleDayWorked(dayIndex, !isWorked) }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isWorked,
                            onCheckedChange = { onToggleDayWorked(dayIndex, it) },
                            colors = CheckboxDefaults.colors(checkedColor = AmberSafety500),
                            modifier = Modifier.testTag("day_worked_checkbox_$dayIndex")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = dayDate.format(dayDateFormatter),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            if (hasShiftRecorded) {
                                Text(
                                    text = strings.payShiftLoggedInAppBadge,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = EmeraldOnDuty
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isWorked) {
                            String.format(Locale.US, "+$%.2f", dailyRate)
                        } else {
                            strings.statusOffDuty
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isWorked) EmeraldOnDuty else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

/**
 * Per Load Pay Mode: Shows + and - tallies by each day and a box to manually change the number.
 */
@Composable
private fun PerLoadPayWeekSection(
    periodStart: LocalDate,
    dayDateFormatter: DateTimeFormatter,
    currentWeekRecord: PayWeekRecordEntity?,
    perLoadRate: Double,
    onUpdateLoadCount: (dayIndex: Int, count: Int) -> Unit,
    strings: com.danielsapps.airmile1337.util.AppStrings
) {
    val loadCounts = remember(currentWeekRecord) {
        currentWeekRecord?.getLoadCounts() ?: List(7) { 0 }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("per_load_pay_week_card"),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.payDeliveredLoadsTitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = AmberSafety500
                )
                Text(
                    text = String.format(Locale.US, strings.payRatePerLoadFormat, perLoadRate),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = strings.payDeliveredLoadsInstruction,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            for (dayIndex in 0..6) {
                val dayDate = periodStart.plusDays(dayIndex.toLong())
                val count = loadCounts.getOrElse(dayIndex) { 0 }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dayDate.format(dayDateFormatter),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = String.format(Locale.US, strings.payDayLoadTotalFormat, count * perLoadRate),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Stepper: [-] [box] [+]
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { onUpdateLoadCount(dayIndex, maxOf(0, count - 1)) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .testTag("load_decrement_$dayIndex")
                        ) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = strings.decreaseDesc, modifier = Modifier.size(16.dp))
                        }

                        // Manual Edit text field for loads
                        var localText by remember(count) { mutableStateOf(count.toString()) }
                        OutlinedTextField(
                            value = localText,
                            onValueChange = { input ->
                                localText = input.filter { it.isDigit() }
                                val parsed = localText.toIntOrNull() ?: 0
                                onUpdateLoadCount(dayIndex, parsed)
                            },
                            modifier = Modifier
                                .width(56.dp)
                                .height(46.dp)
                                .testTag("load_input_$dayIndex"),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        IconButton(
                            onClick = { onUpdateLoadCount(dayIndex, count + 1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(6.dp))
                                .background(AmberSafety500)
                                .testTag("load_increment_$dayIndex")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = strings.increaseDesc, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Hourly Pay Mode: Shows shift breakdown or manual hours input boxes for each day of the week.
 */
@Composable
private fun HourlyPayWeekSection(
    periodStart: LocalDate,
    paySummary: com.danielsapps.airmile1337.ui.viewmodel.PayPeriodSummary,
    dayDateFormatter: DateTimeFormatter,
    currentWeekRecord: PayWeekRecordEntity?,
    manualHosOverrideEnabled: Boolean,
    onUpdateManualHours: (dayIndex: Int, hours: Double) -> Unit,
    strings: com.danielsapps.airmile1337.util.AppStrings
) {
    val manualHours = remember(currentWeekRecord) {
        currentWeekRecord?.getManualHours() ?: List(7) { 0.0 }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hourly_pay_week_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (manualHosOverrideEnabled) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (manualHosOverrideEnabled) strings.manualHoursSectionTitle else strings.payLoggedShiftsThisWeekTitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                    color = AmberSafety500
                )
                Text(
                    text = String.format(Locale.US, strings.payRatePerHourFormat, paySummary.hourlyRate),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (manualHosOverrideEnabled) {
                Text(
                    text = strings.manualHoursSectionSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                for (dayIndex in 0..6) {
                    val dayDate = periodStart.plusDays(dayIndex.toLong())
                    val currentVal = manualHours.getOrElse(dayIndex) { 0.0 }
                    val detail = paySummary.shiftDetails.find { it.date == dayDate } ?: paySummary.shiftDetails.getOrNull(dayIndex)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dayDate.format(dayDateFormatter),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            if (detail != null && currentVal > 0.0) {
                                Text(
                                    text = String.format(Locale.US, strings.payManualDayBreakdownFormat, detail.regularHours, detail.dailyOvertimeHours, detail.payAmount),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = EmeraldOnDuty
                                )
                            } else {
                                Text(
                                    text = "0.0 ${strings.manualHoursInputLabel}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Input box for hours worked each day
                        var textVal by remember(currentVal) {
                            mutableStateOf(if (currentVal > 0.0) String.format(Locale.US, "%.1f", currentVal) else "")
                        }
                        OutlinedTextField(
                            value = textVal,
                            onValueChange = { input ->
                                textVal = input
                                val parsed = input.toDoubleOrNull() ?: 0.0
                                onUpdateManualHours(dayIndex, parsed.coerceIn(0.0, 24.0))
                            },
                            placeholder = { Text(strings.manualHoursPlaceholder, style = MaterialTheme.typography.bodySmall) },
                            modifier = Modifier
                                .width(78.dp)
                                .height(48.dp)
                                .testTag("manual_hours_input_$dayIndex"),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }
                }
            } else {
                if (paySummary.shiftDetails.isEmpty()) {
                    Text(
                        text = strings.payNoDutyShiftsInWeekMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    for (detail in paySummary.shiftDetails) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = detail.date.format(dayDateFormatter),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = String.format(Locale.US, strings.payLoggedShiftBreakdownFormat, detail.shiftHours, detail.regularHours, detail.dailyOvertimeHours),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = String.format(Locale.US, "$%.2f", detail.payAmount),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldOnDuty
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Holiday & Miscellaneous Pay Card:
 * Driver can input multiple miscellaneous earnings for the week (e.g. Labor Day, Detention, Safety Bonus).
 */
@Composable
private fun HolidayMiscPayCard(
    currentWeekRecord: PayWeekRecordEntity?,
    titleText: String,
    amountText: String,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onAddMisc: () -> Unit,
    onDeleteMisc: (id: String) -> Unit,
    strings: com.danielsapps.airmile1337.util.AppStrings
) {
    val miscList = remember(currentWeekRecord) {
        currentWeekRecord?.getMiscEarnings() ?: emptyList()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("holiday_misc_pay_card"),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AttachMoney,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.payHolidayMiscTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = AmberSafety500
                    )
                }

                val totalMisc = miscList.sumOf { it.amount }
                if (totalMisc > 0.0) {
                    Text(
                        text = String.format(Locale.US, "+$%.2f", totalMisc),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldOnDuty
                        )
                    )
                }
            }

            Text(
                text = strings.payHolidayMiscInstruction,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Existing itemized list
            if (miscList.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (item in miscList) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = String.format(Locale.US, "$%.2f", item.amount),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldOnDuty
                                )
                            }
                            IconButton(
                                onClick = { onDeleteMisc(item.id) },
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_misc_earning_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = strings.delete,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Add new miscellaneous earnings row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = titleText,
                    onValueChange = onTitleChange,
                    label = { Text(strings.reasonOrNameLabel) },
                    placeholder = { Text(strings.paydayHolidayNamePlaceholder) },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f).testTag("misc_pay_title_input")
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = onAmountChange,
                    label = { Text(strings.amountDollarsLabel) },
                    placeholder = { Text(strings.paydayHolidayAmountPlaceholder) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("misc_pay_amount_input")
                )

                Button(
                    onClick = onAddMisc,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("add_misc_earning_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.addButtonLabel, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun NetPayEstimationCard(
    netPayEnabled: Boolean,
    onNetPayEnabledChange: (Boolean) -> Unit,
    federalTaxRateText: String,
    onFederalTaxRateChange: (String) -> Unit,
    stateProvinceTaxRateText: String,
    onStateProvinceTaxRateChange: (String) -> Unit,
    cityTaxRateText: String,
    onCityTaxRateChange: (String) -> Unit,
    onSaveTaxRates: () -> Unit,
    taxRatesSavedMessage: String?,
    paySummary: com.danielsapps.airmile1337.ui.viewmodel.PayPeriodSummary,
    strings: com.danielsapps.airmile1337.util.AppStrings
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("net_pay_estimation_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(EmeraldOnDuty))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Note at TOP of estimation section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(AmberSafety500.copy(alpha = 0.12f))
                    .border(1.dp, AmberSafety500.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(10.dp)
                    .testTag("net_pay_estimation_disclaimer_box")
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier
                            .size(18.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.netPayEstimationDisclaimer,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Header with toggle switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.netPayEstimationTitle.uppercase(Locale.US),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = EmeraldOnDuty
                    )
                    Text(
                        text = strings.netPayEstimationSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = netPayEnabled,
                    onCheckedChange = onNetPayEnabledChange,
                    modifier = Modifier.testTag("toggle_net_pay_estimation"),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = EmeraldOnDuty,
                        checkedBorderColor = EmeraldOnDuty,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }

            if (netPayEnabled) {
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                // Tax rate input fields: Federal, State/Province, City
                Text(
                    text = strings.payEnterTaxRatesTitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = federalTaxRateText,
                    onValueChange = onFederalTaxRateChange,
                    label = { Text(strings.federalTaxRateLabel) },
                    placeholder = { Text(strings.federalTaxRatePlaceholder) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_federal_tax_rate"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = stateProvinceTaxRateText,
                        onValueChange = onStateProvinceTaxRateChange,
                        label = { Text(strings.stateProvinceTaxRateLabel) },
                        placeholder = { Text(strings.stateProvinceTaxRatePlaceholder) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_state_province_tax_rate"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = cityTaxRateText,
                        onValueChange = onCityTaxRateChange,
                        label = { Text(strings.cityTaxRateLabel) },
                        placeholder = { Text(strings.cityTaxRatePlaceholder) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_city_tax_rate"),
                        singleLine = true
                    )
                }

                Button(
                    onClick = onSaveTaxRates,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnDuty),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("save_tax_rates_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.saveTaxRatesButton,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                if (taxRatesSavedMessage != null) {
                    Text(
                        text = taxRatesSavedMessage,
                        color = EmeraldOnDuty,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                // Live Breakdown Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.payGrossEarningsLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(Locale.US, "$%.2f", paySummary.totalGrossPay),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (paySummary.federalTaxRatePercent > 0.0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.estimatedFederalTaxLabel} (${String.format(Locale.US, "%.2f", paySummary.federalTaxRatePercent)}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.US, "-$%.2f", paySummary.estimatedFederalTax),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    if (paySummary.stateProvinceTaxRatePercent > 0.0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.estimatedStateProvinceTaxLabel} (${String.format(Locale.US, "%.2f", paySummary.stateProvinceTaxRatePercent)}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.US, "-$%.2f", paySummary.estimatedStateProvinceTax),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    if (paySummary.cityTaxRatePercent > 0.0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.estimatedCityTaxLabel} (${String.format(Locale.US, "%.2f", paySummary.cityTaxRatePercent)}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.US, "-$%.2f", paySummary.estimatedCityTax),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.estimatedNetPayLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldOnDuty
                        )
                        Text(
                            text = String.format(Locale.US, "$%.2f", paySummary.estimatedNetPay),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = EmeraldOnDuty
                        )
                    }
                }
            } else {
                Text(
                    text = strings.netPayEstimationCardNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
