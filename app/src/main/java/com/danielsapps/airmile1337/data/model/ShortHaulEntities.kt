package com.danielsapps.airmile1337.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a daily short-haul shift under FMCSA 49 CFR § 395.1(e)(1).
 * Specifically records:
 * - Reporting time (Sign In / On Duty)
 * - Release time (Sign Out / Off Duty)
 * - Base of operations location (normal work reporting terminal)
 * - Total on-duty hours
 * - Strict adherence to the 14-consecutive-hour window
 */
@Entity(
    tableName = "short_haul_shifts",
    indices = [
        Index("dateEpochDay"),
        Index("signInTimeMillis"),
        Index("status"),
        Index("driverProfileId"),
        Index(value = ["driverProfileId", "status", "signInTimeMillis"]),
        Index(value = ["driverProfileId", "dateEpochDay", "signInTimeMillis"])
    ]
)
data class ShortHaulShiftEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val driverProfileId: Int = 1,
    val dateEpochDay: Long, // Epoch day for fast grouping & preceding 7-day calculations
    val baseOfOperations: String, // Normal work reporting location
    val signInTimeMillis: Long, // Time driver reports for duty
    val signOutTimeMillis: Long? = null, // Time driver is released from duty
    val totalOnDutyMinutes: Int = 0, // Total hours/minutes driver was on duty (net of offDutyBreakMinutes)
    val truckNumber: String = "",
    val trailerNumber: String = "",
    val trailersUsed: String = "", // Comma-delimited list of additional trailers used during shift
    val carrierName: String = "",
    val usdotNumber: String = "",
    val startOdometer: Int = 0,
    val endOdometer: Int = 0,
    val is150AirMileConfirmed: Boolean = true, // Confirmed <= 150 air miles (172.6 statute miles)
    val status: String = STATUS_ON_DUTY, // ON_DUTY or OFF_DUTY
    val notes: String = "", // User-entered shift remarks/notes
    val generatedNotes: String = "", // System-generated notes (breaks, loads, resumed shift, off-duty spans)
    val lastAutoSaveMillis: Long = 0L, // Periodic background database auto-save timestamp
    val offDutyBreakMinutes: Int = 0, // Cumulative intra-shift off-duty break/meal minutes
    val breakStartTimeMillis: Long = 0L // Non-zero when driver is currently on an intra-shift off-duty break
) {
    val isOnBreak: Boolean get() = breakStartTimeMillis > 0L

    val userNotes: String
        get() = GeneratedShiftNotes.splitLegacyNotes(notes, generatedNotes).first

    val effectiveGeneratedNotes: String
        get() = GeneratedShiftNotes.splitLegacyNotes(notes, generatedNotes).second

    val combinedNotes: String
        get() = listOf(userNotes, effectiveGeneratedNotes)
            .filter { it.isNotBlank() }
            .joinToString("\n")

    fun getLocalizedGeneratedNotes(
        strings: com.danielsapps.airmile1337.util.AppStrings,
        includeOffDutyLabel: Boolean = true
    ): String = GeneratedShiftNotes.formatLocalized(
        generatedNotes = effectiveGeneratedNotes,
        strings = strings,
        includeOffDutyLabel = includeOffDutyLabel
    )

    fun getLocalizedCombinedNotes(
        strings: com.danielsapps.airmile1337.util.AppStrings,
        includeOffDutyLabel: Boolean = false,
        separator: String = " • "
    ): String {
        val uNotes = userNotes
        val gNotes = getLocalizedGeneratedNotes(strings, includeOffDutyLabel = includeOffDutyLabel)
            .replace("\n", separator)
        return listOf(uNotes, gNotes)
            .filter { it.isNotBlank() }
            .joinToString(separator)
    }

    fun getTotalBreakMinutesAt(nowMillis: Long = System.currentTimeMillis()): Int {
        val activeBreakMins = if (breakStartTimeMillis > 0L) {
            ((nowMillis - breakStartTimeMillis) / 60_000L).toInt().coerceAtLeast(0)
        } else 0
        return (offDutyBreakMinutes + activeBreakMins).coerceAtLeast(0)
    }

    fun getAllTrailersList(): List<String> {
        val list = mutableListOf<String>()
        if (trailerNumber.isNotBlank()) list.add(trailerNumber.trim())
        if (trailersUsed.isNotBlank()) {
            trailersUsed.split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() && !list.contains(it) }
                .forEach { list.add(it) }
        }
        return list
    }

    val windowElapsedMinutes: Int
        get() = if (signOutTimeMillis != null && signOutTimeMillis > signInTimeMillis) {
            maxOf(((signOutTimeMillis - signInTimeMillis) / 60_000L).toInt(), totalOnDutyMinutes)
        } else {
            totalOnDutyMinutes + offDutyBreakMinutes
        }

    fun isCompliant14h(isCanada: Boolean = false): Boolean =
        if (isCanada) {
            totalOnDutyMinutes <= MAX_SHIFT_MINUTES && windowElapsedMinutes <= MAX_16H_SHIFT_MINUTES
        } else {
            windowElapsedMinutes <= MAX_SHIFT_MINUTES && totalOnDutyMinutes <= MAX_SHIFT_MINUTES
        }

    fun is16hExemptionUsed(isCanada: Boolean = false): Boolean =
        if (isCanada) {
            false
        } else {
            windowElapsedMinutes > MAX_SHIFT_MINUTES &&
                windowElapsedMinutes <= MAX_16H_SHIFT_MINUTES &&
                totalOnDutyMinutes <= MAX_16H_SHIFT_MINUTES &&
                is150AirMileConfirmed
        }

    fun isShiftCompliant(isCanada: Boolean = false): Boolean =
        isCompliant14h(isCanada) || is16hExemptionUsed(isCanada)

    fun isOffDutyShift(): Boolean = status == STATUS_OFF_DUTY && totalOnDutyMinutes == 0

    fun isWorkedShift(): Boolean = status == STATUS_ON_DUTY || totalOnDutyMinutes > 0

    companion object {
        const val STATUS_ON_DUTY = "ON_DUTY"
        const val STATUS_OFF_DUTY = "OFF_DUTY"
        const val MAX_SHIFT_MINUTES = 14 * 60 // 14 consecutive hours = 840 minutes
        const val MAX_16H_SHIFT_MINUTES = 16 * 60 // 16 consecutive hours = 960 minutes
    }
}

