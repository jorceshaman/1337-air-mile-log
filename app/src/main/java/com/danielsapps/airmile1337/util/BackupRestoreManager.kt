package com.danielsapps.airmile1337.util

import android.content.Context
import android.net.Uri
import com.danielsapps.airmile1337.BuildConfig
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.model.DvirInspectionEntity
import com.danielsapps.airmile1337.data.model.FuelEntryEntity
import com.danielsapps.airmile1337.data.model.PayWeekRecordEntity
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CustomLanguageProfile(
    val code: String,
    val nativeName: String,
    val flagEmoji: String,
    val translatedCount: Int,
    val totalCount: Int,
    val lastModifiedMillis: Long = System.currentTimeMillis()
)

data class CustomLanguageBackupData(
    val code: String,
    val nativeName: String,
    val flagEmoji: String,
    val translatedCount: Int,
    val totalCount: Int,
    val lastModifiedMillis: Long = System.currentTimeMillis(),
    val strings: Map<String, String> = emptyMap()
) {
    fun toJsonObject(): JSONObject {
        val obj = JSONObject()
        obj.put("code", code)
        obj.put("name", nativeName)
        obj.put("flagEmoji", flagEmoji)
        obj.put("translatedCount", translatedCount)
        obj.put("totalCount", totalCount)
        obj.put("lastModifiedMillis", lastModifiedMillis)
        val stringsObj = JSONObject()
        for ((k, v) in strings) {
            stringsObj.put(k, v)
        }
        obj.put("strings", stringsObj)
        return obj
    }

    companion object {
        fun fromJsonObject(obj: JSONObject): CustomLanguageBackupData {
            val code = obj.optString("code", obj.optString("language_code", "custom"))
            val name = obj.optString("name", obj.optString("language_name", "Custom Language"))
            val flagEmoji = obj.optString("flagEmoji", obj.optString("flag_emoji", "🌐"))
            val translatedCount = obj.optInt("translatedCount", obj.optInt("translated_count", 0))
            val totalCount = obj.optInt("totalCount", obj.optInt("total_count", 0))
            val lastModified = obj.optLong("lastModifiedMillis", obj.optLong("last_modified", System.currentTimeMillis()))
            val stringsMap = mutableMapOf<String, String>()
            val stringsObj = obj.optJSONObject("strings")
            if (stringsObj != null) {
                val keys = stringsObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    stringsMap[k] = stringsObj.optString(k, "")
                }
            }
            return CustomLanguageBackupData(
                code = code,
                nativeName = name,
                flagEmoji = flagEmoji,
                translatedCount = translatedCount,
                totalCount = totalCount,
                lastModifiedMillis = lastModified,
                strings = stringsMap
            )
        }
    }
}

data class BackupPreview(
    val createdAtMillis: Long,
    val appVersion: String,
    val buildNumber: Int,
    val versionName: String,
    val hasBuildDelta: Boolean,
    val shiftCount: Int,
    val dvirCount: Int,
    val fuelCount: Int,
    val payRecordCount: Int,
    val carrierName: String,
    val driverName: String,
    val shifts: List<ShortHaulShiftEntity>,
    val dvirs: List<DvirInspectionEntity>,
    val fuelEntries: List<FuelEntryEntity> = emptyList(),
    val payRecords: List<PayWeekRecordEntity> = emptyList(),
    val settings: DriverSettingsEntity?,
    val customLanguages: List<CustomLanguageBackupData> = emptyList()
) {
    val customLanguageCount: Int get() = customLanguages.size
}

data class RestoreOptions(
    val backupCurrentFirst: Boolean = true,
    val mergeRecords: Boolean = true,
    val restoreSettings: Boolean = true,
    val createAsNewProfile: Boolean = false,
    val newProfileName: String? = null
)

object BackupRestoreManager {

    private const val MAGIC_HEADER = "1337_AIR_MILE_BACKUP"
    private const val BACKUP_VERSION = 2
    const val DEFAULT_FILE_PREFIX = "1337_Backup"

    fun generateDefaultBackupFileName(): String {
        val dateStr = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
        return "${DEFAULT_FILE_PREFIX}_$dateStr.bak"
    }

    fun generateProfileBackupFileName(driverName: String): String {
        val dateStr = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
        val sanitized = driverName.trim().replace(Regex("[^a-zA-Z0-9_]"), "_").take(24)
        val namePart = if (sanitized.isNotBlank()) "_$sanitized" else ""
        return "${DEFAULT_FILE_PREFIX}${namePart}_$dateStr.bak"
    }

