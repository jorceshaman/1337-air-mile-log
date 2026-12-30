package com.danielsapps.airmile1337.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.danielsapps.airmile1337.data.db.ShortHaulDatabase
import com.danielsapps.airmile1337.data.model.CarrierProfile
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.model.DvirInspectionEntity
import com.danielsapps.airmile1337.data.model.FuelEntryEntity
import com.danielsapps.airmile1337.data.model.MiscEarningItem
import com.danielsapps.airmile1337.data.model.PayWeekRecordEntity
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import com.danielsapps.airmile1337.data.repository.Preceding7DaysSummary
import com.danielsapps.airmile1337.data.repository.RestComplianceCheck
import com.danielsapps.airmile1337.data.repository.ShortHaulRepository
import com.danielsapps.airmile1337.util.DutyNotificationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

enum class ShiftComplianceState {
    OFF_DUTY,
    COMPLIANT_NORMAL,  // > 2 hours remaining
    COMPLIANT_WARNING, // 1 to 2 hours remaining
    COMPLIANT_URGENT,  // < 1 hour remaining
    EXCEEDED_VIOLATION // >= 14 hours elapsed
}

data class ShiftPayDetail(
    val date: LocalDate,
    val shift: ShortHaulShiftEntity,
    val shiftHours: Double,
    val regularHours: Double,
    val dailyOvertimeHours: Double,
    val payAmount: Double
)

data class PayPeriodSummary(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val startDateFormatted: String,
    val endDateFormatted: String,
    val totalOnDutyMinutes: Int,
    val totalDutyHours: Double,
    val regularHours: Double,
    val regularPay: Double,
    val weeklyOvertimeHours: Double,
    val dailyOvertimeHours: Double,
    val totalOvertimeHours: Double,
    val overtimePay: Double,
    val hourlyRate: Double,
    val totalGrossPay: Double,
    val grossPay: Double,
    val shiftDetails: List<ShiftPayDetail>,
    val calculationMode: String = "HOURLY",
    val dailyRate: Double = 0.0,
    val daysWorked: Int = 0,
    val dailyEarnings: Double = 0.0,
    val perLoadRate: Double = 0.0,
    val totalLoads: Int = 0,
    val loadEarnings: Double = 0.0,
    val miscEarningsTotal: Double = 0.0,
    val netPayEstimationEnabled: Boolean = false,
    val federalTaxRatePercent: Double = 0.0,
    val stateProvinceTaxRatePercent: Double = 0.0,
    val cityTaxRatePercent: Double = 0.0,
    val estimatedFederalTax: Double = 0.0,
    val estimatedStateProvinceTax: Double = 0.0,
    val estimatedCityTax: Double = 0.0,
    val totalEstimatedTaxes: Double = 0.0,
    val estimatedNetPay: Double = 0.0,
    val manualHosOverrideEnabled: Boolean = false,
    val manualDailyHours: List<Double> = emptyList()
)


class ShortHaulViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ShortHaulRepository

    val activeShift: StateFlow<ShortHaulShiftEntity?>
    val allShifts: StateFlow<List<ShortHaulShiftEntity>>
    val allDvirs: StateFlow<List<DvirInspectionEntity>>
    val allFuelEntries: StateFlow<List<FuelEntryEntity>>
    val allDriverProfiles: StateFlow<List<DriverSettingsEntity>>
    val activeProfileId: StateFlow<Int>

    private val _driverSettings = MutableStateFlow(DriverSettingsEntity())
    val driverSettings: StateFlow<DriverSettingsEntity> = _driverSettings.asStateFlow()

    private val _isSettingsLoaded = MutableStateFlow(false)
    val isSettingsLoaded: StateFlow<Boolean> = _isSettingsLoaded.asStateFlow()

    private val _restCompliance = MutableStateFlow(
        RestComplianceCheck(compliant = true, offDutyMinutes = 600, lastSignOutTimeMillis = null)
    )
    val restCompliance: StateFlow<RestComplianceCheck> = _restCompliance.asStateFlow()

    private val _preceding7Days = MutableStateFlow(
        Preceding7DaysSummary(totalMinutes = 0, daysCount = 0, shifts = emptyList())
    )
    val preceding7Days: StateFlow<Preceding7DaysSummary> = _preceding7Days.asStateFlow()

    // 14-Hour Countdown and Elapsed Time ticker (plus 16-Hour elapsed window for Canada)
    private val _elapsedShiftMillis = MutableStateFlow(0L)
    val elapsedShiftMillis: StateFlow<Long> = _elapsedShiftMillis.asStateFlow()

    private val _remaining14hMillis = MutableStateFlow(14 * 60 * 60 * 1000L)
    val remaining14hMillis: StateFlow<Long> = _remaining14hMillis.asStateFlow()

    private val _remaining16hWindowMillis = MutableStateFlow(16 * 60 * 60 * 1000L)
    val remaining16hWindowMillis: StateFlow<Long> = _remaining16hWindowMillis.asStateFlow()

    private val _complianceState = MutableStateFlow(ShiftComplianceState.OFF_DUTY)
    val complianceState: StateFlow<ShiftComplianceState> = _complianceState.asStateFlow()

    // Background Database Auto-Save State (crash / battery depletion protection)
    private val _lastAutoSaveMillis = MutableStateFlow(0L)
    val lastAutoSaveMillis: StateFlow<Long> = _lastAutoSaveMillis.asStateFlow()

    private val _isAutoSaving = MutableStateFlow(false)
    val isAutoSaving: StateFlow<Boolean> = _isAutoSaving.asStateFlow()

    private val _shiftRestoredFromCrash = MutableStateFlow(false)
    val shiftRestoredFromCrash: StateFlow<Boolean> = _shiftRestoredFromCrash.asStateFlow()

    // Isolated File Export, Backup & Recent Files Manager
    val exportManager: com.danielsapps.airmile1337.util.ExportManager

    // 16-Hour Exemption (49 CFR § 395.1(o))
    private val _is16HourExemptionEligible = MutableStateFlow(true)
    val is16HourExemptionEligible: StateFlow<Boolean> = _is16HourExemptionEligible.asStateFlow()

    // 8 Times in 30 Days Rule (49 CFR § 395.8(a)(1)(iii)(A)(1))
    private val _exemption8in30DaysCount = MutableStateFlow(0)
    val exemption8in30DaysCount: StateFlow<Int> = _exemption8in30DaysCount.asStateFlow()

    // Geofencing & GPS Status
    val geofenceManager = com.danielsapps.airmile1337.util.GeofenceManager(application)
    private val _geofenceStatus = MutableStateFlow(com.danielsapps.airmile1337.util.GeofenceStatus())
    val geofenceStatus: StateFlow<com.danielsapps.airmile1337.util.GeofenceStatus> = _geofenceStatus.asStateFlow()
    private var geofencePingJob: kotlinx.coroutines.Job? = null
    private var autoBackupDebounceJob: kotlinx.coroutines.Job? = null

    init {
        val db = ShortHaulDatabase.getDatabase(application)
        repository = ShortHaulRepository(db.shortHaulDao(), db.fuelDao(), db.payWeekDao())
        exportManager = com.danielsapps.airmile1337.util.ExportManager(
            application = application,
            repository = repository,
            scope = viewModelScope,
            getDriverSettings = { _driverSettings.value },
            onDriverSettingsUpdated = { updated -> _driverSettings.value = updated }
        )

        activeShift = repository.activeShift.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

        allShifts = repository.allShifts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allDvirs = repository.allDvirs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allFuelEntries = repository.allFuelEntries.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allDriverProfiles = repository.allProfiles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        activeProfileId = repository.activeProfileIdFlow.asStateFlow()

        // Observe settings & shifts so compliance and inspection data stay live
        // Ignore volatile auto-save fields on the active ON_DUTY shift so 15s timer ticks don't trigger full-history DB scans.
        viewModelScope.launch {
            repository.driverSettings.collect { settings ->
                if (settings != null) {
                    val prev = _driverSettings.value
                    _driverSettings.value = settings
                    _isSettingsLoaded.value = true
                    repository.setActiveProfileId(settings.id)
                    if (prev.id != settings.id ||
                        prev.countryMode != settings.countryMode ||
                        prev.weeklyCycleRule != settings.weeklyCycleRule ||
                        prev.terminalTimeZoneId != settings.terminalTimeZoneId ||
                        prev.defaultBaseOfOperations != settings.defaultBaseOfOperations ||
                        prev.terminalLatitude != settings.terminalLatitude ||
                        prev.terminalLongitude != settings.terminalLongitude
                    ) {
                        refreshComplianceData()
                    }
                }
            }
        }
        viewModelScope.launch {
            allShifts
                .map { shifts ->
                    shifts.map { s ->
                        if (s.status == ShortHaulShiftEntity.STATUS_ON_DUTY) {
                            s.copy(totalOnDutyMinutes = 0, lastAutoSaveMillis = 0L)
                        } else s
                    }
                }
                .distinctUntilChanged()
                .collect {
                    refreshComplianceData()
                }
        }

        // Automated Scheduled Backup, Legacy Sanitization & 8-Month Auto-Purge Startup Verification
        viewModelScope.launch {
            val restoredProfileId = repository.restoreActiveProfileFromRoot()
            repository.sanitizeLegacyZeroDutyRecords()
            repository.consolidateAndCombineOffDutyShifts(restoredProfileId)
            val settings = repository.getDriverSettingsDirect(restoredProfileId)
            repository.setActiveProfileId(settings.id)
            val nowMillis = System.currentTimeMillis()

            // Run 8-month purge on startup if enabled and >= 24h since last purge
            if (settings.autoPurge8MonthsEnabled && (nowMillis - settings.lastAutoPurgeMillis >= 24L * 3600 * 1000)) {
                repository.purgeRecordsOlderThan8Months()
                repository.updateDriverSettings(settings.copy(lastAutoPurgeMillis = nowMillis))
            }

            // Run scheduled backup if due & refresh recent exported files
            exportManager.runStartupScheduledBackupIfDue(settings, nowMillis)
        }

        // Live persistent duty notification periodic update coroutine (Strictly scoped to On-Duty)
        viewModelScope.launch {
            combine(activeShift, driverSettings) { shift, settings ->
                val isPersistentEnabled = settings.persistentNotificationEnabled
                val isOnDuty = shift != null && shift.status == ShortHaulShiftEntity.STATUS_ON_DUTY
                val isExplicitOffDuty = !isPersistentEnabled || (shift != null && shift.status == ShortHaulShiftEntity.STATUS_OFF_DUTY)
                val signInTime = if (isOnDuty) shift.signInTimeMillis else -1L
                val truck = if (isOnDuty) shift.truckNumber.ifBlank { settings.defaultTruckNumber } else ""
                Triple(isOnDuty && isPersistentEnabled, isExplicitOffDuty, Pair(signInTime, truck))
            }.distinctUntilChanged().collect { (shouldRun, isExplicitOffDuty, shiftDetails) ->
                val (signInTime, truck) = shiftDetails
                if (shouldRun) {
                    val currentShift = activeShift.value
                    val currentSettings = driverSettings.value
                    if (currentShift != null && currentShift.status == ShortHaulShiftEntity.STATUS_ON_DUTY) {
                        DutyNotificationHelper.postOnDutyNotification(
                            context = getApplication(),
                            shift = currentShift,
                            truckNumber = truck,
                            appLanguage = currentSettings.appLanguage
                        )
                    }
                    com.danielsapps.airmile1337.util.DutyForegroundService.start(
                        context = getApplication(),
                        forceEnable = true,
                        profileId = currentSettings.id,
                        truckNumber = truck,
                        baseOfOperations = currentShift?.baseOfOperations ?: currentSettings.defaultBaseOfOperations,
                        signInTimeMillis = signInTime,
                        appLanguage = currentSettings.appLanguage
                    )
                } else if (isExplicitOffDuty) {
                    DutyNotificationHelper.cancelOnDutyNotification(getApplication())
                    com.danielsapps.airmile1337.util.DutyForegroundService.stop(getApplication())
                }
            }
        }

        // Observe active shift for crash / battery depletion restoration detection
        viewModelScope.launch {
            var hasCheckedRestoration = false
            activeShift.collect { shift ->
                if (shift != null) {
                    if (_lastAutoSaveMillis.value == 0L && shift.lastAutoSaveMillis > 0L) {
                        _lastAutoSaveMillis.value = shift.lastAutoSaveMillis
                    }
                    if (!hasCheckedRestoration) {
                        hasCheckedRestoration = true
                        val now = System.currentTimeMillis()
                        if (shift.status == ShortHaulShiftEntity.STATUS_ON_DUTY &&
                            shift.lastAutoSaveMillis > 0L &&
                            (now - shift.lastAutoSaveMillis) > 30_000L
                        ) {
                            _shiftRestoredFromCrash.value = true
                        }
                    }
                }
            }
        }

        // Live ticker coroutine for 14-hour on-duty & Canadian 16-hour window countdown
        viewModelScope.launch {
            while (isActive) {
                val currentShift = activeShift.value
                val isCanada = _driverSettings.value.isCanada()
                val is16hEligible = _is16HourExemptionEligible.value
                val now = System.currentTimeMillis()
                if (currentShift != null && currentShift.status == ShortHaulShiftEntity.STATUS_ON_DUTY) {
                    val windowElapsed = (now - currentShift.signInTimeMillis).coerceAtLeast(0L)
                    val breakMillis = currentShift.getTotalBreakMinutesAt(now) * 60_000L
                    val netOnDutyElapsed = (windowElapsed - breakMillis).coerceAtLeast(0L)
                    val limit14hMillis = 14L * 60 * 60 * 1000L
                    val limit16hMillis = 16L * 60 * 60 * 1000L

                    // In Canada (SOR/2005-313), 14h is Net On-Duty and 16h is Total Elapsed Work-Shift Window.
                    // In US (§ 395.1(e)(1)), 14h (or 16h with exemption) is the consecutive Duty Window from reporting to release.
                    val remaining14h = if (isCanada) {
                        limit14hMillis - netOnDutyElapsed
                    } else {
                        limit14hMillis - windowElapsed
                    }
                    val remaining16h = limit16hMillis - windowElapsed

                    _elapsedShiftMillis.value = netOnDutyElapsed

                    if (isCanada) {
                        _remaining14hMillis.value = remaining14h
                        _remaining16hWindowMillis.value = remaining16h
                        val effectiveRemaining = minOf(remaining14h, remaining16h)
                        _complianceState.value = when {
                            effectiveRemaining <= 0 -> ShiftComplianceState.EXCEEDED_VIOLATION
                            effectiveRemaining <= 60 * 60 * 1000L -> ShiftComplianceState.COMPLIANT_URGENT
                            effectiveRemaining <= 2 * 60 * 60 * 1000L -> ShiftComplianceState.COMPLIANT_WARNING
                            else -> ShiftComplianceState.COMPLIANT_NORMAL
                        }
                    } else {
                        _remaining16hWindowMillis.value = remaining16h

                        val effectiveRemaining = when {
                            windowElapsed <= limit14hMillis -> remaining14h
                            is16hEligible -> remaining16h
                            else -> remaining14h
                        }

                        _remaining14hMillis.value = effectiveRemaining

                        _complianceState.value = when {
                            effectiveRemaining <= 0 -> ShiftComplianceState.EXCEEDED_VIOLATION
                            effectiveRemaining <= 60 * 60 * 1000L -> ShiftComplianceState.COMPLIANT_URGENT
                            effectiveRemaining <= 2 * 60 * 60 * 1000L -> ShiftComplianceState.COMPLIANT_WARNING
                            else -> ShiftComplianceState.COMPLIANT_NORMAL
                        }
                    }
                } else {
                    _elapsedShiftMillis.value = 0L
                    _remaining14hMillis.value = 14L * 60 * 60 * 1000L
                    _remaining16hWindowMillis.value = 16L * 60 * 60 * 1000L
                    _complianceState.value = ShiftComplianceState.OFF_DUTY

                    // Compute off-duty rest countdown in memory without polling SQLite every second
                    val reqMinutes = _driverSettings.value.getRequiredRestHours() * 60
                    val currentRest = _restCompliance.value
                    val lastSignOut = currentRest.lastSignOutTimeMillis
                    if (lastSignOut == null) {
                        if (!currentRest.compliant || currentRest.requiredOffDutyMinutes != reqMinutes || currentRest.offDutyMinutes != reqMinutes.toLong()) {
                            _restCompliance.value = currentRest.copy(
                                compliant = true,
                                offDutyMinutes = reqMinutes.toLong(),
                                requiredOffDutyMinutes = reqMinutes
                            )
                        }
                    } else {
                        val elapsedRestMinutes = ((now - lastSignOut).coerceAtLeast(0L)) / 60_000L
                        val compliant = elapsedRestMinutes >= reqMinutes
                        if (currentRest.offDutyMinutes != elapsedRestMinutes ||
                            currentRest.requiredOffDutyMinutes != reqMinutes ||
                            currentRest.compliant != compliant
                        ) {
                            _restCompliance.value = currentRest.copy(
                                compliant = compliant,
                                offDutyMinutes = elapsedRestMinutes,
                                requiredOffDutyMinutes = reqMinutes
                            )
                        }
                    }
                }
                delay(1.seconds)
            }
        }

        // Background auto-save periodic ticker (every 15 seconds)
        viewModelScope.launch {
            while (isActive) {
                delay(15.seconds)
                performAutoSave()
            }
        }

        // Geofence & GPS Observation Loop (Runs strictly when Geofencing is enabled AND Driver is ON DUTY)
        viewModelScope.launch {
            combine(activeShift, driverSettings) { shift, settings ->
                val isOnDuty = shift != null && shift.status == ShortHaulShiftEntity.STATUS_ON_DUTY
                listOf(
                    isOnDuty,
                    settings.geofencingEnabled,
                    settings.terminalLatitude,
                    settings.terminalLongitude,
                    settings.isCanada()
                )
            }.distinctUntilChanged().collect { key ->
                val isOnDuty = key[0] as Boolean
                val enabled = key[1] as Boolean
                val lat = key[2] as Double
                val lng = key[3] as Double
                val isCanada = key[4] as Boolean
                if (enabled && isOnDuty) {
                    geofenceManager.registerGeofences(lat, lng, isCanada)
                    startAdaptiveGpsLoop(activeShift.value)
                } else {
                    stopAdaptiveGpsLoop()
                }
            }
        }

        // Initial compliance and 7/14-day calculations
        refreshComplianceData()
    }

    private suspend fun performAutoSave() {
        val shift = activeShift.value
        if (shift != null && shift.status == ShortHaulShiftEntity.STATUS_ON_DUTY) {
            val now = System.currentTimeMillis()
            val breakMinutes = shift.getTotalBreakMinutesAt(now)
            val windowMinutes = ((now - shift.signInTimeMillis) / (60 * 1000L)).toInt().coerceAtLeast(0)
            val elapsedMinutes = (windowMinutes - breakMinutes).coerceAtLeast(0)
            if (elapsedMinutes != shift.totalOnDutyMinutes || _lastAutoSaveMillis.value == 0L) {
                _isAutoSaving.value = true
                try {
                    repository.autoSaveShiftTimer(shift.id, elapsedMinutes, now)
                    _lastAutoSaveMillis.value = now
                } catch (_: Exception) {
                    // Ignore transient database locks during auto-save
                } finally {
                    _isAutoSaving.value = false
                }
            }
        }
    }

    fun triggerImmediateAutoSave() {
        viewModelScope.launch {
            performAutoSave()
        }
    }

    fun toggleActiveShiftBreak() {
        viewModelScope.launch {
            val currentShift = activeShift.value ?: repository.getActiveShiftDirect() ?: return@launch
            val now = System.currentTimeMillis()
            val maxBreakBeforeResetMins = (_driverSettings.value.getRequiredRestHours() * 60) - 1
            val updatedShift = if (currentShift.isOnBreak) {
                val addedMins = ((now - currentShift.breakStartTimeMillis) / 60_000L).toInt().coerceAtLeast(1)
                val cappedTotal = (currentShift.offDutyBreakMinutes + addedMins).coerceIn(0, maxBreakBeforeResetMins)
                currentShift.copy(
                    offDutyBreakMinutes = cappedTotal,
                    breakStartTimeMillis = 0L
                )
            } else {
                currentShift.copy(breakStartTimeMillis = now)
            }
            repository.updateActiveShiftMetadata(updatedShift)
            refreshComplianceData()
        }
    }

    fun adjustActiveShiftBreakMinutes(deltaMinutes: Int) {
        viewModelScope.launch {
            val currentShift = activeShift.value ?: repository.getActiveShiftDirect() ?: return@launch
            val maxBreakBeforeResetMins = (_driverSettings.value.getRequiredRestHours() * 60) - 1
            val newBreakMins = if (deltaMinutes == Int.MIN_VALUE) {
                0
            } else {
                (currentShift.offDutyBreakMinutes + deltaMinutes).coerceIn(0, maxBreakBeforeResetMins)
            }
            repository.updateActiveShiftMetadata(currentShift.copy(offDutyBreakMinutes = newBreakMins))
            refreshComplianceData()
        }
    }

    fun dismissCrashRestoredBanner() {
        _shiftRestoredFromCrash.value = false
    }

    fun setCountryMode(country: String) {
        val current = _driverSettings.value
        val updated = current.copy(
            countryMode = country,
            weeklyCycleRule = if (country == DriverSettingsEntity.COUNTRY_CANADA) {
                DriverSettingsEntity.CYCLE_CA_70H_7D
            } else if (current.weeklyCycleRule == DriverSettingsEntity.CYCLE_CA_70H_7D) {
                DriverSettingsEntity.CYCLE_US_70H_8D
            } else {
                current.weeklyCycleRule
            },
            hasPromptedCountrySelection = true
        )
        updateDriverSettings(updated)
    }

    fun refreshComplianceData() {
        viewModelScope.launch {
            val settings = repository.getDriverSettingsDirect()
            val reqHours = settings.getRequiredRestHours() // 8h for Canada, 10h for USA
            val daysWindow = if (settings.isCanada()) 14 else 7
            _restCompliance.value = repository.checkRestCompliance(reqHours, profileId = settings.id)
            val terminalZone = settings.resolveTerminalZoneId()
            val todayEpoch = LocalDate.now(terminalZone).toEpochDay()
            val currentActive = activeShift.value
            val activeNetMins = if (currentActive != null && currentActive.status == ShortHaulShiftEntity.STATUS_ON_DUTY) {
                val now = System.currentTimeMillis()
                val winMins = ((now - currentActive.signInTimeMillis) / 60_000L).toInt().coerceAtLeast(0)
                (winMins - currentActive.getTotalBreakMinutesAt(now)).coerceAtLeast(0)
            } else 0
            _preceding7Days.value = repository.getPrecedingDaysSummary(
                currentEpochDay = todayEpoch,
                daysWindow = daysWindow,
                profileId = settings.id,
                cycleDays = settings.getEffectiveCycleDays(),
                cycleMaxMinutes = settings.getEffectiveCycleMaxMinutes(),
                resetHours = settings.getCycleResetHours(),
                activeOnDutyMinutes = activeNetMins
            )

            // Calculate 8-in-30 days exemption count (49 CFR § 395.8(a)(1)(iii)(A)(1))
            val past30DaysStart = todayEpoch - 29
            val shiftsIn30Days = repository.getShiftsBetweenEpochDays(past30DaysStart, todayEpoch, settings.id)
            val isCanada = settings.isCanada()
            val maxWindowMins = if (isCanada) 16 * 60 else 14 * 60
            val maxNetMins = 14 * 60
            _exemption8in30DaysCount.value = shiftsIn30Days
                .filter { !it.isOffDutyShift() && (it.windowElapsedMinutes > maxWindowMins || it.totalOnDutyMinutes > maxNetMins || !it.is150AirMileConfirmed) }
                .mapTo(mutableSetOf()) { it.dateEpochDay }
                .size

            // Calculate 16-Hour Exemption eligibility (49 CFR § 395.1(o) for US; 16-Hour Work-Shift Window SOR/2005-313 s. 13(3) for Canada)
            if (isCanada) {
                // In Canada, the 16-hour elapsed work-shift window (with 14h net on-duty cap) is available every shift
                // provided the driver has not exceeded the 70h/7d Cycle 1 limit or 14h net on-duty today.
                val cycleOk = _preceding7Days.value.remainingCycleMinutes > 0
                val todayOnDutyOk = activeNetMins < 14 * 60
                _is16HourExemptionEligible.value = cycleOk && todayOnDutyOk
            } else {
                // Under 49 CFR § 395.1(o): available once every 7 consecutive days (or after a 34-hour restart)
                // when the driver has returned to the normal work reporting location for the previous 5 duty tours.
                // Check the preceding 6 days (excluding the active shift today so crossing 14h today does not revoke today's active 16h window).
                val lastResetMillis = _preceding7Days.value.lastCycleResetTimeMillis
                val past6DaysStart = todayEpoch - 6
                val used16hInLast6Days = shiftsIn30Days.any { shift ->
                    val inPreceding6Days = shift.dateEpochDay in past6DaysStart until todayEpoch
                    val isEarlierCompletedShiftToday = shift.dateEpochDay == todayEpoch &&
                        shift.status == ShortHaulShiftEntity.STATUS_OFF_DUTY &&
                        shift.id != currentActive?.id
                    val afterReset = lastResetMillis == null || (shift.signOutTimeMillis ?: shift.signInTimeMillis) > lastResetMillis
                    (inPreceding6Days || isEarlierCompletedShiftToday) &&
                        !shift.isOffDutyShift() &&
                        afterReset &&
                        (shift.windowElapsedMinutes > 14 * 60 || shift.totalOnDutyMinutes > 14 * 60)
                }
                _is16HourExemptionEligible.value = !used16hInLast6Days
            }
        }
    }

    private fun startAdaptiveGpsLoop(shift: ShortHaulShiftEntity? = null) {
        if (geofencePingJob?.isActive == true) return
        geofencePingJob = viewModelScope.launch {
            while (isActive) {
                val currentShift = activeShift.value ?: shift
                val currentSettings = driverSettings.value
                val isOnDuty = currentShift != null && currentShift.status == ShortHaulShiftEntity.STATUS_ON_DUTY
                if (currentSettings.geofencingEnabled && isOnDuty) {
                    pingGpsLocationInternal(currentShift, currentSettings)
                } else {
                    _geofenceStatus.value = com.danielsapps.airmile1337.util.GeofenceStatus()
                }
                val currentDist = _geofenceStatus.value.distanceMiles
                val hasExceeded = (currentShift != null && !currentShift.is150AirMileConfirmed) || _geofenceStatus.value.isExceeded
                val isPowerSave = com.danielsapps.airmile1337.util.BatteryOptimizationHelper.isPowerSaveMode(getApplication())
                val delayMillis = com.danielsapps.airmile1337.util.GeofenceManager.getAdaptivePingIntervalMillis(
                    currentDist,
                    currentSettings.isCanada(),
                    hasExceeded,
                    isPowerSaveMode = isPowerSave,
                    settings = currentSettings
                )
                delay(delayMillis.milliseconds)
            }
        }
    }

    private fun stopAdaptiveGpsLoop() {
        geofencePingJob?.cancel()
        geofencePingJob = null
        geofenceManager.removeGeofences()
        _geofenceStatus.value = com.danielsapps.airmile1337.util.GeofenceStatus()
    }

    fun triggerManualGpsPing() {
        val settings = driverSettings.value
        val shift = activeShift.value
        if (settings.geofencingEnabled && shift != null && shift.status == ShortHaulShiftEntity.STATUS_ON_DUTY) {
            viewModelScope.launch {
                _geofenceStatus.value = _geofenceStatus.value.copy(
                    isPinging = true,
                    statusMessage = "Pinging GPS...",
                    statusType = com.danielsapps.airmile1337.util.GeofenceStatusType.PINGING
                )
                pingGpsLocationInternal(shift, settings)
            }
        }
    }

    private suspend fun pingGpsLocationInternal(shift: ShortHaulShiftEntity?, settings: DriverSettingsEntity) {
        val isOnDuty = shift != null && shift.status == ShortHaulShiftEntity.STATUS_ON_DUTY
        if (!settings.geofencingEnabled || !isOnDuty) {
            _geofenceStatus.value = com.danielsapps.airmile1337.util.GeofenceStatus()
            return
        }
        val location = geofenceManager.acquireCurrentLocation()
        if (location != null) {
            val isCanada = settings.isCanada()
            val dist = if (isCanada) {
                com.danielsapps.airmile1337.util.GeofenceManager.calculateDistanceInKm(
                    location.latitude,
                    location.longitude,
                    settings.terminalLatitude,
                    settings.terminalLongitude
                )
            } else {
                com.danielsapps.airmile1337.util.GeofenceManager.calculateDistanceInMiles(
                    location.latitude,
                    location.longitude,
                    settings.terminalLatitude,
                    settings.terminalLongitude
                )
            }
            val layer = com.danielsapps.airmile1337.util.GeofenceManager.getGeofenceLayer(dist, isCanada)
            _geofenceStatus.value = com.danielsapps.airmile1337.util.GeofenceStatus(
                layer = layer,
                distanceMiles = dist,
                maxRadiusMiles = if (isCanada) 160.0 else 172.6,
                isCanada = isCanada,
                lastPingTimestampMillis = System.currentTimeMillis(),
                isPinging = false,
                statusMessage = "Updated",
                statusType = com.danielsapps.airmile1337.util.GeofenceStatusType.UPDATED,
                deviceLat = location.latitude,
                deviceLng = location.longitude,
                terminalLat = settings.terminalLatitude,
                terminalLng = settings.terminalLongitude
            )
            if (layer == com.danielsapps.airmile1337.util.GeofenceLayer.LAYER_4_EXCEEDED && shift.is150AirMileConfirmed) {
                repository.updateActiveShiftMetadata(shift.copy(is150AirMileConfirmed = false))
                refreshComplianceData()
            }
        } else {
            _geofenceStatus.value = _geofenceStatus.value.copy(
                isPinging = false,
                statusMessage = "Fix unavailable",
                statusType = com.danielsapps.airmile1337.util.GeofenceStatusType.FIX_UNAVAILABLE
            )
        }
    }

    fun getLastEndingOdometer(): Int {
        return allShifts.value
            .asSequence()
            .filter { it.status == ShortHaulShiftEntity.STATUS_OFF_DUTY && it.endOdometer > 0 }
            .maxByOrNull { it.signOutTimeMillis ?: it.signInTimeMillis }
            ?.endOdometer ?: 0
    }

    fun signIn(
        baseOfOperations: String,
        truckNumber: String,
        trailerNumber: String,
        startOdometer: Int,
        is150Confirmed: Boolean,
        notes: String = "",
        carrierName: String = "",
        usdotNumber: String = ""
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            _shiftRestoredFromCrash.value = false
            _lastAutoSaveMillis.value = now
            val activeCarrier = carrierName.ifBlank { driverSettings.value.carrierName }
            val activeUsdot = usdotNumber.ifBlank { driverSettings.value.usdotNumber }
            repository.signIn(
                baseOfOperations = baseOfOperations,
                truckNumber = truckNumber,
                trailerNumber = trailerNumber,
                startOdometer = startOdometer,
                is150Confirmed = is150Confirmed,
                notes = notes,
                carrierName = activeCarrier,
                usdotNumber = activeUsdot
            )
            refreshComplianceData()
            if (driverSettings.value.persistentNotificationEnabled) {
                val terminalZone = driverSettings.value.resolveTerminalZoneId()
                val todayEpochDay = LocalDate.now(terminalZone).toEpochDay()
                val tempShift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
                    driverProfileId = repository.activeProfileId,
                    dateEpochDay = todayEpochDay,
                    baseOfOperations = baseOfOperations.ifBlank { driverSettings.value.defaultBaseOfOperations },
                    signInTimeMillis = now,
                    truckNumber = truckNumber.ifBlank { driverSettings.value.defaultTruckNumber },
                    status = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY
                )
                DutyNotificationHelper.postOnDutyNotification(
                    context = getApplication(),
                    shift = tempShift,
                    elapsedMinutes = 0,
                    truckNumber = truckNumber.ifBlank { driverSettings.value.defaultTruckNumber },
                    appLanguage = driverSettings.value.appLanguage
                )
                com.danielsapps.airmile1337.util.DutyForegroundService.start(
                    context = getApplication(),
                    forceEnable = true,
                    profileId = repository.activeProfileId,
                    truckNumber = truckNumber.ifBlank { driverSettings.value.defaultTruckNumber },
                    baseOfOperations = baseOfOperations.ifBlank { driverSettings.value.defaultBaseOfOperations },
                    signInTimeMillis = now,
                    appLanguage = driverSettings.value.appLanguage
                )
            }
        }
    }

    fun continueLastShift() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            _shiftRestoredFromCrash.value = false
            _lastAutoSaveMillis.value = now
            repository.resumeLastCompletedShift(nowMillis = now)
            refreshComplianceData()
            if (driverSettings.value.persistentNotificationEnabled) {
                val currentShift = activeShift.value
                if (currentShift != null) {
                    DutyNotificationHelper.postOnDutyNotification(
                        context = getApplication(),
                        shift = currentShift,
                        appLanguage = driverSettings.value.appLanguage
                    )
                }
                com.danielsapps.airmile1337.util.DutyForegroundService.start(
                    context = getApplication(),
                    forceEnable = true,
                    profileId = repository.activeProfileId,
                    truckNumber = currentShift?.truckNumber ?: driverSettings.value.defaultTruckNumber,
                    baseOfOperations = currentShift?.baseOfOperations ?: driverSettings.value.defaultBaseOfOperations,
                    signInTimeMillis = currentShift?.signInTimeMillis ?: now,
                    appLanguage = driverSettings.value.appLanguage
                )
            }
        }
    }

    fun signOut(
        endOdometer: Int,
        notes: String = "",
        replaceUserNotes: Boolean = false
    ) {
        viewModelScope.launch {
            val shift = activeShift.value
            if (shift != null) {
                _shiftRestoredFromCrash.value = false
                _lastAutoSaveMillis.value = 0L

                val loadCount = if (driverSettings.value.enableLoadCounter) {
                    val (weekStartEpochDay, dayIndex) = getPayPeriodDayInfo(shift.dateEpochDay)
                    val payRecord = repository.getPayWeekRecord(weekStartEpochDay)
                    payRecord?.getLoadCounts()?.getOrElse(dayIndex) { 0 } ?: 0
                } else -1

                repository.signOut(
                    activeShift = shift,
                    endOdometer = endOdometer,
                    notes = notes.trim(),
                    loadCount = loadCount,
                    replaceUserNotes = replaceUserNotes
                )
                DutyNotificationHelper.cancelOnDutyNotification(getApplication())
                com.danielsapps.airmile1337.util.DutyForegroundService.stop(getApplication())
                refreshComplianceData()
            }
        }
    }

    fun updateShift(shift: ShortHaulShiftEntity) {
        viewModelScope.launch {
            repository.updateShift(shift)
            refreshComplianceData()
        }
    }

    fun deleteShift(shift: ShortHaulShiftEntity) {
        viewModelScope.launch {
            repository.deleteShift(shift)
            refreshComplianceData()
        }
    }

    fun addManualShift(shift: ShortHaulShiftEntity) {
        viewModelScope.launch {
            repository.insertManualShift(shift)
            refreshComplianceData()
        }
    }

    // Trailer Management
    fun getSavedTrailersList(): List<String> {
        val raw = driverSettings.value.savedTrailers
        return if (raw.isBlank()) emptyList()
        else raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    fun saveTrailerToSettingsList(newTrailer: String) {
        val trimmed = newTrailer.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val currentSettings = repository.getDriverSettingsDirect()
            val raw = currentSettings.savedTrailers
            val current = if (raw.isBlank()) mutableListOf() else raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableList()
            if (!current.contains(trimmed)) {
                current.add(trimmed)
                val updated = currentSettings.copy(savedTrailers = current.joinToString(", "))
                repository.updateDriverSettings(updated)
                _driverSettings.value = updated
            }
        }
    }

    fun removeTrailerFromSettingsList(trailerToRemove: String) {
        val trimmed = trailerToRemove.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val currentSettings = repository.getDriverSettingsDirect()
            val raw = currentSettings.savedTrailers
            val current = if (raw.isBlank()) mutableListOf() else raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.toMutableList()
            current.remove(trimmed)
            val updated = currentSettings.copy(savedTrailers = current.joinToString(", "))
            repository.updateDriverSettings(updated)
            _driverSettings.value = updated
        }
    }

    fun addTrailerToActiveShift(trailer: String, saveToSettings: Boolean = false) {
        val trimmed = trailer.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val currentShift = activeShift.value ?: repository.getActiveShiftDirect() ?: return@launch
            repository.addTrailerToShift(currentShift.id, trimmed)
            if (saveToSettings) {
                saveTrailerToSettingsList(trimmed)
            }
        }
    }

    fun removeTrailerFromActiveShift(trailerToRemove: String) {
        val trimmed = trailerToRemove.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val currentShift = activeShift.value ?: repository.getActiveShiftDirect() ?: return@launch
            val currentList = currentShift.getAllTrailersList().toMutableList()
            currentList.remove(trimmed)
            val newPrimary = if (currentShift.trailerNumber == trimmed) {
                currentList.firstOrNull() ?: ""
            } else {
                currentShift.trailerNumber
            }
            val remainingAdditional = currentList.filter { it != newPrimary }.joinToString(", ")
            val updated = currentShift.copy(
                trailerNumber = newPrimary,
                trailersUsed = remainingAdditional
            )
            repository.updateActiveShiftMetadata(updated)
            refreshComplianceData()
        }
    }

    fun updateDefaultBaseOfOperations(newTerminalLocation: String) {
        val trimmed = newTerminalLocation.trim()
        viewModelScope.launch {
            val currentSettings = repository.getDriverSettingsDirect()
            val detectedZone = com.danielsapps.airmile1337.util.TerminalPresets.detectTimeZoneId(
                address = trimmed,
                lat = currentSettings.terminalLatitude,
                lng = currentSettings.terminalLongitude
            )
            val updated = currentSettings.copy(
                defaultBaseOfOperations = trimmed,
                terminalTimeZoneId = detectedZone ?: currentSettings.terminalTimeZoneId
            )
            repository.updateDriverSettings(updated)
            _driverSettings.value = updated
            val currentShift = activeShift.value ?: repository.getActiveShiftDirect()
            if (currentShift != null && currentShift.baseOfOperations != trimmed) {
                repository.updateActiveShiftMetadata(currentShift.copy(baseOfOperations = trimmed))
            }
        }
    }

    // Multi-Carrier Profiles Management
    fun getCarrierProfilesList(settings: DriverSettingsEntity = driverSettings.value): List<CarrierProfile> {
        val raw = settings.carrierProfilesJson
        if (raw.isBlank()) {
            val defName = settings.carrierName
            val defDot = settings.usdotNumber
            val defBase = settings.defaultBaseOfOperations
            return if (defName.isNotBlank() || defDot.isNotBlank()) {
                listOf(CarrierProfile(id = "default", carrierName = defName, usdotNumber = defDot, baseOfOperations = defBase))
            } else emptyList()
        }
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size >= 4) {
                CarrierProfile(id = parts[0], carrierName = parts[1], usdotNumber = parts[2], baseOfOperations = parts[3])
            } else if (parts.size >= 3) {
                CarrierProfile(id = java.util.UUID.randomUUID().toString(), carrierName = parts[0], usdotNumber = parts[1], baseOfOperations = parts[2])
            } else null
        }
    }

    fun addCarrierProfile(carrierName: String, usdotNumber: String, baseOfOperations: String) {
        addCarrierProfile(CarrierProfile(carrierName = carrierName.trim(), usdotNumber = usdotNumber.trim(), baseOfOperations = baseOfOperations.trim()))
    }

    fun addCarrierProfile(profile: CarrierProfile) {
        viewModelScope.launch {
            val currentSettings = repository.getDriverSettingsDirect()
            val current = getCarrierProfilesList(currentSettings).toMutableList()
            current.add(profile)
            val serialized = current.joinToString(";") { "${it.id}|${it.carrierName}|${it.usdotNumber}|${it.baseOfOperations}" }
            val updated = currentSettings.copy(carrierProfilesJson = serialized)
            repository.updateDriverSettings(updated)
            _driverSettings.value = updated
        }
    }

    fun updateCarrierProfile(profile: CarrierProfile) {
        viewModelScope.launch {
            val currentSettings = repository.getDriverSettingsDirect()
            val current = getCarrierProfilesList(currentSettings).toMutableList()
            val index = current.indexOfFirst { it.id == profile.id || (it.carrierName.isNotBlank() && it.carrierName == profile.carrierName) }
            if (index >= 0) {
                current[index] = profile
            } else {
                current.add(profile)
            }
            val serialized = current.joinToString(";") { "${it.id}|${it.carrierName}|${it.usdotNumber}|${it.baseOfOperations}" }
            val targetIndex = if (index >= 0) index else (current.size - 1)
            val isActive = currentSettings.activeCarrierIndex == targetIndex ||
                           currentSettings.carrierName == profile.carrierName ||
                           currentSettings.carrierName.isBlank() ||
                           current.size == 1
            val updated = if (isActive) {
                currentSettings.copy(
                    carrierProfilesJson = serialized,
                    activeCarrierIndex = targetIndex,
                    carrierName = profile.carrierName,
                    usdotNumber = profile.usdotNumber
                )
            } else {
                currentSettings.copy(carrierProfilesJson = serialized)
            }
            repository.updateDriverSettings(updated)
            _driverSettings.value = updated
            if (isActive) {
                val currentShift = activeShift.value ?: repository.getActiveShiftDirect()
                if (currentShift != null) {
                    repository.updateShift(currentShift.copy(carrierName = profile.carrierName, usdotNumber = profile.usdotNumber))
                }
            }
        }
    }

    fun removeCarrierProfile(index: Int) {
        viewModelScope.launch {
            val currentSettings = repository.getDriverSettingsDirect()
            val current = getCarrierProfilesList(currentSettings).toMutableList()
            if (index in current.indices) {
                current.removeAt(index)
                val serialized = current.joinToString(";") { "${it.id}|${it.carrierName}|${it.usdotNumber}|${it.baseOfOperations}" }
                val nextIndex = if (current.isEmpty()) 0 else (currentSettings.activeCarrierIndex.coerceAtMost(current.size - 1))
                val active = current.getOrNull(nextIndex)
                val updated = currentSettings.copy(
                    carrierProfilesJson = serialized,
                    activeCarrierIndex = nextIndex,
                    carrierName = active?.carrierName ?: "",
                    usdotNumber = active?.usdotNumber ?: "",
                    defaultBaseOfOperations = active?.baseOfOperations ?: currentSettings.defaultBaseOfOperations
                )
                repository.updateDriverSettings(updated)
                _driverSettings.value = updated
            }
        }
    }

    fun removeCarrierProfile(id: String) {
        viewModelScope.launch {
            val currentSettings = repository.getDriverSettingsDirect()
            val list = getCarrierProfilesList(currentSettings)
            val index = list.indexOfFirst { it.id == id }
            if (index >= 0) {
                removeCarrierProfile(index)
            }
        }
    }

    fun selectCarrierProfile(profile: CarrierProfile) {
        viewModelScope.launch {
            val currentSettings = repository.getDriverSettingsDirect()
            val list = getCarrierProfilesList(currentSettings)
            val index = list.indexOfFirst { it.id == profile.id || (it.carrierName == profile.carrierName && it.usdotNumber == profile.usdotNumber) }
            val updated = if (index >= 0) {
                currentSettings.copy(
                    activeCarrierIndex = index,
                    carrierName = profile.carrierName,
                    usdotNumber = profile.usdotNumber
                )
            } else {
                currentSettings.copy(
                    carrierName = profile.carrierName,
                    usdotNumber = profile.usdotNumber
                )
            }
            repository.updateDriverSettings(updated)
            _driverSettings.value = updated
            val currentShift = activeShift.value ?: repository.getActiveShiftDirect()
            if (currentShift != null) {
                repository.updateShift(currentShift.copy(carrierName = profile.carrierName, usdotNumber = profile.usdotNumber))
            }
        }
    }

    // Payday & Overtime Engine
    fun getPeriodStartDate(periodOffset: Int = 0): LocalDate {
        val settings = driverSettings.value
        val today = LocalDate.now(settings.resolveTerminalZoneId())
        val startDayOfWeek = DayOfWeek.of(settings.paydayStartDayOfWeek.coerceIn(1, 7))
        var currentPeriodStart = today
        while (currentPeriodStart.dayOfWeek != startDayOfWeek) {
            currentPeriodStart = currentPeriodStart.minusDays(1)
        }
        return currentPeriodStart.plusWeeks(periodOffset.toLong())
    }

    fun calculatePayPeriod(periodOffset: Int = 0, weekRecord: PayWeekRecordEntity? = null): PayPeriodSummary {
        val settings = driverSettings.value
        val periodStart = getPeriodStartDate(periodOffset)
        val periodEnd = periodStart.plusDays(6)
        return calculatePayPeriodForDates(
            startDate = periodStart,
            endDate = periodEnd,
            shifts = allShifts.value,
            settings = settings,
            weekRecord = weekRecord
        )
    }

    fun calculatePayPeriodForDates(
        startDate: LocalDate,
        endDate: LocalDate,
        shifts: List<ShortHaulShiftEntity>,
        settings: DriverSettingsEntity,
        weekRecord: PayWeekRecordEntity? = null
    ): PayPeriodSummary {
        val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)
        val startFormatted = startDate.format(dateFormatter)
        val endFormatted = endDate.format(dateFormatter)

        val startEpochDay = startDate.toEpochDay()
        val endEpochDay = endDate.toEpochDay()

        val periodShifts = shifts.filter { it.dateEpochDay in startEpochDay..endEpochDay && !it.isOffDutyShift() }
            .sortedWith(compareBy<ShortHaulShiftEntity> { it.dateEpochDay }.thenBy { it.signInTimeMillis })

        val rate = settings.hourlyPayRate
        val multiplier = if (settings.overtimeMultiplier > 0.0) settings.overtimeMultiplier else 1.5
        val dailyOtEnabled = settings.dailyOvertimeEnabled
        val dailyThreshold = if (settings.dailyOvertimeThresholdHours > 0.0) settings.dailyOvertimeThresholdHours else 8.0
        val weeklyOtEnabled = settings.weeklyOvertimeEnabled
        val weeklyThreshold = if (settings.weeklyOvertimeThresholdHours > 0.0) settings.weeklyOvertimeThresholdHours else 40.0

        var totalPeriodMinutes = 0
        var totalDailyOtMinutes = 0
        var totalRegularShiftMinutes = 0
        val shiftDetails = mutableListOf<ShiftPayDetail>()

        val manualOverrideEnabled = settings.manualHosOverrideEnabled
        val manualHoursList = weekRecord?.getManualHours() ?: List(7) { 0.0 }

        if (manualOverrideEnabled) {
            // Override HOS hours with manually entered hours for each of the 7 days
            for (dayIndex in 0..6) {
                val dayDate = startDate.plusDays(dayIndex.toLong())
                val dayHours = manualHoursList.getOrElse(dayIndex) { 0.0 }
                val dayMinutes = (dayHours * 60).toInt()
                totalPeriodMinutes += dayMinutes

                val dailyOtHours = if (dailyOtEnabled && dayHours > dailyThreshold) {
                    dayHours - dailyThreshold
                } else 0.0

                val regHours = dayHours - dailyOtHours
                totalDailyOtMinutes += (dailyOtHours * 60).toInt()
                totalRegularShiftMinutes += (regHours * 60).toInt()

                val dayPay = (regHours * rate) + (dailyOtHours * rate * multiplier)
                shiftDetails.add(
                    ShiftPayDetail(
                        date = dayDate,
                        shift = ShortHaulShiftEntity(
                            id = dayIndex.toLong() + 1,
                            dateEpochDay = dayDate.toEpochDay(),
                            baseOfOperations = "Manual Entry",
                            signInTimeMillis = 0L,
                            signOutTimeMillis = 0L,
                            totalOnDutyMinutes = dayMinutes
                        ),
                        shiftHours = dayHours,
                        regularHours = regHours,
                        dailyOvertimeHours = dailyOtHours,
                        payAmount = dayPay
                    )
                )
            }
        } else {
            val cumulativeHoursByDay = HashMap<Long, Double>()
            periodShifts.forEach { shift ->
                val shiftMin = shift.totalOnDutyMinutes
                totalPeriodMinutes += shiftMin
                val shiftHours = shiftMin / 60.0

                val priorDayHours = cumulativeHoursByDay[shift.dateEpochDay] ?: 0.0
                val newDayHours = priorDayHours + shiftHours
                cumulativeHoursByDay[shift.dateEpochDay] = newDayHours

                val regHours = if (dailyOtEnabled) {
                    val regRemainingBeforeShift = (dailyThreshold - priorDayHours).coerceAtLeast(0.0)
                    minOf(shiftHours, regRemainingBeforeShift)
                } else {
                    shiftHours
                }
                val dailyOtHours = (shiftHours - regHours).coerceAtLeast(0.0)

                totalDailyOtMinutes += Math.round(dailyOtHours * 60).toInt()
                totalRegularShiftMinutes += Math.round(regHours * 60).toInt()

                val shiftPay = (regHours * rate) + (dailyOtHours * rate * multiplier)
                shiftDetails.add(
                    ShiftPayDetail(
                        date = LocalDate.ofEpochDay(shift.dateEpochDay),
                        shift = shift,
                        shiftHours = shiftHours,
                        regularHours = regHours,
                        dailyOvertimeHours = dailyOtHours,
                        payAmount = shiftPay
                    )
                )
            }
        }

        val totalHours = totalPeriodMinutes / 60.0
        val totalDailyOtHours = totalDailyOtMinutes / 60.0
        val totalRegularShiftHours = totalRegularShiftMinutes / 60.0

        // Weekly overtime
        val weeklyOtHours = if (dailyOtEnabled) {
            if (weeklyOtEnabled && totalRegularShiftHours > weeklyThreshold) {
                totalRegularShiftHours - weeklyThreshold
            } else 0.0
        } else {
            if (weeklyOtEnabled && totalHours > weeklyThreshold) {
                totalHours - weeklyThreshold
            } else 0.0
        }

        val finalRegularHours = if (dailyOtEnabled) {
            totalRegularShiftHours - weeklyOtHours
        } else {
            (totalHours - weeklyOtHours).coerceAtLeast(0.0)
        }.coerceAtLeast(0.0)

        val totalOtHours = if (dailyOtEnabled) {
            totalDailyOtHours + weeklyOtHours
        } else {
            weeklyOtHours
        }

        val regularPay = finalRegularHours * rate
        val overtimePay = totalOtHours * rate * multiplier
        val hourlyGross = regularPay + overtimePay

        val mode = settings.payCalculationMode
        val miscEarningsTotal = weekRecord?.totalMiscAmount() ?: 0.0

        val daysWorked = if (weekRecord != null && weekRecord.daysWorkedMask > 0) {
            weekRecord.totalDaysWorked()
        } else {
            // Count unique shift days in period if no manual override
            periodShifts.map { it.dateEpochDay }.distinct().size
        }
        val dailyEarnings = daysWorked * settings.dailyPayRate

        val totalLoads = weekRecord?.totalLoads() ?: 0
        val loadEarnings = totalLoads * settings.perLoadPayRate

        val finalTotalGross = when (mode) {
            DriverSettingsEntity.PAY_MODE_DAILY -> dailyEarnings + miscEarningsTotal
            DriverSettingsEntity.PAY_MODE_PER_LOAD, DriverSettingsEntity.PAY_MODE_LOAD -> loadEarnings + miscEarningsTotal
            else -> hourlyGross + miscEarningsTotal
        }

        val fedRate = settings.federalTaxRatePercent.coerceAtLeast(0.0)
        val stateRate = settings.stateProvinceTaxRatePercent.coerceAtLeast(0.0)
        val cityRate = settings.cityTaxRatePercent.coerceAtLeast(0.0)
        val isNetEnabled = settings.netPayEstimationEnabled

        val estFedTax = if (isNetEnabled && fedRate > 0.0) (finalTotalGross * fedRate / 100.0) else 0.0
        val estStateTax = if (isNetEnabled && stateRate > 0.0) (finalTotalGross * stateRate / 100.0) else 0.0
        val estCityTax = if (isNetEnabled && cityRate > 0.0) (finalTotalGross * cityRate / 100.0) else 0.0
        val totalEstTaxes = estFedTax + estStateTax + estCityTax
        val estNetPay = if (isNetEnabled) (finalTotalGross - totalEstTaxes).coerceAtLeast(0.0) else finalTotalGross

        return PayPeriodSummary(
            startDate = startDate,
            endDate = endDate,
            startDateFormatted = startFormatted,
            endDateFormatted = endFormatted,
            totalOnDutyMinutes = totalPeriodMinutes,
            totalDutyHours = totalHours,
            regularHours = finalRegularHours,
            regularPay = regularPay,
            weeklyOvertimeHours = weeklyOtHours,
            dailyOvertimeHours = totalDailyOtHours,
            totalOvertimeHours = totalOtHours,
            overtimePay = overtimePay,
            hourlyRate = rate,
            totalGrossPay = finalTotalGross,
            grossPay = finalTotalGross,
            shiftDetails = shiftDetails,
            calculationMode = mode,
            dailyRate = settings.dailyPayRate,
            daysWorked = daysWorked,
            dailyEarnings = dailyEarnings,
            perLoadRate = settings.perLoadPayRate,
            totalLoads = totalLoads,
            loadEarnings = loadEarnings,
            miscEarningsTotal = miscEarningsTotal,
            netPayEstimationEnabled = isNetEnabled,
            federalTaxRatePercent = fedRate,
            stateProvinceTaxRatePercent = stateRate,
            cityTaxRatePercent = cityRate,
            estimatedFederalTax = estFedTax,
            estimatedStateProvinceTax = estStateTax,
            estimatedCityTax = estCityTax,
            totalEstimatedTaxes = totalEstTaxes,
            estimatedNetPay = estNetPay,
            manualHosOverrideEnabled = manualOverrideEnabled,
            manualDailyHours = manualHoursList
        )
    }

    // --- Fuel & Pay Week Actions ---

    fun addFuelEntry(
        odometer: Long,
        quantity: Double,
        pricePerUnit: Double,
        stationName: String,
        cityState: String,
        dateEpochDay: Long = LocalDate.now(driverSettings.value.resolveTerminalZoneId()).toEpochDay(),
        isMetric: Boolean = driverSettings.value.isCanada(),
        truckNumber: String = driverSettings.value.defaultTruckNumber,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val totalCost = quantity * pricePerUnit
            val entry = FuelEntryEntity(
                timestampMillis = System.currentTimeMillis(),
                dateEpochDay = dateEpochDay,
                odometer = odometer,
                quantity = quantity,
                pricePerUnit = pricePerUnit,
                totalCost = totalCost,
                stationName = stationName,
                cityState = cityState,
                isMetric = isMetric,
                truckNumber = truckNumber,
                notes = notes
            )
            repository.insertFuelEntry(entry)
        }
    }

    fun deleteFuelEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteFuelEntry(id)
        }
    }

    fun getPayWeekRecordFlow(weekStartEpochDay: Long) = repository.getPayWeekRecordFlow(weekStartEpochDay)

    fun toggleDayWorked(weekStartEpochDay: Long, dayIndex: Int, isWorked: Boolean) {
        viewModelScope.launch {
            val current = repository.getPayWeekRecord(weekStartEpochDay) ?: PayWeekRecordEntity(weekStartEpochDay = weekStartEpochDay)
            val updated = current.withDayWorked(dayIndex, isWorked)
            repository.upsertPayWeekRecord(updated)
        }
    }

    fun setDayLoadCount(weekStartEpochDay: Long, dayIndex: Int, count: Int) {
        viewModelScope.launch {
            val current = repository.getPayWeekRecord(weekStartEpochDay) ?: PayWeekRecordEntity(weekStartEpochDay = weekStartEpochDay)
            val updated = current.withLoadCount(dayIndex, count)
            repository.upsertPayWeekRecord(updated)
            repository.syncShiftGeneratedLoadsForDay(
                epochDay = weekStartEpochDay + dayIndex,
                loadCount = count.coerceAtLeast(0),
                enableLoadCounter = driverSettings.value.enableLoadCounter
            )
        }
    }

    fun setDayManualHours(weekStartEpochDay: Long, dayIndex: Int, hours: Double) {
        viewModelScope.launch {
            val current = repository.getPayWeekRecord(weekStartEpochDay) ?: PayWeekRecordEntity(weekStartEpochDay = weekStartEpochDay)
            val updated = current.withManualHours(dayIndex, hours)
            repository.upsertPayWeekRecord(updated)
        }
    }

    /**
     * Calculates the weekStartEpochDay and dayIndex (0..6) for the given date (or active shift date, or today).
     */
    fun getPayPeriodDayInfo(targetDateEpochDay: Long? = null): Pair<Long, Int> {
        val settings = driverSettings.value
        val targetDate = if (targetDateEpochDay != null) {
            LocalDate.ofEpochDay(targetDateEpochDay)
        } else {
            activeShift.value?.let { LocalDate.ofEpochDay(it.dateEpochDay) }
                ?: LocalDate.now(settings.resolveTerminalZoneId())
        }
        val startDayOfWeek = DayOfWeek.of(settings.paydayStartDayOfWeek.coerceIn(1, 7))
        var currentPeriodStart = targetDate
        while (currentPeriodStart.dayOfWeek != startDayOfWeek) {
            currentPeriodStart = currentPeriodStart.minusDays(1)
        }
        val weekStartEpochDay = currentPeriodStart.toEpochDay()
        val dayIndex = (targetDate.toEpochDay() - weekStartEpochDay).toInt().coerceIn(0, 6)
        return Pair(weekStartEpochDay, dayIndex)
    }

    /**
     * Increments or decrements the load count for the active shift's day (+1 or -1)
     * and synchronizes immediately with the payroll tab.
     */
    fun adjustActiveShiftLoadCount(delta: Int, targetDateEpochDay: Long? = null) {
        val (weekStartEpochDay, dayIndex) = getPayPeriodDayInfo(targetDateEpochDay)
        viewModelScope.launch {
            val current = repository.getPayWeekRecord(weekStartEpochDay) ?: PayWeekRecordEntity(weekStartEpochDay = weekStartEpochDay)
            val currentCounts = current.getLoadCounts()
            val currentCount = currentCounts.getOrElse(dayIndex) { 0 }
            val newCount = (currentCount + delta).coerceAtLeast(0)
            val updated = current.withLoadCount(dayIndex, newCount)
            repository.upsertPayWeekRecord(updated)
            repository.syncShiftGeneratedLoadsForDay(
                epochDay = weekStartEpochDay + dayIndex,
                loadCount = newCount,
                enableLoadCounter = driverSettings.value.enableLoadCounter
            )
        }
    }

    /**
     * Sets the exact load count for the active shift's day, syncing with payroll.
     */
    fun setActiveShiftLoadCount(count: Int, targetDateEpochDay: Long? = null) {
        val (weekStartEpochDay, dayIndex) = getPayPeriodDayInfo(targetDateEpochDay)
        setDayLoadCount(weekStartEpochDay, dayIndex, count.coerceAtLeast(0))
    }

    fun addMiscEarning(weekStartEpochDay: Long, title: String, amount: Double) {
        if (title.isBlank() || amount <= 0.0) return
        viewModelScope.launch {
            val current = repository.getPayWeekRecord(weekStartEpochDay) ?: PayWeekRecordEntity(weekStartEpochDay = weekStartEpochDay)
            val updated = current.withAddedMiscEarning(MiscEarningItem(title = title.trim(), amount = amount))
            repository.upsertPayWeekRecord(updated)
        }
    }

    fun removeMiscEarning(weekStartEpochDay: Long, itemId: String) {
        viewModelScope.launch {
            val current = repository.getPayWeekRecord(weekStartEpochDay) ?: return@launch
            val updated = current.withRemovedMiscEarning(itemId)
            repository.upsertPayWeekRecord(updated)
        }
    }

    fun updateNetPayEstimationSettings(
        enabled: Boolean,
        fedRate: Double,
        stateRate: Double,
        cityRate: Double
    ) {
        val updated = driverSettings.value.copy(
            netPayEstimationEnabled = enabled,
            federalTaxRatePercent = fedRate.coerceIn(0.0, 100.0),
            stateProvinceTaxRatePercent = stateRate.coerceIn(0.0, 100.0),
            cityTaxRatePercent = cityRate.coerceIn(0.0, 100.0)
        )
        updateDriverSettings(updated)
    }

    fun saveDvir(
        inspectionType: String,
        truckNumber: String,
        trailerNumber: String,
        odometer: Int,
        isSatisfactory: Boolean,
        defectsSummary: String,
        failedItems: List<String>,
        driverSignature: String,
        vehicleType: String = DvirInspectionEntity.VEHICLE_TRUCK
    ) {
        viewModelScope.launch {
            val currentShiftId = activeShift.value?.id ?: 0L
            repository.saveDvir(
                shiftId = currentShiftId,
                inspectionType = inspectionType,
                truckNumber = truckNumber,
                trailerNumber = trailerNumber,
                odometer = odometer,
                isSatisfactory = isSatisfactory,
                defectsSummary = defectsSummary,
                failedItems = failedItems,
                driverSignature = driverSignature,
                vehicleType = vehicleType
            )
        }
    }

    fun saveBothDvir(
        inspectionType: String,
        truckNumber: String,
        trailerNumber: String,
        odometer: Int,
        isSatisfactory: Boolean,
        defectsSummary: String,
        failedItems: List<String>,
        driverSignature: String
    ) {
        viewModelScope.launch {
            val currentShiftId = activeShift.value?.id ?: 0L
            // 1. Truck DVIR
            repository.saveDvir(
                shiftId = currentShiftId,
                inspectionType = inspectionType,
                truckNumber = truckNumber,
                trailerNumber = "",
                odometer = odometer,
                isSatisfactory = isSatisfactory,
                defectsSummary = defectsSummary,
                failedItems = failedItems.filter { !it.contains("trailer", ignoreCase = true) },
                driverSignature = driverSignature,
                vehicleType = DvirInspectionEntity.VEHICLE_TRUCK
            )
            // 2. Trailer DVIR
            repository.saveDvir(
                shiftId = currentShiftId,
                inspectionType = inspectionType,
                truckNumber = "",
                trailerNumber = trailerNumber,
                odometer = odometer,
                isSatisfactory = isSatisfactory,
                defectsSummary = defectsSummary,
                failedItems = failedItems.filter { it.contains("trailer", ignoreCase = true) },
                driverSignature = driverSignature,
                vehicleType = DvirInspectionEntity.VEHICLE_TRAILER
            )
        }
    }

    fun deleteDvir(dvirId: Long) {
        viewModelScope.launch {
            repository.deleteDvirById(dvirId)
        }
    }

    fun certifyDvirRepair(
        dvir: DvirInspectionEntity,
        repairStatus: String,
        certifiedBy: String,
        repairNotes: String
    ) {
        viewModelScope.launch {
            val updated = dvir.copy(
                repairStatus = repairStatus,
                repairCertifiedBy = certifiedBy.trim().ifBlank {
                    driverSettings.value.driverName.ifBlank {
                        com.danielsapps.airmile1337.util.AppLocalization.getStrings(driverSettings.value.appLanguage).pdfDvirAuthorizedMechanicFallback
                    }
                },
                repairNotes = repairNotes.trim(),
                repairedAtMillis = System.currentTimeMillis()
            )
            repository.updateDvir(updated)
        }
    }

    suspend fun acquireCurrentGpsLocation(): android.location.Location? {
        return geofenceManager.acquireCurrentLocation()
    }

    fun updateDriverSettings(settings: DriverSettingsEntity) {
        viewModelScope.launch {
            val oldSettings = _driverSettings.value
            repository.updateDriverSettings(settings)
            _driverSettings.value = settings

            if (oldSettings.terminalLatitude != settings.terminalLatitude ||
                oldSettings.terminalLongitude != settings.terminalLongitude ||
                oldSettings.defaultBaseOfOperations != settings.defaultBaseOfOperations ||
                oldSettings.geofencingEnabled != settings.geofencingEnabled ||
                oldSettings.countryMode != settings.countryMode
            ) {
                if (settings.geofencingEnabled) {
                    geofenceManager.registerGeofences(
                        settings.terminalLatitude,
                        settings.terminalLongitude,
                        settings.isCanada()
                    )
                    pingGpsLocationInternal(activeShift.value, settings)
                } else {
                    stopAdaptiveGpsLoop()
                }
            }
            refreshComplianceData()

            // Debounce rolling local backup snapshot so rapid UI toggles/edits coalesce into a single write
            autoBackupDebounceJob?.cancel()
            autoBackupDebounceJob = viewModelScope.launch {
                delay(1500.milliseconds)
                exportManager.writeAutoSaveRollingBackup(settings)
            }
        }
    }

    // --- Multi-Profile Operations ---

    fun switchProfile(
        profileId: Int,
        enteredPin: String? = null,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val target = repository.getDriverSettingsDirect(profileId)
            val strings = com.danielsapps.airmile1337.util.AppLocalization.getStrings(driverSettings.value.appLanguage)
            if (target.pinCode.isNotBlank()) {
                if (enteredPin == null || enteredPin.trim() != target.pinCode.trim()) {
                    onResult(false, String.format(strings.pinErrorIncorrectForDriverFormat, target.driverName.ifBlank { strings.profileFallbackDriverName }))
                    return@launch
                }
            }
            repository.setActiveProfileId(profileId)
            _driverSettings.value = target
            onResult(true, null)
        }
    }

    fun createNewDriverProfile(
        name: String,
        pinCode: String = "",
        defaultTruck: String = "",
        onResult: (DriverSettingsEntity) -> Unit
    ) {
        viewModelScope.launch {
            val created = repository.createNewProfile(name, pinCode, defaultTruck)
            repository.setActiveProfileId(created.id)
            _driverSettings.value = created
            onResult(created)
        }
    }

    fun deleteDriverProfile(profileId: Int, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteProfile(profileId)
            onComplete()
        }
    }

    fun mergeDriverProfiles(
        sourceId: Int,
        destinationId: Int,
        sourcePin: String? = null,
        destPin: String? = null,
        context: android.content.Context? = null,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val source = repository.getDriverSettingsDirect(sourceId)
            val dest = repository.getDriverSettingsDirect(destinationId)
            val strings = com.danielsapps.airmile1337.util.AppLocalization.getStrings(driverSettings.value.appLanguage)

            if (source.pinCode.isNotBlank() && (sourcePin == null || sourcePin.trim() != source.pinCode.trim())) {
                onResult(false, String.format(strings.mergeErrorIncorrectSourcePinFormat, source.driverName.ifBlank { String.format(strings.activeDriverChipFormat, sourceId) }))
                return@launch
            }

            if (dest.pinCode.isNotBlank() && (destPin == null || destPin.trim() != dest.pinCode.trim())) {
                onResult(false, String.format(strings.mergeErrorIncorrectDestPinFormat, dest.driverName.ifBlank { String.format(strings.activeDriverChipFormat, destinationId) }))
                return@launch
            }

            // Create pre-merge safety backup to cache/backups on IO dispatcher
            if (context != null) {
                exportManager.createPreMergeSafetyBackup(context, sourceId, destinationId, source)
            }

            repository.mergeProfiles(sourceId, destinationId)
            onResult(true, String.format(strings.mergeSuccessIntoDestFormat, dest.driverName.ifBlank { String.format(strings.activeDriverChipFormat, destinationId) }))
        }
    }

    fun updateProfilePin(profileId: Int, newPin: String) {
        viewModelScope.launch {
            val target = repository.getDriverSettingsDirect(profileId)
            val updated = target.copy(pinCode = newPin.trim())
            repository.updateDriverSettings(updated)
            if (profileId == repository.activeProfileId) {
                _driverSettings.value = updated
            }
        }
    }

    fun updatePinScopes(
        appLaunch: Boolean,
        inspectionExit: Boolean,
        payrollTab: Boolean
    ) {
        viewModelScope.launch {
            val current = repository.getDriverSettingsDirect()
            val updated = current.copy(
                pinRequireOnAppLaunch = appLaunch,
                pinRequireOnInspectionExit = inspectionExit,
                pinRequireOnPayrollTab = payrollTab
            )
            repository.updateDriverSettings(updated)
            _driverSettings.value = updated
        }
    }

    fun toggleProfileAutoBackup(profileId: Int, enabled: Boolean) {
        viewModelScope.launch {
            val target = repository.getDriverSettingsDirect(profileId)
            val updated = target.copy(isAutoBackupEnabled = enabled)
            repository.updateDriverSettings(updated)
            if (profileId == repository.activeProfileId) {
                _driverSettings.value = updated
            }
        }
    }

    fun toggleMultiProfileEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val current = repository.getDriverSettingsDirect()
            val updated = current.copy(isMultiProfileEnabled = enabled)
            repository.updateDriverSettings(updated)
            _driverSettings.value = updated
        }
    }

    fun toggleSharedFleetEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val current = repository.getDriverSettingsDirect()
            val updated = current.copy(isSharedFleetEnabled = enabled)
            repository.updateDriverSettings(updated)
            _driverSettings.value = updated
        }
    }

    fun updateBackupFolder(treeUri: android.net.Uri, displayName: String) {
        val current = driverSettings.value
        val updated = current.copy(
            backupFolderUri = treeUri.toString(),
            backupFolderDisplayName = displayName
        )
        updateDriverSettings(updated)
    }

    suspend fun purgeRecordsOlderThan8Months(): ShortHaulRepository.PurgeResult {
        val result = repository.purgeRecordsOlderThan8Months()
        val current = driverSettings.value
        updateDriverSettings(current.copy(lastAutoPurgeMillis = System.currentTimeMillis()))
        return result
    }

    fun dismissNotificationReminder() {
        val current = driverSettings.value
        updateDriverSettings(current.copy(notificationReminderDismissed = true))
    }

    fun resetNotificationReminder() {
        val current = driverSettings.value
        updateDriverSettings(current.copy(notificationReminderDismissed = false))
    }
}