/**
 * Keyed, self-updating manager for system-generated shift notes.
 * Ensures each automatic note producer (off-duty breaks, load counter, resumed shift, off-duty spans)
 * updates or removes its own entry in-place rather than duplicating entries, while keeping
 * user-entered remarks completely separate and supporting dynamic 60-language localization.
 */
object GeneratedShiftNotes {
    private const val KEY_OFF_DUTY = "OFF_DUTY"
    private const val KEY_RESUMED = "RESUMED"
    private const val KEY_BREAKS = "BREAKS"
    private const val KEY_LOADS = "LOADS"

    private val BREAKS_REGEX = Regex("""^Off-Duty Breaks:\s*(\d+)m$""", RegexOption.IGNORE_CASE)
    private val LOADS_REGEX = Regex("""^Loads Completed:\s*(\d+)$""", RegexOption.IGNORE_CASE)
    private val RESUMED_REGEX = Regex("""^Resumed shift after\s*(\d+)m off-duty break$""", RegexOption.IGNORE_CASE)
    private val OFF_DUTY_SPAN_REGEX = Regex("""^Off[- ]Duty(?:\s*(\([^)]+\)))?$""", RegexOption.IGNORE_CASE)

    private val KEY_ORDER = listOf(KEY_OFF_DUTY, KEY_RESUMED, KEY_BREAKS, KEY_LOADS)

    private fun classifySegment(segment: String): Pair<String, String>? {
        val trimmed = segment.trim()
        if (trimmed.isBlank()) return null
        BREAKS_REGEX.matchEntire(trimmed)?.let { match ->
            val mins = match.groupValues[1].toIntOrNull() ?: 0
            return if (mins > 0) KEY_BREAKS to "Off-Duty Breaks: ${mins}m" else null
        }
        LOADS_REGEX.matchEntire(trimmed)?.let { match ->
            val count = match.groupValues[1].toIntOrNull() ?: 0
            return if (count > 0) KEY_LOADS to "Loads Completed: $count" else null
        }
        RESUMED_REGEX.matchEntire(trimmed)?.let { match ->
            val mins = match.groupValues[1].toIntOrNull() ?: 0
            return KEY_RESUMED to "Resumed shift after ${mins}m off-duty break"
        }
        OFF_DUTY_SPAN_REGEX.matchEntire(trimmed)?.let { match ->
            val paren = match.groupValues[1].trim()
            val normalized = if (paren.isNotBlank()) "Off Duty $paren" else "Off Duty"
            return KEY_OFF_DUTY to normalized
        }
        return null
    }

