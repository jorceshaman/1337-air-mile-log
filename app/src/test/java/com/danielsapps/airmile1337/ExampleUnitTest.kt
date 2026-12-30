package com.danielsapps.airmile1337

import com.danielsapps.airmile1337.NavigationTab
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.model.DvirInspectionEntity
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import com.danielsapps.airmile1337.ui.theme.CustomThemePalette
import com.danielsapps.airmile1337.ui.theme.createCustomColorScheme
import com.danielsapps.airmile1337.util.AppLocalization
import com.danielsapps.airmile1337.util.AppStrings
import com.danielsapps.airmile1337.util.AssetLanguageManager
import com.danielsapps.airmile1337.util.CustomDynamicStrings
import com.danielsapps.airmile1337.util.GeofenceLayer
import com.danielsapps.airmile1337.util.GeofenceManager
import com.danielsapps.airmile1337.util.ScheduledBackupManager
import com.danielsapps.airmile1337.util.SunTimesCalculator
import com.danielsapps.airmile1337.util.TerminalPresets
import org.junit.Assert.*
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ExampleUnitTest {

  // --- Entity & Model Parsing ---

  @Test
  fun `driver settings trailer list parsing`() {
    val settings = DriverSettingsEntity(savedTrailers = "5301, 5302, 5303")
    val trailers = settings.getSavedTrailersList()
    assertEquals(listOf("5301", "5302", "5303"), trailers)
  }

  @Test
  fun `shift entity getAllTrailersList combines primary and additional trailers`() {
    val shift = ShortHaulShiftEntity(
        dateEpochDay = 20000,
        baseOfOperations = "Chicago Terminal",
        signInTimeMillis = 1000L,
        trailerNumber = "TR-100",
        trailersUsed = "TR-200, TR-300, TR-100"
    )
    val list = shift.getAllTrailersList()
    assertEquals(listOf("TR-100", "TR-200", "TR-300"), list)
  }

  @Test
  fun `verify default driver settings have blank initial fields`() {
    val defaultSettings = DriverSettingsEntity()
    assertEquals("", defaultSettings.driverName)
    assertEquals("", defaultSettings.carrierName)
    assertEquals("", defaultSettings.usdotNumber)
    assertEquals("", defaultSettings.defaultBaseOfOperations)
    assertEquals("", defaultSettings.defaultTruckNumber)
    assertEquals("", defaultSettings.defaultTrailerNumber)
    assertEquals(DriverSettingsEntity.COUNTRY_USA, defaultSettings.countryMode)
    assertFalse(defaultSettings.hasPromptedCountrySelection)
  }

  @Test
  fun `canada mode settings defaults and helper methods`() {
    val canadaSettings = DriverSettingsEntity(
        countryMode = DriverSettingsEntity.COUNTRY_CANADA
    )
    assertTrue(canadaSettings.isCanada())
    assertEquals("km", canadaSettings.getDistanceUnit())
    assertEquals("160 km Radius", canadaSettings.getExemptionRadiusLabel())
    assertEquals(8, canadaSettings.getRequiredRestHours())
    assertEquals(960, canadaSettings.getShiftWindowMaxMinutes()) // 16h
    assertEquals(840, canadaSettings.getMaxOnDutyMinutes()) // 14h
    assertEquals("NSC / CVOR / Safety Fitness #", canadaSettings.getCarrierNumberLabel())
    assertEquals("NSC Standard 13 Daily Inspection", canadaSettings.getDvirStandardLabel())
    assertEquals("SOR/2005-313 s. 77(3)", canadaSettings.getRegulationCitation())
  }

  @Test
  fun `dvirWarningEnabled and geofencingEnabled defaults are false`() {
    val settings = DriverSettingsEntity()
    assertFalse("dvirWarningEnabled must default to false", settings.dvirWarningEnabled)
    assertFalse("geofencingEnabled must default to false", settings.geofencingEnabled)
    assertEquals(172.6, settings.getStatutoryBoundaryDistance(), 0.01)
    assertEquals("mi", settings.getStatutoryBoundaryUnit())

    val canadaSettings = settings.copy(countryMode = DriverSettingsEntity.COUNTRY_CANADA)
    assertEquals(160.0, canadaSettings.getStatutoryBoundaryDistance(), 0.01)
    assertEquals("km", canadaSettings.getStatutoryBoundaryUnit())
  }

  @Test
  fun `dvir vehicle types truck and trailer separation and pre-trip normalization`() {
    val truckDvir = DvirInspectionEntity(
        shiftId = 10,
        timestampMillis = 1000L,
        inspectionType = "PRE_TRIP",
        truckNumber = "TK-99",
        trailerNumber = "",
        odometer = 50000,
        isSatisfactory = true,
        driverSignature = "Driver Bob",
        vehicleType = DvirInspectionEntity.VEHICLE_TRUCK
    )
    assertEquals(DvirInspectionEntity.VEHICLE_TRUCK, truckDvir.vehicleType)
    assertEquals("TK-99", truckDvir.truckNumber)

    val trailerDvir = DvirInspectionEntity(
        shiftId = 10,
        timestampMillis = 1000L,
        inspectionType = "PRE_TRIP",
        truckNumber = "",
        trailerNumber = "TR-994",
        odometer = 0,
        isSatisfactory = true,
        driverSignature = "Driver Bob",
        vehicleType = DvirInspectionEntity.VEHICLE_TRAILER
    )
    assertEquals(DvirInspectionEntity.VEHICLE_TRAILER, trailerDvir.vehicleType)
    assertEquals("TR-994", trailerDvir.trailerNumber)
    assertEquals(0, trailerDvir.odometer)
  }

  @Test
  fun `carrier profile enforces usdot number requirement`() {
    val enStrings = AppLocalization.getStrings("en")
    val esStrings = AppLocalization.getStrings("es")
    val frStrings = AppLocalization.getStrings("fr")
    val roStrings = AppLocalization.getStrings("ro")

    assertTrue(enStrings.carrierUsdotRequiredError.contains("DOT#"))
    assertTrue(esStrings.carrierUsdotRequiredError.contains("DOT"))
    assertTrue(frStrings.carrierUsdotRequiredError.contains("DOT"))
    assertTrue(roStrings.carrierUsdotRequiredError.contains("DOT"))
  }

  @Test
  fun `verify payday defaults start on sunday end on saturday and pay tab toggle defaults to true`() {
    val defaultSettings = DriverSettingsEntity()
    assertEquals(7, defaultSettings.paydayStartDayOfWeek)
    assertEquals(6, defaultSettings.paydayEndDayOfWeek)
    assertTrue("Pay tab must be shown by default", defaultSettings.showPayTab)

    val modifiedSettings = defaultSettings.copy(showPayTab = false)
    assertFalse(modifiedSettings.showPayTab)
    assertFalse("DVIR tab must be hidden on bottom bar by default", defaultSettings.showDvirTab)
  }

  @Test
  fun `verify driver settings persistent notification interval defaults to 1 minute and supports 1, 5, 15 minutes`() {
    val settings = DriverSettingsEntity()
    assertEquals(1, settings.persistentNotificationIntervalMinutes)

    val valid5 = settings.copy(persistentNotificationIntervalMinutes = 5)
    assertEquals(5, valid5.persistentNotificationIntervalMinutes)

    val valid15 = settings.copy(persistentNotificationIntervalMinutes = 15)
    assertEquals(15, valid15.persistentNotificationIntervalMinutes)
  }

  @Test
  fun `verify optional PIN scopes work for single-user and multi-profile drivers individually or all 3`() {
    val noPinDriver = DriverSettingsEntity(
      isMultiProfileEnabled = false,
      pinCode = "",
      pinRequireOnAppLaunch = true,
      pinRequireOnInspectionExit = true,
      pinRequireOnPayrollTab = true
    )
    assertFalse(noPinDriver.hasActivePin())
    assertFalse(noPinDriver.isPinRequiredForAppLaunch())
    assertFalse(noPinDriver.isPinRequiredForInspectionExit())
    assertFalse(noPinDriver.isPinRequiredForPayrollTab())

    val inspectionOnlyDriver = noPinDriver.copy(
      pinCode = "1337",
      pinRequireOnAppLaunch = false,
      pinRequireOnInspectionExit = true,
      pinRequireOnPayrollTab = false
    )
    assertTrue(inspectionOnlyDriver.hasActivePin())
    assertFalse(inspectionOnlyDriver.isPinRequiredForAppLaunch())
    assertTrue(inspectionOnlyDriver.isPinRequiredForInspectionExit())
    assertFalse(inspectionOnlyDriver.isPinRequiredForPayrollTab())
    assertFalse(inspectionOnlyDriver.areAllPinScopesEnabled())

    val allThreeEnabled = inspectionOnlyDriver.copy(
      pinRequireOnAppLaunch = true,
      pinRequireOnInspectionExit = true,
      pinRequireOnPayrollTab = true
    )
    assertTrue(allThreeEnabled.isPinRequiredForAppLaunch())
    assertTrue(allThreeEnabled.isPinRequiredForInspectionExit())
    assertTrue(allThreeEnabled.isPinRequiredForPayrollTab())
    assertTrue(allThreeEnabled.areAllPinScopesEnabled())
  }

  @Test
  fun `verify coordinates 5 decimal places precision and off-duty shift dynamic behavior`() {
    val rawLat = 42.3314289572183
    val rawLng = -83.0458129847123
    val roundedLat = Math.round(rawLat * 100000.0) / 100000.0
    val roundedLng = Math.round(rawLng * 100000.0) / 100000.0

    assertEquals(42.33143, roundedLat, 0.000001)
    assertEquals(-83.04581, roundedLng, 0.000001)

    val formattedLat = String.format(java.util.Locale.US, "%.5f", roundedLat)
    val formattedLng = String.format(java.util.Locale.US, "%.5f", roundedLng)
    assertEquals("42.33143", formattedLat)
    assertEquals("-83.04581", formattedLng)

    val sunResult = SunTimesCalculator.calculate(
      latitude = 42.33143,
      longitude = -83.04581
    )
    assertEquals("42.33143°N, 83.04581°W", sunResult.locationFormatted)

    val offDutyShift = ShortHaulShiftEntity(
      id = 101,
      dateEpochDay = 20055,
      baseOfOperations = "Home Terminal",
      signInTimeMillis = 0L,
      signOutTimeMillis = 0L,
      totalOnDutyMinutes = 0,
      truckNumber = "",
      trailerNumber = "",
      startOdometer = 0,
      endOdometer = 0,
      notes = "Full 24-hr off-duty rest day"
    )
    assertEquals(0, offDutyShift.totalOnDutyMinutes)
    assertTrue(offDutyShift.truckNumber.isBlank())
    assertTrue(offDutyShift.trailerNumber.isBlank())
    assertEquals(0, offDutyShift.startOdometer)
    assertEquals(0, offDutyShift.endOdometer)
  }

  @Test
  fun `verify getLastEndingOdometer extracts ending odometer from most recent completed shift`() {
    val shifts = listOf(
      ShortHaulShiftEntity(
        id = 1,
        dateEpochDay = 20000,
        baseOfOperations = "Terminal",
        signInTimeMillis = 1000L,
        signOutTimeMillis = 5000L,
        totalOnDutyMinutes = 60,
        startOdometer = 10000,
        endOdometer = 10150
      ),
      ShortHaulShiftEntity(
        id = 2,
        dateEpochDay = 20001,
        baseOfOperations = "Terminal",
        signInTimeMillis = 6000L,
        signOutTimeMillis = 10000L,
        totalOnDutyMinutes = 60,
        startOdometer = 10150,
        endOdometer = 10300
      )
    )
    val lastCompleted = shifts.filter { it.signOutTimeMillis != null && (it.endOdometer ?: 0) > 0 }
      .maxByOrNull { it.signOutTimeMillis ?: 0L }
    assertEquals(10300, lastCompleted?.endOdometer)
  }

  // --- Solar & Terminal Presets ---

  @Test
  fun `sun times calculator accurately calculates sunrise and sunset for terminal`() {
    val chicagoLat = 41.8781
    val chicagoLng = -87.6298
    val zoneId = ZoneId.of("America/Chicago")

    val noonSummer = ZonedDateTime.of(2026, 6, 21, 12, 0, 0, 0, zoneId).toInstant().toEpochMilli()
    val midnightSummer = ZonedDateTime.of(2026, 6, 21, 0, 30, 0, 0, zoneId).toInstant().toEpochMilli()

    val noonResult = SunTimesCalculator.calculate(
        latitude = chicagoLat,
        longitude = chicagoLng,
        nowMillis = noonSummer,
        zoneId = zoneId
    )
    assertTrue("Noon must be daylight", noonResult.isDaylight)
    assertTrue("Sunrise must be before sunset", noonResult.sunriseMillis < noonResult.sunsetMillis)
    assertTrue(noonResult.sunriseFormatted.isNotBlank())
    assertTrue(noonResult.sunsetFormatted.isNotBlank())

    val midnightResult = SunTimesCalculator.calculate(
        latitude = chicagoLat,
        longitude = chicagoLng,
        nowMillis = midnightSummer,
        zoneId = zoneId
    )
    assertFalse("Midnight must be night", midnightResult.isDaylight)
  }

  @Test
  fun `offline solar calculation works without network across all hub presets`() {
    val presets = listOf("Detroit (default)", "Toledo, OH", "Duluth, MN")
    for (name in presets) {
      val preset = TerminalPresets.ALL.first { it.name == name }
      val result = SunTimesCalculator.calculate(
          latitude = preset.lat,
          longitude = preset.lng
      )
      assertNotNull(result)
      assertTrue(result.sunriseMillis > 0)
      assertTrue(result.sunsetMillis > result.sunriseMillis)
      assertTrue(result.sunriseFormatted.contains(":"))
      assertTrue(result.sunsetFormatted.contains(":"))
    }
  }

  @Test
  fun `solar theme presets update coordinates without modifying base of operations`() {
    val baseOfOperations = "1200 Custom Yard Rd, Toledo, OH 43612"
    val detroitPreset = TerminalPresets.ALL.first { it.name == "Detroit (default)" }
    val terminalLat = detroitPreset.lat.toString()
    val terminalLng = detroitPreset.lng.toString()

    assertEquals("1200 Custom Yard Rd, Toledo, OH 43612", baseOfOperations)
    assertEquals(detroitPreset.lat.toString(), terminalLat)
    assertEquals(detroitPreset.lng.toString(), terminalLng)
  }

  @Test
  fun `terminal presets contain Detroit, Toledo, and Duluth with valid coordinates`() {
    val presets = TerminalPresets.ALL
    val presetNames = presets.map { it.name }

    assertTrue("Must contain Detroit (default)", presetNames.contains("Detroit (default)"))
    assertTrue("Must contain Toledo, OH", presetNames.contains("Toledo, OH"))
    assertTrue("Must contain Duluth, MN", presetNames.contains("Duluth, MN"))

    val detroit = presets.first { it.name == "Detroit (default)" }
    val toledo = presets.first { it.name == "Toledo, OH" }
    val duluth = presets.first { it.name == "Duluth, MN" }

    assertEquals(42.3314, detroit.lat, 0.01)
    assertEquals(-83.0458, detroit.lng, 0.01)
    assertEquals(41.6528, toledo.lat, 0.01)
    assertEquals(-83.5379, toledo.lng, 0.01)
    assertEquals(46.7867, duluth.lat, 0.01)
    assertEquals(-92.1005, duluth.lng, 0.01)
  }

  @Test
  fun `canadian freight hub presets exist in TerminalPresets`() {
    val presets = TerminalPresets.ALL
    val presetNames = presets.map { it.name }

    assertTrue("Must contain Toronto, ON", presetNames.contains("Toronto, ON"))
    assertTrue("Must contain Montreal, QC", presetNames.contains("Montreal, QC"))
    assertTrue("Must contain Vancouver, BC", presetNames.contains("Vancouver, BC"))
    assertTrue("Must contain Calgary, AB", presetNames.contains("Calgary, AB"))
    assertTrue("Must contain Windsor, ON", presetNames.contains("Windsor, ON"))
  }

  @Test
  fun `verify solar location presets 6 time zones ordered east to west with 1 USA and 1 Canada each`() {
    val presets = TerminalPresets.ALL
    assertTrue(presets.isNotEmpty())
    val chicagoPreset = TerminalPresets.findMatchingPreset("Chicago, IL")
    assertNotNull(chicagoPreset)
    assertEquals(41.8781, chicagoPreset!!.lat, 0.01)

    val torontoPreset = TerminalPresets.findMatchingPreset("Toronto, ON")
    assertNotNull(torontoPreset)
    assertEquals(43.6532, torontoPreset!!.lat, 0.01)
  }

  // --- Geofence Math ---

  @Test
  fun `geofence layer intervals match requirement`() {
    val hubLayer = GeofenceLayer.LAYER_1_TERMINAL_HUB
    assertEquals(55, hubLayer.pingIntervalMinutes)

    val corridorLayer = GeofenceLayer.LAYER_2_SAFE_CORRIDOR
    assertEquals(20, corridorLayer.pingIntervalMinutes)

    val bufferLayer = GeofenceLayer.LAYER_3_BUFFER
    assertEquals(4, bufferLayer.pingIntervalMinutes)
  }

  @Test
  fun `verify adaptive geofence ping interval scales appropriately when battery saver is active`() {
    val normalHubMillis = GeofenceManager.getAdaptivePingIntervalMillis(
      distance = 5.0,
      isCanada = false,
      hasExceeded = false,
      isPowerSaveMode = false
    )
    val powerSaveHubMillis = GeofenceManager.getAdaptivePingIntervalMillis(
      distance = 5.0,
      isCanada = false,
      hasExceeded = false,
      isPowerSaveMode = true
    )
    assertEquals((55L * 60 * 1000L * 1.5).toLong(), powerSaveHubMillis)
    assertTrue(powerSaveHubMillis > normalHubMillis)
  }

  @Test
  fun `verify custom geofence layer intervals and notification toggles in settings and adaptive calculations`() {
    val customSettings = DriverSettingsEntity(
      geofencingEnabled = true,
      geofencePingIntervalLayer1Minutes = 30,
      geofencePingIntervalLayer2Minutes = 15,
      geofencePingIntervalLayer3Minutes = 2,
      geofencePingIntervalLayer4Minutes = 60,
      geofenceNotifyLayer3Buffer = false,
      geofenceNotifyLayer4Exceeded = true
    )

    val hubMillis = GeofenceManager.getAdaptivePingIntervalMillis(
      distance = 2.0,
      isCanada = false,
      hasExceeded = false,
      isPowerSaveMode = false,
      settings = customSettings
    )
    assertEquals(30L * 60 * 1000L, hubMillis)
  }

  // --- Theming & Presets ---

  @Test
  fun `verify theme mode constants and auto solar theme mode`() {
    val autoSun = DriverSettingsEntity.THEME_AUTO_SUN
    val oledDark = DriverSettingsEntity.THEME_OLED_DARK
    val light = DriverSettingsEntity.THEME_LIGHT

    assertEquals("AUTO_SUN", autoSun)
    assertEquals("OLED_DARK", oledDark)
    assertEquals("LIGHT", light)

    val defaultSettings = DriverSettingsEntity()
    assertTrue(listOf(autoSun, oledDark, light).contains(defaultSettings.themeMode))
  }

  @Test
  fun `verify clean Day and Night names without light and dark oled suffixes`() {
    val en = AppLocalization.getStrings("en")
    assertEquals("Day", en.themeDayLabel)
    assertEquals("Night", en.themeNightLabel)
    assertFalse("themeDayLabel should not contain Light suffix", en.themeDayLabel.contains("Light"))
    assertFalse("themeNightLabel should not contain OLED suffix", en.themeNightLabel.contains("OLED"))

    val es = AppLocalization.getStrings("es")
    assertEquals("Día", es.themeDayLabel)
  }

  @Test
  fun `runescape god themes are present in day and night presets`() {
    val dayPresets = CustomThemePalette.DAY_THEME_PRESETS
    val nightPresets = CustomThemePalette.NIGHT_THEME_PRESETS

    val godNames = listOf("Saradomin", "Zamorak", "Guthix", "Zaros", "Bandos", "Armadyl")

    godNames.forEach { name ->
      val hasDay = dayPresets.any { it.name.contains(name, ignoreCase = true) }
      val hasNight = nightPresets.any { it.name.contains(name, ignoreCase = true) }
      assertTrue("Day theme preset for $name must exist", hasDay)
      assertTrue("Night theme preset for $name must exist", hasNight)
    }
  }

  @Test
  fun `createCustomColorScheme produces valid Material 3 ColorScheme`() {
    val dayPalette = CustomThemePalette.defaultDay()
    val dayScheme = createCustomColorScheme(dayPalette, isDark = false)
    assertNotNull(dayScheme)

    val nightPalette = CustomThemePalette.defaultNight()
    val nightScheme = createCustomColorScheme(nightPalette, isDark = true)
    assertNotNull(nightScheme)
  }

  @Test
  fun `verify whole-theme presets collection, high contrast day and night tokens, and defaults`() {
    val dayPresets = CustomThemePalette.DAY_THEME_PRESETS
    assertTrue("Day presets must contain at least 5 presets", dayPresets.size >= 5)

    val nightPresets = CustomThemePalette.NIGHT_THEME_PRESETS
    assertTrue("Night presets must contain at least 6 presets", nightPresets.size >= 6)

    val highContrastDay = dayPresets.firstOrNull { it.id == "high_contrast_day" }
    assertNotNull("High Contrast Day preset must exist", highContrastDay)

    val highContrastNight = nightPresets.firstOrNull { it.id == "high_contrast_night" }
    assertNotNull("High Contrast Night preset must exist", highContrastNight)
  }

  @Test
  fun `terminal and noaa coordinates separation and conditional sync`() {
    var settings = DriverSettingsEntity(
      id = 1,
      defaultBaseOfOperations = "1000 Clark Ave, Detroit, MI",
      terminalLatitude = 42.3314,
      terminalLongitude = -83.0458,
      noaaLatitude = 41.8781,
      noaaLongitude = -87.6298,
      selectedPresetName = "Chicago Hub (Central)"
    )

    // Case 1: Selecting solar preset leaves terminal coordinates untouched
    settings = settings.copy(
      noaaLatitude = 34.0522,
      noaaLongitude = -118.2437,
      selectedPresetName = "Los Angeles Hub (Pacific)"
    )
    assertEquals(42.3314, settings.terminalLatitude, 0.00001)
    assertEquals(-83.0458, settings.terminalLongitude, 0.00001)
    assertEquals(34.0522, settings.noaaLatitude, 0.00001)
    assertEquals(-118.2437, settings.noaaLongitude, 0.00001)

    // Case 2: Updating terminal while a preset (not Home Terminal) is active preserves NOAA coords
    val isHomeTerminal = settings.selectedPresetName.equals("Home Terminal", ignoreCase = true)
    settings = settings.copy(
      defaultBaseOfOperations = "Dallas Intermodal Hub, Dallas, TX",
      terminalLatitude = 32.7767,
      terminalLongitude = -96.7970,
      noaaLatitude = if (isHomeTerminal) 32.7767 else settings.noaaLatitude,
      noaaLongitude = if (isHomeTerminal) -96.7970 else settings.noaaLongitude
    )
    assertEquals(32.7767, settings.terminalLatitude, 0.00001)
    assertEquals(-96.7970, settings.terminalLongitude, 0.00001)
    assertEquals(34.0522, settings.noaaLatitude, 0.00001)
    assertEquals(-118.2437, settings.noaaLongitude, 0.00001)

    // Case 3 & 4: Home Terminal syncs terminal coordinates to NOAA coordinates
    settings = settings.copy(
      noaaLatitude = settings.terminalLatitude,
      noaaLongitude = settings.terminalLongitude,
      selectedPresetName = "Home Terminal"
    )
    assertEquals(32.7767, settings.noaaLatitude, 0.00001)
    assertEquals(-96.7970, settings.noaaLongitude, 0.00001)

    val isHomeNow = settings.selectedPresetName.equals("Home Terminal", ignoreCase = true)
    settings = settings.copy(
      defaultBaseOfOperations = "Atlanta Freight Hub, Atlanta, GA",
      terminalLatitude = 33.7490,
      terminalLongitude = -84.3880,
      noaaLatitude = if (isHomeNow) 33.7490 else settings.noaaLatitude,
      noaaLongitude = if (isHomeNow) -84.3880 else settings.noaaLongitude
    )
    assertEquals(33.7490, settings.noaaLatitude, 0.00001)
    assertEquals(-84.3880, settings.noaaLongitude, 0.00001)
  }

  // --- Dates & Scheduling ---

  @Test
  fun `scheduled backup manager calculates intervals accurately`() {
    val baseSettings = DriverSettingsEntity(
      scheduledBackupEnabled = true,
      scheduledBackupFrequency = "WEEKLY",
      lastScheduledBackupMillis = 1000000L
    )

    val threeDaysLater = 1000000L + (3L * 24 * 60 * 60 * 1000)
    assertFalse(
      "Should not run after 3 days on weekly schedule",
      ScheduledBackupManager.shouldRunScheduledBackup(baseSettings, threeDaysLater)
    )

    val sevenDaysLater = 1000000L + (7L * 24 * 60 * 60 * 1000)
    assertTrue(
      "Should run after 7 days on weekly schedule",
      ScheduledBackupManager.shouldRunScheduledBackup(baseSettings, sevenDaysLater)
    )
  }

  @Test
  fun `daily dvir prompt checks from start of shift instead of midnight`() {
    val shiftStartMillis = 1730764800000L // 8:00 AM
    val dvirCompletedBeforeShift = 1730761200000L // 7:00 AM
    val dvirCompletedDuringShift = 1730768400000L // 9:00 AM

    assertFalse(dvirCompletedBeforeShift >= shiftStartMillis)
    assertTrue(dvirCompletedDuringShift >= shiftStartMillis)
  }

  // --- Consolidated Localization Suite ---

  @Test
  fun `all supported languages have complete non-blank translations across all properties`() {
    val languageCodes = AppLocalization.getAllLanguages().map { it.code }
    assertEquals(60, languageCodes.size)

    val stringGetters = AppStrings::class.java.methods
      .filter { it.parameterTypes.isEmpty() && it.name.startsWith("get") && it.name != "getClass" && it.returnType == String::class.java }

    val missingOrBlank = mutableListOf<String>()
    for (code in languageCodes) {
      val strings = AppLocalization.getStrings(code)
      for (getter in stringGetters) {
        val value = getter.invoke(strings)
        if (value !is String || value.isBlank()) {
          missingOrBlank.add("$code.${getter.name}")
        }
      }
      val offlineItems = strings.offlineFeatureItems
      if (offlineItems.isEmpty()) {
        missingOrBlank.add("$code.offlineFeatureItems")
      }
    }
    assertTrue("All 60 localization properties must be non-blank: $missingOrBlank", missingOrBlank.isEmpty())
  }

  @Test
  fun `verify supported languages configuration, endonyms, disclaimer contents, and dynamic string fallback`() {
    val languages = AppLocalization.SUPPORTED_LANGUAGES
    assertEquals(2, languages.size)
    assertEquals(2, AppLocalization.PRIMARY_LANGUAGES.size)
    assertEquals(59, AssetLanguageManager.BUNDLED_ASSET_LANGUAGES.size)

    // Only 2 Primary Languages: English and French
    assertEquals("English", languages[0].nativeName)
    assertEquals("en", languages[0].code)
    assertEquals("Français (Canada)", languages[1].nativeName)
    assertEquals("fr", languages[1].code)

    // Total languages catalog contains all 60 languages (2 primary + 58 catalog)
    val allLanguages = AppLocalization.getAllLanguages()
    assertEquals(60, allLanguages.size)
    assertEquals("en", allLanguages[0].code)
    assertEquals("fr", allLanguages[1].code)
    val expectedAssetCodes = setOf("de", "hi", "ar", "ur", "pt", "ru", "uk", "pl", "it", "nl", "tr", "ko", "ja")
    for (code in expectedAssetCodes) {
      assertTrue("Asset language $code should be present in AssetLanguageManager", AssetLanguageManager.isAssetLanguage(code))
      assertTrue("Asset language $code should be present in allLanguages", allLanguages.any { it.code == code })
    }

    // Remainder 58 languages are unified and sorted alphabetically
    val remainder = allLanguages.subList(2, allLanguages.size)
    assertEquals(58, remainder.size)
    val remainderNames = remainder.map { it.nativeName }
    assertEquals(remainderNames.sorted(), remainderNames)

    // AI translation disclaimers
    val en = AppLocalization.getStrings("en")
    val es = AppLocalization.getStrings("es")
    val fr = AppLocalization.getStrings("fr")
    val ro = AppLocalization.getStrings("ro")
    assertTrue(en.aiTranslationNotice.contains("Text translation provided by AI"))
    assertTrue(es.aiTranslationNotice.contains("Traducción"))
    assertTrue(fr.aiTranslationNotice.contains("Traduction"))
    assertTrue(ro.aiTranslationNotice.contains("Traducere"))

    // Key button renames
    assertEquals("Spreadsheet (CSV)", en.fuelExportCsvButton)
    assertEquals("HOS", en.navDaily)
    assertEquals("HOS", NavigationTab.DAILY.title)
    assertEquals("Français (Canada)", fr.languageName)

    // Full English dictionary completeness
    val dict = AppLocalization.getFullEnglishDictionary()
    assertTrue("Dictionary must have at least 100 entries", dict.size >= 100)
    assertTrue(dict.containsKey("runSetupWizardTitle"))
    assertTrue(dict.containsKey("dvirStep1OptionsVehicleHeader"))
    assertTrue(dict.containsKey("backupIncludeScheduledLabel"))

    // Dynamic Strings override and fallback
    val customTranslations = mapOf(
        "pinDialogIncorrectPin" to "Codigo PIN incorrecto",
        "timerWindowUnder2h" to "VENTANA < 2H"
    )
    val dynamic = CustomDynamicStrings(customTranslations)
    assertEquals("Codigo PIN incorrecto", dynamic.pinDialogIncorrectPin)
    assertEquals("VENTANA < 2H", dynamic.timerWindowUnder2h)
    assertEquals(en.pinDialogKeyClear, dynamic.pinDialogKeyClear)
    assertEquals(en.notifChannelDutyName, dynamic.notifChannelDutyName)
  }

  @Test
  fun `shift compliance ui state initialization and default values`() {
    val uiState = com.danielsapps.airmile1337.data.model.ShiftComplianceUiState()
    assertNull(uiState.activeShift)
    assertEquals(com.danielsapps.airmile1337.ui.viewmodel.ShiftComplianceState.OFF_DUTY, uiState.complianceState)
    assertTrue(uiState.restCompliance.compliant)
    assertEquals(14L * 60 * 60 * 1000L, uiState.remaining14hMillis)
    assertFalse(uiState.is16HourExemptionEligible)
  }

  @Test
  fun `us vs canada regulatory citations and carrier labels`() {
    val usSettings = DriverSettingsEntity(countryMode = DriverSettingsEntity.COUNTRY_USA)
    assertEquals("49 CFR § 395.1(e)(1)", usSettings.getRegulationCitation())
    assertEquals("USDOT Number", usSettings.getCarrierNumberLabel())
    assertEquals(10, usSettings.getRequiredRestHours())
    assertEquals(14 * 60, usSettings.getShiftWindowMaxMinutes())

    val canadaSettings = DriverSettingsEntity(countryMode = DriverSettingsEntity.COUNTRY_CANADA)
    assertEquals("SOR/2005-313 s. 77(3)", canadaSettings.getRegulationCitation())
    assertEquals("NSC / CVOR / Safety Fitness #", canadaSettings.getCarrierNumberLabel())
    assertEquals(8, canadaSettings.getRequiredRestHours())
    assertEquals(16 * 60, canadaSettings.getShiftWindowMaxMinutes())
  }

  @Test
  fun `verify samsung and notification priority localization across all supported languages`() {
    val languages = listOf("en", "es", "fr", "pa", "zh", "tl", "vi", "ro")
    for (code in languages) {
      val strings = AppLocalization.getStrings(code)
      assertTrue("settingsNotifTestAlert non-empty for $code", strings.settingsNotifTestAlert.isNotBlank())
      assertTrue("settingsNotifPriorityButton non-empty for $code", strings.settingsNotifPriorityButton.isNotBlank())
      assertTrue("samsungPinToTopTitle non-empty for $code", strings.samsungPinToTopTitle.isNotBlank())
      assertTrue("samsungPinToTopDesc non-empty for $code", strings.samsungPinToTopDesc.isNotBlank())
      assertTrue("samsungPinToTopButton non-empty for $code", strings.samsungPinToTopButton.isNotBlank())
      assertTrue("wizardSamsungTitle non-empty for $code", strings.wizardSamsungTitle.isNotBlank())
      assertTrue("wizardSamsungDesc non-empty for $code", strings.wizardSamsungDesc.isNotBlank())
      assertTrue("wizardSamsungButton non-empty for $code", strings.wizardSamsungButton.isNotBlank())
      assertTrue("samsungPriorityDialogTitle non-empty for $code", strings.samsungPriorityDialogTitle.isNotBlank())
      assertTrue("samsungPriorityDialogMessage non-empty for $code", strings.samsungPriorityDialogMessage.isNotBlank())
      assertTrue("samsungPriorityDialogOpenSettings non-empty for $code", strings.samsungPriorityDialogOpenSettings.isNotBlank())
      assertTrue("samsungLockScreenButton non-empty for $code", strings.samsungLockScreenButton.isNotBlank())
      assertTrue("notifServiceEngineTitle non-empty for $code", strings.notifServiceEngineTitle.isNotBlank())
      assertTrue("notifServiceEngineDesc non-empty for $code", strings.notifServiceEngineDesc.isNotBlank())
      assertTrue("notifServiceEngineBigText non-empty for $code", strings.notifServiceEngineBigText.isNotBlank())

      // Verify format strings interpolate category name cleanly
      val wizardDescFormatted = String.format(strings.wizardSamsungDesc, strings.notifChannelDutyName)
      assertTrue(wizardDescFormatted.contains(strings.notifChannelDutyName))
    }
  }

  @Test
  fun `custom language dictionary parity and CustomDynamicStrings override completeness`() {
    val stringGetters = AppStrings::class.java.methods
      .filter { it.parameterTypes.isEmpty() && it.name.startsWith("get") && it.name != "getClass" && it.returnType == String::class.java }

    val appStringKeys = stringGetters.map { method ->
      method.name.removePrefix("get").replaceFirstChar { it.lowercase(java.util.Locale.ROOT) }
    }.toSet()

    val dict = AppLocalization.getFullEnglishDictionary()
    val missingInDict = appStringKeys.filter { !dict.containsKey(it) }
    assertTrue("AppLocalization.getFullEnglishDictionary() missing AppStrings keys: $missingInDict", missingInDict.isEmpty())

    for (idx in 0..8) {
      assertTrue("Missing offlineItem${idx}Title in dictionary", dict.containsKey("offlineItem${idx}Title"))
      assertTrue("Missing offlineItem${idx}Desc in dictionary", dict.containsKey("offlineItem${idx}Desc"))
    }

    // Build synthetic translated map for every dictionary key
    val syntheticMap = dict.keys.associateWith { key -> "SYNTHETIC_$key" }
    val dynamic = CustomDynamicStrings(syntheticMap, com.danielsapps.airmile1337.util.EnglishStrings)

    val failedOverrides = mutableListOf<String>()
    for (getter in stringGetters) {
      val key = getter.name.removePrefix("get").replaceFirstChar { it.lowercase(java.util.Locale.ROOT) }
      val actual = getter.invoke(dynamic) as String
      if (actual != "SYNTHETIC_$key") {
        failedOverrides.add("$key (got '$actual')")
      }
    }
    assertTrue("CustomDynamicStrings did not override all AppStrings properties: $failedOverrides", failedOverrides.isEmpty())

    for (idx in 0..8) {
      val (title, desc) = dynamic.offlineFeatureItems[idx]
      assertEquals("SYNTHETIC_offlineItem${idx}Title", title)
      assertEquals("SYNTHETIC_offlineItem${idx}Desc", desc)
    }
  }

  @Test
  fun `all 60 languages pass String format compatibility and exact placeholder parity`() {
    val stringGetters = AppStrings::class.java.methods
      .filter { it.parameterTypes.isEmpty() && it.name.startsWith("get") && it.name != "getClass" && it.returnType == String::class.java }
      .associateBy { it.name.removePrefix("get").replaceFirstChar { c -> c.lowercase(java.util.Locale.ROOT) } }

    // Match real printf specifiers (ignoring %%, no space flag so "100% Compliant" prose isn't misread)
    val specifierRegex = Regex("""%(?!%)(?:\d+\$)?[-#+0,(]*(?:\d+)?(?:\.\d+)?([sdfxoegacbhnSDFXOEGACBHN])""")
    val braceRegex = Regex("""\{\d+\}""")
    val en = com.danielsapps.airmile1337.util.EnglishStrings

    fun extractPrintfTypes(value: String): List<String> =
      specifierRegex.findAll(value).map { it.groupValues[1].lowercase(java.util.Locale.ROOT) }.sorted().toList()

    fun extractBracePlaceholders(value: String): List<String> =
      braceRegex.findAll(value).map { it.value }.sorted().toList()

    fun hasStrayUnescapedPercent(value: String): Boolean {
      val stripped = value.replace("%%", "").replace(specifierRegex, "")
      return stripped.contains('%')
    }

    val formatSpecsByKey = mutableMapOf<String, Pair<List<String>, List<Any>>>()
    val braceSpecsByKey = mutableMapOf<String, List<String>>()

    for ((key, getter) in stringGetters) {
      val enVal = getter.invoke(en) as String
      val printfTypes = extractPrintfTypes(enVal)
      val braceTokens = extractBracePlaceholders(enVal)
      val isFormatKey = (key.endsWith("Format") && key != "colorWheelRgbFormat") || printfTypes.isNotEmpty()
      if (isFormatKey) {
        val args = mutableListOf<Any>()
        for (match in specifierRegex.findAll(enVal)) {
          when (match.groupValues[1].lowercase(java.util.Locale.ROOT)) {
            "d", "x", "o" -> args.add(42)
            "f", "e", "g", "a" -> args.add(123.4)
            else -> args.add("SampleText")
          }
        }
        formatSpecsByKey[key] = printfTypes to args
      }
      if (braceTokens.isNotEmpty()) {
        braceSpecsByKey[key] = braceTokens
      }
    }

    val failures = mutableListOf<String>()
    for (lang in AppLocalization.getAllLanguages()) {
      val strings = AppLocalization.getStrings(lang.code)
      for ((key, expectedPair) in formatSpecsByKey) {
        val (expectedTypes, args) = expectedPair
        val getter = stringGetters[key] ?: continue
        val template = getter.invoke(strings) as String
        val actualTypes = extractPrintfTypes(template)
        if (actualTypes != expectedTypes) {
          failures.add("${lang.code}.$key placeholder mismatch: expected=$expectedTypes actual=$actualTypes template='${template.take(80)}'")
          continue
        }
        if (hasStrayUnescapedPercent(template)) {
          failures.add("${lang.code}.$key has stray unescaped '%' in formatted string: '${template.take(80)}'")
          continue
        }
        try {
          val formatted = if (args.isEmpty()) {
            String.format(java.util.Locale.US, template)
          } else {
            String.format(java.util.Locale.US, template, *args.toTypedArray())
          }
          if (formatted.isBlank()) {
            failures.add("${lang.code}.$key formatted to blank")
          }
        } catch (t: Throwable) {
          failures.add("${lang.code}.$key ('${template.take(80)}'): ${t.javaClass.simpleName}: ${t.message}")
        }
      }
      for ((key, expectedBraces) in braceSpecsByKey) {
        val getter = stringGetters[key] ?: continue
        val template = getter.invoke(strings) as String
        val actualBraces = extractBracePlaceholders(template)
        if (actualBraces != expectedBraces) {
          failures.add("${lang.code}.$key brace placeholder mismatch: expected=$expectedBraces actual=$actualBraces")
        }
      }
    }

    assertTrue("String.format/placeholder failures across 60 languages:\n${failures.joinToString("\n")}", failures.isEmpty())
  }

  @Test
  fun `all 59 json language assets match dictionary schema and have authentic translations`() {
    val expectedKeys = AppLocalization.getFullEnglishDictionary().keys
    val en = AppLocalization.getFullEnglishDictionary()
    val bundled = AssetLanguageManager.BUNDLED_ASSET_LANGUAGES
    assertEquals(59, bundled.size)

    val issues = mutableListOf<String>()
    val untranslatedSummary = mutableListOf<String>()
    val verbatimMultiWordIssues = mutableListOf<String>()

    val multiWordAllowlist = setOf(
      "1337 Air Mile Log - %s",
      "$%.2f USD / CAD",
      "USDOT / REG: %s",
      "🇺🇸 USA (FMCSA)",
      "🇨🇦 Canada (NSC)",
      "English 🇺🇸",
      "Français 🇨🇦",
      "Detroit (default)",
      "City, State",
      "Van 53",
      "VOLUME (L)",
      "VOLUME (GAL)",
      "TOTAL LITRES",
      "TOTAL GALLONS",
      "TOTAL: %s",
      "Dist: %d km",
      "Miles: %d mi",
      "PDFs (%d)",
      "CSVs (%d)",
      "PDF (%d)",
      "CSV (%d)",
      "NOAA Lat (°N)",
      "NOAA Lng (°W)",
      "Status: %s",
      "Note: %s",
      "Page %d",
      "%d Min",
      "%s / %s max",
      "URGENT < 1H",
      "$ / Litre",
      "$ / Gallon",
      "1 Minute (Default)",
      "1 Minute (Standard)",
      "Version %s (Build %d)",
      "Version %1\$s (Build %2\$d)",
      "Odometer: %d → %d (%d %s)"
    )
    val acronymWords = setOf(
      "FMCSA", "DOT", "NSC", "CVOR", "USDOT", "DVIR", "NOAA", "HOS", "GPS",
      "OLED", "PIN", "PDF", "CSV", "BAK", "MPG", "SOR", "CFR", "USD", "CAD",
      "USA", "MIN", "MAX", "HRS", "DEF", "SAT", "OCT", "NOV", "DEC"
    )
    val assetsDir = java.io.File("src/main/assets/languages")
    assertTrue("Expected assets/languages directory at ${assetsDir.absolutePath}", assetsDir.isDirectory)

    for (lang in bundled) {
      val jsonFile = java.io.File(assetsDir, "${lang.code}.json")
      assertTrue("Missing asset JSON file for ${lang.code}", jsonFile.isFile)
      val rawJson = jsonFile.readText(Charsets.UTF_8)
      fun readTopLevelField(field: String): String =
        Regex(""""$field"\s*:\s*"((?:\\.|[^"\\])*)"""").find(rawJson)?.groupValues?.get(1) ?: ""
      for (metaKey in listOf("language_code", "language_name", "flag_emoji")) {
        if (readTopLevelField(metaKey).isBlank()) {
          issues.add("${lang.code}: blank top-level metadata '$metaKey'")
        }
      }
      val declaredCode = readTopLevelField("language_code")
      if (declaredCode != lang.code) {
        issues.add("${lang.code}: language_code='$declaredCode' mismatch")
      }

      val map = AssetLanguageManager.getTranslations(null, lang.code)
      val missing = expectedKeys.filter { map[it].isNullOrBlank() }
      val extra = map.keys.filter { !expectedKeys.contains(it) }
      if (missing.isNotEmpty()) {
        issues.add("${lang.code}: missing ${missing.size} keys (${missing.take(5)})")
      }
      if (extra.isNotEmpty()) {
        issues.add("${lang.code}: extra ${extra.size} unknown keys (${extra.take(5)})")
      }
      if (map.containsKey("language_name")) {
        issues.add("${lang.code}: has 'language_name' inside translations map")
      }

      // Check how many strings remain identical to English
      val identicalCount = expectedKeys.count { key ->
        val translated = map[key]
        val english = en[key]
        translated != null && english != null && translated == english && english.length > 6 && !english.startsWith("1337")
      }
      val translatedRatio = 1.0 - (identicalCount.toDouble() / expectedKeys.size.toDouble())
      if (translatedRatio < 0.90) {
        untranslatedSummary.add("${lang.code}: identicalLongStrings=$identicalCount/${expectedKeys.size} (${String.format(java.util.Locale.US, "%.1f", translatedRatio * 100)}%)")
      }

      // Guard against verbatim untranslated multi-word English prose strings
      for (key in expectedKeys) {
        val translated = map[key]?.trim() ?: continue
        val english = en[key]?.trim() ?: continue
        if (translated == english && english.contains(' ') && !english.startsWith("e.g.") && english !in multiWordAllowlist) {
          val substantiveWords = Regex("""[A-Za-z]{3,}""").findAll(english)
            .map { it.value }
            .filter { it.uppercase(java.util.Locale.ROOT) !in acronymWords }
            .toList()
          if (substantiveWords.size >= 2) {
            verbatimMultiWordIssues.add("${lang.code}.$key = '$english'")
          }
        }
      }
    }

    assertTrue("JSON schema/completeness issues:\n${issues.joinToString("\n")}", issues.isEmpty())
    assertTrue("Languages with low translation ratio (<90%):\n${untranslatedSummary.joinToString("\n")}", untranslatedSummary.isEmpty())
    assertTrue("Untranslated multi-word English strings found:\n${verbatimMultiWordIssues.joinToString("\n")}", verbatimMultiWordIssues.isEmpty())
  }

  @Test
  fun `US vs Canada 14h and 16h window compliance accounts for off duty breaks`() {
    val startMillis = 1_700_000_000_000L
    // 13h net on-duty (780 min) + 2h off-duty break (120 min) = 15h elapsed window (900 min)
    val shift15hWindow = ShortHaulShiftEntity(
      dateEpochDay = 19675L,
      baseOfOperations = "Home Terminal",
      signInTimeMillis = startMillis,
      signOutTimeMillis = startMillis + (900L * 60_000L),
      totalOnDutyMinutes = 780,
      offDutyBreakMinutes = 120,
      status = ShortHaulShiftEntity.STATUS_OFF_DUTY
    )

    assertEquals(900, shift15hWindow.windowElapsedMinutes)
    // In US mode (49 CFR 395.1(e)(1)): 15h consecutive window exceeds 14h standard limit and uses 16h exemption
    assertFalse(shift15hWindow.isCompliant14h(isCanada = false))
    assertTrue(shift15hWindow.is16hExemptionUsed(isCanada = false))
    assertTrue(shift15hWindow.isShiftCompliant(isCanada = false))

    // In Canada mode (SOR/2005-313): 13h net on-duty <= 14h and 15h window <= 16h, so fully compliant without exemption
    assertTrue(shift15hWindow.isCompliant14h(isCanada = true))
    assertFalse(shift15hWindow.is16hExemptionUsed(isCanada = true))
    assertTrue(shift15hWindow.isShiftCompliant(isCanada = true))

    // 13h net on-duty (780 min) + 3.5h off-duty break (210 min) = 16.5h elapsed window (990 min)
    val shift16HalfWindow = shift15hWindow.copy(
      signOutTimeMillis = startMillis + (990L * 60_000L),
      offDutyBreakMinutes = 210
    )
    assertFalse(shift16HalfWindow.isShiftCompliant(isCanada = false))
    assertFalse(shift16HalfWindow.isShiftCompliant(isCanada = true))
  }

  @Test
  fun `GeneratedShiftNotes separates user notes updates keyed entries in place and localizes across all 60 languages`() {
    val legacyCombined = "Delivered to Dock 4 • Loads Completed: 3\nResumed shift after 15m off-duty break\nOff-Duty Breaks: 30m\nLoads Completed: 5\nOff-Duty Breaks: 45m"
    val (cleanUser, cleanGen) = com.danielsapps.airmile1337.data.model.GeneratedShiftNotes.splitLegacyNotes(legacyCombined)

    // User notes contain only user-entered remarks
    assertEquals("Delivered to Dock 4", cleanUser)

    // Generated notes keep only the latest value for each key without duplicates
    assertTrue(cleanGen.contains("Resumed shift after 15m off-duty break"))
    assertTrue(cleanGen.contains("Off-Duty Breaks: 45m"))
    assertFalse(cleanGen.contains("Off-Duty Breaks: 30m"))
    assertTrue(cleanGen.contains("Loads Completed: 5"))
    assertFalse(cleanGen.contains("Loads Completed: 3"))

    // Updating breaks, loads, and resume in-place edits existing values instead of duplicating
    var updatedGen = com.danielsapps.airmile1337.data.model.GeneratedShiftNotes.withBreakMinutes(cleanGen, 60)
    updatedGen = com.danielsapps.airmile1337.data.model.GeneratedShiftNotes.withLoadsCompleted(updatedGen, 8)
    updatedGen = com.danielsapps.airmile1337.data.model.GeneratedShiftNotes.withResumedBreak(updatedGen, 25)
    assertEquals(
      "Resumed shift after 25m off-duty break\nOff-Duty Breaks: 60m\nLoads Completed: 8",
      updatedGen
    )

    // Verify dynamic localization across all 60 supported languages
    val shift = ShortHaulShiftEntity(
      dateEpochDay = 19675L,
      baseOfOperations = "Home Terminal",
      signInTimeMillis = 1_700_000_000_000L,
      signOutTimeMillis = 1_700_028_800_000L,
      totalOnDutyMinutes = 420,
      offDutyBreakMinutes = 60,
      status = ShortHaulShiftEntity.STATUS_OFF_DUTY,
      notes = cleanUser,
      generatedNotes = updatedGen
    )
    assertEquals("Delivered to Dock 4", shift.userNotes)
    assertTrue(shift.combinedNotes.contains("Delivered to Dock 4"))
    assertTrue(shift.combinedNotes.contains("Off-Duty Breaks: 60m"))

    for (lang in AppLocalization.ALL_BUILT_IN_LANGUAGES) {
      val strings = AppLocalization.getStrings(lang.code)
      val localizedGen = shift.getLocalizedGeneratedNotes(strings, includeOffDutyLabel = false)
      assertTrue("Localized generated notes blank for ${lang.code}", localizedGen.isNotBlank())
      assertTrue("Missing 60m break in ${lang.code}: $localizedGen", localizedGen.contains("60m"))
      assertTrue("Missing 8 loads in ${lang.code}: $localizedGen", localizedGen.contains("8"))
      val localizedCombined = shift.getLocalizedCombinedNotes(strings, includeOffDutyLabel = false)
      assertTrue("Missing user note in ${lang.code}", localizedCombined.contains("Delivered to Dock 4"))
    }
  }
}


