package com.danielsapps.airmile1337.data.repository

import com.danielsapps.airmile1337.data.db.FuelDao
import com.danielsapps.airmile1337.data.db.PayWeekDao
import com.danielsapps.airmile1337.data.db.ShortHaulDao
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.model.DvirInspectionEntity
import com.danielsapps.airmile1337.data.model.FuelEntryEntity
import com.danielsapps.airmile1337.data.model.GeneratedShiftNotes
import com.danielsapps.airmile1337.data.model.PayWeekRecordEntity
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import com.danielsapps.airmile1337.util.TimeFormatUtils
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale

private fun formatTime24H(timeMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
    return TimeFormatUtils.FORMATTER_TIME_24H.format(Instant.ofEpochMilli(timeMillis).atZone(zoneId))
}

data class RestComplianceCheck(
    val compliant: Boolean,
    val offDutyMinutes: Long,
    val requiredOffDutyMinutes: Int = 10 * 60,
    val lastSignOutTimeMillis: Long?,
    val lastShift: ShortHaulShiftEntity? = null
) {
    val offDutyHoursFormatted: String
        get() {
            if (lastSignOutTimeMillis == null) return "First shift / No previous sign out"
            val hours = offDutyMinutes / 60
            val minutes = offDutyMinutes % 60
            return "${hours}h ${minutes}m"
        }
    fun formatOffDutyHours(strings: com.danielsapps.airmile1337.util.AppStrings): String {
        if (lastSignOutTimeMillis == null) return strings.restFirstShiftNoPrevSignOut
        return offDutyHoursFormatted
    }
    val remainingRestMinutes: Long
        get() = (requiredOffDutyMinutes - offDutyMinutes).coerceAtLeast(0)
    val remainingRestFormatted: String
        get() {
            val rem = remainingRestMinutes
            val hrs = rem / 60
            val mins = rem % 60
            return "${hrs}h ${mins}m"
        }
}

data class Preceding7DaysSummary(
    val totalMinutes: Int,
    val daysCount: Int,
    val windowDays: Int = 7,
    val shifts: List<ShortHaulShiftEntity>,
    val cycleMaxMinutes: Int = 70 * 60,
    val cycleUsedMinutes: Int = totalMinutes,
    val hasCycleReset: Boolean = false,
    val lastCycleResetTimeMillis: Long? = null,
    /** Rolling window total INCLUDING today (completed shifts today + live active shift minutes). */
    val rollingWindowMinutes: Int = totalMinutes,
    /** Distinct worked days in the rolling window INCLUDING today. */
    val rollingDaysCount: Int = daysCount
) {
    val totalHoursFormatted: String
        get() {
            val hours = totalMinutes / 60
            val minutes = totalMinutes % 60
            return "${hours}h ${minutes}m"
        }

    val rollingWindowFormatted: String
        get() = "${rollingWindowMinutes / 60}h ${rollingWindowMinutes % 60}m"

    val cycleUsedFormatted: String
        get() {
            val hours = cycleUsedMinutes / 60
            val minutes = cycleUsedMinutes % 60
            return "${hours}h ${minutes}m"
        }

    val remainingCycleMinutes: Int
        get() = (cycleMaxMinutes - cycleUsedMinutes).coerceAtLeast(0)

    val remainingCycleFormatted: String
        get() {
            val rem = remainingCycleMinutes
            return "${rem / 60}h ${rem % 60}m"
        }

    val cycleProgressFraction: Float
        get() = if (cycleMaxMinutes > 0) (cycleUsedMinutes.toFloat() / cycleMaxMinutes.toFloat()).coerceIn(0f, 1f) else 0f
}

