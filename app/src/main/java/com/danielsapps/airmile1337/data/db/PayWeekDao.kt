package com.danielsapps.airmile1337.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.danielsapps.airmile1337.data.model.PayWeekRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PayWeekDao {

    @Query("SELECT * FROM pay_week_records WHERE weekStartEpochDay = :weekStartEpochDay AND driverProfileId = :driverProfileId LIMIT 1")
    fun getPayWeekRecordFlow(weekStartEpochDay: Long, driverProfileId: Int = 1): Flow<PayWeekRecordEntity?>

    @Query("SELECT * FROM pay_week_records WHERE weekStartEpochDay = :weekStartEpochDay AND driverProfileId = :driverProfileId LIMIT 1")
    suspend fun getPayWeekRecord(weekStartEpochDay: Long, driverProfileId: Int = 1): PayWeekRecordEntity?

    @Query("SELECT * FROM pay_week_records WHERE driverProfileId = :driverProfileId ORDER BY weekStartEpochDay ASC")
    suspend fun getAllPayWeekRecordsDirect(driverProfileId: Int = 1): List<PayWeekRecordEntity>

    @Query("SELECT * FROM pay_week_records ORDER BY weekStartEpochDay ASC")
    suspend fun getAllPayWeekRecordsGlobal(): List<PayWeekRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPayWeekRecord(record: PayWeekRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayWeekRecords(records: List<PayWeekRecordEntity>)

    @Query("DELETE FROM pay_week_records WHERE driverProfileId = :driverProfileId")
    suspend fun clearPayRecordsForProfile(driverProfileId: Int)

    @Query("DELETE FROM pay_week_records WHERE weekStartEpochDay < :thresholdEpochDay")
    suspend fun purgePayWeeksOlderThan(thresholdEpochDay: Long): Int
}
