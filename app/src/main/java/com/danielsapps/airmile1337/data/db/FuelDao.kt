package com.danielsapps.airmile1337.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.danielsapps.airmile1337.data.model.FuelEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FuelDao {

    @Query("SELECT * FROM fuel_entries WHERE driverProfileId = :driverProfileId ORDER BY odometer DESC, timestampMillis DESC")
    fun getAllFuelEntriesFlow(driverProfileId: Int = 1): Flow<List<FuelEntryEntity>>

    @Query("SELECT * FROM fuel_entries WHERE driverProfileId = :driverProfileId ORDER BY odometer DESC, timestampMillis DESC")
    suspend fun getAllFuelEntries(driverProfileId: Int = 1): List<FuelEntryEntity>

    @Query("SELECT * FROM fuel_entries ORDER BY odometer DESC, timestampMillis DESC")
    suspend fun getAllFuelEntriesGlobal(): List<FuelEntryEntity>

    @Query("SELECT * FROM fuel_entries WHERE id = :id LIMIT 1")
    suspend fun getFuelEntryById(id: Long): FuelEntryEntity?

    @Query("SELECT * FROM fuel_entries WHERE odometer < :currentOdometer AND driverProfileId = :driverProfileId ORDER BY odometer DESC LIMIT 1")
    suspend fun getPreviousFuelEntry(currentOdometer: Long, driverProfileId: Int = 1): FuelEntryEntity?

    @Query("""
        SELECT * FROM fuel_entries 
        WHERE odometer < :currentOdometer 
          AND driverProfileId = :driverProfileId 
          AND (:truckNumber = '' OR truckNumber = '' OR LOWER(TRIM(truckNumber)) = LOWER(TRIM(:truckNumber)))
        ORDER BY odometer DESC LIMIT 1
    """)
    suspend fun getPreviousFuelEntryForTruck(currentOdometer: Long, truckNumber: String, driverProfileId: Int = 1): FuelEntryEntity?

    @Query("""
        SELECT * FROM fuel_entries 
        WHERE odometer > :currentOdometer 
          AND driverProfileId = :driverProfileId 
          AND (:truckNumber = '' OR truckNumber = '' OR LOWER(TRIM(truckNumber)) = LOWER(TRIM(:truckNumber)))
        ORDER BY odometer ASC LIMIT 1
    """)
    suspend fun getNextFuelEntryForTruck(currentOdometer: Long, truckNumber: String, driverProfileId: Int = 1): FuelEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFuelEntry(entry: FuelEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFuelEntries(entries: List<FuelEntryEntity>)

    @Update
    suspend fun updateFuelEntry(entry: FuelEntryEntity)

    @Delete
    suspend fun deleteFuelEntry(entry: FuelEntryEntity)

    @Query("DELETE FROM fuel_entries WHERE id = :id")
    suspend fun deleteFuelEntryById(id: Long)

    @Query("DELETE FROM fuel_entries WHERE driverProfileId = :driverProfileId")
    suspend fun clearFuelForProfile(driverProfileId: Int)

    @Query("DELETE FROM fuel_entries WHERE timestampMillis < :thresholdMillis")
    suspend fun purgeFuelOlderThan(thresholdMillis: Long): Int
}
