package com.danielsapps.airmile1337.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.model.DvirInspectionEntity
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShortHaulDao {

    // --- Shifts (Sign In / Sign Out & Duty Records) ---

    @Query("SELECT * FROM short_haul_shifts WHERE status = 'ON_DUTY' AND driverProfileId = :driverProfileId ORDER BY signInTimeMillis DESC LIMIT 1")
    fun getActiveShift(driverProfileId: Int = 1): Flow<ShortHaulShiftEntity?>

    @Query("SELECT * FROM short_haul_shifts WHERE status = 'ON_DUTY' AND driverProfileId = :driverProfileId ORDER BY signInTimeMillis DESC LIMIT 1")
    suspend fun getActiveShiftDirect(driverProfileId: Int = 1): ShortHaulShiftEntity?

    @Query("SELECT * FROM short_haul_shifts WHERE status = 'ON_DUTY' ORDER BY signInTimeMillis DESC LIMIT 1")
    suspend fun getAnyActiveShiftDirect(): ShortHaulShiftEntity?

    @Query("UPDATE driver_settings SET activeProfileId = :profileId WHERE id = 1")
    suspend fun updateRootActiveProfileId(profileId: Int)

    @Query("SELECT * FROM short_haul_shifts WHERE driverProfileId = :driverProfileId ORDER BY signInTimeMillis DESC")
    fun getAllShifts(driverProfileId: Int = 1): Flow<List<ShortHaulShiftEntity>>

    @Query("SELECT * FROM short_haul_shifts WHERE dateEpochDay >= :startEpochDay AND dateEpochDay <= :endEpochDay AND driverProfileId = :driverProfileId ORDER BY signInTimeMillis ASC")
    suspend fun getShiftsBetweenEpochDays(startEpochDay: Long, endEpochDay: Long, driverProfileId: Int = 1): List<ShortHaulShiftEntity>

    @Query("SELECT * FROM short_haul_shifts WHERE driverProfileId = :driverProfileId ORDER BY signInTimeMillis DESC LIMIT 1")
    suspend fun getLastCompletedShift(driverProfileId: Int = 1): ShortHaulShiftEntity?

    @Query("SELECT * FROM short_haul_shifts WHERE driverProfileId = :driverProfileId AND totalOnDutyMinutes > 0 AND signOutTimeMillis IS NOT NULL ORDER BY signOutTimeMillis DESC LIMIT 1")
    suspend fun getLastCompletedWorkedShift(driverProfileId: Int = 1): ShortHaulShiftEntity?

    @Query("SELECT * FROM short_haul_shifts WHERE id = :id LIMIT 1")
    suspend fun getShiftById(id: Long): ShortHaulShiftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShift(shift: ShortHaulShiftEntity): Long

    @Update
    suspend fun updateShift(shift: ShortHaulShiftEntity)

    @Query("UPDATE short_haul_shifts SET totalOnDutyMinutes = :elapsedMinutes, lastAutoSaveMillis = :autoSaveMillis WHERE id = :shiftId AND status = 'ON_DUTY'")
    suspend fun autoSaveShiftTimer(shiftId: Long, elapsedMinutes: Int, autoSaveMillis: Long)

    @Delete
    suspend fun deleteShift(shift: ShortHaulShiftEntity)

    @Query("DELETE FROM short_haul_shifts WHERE id = :shiftId")
    suspend fun deleteShiftById(shiftId: Long)

    // --- DVIR Inspections ---

    @Query("SELECT * FROM dvir_inspections WHERE driverProfileId = :driverProfileId ORDER BY timestampMillis DESC")
    fun getAllDvirs(driverProfileId: Int = 1): Flow<List<DvirInspectionEntity>>

    @Query("SELECT * FROM dvir_inspections WHERE shiftId = :shiftId ORDER BY timestampMillis DESC")
    fun getDvirsForShift(shiftId: Long): Flow<List<DvirInspectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDvir(dvir: DvirInspectionEntity): Long

    @Update
    suspend fun updateDvir(dvir: DvirInspectionEntity)

    @Delete
    suspend fun deleteDvir(dvir: DvirInspectionEntity)

    @Query("DELETE FROM dvir_inspections WHERE id = :dvirId")
    suspend fun deleteDvirById(dvirId: Long)

    // --- Driver & Carrier Profile Settings ---

    @Query("SELECT * FROM driver_settings WHERE id = :id LIMIT 1")
    fun getDriverSettingsById(id: Int = 1): Flow<DriverSettingsEntity?>

    @Query("SELECT * FROM driver_settings WHERE id = :id LIMIT 1")
    suspend fun getDriverSettingsDirectById(id: Int = 1): DriverSettingsEntity?

    // Legacy compatibility helpers
    @Query("SELECT * FROM driver_settings WHERE id = 1 LIMIT 1")
    fun getDriverSettings(): Flow<DriverSettingsEntity?>

    @Query("SELECT * FROM driver_settings WHERE id = 1 LIMIT 1")
    suspend fun getDriverSettingsDirect(): DriverSettingsEntity?

    @Query("SELECT * FROM driver_settings ORDER BY id ASC")
    fun getAllDriverProfiles(): Flow<List<DriverSettingsEntity>>

    @Query("SELECT * FROM driver_settings ORDER BY id ASC")
    suspend fun getAllDriverProfilesDirect(): List<DriverSettingsEntity>

    @Query("SELECT MAX(id) FROM driver_settings")
    suspend fun getMaxProfileId(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateDriverSettings(settings: DriverSettingsEntity)

    @Query("DELETE FROM driver_settings WHERE id = :id")
    suspend fun deleteDriverProfileById(id: Int)

    // --- Shared Fleet Sync (Updates across all profiles) ---
    @Query("""
        UPDATE driver_settings 
        SET carrierName = :carrierName,
            usdotNumber = :usdotNumber,
            carrierProfilesJson = :carrierProfilesJson,
            activeCarrierIndex = :activeCarrierIndex,
            defaultBaseOfOperations = :baseOfOperations,
            terminalLatitude = :latitude,
            terminalLongitude = :longitude,
            terminalTimeZoneId = :terminalTimeZoneId,
            savedTrailers = :savedTrailers
    """)
    suspend fun syncSharedFleetToAllProfiles(
        carrierName: String,
        usdotNumber: String,
        carrierProfilesJson: String,
        activeCarrierIndex: Int,
        baseOfOperations: String,
        latitude: Double,
        longitude: Double,
        terminalTimeZoneId: String,
        savedTrailers: String
    )

    // --- Profile Merge Operations ---
    @Query("UPDATE short_haul_shifts SET driverProfileId = :destinationProfileId WHERE driverProfileId = :sourceProfileId")
    suspend fun reassignShifts(sourceProfileId: Int, destinationProfileId: Int)

    @Query("UPDATE dvir_inspections SET driverProfileId = :destinationProfileId WHERE driverProfileId = :sourceProfileId")
    suspend fun reassignDvirs(sourceProfileId: Int, destinationProfileId: Int)

    @Query("UPDATE fuel_entries SET driverProfileId = :destinationProfileId WHERE driverProfileId = :sourceProfileId")
    suspend fun reassignFuelEntries(sourceProfileId: Int, destinationProfileId: Int)

    @Query("UPDATE OR IGNORE pay_week_records SET driverProfileId = :destinationProfileId WHERE driverProfileId = :sourceProfileId")
    suspend fun reassignPayRecords(sourceProfileId: Int, destinationProfileId: Int)

    @Query("""
        UPDATE short_haul_shifts 
        SET status = 'OFF_DUTY',
            signOutTimeMillis = CASE WHEN signOutTimeMillis IS NULL THEN signInTimeMillis ELSE signOutTimeMillis END,
            generatedNotes = CASE WHEN generatedNotes IS NULL OR generatedNotes = '' THEN 'Off Duty' ELSE generatedNotes END 
        WHERE status != 'ON_DUTY' AND totalOnDutyMinutes = 0
    """)
    suspend fun sanitizeLegacyZeroDutyRecords()

    @Query("DELETE FROM pay_week_records WHERE driverProfileId = :sourceProfileId")
    suspend fun deleteRemainingPayRecordsForProfile(sourceProfileId: Int)

    // --- Backup & Restore Queries ---

    @Query("SELECT * FROM short_haul_shifts WHERE driverProfileId = :driverProfileId ORDER BY dateEpochDay ASC, signInTimeMillis ASC")
    suspend fun getAllShiftsForProfile(driverProfileId: Int): List<ShortHaulShiftEntity>

    @Query("SELECT * FROM dvir_inspections WHERE driverProfileId = :driverProfileId ORDER BY timestampMillis ASC")
    suspend fun getAllDvirsForProfile(driverProfileId: Int): List<DvirInspectionEntity>

    @Query("SELECT * FROM short_haul_shifts ORDER BY dateEpochDay ASC, signInTimeMillis ASC")
    suspend fun getAllShiftsList(): List<ShortHaulShiftEntity>

    @Query("SELECT * FROM dvir_inspections ORDER BY timestampMillis ASC")
    suspend fun getAllDvirsList(): List<DvirInspectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShifts(shifts: List<ShortHaulShiftEntity>)

    @Update
    suspend fun updateShifts(shifts: List<ShortHaulShiftEntity>)

    @Query("DELETE FROM short_haul_shifts WHERE id IN (:ids)")
    suspend fun deleteShiftsByIds(ids: List<Long>)

    @androidx.room.Transaction
    suspend fun applyShiftReconciliationBatch(
        deleteIds: List<Long>,
        updates: List<ShortHaulShiftEntity>,
        inserts: List<ShortHaulShiftEntity>
    ) {
        if (deleteIds.isNotEmpty()) {
            deleteIds.chunked(500).forEach { deleteShiftsByIds(it) }
        }
        if (updates.isNotEmpty()) {
            updateShifts(updates)
        }
        if (inserts.isNotEmpty()) {
            insertShifts(inserts)
        }
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDvirs(dvirs: List<DvirInspectionEntity>)

    @Query("DELETE FROM short_haul_shifts WHERE driverProfileId = :driverProfileId")
    suspend fun clearShiftsForProfile(driverProfileId: Int)

    @Query("DELETE FROM dvir_inspections WHERE driverProfileId = :driverProfileId")
    suspend fun clearDvirsForProfile(driverProfileId: Int)

    @Query("DELETE FROM short_haul_shifts")
    suspend fun clearAllShifts()

    @Query("DELETE FROM dvir_inspections")
    suspend fun clearAllDvirs()

    @Query("DELETE FROM short_haul_shifts WHERE dateEpochDay < :thresholdEpochDay")
    suspend fun purgeShiftsOlderThan(thresholdEpochDay: Long): Int

    @Query("DELETE FROM dvir_inspections WHERE timestampMillis < :thresholdMillis")
    suspend fun purgeDvirsOlderThan(thresholdMillis: Long): Int
}
