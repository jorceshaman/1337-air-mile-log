package com.danielsapps.airmile1337.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.model.DvirInspectionEntity
import com.danielsapps.airmile1337.data.model.FuelEntryEntity
import com.danielsapps.airmile1337.data.model.PayWeekRecordEntity
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ShortHaulShiftEntity::class,
        DvirInspectionEntity::class,
        DriverSettingsEntity::class,
        FuelEntryEntity::class,
        PayWeekRecordEntity::class
    ],
    version = 31,
    exportSchema = false
)
abstract class ShortHaulDatabase : RoomDatabase() {

    abstract fun shortHaulDao(): ShortHaulDao
    abstract fun fuelDao(): FuelDao
    abstract fun payWeekDao(): PayWeekDao

    companion object {
        @Volatile
        private var INSTANCE: ShortHaulDatabase? = null

        private val MIGRATION_20_21 = object : androidx.room.migration.Migration(20, 21) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN persistentNotificationIntervalMinutes INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_21_22 = object : androidx.room.migration.Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN enableLoadCounter INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN lastSaveTrailerDefault INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_22_23 = object : androidx.room.migration.Migration(22, 23) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN noaaLatitude REAL NOT NULL DEFAULT 42.3314")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN noaaLongitude REAL NOT NULL DEFAULT -83.0458")
            }
        }

        private val MIGRATION_23_24 = object : androidx.room.migration.Migration(23, 24) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE short_haul_shifts ADD COLUMN offDutyBreakMinutes INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE short_haul_shifts ADD COLUMN breakStartTimeMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE dvir_inspections ADD COLUMN repairStatus TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dvir_inspections ADD COLUMN repairCertifiedBy TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dvir_inspections ADD COLUMN repairNotes TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE dvir_inspections ADD COLUMN repairedAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN weeklyCycleRule TEXT NOT NULL DEFAULT 'US_70H_8D'")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN terminalTimeZoneId TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_24_25 = object : androidx.room.migration.Migration(24, 25) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN pinRequireOnAppLaunch INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN pinRequireOnInspectionExit INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN pinRequireOnPayrollTab INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_25_26 = object : androidx.room.migration.Migration(25, 26) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN showDvirTab INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_26_27 = object : androidx.room.migration.Migration(26, 27) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN timeFormatPref TEXT NOT NULL DEFAULT 'SYSTEM'")
            }
        }

        private val MIGRATION_27_28 = object : androidx.room.migration.Migration(27, 28) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN geofencePingIntervalLayer1Minutes INTEGER NOT NULL DEFAULT 55")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN geofencePingIntervalLayer2Minutes INTEGER NOT NULL DEFAULT 20")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN geofencePingIntervalLayer3Minutes INTEGER NOT NULL DEFAULT 4")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN geofencePingIntervalLayer4Minutes INTEGER NOT NULL DEFAULT 45")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN geofenceNotifyLayer3Buffer INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN geofenceNotifyLayer4Exceeded INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_28_29 = object : androidx.room.migration.Migration(28, 29) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_short_haul_shifts_driverProfileId_status_signInTimeMillis` ON `short_haul_shifts` (`driverProfileId`, `status`, `signInTimeMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_short_haul_shifts_driverProfileId_dateEpochDay_signInTimeMillis` ON `short_haul_shifts` (`driverProfileId`, `dateEpochDay`, `signInTimeMillis`)")
            }
        }

        private val MIGRATION_29_30 = object : androidx.room.migration.Migration(29, 30) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_dvir_inspections_driverProfileId_timestampMillis` ON `dvir_inspections` (`driverProfileId`, `timestampMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_fuel_entries_driverProfileId_odometer_timestampMillis` ON `fuel_entries` (`driverProfileId`, `odometer`, `timestampMillis`)")
            }
        }

        private val MIGRATION_30_31 = object : androidx.room.migration.Migration(30, 31) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE short_haul_shifts ADD COLUMN generatedNotes TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE short_haul_shifts ADD COLUMN lastAutoSaveMillis INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : androidx.room.migration.Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE driver_settings SET driverName = '', carrierName = '', usdotNumber = '', defaultBaseOfOperations = '', defaultTruckNumber = '', defaultTrailerNumber = '' WHERE driverName IN ('Marcus Vance', 'John Doe')")
                db.execSQL("DELETE FROM short_haul_shifts WHERE truckNumber = 'Unit 408' AND trailerNumber = 'Van 5320'")
                db.execSQL("DELETE FROM dvir_inspections WHERE driverSignature = 'Marcus Vance'")
            }
        }

        private val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE short_haul_shifts ADD COLUMN trailersUsed TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE short_haul_shifts ADD COLUMN carrierName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE short_haul_shifts ADD COLUMN usdotNumber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN savedTrailers TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN carrierProfilesJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN activeCarrierIndex INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN selectedPresetName TEXT NOT NULL DEFAULT 'Detroit (default)'")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN persistentNotificationEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN paydayStartDayOfWeek INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN paydayEndDayOfWeek INTEGER NOT NULL DEFAULT 7")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN hourlyPayRate REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN weeklyOvertimeEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN weeklyOvertimeThresholdHours REAL NOT NULL DEFAULT 40.0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN overtimeMultiplier REAL NOT NULL DEFAULT 1.5")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN dailyOvertimeEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN dailyOvertimeThresholdHours REAL NOT NULL DEFAULT 8.0")
                // Update terminal coordinates to Detroit default if previously Chicago
                db.execSQL("UPDATE driver_settings SET terminalLatitude = 42.3314, terminalLongitude = -83.0458 WHERE terminalLatitude = 41.8781 AND terminalLongitude = -87.6298")
            }
        }

        private val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN countryMode TEXT NOT NULL DEFAULT 'USA'")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN hasPromptedCountrySelection INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_7_8 = object : androidx.room.migration.Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN appLanguage TEXT NOT NULL DEFAULT 'en'")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN hasPromptedLanguageSelection INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_8_9 = object : androidx.room.migration.Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN showPayTab INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_9_10 = object : androidx.room.migration.Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN autoDayThemeTarget TEXT NOT NULL DEFAULT 'LIGHT'")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN autoNightThemeTarget TEXT NOT NULL DEFAULT 'OLED_DARK'")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN customThemeSyncDayNight INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN customDayColorsJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN customNightColorsJson TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_10_11 = object : androidx.room.migration.Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `fuel_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `timestampMillis` INTEGER NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `odometer` INTEGER NOT NULL,
                        `quantity` REAL NOT NULL,
                        `pricePerUnit` REAL NOT NULL,
                        `totalCost` REAL NOT NULL,
                        `stationName` TEXT NOT NULL,
                        `cityState` TEXT NOT NULL,
                        `calculatedEconomy` REAL,
                        `isMetric` INTEGER NOT NULL,
                        `truckNumber` TEXT NOT NULL,
                        `notes` TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `pay_week_records` (
                        `weekStartEpochDay` INTEGER PRIMARY KEY NOT NULL,
                        `daysWorkedMask` INTEGER NOT NULL,
                        `dailyLoadCountsJson` TEXT NOT NULL,
                        `miscEarningsJson` TEXT NOT NULL
                    )
                """.trimIndent())
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN showFuelTab INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN quickFuelFillOnDashboard INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN payCalculationMode TEXT NOT NULL DEFAULT 'HOURLY'")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN dailyPayRate REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN perLoadPayRate REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN fuelTargetMpg REAL NOT NULL DEFAULT 7.0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN fuelWarningMpg REAL NOT NULL DEFAULT 5.5")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN fuelTargetL100km REAL NOT NULL DEFAULT 35.0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN fuelWarningL100km REAL NOT NULL DEFAULT 42.0")
            }
        }

        private val MIGRATION_11_12 = object : androidx.room.migration.Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add indices for fast O(log N) queries on tens of thousands of records
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_short_haul_shifts_dateEpochDay` ON `short_haul_shifts` (`dateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_short_haul_shifts_signInTimeMillis` ON `short_haul_shifts` (`signInTimeMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_short_haul_shifts_status` ON `short_haul_shifts` (`status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_dvir_inspections_timestampMillis` ON `dvir_inspections` (`timestampMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_dvir_inspections_shiftId` ON `dvir_inspections` (`shiftId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_fuel_entries_timestampMillis` ON `fuel_entries` (`timestampMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_fuel_entries_dateEpochDay` ON `fuel_entries` (`dateEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_fuel_entries_odometer` ON `fuel_entries` (`odometer`)")

                // Add backup storage location, scheduling, and auto-purge columns to driver_settings
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN backupFolderUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN backupFolderDisplayName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN scheduledBackupEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN scheduledBackupFrequency TEXT NOT NULL DEFAULT 'WEEKLY'")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN scheduledBackupIncludeBak INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN scheduledBackupIncludePdf INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN lastScheduledBackupMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN autoPurge8MonthsEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN lastAutoPurgeMillis INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_12_13 = object : androidx.room.migration.Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN notificationReminderDismissed INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_13_14 = object : androidx.room.migration.Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE dvir_inspections ADD COLUMN vehicleType TEXT NOT NULL DEFAULT 'TRUCK'")
            }
        }

        private val MIGRATION_14_15 = object : androidx.room.migration.Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN netPayEstimationEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN federalTaxRatePercent REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN stateProvinceTaxRatePercent REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN cityTaxRatePercent REAL NOT NULL DEFAULT 0.0")
            }
        }

        private val MIGRATION_15_16 = object : androidx.room.migration.Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN manualHosOverrideEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE pay_week_records ADD COLUMN manualDailyHoursJson TEXT NOT NULL DEFAULT '[0.0,0.0,0.0,0.0,0.0,0.0,0.0]'")
            }
        }

        private val MIGRATION_16_17 = object : androidx.room.migration.Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN dvirWarningEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN geofencingEnabled INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_17_18 = object : androidx.room.migration.Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Short haul shifts: add driverProfileId & index
                db.execSQL("ALTER TABLE short_haul_shifts ADD COLUMN driverProfileId INTEGER NOT NULL DEFAULT 1")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_short_haul_shifts_driverProfileId ON short_haul_shifts (driverProfileId)")

                // 2. DVIR inspections: add driverProfileId & index
                db.execSQL("ALTER TABLE dvir_inspections ADD COLUMN driverProfileId INTEGER NOT NULL DEFAULT 1")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_dvir_inspections_driverProfileId ON dvir_inspections (driverProfileId)")

                // 3. Fuel entries: add driverProfileId & index
                db.execSQL("ALTER TABLE fuel_entries ADD COLUMN driverProfileId INTEGER NOT NULL DEFAULT 1")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_fuel_entries_driverProfileId ON fuel_entries (driverProfileId)")

                // 4. Driver settings: add multi-profile & PIN fields
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN pinCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN isAutoBackupEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN isMultiProfileEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN isSharedFleetEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN activeProfileId INTEGER NOT NULL DEFAULT 1")

                // 5. Pay week records: migrate to composite primary key (driverProfileId, weekStartEpochDay)
                try {
                    db.execSQL("""
                        CREATE TABLE IF NOT EXISTS `pay_week_records_new` (
                            `weekStartEpochDay` INTEGER NOT NULL,
                            `driverProfileId` INTEGER NOT NULL DEFAULT 1,
                            `daysWorkedMask` INTEGER NOT NULL,
                            `dailyLoadCountsJson` TEXT NOT NULL,
                            `miscEarningsJson` TEXT NOT NULL,
                            `manualDailyHoursJson` TEXT NOT NULL,
                            PRIMARY KEY(`driverProfileId`, `weekStartEpochDay`)
                        )
                    """.trimIndent())
                    db.execSQL("""
                        INSERT OR IGNORE INTO `pay_week_records_new` 
                        (`weekStartEpochDay`, `driverProfileId`, `daysWorkedMask`, `dailyLoadCountsJson`, `miscEarningsJson`, `manualDailyHoursJson`)
                        SELECT `weekStartEpochDay`, 1, `daysWorkedMask`, `dailyLoadCountsJson`, `miscEarningsJson`, `manualDailyHoursJson` 
                        FROM `pay_week_records`
                    """.trimIndent())
                    db.execSQL("DROP TABLE `pay_week_records`")
                    db.execSQL("ALTER TABLE `pay_week_records_new` RENAME TO `pay_week_records`")
                } catch (_: Exception) {
                    // Fallback in case table restructure encountered edge case
                }
            }
        }

        private val MIGRATION_18_19 = object : androidx.room.migration.Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN hasPromptedInitialSetup INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_19_20 = object : androidx.room.migration.Migration(19, 20) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE driver_settings ADD COLUMN hasSeenAppFeatures INTEGER NOT NULL DEFAULT 0")
            }
        }

        private const val DATABASE_NAME = "airmile1337_database"

        private fun migrateLegacyDatabaseFileIfNeeded(context: Context) {
            try {
                val newDbFile = context.getDatabasePath(DATABASE_NAME)
                if (newDbFile.exists()) return

                val dbDir = newDbFile.parentFile ?: return
                val legacyCandidates = dbDir.listFiles { file ->
                    file.isFile && !file.name.startsWith(DATABASE_NAME) && (file.name.endsWith("_database") || file.name.endsWith(".db"))
                }
                val legacyDbFile = legacyCandidates?.firstOrNull() ?: return
                val legacyBaseName = legacyDbFile.name
                legacyDbFile.copyTo(newDbFile, overwrite = true)
                val legacyWal = java.io.File(dbDir, "$legacyBaseName-wal")
                val newWal = java.io.File(dbDir, "$DATABASE_NAME-wal")
                if (legacyWal.exists()) legacyWal.copyTo(newWal, overwrite = true)
                val legacyShm = java.io.File(dbDir, "$legacyBaseName-shm")
                val newShm = java.io.File(dbDir, "$DATABASE_NAME-shm")
                if (legacyShm.exists()) legacyShm.copyTo(newShm, overwrite = true)
            } catch (_: Exception) {
                // Best-effort legacy migration
            }
        }

        fun getDatabase(context: Context): ShortHaulDatabase {
            return INSTANCE ?: synchronized(this) {
                migrateLegacyDatabaseFileIfNeeded(context.applicationContext)
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ShortHaulDatabase::class.java,
                    DATABASE_NAME
                )
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .addCallback(DatabaseCallback())
                    .addMigrations(
                        MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7,
                        MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12,
                        MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17,
                        MIGRATION_17_18, MIGRATION_18_19, MIGRATION_19_20, MIGRATION_20_21, MIGRATION_21_22,
                        MIGRATION_22_23, MIGRATION_23_24, MIGRATION_24_25, MIGRATION_25_26, MIGRATION_26_27,
                        MIGRATION_27_28, MIGRATION_28_29, MIGRATION_29_30, MIGRATION_30_31
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.shortHaulDao())
                    }
                }
            }
        }

        private suspend fun populateInitialData(dao: ShortHaulDao) {
            val defaultSettings = DriverSettingsEntity(
                id = 1,
                driverName = "",
                carrierName = "",
                usdotNumber = "",
                defaultBaseOfOperations = "",
                defaultTruckNumber = "",
                defaultTrailerNumber = "",
                savedTrailers = "",
                carrierProfilesJson = "",
                activeCarrierIndex = 0,
                themeMode = DriverSettingsEntity.THEME_OLED_DARK,
                terminalLatitude = 42.3314,
                terminalLongitude = -83.0458,
                selectedPresetName = "Detroit (default)",
                persistentNotificationEnabled = true,
                paydayStartDayOfWeek = 7,
                paydayEndDayOfWeek = 6,
                showPayTab = false,
                hourlyPayRate = 0.0,
                weeklyOvertimeEnabled = true,
                weeklyOvertimeThresholdHours = 40.0,
                overtimeMultiplier = 1.5,
                dailyOvertimeEnabled = false,
                dailyOvertimeThresholdHours = 8.0,
                countryMode = DriverSettingsEntity.COUNTRY_USA,
                hasPromptedCountrySelection = false,
                showFuelTab = false,
                pinCode = "",
                isAutoBackupEnabled = true,
                isMultiProfileEnabled = false,
                isSharedFleetEnabled = true,
                activeProfileId = 1
            )
            dao.insertOrUpdateDriverSettings(defaultSettings)
        }
    }
}