class ShortHaulRepository(
    private val dao: ShortHaulDao,
    private val fuelDao: FuelDao,
    private val payWeekDao: PayWeekDao
) {
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Current Active Driver Profile on the Tablet
    val activeProfileIdFlow = MutableStateFlow(1)
    val activeProfileId: Int get() = activeProfileIdFlow.value

    fun setActiveProfileId(id: Int) {
        if (id > 0 && activeProfileIdFlow.value != id) {
            activeProfileIdFlow.value = id
            repoScope.launch {
                try {
                    dao.updateRootActiveProfileId(id)
                } catch (_: Throwable) {
                }
            }
        }
    }

    suspend fun restoreActiveProfileFromRoot(): Int {
        val root = dao.getDriverSettingsDirectById(1)
        val savedId = root?.activeProfileId?.takeIf { it > 0 } ?: 1
        val targetExists = dao.getDriverSettingsDirectById(savedId) != null
        val resolvedId = if (targetExists) savedId else 1
        if (activeProfileIdFlow.value != resolvedId) {
            activeProfileIdFlow.value = resolvedId
        }
        return resolvedId
    }

    val allProfiles: Flow<List<DriverSettingsEntity>> = dao.getAllDriverProfiles()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeShift: Flow<ShortHaulShiftEntity?> = activeProfileIdFlow.flatMapLatest { id ->
        dao.getActiveShift(id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val allShifts: Flow<List<ShortHaulShiftEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        dao.getAllShifts(id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val allDvirs: Flow<List<DvirInspectionEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        dao.getAllDvirs(id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val driverSettings: Flow<DriverSettingsEntity?> = activeProfileIdFlow.flatMapLatest { id ->
        dao.getDriverSettingsById(id)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val allFuelEntries: Flow<List<FuelEntryEntity>> = activeProfileIdFlow.flatMapLatest { id ->
        fuelDao.getAllFuelEntriesFlow(id)
    }

    suspend fun getDriverSettingsDirect(profileId: Int = activeProfileId): DriverSettingsEntity {
        return dao.getDriverSettingsDirectById(profileId)
            ?: dao.getDriverSettingsDirectById(1)
            ?: DriverSettingsEntity(id = profileId)
    }

    suspend fun getAllProfilesDirect(): List<DriverSettingsEntity> {
        return dao.getAllDriverProfilesDirect()
    }

    suspend fun getActiveShiftDirect(profileId: Int = activeProfileId): ShortHaulShiftEntity? {
        return dao.getActiveShiftDirect(profileId)
    }

    suspend fun updateDriverSettings(settings: DriverSettingsEntity) {
        dao.insertOrUpdateDriverSettings(settings)
        // If shared fleet sync is enabled across profiles, synchronize fleet equipment & terminal
        if (settings.isMultiProfileEnabled && settings.isSharedFleetEnabled) {
            dao.syncSharedFleetToAllProfiles(
                carrierName = settings.carrierName,
                usdotNumber = settings.usdotNumber,
                carrierProfilesJson = settings.carrierProfilesJson,
                activeCarrierIndex = settings.activeCarrierIndex,
                baseOfOperations = settings.defaultBaseOfOperations,
                latitude = settings.terminalLatitude,
                longitude = settings.terminalLongitude,
                terminalTimeZoneId = settings.terminalTimeZoneId,
                savedTrailers = settings.savedTrailers
            )
        }
    }

    suspend fun createNewProfile(
        driverName: String,
        pinCode: String = "",
        defaultTruck: String = ""
    ): DriverSettingsEntity {
        val currentMax = dao.getMaxProfileId() ?: 1
        val newId = currentMax + 1
        val baseSettings = dao.getDriverSettingsDirectById(activeProfileId)
            ?: dao.getDriverSettingsDirectById(1)
            ?: DriverSettingsEntity()

        val newProfile = baseSettings.copy(
            id = newId,
            driverName = driverName.trim(),
            defaultTruckNumber = defaultTruck.trim().ifBlank { baseSettings.defaultTruckNumber },
            pinCode = pinCode.trim(),
            isAutoBackupEnabled = true,
            isMultiProfileEnabled = true,
            activeProfileId = newId,
            showPayTab = baseSettings.showPayTab,
            showFuelTab = baseSettings.showFuelTab
        )
        dao.insertOrUpdateDriverSettings(newProfile)
        return newProfile
    }

    suspend fun deleteProfile(profileId: Int) {
        if (profileId <= 1) return // Protect profile 1 as root profile
        dao.clearShiftsForProfile(profileId)
        dao.clearDvirsForProfile(profileId)
        fuelDao.clearFuelForProfile(profileId)
        payWeekDao.clearPayRecordsForProfile(profileId)
        dao.deleteDriverProfileById(profileId)
        if (activeProfileId == profileId) {
            activeProfileIdFlow.value = 1
        }
    }

    suspend fun mergeProfiles(sourceProfileId: Int, destinationProfileId: Int) {
        if (sourceProfileId == destinationProfileId) return
        dao.reassignShifts(sourceProfileId, destinationProfileId)
        dao.reassignDvirs(sourceProfileId, destinationProfileId)
        dao.reassignFuelEntries(sourceProfileId, destinationProfileId)
        dao.reassignPayRecords(sourceProfileId, destinationProfileId)
        dao.deleteRemainingPayRecordsForProfile(sourceProfileId)
        dao.deleteDriverProfileById(sourceProfileId)

        if (activeProfileId == sourceProfileId) {
            activeProfileIdFlow.value = destinationProfileId
        }
    }

    suspend fun checkRestCompliance(
        requiredHours: Int = 10,
        nowMillis: Long = System.currentTimeMillis(),
        profileId: Int = activeProfileId
    ): RestComplianceCheck {
        val targetProfileId = if (profileId > 0) profileId else getDriverSettingsDirect().id
        val activeShift = dao.getActiveShiftDirect(targetProfileId)
        val lastShift = dao.getLastCompletedWorkedShift(targetProfileId)
        val requiredMinutes = requiredHours * 60
        if (lastShift == null || lastShift.signOutTimeMillis == null) {
            return RestComplianceCheck(
                compliant = true,
                offDutyMinutes = requiredMinutes.toLong(),
                requiredOffDutyMinutes = requiredMinutes,
                lastSignOutTimeMillis = null
            )
        }
        val endRestMillis = if (activeShift != null && activeShift.status == ShortHaulShiftEntity.STATUS_ON_DUTY) {
            activeShift.signInTimeMillis
        } else {
            nowMillis
        }
        val elapsedRestMillis = (endRestMillis - lastShift.signOutTimeMillis).coerceAtLeast(0L)
        val elapsedRestMinutes = elapsedRestMillis / (1000 * 60)
        val isCompliant = elapsedRestMinutes >= requiredMinutes
        return RestComplianceCheck(
            compliant = isCompliant,
            offDutyMinutes = elapsedRestMinutes,
            requiredOffDutyMinutes = requiredMinutes,
            lastSignOutTimeMillis = lastShift.signOutTimeMillis,
            lastShift = lastShift
        )
    }

    suspend fun resumeLastCompletedShift(
        nowMillis: Long = System.currentTimeMillis(),
        profileId: Int = activeProfileId
    ): ShortHaulShiftEntity? {
        val targetProfileId = if (profileId > 0) profileId else getDriverSettingsDirect().id
        val lastShift = dao.getLastCompletedWorkedShift(targetProfileId) ?: return null
        val signOutMillis = lastShift.signOutTimeMillis ?: return lastShift
        val interimBreakMinutes = ((nowMillis - signOutMillis) / (1000 * 60)).toInt().coerceAtLeast(0)
        val newBreakMinutes = lastShift.offDutyBreakMinutes + interimBreakMinutes
        val (cleanUserNotes, existingGen) = GeneratedShiftNotes.splitLegacyNotes(lastShift.notes, lastShift.generatedNotes)
        val updatedGen = GeneratedShiftNotes.withBreakMinutes(
            GeneratedShiftNotes.withResumedBreak(
                GeneratedShiftNotes.withoutOffDutySpan(existingGen),
                interimBreakMinutes
            ),
            newBreakMinutes
        )
        val resumedShift = lastShift.copy(
            signOutTimeMillis = null,
            status = ShortHaulShiftEntity.STATUS_ON_DUTY,
            offDutyBreakMinutes = newBreakMinutes,
            breakStartTimeMillis = 0L,
            lastAutoSaveMillis = nowMillis,
            notes = cleanUserNotes,
            generatedNotes = updatedGen
        )
        dao.updateShift(resumedShift)
        reconcileOffDutyConflictsWithWorkedShift(resumedShift)
        return resumedShift
    }

    suspend fun signIn(
        baseOfOperations: String,
        truckNumber: String,
        trailerNumber: String,
        startOdometer: Int,
        is150Confirmed: Boolean,
        notes: String,
        carrierName: String = "",
        usdotNumber: String = "",
        trailersUsed: String = "",
        profileId: Int = activeProfileId
    ): Long {
        val targetProfileId = if (profileId > 0) profileId else getDriverSettingsDirect().id
        setActiveProfileId(targetProfileId)
        val now = System.currentTimeMillis()
        val terminalZone = getDriverSettingsDirect(targetProfileId).resolveTerminalZoneId()
        val todayEpochDay = LocalDate.now(terminalZone).toEpochDay()
        val (cleanUserNotes, initialGenNotes) = GeneratedShiftNotes.splitLegacyNotes(notes)
        val shift = ShortHaulShiftEntity(
            driverProfileId = targetProfileId,
            dateEpochDay = todayEpochDay,
            baseOfOperations = baseOfOperations.ifBlank { "Home Terminal" },
            signInTimeMillis = now,
            signOutTimeMillis = null,
            totalOnDutyMinutes = 0,
            truckNumber = truckNumber,
            trailerNumber = trailerNumber,
            trailersUsed = trailersUsed,
            carrierName = carrierName,
            usdotNumber = usdotNumber,
            startOdometer = startOdometer,
            endOdometer = startOdometer,
            is150AirMileConfirmed = is150Confirmed,
            status = ShortHaulShiftEntity.STATUS_ON_DUTY,
            notes = cleanUserNotes,
            generatedNotes = GeneratedShiftNotes.withoutOffDutySpan(initialGenNotes),
            lastAutoSaveMillis = now,
            offDutyBreakMinutes = 0,
            breakStartTimeMillis = 0L
        )
        val insertedId = dao.insertShift(shift)

        // Reconcile and fill preceding off-duty gap from previous worked shift's sign-out up to new shift's sign-in
        val allWorkedShifts = dao.getAllShiftsForProfile(targetProfileId).filter {
            it.isWorkedShift() && it.id != insertedId
        }
        val prevWorkedShift = allWorkedShifts
            .filter { (it.signOutTimeMillis ?: it.signInTimeMillis) <= now }
            .maxByOrNull { it.signOutTimeMillis ?: it.signInTimeMillis }

        if (prevWorkedShift != null) {
            val prevSignOut = prevWorkedShift.signOutTimeMillis ?: prevWorkedShift.signInTimeMillis
            if (now > prevSignOut + 60000L) {
                val zoneId = terminalZone
                val prevEndEpoch = Instant.ofEpochMilli(prevSignOut).atZone(zoneId).toLocalDate().toEpochDay()
                val nowEpoch = Instant.ofEpochMilli(now).atZone(zoneId).toLocalDate().toEpochDay()

                var gapDay = prevEndEpoch
                while (gapDay <= nowEpoch) {
                    val localDate = LocalDate.ofEpochDay(gapDay)
                    val startOfDayMillis = localDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
                    val endOfDayMillis = localDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1000L

                    val effectiveOffDutyStart = maxOf(prevSignOut, startOfDayMillis)
                    val effectiveOffDutyEnd = minOf(now, endOfDayMillis + 1000L)

                    if (effectiveOffDutyEnd > effectiveOffDutyStart + 60000L) {
                        val spanLabel = "Off Duty (${formatTime24H(effectiveOffDutyStart, zoneId)} - ${formatTime24H(effectiveOffDutyEnd, zoneId)})"
                        val existingShiftsOnDay = dao.getShiftsBetweenEpochDays(gapDay, gapDay, targetProfileId)
                        val existingOffDuty = existingShiftsOnDay.firstOrNull { it.isOffDutyShift() && it.id != insertedId }
                        if (existingOffDuty == null) {
                            val offDutyShift = ShortHaulShiftEntity(
                                driverProfileId = targetProfileId,
                                dateEpochDay = gapDay,
                                baseOfOperations = baseOfOperations.ifBlank { "Home Terminal" },
                                signInTimeMillis = effectiveOffDutyStart,
                                signOutTimeMillis = effectiveOffDutyEnd,
                                totalOnDutyMinutes = 0,
                                truckNumber = "",
                                trailerNumber = "",
                                trailersUsed = "",
                                carrierName = carrierName,
                                usdotNumber = usdotNumber,
                                startOdometer = 0,
                                endOdometer = 0,
                                is150AirMileConfirmed = true,
                                status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                                notes = "",
                                generatedNotes = spanLabel,
                                lastAutoSaveMillis = now
                            )
                            dao.insertShift(offDutyShift)
                        } else if (existingOffDuty.signOutTimeMillis == null || existingOffDuty.signOutTimeMillis < effectiveOffDutyEnd) {
                            val (uNotes, gNotes) = GeneratedShiftNotes.splitLegacyNotes(existingOffDuty.notes, existingOffDuty.generatedNotes)
                            val updatedOffDuty = existingOffDuty.copy(
                                signInTimeMillis = minOf(existingOffDuty.signInTimeMillis, effectiveOffDutyStart),
                                signOutTimeMillis = effectiveOffDutyEnd,
                                notes = uNotes,
                                generatedNotes = GeneratedShiftNotes.withOffDutySpan(gNotes, spanLabel),
                                lastAutoSaveMillis = now
                            )
                            dao.updateShift(updatedOffDuty)
                        }
                    }
                    gapDay++
                }
            }
        }
        consolidateAndCombineOffDutyShifts(targetProfileId)
        return insertedId
    }

    suspend fun autoSaveShiftTimer(
        shiftId: Long,
        elapsedMinutes: Int,
        autoSaveMillis: Long = System.currentTimeMillis()
    ) {
        dao.autoSaveShiftTimer(shiftId, elapsedMinutes, autoSaveMillis)
    }

    suspend fun signOut(
        activeShift: ShortHaulShiftEntity,
        endOdometer: Int,
        notes: String,
        loadCount: Int = -1,
        replaceUserNotes: Boolean = false
    ) {
        val now = System.currentTimeMillis()
        val totalBreakMinutes = activeShift.getTotalBreakMinutesAt(now)
        val windowElapsedMinutes = ((now - activeShift.signInTimeMillis) / (1000 * 60)).toInt().coerceAtLeast(1)
        val netOnDutyMinutes = (windowElapsedMinutes - totalBreakMinutes).coerceAtLeast(1)

        val (existingUserNotes, existingGenNotes) = GeneratedShiftNotes.splitLegacyNotes(
            activeShift.notes,
            activeShift.generatedNotes
        )
        val (incomingUserNotes, incomingGenNotes) = GeneratedShiftNotes.splitLegacyNotes(
            notes,
            existingGenNotes
        )

        val finalUserNotes = if (replaceUserNotes) {
            incomingUserNotes.trim()
        } else {
            listOf(existingUserNotes.trim(), incomingUserNotes.trim())
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString("\n")
        }

        var updatedGenNotes = GeneratedShiftNotes.withoutOffDutySpan(incomingGenNotes)
        updatedGenNotes = GeneratedShiftNotes.withBreakMinutes(updatedGenNotes, totalBreakMinutes)
        if (loadCount >= 0) {
            updatedGenNotes = GeneratedShiftNotes.withLoadsCompleted(updatedGenNotes, loadCount)
        }

        val updatedShift = activeShift.copy(
            signOutTimeMillis = now,
            totalOnDutyMinutes = netOnDutyMinutes,
            offDutyBreakMinutes = totalBreakMinutes,
            breakStartTimeMillis = 0L,
            endOdometer = if (endOdometer > 0) endOdometer else activeShift.startOdometer,
            status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
            notes = finalUserNotes,
            generatedNotes = updatedGenNotes,
            lastAutoSaveMillis = now
        )
        dao.updateShift(updatedShift)
        consolidateAndCombineOffDutyShifts(updatedShift.driverProfileId)
    }

    suspend fun saveDvir(
        shiftId: Long,
        inspectionType: String,
        truckNumber: String,
        trailerNumber: String,
        odometer: Int,
        isSatisfactory: Boolean,
        defectsSummary: String,
        failedItems: List<String>,
        driverSignature: String,
        vehicleType: String = DvirInspectionEntity.VEHICLE_TRUCK,
        profileId: Int = activeProfileId
    ): Long {
        val dvir = DvirInspectionEntity(
            driverProfileId = profileId,
            shiftId = shiftId,
            timestampMillis = System.currentTimeMillis(),
            inspectionType = DvirInspectionEntity.normalizeInspectionType(inspectionType),
            truckNumber = truckNumber,
            trailerNumber = trailerNumber,
            odometer = odometer,
            isSatisfactory = isSatisfactory,
            defectsSummary = defectsSummary,
            failedItems = failedItems.joinToString(", "),
            driverSignature = driverSignature.ifBlank { "Driver Signature On File" },
            vehicleType = vehicleType
        )
        return dao.insertDvir(dvir)
    }

    suspend fun updateDvir(dvir: DvirInspectionEntity) {
        dao.updateDvir(dvir)
    }

    suspend fun deleteDvirById(dvirId: Long) {
        dao.deleteDvirById(dvirId)
    }

    suspend fun getPrecedingDaysSummary(
        currentEpochDay: Long = LocalDate.now().toEpochDay(),
        daysWindow: Int = 7,
        profileId: Int = activeProfileId,
        cycleDays: Int = 8,
        cycleMaxMinutes: Int = 70 * 60,
        resetHours: Int = 34,
        activeOnDutyMinutes: Int = 0
    ): Preceding7DaysSummary {
        val startEpochDay = currentEpochDay - daysWindow
        val endEpochDay = currentEpochDay - 1
        val rawShifts = dao.getShiftsBetweenEpochDays(startEpochDay, endEpochDay, profileId)
        // Filter out redundant 0-minute split placeholders on days where a worked shift exists,
        // and keep at most one 0-minute Off-Duty record on purely Off-Duty days.
        val shifts = rawShifts
            .groupBy { it.dateEpochDay }
            .toSortedMap()
            .flatMap { (_, dayShifts) ->
                val worked = dayShifts.filter { it.isWorkedShift() }
                if (worked.isNotEmpty()) {
                    worked
                } else {
                    listOf(dayShifts.first())
                }
            }
        val activeShiftInRaw = rawShifts.find { it.status == ShortHaulShiftEntity.STATUS_ON_DUTY }
        val activeShiftSavedMins = activeShiftInRaw?.totalOnDutyMinutes ?: 0
        val activeAdditionalMins = if (activeShiftInRaw != null) {
            (activeOnDutyMinutes - activeShiftSavedMins).coerceAtLeast(0)
        } else {
            0
        }
        val totalMinutes = shifts.sumOf { it.totalOnDutyMinutes } + activeAdditionalMins
        val workedDaysCount = (shifts.filter { it.isWorkedShift() }.map { it.dateEpochDay } + if (activeOnDutyMinutes > 0) listOf(currentEpochDay) else emptyList()).distinct().size

        // Rolling window INCLUDING today (today + previous daysWindow-1 days) for the driver-facing Shift tab card.
        // The active ON_DUTY shift uses live net minutes instead of its last auto-saved checkpoint.
        val rollingStartEpochDay = currentEpochDay - (daysWindow - 1)
        val rollingShifts = dao.getShiftsBetweenEpochDays(rollingStartEpochDay, currentEpochDay, profileId)
        val rollingMinutesByShift = rollingShifts.map { s ->
            s to if (s.status == ShortHaulShiftEntity.STATUS_ON_DUTY) {
                maxOf(activeOnDutyMinutes, s.totalOnDutyMinutes)
            } else {
                s.totalOnDutyMinutes
            }
        }
        val rollingWindowMinutes = rollingMinutesByShift.sumOf { it.second }
        val rollingDaysCount = rollingMinutesByShift
            .filter { it.second > 0 }
            .map { it.first.dateEpochDay }
            .distinct()
            .size

        // Weekly Cycle (60h/7d, 70h/8d US, or 70h/7d Canada) with 34h/36h Consecutive Off-Duty Reset detection
        val cycleStartEpochDay = currentEpochDay - (cycleDays - 1)
        val cycleShifts = dao.getShiftsBetweenEpochDays(cycleStartEpochDay, currentEpochDay, profileId)
            .filter { it.isWorkedShift() }
            .sortedBy { it.signInTimeMillis }

        val resetThresholdMillis = resetHours * 3600_000L
        var lastResetMillis: Long? = null
        var postResetMinutes = 0

        for (i in cycleShifts.indices) {
            val s = cycleShifts[i]
            if (i > 0) {
                val prevOut = cycleShifts[i - 1].signOutTimeMillis ?: cycleShifts[i - 1].signInTimeMillis
                if (s.signInTimeMillis - prevOut >= resetThresholdMillis) {
                    lastResetMillis = s.signInTimeMillis
                    postResetMinutes = 0
                }
            }
            if (s.status != ShortHaulShiftEntity.STATUS_ON_DUTY) {
                postResetMinutes += s.totalOnDutyMinutes
            }
        }

        // Also check if time since the last completed shift until now qualifies as a completed 34h/36h reset
        val lastCompleted = cycleShifts.lastOrNull { it.status == ShortHaulShiftEntity.STATUS_OFF_DUTY }
        val nowMillis = System.currentTimeMillis()
        if (lastCompleted != null && activeOnDutyMinutes == 0) {
            val prevOut = lastCompleted.signOutTimeMillis ?: lastCompleted.signInTimeMillis
            if (nowMillis - prevOut >= resetThresholdMillis) {
                lastResetMillis = nowMillis
                postResetMinutes = 0
            }
        }

        val totalCycleUsed = postResetMinutes + activeOnDutyMinutes

        return Preceding7DaysSummary(
            totalMinutes = totalMinutes,
            daysCount = workedDaysCount,
            windowDays = daysWindow,
            shifts = shifts,
            cycleMaxMinutes = cycleMaxMinutes,
            cycleUsedMinutes = totalCycleUsed,
            hasCycleReset = lastResetMillis != null,
            lastCycleResetTimeMillis = lastResetMillis,
            rollingWindowMinutes = rollingWindowMinutes,
            rollingDaysCount = rollingDaysCount
        )
    }

    private fun normalizeShiftNotes(shift: ShortHaulShiftEntity): ShortHaulShiftEntity {
        val (uNotes, gNotes) = GeneratedShiftNotes.splitLegacyNotes(shift.notes, shift.generatedNotes)
        val updatedGen = if (shift.isOffDutyShift()) {
            if (gNotes.isBlank()) "Off Duty" else gNotes
        } else {
            GeneratedShiftNotes.withBreakMinutes(
                GeneratedShiftNotes.withoutOffDutySpan(gNotes),
                shift.offDutyBreakMinutes
            )
        }
        return shift.copy(notes = uNotes, generatedNotes = updatedGen)
    }

    suspend fun updateActiveShiftMetadata(shift: ShortHaulShiftEntity) {
        val profileId = if (shift.driverProfileId > 0) shift.driverProfileId else activeProfileId
        val normalized = normalizeShiftNotes(shift.copy(driverProfileId = profileId))
        dao.updateShift(normalized)
    }

    suspend fun syncShiftGeneratedLoadsForDay(
        epochDay: Long,
        loadCount: Int,
        enableLoadCounter: Boolean,
        profileId: Int = activeProfileId
    ) {
        val targetProfileId = if (profileId > 0) profileId else activeProfileId
        val dayShifts = dao.getShiftsBetweenEpochDays(epochDay, epochDay, targetProfileId)
            .filter { it.isWorkedShift() }
        if (dayShifts.isEmpty()) return
        val targetShift = dayShifts.maxByOrNull { it.signInTimeMillis } ?: return
        val (uNotes, gNotes) = GeneratedShiftNotes.splitLegacyNotes(targetShift.notes, targetShift.generatedNotes)
        val updatedGen = if (enableLoadCounter) {
            GeneratedShiftNotes.withLoadsCompleted(gNotes, loadCount)
        } else {
            GeneratedShiftNotes.withLoadsCompleted(gNotes, 0)
        }
        if (uNotes != targetShift.notes || updatedGen != targetShift.generatedNotes) {
            dao.updateShift(targetShift.copy(notes = uNotes, generatedNotes = updatedGen))
        }
    }

    suspend fun updateShift(shift: ShortHaulShiftEntity) {
        val profileId = if (shift.driverProfileId > 0) shift.driverProfileId else activeProfileId
        val targetShift = normalizeShiftNotes(shift.copy(driverProfileId = profileId))
        dao.updateShift(targetShift)
        consolidateAndCombineOffDutyShifts(profileId)
    }

    suspend fun deleteShift(shift: ShortHaulShiftEntity) {
        val profileId = if (shift.driverProfileId > 0) shift.driverProfileId else activeProfileId
        dao.deleteShift(shift)
        rebuildOffDutyGapsForDay(shift.dateEpochDay, profileId)
        consolidateAndCombineOffDutyShifts(profileId)
    }

    suspend fun consolidateAndCombineOffDutyShifts(profileId: Int = activeProfileId) {
        val allShifts = dao.getAllShiftsForProfile(profileId)
        if (allShifts.isEmpty()) return

        val zoneId = getDriverSettingsDirect(profileId).resolveTerminalZoneId()

        // 1. Identify all worked/on-duty shifts for this profile
        val workedShifts = allShifts
            .filter { it.isWorkedShift() }
            .sortedBy { it.signInTimeMillis }
        if (workedShifts.isEmpty()) return

        val today = LocalDate.now(zoneId)
        val nowMillis = System.currentTimeMillis()

        // 2. Determine bounds:
        // Preceding days: start of the month of the earliest worked shift,
        // safely clamped to the 8-month audit retention window.
        val earliestDate = Instant.ofEpochMilli(workedShifts.minOf { it.signInTimeMillis })
            .atZone(zoneId)
            .toLocalDate()
        val latestDate = Instant.ofEpochMilli(workedShifts.maxOf { it.signOutTimeMillis ?: it.signInTimeMillis })
            .atZone(zoneId)
            .toLocalDate()

        val auditFloorDate = today.minusMonths(AUDIT_RETENTION_MONTHS).withDayOfMonth(1)
        val rawStartDate = YearMonth.from(earliestDate).atDay(1)
        val generationStartDate = if (rawStartDate.isBefore(auditFloorDate)) auditFloorDate else rawStartDate
        val generationEndDate = maxOf(today, latestDate)

        val deleteIds = LinkedHashSet<Long>()
        val updatesById = LinkedHashMap<Long, ShortHaulShiftEntity>()
        val pendingOffDutyInserts = mutableListOf<ShortHaulShiftEntity>()
        val retainedOffDutyByDay = HashMap<Long, MutableList<ShortHaulShiftEntity>>()

        // 3. Bucket existing off-duty placeholder shifts in memory & mark out-of-range placeholders for deletion
        for (shift in allShifts) {
            if (!shift.isOffDutyShift()) continue
            val offDutyDate = Instant.ofEpochMilli(shift.signInTimeMillis)
                .atZone(zoneId)
                .toLocalDate()
            if (offDutyDate.isBefore(generationStartDate) || offDutyDate.isAfter(generationEndDate)) {
                if (shift.id > 0) deleteIds.add(shift.id)
            } else {
                retainedOffDutyByDay.getOrPut(shift.dateEpochDay) { mutableListOf() }.add(shift)
            }
        }

        // Index worked shifts by epoch days they overlap for O(1) per-day lookup
        val workedByDay = HashMap<Long, MutableList<ShortHaulShiftEntity>>()
        val minGenEpoch = generationStartDate.toEpochDay()
        val maxGenEpoch = generationEndDate.toEpochDay()
        for (worked in workedShifts) {
            val wStartDay = Instant.ofEpochMilli(worked.signInTimeMillis).atZone(zoneId).toLocalDate().toEpochDay()
            val wEndMillis = worked.signOutTimeMillis ?: worked.signInTimeMillis
            val wEndDay = Instant.ofEpochMilli(wEndMillis).atZone(zoneId).toLocalDate().toEpochDay()
            val clampedStart = maxOf(wStartDay, minGenEpoch)
            val clampedEnd = minOf(wEndDay, maxGenEpoch)
            for (d in clampedStart..clampedEnd) {
                workedByDay.getOrPut(d) { mutableListOf() }.add(worked)
            }
        }

        // 4. Single linear pass over [generationStartDate..generationEndDate] in memory
        val sampleWorked = workedShifts.last()
        var currentDay = generationStartDate
        while (!currentDay.isAfter(generationEndDate)) {
            val epochDay = currentDay.toEpochDay()
            val dayStartMillis = currentDay.atStartOfDay(zoneId).toInstant().toEpochMilli()
            val dayEndMillis = currentDay.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1000L

            val dayWorked = workedByDay[epochDay]
                ?.filter { w ->
                    val wEnd = w.signOutTimeMillis ?: w.signInTimeMillis
                    w.signInTimeMillis <= dayEndMillis && wEnd >= dayStartMillis
                }
                ?.sortedBy { it.signInTimeMillis }
                .orEmpty()

            val existingOffDuty = retainedOffDutyByDay[epochDay]

            if (dayWorked.isNotEmpty()) {
                // Preserve any custom user note entered on an off-duty record for this day
                val preservedUserNote = existingOffDuty
                    ?.map { it.userNotes }
                    ?.firstOrNull { it.isNotBlank() }
                    .orEmpty()
                // Remove old placeholders on worked days and generate exact pre/inter/post-shift off-duty gaps
                existingOffDuty?.forEach { if (it.id > 0) deleteIds.add(it.id) }
                retainedOffDutyByDay.remove(epochDay)

                val completedDayWorked = dayWorked.filter { it.totalOnDutyMinutes > 0 && it.signOutTimeMillis != null }
                if (completedDayWorked.isNotEmpty()) {
                    var cursorMillis = dayStartMillis
                    val refShift = completedDayWorked.last()
                    val generatedForDay = mutableListOf<ShortHaulShiftEntity>()

                    for (w in completedDayWorked) {
                        val effIn = maxOf(w.signInTimeMillis, dayStartMillis)
                        val effOut = minOf(w.signOutTimeMillis!!, dayEndMillis + 1000L)
                        if (effIn > cursorMillis + 60_000L) {
                            generatedForDay.add(
                                ShortHaulShiftEntity(
                                    driverProfileId = profileId,
                                    dateEpochDay = epochDay,
                                    baseOfOperations = w.baseOfOperations.ifBlank { "Home Terminal" },
                                    signInTimeMillis = cursorMillis,
                                    signOutTimeMillis = effIn,
                                    totalOnDutyMinutes = 0,
                                    carrierName = w.carrierName,
                                    usdotNumber = w.usdotNumber,
                                    is150AirMileConfirmed = true,
                                    status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                                    notes = if (generatedForDay.isEmpty()) preservedUserNote else "",
                                    generatedNotes = "Off Duty (${formatTime24H(cursorMillis, zoneId)} - ${formatTime24H(effIn, zoneId)})",
                                    lastAutoSaveMillis = nowMillis
                                )
                            )
                        }
                        if (effOut > cursorMillis) cursorMillis = effOut
                    }
                    if (cursorMillis < dayEndMillis - 60_000L) {
                        generatedForDay.add(
                            ShortHaulShiftEntity(
                                driverProfileId = profileId,
                                dateEpochDay = epochDay,
                                baseOfOperations = refShift.baseOfOperations.ifBlank { "Home Terminal" },
                                signInTimeMillis = cursorMillis,
                                signOutTimeMillis = dayEndMillis,
                                totalOnDutyMinutes = 0,
                                carrierName = refShift.carrierName,
                                usdotNumber = refShift.usdotNumber,
                                is150AirMileConfirmed = true,
                                status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                                notes = if (generatedForDay.isEmpty()) preservedUserNote else "",
                                generatedNotes = "Off Duty (${formatTime24H(cursorMillis, zoneId)} - ${formatTime24H(dayEndMillis, zoneId)})",
                                lastAutoSaveMillis = nowMillis
                            )
                        )
                    }
                    if (generatedForDay.isNotEmpty()) {
                        pendingOffDutyInserts.addAll(generatedForDay)
                    }
                }
            } else {
                // Day has NO worked shifts -> Ensure a single 24-hour off-duty placeholder
                if (existingOffDuty.isNullOrEmpty()) {
                    pendingOffDutyInserts.add(
                        ShortHaulShiftEntity(
                            driverProfileId = profileId,
                            dateEpochDay = epochDay,
                            baseOfOperations = sampleWorked.baseOfOperations.ifBlank { "Home Terminal" },
                            signInTimeMillis = dayStartMillis,
                            signOutTimeMillis = dayEndMillis,
                            totalOnDutyMinutes = 0,
                            carrierName = sampleWorked.carrierName,
                            usdotNumber = sampleWorked.usdotNumber,
                            is150AirMileConfirmed = true,
                            status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                            notes = "",
                            generatedNotes = "Off Duty",
                            lastAutoSaveMillis = nowMillis
                        )
                    )
                } else {
                    val primary = existingOffDuty.first()
                    val (uNotes, gNotes) = GeneratedShiftNotes.splitLegacyNotes(primary.notes, primary.generatedNotes)
                    val targetSpanLabel = if (gNotes.contains("No hours worked", ignoreCase = true)) {
                        "Off Duty (No hours worked)"
                    } else {
                        "Off Duty"
                    }
                    val updatedGen = GeneratedShiftNotes.withOffDutySpan(gNotes, targetSpanLabel)
                    if (primary.signInTimeMillis != dayStartMillis ||
                        primary.signOutTimeMillis != dayEndMillis ||
                        primary.notes != uNotes ||
                        primary.generatedNotes != updatedGen
                    ) {
                        val aligned = primary.copy(
                            signInTimeMillis = dayStartMillis,
                            signOutTimeMillis = dayEndMillis,
                            notes = uNotes,
                            generatedNotes = updatedGen,
                            lastAutoSaveMillis = nowMillis
                        )
                        updatesById[aligned.id] = aligned
                        retainedOffDutyByDay[epochDay] = mutableListOf(aligned)
                    }
                    // Delete any extra off-duty duplicates on this full off-duty day immediately
                    for (dupIndex in 1 until existingOffDuty.size) {
                        val dup = existingOffDuty[dupIndex]
                        if (dup.id > 0) deleteIds.add(dup.id)
                    }
                    if (existingOffDuty.size > 1) {
                        retainedOffDutyByDay[epochDay] = mutableListOf(updatesById[primary.id] ?: primary)
                    }
                }
            }
            currentDay = currentDay.plusDays(1)
        }

        // 5. Combine any remaining adjacent same-day off-duty records in a single O(K log K) pass
        val allCandidateOffDuty = (retainedOffDutyByDay.values.flatten() + pendingOffDutyInserts)
            .sortedBy { it.signInTimeMillis }
            .toMutableList()
        val finalInserts = mutableListOf<ShortHaulShiftEntity>()

        var workedIdx = 0
        var i = 0
        while (i < allCandidateOffDuty.size) {
            var current = allCandidateOffDuty[i]
            var j = i + 1
            while (j < allCandidateOffDuty.size) {
                val next = allCandidateOffDuty[j]
                val currentOut = current.signOutTimeMillis ?: current.signInTimeMillis
                val nextIn = next.signInTimeMillis
                val currentDate = Instant.ofEpochMilli(current.signInTimeMillis).atZone(zoneId).toLocalDate()
                val nextDate = Instant.ofEpochMilli(nextIn).atZone(zoneId).toLocalDate()
                if (currentDate != nextDate || nextIn > currentOut + 60_000L) break

                val nextOut = next.signOutTimeMillis ?: nextIn
                while (workedIdx < workedShifts.size && workedShifts[workedIdx].signInTimeMillis < current.signInTimeMillis) {
                    workedIdx++
                }
                val hasWorkedBetween = workedIdx < workedShifts.size && workedShifts[workedIdx].signInTimeMillis < nextOut
                if (hasWorkedBetween) break

                val mergedOut = maxOf(currentOut, nextOut)
                val dayStartMillis = currentDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
                val dayEndMillis = currentDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1000L
                val isFullDay = current.signInTimeMillis <= dayStartMillis + 60_000L && mergedOut >= dayEndMillis - 60_000L
                val newSpanLabel = if (isFullDay) {
                    "Off Duty"
                } else {
                    "Off Duty (${formatTime24H(current.signInTimeMillis, zoneId)} - ${formatTime24H(mergedOut, zoneId)})"
                }
                val mergedUserNotes = listOf(current.userNotes, next.userNotes)
                    .filter { it.isNotBlank() }
                    .distinct()
                    .joinToString("\n")
                current = current.copy(
                    signOutTimeMillis = mergedOut,
                    notes = mergedUserNotes,
                    generatedNotes = GeneratedShiftNotes.withOffDutySpan(current.effectiveGeneratedNotes, newSpanLabel),
                    lastAutoSaveMillis = nowMillis
                )
                if (next.id > 0) deleteIds.add(next.id)
                j++
            }
            if (current.id > 0) {
                if (current !== allCandidateOffDuty[i]) {
                    updatesById[current.id] = current
                }
            } else {
                finalInserts.add(current)
            }
            i = j
        }

        // 6. Execute single atomic Room @Transaction batch
        val finalUpdates = updatesById.values.filter { it.id !in deleteIds }
        if (deleteIds.isNotEmpty() || finalUpdates.isNotEmpty() || finalInserts.isNotEmpty()) {
            dao.applyShiftReconciliationBatch(
                deleteIds = deleteIds.toList(),
                updates = finalUpdates,
                inserts = finalInserts
            )
        }
    }

    private suspend fun rebuildOffDutyGapsForDay(epochDay: Long, profileId: Int) {
        val zoneId = getDriverSettingsDirect(profileId).resolveTerminalZoneId()
        val existingShiftsOnDay = dao.getShiftsBetweenEpochDays(epochDay, epochDay, profileId)
        val allProfileShifts = dao.getAllShiftsForProfile(profileId)
        val localDate = LocalDate.ofEpochDay(epochDay)
        val startOfDayMillis = localDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endOfDayMillis = localDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1000L

        val workedShifts = allProfileShifts.filter { s ->
            s.isWorkedShift() &&
            s.signInTimeMillis <= endOfDayMillis && (s.signOutTimeMillis ?: s.signInTimeMillis) >= startOfDayMillis
        }

        // Remove old zero-minute off-duty placeholder records on this day
        val offDutyPlaceholders = existingShiftsOnDay.filter { it.isOffDutyShift() }
        val preservedUserNote = offDutyPlaceholders.map { it.userNotes }.firstOrNull { it.isNotBlank() }.orEmpty()
        offDutyPlaceholders.forEach { dao.deleteShift(it) }

        if (workedShifts.isNotEmpty()) {
            workedShifts.forEach { worked ->
                syncSurroundingOffDutyGapsForDay(worked, epochDay)
            }
        } else {
            val fullDayOffDuty = ShortHaulShiftEntity(
                driverProfileId = profileId,
                dateEpochDay = epochDay,
                baseOfOperations = "Home Terminal",
                signInTimeMillis = startOfDayMillis,
                signOutTimeMillis = endOfDayMillis,
                totalOnDutyMinutes = 0,
                status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                notes = preservedUserNote,
                generatedNotes = "Off Duty",
                lastAutoSaveMillis = System.currentTimeMillis()
            )
            dao.insertShift(fullDayOffDuty)
        }
    }

    private suspend fun syncSurroundingOffDutyGapsForDay(targetShift: ShortHaulShiftEntity, epochDay: Long) {
        val profileId = if (targetShift.driverProfileId > 0) targetShift.driverProfileId else activeProfileId
        if (targetShift.totalOnDutyMinutes <= 0 || targetShift.signOutTimeMillis == null) return

        val zoneId = getDriverSettingsDirect(profileId).resolveTerminalZoneId()
        val localDate = LocalDate.ofEpochDay(epochDay)
        val startOfDayMillis = localDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endOfDayMillis = localDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1000L

        val signIn = targetShift.signInTimeMillis
        val signOut = targetShift.signOutTimeMillis

        if (signIn > endOfDayMillis || signOut < startOfDayMillis) return

        val existingShiftsOnDay = dao.getShiftsBetweenEpochDays(epochDay, epochDay, profileId)

        // Remove existing 0-minute Off-Duty placeholder/gap shifts on this date
        val offDutyPlaceholders = existingShiftsOnDay.filter {
            it.isOffDutyShift()
        }
        val preservedUserNote = offDutyPlaceholders.map { it.userNotes }.firstOrNull { it.isNotBlank() }.orEmpty()
        offDutyPlaceholders.forEach { dao.deleteShift(it) }

        // All worked shifts overlapping this day (including targetShift and any other worked shifts)
        val allProfileShifts = dao.getAllShiftsForProfile(profileId)
        val otherWorkedShifts = allProfileShifts.filter { s ->
            s.isWorkedShift() && s.id != targetShift.id
        }.filter { s ->
            val sEnd = s.signOutTimeMillis ?: s.signInTimeMillis
            s.signInTimeMillis <= endOfDayMillis && sEnd >= startOfDayMillis
        }

        val effectiveSignIn = maxOf(signIn, startOfDayMillis)
        val effectiveSignOut = minOf(signOut, endOfDayMillis + 1000L)

        // Pre-shift gap start is bounded by 00:00 or the latest signOut of any earlier worked shift
        val precedingWorkedShift = otherWorkedShifts
            .filter { (it.signOutTimeMillis ?: it.signInTimeMillis) <= effectiveSignIn }
            .maxByOrNull { it.signOutTimeMillis ?: it.signInTimeMillis }
        val gapStartMillis = precedingWorkedShift?.signOutTimeMillis ?: startOfDayMillis

        // Post-shift gap end is bounded by 24:00 or the earliest signIn of any later worked shift
        val followingWorkedShift = otherWorkedShifts
            .filter { it.signInTimeMillis >= effectiveSignOut }
            .minByOrNull { it.signInTimeMillis }
        val gapEndMillis = followingWorkedShift?.signInTimeMillis ?: endOfDayMillis

        var userNoteAssigned = false

        // 1. Surrounding Pre-Shift Off-Duty period if gap is > 1 min
        if (effectiveSignIn > gapStartMillis + 60000L) {
            val preShiftOffDuty = ShortHaulShiftEntity(
                driverProfileId = profileId,
                dateEpochDay = epochDay,
                baseOfOperations = targetShift.baseOfOperations.ifBlank { "Home Terminal" },
                signInTimeMillis = gapStartMillis,
                signOutTimeMillis = effectiveSignIn,
                totalOnDutyMinutes = 0,
                truckNumber = "",
                trailerNumber = "",
                trailersUsed = "",
                carrierName = targetShift.carrierName,
                usdotNumber = targetShift.usdotNumber,
                startOdometer = 0,
                endOdometer = 0,
                is150AirMileConfirmed = true,
                status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                notes = preservedUserNote,
                generatedNotes = "Off Duty (${formatTime24H(gapStartMillis, zoneId)} - ${formatTime24H(effectiveSignIn, zoneId)})",
                lastAutoSaveMillis = System.currentTimeMillis()
            )
            userNoteAssigned = true
            dao.insertShift(preShiftOffDuty)
        }

        // 2. Surrounding Post-Shift Off-Duty period if gap is > 1 min
        if (effectiveSignOut < gapEndMillis - 60000L) {
            val postShiftOffDuty = ShortHaulShiftEntity(
                driverProfileId = profileId,
                dateEpochDay = epochDay,
                baseOfOperations = targetShift.baseOfOperations.ifBlank { "Home Terminal" },
                signInTimeMillis = effectiveSignOut,
                signOutTimeMillis = gapEndMillis,
                totalOnDutyMinutes = 0,
                truckNumber = "",
                trailerNumber = "",
                trailersUsed = "",
                carrierName = targetShift.carrierName,
                usdotNumber = targetShift.usdotNumber,
                startOdometer = 0,
                endOdometer = 0,
                is150AirMileConfirmed = true,
                status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                notes = if (!userNoteAssigned) preservedUserNote else "",
                generatedNotes = "Off Duty (${formatTime24H(effectiveSignOut, zoneId)} - ${formatTime24H(gapEndMillis, zoneId)})",
                lastAutoSaveMillis = System.currentTimeMillis()
            )
            dao.insertShift(postShiftOffDuty)
        }
    }

    /**
     * Dynamically trims, splits, or deletes any existing off-duty shifts (or gap-fillers)
     * that conflict or overlap with the given worked shift interval.
     */
    private suspend fun reconcileOffDutyConflictsWithWorkedShift(targetShift: ShortHaulShiftEntity) {
        val profileId = if (targetShift.driverProfileId > 0) targetShift.driverProfileId else activeProfileId
        val zoneId = getDriverSettingsDirect(profileId).resolveTerminalZoneId()

        val shiftStart = targetShift.signInTimeMillis
        val shiftEnd = targetShift.signOutTimeMillis ?: (targetShift.signInTimeMillis + 60000L)

        // Query all shifts for this profile
        val allProfileShifts = dao.getAllShiftsForProfile(profileId)
        val offDutyShifts = allProfileShifts.filter {
            it.id != targetShift.id && it.isOffDutyShift() && (it.truckNumber.isBlank() || it.effectiveGeneratedNotes.startsWith("Off Duty"))
        }

        for (offDuty in offDutyShifts) {
            val odStart = offDuty.signInTimeMillis
            val odLocalDate = LocalDate.ofEpochDay(offDuty.dateEpochDay)
            val odEnd = offDuty.signOutTimeMillis ?: (odLocalDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1000L)
            val (uNotes, gNotes) = GeneratedShiftNotes.splitLegacyNotes(offDuty.notes, offDuty.generatedNotes)

            // Check if there is any temporal overlap
            val hasOverlap = odStart < shiftEnd && odEnd > shiftStart
            if (!hasOverlap) continue

            if (odStart >= shiftStart && odEnd <= shiftEnd) {
                // Case A: The off-duty block is completely enveloped by the new worked shift -> delete it
                dao.deleteShift(offDuty)
            } else if (odStart < shiftStart && odEnd > shiftEnd) {
                // Case D: The target shift falls squarely inside this off-duty block -> split into two
                var userNoteKeptOnPre = false
                if (shiftStart > odStart + 60000L) {
                    val span = "Off Duty (${formatTime24H(odStart, zoneId)} - ${formatTime24H(shiftStart, zoneId)})"
                    val preTrimmed = offDuty.copy(
                        signOutTimeMillis = shiftStart,
                        notes = uNotes,
                        generatedNotes = GeneratedShiftNotes.withOffDutySpan(gNotes, span),
                        lastAutoSaveMillis = System.currentTimeMillis()
                    )
                    userNoteKeptOnPre = true
                    dao.updateShift(preTrimmed)
                } else {
                    dao.deleteShift(offDuty)
                }

                val postSplitDate = Instant.ofEpochMilli(shiftEnd).atZone(zoneId).toLocalDate()
                val postStart = shiftEnd
                if (odEnd > postStart + 60000L) {
                    val span = "Off Duty (${formatTime24H(postStart, zoneId)} - ${formatTime24H(odEnd, zoneId)})"
                    val postSplit = ShortHaulShiftEntity(
                        driverProfileId = profileId,
                        dateEpochDay = postSplitDate.toEpochDay(),
                        baseOfOperations = offDuty.baseOfOperations.ifBlank { "Home Terminal" },
                        signInTimeMillis = postStart,
                        signOutTimeMillis = odEnd,
                        totalOnDutyMinutes = 0,
                        truckNumber = "",
                        trailerNumber = "",
                        trailersUsed = "",
                        carrierName = targetShift.carrierName,
                        usdotNumber = targetShift.usdotNumber,
                        startOdometer = 0,
                        endOdometer = 0,
                        is150AirMileConfirmed = true,
                        status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                        notes = if (!userNoteKeptOnPre) uNotes else "",
                        generatedNotes = GeneratedShiftNotes.withOffDutySpan(gNotes, span),
                        lastAutoSaveMillis = System.currentTimeMillis()
                    )
                    dao.insertShift(postSplit)
                }
            } else if (odStart < shiftStart) {
                // Case B: Off-duty started before worked shift and ends during it -> trim end
                val span = "Off Duty (${formatTime24H(odStart, zoneId)} - ${formatTime24H(shiftStart, zoneId)})"
                val trimmed = offDuty.copy(
                    signOutTimeMillis = shiftStart,
                    notes = uNotes,
                    generatedNotes = GeneratedShiftNotes.withOffDutySpan(gNotes, span),
                    lastAutoSaveMillis = System.currentTimeMillis()
                )
                dao.updateShift(trimmed)
            } else {
                // Case C: Off-duty started during worked shift and ends after it -> trim start
                val span = "Off Duty (${formatTime24H(shiftEnd, zoneId)} - ${formatTime24H(odEnd, zoneId)})"
                val trimmed = offDuty.copy(
                    signInTimeMillis = shiftEnd,
                    notes = uNotes,
                    generatedNotes = GeneratedShiftNotes.withOffDutySpan(gNotes, span),
                    lastAutoSaveMillis = System.currentTimeMillis()
                )
                dao.updateShift(trimmed)
            }
        }
    }

    suspend fun insertManualShift(shift: ShortHaulShiftEntity): Long {
        val profileId = if (shift.driverProfileId > 0) shift.driverProfileId else activeProfileId
        val targetShift = normalizeShiftNotes(shift.copy(driverProfileId = profileId))
        val newShiftId = dao.insertShift(targetShift)
        consolidateAndCombineOffDutyShifts(profileId)
        return newShiftId
    }

    suspend fun addTrailerToShift(shiftId: Long, newTrailer: String) {
        val trimmed = newTrailer.trim()
        if (trimmed.isBlank()) return
        val shift = dao.getShiftById(shiftId) ?: return
        val currentTrailers = shift.getAllTrailersList().toMutableList()
        if (!currentTrailers.contains(trimmed)) {
            currentTrailers.add(trimmed)
            val firstTrailer = shift.trailerNumber.ifBlank { trimmed }
            val additional = currentTrailers.filter { it != firstTrailer }.joinToString(", ")
            dao.updateShift(shift.copy(trailerNumber = firstTrailer, trailersUsed = additional))
        }
    }

    suspend fun sanitizeLegacyZeroDutyRecords() {
        dao.sanitizeLegacyZeroDutyRecords()
        val settings = getDriverSettingsDirect()
        if (!settings.geofencingEnabled) {
            val unconfirmedShifts = dao.getAllShiftsList().filter { !it.is150AirMileConfirmed }
            for (shift in unconfirmedShifts) {
                dao.updateShift(shift.copy(is150AirMileConfirmed = true))
            }
        }

        // Split any legacy combined notes into separate user notes and generatedNotes
        val existingShifts = dao.getAllShiftsList()
        for (shift in existingShifts) {
            val normalized = normalizeShiftNotes(shift)
            if (normalized.notes != shift.notes || normalized.generatedNotes != shift.generatedNotes) {
                dao.updateShift(normalized)
            }
        }

        // Convert any existing legacy multi-day spanning off-duty shifts into clean per-day records
        val zoneId = settings.resolveTerminalZoneId()
        val allOffDutyShifts = dao.getAllShiftsList().filter {
            it.totalOnDutyMinutes == 0 && it.status == ShortHaulShiftEntity.STATUS_OFF_DUTY && it.signOutTimeMillis != null
        }
        for (offDuty in allOffDutyShifts) {
            val signOutVal = offDuty.signOutTimeMillis ?: continue
            val startLocalDate = Instant.ofEpochMilli(offDuty.signInTimeMillis).atZone(zoneId).toLocalDate()
            val endLocalDate = Instant.ofEpochMilli(signOutVal).atZone(zoneId).toLocalDate()

            if (startLocalDate != endLocalDate) {
                dao.deleteShift(offDuty)
                var currentDay = startLocalDate
                while (!currentDay.isAfter(endLocalDate)) {
                    val epochDay = currentDay.toEpochDay()
                    val dayStartMillis = currentDay.atStartOfDay(zoneId).toInstant().toEpochMilli()
                    val dayEndMillis = currentDay.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1000L

                    val segStart = maxOf(offDuty.signInTimeMillis, dayStartMillis)
                    val segEnd = minOf(signOutVal, dayEndMillis)

                    if (segStart < segEnd) {
                        val perDayShift = offDuty.copy(
                            id = 0,
                            dateEpochDay = epochDay,
                            signInTimeMillis = segStart,
                            signOutTimeMillis = segEnd,
                            lastAutoSaveMillis = System.currentTimeMillis()
                        )
                        dao.insertShift(perDayShift)
                    }
                    currentDay = currentDay.plusDays(1)
                }
            }
        }

        // Sweep all worked shifts to reconcile any overlapping off-duty records
        val allShifts = dao.getAllShiftsList()
        val workedShifts = allShifts.filter { it.isWorkedShift() }
        for (worked in workedShifts) {
            reconcileOffDutyConflictsWithWorkedShift(worked)
        }
    }

    suspend fun confirmOffDutyDays(
        dates: List<LocalDate>,
        terminalLocation: String,
        carrierName: String = "",
        usdotNumber: String = "",
        profileId: Int = activeProfileId
    ): Int {
        val zoneId = getDriverSettingsDirect(profileId).resolveTerminalZoneId()
        var count = 0
        for (date in dates) {
            val epochDay = date.toEpochDay()
            val existingOnDay = dao.getShiftsBetweenEpochDays(epochDay, epochDay, profileId)
            val hasWorkedShift = existingOnDay.any { it.isWorkedShift() }
            if (!hasWorkedShift) {
                // Delete existing zero-duty off-duty placeholder records on this day
                val existingOffDuty = existingOnDay.filter { it.isOffDutyShift() }
                val preservedUserNote = existingOffDuty.map { it.userNotes }.firstOrNull { it.isNotBlank() }.orEmpty()
                existingOffDuty.forEach { dao.deleteShift(it) }

                val dayStart = date.atStartOfDay(zoneId).toInstant().toEpochMilli()
                val dayEnd = date.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1000L

                val offDutyShift = ShortHaulShiftEntity(
                    driverProfileId = profileId,
                    dateEpochDay = epochDay,
                    baseOfOperations = terminalLocation.ifBlank { "Home Terminal" },
                    signInTimeMillis = dayStart,
                    signOutTimeMillis = dayEnd,
                    totalOnDutyMinutes = 0,
                    truckNumber = "",
                    trailerNumber = "",
                    trailersUsed = "",
                    carrierName = carrierName,
                    usdotNumber = usdotNumber,
                    startOdometer = 0,
                    endOdometer = 0,
                    is150AirMileConfirmed = true,
                    status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
                    notes = preservedUserNote,
                    generatedNotes = "Off Duty (No hours worked)",
                    lastAutoSaveMillis = System.currentTimeMillis()
                )
                val newId = dao.insertShift(offDutyShift)
                reconcileOffDutyConflictsWithWorkedShift(offDutyShift.copy(id = newId))
                count++
            }
        }
        return count
    }

    // --- Backup & Restore ---

    suspend fun getShiftsBetweenEpochDays(
        startEpochDay: Long,
        endEpochDay: Long,
        profileId: Int = activeProfileId
    ): List<ShortHaulShiftEntity> {
        return dao.getShiftsBetweenEpochDays(startEpochDay, endEpochDay, profileId)
    }

    suspend fun getAllShiftsForBackup(profileId: Int = activeProfileId): List<ShortHaulShiftEntity> {
        return dao.getAllShiftsForProfile(profileId)
    }

    suspend fun getAllDvirsForBackup(profileId: Int = activeProfileId): List<DvirInspectionEntity> {
        return dao.getAllDvirsForProfile(profileId)
    }

    suspend fun restoreData(
        importedShifts: List<ShortHaulShiftEntity>,
        importedDvirs: List<DvirInspectionEntity>,
        importedSettings: DriverSettingsEntity?,
        merge: Boolean,
        restoreSettings: Boolean,
        targetProfileId: Int = activeProfileId,
        createAsNewProfile: Boolean = false,
        newProfileName: String? = null,
        importedFuelEntries: List<FuelEntryEntity> = emptyList(),
        importedPayRecords: List<PayWeekRecordEntity> = emptyList()
    ): Int {
        val destProfileId = if (createAsNewProfile) {
            val maxId = dao.getMaxProfileId() ?: 1
            val createdId = maxId + 1
            val profileTitle = newProfileName?.ifBlank { null }
                ?: importedSettings?.driverName?.ifBlank { null }
                ?: "Driver Profile $createdId"

            val baseSettings = dao.getDriverSettingsDirectById(1) ?: DriverSettingsEntity()
            val settingsToSave = (importedSettings ?: baseSettings).copy(
                id = createdId,
                driverName = profileTitle,
                isMultiProfileEnabled = true,
                isAutoBackupEnabled = true,
                activeProfileId = createdId
            )
            dao.insertOrUpdateDriverSettings(settingsToSave)
            activeProfileIdFlow.value = createdId
            createdId
        } else {
            targetProfileId
        }

        // Re-tag all incoming records to destination profile ID
        val taggedShifts = importedShifts.map { it.copy(id = 0, driverProfileId = destProfileId) }
        val taggedDvirs = importedDvirs.map { it.copy(id = 0, driverProfileId = destProfileId) }
        val taggedFuel = importedFuelEntries.map { it.copy(id = 0, driverProfileId = destProfileId) }
        val taggedPay = importedPayRecords.map { it.copy(driverProfileId = destProfileId) }

        val shiftsToInsert: List<ShortHaulShiftEntity>
        val dvirsToInsert: List<DvirInspectionEntity>
        val fuelToInsert: List<FuelEntryEntity>

        if (!merge) {
            // Replace mode for this profile
            dao.clearShiftsForProfile(destProfileId)
            dao.clearDvirsForProfile(destProfileId)
            fuelDao.clearFuelForProfile(destProfileId)
            payWeekDao.clearPayRecordsForProfile(destProfileId)
            shiftsToInsert = taggedShifts
            dvirsToInsert = taggedDvirs
            fuelToInsert = taggedFuel
        } else {
            // Merge mode: only add records that do not already exist
            val existingShifts = dao.getAllShiftsForProfile(destProfileId)
            val existingDvirs = dao.getAllDvirsForProfile(destProfileId)
            val existingFuel = fuelDao.getAllFuelEntries(destProfileId)

            val existingShiftKeys = existingShifts.map { "${it.dateEpochDay}_${it.signInTimeMillis}" }.toSet()
            shiftsToInsert = taggedShifts.filter {
                val key = "${it.dateEpochDay}_${it.signInTimeMillis}"
                !existingShiftKeys.contains(key)
            }

            val existingDvirKeys = existingDvirs.map { "${it.timestampMillis}_${it.inspectionType}" }.toSet()
            dvirsToInsert = taggedDvirs.filter {
                val key = "${it.timestampMillis}_${it.inspectionType}"
                !existingDvirKeys.contains(key)
            }

            val existingFuelKeys = existingFuel.map { "${it.dateEpochDay}_${it.odometer}_${it.quantity}" }.toSet()
            fuelToInsert = taggedFuel.filter {
                val key = "${it.dateEpochDay}_${it.odometer}_${it.quantity}"
                !existingFuelKeys.contains(key)
            }
        }

        if (shiftsToInsert.isNotEmpty()) {
            dao.insertShifts(shiftsToInsert)
        }
        if (dvirsToInsert.isNotEmpty()) {
            dao.insertDvirs(dvirsToInsert)
        }
        if (fuelToInsert.isNotEmpty()) {
            fuelDao.insertFuelEntries(fuelToInsert)
        }
        if (taggedPay.isNotEmpty()) {
            payWeekDao.insertPayWeekRecords(taggedPay)
        }

        if (restoreSettings && importedSettings != null && !createAsNewProfile) {
            dao.insertOrUpdateDriverSettings(importedSettings.copy(id = destProfileId))
        }

        return shiftsToInsert.size + dvirsToInsert.size
    }

    // --- Fuel Management ---

    suspend fun getAllFuelEntries(profileId: Int = activeProfileId): List<FuelEntryEntity> {
        return fuelDao.getAllFuelEntries(profileId)
    }

    private fun calculateFuelEconomy(entry: FuelEntryEntity, previousEntry: FuelEntryEntity?): Double? {
        return if (previousEntry != null && entry.odometer > previousEntry.odometer && entry.quantity > 0.0) {
            val deltaDistance = (entry.odometer - previousEntry.odometer).toDouble()
            if (entry.isMetric) {
                (entry.quantity / deltaDistance) * 100.0
            } else {
                deltaDistance / entry.quantity
            }
        } else {
            null
        }
    }

    suspend fun insertFuelEntry(entry: FuelEntryEntity, profileId: Int = activeProfileId): Long {
        val previousEntry = fuelDao.getPreviousFuelEntryForTruck(entry.odometer, entry.truckNumber, profileId)
            ?: fuelDao.getPreviousFuelEntry(entry.odometer, profileId)
        val economy = calculateFuelEconomy(entry, previousEntry)
        val finalEntry = entry.copy(driverProfileId = profileId, calculatedEconomy = economy)
        val insertedId = fuelDao.insertFuelEntry(finalEntry)

        // Recalculate next chronological fuel entry's economy if backdated/inserted out of order
        val nextEntry = fuelDao.getNextFuelEntryForTruck(entry.odometer, entry.truckNumber, profileId)
        if (nextEntry != null) {
            val nextEconomy = calculateFuelEconomy(nextEntry, finalEntry.copy(id = insertedId))
            fuelDao.updateFuelEntry(nextEntry.copy(calculatedEconomy = nextEconomy))
        }
        return insertedId
    }

    suspend fun deleteFuelEntry(id: Long) {
        val toDelete = fuelDao.getFuelEntryById(id)
        fuelDao.deleteFuelEntryById(id)
        if (toDelete != null) {
            val nextEntry = fuelDao.getNextFuelEntryForTruck(toDelete.odometer, toDelete.truckNumber, toDelete.driverProfileId)
            if (nextEntry != null) {
                val newPrev = fuelDao.getPreviousFuelEntryForTruck(nextEntry.odometer, nextEntry.truckNumber, toDelete.driverProfileId)
                    ?: fuelDao.getPreviousFuelEntry(nextEntry.odometer, toDelete.driverProfileId)
                val updatedEconomy = calculateFuelEconomy(nextEntry, newPrev)
                fuelDao.updateFuelEntry(nextEntry.copy(calculatedEconomy = updatedEconomy))
            }
        }
    }

    // --- Pay Week Records ---

    fun getPayWeekRecordFlow(weekStartEpochDay: Long, profileId: Int = activeProfileId): Flow<PayWeekRecordEntity?> {
        return payWeekDao.getPayWeekRecordFlow(weekStartEpochDay, profileId)
    }

    suspend fun getPayWeekRecord(weekStartEpochDay: Long, profileId: Int = activeProfileId): PayWeekRecordEntity? {
        return payWeekDao.getPayWeekRecord(weekStartEpochDay, profileId)
    }

    suspend fun getAllPayWeekRecords(profileId: Int = activeProfileId): List<PayWeekRecordEntity> {
        return payWeekDao.getAllPayWeekRecordsDirect(profileId)
    }

    suspend fun upsertPayWeekRecord(record: PayWeekRecordEntity, profileId: Int = activeProfileId) {
        payWeekDao.upsertPayWeekRecord(record.copy(driverProfileId = profileId))
    }

    // --- Data Retention & Auto-Purge ---

    data class PurgeResult(
        val shiftsPurged: Int,
        val dvirsPurged: Int,
        val fuelPurged: Int,
        val payWeeksPurged: Int,
        val totalPurged: Int
    )

    suspend fun purgeRecordsOlderThan8Months(nowEpochDay: Long = LocalDate.now().toEpochDay()): PurgeResult {
        val thresholdEpochDay = nowEpochDay - MAX_AUDIT_LOOKBACK_DAYS
        val thresholdMillis = LocalDate.ofEpochDay(thresholdEpochDay).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val shiftsDeleted = dao.purgeShiftsOlderThan(thresholdEpochDay)
        val dvirsDeleted = dao.purgeDvirsOlderThan(thresholdMillis)
        val fuelDeleted = fuelDao.purgeFuelOlderThan(thresholdMillis)
        val payWeeksDeleted = payWeekDao.purgePayWeeksOlderThan(thresholdEpochDay)

        val total = shiftsDeleted + dvirsDeleted + fuelDeleted + payWeeksDeleted
        return PurgeResult(
            shiftsPurged = shiftsDeleted,
            dvirsPurged = dvirsDeleted,
            fuelPurged = fuelDeleted,
            payWeeksPurged = payWeeksDeleted,
            totalPurged = total
        )
    }

    companion object {
        /**
         * FMCSA 49 CFR § 395.8(k) requires retention of records of duty status for 6 months.
         * The official master audit export supports the current month + 6 preceding months (7 full months).
         * The auto-purge threshold retains 240 days (~8 months).
         * The reconciliation floor clamps at 8 months to guarantee at least 7+ months of continuous logs.
         */
        const val AUDIT_RETENTION_MONTHS = 8L
        const val MAX_AUDIT_LOOKBACK_DAYS = 240L
    }
}
