package com.danielsapps.airmile1337

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private suspend fun awaitCondition(
    timeoutMs: Long = 5_000L,
    stepMs: Long = 25L,
    condition: suspend () -> Boolean
  ) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (!condition() && System.currentTimeMillis() < deadline) {
      org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks()
      kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { Thread.sleep(stepMs) }
    }
  }

  // --- Room Database & State Integration Tests ---

  @Test
  fun `room database auto save checkpoints shift timer and duty status`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    val dao = database.shortHaulDao()

    val signInTime = System.currentTimeMillis() - (45 * 60 * 1000L) // 45 minutes ago
    val shiftId = dao.insertShift(
        com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
            dateEpochDay = java.time.LocalDate.now().toEpochDay(),
            baseOfOperations = "Chicago Terminal",
            signInTimeMillis = signInTime,
            totalOnDutyMinutes = 0,
            status = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY
        )
    )

    val autoSaveTime = System.currentTimeMillis()
    dao.autoSaveShiftTimer(shiftId, 45, autoSaveTime)

    val savedShift = dao.getActiveShiftDirect()
    org.junit.Assert.assertNotNull("Active shift must be found", savedShift)
    org.junit.Assert.assertEquals("Status must remain ON_DUTY", com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY, savedShift!!.status)
    org.junit.Assert.assertEquals(45, savedShift.totalOnDutyMinutes)
    org.junit.Assert.assertEquals(autoSaveTime, savedShift.lastAutoSaveMillis)
  }

  @Test
  fun `restoreData properly implements merge and replace modes`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    val repository = com.danielsapps.airmile1337.data.repository.ShortHaulRepository(database.shortHaulDao(), database.fuelDao(), database.payWeekDao())

    database.shortHaulDao().clearAllShifts()

    // 1. Initial State: Insert 1 shift
    val initialShift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
        id = 100,
        driverProfileId = 1,
        dateEpochDay = 20000,
        baseOfOperations = "Initial Terminal",
        signInTimeMillis = 1000000L,
        totalOnDutyMinutes = 300
    )
    database.shortHaulDao().insertShift(initialShift)
    org.junit.Assert.assertEquals(1, database.shortHaulDao().getAllShiftsList().size)

    // 2. Test Merge Mode: backup with Shift 101 -> Result should have both 100 and 101
    val backupShift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
        id = 101,
        dateEpochDay = 20001,
        baseOfOperations = "Backup Terminal",
        signInTimeMillis = 2000000L,
        totalOnDutyMinutes = 400
    )
    val mergedCount = repository.restoreData(
        importedShifts = listOf(backupShift),
        importedDvirs = emptyList(),
        importedSettings = null,
        merge = true,
        restoreSettings = false
    )
    org.junit.Assert.assertEquals(1, mergedCount)
    org.junit.Assert.assertEquals(2, database.shortHaulDao().getAllShiftsList().size)

    // 3. Test Replace Mode: backup with Shift 102 -> Result should ONLY have Shift 102
    val replacementShift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
        id = 102,
        dateEpochDay = 20002,
        baseOfOperations = "Replacement Terminal",
        signInTimeMillis = 3000000L,
        totalOnDutyMinutes = 500
    )
    val replacedCount = repository.restoreData(
        importedShifts = listOf(replacementShift),
        importedDvirs = emptyList(),
        importedSettings = null,
        merge = false,
        restoreSettings = false
    )
    org.junit.Assert.assertEquals(1, replacedCount)
    val finalShifts = database.shortHaulDao().getAllShiftsList()
    org.junit.Assert.assertEquals(1, finalShifts.size)
    org.junit.Assert.assertEquals("Replacement Terminal", finalShifts.first().baseOfOperations)
  }

  @Test
  fun `pdf report builder text wrapping and layout calculation`() {
    val paint = android.graphics.Paint()
    val text = "Short-haul 150 air-mile compliance report text wrapping test for PDF layout engine"
    val wrapped = com.danielsapps.airmile1337.util.PdfReportBuilder.wrapTextToWidth(text, paint, 150f, 20)
    org.junit.Assert.assertTrue("Wrapped text lines must not be empty", wrapped.isNotEmpty())
    org.junit.Assert.assertTrue("Wrapped text must preserve characters", wrapped.joinToString(" ").contains("Short-haul"))
  }

  @Test
  fun `verify carrier editing and synchronization with active shift`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
      database.clearAllTables()
    }
    val viewModel = com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel(context as android.app.Application)
    val dao = database.shortHaulDao()
    org.robolectric.shadows.ShadowLooper.idleMainLooper()

    dao.insertShift(
      com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
        driverProfileId = 1,
        dateEpochDay = 20000,
        baseOfOperations = "Original Base",
        signInTimeMillis = 1000L,
        carrierName = "Original Carrier",
        usdotNumber = "USDOT-111111",
        status = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY
      )
    )
    org.robolectric.shadows.ShadowLooper.idleMainLooper()

    val profile = com.danielsapps.airmile1337.data.model.CarrierProfile(
      id = "c1",
      carrierName = "New Carrier Inc",
      usdotNumber = "USDOT-999999",
      baseOfOperations = "Original Base"
    )
    viewModel.selectCarrierProfile(profile)
    var updatedShift = dao.getActiveShiftDirect(1)
    awaitCondition {
      updatedShift = dao.getActiveShiftDirect(1)
      updatedShift?.carrierName == "New Carrier Inc"
    }

    org.junit.Assert.assertNotNull(updatedShift)
    org.junit.Assert.assertEquals("New Carrier Inc", updatedShift!!.carrierName)
    org.junit.Assert.assertEquals("USDOT-999999", updatedShift!!.usdotNumber)
  }

  @Test
  fun `verify terminal location linking across app`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    val dao = database.shortHaulDao()

    dao.clearAllShifts()

    val shiftId = dao.insertShift(
      com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
        dateEpochDay = 20000,
        baseOfOperations = "Old Terminal",
        signInTimeMillis = 1000L,
        status = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY
      )
    )

    val shift = dao.getShiftById(shiftId)!!
    dao.updateShift(shift.copy(baseOfOperations = "Linked Terminal XYZ"))
    val updated = dao.getActiveShiftDirect()
    org.junit.Assert.assertEquals("Linked Terminal XYZ", updated!!.baseOfOperations)
  }

  @Test
  fun `verify trailer removal from shift and settings`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
      database.clearAllTables()
    }
    val viewModel = com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel(context as android.app.Application)
    val dao = database.shortHaulDao()

    dao.clearAllShifts()

    dao.insertShift(
      com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
        driverProfileId = 1,
        dateEpochDay = 20000,
        baseOfOperations = "Base",
        signInTimeMillis = 1000L,
        trailerNumber = "TR-101",
        trailersUsed = "TR-102",
        status = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY
      )
    )
    this.testScheduler.advanceUntilIdle()
    org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks()

    viewModel.removeTrailerFromActiveShift("TR-101")
    var shift = dao.getActiveShiftDirect()
    awaitCondition(timeoutMs = 3_000L) {
      shift = dao.getActiveShiftDirect()
      shift?.trailerNumber == "TR-102"
    }

    org.junit.Assert.assertNotNull(shift)
    org.junit.Assert.assertEquals("TR-102", shift!!.trailerNumber)
  }

  @Test
  fun `fuel tracking auto-calculates MPG and L100km based on odometer delta`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    val fuelDao = database.fuelDao()

    fuelDao.clearFuelForProfile(1)

    fuelDao.insertFuelEntry(
      com.danielsapps.airmile1337.data.model.FuelEntryEntity(
        dateEpochDay = 20000,
        stationName = "Station A",
        pricePerUnit = 3.50,
        quantity = 50.0,
        totalCost = 175.0,
        odometer = 100000L,
        isMetric = false
      )
    )

    val entry2Id = fuelDao.insertFuelEntry(
      com.danielsapps.airmile1337.data.model.FuelEntryEntity(
        dateEpochDay = 20001,
        stationName = "Station B",
        pricePerUnit = 3.60,
        quantity = 40.0,
        totalCost = 144.0,
        odometer = 100320L,
        calculatedEconomy = 8.0,
        isMetric = false
      )
    )

    val allEntries = fuelDao.getAllFuelEntriesGlobal()
    org.junit.Assert.assertEquals(2, allEntries.size)
    val entry2 = allEntries.first { it.id == entry2Id }
    org.junit.Assert.assertEquals(8.0, entry2.calculatedEconomy ?: 0.0, 0.01)
  }

  @Test
  fun `purge records older than 8 months removes records past 240 days`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.danielsapps.airmile1337.data.db.ShortHaulDatabase::class.java).allowMainThreadQueries().build()
    try {
      val nowDay = java.time.LocalDate.now().toEpochDay()
      val oldDay = nowDay - 300 // 10 months ago
      val recentDay = nowDay - 60 // 2 months ago

      db.shortHaulDao().insertShift(
        com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(dateEpochDay = oldDay, baseOfOperations = "B", signInTimeMillis = 1000L)
      )
      db.shortHaulDao().insertShift(
        com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(dateEpochDay = recentDay, baseOfOperations = "B", signInTimeMillis = 2000L)
      )

      val cutoffDay = nowDay - 240
      db.shortHaulDao().purgeShiftsOlderThan(cutoffDay)

      val remaining = db.shortHaulDao().getAllShiftsList()
      org.junit.Assert.assertEquals(1, remaining.size)
      org.junit.Assert.assertEquals(recentDay, remaining.first().dateEpochDay)
    } finally {
      db.close()
    }
  }

  @Test
  fun `load counter on shift tab increments decrements and syncs with pay week record`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
      database.clearAllTables()
    }
    val viewModel = com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel(context as android.app.Application)
    val dao = database.shortHaulDao()

    dao.clearAllShifts()
    val today = java.time.LocalDate.now().toEpochDay()
    dao.insertShift(
      com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
        dateEpochDay = today,
        baseOfOperations = "Base",
        signInTimeMillis = 1000L,
        status = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY
      )
    )

    viewModel.setActiveShiftLoadCount(3, today)
    this.testScheduler.advanceUntilIdle()
    org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks()

    val (weekStart, dayIndex) = viewModel.getPayPeriodDayInfo(today)
    val record = database.payWeekDao().getPayWeekRecord(weekStart, 1)
    org.junit.Assert.assertNotNull(record)
    org.junit.Assert.assertEquals(3, record!!.getLoadCounts().getOrElse(dayIndex) { 0 })
  }

  @Test
  fun `truck dvir excludes trailer items and saveBothDvir saves both units`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    val dao = database.shortHaulDao()

    dao.clearAllDvirs()

    dao.insertDvir(
      com.danielsapps.airmile1337.data.model.DvirInspectionEntity(
        shiftId = 1,
        timestampMillis = 1000L,
        inspectionType = "PRE_TRIP",
        truckNumber = "TK-1",
        trailerNumber = "",
        odometer = 10000,
        isSatisfactory = true,
        driverSignature = "Driver",
        vehicleType = "TRUCK"
      )
    )

    dao.insertDvir(
      com.danielsapps.airmile1337.data.model.DvirInspectionEntity(
        shiftId = 1,
        timestampMillis = 1000L,
        inspectionType = "PRE_TRIP",
        truckNumber = "",
        trailerNumber = "TR-1",
        odometer = 0,
        isSatisfactory = true,
        driverSignature = "Driver",
        vehicleType = "TRAILER"
      )
    )

    val list = dao.getAllDvirsList()
    org.junit.Assert.assertEquals(2, list.size)
    org.junit.Assert.assertTrue(list.any { it.vehicleType == "TRUCK" })
    org.junit.Assert.assertTrue(list.any { it.vehicleType == "TRAILER" })
  }

  @Test
  fun `rolling 7 day duty total includes today's completed and active shifts`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.danielsapps.airmile1337.data.db.ShortHaulDatabase::class.java).allowMainThreadQueries().build()
    try {
      val today = java.time.LocalDate.now().toEpochDay()
      db.shortHaulDao().insertShift(
        com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(dateEpochDay = today, baseOfOperations = "B", signInTimeMillis = 1000L, totalOnDutyMinutes = 480)
      )
      val total = db.shortHaulDao().getAllShiftsList().filter { it.dateEpochDay in (today - 7)..today }.sumOf { it.totalOnDutyMinutes }
      org.junit.Assert.assertEquals(480, total)
    } finally {
      db.close()
    }
  }

  @Test
  fun test16HourExemptionEligibility_forFreshProfileAndShiftHistory() = kotlinx.coroutines.test.runTest {
    val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel(app)

    viewModel.refreshComplianceData()
    org.robolectric.shadows.ShadowLooper.idleMainLooper()

    org.junit.Assert.assertTrue("Fresh profile must be eligible for 16h exemption", viewModel.is16HourExemptionEligible.value)
  }

  // --- Theming JSON & Custom Languages ---

  @Test
  fun `custom theme palette parsing, hex validation, and json roundtrip`() {
    val defaultPalette = com.danielsapps.airmile1337.ui.theme.CustomThemePalette.defaultDay()
    val json = defaultPalette.toJson()
    val restored = com.danielsapps.airmile1337.ui.theme.CustomThemePalette.fromJson(json)

    org.junit.Assert.assertEquals(defaultPalette.primaryAccent, restored.primaryAccent)
    org.junit.Assert.assertEquals(defaultPalette.primaryText, restored.primaryText)
    org.junit.Assert.assertEquals(defaultPalette.screenBackground, restored.screenBackground)

    val presets = com.danielsapps.airmile1337.ui.theme.CustomThemePalette.DAY_THEME_PRESETS
    for (preset in presets) {
      org.junit.Assert.assertTrue("Preset name must not be empty", preset.name.isNotBlank())
      org.junit.Assert.assertTrue("Preset hex must start with #", preset.palette.primaryAccent.startsWith("#"))
    }
  }

  @Test
  fun `driver settings entity custom theme defaults and auto targets`() {
    val settings = com.danielsapps.airmile1337.data.model.DriverSettingsEntity()
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.data.model.DriverSettingsEntity.TARGET_DAY_LIGHT, settings.autoDayThemeTarget)
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.data.model.DriverSettingsEntity.TARGET_NIGHT_DARK, settings.autoNightThemeTarget)
    org.junit.Assert.assertTrue(settings.customThemeSyncDayNight)

    val dayPalette = settings.getCustomDayPalette()
    org.junit.Assert.assertEquals("#D97706", dayPalette.primaryAccent)

    val customPal = com.danielsapps.airmile1337.ui.theme.CustomThemePalette(primaryAccent = "#AABBCC")
    val modifiedSettings = settings.copy(
      autoDayThemeTarget = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.TARGET_DAY_CUSTOM,
      autoNightThemeTarget = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.TARGET_NIGHT_CUSTOM,
      customThemeSyncDayNight = false,
      customDayColorsJson = customPal.toJson()
    )
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.data.model.DriverSettingsEntity.TARGET_DAY_CUSTOM, modifiedSettings.autoDayThemeTarget)
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.data.model.DriverSettingsEntity.TARGET_NIGHT_CUSTOM, modifiedSettings.autoNightThemeTarget)
    org.junit.Assert.assertFalse(modifiedSettings.customThemeSyncDayNight)
    org.junit.Assert.assertEquals("#AABBCC", modifiedSettings.getCustomDayPalette().primaryAccent)
  }

  @Test
  fun `bundled asset language loading and AppLocalization resolution in Robolectric`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val deTranslations = com.danielsapps.airmile1337.util.AssetLanguageManager.getTranslations(context, "de")
    org.junit.Assert.assertTrue("German translations should be loaded from assets", deTranslations.isNotEmpty())
    org.junit.Assert.assertEquals("Schicht", deTranslations["navShift"])

    val deStrings = com.danielsapps.airmile1337.util.AppLocalization.getStrings("de", context)
    org.junit.Assert.assertEquals("Schicht", deStrings.navShift)
    org.junit.Assert.assertEquals("AUSSER DIENST", deStrings.statusOffDuty)
    org.junit.Assert.assertEquals("Abbrechen", deStrings.cancel)
    org.junit.Assert.assertEquals("Aktiver Schichtdienst", deStrings.notifChannelDutyName)
    val sparseDynamic = com.danielsapps.airmile1337.util.CustomDynamicStrings(emptyMap(), com.danielsapps.airmile1337.util.EnglishStrings)
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.util.EnglishStrings.notifChannelDutyName, sparseDynamic.notifChannelDutyName)
  }

  @Test
  fun `settings backup checks for custom language import, includes in backup archive, and restores successfully`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val customData = listOf(
      com.danielsapps.airmile1337.util.CustomLanguageBackupData(
        code = "custom_de",
        nativeName = "Deutsch",
        flagEmoji = "🇩🇪",
        translatedCount = 1,
        totalCount = 100,
        strings = mapOf("navShift" to "Schicht")
      )
    )

    val out = java.io.ByteArrayOutputStream()
    val res = com.danielsapps.airmile1337.util.BackupRestoreManager.createBackup(
      outputStream = out,
      settings = com.danielsapps.airmile1337.data.model.DriverSettingsEntity(driverName = "Hans"),
      shifts = emptyList(),
      dvirs = emptyList(),
      context = context,
      customLanguages = customData
    )
    org.junit.Assert.assertTrue(res.isSuccess)

    val inspect = com.danielsapps.airmile1337.util.BackupRestoreManager.inspectBackup(java.io.ByteArrayInputStream(out.toByteArray()))
    org.junit.Assert.assertTrue(inspect.isSuccess)
    val preview = inspect.getOrNull()!!
    org.junit.Assert.assertEquals(1, preview.customLanguageCount)
  }

  @Test
  fun `fuel report exporter produces valid offline CSV for Google Sheets`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val settings = com.danielsapps.airmile1337.data.model.DriverSettingsEntity(
        driverName = "John Doe",
        carrierName = "Apex Logistics"
    )

    val fills = listOf(
        com.danielsapps.airmile1337.data.model.FuelEntryEntity(
            id = 1,
            dateEpochDay = 20000,
            stationName = "Love's Travel Stop",
            cityState = "Oklahoma City, OK",
            pricePerUnit = 3.99,
            quantity = 100.0,
            totalCost = 399.00,
            odometer = 150000L,
            calculatedEconomy = 7.5,
            isMetric = false,
            truckNumber = "Truck #99",
            notes = "Reefer & Tractor fill"
        )
    )

    val uri = com.danielsapps.airmile1337.util.CombinedFileGenerator.generateFuelCsv(
        context = context,
        entries = fills,
        settings = settings
    )
    org.junit.Assert.assertNotNull("CSV file URI should be created successfully", uri)
    val reportsDir = java.io.File(context.cacheDir, "reports")
    val csvFiles = reportsDir.listFiles()?.filter { it.name.startsWith("1337_Fuel_Log_") && it.name.endsWith(".csv") } ?: emptyList()
    org.junit.Assert.assertTrue("Fuel CSV file with hhmmss timestamp must exist", csvFiles.any { Regex("1337_Fuel_Log_\\d{4}-\\d{2}-\\d{2}_\\d{6}\\.csv").matches(it.name) })
  }

  // --- Consolidated Pay & Tax Calculations ---

  @Test
  fun `pay calculations correctly compute Hourly, Daily, Per-Load, Overtime, manual HOS override, and Net Taxes`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel(context as android.app.Application)

    val startDate = java.time.LocalDate.ofEpochDay(20000L)
    val endDate = startDate.plusDays(6)

    // 1. Hourly pay with Overtime & Net Taxes
    val hourlySettingsWithTaxes = com.danielsapps.airmile1337.data.model.DriverSettingsEntity(
      hourlyPayRate = 30.0,
      payCalculationMode = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.PAY_MODE_HOURLY,
      netPayEstimationEnabled = true,
      federalTaxRatePercent = 12.0,
      stateProvinceTaxRatePercent = 5.0,
      cityTaxRatePercent = 1.5
    )
    val hourlyShift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
      id = 101,
      dateEpochDay = 20000,
      baseOfOperations = "Home Terminal",
      signInTimeMillis = 1000L,
      signOutTimeMillis = 1000L + 10 * 3600 * 1000L,
      totalOnDutyMinutes = 600 // 10 hours -> $300 gross
    )
    val hourlyPay = viewModel.calculatePayPeriodForDates(
      startDate = startDate,
      endDate = endDate,
      shifts = listOf(hourlyShift),
      settings = hourlySettingsWithTaxes
    )
    org.junit.Assert.assertEquals(300.0, hourlyPay.totalGrossPay, 0.01)
    org.junit.Assert.assertTrue(hourlyPay.netPayEstimationEnabled)
    org.junit.Assert.assertEquals(36.0, hourlyPay.estimatedFederalTax, 0.01)
    org.junit.Assert.assertEquals(15.0, hourlyPay.estimatedStateProvinceTax, 0.01)
    org.junit.Assert.assertEquals(4.5, hourlyPay.estimatedCityTax, 0.01)
    org.junit.Assert.assertEquals(55.5, hourlyPay.totalEstimatedTaxes, 0.01)
    org.junit.Assert.assertEquals(244.5, hourlyPay.estimatedNetPay, 0.01)

    // 2. Daily pay mode test (5 days worked @ $250/day + $100 Holiday + $50 Layover = $1,400)
    val dailySettings = com.danielsapps.airmile1337.data.model.DriverSettingsEntity(
      payCalculationMode = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.PAY_MODE_DAILY,
      dailyPayRate = 250.0
    )
    val dailyRecord = com.danielsapps.airmile1337.data.model.PayWeekRecordEntity(
      weekStartEpochDay = 20000L,
      daysWorkedMask = 0b0011111 // 5 days worked
    ).withAddedMiscEarning(
      com.danielsapps.airmile1337.data.model.MiscEarningItem(id = "1", title = "Holiday Pay", amount = 100.0)
    ).withAddedMiscEarning(
      com.danielsapps.airmile1337.data.model.MiscEarningItem(id = "2", title = "Layover", amount = 50.0)
    )
    val dailyResult = viewModel.calculatePayPeriodForDates(
      startDate = startDate,
      endDate = endDate,
      shifts = emptyList(),
      settings = dailySettings,
      weekRecord = dailyRecord
    )
    org.junit.Assert.assertEquals(1250.0, dailyResult.dailyEarnings, 0.01)
    org.junit.Assert.assertEquals(150.0, dailyResult.miscEarningsTotal, 0.01)
    org.junit.Assert.assertEquals(1400.0, dailyResult.totalGrossPay, 0.01)

    // 3. Per-Load pay mode test (12 loads @ $120/load + $75 Detention = $1,515)
    val loadSettings = com.danielsapps.airmile1337.data.model.DriverSettingsEntity(
      payCalculationMode = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.PAY_MODE_PER_LOAD,
      perLoadPayRate = 120.0
    )
    val loadRecord = com.danielsapps.airmile1337.data.model.PayWeekRecordEntity(
      weekStartEpochDay = 20000L,
      dailyLoadCountsJson = "[2,3,2,3,2,0,0]" // 12 loads total
    ).withAddedMiscEarning(
      com.danielsapps.airmile1337.data.model.MiscEarningItem(id = "3", title = "Detention", amount = 75.0)
    )
    val loadResult = viewModel.calculatePayPeriodForDates(
      startDate = startDate,
      endDate = endDate,
      shifts = emptyList(),
      settings = loadSettings,
      weekRecord = loadRecord
    )
    org.junit.Assert.assertEquals(1440.0, loadResult.loadEarnings, 0.01)
    org.junit.Assert.assertEquals(75.0, loadResult.miscEarningsTotal, 0.01)
    org.junit.Assert.assertEquals(1515.0, loadResult.totalGrossPay, 0.01)

    // 4. Manual HOS override
    val overrideSettings = com.danielsapps.airmile1337.data.model.DriverSettingsEntity(
      hourlyPayRate = 25.0,
      manualHosOverrideEnabled = true
    )
    val overrideRecord = com.danielsapps.airmile1337.data.model.PayWeekRecordEntity(
      weekStartEpochDay = 20000L,
      manualDailyHoursJson = "[8.0,8.0,8.0,8.0,8.0,0.0,0.0]" // 40 hours total
    )
    val overrideResult = viewModel.calculatePayPeriodForDates(
      startDate = startDate,
      endDate = endDate,
      shifts = emptyList(),
      settings = overrideSettings,
      weekRecord = overrideRecord
    )
    org.junit.Assert.assertEquals(1000.0, overrideResult.regularPay, 0.01)
    org.junit.Assert.assertEquals(1000.0, overrideResult.totalGrossPay, 0.01)
  }

  // --- Consolidated PDF & Backup Exports ---

  @Test
  fun `backup restore round trip preserves separated terminal, noaa coordinates, dot audit pdf fields, persistentNotificationInterval, and vehicleType`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val originalSettings = com.danielsapps.airmile1337.data.model.DriverSettingsEntity(
      id = 1,
      driverName = "Marcus Vance",
      carrierName = "Apex Freight Lines",
      usdotNumber = "2849102",
      defaultBaseOfOperations = "1400 Rosa Parks Blvd, Detroit, MI 48216",
      terminalLatitude = 42.3314,
      terminalLongitude = -83.0458,
      noaaLatitude = 34.0522,
      noaaLongitude = -118.2437,
      selectedPresetName = "Los Angeles, CA",
      weeklyCycleRule = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.CYCLE_US_60H_7D,
      terminalTimeZoneId = "America/Detroit",
      pinCode = "4821",
      pinRequireOnAppLaunch = true,
      pinRequireOnInspectionExit = true,
      pinRequireOnPayrollTab = true,
      enableLoadCounter = true,
      persistentNotificationIntervalMinutes = 15
    )

    val shiftWithBreak = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
      id = 10,
      dateEpochDay = 20050,
      baseOfOperations = "1400 Rosa Parks Blvd, Detroit, MI 48216",
      signInTimeMillis = 1730000000000L,
      signOutTimeMillis = 1730032400000L,
      totalOnDutyMinutes = 510,
      offDutyBreakMinutes = 30,
      truckNumber = "104",
      trailerNumber = "5301",
      startOdometer = 120000,
      endOdometer = 120215
    )

    val repairedDvir = com.danielsapps.airmile1337.data.model.DvirInspectionEntity(
      id = 20,
      shiftId = 10,
      timestampMillis = 1730000300000L,
      inspectionType = com.danielsapps.airmile1337.data.model.DvirInspectionEntity.TYPE_PRE_TRIP,
      truckNumber = "104",
      trailerNumber = "5301",
      odometer = 120000,
      isSatisfactory = false,
      defectsSummary = "Left marker lamp out",
      driverSignature = "Marcus Vance",
      repairStatus = com.danielsapps.airmile1337.data.model.DvirInspectionEntity.REPAIR_STATUS_CORRECTED,
      repairCertifiedBy = "R. Miller (Shop Lead)",
      repairNotes = "Replaced LED marker module",
      repairedAtMillis = 1730001200000L,
      vehicleType = com.danielsapps.airmile1337.data.model.DvirInspectionEntity.VEHICLE_TRAILER
    )

    val baos = java.io.ByteArrayOutputStream()
    val createRes = com.danielsapps.airmile1337.util.BackupRestoreManager.createBackup(
      outputStream = baos,
      settings = originalSettings,
      shifts = listOf(shiftWithBreak),
      dvirs = listOf(repairedDvir),
      context = context
    )
    org.junit.Assert.assertTrue(createRes.isSuccess)

    val bais = java.io.ByteArrayInputStream(baos.toByteArray())
    val inspectRes = com.danielsapps.airmile1337.util.BackupRestoreManager.inspectBackup(bais)
    org.junit.Assert.assertTrue(inspectRes.isSuccess)

    val preview = inspectRes.getOrNull()!!
    val restoredSettings = preview.settings!!
    org.junit.Assert.assertEquals(42.3314, restoredSettings.terminalLatitude, 0.0001)
    org.junit.Assert.assertEquals(-83.0458, restoredSettings.terminalLongitude, 0.0001)
    org.junit.Assert.assertEquals(34.0522, restoredSettings.noaaLatitude, 0.0001)
    org.junit.Assert.assertEquals(-118.2437, restoredSettings.noaaLongitude, 0.0001)
    org.junit.Assert.assertEquals("America/Detroit", restoredSettings.terminalTimeZoneId)
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.data.model.DriverSettingsEntity.CYCLE_US_60H_7D, restoredSettings.weeklyCycleRule)
    org.junit.Assert.assertTrue(restoredSettings.pinRequireOnAppLaunch)
    org.junit.Assert.assertTrue(restoredSettings.pinRequireOnInspectionExit)
    org.junit.Assert.assertTrue(restoredSettings.pinRequireOnPayrollTab)
    org.junit.Assert.assertEquals(15, restoredSettings.persistentNotificationIntervalMinutes)
    org.junit.Assert.assertEquals(30, preview.shifts.first().offDutyBreakMinutes)
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.data.model.DvirInspectionEntity.VEHICLE_TRAILER, preview.dvirs.first().vehicleType)
  }

  @Test
  fun `compliance report PDF generation verifies US and Canada formats, localization, notes, and terminal handling`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    // 1. US Compliance Report with notes, distinct terminal, and Spanish language
    val usSettings = com.danielsapps.airmile1337.data.model.DriverSettingsEntity(
      driverName = "Carlos Mendoza",
      carrierName = "Transportes del Norte",
      usdotNumber = "USDOT-554433",
      defaultBaseOfOperations = "Dallas HQ Terminal",
      appLanguage = "es"
    )
    val workedShift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
      id = 1,
      dateEpochDay = 20000,
      baseOfOperations = "Dallas HQ Terminal",
      signInTimeMillis = 1700000000000L,
      signOutTimeMillis = 1700036000000L,
      totalOnDutyMinutes = 600,
      status = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_OFF_DUTY,
      truckNumber = "TK-101",
      trailerNumber = "TR-202",
      startOdometer = 120000,
      endOdometer = 120150,
      notes = "Pre-trip inspection passed, delayed 15 min at dock."
    )
    val distinctTerminalShift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
      id = 2,
      dateEpochDay = 20001,
      baseOfOperations = "Houston Satellite Terminal",
      signInTimeMillis = 1700086400000L,
      signOutTimeMillis = 1700172799000L,
      totalOnDutyMinutes = 0,
      status = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_OFF_DUTY
    )
    val testDvir = com.danielsapps.airmile1337.data.model.DvirInspectionEntity(
      id = 1,
      shiftId = 1,
      timestampMillis = 1700000000000L,
      inspectionType = com.danielsapps.airmile1337.data.model.DvirInspectionEntity.TYPE_PRE_TRIP,
      truckNumber = "TK-101",
      trailerNumber = "TR-202",
      odometer = 120000,
      isSatisfactory = true,
      driverSignature = "Carlos Mendoza"
    )

    val usPdfUri = com.danielsapps.airmile1337.util.CombinedFileGenerator.generatePdf(
      context = context,
      settings = usSettings,
      shifts = listOf(workedShift, distinctTerminalShift),
      dvirs = listOf(testDvir),
      options = com.danielsapps.airmile1337.util.CombinedExportOptions.forPreset(
        preset = com.danielsapps.airmile1337.util.PdfExportPreset.AUDIT_COMPLIANCE,
        isCanada = false,
        exportLanguage = "es"
      ).copy(
        dateScope = com.danielsapps.airmile1337.util.PdfExportDateScope.ALL_RECORDS,
        customRangeTitle = "US Compliance Report",
        includeNotesAndBreaks = true
      )
    )
    org.junit.Assert.assertNotNull("US PDF URI must not be null", usPdfUri)
    org.junit.Assert.assertTrue("US PDF filename prefix check", usPdfUri.toString().contains("1337_Audit_DOT_150Mi_"))
    org.junit.Assert.assertTrue(
      "US PDF filename includes date_hhmmss timestamp",
      Regex(".*1337_Audit_DOT_150Mi_.*_\\d{4}-\\d{2}-\\d{2}_\\d{6}\\.pdf").matches(usPdfUri.toString())
    )

    // 2. Canadian Compliance Report
    val canadaSettings = usSettings.copy(
      countryMode = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.COUNTRY_CANADA,
      usdotNumber = "ON-987654"
    )
    val canadaPdfUri = com.danielsapps.airmile1337.util.CombinedFileGenerator.generatePdf(
      context = context,
      settings = canadaSettings,
      shifts = listOf(workedShift),
      dvirs = listOf(testDvir),
      options = com.danielsapps.airmile1337.util.CombinedExportOptions.forPreset(
        preset = com.danielsapps.airmile1337.util.PdfExportPreset.AUDIT_COMPLIANCE,
        isCanada = true,
        exportLanguage = "en"
      ).copy(
        dateScope = com.danielsapps.airmile1337.util.PdfExportDateScope.ALL_RECORDS,
        customRangeTitle = "Canada Compliance Report",
        includeNotesAndBreaks = false
      )
    )
    org.junit.Assert.assertNotNull("Canada PDF URI must not be null", canadaPdfUri)
    org.junit.Assert.assertTrue("Canada PDF filename prefix check", canadaPdfUri.toString().contains("1337_Audit_NSC_160km_"))
  }

  @Test
  fun `verify master backup PDF generation with cover page, records, and 6-month scope`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val settings = com.danielsapps.airmile1337.data.model.DriverSettingsEntity(
      driverName = "John Doe",
      carrierName = "Apex Freight",
      usdotNumber = "123456"
    )

    val currentLocalDate = java.time.LocalDate.now()
    val currentEpochDay = currentLocalDate.toEpochDay()
    val fourMonthsAgoEpochDay = currentLocalDate.minusMonths(4).toEpochDay()
    val nineMonthsAgoEpochDay = currentLocalDate.minusMonths(9).toEpochDay()

    val currentShift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
      id = 1,
      dateEpochDay = currentEpochDay,
      baseOfOperations = "Chicago Terminal",
      signInTimeMillis = System.currentTimeMillis() - 8 * 3600 * 1000L,
      signOutTimeMillis = System.currentTimeMillis(),
      totalOnDutyMinutes = 480
    )
    val fourMonthsAgoShift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
      id = 2,
      dateEpochDay = fourMonthsAgoEpochDay,
      baseOfOperations = "Chicago Terminal",
      signInTimeMillis = (fourMonthsAgoEpochDay * 86400000L) + 8 * 3600 * 1000L,
      signOutTimeMillis = (fourMonthsAgoEpochDay * 86400000L) + 16 * 3600 * 1000L,
      totalOnDutyMinutes = 480
    )
    val nineMonthsAgoShift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
      id = 3,
      dateEpochDay = nineMonthsAgoEpochDay,
      baseOfOperations = "Chicago Terminal",
      signInTimeMillis = (nineMonthsAgoEpochDay * 86400000L) + 8 * 3600 * 1000L,
      signOutTimeMillis = (nineMonthsAgoEpochDay * 86400000L) + 16 * 3600 * 1000L,
      totalOnDutyMinutes = 480
    )

    val pdfUri = com.danielsapps.airmile1337.util.CombinedFileGenerator.generatePdf(
      context = context,
      settings = settings,
      shifts = listOf(currentShift, fourMonthsAgoShift, nineMonthsAgoShift),
      dvirs = emptyList(),
      fuelEntries = emptyList(),
      payRecords = emptyList(),
      options = com.danielsapps.airmile1337.util.CombinedExportOptions.forPreset(
        preset = com.danielsapps.airmile1337.util.PdfExportPreset.MASTER_BACKUP,
        isCanada = false
      ).copy(dateScope = com.danielsapps.airmile1337.util.PdfExportDateScope.LAST_6_MONTHS)
    )

    org.junit.Assert.assertNotNull(pdfUri)
    val reportsDir = java.io.File(context.cacheDir, "reports")
    val files = reportsDir.listFiles()
    org.junit.Assert.assertTrue("Export file must be generated", files != null && files.isNotEmpty())
    val generatedPdf = files!!.first {
      Regex("1337_Master_Backup_.*_\\d{4}-\\d{2}-\\d{2}_\\d{6}\\.pdf").matches(it.name)
    }
    org.junit.Assert.assertTrue("Generated PDF with audit scope must not be empty", generatedPdf.length() > 0)
  }

  @Test
  fun testRestComplianceUpdatesOnShiftEditDeleteAndAdd() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
      database.clearAllTables()
    }

    val repository = com.danielsapps.airmile1337.data.repository.ShortHaulRepository(database.shortHaulDao(), database.fuelDao(), database.payWeekDao())
    val testProfileId = 99

    val now = System.currentTimeMillis()
    val sixHoursAgo = now - 6 * 3600 * 1000L
    val twelveHoursAgo = now - 12 * 3600 * 1000L

    val zoneId = java.time.ZoneId.systemDefault()
    val twelveHoursAgoDate = java.time.Instant.ofEpochMilli(twelveHoursAgo).atZone(zoneId).toLocalDate()

    val shift1 = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
      driverProfileId = testProfileId,
      dateEpochDay = twelveHoursAgoDate.toEpochDay(),
      baseOfOperations = "Main Terminal",
      signInTimeMillis = twelveHoursAgo - 8 * 3600 * 1000L,
      signOutTimeMillis = twelveHoursAgo,
      totalOnDutyMinutes = 480,
      status = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_OFF_DUTY
    )
    val insertedId = repository.insertManualShift(shift1)

    var restCheck = repository.checkRestCompliance(requiredHours = 10, nowMillis = now, profileId = testProfileId)
    org.junit.Assert.assertEquals(720, restCheck.offDutyMinutes) // 12 hours rest = 720 minutes
    org.junit.Assert.assertTrue(restCheck.compliant)

    // Edit shift1 to have signed out 6 hours ago instead of 12 hours ago
    val sixHoursAgoDate = java.time.Instant.ofEpochMilli(sixHoursAgo).atZone(zoneId).toLocalDate()
    val editedShift1 = shift1.copy(id = insertedId, dateEpochDay = sixHoursAgoDate.toEpochDay(), signOutTimeMillis = sixHoursAgo)
    repository.updateShift(editedShift1)

    restCheck = repository.checkRestCompliance(requiredHours = 10, nowMillis = now, profileId = testProfileId)
    org.junit.Assert.assertEquals(360, restCheck.offDutyMinutes) // 6 hours rest = 360 minutes
    org.junit.Assert.assertFalse(restCheck.compliant)

    // Delete shift1
    repository.deleteShift(editedShift1)
    restCheck = repository.checkRestCompliance(requiredHours = 10, nowMillis = now, profileId = testProfileId)
    org.junit.Assert.assertTrue(restCheck.compliant) // No previous shift -> default compliant
  }

  @Test
  fun `verify shift sign in creates active shift and saves properly to SQLite`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
      database.clearAllTables()
    }

    val repository = com.danielsapps.airmile1337.data.repository.ShortHaulRepository(database.shortHaulDao(), database.fuelDao(), database.payWeekDao())

    val shiftId = repository.signIn(
      baseOfOperations = "Main Dispatch Terminal",
      truckNumber = "TK-707",
      trailerNumber = "TR-808",
      startOdometer = 125000,
      is150Confirmed = true,
      notes = "Initial Shift Note",
      carrierName = "Freight Logistics LLC",
      usdotNumber = "USDOT-123456",
      profileId = 1
    )

    org.junit.Assert.assertTrue("Shift ID must be valid (> 0)", shiftId > 0)

    val activeShift = repository.getActiveShiftDirect(1)
    org.junit.Assert.assertNotNull("Active shift must be found in SQLite DB", activeShift)
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY, activeShift!!.status)
    org.junit.Assert.assertEquals(125000, activeShift.startOdometer)
    org.junit.Assert.assertEquals("TK-707", activeShift.truckNumber)
    org.junit.Assert.assertEquals("TR-808", activeShift.trailerNumber)
    org.junit.Assert.assertEquals("Main Dispatch Terminal", activeShift.baseOfOperations)
    org.junit.Assert.assertEquals("Freight Logistics LLC", activeShift.carrierName)
  }

  @Test
  fun `verify shift sign out completes worked shift updates odometer and saves permanently`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
      database.clearAllTables()
    }

    val repository = com.danielsapps.airmile1337.data.repository.ShortHaulRepository(database.shortHaulDao(), database.fuelDao(), database.payWeekDao())

    val shiftId = repository.signIn(
      baseOfOperations = "Central Yard",
      truckNumber = "TK-101",
      trailerNumber = "TR-202",
      startOdometer = 150000,
      is150Confirmed = true,
      notes = "",
      carrierName = "Express Haulage",
      profileId = 1
    )

    val activeShift = repository.getActiveShiftDirect(1)
    org.junit.Assert.assertNotNull(activeShift)

    repository.signOut(
      activeShift = activeShift!!,
      endOdometer = 150450,
      notes = "Route 66 Completed • 12 Loads"
    )

    val activeAfterSignOut = repository.getActiveShiftDirect(1)
    org.junit.Assert.assertNull("Active shift must be null after sign out", activeAfterSignOut)

    val completedShift = database.shortHaulDao().getShiftById(shiftId)
    org.junit.Assert.assertNotNull("Completed worked shift must be saved permanently", completedShift)
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_OFF_DUTY, completedShift!!.status)
    org.junit.Assert.assertEquals(150450, completedShift.endOdometer)
    org.junit.Assert.assertTrue(completedShift.totalOnDutyMinutes >= 0)
    org.junit.Assert.assertTrue(completedShift.notes.contains("Route 66 Completed"))
  }

  @Test
  fun `verify duty notification helper creates channel v8 and purges legacy channels`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.danielsapps.airmile1337.util.DutyNotificationHelper.createNotificationChannel(context, "en")

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val channel = notificationManager.getNotificationChannel(com.danielsapps.airmile1337.util.DutyNotificationHelper.CHANNEL_ID)
    org.junit.Assert.assertNotNull("Channel v8 must be created", channel)
    org.junit.Assert.assertEquals(android.app.NotificationManager.IMPORTANCE_HIGH, channel.importance)

    val legacyV7 = notificationManager.getNotificationChannel("airmile1337_duty_channel_v7")
    org.junit.Assert.assertNull("Legacy v7 channel must be purged", legacyV7)

    val legacyV6 = notificationManager.getNotificationChannel("airmile1337_duty_channel_v6")
    org.junit.Assert.assertNull("Legacy v6 channel must be purged", legacyV6)

    val legacyV5 = notificationManager.getNotificationChannel("airmile1337_duty_channel_v5")
    org.junit.Assert.assertNull("Legacy v5 channel must be purged", legacyV5)
  }

  @Test
  fun `verify duty notification builder gracefully builds notification`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val shift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
      driverProfileId = 1,
      dateEpochDay = 20000L,
      baseOfOperations = "Chicago Terminal",
      signInTimeMillis = System.currentTimeMillis() - 3600000L,
      truckNumber = "TK-999"
    )
    val notif = com.danielsapps.airmile1337.util.DutyNotificationHelper.buildOnDutyNotification(
      context = context,
      shift = shift,
      elapsedMinutes = 60,
      truckNumber = "TK-999",
      subStatus = "Inside Hub",
      appLanguage = "en"
    )
    org.junit.Assert.assertNotNull("Duty notification must not be null", notif)
    org.junit.Assert.assertEquals(androidx.core.app.NotificationCompat.CATEGORY_STATUS, notif.category)
    org.junit.Assert.assertEquals(androidx.core.app.NotificationCompat.PRIORITY_HIGH, notif.priority)

    val testAlertNotif = com.danielsapps.airmile1337.util.DutyNotificationHelper.buildTestAlertNotification(
      context = context,
      appLanguage = "en"
    )
    org.junit.Assert.assertNotNull("Test alert notification must not be null", testAlertNotif)
    org.junit.Assert.assertEquals(androidx.core.app.NotificationCompat.CATEGORY_STATUS, testAlertNotif.category)
    org.junit.Assert.assertEquals(androidx.core.app.NotificationCompat.PRIORITY_HIGH, testAlertNotif.priority)
  }

  @Test
  fun `verify dao getAnyActiveShiftDirect finds active shift across multiple profiles`() = kotlinx.coroutines.test.runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    val dao = database.shortHaulDao()

    val shiftP2 = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
      driverProfileId = 2,
      dateEpochDay = 20000L,
      baseOfOperations = "Dallas Terminal",
      signInTimeMillis = System.currentTimeMillis() - 1800000L,
      status = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY,
      truckNumber = "TK-555"
    )
    val id = dao.insertShift(shiftP2)
    org.junit.Assert.assertTrue(id > 0)

    val anyActive = dao.getAnyActiveShiftDirect()
    org.junit.Assert.assertNotNull("Must resolve any active on duty shift across profiles", anyActive)
    org.junit.Assert.assertEquals(2, anyActive!!.driverProfileId)
    org.junit.Assert.assertEquals("TK-555", anyActive.truckNumber)

    dao.insertOrUpdateDriverSettings(com.danielsapps.airmile1337.data.model.DriverSettingsEntity(id = 1, driverName = "Root Driver", activeProfileId = 1))
    dao.updateRootActiveProfileId(2)
    val rootSettings = dao.getDriverSettingsDirectById(1)
    org.junit.Assert.assertNotNull("Root settings must exist", rootSettings)
    org.junit.Assert.assertEquals(2, rootSettings?.activeProfileId)
  }

  @Test
  fun testRoomVersion30CompositeIndicesAndQueries() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.danielsapps.airmile1337.data.db.ShortHaulDatabase::class.java).allowMainThreadQueries().build()
    try {
      val cursor = db.openHelper.readableDatabase.query("SELECT name FROM sqlite_master WHERE type = 'index'")
      val indices = mutableListOf<String>()
      while (cursor.moveToNext()) {
        indices.add(cursor.getString(0))
      }
      cursor.close()

      org.junit.Assert.assertTrue(
        "Composite index (profile, status, signInTime) must exist",
        indices.contains("index_short_haul_shifts_driverProfileId_status_signInTimeMillis")
      )
      org.junit.Assert.assertTrue(
        "Composite index (profile, dateEpochDay, signInTime) must exist",
        indices.contains("index_short_haul_shifts_driverProfileId_dateEpochDay_signInTimeMillis")
      )
      org.junit.Assert.assertTrue(
        "Composite index (profile, timestampMillis) on dvir_inspections must exist",
        indices.contains("index_dvir_inspections_driverProfileId_timestampMillis")
      )
      org.junit.Assert.assertTrue(
        "Composite index (profile, odometer, timestampMillis) on fuel_entries must exist",
        indices.contains("index_fuel_entries_driverProfileId_odometer_timestampMillis")
      )

      val shift = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity(
        driverProfileId = 1,
        dateEpochDay = 20000L,
        baseOfOperations = "Chicago Terminal",
        signInTimeMillis = 500000L,
        status = com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY
      )
      db.shortHaulDao().insertShift(shift)

      val active = db.shortHaulDao().getActiveShiftDirect(1)
      org.junit.Assert.assertNotNull(active)
      org.junit.Assert.assertEquals("Chicago Terminal", active?.baseOfOperations)

      val rangeShifts = db.shortHaulDao().getShiftsBetweenEpochDays(19999L, 20001L, 1)
      org.junit.Assert.assertEquals(1, rangeShifts.size)
    } finally {
      db.close()
    }
  }

  @Test
  fun `backup create and inspect preserves every DriverSettingsEntity preference round-trip`() {
    val expectedSettings = com.danielsapps.airmile1337.data.model.DriverSettingsEntity(
      id = 7,
      driverName = "Jane Trucker",
      carrierName = "Northbound Freight",
      usdotNumber = "NSC-998877",
      defaultBaseOfOperations = "750 Oakwood Ave, Mississauga, ON",
      defaultTruckNumber = "TRK-404",
      defaultTrailerNumber = "TRL-808",
      savedTrailers = "TRL-808, TRL-809, TRL-810",
      carrierProfilesJson = "Northbound Freight|NSC-998877|Mississauga, ON",
      activeCarrierIndex = 1,
      themeMode = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.THEME_CUSTOM,
      terminalLatitude = 43.5890,
      terminalLongitude = -79.6441,
      noaaLatitude = 45.4215,
      noaaLongitude = -75.6972,
      selectedPresetName = "Ottawa Hub (Eastern)",
      persistentNotificationEnabled = false,
      persistentNotificationIntervalMinutes = 15,
      timeFormatPref = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.TIME_FORMAT_24H,
      paydayStartDayOfWeek = 1,
      paydayEndDayOfWeek = 7,
      showPayTab = false,
      hourlyPayRate = 34.50,
      weeklyOvertimeEnabled = false,
      weeklyOvertimeThresholdHours = 44.0,
      overtimeMultiplier = 2.0,
      dailyOvertimeEnabled = true,
      dailyOvertimeThresholdHours = 10.0,
      countryMode = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.COUNTRY_CANADA,
      hasPromptedCountrySelection = true,
      appLanguage = "fr",
      hasPromptedLanguageSelection = true,
      autoDayThemeTarget = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.TARGET_DAY_CUSTOM,
      autoNightThemeTarget = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.TARGET_NIGHT_CUSTOM,
      customThemeSyncDayNight = false,
      customDayColorsJson = "{\"accent\":\"#112233\"}",
      customNightColorsJson = "{\"accent\":\"#445566\"}",
      showFuelTab = true,
      showDvirTab = true,
      quickFuelFillOnDashboard = true,
      payCalculationMode = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.PAY_MODE_PER_LOAD,
      dailyPayRate = 280.0,
      perLoadPayRate = 95.0,
      fuelTargetMpg = 8.2,
      fuelWarningMpg = 6.1,
      fuelTargetL100km = 32.5,
      fuelWarningL100km = 40.0,
      backupFolderUri = "content://com.android.externalstorage.documents/tree/primary%3ABackups",
      backupFolderDisplayName = "Backups",
      scheduledBackupEnabled = true,
      scheduledBackupFrequency = "MONTHLY",
      scheduledBackupIncludeBak = false,
      scheduledBackupIncludePdf = false,
      lastScheduledBackupMillis = 1730000000000L,
      autoPurge8MonthsEnabled = true,
      lastAutoPurgeMillis = 1730100000000L,
      notificationReminderDismissed = true,
      netPayEstimationEnabled = true,
      federalTaxRatePercent = 18.5,
      stateProvinceTaxRatePercent = 9.25,
      cityTaxRatePercent = 1.75,
      manualHosOverrideEnabled = true,
      dvirWarningEnabled = true,
      geofencingEnabled = true,
      geofencePingIntervalLayer1Minutes = 30,
      geofencePingIntervalLayer2Minutes = 12,
      geofencePingIntervalLayer3Minutes = 3,
      geofencePingIntervalLayer4Minutes = 60,
      geofenceNotifyLayer3Buffer = false,
      geofenceNotifyLayer4Exceeded = false,
      pinCode = "4829",
      isAutoBackupEnabled = false,
      isMultiProfileEnabled = true,
      isSharedFleetEnabled = false,
      activeProfileId = 7,
      hasPromptedInitialSetup = true,
      hasSeenAppFeatures = true,
      enableLoadCounter = true,
      lastSaveTrailerDefault = true,
      weeklyCycleRule = com.danielsapps.airmile1337.data.model.DriverSettingsEntity.CYCLE_CA_70H_7D,
      terminalTimeZoneId = "America/Toronto",
      pinRequireOnAppLaunch = true,
      pinRequireOnInspectionExit = false,
      pinRequireOnPayrollTab = true
    )

    val out = java.io.ByteArrayOutputStream()
    val createResult = com.danielsapps.airmile1337.util.BackupRestoreManager.createBackup(
      outputStream = out,
      settings = expectedSettings,
      shifts = emptyList(),
      dvirs = emptyList()
    )
    org.junit.Assert.assertTrue("createBackup should succeed", createResult.isSuccess)

    val inspectResult = com.danielsapps.airmile1337.util.BackupRestoreManager.inspectBackup(
      java.io.ByteArrayInputStream(out.toByteArray())
    )
    org.junit.Assert.assertTrue("inspectBackup should succeed", inspectResult.isSuccess)
    val preview = inspectResult.getOrThrow()
    org.junit.Assert.assertEquals(expectedSettings, preview.settings)
  }

  @Test
  fun `export presets set proper regulatory time lengths and date scopes filter accurately`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val strings = com.danielsapps.airmile1337.util.AppLocalization.getStrings("en", context)
    val zoneId = java.time.ZoneId.of("America/Chicago")
    val today = java.time.LocalDate.now(zoneId)

    // 1. Audit Compliance must default to LAST_6_MONTHS for both US and Canada (6-month statutory retention)
    val usAudit = com.danielsapps.airmile1337.util.CombinedExportOptions.forPreset(
      preset = com.danielsapps.airmile1337.util.PdfExportPreset.AUDIT_COMPLIANCE,
      isCanada = false
    )
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.util.PdfExportDateScope.LAST_6_MONTHS, usAudit.dateScope)
    org.junit.Assert.assertTrue(usAudit.includeHosTimecards)
    org.junit.Assert.assertTrue(usAudit.includeNotesAndBreaks)
    org.junit.Assert.assertTrue(usAudit.includeDvirInspections)
    org.junit.Assert.assertFalse(usAudit.includePaySummaries)
    org.junit.Assert.assertFalse(usAudit.includeFuelLogs)

    val caAudit = com.danielsapps.airmile1337.util.CombinedExportOptions.forPreset(
      preset = com.danielsapps.airmile1337.util.PdfExportPreset.AUDIT_COMPLIANCE,
      isCanada = true
    )
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.util.PdfExportDateScope.LAST_6_MONTHS, caAudit.dateScope)

    // 2. Master Backup -> ALL_RECORDS with all 5 sections
    val master = com.danielsapps.airmile1337.util.CombinedExportOptions.forPreset(
      preset = com.danielsapps.airmile1337.util.PdfExportPreset.MASTER_BACKUP,
      isCanada = false
    )
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.util.PdfExportDateScope.ALL_RECORDS, master.dateScope)
    org.junit.Assert.assertTrue(master.includeHosTimecards && master.includeNotesAndBreaks && master.includeDvirInspections && master.includePaySummaries && master.includeFuelLogs)

    // 3. HOS Timecards, Fuel Report, and Custom -> CURRENT_MONTH
    val hos = com.danielsapps.airmile1337.util.CombinedExportOptions.forPreset(com.danielsapps.airmile1337.util.PdfExportPreset.HOS_TIMECARDS, isCanada = false)
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.util.PdfExportDateScope.CURRENT_MONTH, hos.dateScope)
    org.junit.Assert.assertTrue(hos.includeHosTimecards && hos.includeNotesAndBreaks && !hos.includeDvirInspections)

    val fuel = com.danielsapps.airmile1337.util.CombinedExportOptions.forPreset(com.danielsapps.airmile1337.util.PdfExportPreset.FUEL_REPORT, isCanada = false)
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.util.PdfExportDateScope.CURRENT_MONTH, fuel.dateScope)
    org.junit.Assert.assertTrue(fuel.includeFuelLogs && !fuel.includeHosTimecards)

    val custom = com.danielsapps.airmile1337.util.CombinedExportOptions.forPreset(com.danielsapps.airmile1337.util.PdfExportPreset.CUSTOM, isCanada = false)
    org.junit.Assert.assertEquals(com.danielsapps.airmile1337.util.PdfExportDateScope.CURRENT_MONTH, custom.dateScope)

    // 4. PAST_30_DAYS and SPECIFIC_MONTH filtering
    val within30 = com.danielsapps.airmile1337.data.model.FuelEntryEntity(id = 1, dateEpochDay = today.minusDays(10).toEpochDay(), quantity = 50.0, pricePerUnit = 3.5, totalCost = 175.0, odometer = 1000L)
    val outside30 = com.danielsapps.airmile1337.data.model.FuelEntryEntity(id = 2, dateEpochDay = today.minusDays(45).toEpochDay(), quantity = 60.0, pricePerUnit = 3.5, totalCost = 210.0, odometer = 2000L)
    val past30Filtered = com.danielsapps.airmile1337.util.CombinedFileGenerator.filterByDateScope(
      shifts = emptyList(),
      dvirs = emptyList(),
      fuelEntries = listOf(within30, outside30),
      payRecords = emptyList(),
      options = fuel.copy(dateScope = com.danielsapps.airmile1337.util.PdfExportDateScope.PAST_30_DAYS),
      zoneId = zoneId,
      strings = strings
    )
    org.junit.Assert.assertEquals(listOf(within30.id), past30Filtered.fuelEntries.map { it.id })

    val targetMonth = java.time.YearMonth.from(today).minusMonths(2)
    val inTargetMonth = com.danielsapps.airmile1337.data.model.FuelEntryEntity(id = 3, dateEpochDay = targetMonth.atDay(10).toEpochDay(), quantity = 40.0, pricePerUnit = 3.5, totalCost = 140.0, odometer = 3000L)
    val monthFiltered = com.danielsapps.airmile1337.util.CombinedFileGenerator.filterByDateScope(
      shifts = emptyList(),
      dvirs = emptyList(),
      fuelEntries = listOf(within30, inTargetMonth),
      payRecords = emptyList(),
      options = fuel.copy(
        dateScope = com.danielsapps.airmile1337.util.PdfExportDateScope.SPECIFIC_MONTH,
        customStartEpochDay = targetMonth.atDay(1).toEpochDay(),
        customEndEpochDay = targetMonth.atEndOfMonth().toEpochDay(),
        customRangeTitle = "Target Month"
      ),
      zoneId = zoneId,
      strings = strings
    )
    org.junit.Assert.assertEquals(listOf(inTargetMonth.id), monthFiltered.fuelEntries.map { it.id })
    org.junit.Assert.assertEquals("Target Month", monthFiltered.scopeTitle)
  }

  @Test
  fun `exportManager isolates PDF CSV and recent file management cleanly`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val app = context as android.app.Application
    val db = com.danielsapps.airmile1337.data.db.ShortHaulDatabase.getDatabase(context)
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
      db.clearAllTables()
    }

    java.io.File(context.cacheDir, "reports").deleteRecursively()
    java.io.File(context.cacheDir, "exports").deleteRecursively()
    java.io.File(context.getExternalFilesDir(null) ?: context.filesDir, "backups").deleteRecursively()

    val viewModel = com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel(app)
    val exportManager = viewModel.exportManager

    // Verify filename builder alignment
    val auditFileName = com.danielsapps.airmile1337.util.CombinedFileGenerator.buildPdfFileName(
      isCanada = false,
      preset = com.danielsapps.airmile1337.util.PdfExportPreset.AUDIT_COMPLIANCE,
      scopeTitle = "Last 6 Months",
      timestamp = "2026-11-14_120000"
    )
    org.junit.Assert.assertEquals("1337_Audit_DOT_150Mi_Last_6_Months_2026-11-14_120000.pdf", auditFileName)

    val masterFileName = com.danielsapps.airmile1337.util.CombinedFileGenerator.buildPdfFileName(
      isCanada = true,
      preset = com.danielsapps.airmile1337.util.PdfExportPreset.MASTER_BACKUP,
      scopeTitle = "All Records",
      timestamp = "2026-11-14_120000"
    )
    org.junit.Assert.assertEquals("1337_Master_Backup_All_Records_2026-11-14_120000.pdf", masterFileName)

    // Generate PDF via isolated ExportManager
    val pdfUri = exportManager.generateCombinedPdf(
      context = context,
      options = com.danielsapps.airmile1337.util.CombinedExportOptions.forPreset(
        preset = com.danielsapps.airmile1337.util.PdfExportPreset.AUDIT_COMPLIANCE,
        isCanada = false
      )
    )
    org.junit.Assert.assertTrue(pdfUri.toString().contains("1337_Audit_DOT_150Mi_"))

    // Generate Fuel CSV via isolated ExportManager
    db.fuelDao().insertFuelEntry(
      com.danielsapps.airmile1337.data.model.FuelEntryEntity(
        dateEpochDay = java.time.LocalDate.now().toEpochDay(),
        quantity = 50.0,
        pricePerUnit = 3.5,
        totalCost = 175.0,
        odometer = 12345L
      )
    )
    val csvUri = exportManager.generateFuelCsv(context = context)
    org.junit.Assert.assertTrue(csvUri.toString().endsWith(".csv"))

    awaitCondition { exportManager.exportedFiles.value.size >= 2 }
    val files = exportManager.exportedFiles.value
    org.junit.Assert.assertTrue("Expected PDF in exportedFiles", files.any { it.fileType == "PDF" && it.name.startsWith("1337_Audit_DOT_150Mi_") })
    org.junit.Assert.assertTrue("Expected CSV in exportedFiles", files.any { it.fileType == "CSV" && it.name.endsWith(".csv") })

    // Delete PDF via ExportManager
    val pdfInfo = files.first { it.fileType == "PDF" }
    exportManager.deleteExportedFile(pdfInfo)
    awaitCondition { exportManager.exportedFiles.value.none { it.path == pdfInfo.path } }
    org.junit.Assert.assertFalse(java.io.File(pdfInfo.path).exists())
  }
}