    private fun tokenize(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return raw.split("\n")
            .flatMap { line -> line.split(Regex("""\s*•\s*""")) }
            .map { it.trim() }
            .filter { it.isNotBlank() }
    }

    private fun parseGeneratedMap(rawGenerated: String): LinkedHashMap<String, String> {
        val map = LinkedHashMap<String, String>()
        for (token in tokenize(rawGenerated)) {
            val classified = classifySegment(token)
            if (classified != null) {
                map[classified.first] = classified.second
            } else {
                map["OTHER:$token"] = token
            }
        }
        return map
    }

    private fun serializeGeneratedMap(map: LinkedHashMap<String, String>): String {
        val ordered = mutableListOf<String>()
        for (key in KEY_ORDER) {
            map[key]?.let { ordered.add(it) }
        }
        for ((k, v) in map) {
            if (k.startsWith("OTHER:")) ordered.add(v)
        }
        return ordered.joinToString("\n")
    }

    /**
     * Splits a legacy or mixed `notes` string into `Pair(cleanUserNotes, cleanGeneratedNotes)`,
     * deduplicating any repeated generated segments by keeping the most recent value for each key.
     */
    fun splitLegacyNotes(rawNotes: String, existingGenerated: String = ""): Pair<String, String> {
        val generatedMap = parseGeneratedMap(existingGenerated)
        if (rawNotes.isBlank()) {
            return "" to serializeGeneratedMap(generatedMap)
        }

        val userLines = mutableListOf<String>()
        for (line in rawNotes.split("\n")) {
            val subTokens = line.split(Regex("""\s*•\s*""")).map { it.trim() }.filter { it.isNotBlank() }
            val remainingUserSubTokens = mutableListOf<String>()
            for (token in subTokens) {
                val classified = classifySegment(token)
                if (classified != null) {
                    generatedMap[classified.first] = classified.second
                } else {
                    if (!remainingUserSubTokens.contains(token)) {
                        remainingUserSubTokens.add(token)
                    }
                }
            }
            if (remainingUserSubTokens.isNotEmpty()) {
                val rebuiltLine = remainingUserSubTokens.joinToString(" • ")
                if (!userLines.contains(rebuiltLine)) {
                    userLines.add(rebuiltLine)
                }
            }
        }

        return userLines.joinToString("\n") to serializeGeneratedMap(generatedMap)
    }

    fun withBreakMinutes(currentGenerated: String, breakMinutes: Int): String {
        val map = parseGeneratedMap(currentGenerated)
        if (breakMinutes > 0) {
            map[KEY_BREAKS] = "Off-Duty Breaks: ${breakMinutes}m"
        } else {
            map.remove(KEY_BREAKS)
        }
        return serializeGeneratedMap(map)
    }

    fun withLoadsCompleted(currentGenerated: String, loadCount: Int): String {
        val map = parseGeneratedMap(currentGenerated)
        if (loadCount > 0) {
            map[KEY_LOADS] = "Loads Completed: $loadCount"
        } else {
            map.remove(KEY_LOADS)
        }
        return serializeGeneratedMap(map)
    }

    fun withResumedBreak(currentGenerated: String, interimBreakMinutes: Int): String {
        val map = parseGeneratedMap(currentGenerated)
        map[KEY_RESUMED] = "Resumed shift after ${interimBreakMinutes.coerceAtLeast(0)}m off-duty break"
        return serializeGeneratedMap(map)
    }

    fun withOffDutySpan(currentGenerated: String, spanLabel: String): String {
        val map = parseGeneratedMap(currentGenerated)
        val trimmed = spanLabel.trim()
        if (trimmed.isNotBlank()) {
            val classified = classifySegment(trimmed)
            map[KEY_OFF_DUTY] = classified?.second ?: trimmed
        } else {
            map.remove(KEY_OFF_DUTY)
        }
        return serializeGeneratedMap(map)
    }

    fun withoutOffDutySpan(currentGenerated: String): String {
        val map = parseGeneratedMap(currentGenerated)
        map.remove(KEY_OFF_DUTY)
        return serializeGeneratedMap(map)
    }