    fun generateSafetyBackupFileName(): String {
        val dateStr = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US).format(Date())
        return "1337_PreRestore_SafetyBackup_$dateStr.bak"
    }

    /**
     * Serializes all settings, shifts, DVIR inspections, fuel logs, and pay records into a .bak JSON archive
     * with embedded application build number, version name, and SHA-256 checksum.
     */
    fun createBackup(
        outputStream: OutputStream,
        settings: DriverSettingsEntity,
        shifts: List<ShortHaulShiftEntity>,
        dvirs: List<DvirInspectionEntity>,
        appVersion: String = "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
        context: Context? = null,
        customLanguages: List<CustomLanguageBackupData>? = null,
        fuelEntries: List<FuelEntryEntity> = emptyList(),
        payRecords: List<PayWeekRecordEntity> = emptyList()
    ): Result<Int> {
        return try {
            val payloadObj = JSONObject()
            val currentBuild = BuildConfig.VERSION_CODE
            val currentVersion = BuildConfig.VERSION_NAME

            payloadObj.put("buildNumber", currentBuild)
            payloadObj.put("versionName", currentVersion)

            // 1. All User-Changeable Driver Settings
            val settingsObj = JSONObject().apply {
                put("id", settings.id)
                put("driverName", settings.driverName)
                put("carrierName", settings.carrierName)
                put("usdotNumber", settings.usdotNumber)
                put("defaultBaseOfOperations", settings.defaultBaseOfOperations)
                put("defaultTruckNumber", settings.defaultTruckNumber)
                put("defaultTrailerNumber", settings.defaultTrailerNumber)
                put("savedTrailers", settings.savedTrailers)
                put("carrierProfilesJson", settings.carrierProfilesJson)
                put("activeCarrierIndex", settings.activeCarrierIndex)
                put("themeMode", settings.themeMode)
                put("terminalLatitude", settings.terminalLatitude)
                put("terminalLongitude", settings.terminalLongitude)
                put("noaaLatitude", settings.noaaLatitude)
                put("noaaLongitude", settings.noaaLongitude)
                put("selectedPresetName", settings.selectedPresetName)
                put("persistentNotificationEnabled", settings.persistentNotificationEnabled)
                put("persistentNotificationIntervalMinutes", settings.persistentNotificationIntervalMinutes)
                put("paydayStartDayOfWeek", settings.paydayStartDayOfWeek)
                put("paydayEndDayOfWeek", settings.paydayEndDayOfWeek)
                put("hourlyPayRate", settings.hourlyPayRate)
                put("weeklyOvertimeEnabled", settings.weeklyOvertimeEnabled)
                put("weeklyOvertimeThresholdHours", settings.weeklyOvertimeThresholdHours)
                put("overtimeMultiplier", settings.overtimeMultiplier)
                put("dailyOvertimeEnabled", settings.dailyOvertimeEnabled)
                put("dailyOvertimeThresholdHours", settings.dailyOvertimeThresholdHours)
                put("countryMode", settings.countryMode)
                put("hasPromptedCountrySelection", settings.hasPromptedCountrySelection)
                put("appLanguage", settings.appLanguage)
                put("hasPromptedLanguageSelection", settings.hasPromptedLanguageSelection)
                put("autoDayThemeTarget", settings.autoDayThemeTarget)
                put("autoNightThemeTarget", settings.autoNightThemeTarget)
                put("customThemeSyncDayNight", settings.customThemeSyncDayNight)
                put("customDayColorsJson", settings.customDayColorsJson)
                put("customNightColorsJson", settings.customNightColorsJson)
                put("showPayTab", settings.showPayTab)
                put("showFuelTab", settings.showFuelTab)
                put("showDvirTab", settings.showDvirTab)
                put("quickFuelFillOnDashboard", settings.quickFuelFillOnDashboard)
                put("payCalculationMode", settings.payCalculationMode)
                put("dailyPayRate", settings.dailyPayRate)
                put("perLoadPayRate", settings.perLoadPayRate)
                put("fuelTargetMpg", settings.fuelTargetMpg)
                put("fuelWarningMpg", settings.fuelWarningMpg)
                put("fuelTargetL100km", settings.fuelTargetL100km)
                put("fuelWarningL100km", settings.fuelWarningL100km)
                put("backupFolderUri", settings.backupFolderUri)
                put("backupFolderDisplayName", settings.backupFolderDisplayName)
                put("scheduledBackupEnabled", settings.scheduledBackupEnabled)
                put("scheduledBackupFrequency", settings.scheduledBackupFrequency)
                put("scheduledBackupIncludeBak", settings.scheduledBackupIncludeBak)
                put("scheduledBackupIncludePdf", settings.scheduledBackupIncludePdf)
                put("lastScheduledBackupMillis", settings.lastScheduledBackupMillis)
                put("autoPurge8MonthsEnabled", settings.autoPurge8MonthsEnabled)
                put("lastAutoPurgeMillis", settings.lastAutoPurgeMillis)
                put("notificationReminderDismissed", settings.notificationReminderDismissed)
                put("netPayEstimationEnabled", settings.netPayEstimationEnabled)
                put("federalTaxRatePercent", settings.federalTaxRatePercent)
                put("stateProvinceTaxRatePercent", settings.stateProvinceTaxRatePercent)
                put("cityTaxRatePercent", settings.cityTaxRatePercent)
                put("manualHosOverrideEnabled", settings.manualHosOverrideEnabled)
                put("dvirWarningEnabled", settings.dvirWarningEnabled)
                put("geofencingEnabled", settings.geofencingEnabled)
                put("pinCode", settings.pinCode)
                put("isAutoBackupEnabled", settings.isAutoBackupEnabled)
                put("isMultiProfileEnabled", settings.isMultiProfileEnabled)
                put("isSharedFleetEnabled", settings.isSharedFleetEnabled)
                put("activeProfileId", settings.activeProfileId)
                put("hasPromptedInitialSetup", settings.hasPromptedInitialSetup)
                put("hasSeenAppFeatures", settings.hasSeenAppFeatures)
                put("enableLoadCounter", settings.enableLoadCounter)
                put("lastSaveTrailerDefault", settings.lastSaveTrailerDefault)
                put("weeklyCycleRule", settings.weeklyCycleRule)
                put("terminalTimeZoneId", settings.terminalTimeZoneId)
                put("pinRequireOnAppLaunch", settings.pinRequireOnAppLaunch)
                put("pinRequireOnInspectionExit", settings.pinRequireOnInspectionExit)
                put("pinRequireOnPayrollTab", settings.pinRequireOnPayrollTab)
                put("timeFormatPref", settings.timeFormatPref)
                put("geofencePingIntervalLayer1Minutes", settings.geofencePingIntervalLayer1Minutes)
                put("geofencePingIntervalLayer2Minutes", settings.geofencePingIntervalLayer2Minutes)
                put("geofencePingIntervalLayer3Minutes", settings.geofencePingIntervalLayer3Minutes)
                put("geofencePingIntervalLayer4Minutes", settings.geofencePingIntervalLayer4Minutes)
                put("geofenceNotifyLayer3Buffer", settings.geofenceNotifyLayer3Buffer)
                put("geofenceNotifyLayer4Exceeded", settings.geofenceNotifyLayer4Exceeded)
            }
            payloadObj.put("settings", settingsObj)

            // Legacy custom languages payload (optional)
            val customLangsToInclude = customLanguages ?: emptyList()

            if (customLangsToInclude.isNotEmpty()) {
                val customArray = JSONArray()
                customLangsToInclude.forEach { customArray.put(it.toJsonObject()) }
                payloadObj.put("customLanguages", customArray)
            }

            // 2. Shifts
            val shiftsArray = JSONArray()
            shifts.forEach { shift ->
                val sObj = JSONObject().apply {
                    put("id", shift.id)
                    put("driverProfileId", shift.driverProfileId)
                    put("dateEpochDay", shift.dateEpochDay)
                    put("baseOfOperations", shift.baseOfOperations)
                    put("signInTimeMillis", shift.signInTimeMillis)
                    if (shift.signOutTimeMillis != null) put("signOutTimeMillis", shift.signOutTimeMillis)
                    put("totalOnDutyMinutes", shift.totalOnDutyMinutes)
                    put("truckNumber", shift.truckNumber)
                    put("trailerNumber", shift.trailerNumber)
                    put("trailersUsed", shift.trailersUsed)
                    put("carrierName", shift.carrierName)
                    put("usdotNumber", shift.usdotNumber)
                    put("startOdometer", shift.startOdometer)
                    put("endOdometer", shift.endOdometer)
                    put("is150AirMileConfirmed", shift.is150AirMileConfirmed)
                    put("status", shift.status)
                    put("notes", shift.userNotes)
                    put("generatedNotes", shift.effectiveGeneratedNotes)
                    put("lastAutoSaveMillis", shift.lastAutoSaveMillis)
                    put("offDutyBreakMinutes", shift.offDutyBreakMinutes)
                    put("breakStartTimeMillis", shift.breakStartTimeMillis)
                }
                shiftsArray.put(sObj)
            }
            payloadObj.put("shifts", shiftsArray)

            // 3. DVIRs
            val dvirsArray = JSONArray()
            dvirs.forEach { dvir ->
                val dObj = JSONObject().apply {
                    put("id", dvir.id)
                    put("driverProfileId", dvir.driverProfileId)
                    put("shiftId", dvir.shiftId)
                    put("timestampMillis", dvir.timestampMillis)
                    put("inspectionType", DvirInspectionEntity.normalizeInspectionType(dvir.inspectionType))
                    put("truckNumber", dvir.truckNumber)
                    put("trailerNumber", dvir.trailerNumber)
                    put("odometer", dvir.odometer)
                    put("isSatisfactory", dvir.isSatisfactory)
                    put("defectsSummary", dvir.defectsSummary)
                    put("failedItems", dvir.failedItems)
                    put("driverSignature", dvir.driverSignature)
                    put("vehicleType", dvir.vehicleType)
                    put("repairStatus", dvir.repairStatus)
                    put("repairCertifiedBy", dvir.repairCertifiedBy)
                    put("repairNotes", dvir.repairNotes)
                    put("repairedAtMillis", dvir.repairedAtMillis)
                }
                dvirsArray.put(dObj)
            }
            payloadObj.put("dvirs", dvirsArray)

            // 4. Fuel Entries
            if (fuelEntries.isNotEmpty()) {
                val fuelArray = JSONArray()
                fuelEntries.forEach { fuel ->
                    val fObj = JSONObject().apply {
                        put("id", fuel.id)
                        put("driverProfileId", fuel.driverProfileId)
                        put("timestampMillis", fuel.timestampMillis)
                        put("dateEpochDay", fuel.dateEpochDay)
                        put("odometer", fuel.odometer)
                        put("quantity", fuel.quantity)
                        put("pricePerUnit", fuel.pricePerUnit)
                        put("totalCost", fuel.totalCost)
                        put("stationName", fuel.stationName)
                        put("cityState", fuel.cityState)
                        if (fuel.calculatedEconomy != null) put("calculatedEconomy", fuel.calculatedEconomy)
                        put("isMetric", fuel.isMetric)
                        put("truckNumber", fuel.truckNumber)
                        put("notes", fuel.notes)
                    }
                    fuelArray.put(fObj)
                }
                payloadObj.put("fuelEntries", fuelArray)
            }

            // 5. Pay Week Records
            if (payRecords.isNotEmpty()) {
                val payArray = JSONArray()
                payRecords.forEach { pay ->
                    val pObj = JSONObject().apply {
                        put("weekStartEpochDay", pay.weekStartEpochDay)
                        put("driverProfileId", pay.driverProfileId)
                        put("daysWorkedMask", pay.daysWorkedMask)
                        put("dailyLoadCountsJson", pay.dailyLoadCountsJson)
                        put("miscEarningsJson", pay.miscEarningsJson)
                        put("manualDailyHoursJson", pay.manualDailyHoursJson)
                    }
                    payArray.put(pObj)
                }
                payloadObj.put("payWeekRecords", payArray)
            }

            val payloadStr = payloadObj.toString()
            val checksum = computeSha256(payloadStr)

            val envelope = JSONObject().apply {
                put("magic", MAGIC_HEADER)
                put("version", BACKUP_VERSION)
                put("buildNumber", currentBuild)
                put("versionName", currentVersion)
                put("appVersion", appVersion)
                put("createdAt", System.currentTimeMillis())
                put("checksum", checksum)
                put("payload", payloadStr)
            }

            OutputStreamWriter(outputStream, Charsets.UTF_8).buffered().use { writer ->
                writer.write(envelope.toString())
                writer.flush()
            }

            val totalRecords = shifts.size + dvirs.size + fuelEntries.size + payRecords.size
            Result.success(totalRecords)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Inspects a backup file without modifying the database, verifying cryptographic checksum,
     * checking for build differences, and resolving cross-version changes.
     */
    fun inspectBackup(inputStream: InputStream, appLanguage: String = "en"): Result<BackupPreview> {
        val strings = AppLocalization.getStrings(appLanguage)
        return try {
            val content = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { it.readText() }
            val envelope = JSONObject(content)

            // Validate Magic Header
            val magic = envelope.optString("magic", "")
            if (magic != MAGIC_HEADER) {
                return Result.failure(IllegalArgumentException(strings.backupErrorInvalidArchiveFormat))
            }

            val expectedChecksum = envelope.optString("checksum", "")
            val payloadStr = envelope.optString("payload", "")
            val actualChecksum = computeSha256(payloadStr)

            if (expectedChecksum.isNotBlank() && expectedChecksum != actualChecksum) {
                return Result.failure(SecurityException(strings.backupErrorChecksumMismatch))
            }

            val envelopeBuildNumber = envelope.optInt("buildNumber", 0)
            val envelopeVersionName = envelope.optString("versionName", "")
            val appVersion = envelope.optString("appVersion", "Unknown Version")
            val createdAt = envelope.optLong("createdAt", System.currentTimeMillis())

            val payloadObj = JSONObject(payloadStr)
            val payloadBuildNumber = payloadObj.optInt("buildNumber", envelopeBuildNumber)
            val buildNumber = if (payloadBuildNumber > 0) payloadBuildNumber else {
                // Try parsing build number from appVersion e.g. "Build 18"
                val match = Regex("Build (\\d+)").find(appVersion)
                match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
            }
            val versionName = if (envelopeVersionName.isNotBlank()) envelopeVersionName else {
                val match = Regex("Version ([\\d.]+)").find(appVersion)
                match?.groupValues?.getOrNull(1) ?: "Legacy"
            }

            val currentBuild = BuildConfig.VERSION_CODE
            val hasBuildDelta = (buildNumber > 0 && buildNumber != currentBuild)

            // Parse settings with cross-build conflict reconciliation
            var settingsEntity: DriverSettingsEntity? = null
            if (payloadObj.has("settings")) {
                val sObj = payloadObj.getJSONObject("settings")
                settingsEntity = DriverSettingsEntity(
                    id = sObj.optInt("id", 1),
                    driverName = sObj.optString("driverName", ""),
                    carrierName = sObj.optString("carrierName", ""),
                    usdotNumber = sObj.optString("usdotNumber", ""),
                    defaultBaseOfOperations = sObj.optString("defaultBaseOfOperations", ""),
                    defaultTruckNumber = sObj.optString("defaultTruckNumber", ""),
                    defaultTrailerNumber = sObj.optString("defaultTrailerNumber", ""),
                    savedTrailers = sObj.optString("savedTrailers", ""),
                    carrierProfilesJson = sObj.optString("carrierProfilesJson", ""),
                    activeCarrierIndex = sObj.optInt("activeCarrierIndex", 0),
                    themeMode = sObj.optString("themeMode", DriverSettingsEntity.THEME_OLED_DARK),
                    terminalLatitude = sObj.optDouble("terminalLatitude", 42.3314),
                    terminalLongitude = sObj.optDouble("terminalLongitude", -83.0458),
                    noaaLatitude = sObj.optDouble("noaaLatitude", 42.3314),
                    noaaLongitude = sObj.optDouble("noaaLongitude", -83.0458),
                    selectedPresetName = sObj.optString("selectedPresetName", "Detroit (default)"),
                    persistentNotificationEnabled = sObj.optBoolean("persistentNotificationEnabled", true),
                    persistentNotificationIntervalMinutes = sObj.optInt("persistentNotificationIntervalMinutes", 1),
                    paydayStartDayOfWeek = sObj.optInt("paydayStartDayOfWeek", 7),
                    paydayEndDayOfWeek = sObj.optInt("paydayEndDayOfWeek", 6),
                    showPayTab = sObj.optBoolean("showPayTab", true),
                    hourlyPayRate = sObj.optDouble("hourlyPayRate", 0.0),
                    weeklyOvertimeEnabled = sObj.optBoolean("weeklyOvertimeEnabled", true),
                    weeklyOvertimeThresholdHours = sObj.optDouble("weeklyOvertimeThresholdHours", 40.0),
                    overtimeMultiplier = sObj.optDouble("overtimeMultiplier", 1.5),
                    dailyOvertimeEnabled = sObj.optBoolean("dailyOvertimeEnabled", false),
                    dailyOvertimeThresholdHours = sObj.optDouble("dailyOvertimeThresholdHours", 8.0),
                    countryMode = sObj.optString("countryMode", DriverSettingsEntity.COUNTRY_USA),
                    hasPromptedCountrySelection = sObj.optBoolean("hasPromptedCountrySelection", false),
                    appLanguage = sObj.optString("appLanguage", DriverSettingsEntity.LANGUAGE_EN),
                    hasPromptedLanguageSelection = sObj.optBoolean("hasPromptedLanguageSelection", false),
                    autoDayThemeTarget = sObj.optString("autoDayThemeTarget", DriverSettingsEntity.TARGET_DAY_LIGHT),
                    autoNightThemeTarget = sObj.optString("autoNightThemeTarget", DriverSettingsEntity.TARGET_NIGHT_DARK),
                    customThemeSyncDayNight = sObj.optBoolean("customThemeSyncDayNight", true),
                    customDayColorsJson = sObj.optString("customDayColorsJson", ""),
                    customNightColorsJson = sObj.optString("customNightColorsJson", ""),
                    showFuelTab = sObj.optBoolean("showFuelTab", false),
                    showDvirTab = sObj.optBoolean("showDvirTab", false),
                    quickFuelFillOnDashboard = sObj.optBoolean("quickFuelFillOnDashboard", false),
                    payCalculationMode = sObj.optString("payCalculationMode", DriverSettingsEntity.PAY_MODE_HOURLY),
                    dailyPayRate = sObj.optDouble("dailyPayRate", 0.0),
                    perLoadPayRate = sObj.optDouble("perLoadPayRate", 0.0),
                    fuelTargetMpg = sObj.optDouble("fuelTargetMpg", 7.0),
                    fuelWarningMpg = sObj.optDouble("fuelWarningMpg", 5.5),
                    fuelTargetL100km = sObj.optDouble("fuelTargetL100km", 35.0),
                    fuelWarningL100km = sObj.optDouble("fuelWarningL100km", 42.0),
                    backupFolderUri = sObj.optString("backupFolderUri", ""),
                    backupFolderDisplayName = sObj.optString("backupFolderDisplayName", ""),
                    scheduledBackupEnabled = sObj.optBoolean("scheduledBackupEnabled", false),
                    scheduledBackupFrequency = sObj.optString("scheduledBackupFrequency", "WEEKLY"),
                    scheduledBackupIncludeBak = sObj.optBoolean("scheduledBackupIncludeBak", true),
                    scheduledBackupIncludePdf = sObj.optBoolean("scheduledBackupIncludePdf", true),
                    lastScheduledBackupMillis = sObj.optLong("lastScheduledBackupMillis", 0L),
                    autoPurge8MonthsEnabled = sObj.optBoolean("autoPurge8MonthsEnabled", false),
                    lastAutoPurgeMillis = sObj.optLong("lastAutoPurgeMillis", 0L),
                    notificationReminderDismissed = sObj.optBoolean("notificationReminderDismissed", false),
                    netPayEstimationEnabled = sObj.optBoolean("netPayEstimationEnabled", false),
                    federalTaxRatePercent = sObj.optDouble("federalTaxRatePercent", 0.0),
                    stateProvinceTaxRatePercent = sObj.optDouble("stateProvinceTaxRatePercent", 0.0),
                    cityTaxRatePercent = sObj.optDouble("cityTaxRatePercent", 0.0),
                    manualHosOverrideEnabled = sObj.optBoolean("manualHosOverrideEnabled", false),
                    dvirWarningEnabled = sObj.optBoolean("dvirWarningEnabled", false),
                    geofencingEnabled = sObj.optBoolean("geofencingEnabled", false),
                    pinCode = sObj.optString("pinCode", ""),
                    isAutoBackupEnabled = sObj.optBoolean("isAutoBackupEnabled", true),
                    isMultiProfileEnabled = sObj.optBoolean("isMultiProfileEnabled", false),
                    isSharedFleetEnabled = sObj.optBoolean("isSharedFleetEnabled", true),
                    activeProfileId = sObj.optInt("activeProfileId", 1),
                    hasPromptedInitialSetup = sObj.optBoolean("hasPromptedInitialSetup", false),
                    hasSeenAppFeatures = sObj.optBoolean("hasSeenAppFeatures", false),
                    enableLoadCounter = sObj.optBoolean("enableLoadCounter", false),
                    lastSaveTrailerDefault = sObj.optBoolean("lastSaveTrailerDefault", false),
                    weeklyCycleRule = sObj.optString("weeklyCycleRule", DriverSettingsEntity.CYCLE_US_70H_8D),
                    terminalTimeZoneId = sObj.optString("terminalTimeZoneId", ""),
                    pinRequireOnAppLaunch = sObj.optBoolean("pinRequireOnAppLaunch", false),
                    pinRequireOnInspectionExit = sObj.optBoolean("pinRequireOnInspectionExit", true),
                    pinRequireOnPayrollTab = sObj.optBoolean("pinRequireOnPayrollTab", false),
                    timeFormatPref = sObj.optString("timeFormatPref", DriverSettingsEntity.TIME_FORMAT_SYSTEM),
                    geofencePingIntervalLayer1Minutes = sObj.optInt("geofencePingIntervalLayer1Minutes", 55),
                    geofencePingIntervalLayer2Minutes = sObj.optInt("geofencePingIntervalLayer2Minutes", 20),
                    geofencePingIntervalLayer3Minutes = sObj.optInt("geofencePingIntervalLayer3Minutes", 4),
                    geofencePingIntervalLayer4Minutes = sObj.optInt("geofencePingIntervalLayer4Minutes", 45),
                    geofenceNotifyLayer3Buffer = sObj.optBoolean("geofenceNotifyLayer3Buffer", true),
                    geofenceNotifyLayer4Exceeded = sObj.optBoolean("geofenceNotifyLayer4Exceeded", true)
                )
            }

            // Parse shifts
            val shiftsList = mutableListOf<ShortHaulShiftEntity>()
            if (payloadObj.has("shifts")) {
                val sArr = payloadObj.getJSONArray("shifts")
                for (i in 0 until sArr.length()) {
                    val item = sArr.getJSONObject(i)
                    val (cleanUserNotes, cleanGenNotes) = com.danielsapps.airmile1337.data.model.GeneratedShiftNotes.splitLegacyNotes(
                        rawNotes = item.optString("notes", ""),
                        existingGenerated = item.optString("generatedNotes", "")
                    )
                    shiftsList.add(
                        ShortHaulShiftEntity(
                            id = item.optLong("id", 0),
                            driverProfileId = item.optInt("driverProfileId", 1),
                            dateEpochDay = item.optLong("dateEpochDay", 0),
                            baseOfOperations = item.optString("baseOfOperations", "Home Terminal"),
                            signInTimeMillis = item.optLong("signInTimeMillis", 0),
                            signOutTimeMillis = if (item.has("signOutTimeMillis") && !item.isNull("signOutTimeMillis")) item.optLong("signOutTimeMillis") else null,
                            totalOnDutyMinutes = item.optInt("totalOnDutyMinutes", 0),
                            truckNumber = item.optString("truckNumber", ""),
                            trailerNumber = item.optString("trailerNumber", ""),
                            trailersUsed = item.optString("trailersUsed", ""),
                            carrierName = item.optString("carrierName", ""),
                            usdotNumber = item.optString("usdotNumber", ""),
                            startOdometer = item.optInt("startOdometer", 0),
                            endOdometer = item.optInt("endOdometer", 0),
                            is150AirMileConfirmed = item.optBoolean("is150AirMileConfirmed", true),
                            status = item.optString("status", ShortHaulShiftEntity.STATUS_OFF_DUTY),
                            notes = cleanUserNotes,
                            generatedNotes = cleanGenNotes,
                            lastAutoSaveMillis = item.optLong("lastAutoSaveMillis", 0),
                            offDutyBreakMinutes = item.optInt("offDutyBreakMinutes", 0),
                            breakStartTimeMillis = item.optLong("breakStartTimeMillis", 0L)
                        )
                    )
                }
            }

            // Parse DVIRs
            val dvirsList = mutableListOf<DvirInspectionEntity>()
            if (payloadObj.has("dvirs")) {
                val dArr = payloadObj.getJSONArray("dvirs")
                for (i in 0 until dArr.length()) {
                    val item = dArr.getJSONObject(i)
                    val rawType = item.optString("inspectionType", DvirInspectionEntity.TYPE_PRE_TRIP)
                    val normalizedType = DvirInspectionEntity.normalizeInspectionType(rawType)
                    val vehicleType = item.optString("vehicleType", DvirInspectionEntity.VEHICLE_TRUCK)
                    dvirsList.add(
                        DvirInspectionEntity(
                            id = item.optLong("id", 0),
                            driverProfileId = item.optInt("driverProfileId", 1),
                            shiftId = item.optLong("shiftId", 0),
                            timestampMillis = item.optLong("timestampMillis", 0),
                            inspectionType = normalizedType,
                            truckNumber = item.optString("truckNumber", ""),
                            trailerNumber = item.optString("trailerNumber", ""),
                            odometer = item.optInt("odometer", 0),
                            isSatisfactory = item.optBoolean("isSatisfactory", true),
                            defectsSummary = item.optString("defectsSummary", ""),
                            failedItems = item.optString("failedItems", ""),
                            driverSignature = item.optString("driverSignature", ""),
                            vehicleType = vehicleType,
                            repairStatus = item.optString("repairStatus", ""),
                            repairCertifiedBy = item.optString("repairCertifiedBy", ""),
                            repairNotes = item.optString("repairNotes", ""),
                            repairedAtMillis = item.optLong("repairedAtMillis", 0L)
                        )
                    )
                }
            }

            // Parse Fuel Entries if present
            val fuelList = mutableListOf<FuelEntryEntity>()
            if (payloadObj.has("fuelEntries")) {
                val fArr = payloadObj.getJSONArray("fuelEntries")
                for (i in 0 until fArr.length()) {
                    val item = fArr.getJSONObject(i)
                    fuelList.add(
                        FuelEntryEntity(
                            id = item.optLong("id", 0),
                            driverProfileId = item.optInt("driverProfileId", 1),
                            timestampMillis = item.optLong("timestampMillis", System.currentTimeMillis()),
                            dateEpochDay = item.optLong("dateEpochDay", 0),
                            odometer = item.optLong("odometer", 0L),
                            quantity = item.optDouble("quantity", 0.0),
                            pricePerUnit = item.optDouble("pricePerUnit", 0.0),
                            totalCost = item.optDouble("totalCost", 0.0),
                            stationName = item.optString("stationName", ""),
                            cityState = item.optString("cityState", ""),
                            calculatedEconomy = if (item.has("calculatedEconomy") && !item.isNull("calculatedEconomy")) item.optDouble("calculatedEconomy") else null,
                            isMetric = item.optBoolean("isMetric", false),
                            truckNumber = item.optString("truckNumber", ""),
                            notes = item.optString("notes", "")
                        )
                    )
                }
            }

            // Parse Pay Week Records if present
            val payList = mutableListOf<PayWeekRecordEntity>()
            if (payloadObj.has("payWeekRecords")) {
                val pArr = payloadObj.getJSONArray("payWeekRecords")
                for (i in 0 until pArr.length()) {
                    val item = pArr.getJSONObject(i)
                    payList.add(
                        PayWeekRecordEntity(
                            weekStartEpochDay = item.optLong("weekStartEpochDay", 0L),
                            driverProfileId = item.optInt("driverProfileId", 1),
                            daysWorkedMask = item.optInt("daysWorkedMask", 0),
                            dailyLoadCountsJson = item.optString("dailyLoadCountsJson", "[0,0,0,0,0,0,0]"),
                            miscEarningsJson = item.optString("miscEarningsJson", "[]"),
                            manualDailyHoursJson = item.optString("manualDailyHoursJson", "[0.0,0.0,0.0,0.0,0.0,0.0,0.0]")
                        )
                    )
                }
            }

            // Parse custom languages if present
            val customLanguagesList = mutableListOf<CustomLanguageBackupData>()
            if (payloadObj.has("customLanguages")) {
                val cArr = payloadObj.getJSONArray("customLanguages")
                for (i in 0 until cArr.length()) {
                    val item = cArr.getJSONObject(i)
                    customLanguagesList.add(CustomLanguageBackupData.fromJsonObject(item))
                }
            }

            val preview = BackupPreview(
                createdAtMillis = createdAt,
                appVersion = appVersion,
                buildNumber = buildNumber,
                versionName = versionName,
                hasBuildDelta = hasBuildDelta,
                shiftCount = shiftsList.size,
                dvirCount = dvirsList.size,
                fuelCount = fuelList.size,
                payRecordCount = payList.size,
                carrierName = settingsEntity?.carrierName.orEmpty(),
                driverName = settingsEntity?.driverName.orEmpty(),
                shifts = shiftsList,
                dvirs = dvirsList,
                fuelEntries = fuelList,
                payRecords = payList,
                settings = settingsEntity,
                customLanguages = customLanguagesList
            )
            Result.success(preview)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Helper to write backup directly to a ContentResolver URI
     */
    fun writeBackupToUri(
        context: Context,
        uri: Uri,
        settings: DriverSettingsEntity,
        shifts: List<ShortHaulShiftEntity>,
        dvirs: List<DvirInspectionEntity>,
        fuelEntries: List<FuelEntryEntity> = emptyList(),
        payRecords: List<PayWeekRecordEntity> = emptyList()
    ): Result<Int> {
        val strings = AppLocalization.getStrings(settings.appLanguage, context)
        return try {
            val outputStream = context.contentResolver.openOutputStream(uri)
                ?: return Result.failure(IllegalStateException(strings.backupErrorUnableOpenOutput))
            outputStream.use { out ->
                createBackup(
                    outputStream = out,
                    settings = settings,
                    shifts = shifts,
                    dvirs = dvirs,
                    context = context,
                    fuelEntries = fuelEntries,
                    payRecords = payRecords
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Helper to inspect backup directly from a ContentResolver URI
     */
    fun inspectBackupFromUri(context: Context, uri: Uri, appLanguage: String = "en"): Result<BackupPreview> {
        val strings = AppLocalization.getStrings(appLanguage, context)
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return Result.failure(IllegalStateException(strings.backupErrorUnableOpenSelected))
            inputStream.use { inp ->
                inspectBackup(inp, appLanguage)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun computeSha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