    /**
     * Dynamically formats canonical generated notes into the active UI or PDF report language
     * across all 60 supported languages using [com.danielsapps.airmile1337.util.AppStrings].
     */
    fun formatLocalized(
        generatedNotes: String,
        strings: com.danielsapps.airmile1337.util.AppStrings,
        includeOffDutyLabel: Boolean = true
    ): String {
        if (generatedNotes.isBlank()) return ""
        val map = parseGeneratedMap(generatedNotes)
        val lines = mutableListOf<String>()

        if (includeOffDutyLabel) {
            map[KEY_OFF_DUTY]?.let { rawOffDuty ->
                val match = OFF_DUTY_SPAN_REGEX.matchEntire(rawOffDuty)
                val paren = match?.groupValues?.getOrNull(1)?.trim().orEmpty()
                val localized = when {
                    paren.equals("(No hours worked)", ignoreCase = true) -> strings.offDutyEntryNotes
                    paren.isNotBlank() -> "${strings.offDutyDayLabel} $paren"
                    else -> strings.offDutyDayLabel
                }
                lines.add(localized)
            }
        }

        map[KEY_RESUMED]?.let { rawResumed ->
            val mins = RESUMED_REGEX.matchEntire(rawResumed)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
            val elapsedText = try {
                String.format(java.util.Locale.US, strings.incompleteRestElapsedFormat, "${mins}m")
            } catch (_: Throwable) {
                "${mins}m"
            }
            lines.add("${strings.resumeOnDutyButton} ($elapsedText)")
        }

        map[KEY_BREAKS]?.let { rawBreaks ->
            val mins = BREAKS_REGEX.matchEntire(rawBreaks)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
            if (mins > 0) {
                val label = strings.offDutyBreaksHeader.trimEnd(':').trim()
                lines.add("$label: ${mins}m")
            }
        }

        map[KEY_LOADS]?.let { rawLoads ->
            val count = LOADS_REGEX.matchEntire(rawLoads)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
            if (count > 0) {
                val countFormatted = try {
                    String.format(java.util.Locale.US, strings.pdfMasterPayLoadsFormat, count)
                } catch (_: Throwable) {
                    "$count"
                }
                lines.add("${strings.loadCounterTitle}: $countFormatted")
            }
        }

        for ((k, v) in map) {
            if (k.startsWith("OTHER:")) lines.add(v)
        }

        return lines.joinToString("\n")
    }
}

/**
 * Driver Vehicle Inspection Report (DVIR) compliant with 49 CFR § 396.11 & NSC Standard 13.
 */
@Entity(
    tableName = "dvir_inspections",
    indices = [
        Index("timestampMillis"),
        Index("shiftId"),
        Index("driverProfileId"),
        Index(value = ["driverProfileId", "timestampMillis"])
    ]
)
data class DvirInspectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val driverProfileId: Int = 1,
    val shiftId: Long,
    val timestampMillis: Long,
    val inspectionType: String, // PRE-TRIP or POST-TRIP (or legacy PRE_TRIP / POST_TRIP)
    val truckNumber: String,
    val trailerNumber: String,
    val odometer: Int,
    val isSatisfactory: Boolean, // No safety defects affecting safe operation
    val defectsSummary: String = "",
    val failedItems: String = "", // Comma-delimited list of checked defect items
    val driverSignature: String,
    val vehicleType: String = VEHICLE_TRUCK,
    val repairStatus: String = "", // "", "CORRECTED", or "NOT_NEEDED" (§ 396.11(a)(3) / NSC Standard 13)
    val repairCertifiedBy: String = "",
    val repairNotes: String = "",
    val repairedAtMillis: Long = 0L
) {
    val normalizedType: String get() = normalizeInspectionType(inspectionType)
    fun localizedType(strings: com.danielsapps.airmile1337.util.AppStrings): String =
        when (normalizedType) {
            TYPE_POST_TRIP -> strings.pdfDvirTypePostTrip
            TYPE_PRE_TRIP -> strings.pdfDvirTypePreTrip
            else -> inspectionType
        }
    val isDefectResolved: Boolean
        get() = isSatisfactory || repairStatus == REPAIR_STATUS_CORRECTED || repairStatus == REPAIR_STATUS_NOT_NEEDED

    companion object {
        const val TYPE_PRE_TRIP = "PRE-TRIP"
        const val TYPE_POST_TRIP = "POST-TRIP"

        const val VEHICLE_TRUCK = "TRUCK"
        const val VEHICLE_TRAILER = "TRAILER"

        const val REPAIR_STATUS_CORRECTED = "CORRECTED"
        const val REPAIR_STATUS_NOT_NEEDED = "NOT_NEEDED"

        fun normalizeInspectionType(type: String): String {
            return when (type.uppercase().replace('_', '-').trim()) {
                "PRE-TRIP" -> TYPE_PRE_TRIP
                "POST-TRIP" -> TYPE_POST_TRIP
                else -> type
            }
        }
    }
}

/**
 * Carrier Profile representation for multi-carrier trucking support.
 */
data class CarrierProfile(
    val id: String = java.util.UUID.randomUUID().toString(),
    val carrierName: String = "",
    val usdotNumber: String = "",
    val baseOfOperations: String = ""
)

/**
 * Driver and carrier profile settings for automated timecard headers.
 */
@Entity(tableName = "driver_settings")
data class DriverSettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val driverName: String = "",
    val carrierName: String = "",
    val usdotNumber: String = "",
    val defaultBaseOfOperations: String = "",
    val defaultTruckNumber: String = "",
    val defaultTrailerNumber: String = "",
    val savedTrailers: String = "", // Comma-delimited saved fleet trailers
    val carrierProfilesJson: String = "", // Semicolon/pipe-delimited multi-carrier list
    val activeCarrierIndex: Int = 0,
    val themeMode: String = THEME_OLED_DARK,
    val terminalLatitude: Double = 42.3314, // Home Terminal Geofence Latitude
    val terminalLongitude: Double = -83.0458, // Home Terminal Geofence Longitude
    val noaaLatitude: Double = 42.3314, // NOAA Solar Theme Latitude
    val noaaLongitude: Double = -83.0458, // NOAA Solar Theme Longitude
    val selectedPresetName: String = "Detroit (default)",
    val persistentNotificationEnabled: Boolean = true,
    val persistentNotificationIntervalMinutes: Int = 1, // 1, 5, or 15 minutes update cadence
    // Formatting Preferences
    val timeFormatPref: String = TIME_FORMAT_SYSTEM, // SYSTEM, 12H, or 24H
    // Payday & overtime configuration
    val paydayStartDayOfWeek: Int = 7, // 7 = Sunday, 6 = Saturday
    val paydayEndDayOfWeek: Int = 6,
    val showPayTab: Boolean = true,
    val hourlyPayRate: Double = 0.0,
    val weeklyOvertimeEnabled: Boolean = true,
    val weeklyOvertimeThresholdHours: Double = 40.0,
    val overtimeMultiplier: Double = 1.5,
    val dailyOvertimeEnabled: Boolean = false,
    val dailyOvertimeThresholdHours: Double = 8.0,
    val countryMode: String = COUNTRY_USA, // USA or CANADA
    val hasPromptedCountrySelection: Boolean = false,
    val appLanguage: String = LANGUAGE_EN,
    val hasPromptedLanguageSelection: Boolean = false,
    // Custom theme and auto day/night targets
    val autoDayThemeTarget: String = TARGET_DAY_LIGHT,
    val autoNightThemeTarget: String = TARGET_NIGHT_DARK,
    val customThemeSyncDayNight: Boolean = true,
    val customDayColorsJson: String = "",
    val customNightColorsJson: String = "",
    val showFuelTab: Boolean = false,
    val showDvirTab: Boolean = false,
    val quickFuelFillOnDashboard: Boolean = false,
    val payCalculationMode: String = PAY_MODE_HOURLY,
    val dailyPayRate: Double = 0.0,
    val perLoadPayRate: Double = 0.0,
    val fuelTargetMpg: Double = 7.0,
    val fuelWarningMpg: Double = 5.5,
    val fuelTargetL100km: Double = 35.0,
    val fuelWarningL100km: Double = 42.0,
    val backupFolderUri: String = "",
    val backupFolderDisplayName: String = "",
    val scheduledBackupEnabled: Boolean = false,
    val scheduledBackupFrequency: String = "WEEKLY", // "WEEKLY" or "MONTHLY"
    val scheduledBackupIncludeBak: Boolean = true,
    val scheduledBackupIncludePdf: Boolean = true,
    val lastScheduledBackupMillis: Long = 0L,
    val autoPurge8MonthsEnabled: Boolean = false,
    val lastAutoPurgeMillis: Long = 0L,
    val notificationReminderDismissed: Boolean = false,
    // Net Pay Estimation
    val netPayEstimationEnabled: Boolean = false,
    val federalTaxRatePercent: Double = 0.0,
    val stateProvinceTaxRatePercent: Double = 0.0,
    val cityTaxRatePercent: Double = 0.0,
    // Manual Hours Override (Non-driver / anyone calculator mode)
    val manualHosOverrideEnabled: Boolean = false,
    // Daily DVIR Warning toggle (default: false/off)
    val dvirWarningEnabled: Boolean = false,
    // Background Geofencing & 8-in-30 Days Exemption tracking (default: false/off)
    val geofencingEnabled: Boolean = false,
    val geofencePingIntervalLayer1Minutes: Int = 55, // Hub (0-5 mi / 0-8 km)
    val geofencePingIntervalLayer2Minutes: Int = 20, // Corridor (5-140 mi / 8-130 km)
    val geofencePingIntervalLayer3Minutes: Int = 4,  // Buffer (140-172.6 mi / 130-160 km)
    val geofencePingIntervalLayer4Minutes: Int = 45, // Exceeded (>172.6 mi / >160 km)
    val geofenceNotifyLayer3Buffer: Boolean = true,  // Buffer warning notification toggle
    val geofenceNotifyLayer4Exceeded: Boolean = true, // Exceeded boundary notification toggle
    // Multi-profile, PIN protection, and shared fleet synchronization
    val pinCode: String = "",
    val isAutoBackupEnabled: Boolean = true,
    val isMultiProfileEnabled: Boolean = false,
    val isSharedFleetEnabled: Boolean = true,
    val activeProfileId: Int = 1,
    val hasPromptedInitialSetup: Boolean = false,
    val hasSeenAppFeatures: Boolean = false,
    val enableLoadCounter: Boolean = false,
    val lastSaveTrailerDefault: Boolean = false,
    val weeklyCycleRule: String = CYCLE_US_70H_8D, // US_70H_8D, US_60H_7D, or CA_70H_7D
    val terminalTimeZoneId: String = "", // Home Terminal IANA Time Zone ID (blank = device system default)
    // Granular PIN protection scopes (applicable to both single-driver and multi-profile modes)
    val pinRequireOnAppLaunch: Boolean = false,
    val pinRequireOnInspectionExit: Boolean = true,
    val pinRequireOnPayrollTab: Boolean = false
) {
    fun hasActivePin(): Boolean = pinCode.isNotBlank()
    fun isPinRequiredForAppLaunch(): Boolean = pinCode.isNotBlank() && pinRequireOnAppLaunch
    fun isPinRequiredForInspectionExit(): Boolean = pinCode.isNotBlank() && pinRequireOnInspectionExit
    fun isPinRequiredForPayrollTab(): Boolean = pinCode.isNotBlank() && pinRequireOnPayrollTab
    fun areAllPinScopesEnabled(): Boolean =
        pinRequireOnAppLaunch && pinRequireOnInspectionExit && pinRequireOnPayrollTab

    fun isCanada(): Boolean = countryMode == COUNTRY_CANADA
    fun getDistanceUnit(): String = if (isCanada()) "km" else "mi"
    fun getExemptionRadiusLabel(): String = if (isCanada()) "160 km Radius" else "150 Air-Mile (172.6 mi)"
    fun getExemptionRadiusLabel(strings: com.danielsapps.airmile1337.util.AppStrings): String =
        if (isCanada()) strings.exemptionRadiusCanadaLabel else strings.exemptionRadiusUsLabel
    fun getStatutoryBoundaryDistance(): Double = if (isCanada()) 160.0 else 172.6
    fun getStatutoryBoundaryUnit(): String = if (isCanada()) "km" else "mi"
    fun getRegulationCitation(): String = if (isCanada()) "SOR/2005-313 s. 77(3)" else "49 CFR § 395.1(e)(1)"
    fun getCarrierNumberLabel(): String = if (isCanada()) "NSC / CVOR / Safety Fitness #" else "USDOT Number"
    fun getCarrierNumberLabel(strings: com.danielsapps.airmile1337.util.AppStrings): String =
        if (isCanada()) strings.pdfCarrierNumberCanadaLabel else strings.pdfCarrierNumberUsLabel
    fun getDvirStandardLabel(): String = if (isCanada()) "NSC Standard 13 Daily Inspection" else "FMCSA § 396.11 DVIR"
    fun getDvirStandardLabel(strings: com.danielsapps.airmile1337.util.AppStrings): String =
        if (isCanada()) strings.pdfDvirStandardCanadaLabel else strings.pdfDvirStandardUsLabel
    fun getRequiredRestHours(): Int = if (isCanada()) 8 else 10
    fun getShiftWindowMaxMinutes(): Int = if (isCanada()) 16 * 60 else 14 * 60
    fun getMaxOnDutyMinutes(): Int = 14 * 60

    fun resolveTerminalZoneId(): java.time.ZoneId {
        if (terminalTimeZoneId.isNotBlank()) {
            try {
                return java.time.ZoneId.of(terminalTimeZoneId.trim())
            } catch (_: Exception) {
                // Fallback to address/coordinate detection
            }
        }
        val detected = com.danielsapps.airmile1337.util.TerminalPresets.detectTimeZoneId(
            address = defaultBaseOfOperations,
            lat = terminalLatitude,
            lng = terminalLongitude
        )
        if (!detected.isNullOrBlank()) {
            try {
                return java.time.ZoneId.of(detected)
            } catch (_: Exception) {
                // Fallback to system default
            }
        }
        return java.time.ZoneId.systemDefault()
    }

    fun getEffectiveCycleMaxMinutes(): Int {
        return when {
            isCanada() -> 70 * 60
            weeklyCycleRule == CYCLE_US_60H_7D -> 60 * 60
            else -> 70 * 60
        }
    }

    fun getEffectiveCycleDays(): Int {
        return when {
            isCanada() -> 7
            weeklyCycleRule == CYCLE_US_60H_7D -> 7
            else -> 8
        }
    }

    fun getCycleResetHours(): Int = if (isCanada()) 36 else 34

    fun getCycleLabel(): String {
        return when {
            isCanada() -> "70h / 7-Day (NSC Cycle 1)"
            weeklyCycleRule == CYCLE_US_60H_7D -> "60h / 7-Day (§ 395.3(b)(1))"
            else -> "70h / 8-Day (§ 395.3(b)(2))"
        }
    }

    fun getCycleLabel(strings: com.danielsapps.airmile1337.util.AppStrings): String {
        return when {
            isCanada() -> strings.pdfCycleCanadaLabel
            weeklyCycleRule == CYCLE_US_60H_7D -> strings.pdfCycleUs60h7dLabel
            else -> strings.pdfCycleUs70h8dLabel
        }
    }

    fun getSavedTrailersList(): List<String> {
        if (savedTrailers.isBlank()) return emptyList()
        return savedTrailers.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    fun getCustomDayPalette(): com.danielsapps.airmile1337.ui.theme.CustomThemePalette =
        com.danielsapps.airmile1337.ui.theme.CustomThemePalette.fromJson(customDayColorsJson, isDay = true)

    fun getCustomNightPalette(): com.danielsapps.airmile1337.ui.theme.CustomThemePalette =
        com.danielsapps.airmile1337.ui.theme.CustomThemePalette.fromJson(customNightColorsJson, isDay = false)

    companion object {
        const val COUNTRY_USA = "USA"
        const val COUNTRY_CANADA = "CANADA"

        const val LANGUAGE_EN = "en"

        const val THEME_OLED_DARK = "OLED_DARK"
        const val THEME_LIGHT = "LIGHT"
        const val THEME_AUTO_SUN = "AUTO_SUN"
        const val THEME_CUSTOM = "CUSTOM"

        const val TARGET_DAY_LIGHT = "LIGHT"
        const val TARGET_DAY_CUSTOM = "CUSTOM_DAY"
        const val TARGET_NIGHT_DARK = "OLED_DARK"
        const val TARGET_NIGHT_CUSTOM = "CUSTOM_NIGHT"

        const val PAY_MODE_HOURLY = "HOURLY"
        const val PAY_MODE_DAILY = "DAILY"
        const val PAY_MODE_LOAD = "LOAD"
        const val PAY_MODE_PER_LOAD = "PER_LOAD"

        const val CYCLE_US_70H_8D = "US_70H_8D"
        const val CYCLE_US_60H_7D = "US_60H_7D"
        const val CYCLE_CA_70H_7D = "CA_70H_7D"
        
        const val TIME_FORMAT_SYSTEM = "SYSTEM"
        const val TIME_FORMAT_12H = "12H"
        const val TIME_FORMAT_24H = "24H"
    }
}

