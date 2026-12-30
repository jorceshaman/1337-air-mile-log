package com.danielsapps.airmile1337.ui.screens

import android.location.Geocoder
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MergeType
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Tune
import android.widget.Toast
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import com.danielsapps.airmile1337.ui.components.AppInfoFooter
import com.danielsapps.airmile1337.ui.components.LanguageSelectionDialog
import com.danielsapps.airmile1337.ui.components.ProfilePinDialog
import com.danielsapps.airmile1337.ui.components.ProfileSwitcherDialog
import com.danielsapps.airmile1337.ui.components.ProfileMergeDialog
import com.danielsapps.airmile1337.ui.components.CreateProfileDialog
import com.danielsapps.airmile1337.ui.components.FirstLaunchSetupWizardDialog
import com.danielsapps.airmile1337.util.AppLocalization
import com.danielsapps.airmile1337.util.DutyNotificationHelper
import com.danielsapps.airmile1337.util.BackupStorageHelper
import com.danielsapps.airmile1337.ui.components.SamsungPriorityGuidanceDialog
import java.util.Locale
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.danielsapps.airmile1337.ui.components.ColorWheelPickerDialog
import com.danielsapps.airmile1337.ui.theme.CustomThemePalette
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.model.CarrierProfile
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.BlueTransit
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.theme.ViolationRed
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel
import com.danielsapps.airmile1337.util.SunTimesCalculator
import com.danielsapps.airmile1337.util.TerminalPresets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ShortHaulViewModel,
    modifier: Modifier = Modifier,
    onOpenDotInspection: (() -> Unit)? = null
) {
    val currentSettings by viewModel.driverSettings.collectAsState()
    val activeShift by viewModel.activeShift.collectAsState()

    var showDotInspectionScreen by remember { mutableStateOf(false) }

    if (showDotInspectionScreen) {
        BackHandler { showDotInspectionScreen = false }
        DotInspectionScreen(
            viewModel = viewModel,
            onNavigateBack = { showDotInspectionScreen = false },
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var selectedSettingsTabIndex by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(selectedSettingsTabIndex) {
        if (selectedSettingsTabIndex > 3) selectedSettingsTabIndex = 0
    }

    val allProfiles by viewModel.allDriverProfiles.collectAsState()
    val activeProfileId by viewModel.activeProfileId.collectAsState()

    var showProfileSwitcherDialog by remember { mutableStateOf(false) }
    var showProfileMergeDialog by remember { mutableStateOf(false) }
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var showEditPinDialog by remember { mutableStateOf(false) }
    var showVerifyCurrentPinForAction by remember { mutableStateOf<String?>(null) } // "CHANGE" or "CLEAR"
    var profileToDelete by remember { mutableStateOf<DriverSettingsEntity?>(null) }
    var pinPromptForSwitchTarget by remember { mutableStateOf<DriverSettingsEntity?>(null) }

    var driverName by remember(currentSettings.id) { mutableStateOf(currentSettings.driverName) }
    var carrierName by remember(currentSettings.id) { mutableStateOf(currentSettings.carrierName) }
    var usdotNumber by remember(currentSettings.id) { mutableStateOf(currentSettings.usdotNumber) }
    var baseOfOperations by remember(currentSettings.id) { mutableStateOf(currentSettings.defaultBaseOfOperations) }
    var defaultTruck by remember(currentSettings.id) { mutableStateOf(currentSettings.defaultTruckNumber) }
    var defaultTrailer by remember(currentSettings.id) { mutableStateOf(currentSettings.defaultTrailerNumber) }
    var enableLoadCounter by remember(currentSettings.id) { mutableStateOf(currentSettings.enableLoadCounter) }

    // Synchronize local edit fields when database emissions arrive or carrier profiles switch
    LaunchedEffect(currentSettings.defaultTruckNumber, currentSettings.defaultTrailerNumber) {
        defaultTruck = currentSettings.defaultTruckNumber
        defaultTrailer = currentSettings.defaultTrailerNumber
    }
    LaunchedEffect(currentSettings.driverName, currentSettings.carrierName, currentSettings.usdotNumber, currentSettings.defaultBaseOfOperations) {
        driverName = currentSettings.driverName
        carrierName = currentSettings.carrierName
        usdotNumber = currentSettings.usdotNumber
        baseOfOperations = currentSettings.defaultBaseOfOperations
    }

    var showGeofencePrivacyDialog by remember { mutableStateOf(false) }
    var showBackgroundPermissionRationale by remember { mutableStateOf(false) }
    var showSetupWizardDialog by remember { mutableStateOf(false) }

    val backgroundLocationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.updateDriverSettings(currentSettings.copy(geofencingEnabled = isGranted))
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            showBackgroundPermissionRationale = true
        } else {
            viewModel.updateDriverSettings(currentSettings.copy(geofencingEnabled = false))
        }
    }
    var selectedThemeMode by remember(currentSettings.id) { mutableStateOf(currentSettings.themeMode) }
    var terminalLatitude by remember(currentSettings.id) { mutableStateOf(String.format(Locale.US, "%.5f", currentSettings.terminalLatitude)) }
    var terminalLongitude by remember(currentSettings.id) { mutableStateOf(String.format(Locale.US, "%.5f", currentSettings.terminalLongitude)) }
    var noaaLatitude by remember(currentSettings.id) { mutableStateOf(String.format(Locale.US, "%.5f", currentSettings.noaaLatitude)) }
    var noaaLongitude by remember(currentSettings.id) { mutableStateOf(String.format(Locale.US, "%.5f", currentSettings.noaaLongitude)) }
    var selectedSolarPresetName by remember(currentSettings.id) { mutableStateOf(currentSettings.selectedPresetName) }
    var lastStoredTerminalAddress by remember(currentSettings.id) { mutableStateOf(currentSettings.defaultBaseOfOperations) }
    var showPayTabState by remember(currentSettings.id) { mutableStateOf(currentSettings.showPayTab) }
    var showFuelTabState by remember(currentSettings.id) { mutableStateOf(currentSettings.showFuelTab) }
    var showDvirTabState by remember(currentSettings.id) { mutableStateOf(currentSettings.showDvirTab) }
    var persistentNotificationEnabled by remember(currentSettings.id) { mutableStateOf(currentSettings.persistentNotificationEnabled) }
    var persistentNotificationIntervalMinutes by remember(currentSettings.id) { mutableIntStateOf(currentSettings.persistentNotificationIntervalMinutes.coerceIn(1, 60)) }
    var persistentNotificationIntervalInput by remember(currentSettings.id) {
        mutableStateOf(currentSettings.persistentNotificationIntervalMinutes.coerceIn(1, 60).toString())
    }
    var geofenceLayer1IntervalInput by remember(currentSettings.id) {
        mutableStateOf(currentSettings.geofencePingIntervalLayer1Minutes.coerceIn(1, 60).toString())
    }
    var geofenceLayer2IntervalInput by remember(currentSettings.id) {
        mutableStateOf(currentSettings.geofencePingIntervalLayer2Minutes.coerceIn(1, 60).toString())
    }
    var geofenceLayer3IntervalInput by remember(currentSettings.id) {
        mutableStateOf(currentSettings.geofencePingIntervalLayer3Minutes.coerceIn(1, 60).toString())
    }
    var geofenceLayer4IntervalInput by remember(currentSettings.id) {
        mutableStateOf(currentSettings.geofencePingIntervalLayer4Minutes.coerceIn(1, 60).toString())
    }
    var autoDayThemeTargetState by remember(currentSettings.id) { mutableStateOf(currentSettings.autoDayThemeTarget) }
    var autoNightThemeTargetState by remember(currentSettings.id) { mutableStateOf(currentSettings.autoNightThemeTarget) }
    var customThemeSyncDayNightState by remember(currentSettings.id) { mutableStateOf(currentSettings.customThemeSyncDayNight) }
    var customDayPaletteState by remember(currentSettings.id) { mutableStateOf(currentSettings.getCustomDayPalette()) }
    var customNightPaletteState by remember(currentSettings.id) { mutableStateOf(currentSettings.getCustomNightPalette()) }

    LaunchedEffect(currentSettings.id, currentSettings.persistentNotificationIntervalMinutes) {
        val clamped = currentSettings.persistentNotificationIntervalMinutes.coerceIn(1, 60)
        persistentNotificationIntervalMinutes = clamped
        persistentNotificationIntervalInput = clamped.toString()
    }
    LaunchedEffect(currentSettings.id, currentSettings.geofencePingIntervalLayer1Minutes) {
        geofenceLayer1IntervalInput = currentSettings.geofencePingIntervalLayer1Minutes.coerceIn(1, 60).toString()
    }
    LaunchedEffect(currentSettings.id, currentSettings.geofencePingIntervalLayer2Minutes) {
        geofenceLayer2IntervalInput = currentSettings.geofencePingIntervalLayer2Minutes.coerceIn(1, 60).toString()
    }
    LaunchedEffect(currentSettings.id, currentSettings.geofencePingIntervalLayer3Minutes) {
        geofenceLayer3IntervalInput = currentSettings.geofencePingIntervalLayer3Minutes.coerceIn(1, 60).toString()
    }
    LaunchedEffect(currentSettings.id, currentSettings.geofencePingIntervalLayer4Minutes) {
        geofenceLayer4IntervalInput = currentSettings.geofencePingIntervalLayer4Minutes.coerceIn(1, 60).toString()
    }

    LaunchedEffect(
        currentSettings.themeMode,
        currentSettings.terminalLatitude,
        currentSettings.terminalLongitude,
        currentSettings.noaaLatitude,
        currentSettings.noaaLongitude,
        currentSettings.selectedPresetName,
        currentSettings.defaultBaseOfOperations,
        currentSettings.showPayTab,
        currentSettings.showFuelTab,
        currentSettings.showDvirTab,
        currentSettings.persistentNotificationEnabled,
        currentSettings.autoDayThemeTarget,
        currentSettings.autoNightThemeTarget,
        currentSettings.customThemeSyncDayNight,
        currentSettings.customDayColorsJson,
        currentSettings.customNightColorsJson,
        currentSettings.enableLoadCounter
    ) {
        if (selectedThemeMode != DriverSettingsEntity.THEME_AUTO_SUN || currentSettings.themeMode == DriverSettingsEntity.THEME_AUTO_SUN) {
            selectedThemeMode = currentSettings.themeMode
        }
        terminalLatitude = String.format(Locale.US, "%.5f", currentSettings.terminalLatitude)
        terminalLongitude = String.format(Locale.US, "%.5f", currentSettings.terminalLongitude)
        noaaLatitude = String.format(Locale.US, "%.5f", currentSettings.noaaLatitude)
        noaaLongitude = String.format(Locale.US, "%.5f", currentSettings.noaaLongitude)
        selectedSolarPresetName = currentSettings.selectedPresetName
        lastStoredTerminalAddress = currentSettings.defaultBaseOfOperations
        showPayTabState = currentSettings.showPayTab
        showFuelTabState = currentSettings.showFuelTab
        showDvirTabState = currentSettings.showDvirTab
        persistentNotificationEnabled = currentSettings.persistentNotificationEnabled
        autoDayThemeTargetState = currentSettings.autoDayThemeTarget
        autoNightThemeTargetState = currentSettings.autoNightThemeTarget
        customThemeSyncDayNightState = currentSettings.customThemeSyncDayNight
        customDayPaletteState = currentSettings.getCustomDayPalette()
        customNightPaletteState = currentSettings.getCustomNightPalette()
        enableLoadCounter = currentSettings.enableLoadCounter
    }
    var customThemeTabSelected by remember { mutableIntStateOf(0) }
    var themeColorCustomizerExpanded by remember { mutableStateOf(false) }
    var activeEditColorKey by remember { mutableStateOf<String?>(null) }
    var activeEditColorLabel by remember { mutableStateOf("") }
    var activeEditColorInitialHex by remember { mutableStateOf("") }
    var activeEditColorDefaultHex by remember { mutableStateOf("") }
    var activeEditColorIsDay by remember { mutableStateOf(true) }

    // Trailer list management state
    var newTrailerInput by remember { mutableStateOf("") }

    // Multi-Carrier dialog state
    var showAddCarrierDialog by remember { mutableStateOf(false) }
    var carrierForEdit by remember { mutableStateOf<CarrierProfile?>(null) }
    var newCarrierName by remember { mutableStateOf("") }
    var newCarrierUsdot by remember { mutableStateOf("") }
    var newCarrierBase by remember { mutableStateOf("") }

    var geocodeStatusMessage by remember { mutableStateOf<String?>(null) }
    var saveSuccessMessage by remember { mutableStateOf<String?>(null) }

    val currentNoaaLat = noaaLatitude.toDoubleOrNull() ?: currentSettings.noaaLatitude
    val currentNoaaLng = noaaLongitude.toDoubleOrNull() ?: currentSettings.noaaLongitude
    val sunTimes = remember(currentNoaaLat, currentNoaaLng) {
        SunTimesCalculator.calculate(currentNoaaLat, currentNoaaLng)
    }

    val freightHubPresets = remember { TerminalPresets.ALL }

    // Check if current coordinates match a known preset
    val matchedPreset = remember(currentNoaaLat, currentNoaaLng) {
        freightHubPresets.find {
            Math.abs(it.lat - currentNoaaLat) < 0.005 && Math.abs(it.lng - currentNoaaLng) < 0.005
        }
    }
    val isHomeTerminalThemeSelected = selectedSolarPresetName.equals("Home Terminal", ignoreCase = true)
    val isCustomPreset = !isHomeTerminalThemeSelected && matchedPreset == null

    val parsedTermLat = terminalLatitude.toDoubleOrNull()
    val parsedTermLng = terminalLongitude.toDoubleOrNull()
    val isTerminalCoordsStored = baseOfOperations.isNotBlank() &&
        parsedTermLat != null && parsedTermLat != 0.0 &&
        parsedTermLng != null && parsedTermLng != 0.0 &&
        baseOfOperations.trim().equals(lastStoredTerminalAddress.trim(), ignoreCase = true)

    val carrierProfiles = remember(currentSettings.carrierProfilesJson, currentSettings.carrierName) {
        viewModel.getCarrierProfilesList()
    }

    val currentStrings = remember(currentSettings.appLanguage) {
        AppLocalization.getStrings(currentSettings.appLanguage)
    }

    val onSaveSettingsAction = {
        focusManager.clearFocus()
        val rawLat = terminalLatitude.toDoubleOrNull() ?: currentSettings.terminalLatitude
        val rawLng = terminalLongitude.toDoubleOrNull() ?: currentSettings.terminalLongitude
        val rawNLat = noaaLatitude.toDoubleOrNull() ?: currentSettings.noaaLatitude
        val rawNLng = noaaLongitude.toDoubleOrNull() ?: currentSettings.noaaLongitude

        val lat = Math.round(rawLat * 100000.0) / 100000.0
        val lng = Math.round(rawLng * 100000.0) / 100000.0
        val isHomeSelected = selectedSolarPresetName.equals("Home Terminal", ignoreCase = true)
        val nLat = if (isHomeSelected) lat else Math.round(rawNLat * 100000.0) / 100000.0
        val nLng = if (isHomeSelected) lng else Math.round(rawNLng * 100000.0) / 100000.0

        val trimmedBase = baseOfOperations.trim()
        val detectedZone = TerminalPresets.detectTimeZoneId(trimmedBase, lat, lng)
        val parsedNotifMinutes = persistentNotificationIntervalInput.toIntOrNull()?.coerceIn(1, 60)
            ?: currentSettings.persistentNotificationIntervalMinutes.coerceIn(1, 60)
        val parsedLayer1Minutes = geofenceLayer1IntervalInput.toIntOrNull()?.coerceIn(1, 60)
            ?: currentSettings.geofencePingIntervalLayer1Minutes.coerceIn(1, 60)
        val parsedLayer2Minutes = geofenceLayer2IntervalInput.toIntOrNull()?.coerceIn(1, 60)
            ?: currentSettings.geofencePingIntervalLayer2Minutes.coerceIn(1, 60)
        val parsedLayer3Minutes = geofenceLayer3IntervalInput.toIntOrNull()?.coerceIn(1, 60)
            ?: currentSettings.geofencePingIntervalLayer3Minutes.coerceIn(1, 60)
        val parsedLayer4Minutes = geofenceLayer4IntervalInput.toIntOrNull()?.coerceIn(1, 60)
            ?: currentSettings.geofencePingIntervalLayer4Minutes.coerceIn(1, 60)

        persistentNotificationIntervalMinutes = parsedNotifMinutes
        persistentNotificationIntervalInput = parsedNotifMinutes.toString()
        geofenceLayer1IntervalInput = parsedLayer1Minutes.toString()
        geofenceLayer2IntervalInput = parsedLayer2Minutes.toString()
        geofenceLayer3IntervalInput = parsedLayer3Minutes.toString()
        geofenceLayer4IntervalInput = parsedLayer4Minutes.toString()

        val activeCarrier = carrierProfiles.getOrNull(currentSettings.activeCarrierIndex)
        val trimmedCarrier = activeCarrier?.carrierName ?: carrierName.trim()
        val trimmedDot = activeCarrier?.usdotNumber ?: usdotNumber.trim()
        viewModel.updateDriverSettings(
            currentSettings.copy(
                driverName = driverName.trim(),
                carrierName = trimmedCarrier,
                usdotNumber = trimmedDot,
                defaultBaseOfOperations = trimmedBase,
                defaultTruckNumber = defaultTruck.trim(),
                defaultTrailerNumber = defaultTrailer.trim(),
                showPayTab = showPayTabState,
                showFuelTab = showFuelTabState,
                themeMode = selectedThemeMode,
                terminalLatitude = lat,
                terminalLongitude = lng,
                terminalTimeZoneId = detectedZone ?: currentSettings.terminalTimeZoneId,
                noaaLatitude = nLat,
                noaaLongitude = nLng,
                selectedPresetName = selectedSolarPresetName,
                persistentNotificationEnabled = persistentNotificationEnabled,
                persistentNotificationIntervalMinutes = parsedNotifMinutes,
                geofencePingIntervalLayer1Minutes = parsedLayer1Minutes,
                geofencePingIntervalLayer2Minutes = parsedLayer2Minutes,
                geofencePingIntervalLayer3Minutes = parsedLayer3Minutes,
                geofencePingIntervalLayer4Minutes = parsedLayer4Minutes,
                autoDayThemeTarget = autoDayThemeTargetState,
                autoNightThemeTarget = autoNightThemeTargetState,
                customThemeSyncDayNight = customThemeSyncDayNightState,
                customDayColorsJson = customDayPaletteState.toJson(),
                customNightColorsJson = customNightPaletteState.toJson(),
                enableLoadCounter = enableLoadCounter
            )
        )
        lastStoredTerminalAddress = trimmedBase
        saveSuccessMessage = currentStrings.settingsSavedFeedback
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onSaveSettingsAction,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = currentStrings.saveSettingsButton
                    )
                },
                text = {
                    Text(
                        text = currentStrings.saveSettingsButton,
                        fontWeight = FontWeight.Bold
                    )
                },
                containerColor = AmberSafety500,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("floating_save_settings_button")
            )
        }
    ) { scaffoldPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding)
        ) {
            // Settings Top Tabs: Split into 2 rows with 1 line of text each
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("settings_top_tab_row"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Row 1: Driver Info, Language (Tabs 0, 1)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val row1Tabs = listOf(
                        0 to currentStrings.settingsTabDriverInfo,
                        1 to currentStrings.settingsTabLanguage
                    )
                    row1Tabs.forEach { (index, tabTitle) ->
                        val isSelected = selectedSettingsTabIndex == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) AmberSafety500
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                )
                                .clickable { selectedSettingsTabIndex = index }
                                .padding(horizontal = 6.dp, vertical = 8.dp)
                                .testTag("settings_tab_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tabTitle,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    letterSpacing = (-0.2).sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Row 2: Theme, Features (Tabs 2, 3)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val row2Tabs = listOf(
                        2 to currentStrings.settingsTabTheme,
                        3 to currentStrings.settingsTabFeatures
                    )
                    row2Tabs.forEach { (index, tabTitle) ->
                        val isSelected = selectedSettingsTabIndex == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) AmberSafety500
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                )
                                .clickable { selectedSettingsTabIndex = index }
                                .padding(horizontal = 6.dp, vertical = 8.dp)
                                .testTag("settings_tab_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tabTitle,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    letterSpacing = (-0.2).sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // DOT / NSC Roadside Inspection Mode Launcher Card (Driver Info Tab)
                if (selectedSettingsTabIndex == 0) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dot_inspection_launch_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (currentSettings.isCanada()) currentStrings.nscRoadsideModeTitle else currentStrings.dotRoadsideModeTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = if (currentSettings.isCanada()) {
                                    currentStrings.settingsRoadsideDescCanada
                                } else {
                                    currentStrings.settingsRoadsideDescUs
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Button(
                                onClick = {
                                    if (onOpenDotInspection != null) {
                                        onOpenDotInspection()
                                    } else {
                                        showDotInspectionScreen = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("launch_dot_inspection_button"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (currentSettings.isCanada()) currentStrings.pullUpNscInspection else currentStrings.pullUpDotInspection,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }




        // DRIVER INFO TAB: Driver Profile, Carriers, Equipment Defaults, Trailers, and PIN/Profiles
        if (selectedSettingsTabIndex == 0) {
            // Guided Initial Setup Wizard Re-Run Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("run_setup_wizard_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, EmeraldOnDuty.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(EmeraldOnDuty.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = EmeraldOnDuty,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = currentStrings.runSetupWizardTitle.uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentStrings.runSetupWizardSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showSetupWizardDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("run_setup_wizard_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldOnDuty)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = EmeraldOnDuty,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currentStrings.runSetupWizardButton,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldOnDuty
                        )
                    }
                }
            }
            // Legally Required Compliance Profile (Driver Name & Motor Carrier Combined)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("legally_required_profile_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = currentStrings.legallyRequiredProfileTitle.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentStrings.legallyRequiredSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Section A: Driver Full Legal Name & Primary Terminal
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_profile_card"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = currentStrings.settingsDriverIdentityTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                        color = AmberSafety500
                    )

                    // 1st: Driver Full Legal Name
                    OutlinedTextField(
                        value = driverName,
                        onValueChange = {
                            driverName = it
                            saveSuccessMessage = null
                        },
                        label = { Text("${currentStrings.driverNameLabel} *") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_driver_name"),
                        singleLine = true
                    )

                    // 2nd: Primary Terminal Location
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (currentSettings.isCanada()) "${currentStrings.designatedHomeTerminal} *" else "${currentStrings.baseOfOperationsTitle} *",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        OutlinedTextField(
                            value = baseOfOperations,
                            onValueChange = {
                                baseOfOperations = it
                                saveSuccessMessage = null
                            },
                            placeholder = { Text(currentStrings.terminalAddressPlaceholder) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_base_of_operations"),
                            singleLine = false,
                            maxLines = 2
                        )
                        Text(
                            text = currentStrings.terminalReportingDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = terminalLatitude,
                                onValueChange = {
                                    terminalLatitude = it
                                    saveSuccessMessage = null
                                },
                                label = { Text(currentStrings.terminalLatLabel) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_terminal_latitude"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = terminalLongitude,
                                onValueChange = {
                                    terminalLongitude = it
                                    saveSuccessMessage = null
                                },
                                label = { Text(currentStrings.terminalLngLabel) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_terminal_longitude"),
                                singleLine = true
                            )
                        }

                        if (isTerminalCoordsStored) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EmeraldOnDuty.copy(alpha = 0.12f))
                                    .border(1.dp, EmeraldOnDuty.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("terminal_coords_stored_indicator")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldOnDuty,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = currentStrings.settingsTerminalCoordsStored,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldOnDuty
                                )
                            }
                        } else if (baseOfOperations.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AmberSafety500.copy(alpha = 0.12f))
                                    .border(1.dp, AmberSafety500.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("terminal_coords_not_stored_indicator")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = AmberSafety500,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = currentStrings.settingsTerminalCoordsChangedPrompt,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AmberSafety500
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (baseOfOperations.isNotBlank()) {
                                        coroutineScope.launch {
                                            try {
                                                val geocoder = Geocoder(context)
                                                val results: List<android.location.Address>? = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                                    suspendCancellableCoroutine { continuation ->
                                                        geocoder.getFromLocationName(baseOfOperations, 1, object : Geocoder.GeocodeListener {
                                                            override fun onGeocode(addresses: MutableList<android.location.Address>) {
                                                                if (continuation.isActive) continuation.resume(addresses)
                                                            }
                                                            override fun onError(errorMessage: String?) {
                                                                if (continuation.isActive) continuation.resume(null)
                                                            }
                                                        })
                                                    }
                                                } else {
                                                    withContext(Dispatchers.IO) {
                                                        @Suppress("DEPRECATION")
                                                        geocoder.getFromLocationName(baseOfOperations, 1)
                                                    }
                                                }
                                                if (!results.isNullOrEmpty()) {
                                                    val loc = results[0]
                                                    val roundedLat = Math.round(loc.latitude * 100000.0) / 100000.0
                                                    val roundedLng = Math.round(loc.longitude * 100000.0) / 100000.0
                                                    terminalLatitude = String.format(Locale.US, "%.5f", roundedLat)
                                                    terminalLongitude = String.format(Locale.US, "%.5f", roundedLng)
                                                    val autoZone = TerminalPresets.detectTimeZoneId(baseOfOperations.trim(), roundedLat, roundedLng)
                                                    val isHomeSelected = selectedSolarPresetName.equals("Home Terminal", ignoreCase = true)
                                                    if (isHomeSelected) {
                                                        noaaLatitude = String.format(Locale.US, "%.5f", roundedLat)
                                                        noaaLongitude = String.format(Locale.US, "%.5f", roundedLng)
                                                    }
                                                    val updated = currentSettings.copy(
                                                        defaultBaseOfOperations = baseOfOperations.trim(),
                                                        terminalLatitude = roundedLat,
                                                        terminalLongitude = roundedLng,
                                                        noaaLatitude = if (isHomeSelected) roundedLat else currentSettings.noaaLatitude,
                                                        noaaLongitude = if (isHomeSelected) roundedLng else currentSettings.noaaLongitude,
                                                        terminalTimeZoneId = autoZone ?: currentSettings.terminalTimeZoneId
                                                    )
                                                    viewModel.updateDriverSettings(updated)
                                                    lastStoredTerminalAddress = baseOfOperations.trim()
                                                    saveSuccessMessage = String.format(Locale.US, currentStrings.terminalGeofenceUpdatedFormat, roundedLat, kotlin.math.abs(roundedLng), if (autoZone != null) " ($autoZone)" else "")
                                                }
                                            } catch (_: Exception) {}
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("lookup_terminal_geofence_coords_button")
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(currentStrings.lookupTerminalGeofenceCoords, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            OutlinedButton(
                                onClick = {
                                    coroutineScope.launch {
                                        val loc = viewModel.acquireCurrentGpsLocation()
                                        if (loc != null) {
                                            val lat = Math.round(loc.latitude * 100000.0) / 100000.0
                                            val lng = Math.round(loc.longitude * 100000.0) / 100000.0
                                            terminalLatitude = String.format(Locale.US, "%.5f", lat)
                                            terminalLongitude = String.format(Locale.US, "%.5f", lng)
                                            val autoZone = TerminalPresets.detectTimeZoneId(baseOfOperations.trim(), lat, lng)
                                            val isHomeSelected = selectedSolarPresetName.equals("Home Terminal", ignoreCase = true)
                                            if (isHomeSelected) {
                                                noaaLatitude = String.format(Locale.US, "%.5f", lat)
                                                noaaLongitude = String.format(Locale.US, "%.5f", lng)
                                            }
                                            val updated = currentSettings.copy(
                                                terminalLatitude = lat,
                                                terminalLongitude = lng,
                                                noaaLatitude = if (isHomeSelected) lat else currentSettings.noaaLatitude,
                                                noaaLongitude = if (isHomeSelected) lng else currentSettings.noaaLongitude,
                                                terminalTimeZoneId = autoZone ?: currentSettings.terminalTimeZoneId
                                            )
                                            viewModel.updateDriverSettings(updated)
                                            lastStoredTerminalAddress = baseOfOperations.trim()
                                            saveSuccessMessage = String.format(Locale.US, currentStrings.offlineGpsTerminalSetFormat, lat, kotlin.math.abs(lng), if (autoZone != null) " ($autoZone)" else "")
                                        } else {
                                            saveSuccessMessage = currentStrings.offlineGpsFixFailedMessage
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("use_current_gps_terminal_button")
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, tint = EmeraldOnDuty, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(currentStrings.useCurrentGpsOfflineButton, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = EmeraldOnDuty, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        // Home Terminal Time Zone Auto-Detection & Lock (§ 395.1(e)(1) / SOR/2005-313)
                        val detectedZoneFromAddress = remember(baseOfOperations, terminalLatitude, terminalLongitude) {
                            TerminalPresets.detectTimeZoneId(
                                baseOfOperations,
                                terminalLatitude.toDoubleOrNull() ?: currentSettings.terminalLatitude,
                                terminalLongitude.toDoubleOrNull() ?: currentSettings.terminalLongitude
                            )
                        }
                        val effectiveZoneId = detectedZoneFromAddress
                            ?: currentSettings.terminalTimeZoneId.takeIf { it.isNotBlank() }
                            ?: java.time.ZoneId.systemDefault().id

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                .padding(10.dp)
                                .testTag("terminal_timezone_status_row"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = currentStrings.homeTerminalTimeZoneTitle,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val activeZoneLabel = when {
                                detectedZoneFromAddress != null -> String.format(Locale.US, currentStrings.timeZoneAutoDetectedFormat, detectedZoneFromAddress)
                                currentSettings.terminalTimeZoneId.isNotBlank() -> String.format(Locale.US, currentStrings.timeZoneLockedFormat, currentSettings.terminalTimeZoneId)
                                else -> String.format(Locale.US, currentStrings.timeZoneDeviceFallbackFormat, effectiveZoneId)
                            }
                            Text(
                                text = "$activeZoneLabel — ${currentStrings.timeZonePreventsMidnightShiftDesc}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (detectedZoneFromAddress != null || currentSettings.terminalTimeZoneId.isNotBlank()) EmeraldOnDuty else MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedButton(
                                onClick = {
                                    val newZoneId = if (currentSettings.terminalTimeZoneId.isBlank()) {
                                        detectedZoneFromAddress ?: java.time.ZoneId.systemDefault().id
                                    } else {
                                        detectedZoneFromAddress ?: ""
                                    }
                                    viewModel.updateDriverSettings(
                                        currentSettings.copy(
                                            defaultBaseOfOperations = baseOfOperations.trim(),
                                            terminalTimeZoneId = newZoneId
                                        )
                                    )
                                    saveSuccessMessage = if (newZoneId.isNotBlank()) {
                                        String.format(currentStrings.settingsTzSetFormat, newZoneId)
                                    } else {
                                        currentStrings.settingsTzReturnedAuto
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("toggle_terminal_timezone_lock_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = if (detectedZoneFromAddress != null || currentSettings.terminalTimeZoneId.isNotBlank()) EmeraldOnDuty else AmberSafety500,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (detectedZoneFromAddress != null && currentSettings.terminalTimeZoneId != detectedZoneFromAddress) {
                                        currentStrings.applyZoneButton
                                    } else if (currentSettings.terminalTimeZoneId.isBlank()) {
                                        currentStrings.lockZoneButton
                                    } else {
                                        currentStrings.lockedZoneButton
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Section B: Motor Carrier Profiles (USDOT / Canadian Registration Required)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("multi_carrier_card"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = currentStrings.settingsMotorCarrierTitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                            color = AmberSafety500
                        )
                        Text(
                            text = currentStrings.settingsMotorCarrierSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = { showAddCarrierDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberSafety500,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 36.dp).testTag("add_carrier_button")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(currentStrings.addCarrierButtonLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }

                    if (carrierProfiles.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = currentStrings.settingsNoSavedCarriers,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { showAddCarrierDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmberSafety500,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("add_carrier_empty_state_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(currentStrings.addFirstCarrierPrompt, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            carrierProfiles.forEach { profile ->
                                val isActive = profile.carrierName == carrierName
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isActive) AmberSafety500.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                        .border(1.dp, if (isActive) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                        .clickable {
                                            carrierName = profile.carrierName
                                            usdotNumber = profile.usdotNumber
                                            if (profile.baseOfOperations.isNotBlank()) {
                                                baseOfOperations = profile.baseOfOperations
                                            }
                                            viewModel.selectCarrierProfile(profile)
                                        }
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = profile.carrierName,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isActive) AmberSafety500 else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isActive) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(AmberSafety500)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(currentStrings.activeBadge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        val subText = buildList {
                                            if (profile.usdotNumber.isNotBlank()) add(String.format(if (currentSettings.isCanada()) currentStrings.carrierNumberShortPrefixCanadaFormat else currentStrings.carrierNumberShortPrefixUsFormat, profile.usdotNumber))
                                            if (profile.baseOfOperations.isNotBlank()) add(profile.baseOfOperations)
                                        }.joinToString(" • ")
                                        if (subText.isNotBlank()) {
                                            Text(subText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { carrierForEdit = profile },
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("edit_carrier_${profile.id}")
                                        ) {
                                            Icon(imageVector = Icons.Default.Edit, contentDescription = currentStrings.editCarrierDesc, tint = AmberSafety500, modifier = Modifier.size(16.dp))
                                        }
                                        if (carrierProfiles.size > 1 && !isActive) {
                                            IconButton(
                                                onClick = { viewModel.removeCarrierProfile(profile.id) },
                                                modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_carrier_${profile.id}")
                                            ) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = currentStrings.deleteCarrierDesc, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }



        // Equipment Defaults Card
        Card(
            modifier = Modifier.fillMaxWidth().testTag("equipment_defaults_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStrings.settingsEquipmentDefaultsTitle,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = defaultTruck,
                        onValueChange = {
                            defaultTruck = it
                            saveSuccessMessage = null
                        },
                        label = { Text(currentStrings.defaultTruckLabel) },
                        modifier = Modifier.fillMaxWidth().testTag("settings_default_truck"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = defaultTrailer,
                        onValueChange = {
                            defaultTrailer = it
                            saveSuccessMessage = null
                        },
                        label = { Text(currentStrings.defaultTrailerLabel) },
                        modifier = Modifier.fillMaxWidth().testTag("settings_default_trailer"),
                        singleLine = true
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(currentStrings.loadCounterModuleTitle, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        Text(currentStrings.loadCounterModuleSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = enableLoadCounter,
                        onCheckedChange = { enableLoadCounter = it },
                        modifier = Modifier.testTag("enable_load_counter_switch")
                    )
                }
            }
        }

        // Saved Trailers Management Section
        Card(
            modifier = Modifier.fillMaxWidth().testTag("saved_trailers_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStrings.settingsSavedTrailersTitle,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = currentStrings.settingsSavedTrailersSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTrailerInput,
                        onValueChange = { newTrailerInput = it },
                        placeholder = { Text(currentStrings.trailerInputPlaceholder) },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            if (newTrailerInput.isNotBlank()) {
                                viewModel.saveTrailerToSettingsList(newTrailerInput)
                                newTrailerInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Text(currentStrings.addButtonLabel, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }

                val savedList = currentSettings.getSavedTrailersList()
                var savedTrailerDropdownExpanded by remember { mutableStateOf(false) }

                if (savedList.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = savedTrailerDropdownExpanded,
                        onExpandedChange = { savedTrailerDropdownExpanded = it },
                        modifier = Modifier.fillMaxWidth().testTag("saved_trailers_dropdown_box")
                    ) {
                        OutlinedTextField(
                            value = if (defaultTrailer.isNotBlank() && savedList.contains(defaultTrailer)) String.format(currentStrings.settingsDefaultTrailerFormat, defaultTrailer) else String.format(currentStrings.settingsSavedTrailersCountFormat, savedList.size),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(currentStrings.fleetTrailersDropdownLabel) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = savedTrailerDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("saved_trailers_dropdown"),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )

                        ExposedDropdownMenu(
                            expanded = savedTrailerDropdownExpanded,
                            onDismissRequest = { savedTrailerDropdownExpanded = false }
                        ) {
                            savedList.forEach { trailer ->
                                val isDefault = defaultTrailer == trailer
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.LocalShipping,
                                                    contentDescription = null,
                                                    tint = if (isDefault) AmberSafety500 else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = trailer,
                                                    fontWeight = if (isDefault) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isDefault) AmberSafety500 else MaterialTheme.colorScheme.onSurface
                                                )
                                                if (isDefault) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(currentStrings.defaultBadge, style = MaterialTheme.typography.labelSmall, color = AmberSafety500)
                                                }
                                            }

                                            IconButton(
                                                onClick = {
                                                    viewModel.removeTrailerFromSettingsList(trailer)
                                                    if (defaultTrailer == trailer) defaultTrailer = ""
                                                },
                                                modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_saved_trailer_$trailer")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = currentStrings.deleteTrailerDesc,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        defaultTrailer = trailer
                                        savedTrailerDropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("select_saved_trailer_$trailer")
                                )
                            }
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (trailer in savedList) {
                            InputChip(
                                selected = defaultTrailer == trailer,
                                onClick = { defaultTrailer = trailer },
                                label = { Text(trailer) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = currentStrings.removeActionDesc,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable {
                                                viewModel.removeTrailerFromSettingsList(trailer)
                                                if (defaultTrailer == trailer) defaultTrailer = ""
                                            }
                                    )
                                }
                            )
                        }
                    }
                } else {
                    Text(
                        text = currentStrings.settingsNoSavedTrailers,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

            // PIN SECURITY & DRIVER PROFILES CARD (Standalone PIN + Multi-Driver Shared Tablet Mode)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("multi_profile_settings_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AmberSafety500.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = AmberSafety500,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = currentStrings.securityAndProfilesCardTitle,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentStrings.securityAndProfilesCardSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // 1. Current Driver Security & PIN Setting (Available to BOTH Single-Driver & Multi-Profile modes)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .padding(12.dp)
                            .testTag("driver_pin_protection_section"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (currentSettings.pinCode.isNotBlank()) EmeraldOnDuty else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = currentStrings.pinSecurityTitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (currentSettings.pinCode.isNotBlank()) currentStrings.pinConfiguredStatus else currentStrings.pinNotSetStatus,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (currentSettings.pinCode.isNotBlank()) EmeraldOnDuty else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (currentSettings.pinCode.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { showVerifyCurrentPinForAction = "CLEAR" },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("clear_profile_pin_button")
                                    ) {
                                        Text(
                                            text = currentStrings.clearPinButton,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ViolationRed
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (currentSettings.pinCode.isNotBlank()) {
                                            showVerifyCurrentPinForAction = "CHANGE"
                                        } else {
                                            showEditPinDialog = true
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("setup_profile_pin_button")
                                ) {
                                    Text(
                                        text = if (currentSettings.pinCode.isNotBlank()) currentStrings.changePinButton else currentStrings.setPinButton,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }

                        if (currentSettings.pinCode.isNotBlank()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                            Text(
                                text = currentStrings.pinScopeSectionTitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AmberSafety500
                            )

                            // Master "Enable All 3 Protections" row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (currentSettings.areAllPinScopesEnabled()) AmberSafety500.copy(alpha = 0.14f)
                                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                                    )
                                    .border(
                                        1.dp,
                                        if (currentSettings.areAllPinScopesEnabled()) AmberSafety500 else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = currentStrings.pinScopeEnableAll3Label,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = currentStrings.pinScopeEnableAll3Desc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = currentSettings.areAllPinScopesEnabled(),
                                    onCheckedChange = { enableAll ->
                                        viewModel.updatePinScopes(
                                            appLaunch = enableAll,
                                            inspectionExit = enableAll,
                                            payrollTab = enableAll
                                        )
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = AmberSafety500,
                                        checkedBorderColor = AmberSafety500
                                    ),
                                    modifier = Modifier.testTag("pin_scope_all_three_toggle")
                                )
                            }

                            // 1. Opening the App
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = currentStrings.pinScopeAppLaunchLabel,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = currentStrings.pinScopeAppLaunchDesc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = currentSettings.pinRequireOnAppLaunch,
                                    onCheckedChange = { enabled ->
                                        viewModel.updatePinScopes(
                                            appLaunch = enabled,
                                            inspectionExit = currentSettings.pinRequireOnInspectionExit,
                                            payrollTab = currentSettings.pinRequireOnPayrollTab
                                        )
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = EmeraldOnDuty,
                                        checkedBorderColor = EmeraldOnDuty
                                    ),
                                    modifier = Modifier.testTag("pin_scope_app_launch_toggle")
                                )
                            }

                            // 2. DOT Inspection Mode (Officer Lock)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = currentStrings.pinScopeInspectionLabel,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = currentStrings.pinScopeInspectionDesc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = currentSettings.pinRequireOnInspectionExit,
                                    onCheckedChange = { enabled ->
                                        viewModel.updatePinScopes(
                                            appLaunch = currentSettings.pinRequireOnAppLaunch,
                                            inspectionExit = enabled,
                                            payrollTab = currentSettings.pinRequireOnPayrollTab
                                        )
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = EmeraldOnDuty,
                                        checkedBorderColor = EmeraldOnDuty
                                    ),
                                    modifier = Modifier.testTag("pin_scope_inspection_toggle")
                                )
                            }

                            // 3. Payroll / Pay Tab
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = currentStrings.pinScopePayrollLabel,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = currentStrings.pinScopePayrollDesc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = currentSettings.pinRequireOnPayrollTab,
                                    onCheckedChange = { enabled ->
                                        viewModel.updatePinScopes(
                                            appLaunch = currentSettings.pinRequireOnAppLaunch,
                                            inspectionExit = currentSettings.pinRequireOnInspectionExit,
                                            payrollTab = enabled
                                        )
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = EmeraldOnDuty,
                                        checkedBorderColor = EmeraldOnDuty
                                    ),
                                    modifier = Modifier.testTag("pin_scope_payroll_toggle")
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // 2. Multi-Driver Shared Tablet Mode Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f).padding(end = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = null,
                                tint = AmberSafety500,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = currentStrings.wizardMultiDriverTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = currentStrings.wizardMultiDriverSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = currentSettings.isMultiProfileEnabled,
                            onCheckedChange = { isEnabled ->
                                viewModel.toggleMultiProfileEnabled(isEnabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AmberSafety500,
                                checkedBorderColor = AmberSafety500
                            ),
                            modifier = Modifier.testTag("toggle_multi_profile_enabled")
                        )
                    }

                    if (currentSettings.isMultiProfileEnabled) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        // Fleet Sharing Option Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                Text(
                                    text = currentStrings.settingsShareFleetTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = currentStrings.settingsShareFleetSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = currentSettings.isSharedFleetEnabled,
                                onCheckedChange = { isShared ->
                                    viewModel.toggleSharedFleetEnabled(isShared)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = AmberSafety500,
                                    checkedBorderColor = AmberSafety500
                                ),
                                modifier = Modifier.testTag("toggle_shared_fleet_enabled")
                            )
                        }

                        // Driver Roster on this Tablet
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = String.format(currentStrings.settingsDriversOnTabletTitleFormat, allProfiles.size),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                                    color = AmberSafety500
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (allProfiles.size > 1) {
                                        TextButton(
                                            onClick = { showProfileMergeDialog = true },
                                            modifier = Modifier.testTag("open_merge_profiles_button")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.MergeType, contentDescription = null, modifier = Modifier.size(16.dp), tint = AmberSafety500)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(currentStrings.mergeProfilesTitle, style = MaterialTheme.typography.labelSmall, color = AmberSafety500)
                                        }
                                    }

                                    Button(
                                        onClick = { showAddProfileDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("add_driver_profile_button")
                                    ) {
                                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(currentStrings.addDriverTitle, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                }
                            }

                            // Profiles List
                            allProfiles.forEach { profile ->
                                val isActive = profile.id == activeProfileId
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isActive) AmberSafety500.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        .border(
                                            1.dp,
                                            if (isActive) AmberSafety500 else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            if (!isActive) {
                                                if (profile.pinCode.isNotBlank()) {
                                                    pinPromptForSwitchTarget = profile
                                                } else {
                                                    viewModel.switchProfile(profile.id, "") { _, _ -> }
                                                }
                                            }
                                        }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(if (isActive) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = (profile.driverName.ifBlank { "D" }).take(1).uppercase(),
                                                color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = profile.driverName.ifBlank { String.format(currentStrings.activeDriverChipFormat, profile.id) },
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (isActive) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = currentStrings.backupProfileActiveSuffix.trim(),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = AmberSafety500
                                                    )
                                                }
                                                if (profile.pinCode.isNotBlank()) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(
                                                        imageVector = Icons.Default.Lock,
                                                        contentDescription = currentStrings.pinProtectedDesc,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = String.format(currentStrings.settingsDefaultTruckFormat, profile.defaultTruckNumber.ifBlank { currentStrings.settingsDefaultTruckNotSet }),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (!isActive) {
                                            OutlinedButton(
                                                onClick = {
                                                    if (profile.pinCode.isNotBlank()) {
                                                        pinPromptForSwitchTarget = profile
                                                    } else {
                                                        viewModel.switchProfile(profile.id, "") { _, _ -> }
                                                    }
                                                },
                                                shape = RoundedCornerShape(6.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.testTag("switch_to_profile_${profile.id}_button")
                                            ) {
                                                Text(currentStrings.switchDriverTitle, style = MaterialTheme.typography.labelSmall)
                                            }

                                            if (allProfiles.size > 1) {
                                                IconButton(
                                                    onClick = { profileToDelete = profile },
                                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_profile_${profile.id}_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = currentStrings.deleteProfileDesc,
                                                        tint = ViolationRed,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onSaveSettingsAction,
                colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("driver_info_save_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(currentStrings.saveSettingsButton.uppercase(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
            }

            if (saveSuccessMessage != null) {
                Text(
                    text = saveSuccessMessage!!,
                    color = EmeraldOnDuty,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            AppInfoFooter(strings = currentStrings)
            Spacer(modifier = Modifier.height(96.dp))
        }

        // App Preferences & Navigation Card (Features Tab)
        if (selectedSettingsTabIndex == 3) {
            // Combined App Preferences & Notification Settings Card
            Card(
                modifier = Modifier.fillMaxWidth().testTag("app_preferences_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currentStrings.settingsCabModulesTitle,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = currentStrings.settingsStatusBarTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                        color = AmberSafety500
                    )

                    // Persistent On-Duty Notification Setting
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = currentStrings.persistentNotificationTitle,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentStrings.persistentNotificationSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = persistentNotificationEnabled,
                            onCheckedChange = { isChecked ->
                                persistentNotificationEnabled = isChecked
                                viewModel.updateDriverSettings(currentSettings.copy(persistentNotificationEnabled = isChecked))
                                saveSuccessMessage = null
                                if (isChecked) {
                                    val shift = activeShift ?: viewModel.activeShift.value
                                    if (shift != null && shift.status == com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY) {
                                        DutyNotificationHelper.postOnDutyNotification(
                                            context = context,
                                            shift = shift,
                                            truckNumber = shift.truckNumber.ifBlank { currentSettings.defaultTruckNumber },
                                            appLanguage = currentSettings.appLanguage
                                        )
                                        com.danielsapps.airmile1337.util.DutyForegroundService.start(
                                            context = context,
                                            forceEnable = true,
                                            profileId = currentSettings.id,
                                            truckNumber = shift.truckNumber.ifBlank { currentSettings.defaultTruckNumber },
                                            baseOfOperations = shift.baseOfOperations.ifBlank { currentSettings.defaultBaseOfOperations },
                                            signInTimeMillis = shift.signInTimeMillis,
                                            appLanguage = currentSettings.appLanguage
                                        )
                                    }
                                } else {
                                    DutyNotificationHelper.cancelOnDutyNotification(context)
                                    com.danielsapps.airmile1337.util.DutyForegroundService.stop(context)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldOnDuty,
                                checkedBorderColor = EmeraldOnDuty,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                uncheckedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("persistent_notification_switch")
                        )
                    }

                    if (persistentNotificationEnabled) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = currentStrings.notifIntervalTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentStrings.notifIntervalSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            MinuteIntervalEntryField(
                                value = persistentNotificationIntervalInput,
                                onValueChange = { digits ->
                                    persistentNotificationIntervalInput = digits
                                    saveSuccessMessage = null
                                },
                                minutesLabel = currentStrings.minutesField,
                                testTag = "settings_notif_interval_input"
                            )
                        }
                    }

                    // System Notification Status & Combined Active Check
                    val isSystemGranted = BackupStorageHelper.isNotificationPermissionGranted(context)
                    val isDriverOnDuty = activeShift != null && activeShift?.status == com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY
                    val isNotificationActive = isSystemGranted && persistentNotificationEnabled && isDriverOnDuty
                    val isNotificationStandby = isSystemGranted && persistentNotificationEnabled && !isDriverOnDuty

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    isNotificationActive -> EmeraldOnDuty.copy(alpha = 0.08f)
                                    isNotificationStandby -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                }
                            )
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = when {
                                        isNotificationActive -> Icons.Default.CheckCircle
                                        isNotificationStandby -> Icons.Default.Info
                                        else -> Icons.Default.Warning
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        isNotificationActive -> EmeraldOnDuty
                                        isNotificationStandby -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        isNotificationActive -> currentStrings.notifStatusTrackingShift
                                        isNotificationStandby -> currentStrings.notifStatusStandby
                                        else -> currentStrings.notificationStatusDisabled
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = when {
                                        isNotificationActive -> EmeraldOnDuty
                                        isNotificationStandby -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }

                            if (!isSystemGranted) {
                                OutlinedButton(
                                    onClick = { BackupStorageHelper.openAppNotificationSettings(context) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.testTag("open_system_notification_settings_button")
                                ) {
                                    Text(currentStrings.notificationEnableInSettings, style = MaterialTheme.typography.labelSmall)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        try {
                                            val testNotif = DutyNotificationHelper.buildTestAlertNotification(context, currentSettings.appLanguage)
                                            val mgr = androidx.core.app.NotificationManagerCompat.from(context)
                                            if (androidx.core.content.ContextCompat.checkSelfPermission(
                                                    context,
                                                    android.Manifest.permission.POST_NOTIFICATIONS
                                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                                                android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU
                                            ) {
                                                mgr.notify(DutyNotificationHelper.TEST_NOTIFICATION_ID, testNotif)
                                                android.widget.Toast.makeText(context, currentStrings.notifTestAlertSentToast, android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        } catch (_: SecurityException) {
                                        } catch (e: Throwable) {
                                            android.widget.Toast.makeText(context, String.format(currentStrings.notifTestAlertFailedFormat, e.message ?: ""), android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.testTag("test_duty_notification_button")
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(currentStrings.settingsNotifTestAlert, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    val isBatteryOptimized = !BackupStorageHelper.isBatteryOptimizationIgnored(context)
                    if (isBatteryOptimized) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = currentStrings.settingsBatteryOptimizedTitle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = currentStrings.settingsBatteryOptimizedDesc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = { BackupStorageHelper.openBatteryOptimizationSettings(context) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.testTag("open_battery_settings_button")
                            ) {
                                Text(currentStrings.settingsBatteryUnrestrictButton, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    if (currentSettings.notificationReminderDismissed) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentStrings.settingsNotifBannerDismissed,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = {
                                    viewModel.resetNotificationReminder()
                                    saveSuccessMessage = currentStrings.notificationReminderResetToast
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.testTag("reset_notification_reminder_button")
                            ) {
                                Text(currentStrings.resetNotificationReminderButton, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Text(
                        text = currentStrings.settingsNavModulesTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                        color = AmberSafety500
                    )

                    // Show Pay Tab Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = currentStrings.showPayTabTitle,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentStrings.showPayTabSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = showPayTabState,
                            onCheckedChange = {
                                showPayTabState = it
                                viewModel.updateDriverSettings(currentSettings.copy(showPayTab = it))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldOnDuty,
                                checkedBorderColor = EmeraldOnDuty,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                uncheckedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("toggle_show_pay_tab")
                        )
                    }

                    // Show Fuel Tracking Tab Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = currentStrings.settingsShowFuelNavTitle,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentStrings.settingsShowFuelNavSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = showFuelTabState,
                            onCheckedChange = {
                                showFuelTabState = it
                                viewModel.updateDriverSettings(currentSettings.copy(showFuelTab = it))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldOnDuty,
                                checkedBorderColor = EmeraldOnDuty,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                uncheckedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("toggle_show_fuel_tab")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // DVIR Tab Visibility Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = currentStrings.settingsShowDvirNavTitle,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentStrings.settingsShowDvirNavSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = showDvirTabState,
                            onCheckedChange = {
                                showDvirTabState = it
                                viewModel.updateDriverSettings(currentSettings.copy(showDvirTab = it))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldOnDuty,
                                checkedBorderColor = EmeraldOnDuty,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                uncheckedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("toggle_show_dvir_tab")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Text(
                        text = currentStrings.settingsComplianceWarningsTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                        color = AmberSafety500
                    )

                    // Daily DVIR Warning Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = currentStrings.dvirWarningsEnabledTitle,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentStrings.dvirWarningsEnabledSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = currentSettings.dvirWarningEnabled,
                            onCheckedChange = { isEnabled ->
                                viewModel.updateDriverSettings(currentSettings.copy(dvirWarningEnabled = isEnabled))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldOnDuty,
                                checkedBorderColor = EmeraldOnDuty,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                uncheckedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("toggle_dvir_warning_enabled")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // GPS Short-Haul Geofencing
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = currentStrings.geofencingEnabledTitle,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentStrings.geofencingEnabledSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = currentSettings.geofencingEnabled,
                            onCheckedChange = { isEnabled ->
                                if (isEnabled) {
                                    showGeofencePrivacyDialog = true
                                } else {
                                    viewModel.updateDriverSettings(currentSettings.copy(geofencingEnabled = false))
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldOnDuty,
                                checkedBorderColor = EmeraldOnDuty,
                                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                uncheckedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("toggle_geofencing_enabled")
                        )
                    }

                    if (currentSettings.geofencingEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = currentStrings.geofenceLayersConfigTitle,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Notification Toggles per Layer
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = currentStrings.geofenceNotifyBufferTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = currentStrings.geofenceNotifyBufferSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = currentSettings.geofenceNotifyLayer3Buffer,
                                onCheckedChange = {
                                    viewModel.updateDriverSettings(currentSettings.copy(geofenceNotifyLayer3Buffer = it))
                                },
                                modifier = Modifier.testTag("toggle_geofence_notify_buffer")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = currentStrings.geofenceNotifyExceededTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = currentStrings.geofenceNotifyExceededSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = currentSettings.geofenceNotifyLayer4Exceeded,
                                onCheckedChange = {
                                    viewModel.updateDriverSettings(currentSettings.copy(geofenceNotifyLayer4Exceeded = it))
                                },
                                modifier = Modifier.testTag("toggle_geofence_notify_exceeded")
                            )
                        }

                        // Layer 1 Hub Ping Interval
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = currentStrings.geofencePingIntervalHub,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            MinuteIntervalEntryField(
                                value = geofenceLayer1IntervalInput,
                                onValueChange = { digits ->
                                    geofenceLayer1IntervalInput = digits
                                    saveSuccessMessage = null
                                },
                                minutesLabel = currentStrings.minutesField,
                                testTag = "geofence_hub_interval_input"
                            )
                        }

                        // Layer 2 Corridor Ping Interval
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = currentStrings.geofencePingIntervalCorridor,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            MinuteIntervalEntryField(
                                value = geofenceLayer2IntervalInput,
                                onValueChange = { digits ->
                                    geofenceLayer2IntervalInput = digits
                                    saveSuccessMessage = null
                                },
                                minutesLabel = currentStrings.minutesField,
                                testTag = "geofence_corridor_interval_input"
                            )
                        }

                        // Layer 3 Buffer Ping Interval
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = currentStrings.geofencePingIntervalBuffer,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            MinuteIntervalEntryField(
                                value = geofenceLayer3IntervalInput,
                                onValueChange = { digits ->
                                    geofenceLayer3IntervalInput = digits
                                    saveSuccessMessage = null
                                },
                                minutesLabel = currentStrings.minutesField,
                                testTag = "geofence_buffer_interval_input"
                            )
                        }

                        // Layer 4 Exceeded Ping Interval
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = currentStrings.geofencePingIntervalExceeded,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            MinuteIntervalEntryField(
                                value = geofenceLayer4IntervalInput,
                                onValueChange = { digits ->
                                    geofenceLayer4IntervalInput = digits
                                    saveSuccessMessage = null
                                },
                                minutesLabel = currentStrings.minutesField,
                                testTag = "geofence_exceeded_interval_input"
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // Quick Launch Setup Wizard Module inside Features Tab
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = currentStrings.runSetupWizardTitle,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentStrings.runSetupWizardSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { showSetupWizardDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, EmeraldOnDuty),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("features_run_setup_wizard_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = EmeraldOnDuty,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentStrings.runSetupWizardButton,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldOnDuty
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 100% Offline Capability & Privacy Assurance Card (Bottom of Features Tab)
            com.danielsapps.airmile1337.ui.components.AppFeaturesContent(
                isEmbeddedInCard = true,
                strings = currentStrings
            )

            AppInfoFooter(strings = currentStrings)
            Spacer(modifier = Modifier.height(96.dp))
        }

        // Combined HOS Jurisdiction & Exemption Rules Card (Language Tab)
        if (selectedSettingsTabIndex == 1) {
        // LANGUAGE SELECTION CARD (Top of Language Tab)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("language_settings_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStrings.languageSectionTitle.uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = currentStrings.languageSectionSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Language Selection Popup Modal
                var showLanguageDialog by remember { mutableStateOf(false) }
                val currentLangOption = AppLocalization.getAllLanguages(context).firstOrNull { it.code == currentSettings.appLanguage }
                    ?: AppLocalization.SUPPORTED_LANGUAGES.first()

                OutlinedCard(
                    onClick = { showLanguageDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_language_picker_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                    border = BorderStroke(1.dp, AmberSafety500.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = currentLangOption.flagEmoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = currentLangOption.nativeName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = currentStrings.settingsTapToChangeLanguage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberSafety500
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = currentStrings.changeLanguageDesc,
                            tint = AmberSafety500,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                if (showLanguageDialog) {
                    LanguageSelectionDialog(
                        initialLanguage = currentSettings.appLanguage,
                        onConfirm = { newLang ->
                            viewModel.updateDriverSettings(
                                currentSettings.copy(
                                    appLanguage = newLang,
                                    hasPromptedLanguageSelection = true
                                )
                            )
                            showLanguageDialog = false
                        },
                        onDismiss = {
                            showLanguageDialog = false
                        }
                    )
                }

                // AI Translation Notice Box
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().testTag("settings_ai_translation_notice")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = AmberSafety500,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currentStrings.aiTranslationNotice,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 15.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
            }
        }

        // HOS JURISDICTION & EXEMPTION RULES CARD (Positioned right below Language Selection)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("jurisdiction_settings_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(
                    if (currentSettings.isCanada()) MaterialTheme.colorScheme.primary else AmberSafety500
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = if (currentSettings.isCanada()) MaterialTheme.colorScheme.primary else AmberSafety500,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStrings.settingsHosJurisdictionTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = currentStrings.settingsHosJurisdictionSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                var countryDropdownExpanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = countryDropdownExpanded,
                    onExpandedChange = { countryDropdownExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = if (currentSettings.isCanada()) currentStrings.settingsJurisdictionDropdownCanada else currentStrings.settingsJurisdictionDropdownUs,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = countryDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("country_mode_dropdown"),
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                    )

                    ExposedDropdownMenu(
                        expanded = countryDropdownExpanded,
                        onDismissRequest = { countryDropdownExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(currentStrings.jurisdictionUsaTitle, fontWeight = FontWeight.Bold)
                                    Text(currentStrings.jurisdictionUsaDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            onClick = {
                                viewModel.setCountryMode(DriverSettingsEntity.COUNTRY_USA)
                                countryDropdownExpanded = false
                            },
                            modifier = Modifier.testTag("select_country_usa")
                        )
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(currentStrings.jurisdictionCanadaTitle, fontWeight = FontWeight.Bold)
                                    Text(currentStrings.jurisdictionCanadaDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            },
                            onClick = {
                                viewModel.setCountryMode(DriverSettingsEntity.COUNTRY_CANADA)
                                countryDropdownExpanded = false
                            },
                            modifier = Modifier.testTag("select_country_canada")
                        )
                    }
                }

                // Weekly Cumulative On-Duty Cycle Rule Selector (§ 395.3(b) / SOR/2005-313 s. 26)
                if (!currentSettings.isCanada()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = currentStrings.settingsUsWeeklyCycleTitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AmberSafety500
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val is70h = currentSettings.weeklyCycleRule != DriverSettingsEntity.CYCLE_US_60H_7D
                            FilterChip(
                                selected = is70h,
                                onClick = {
                                    viewModel.updateDriverSettings(
                                        currentSettings.copy(weeklyCycleRule = DriverSettingsEntity.CYCLE_US_70H_8D)
                                    )
                                },
                                label = {
                                    Text(
                                        text = currentStrings.settingsCycle70h8dChip,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (is70h) FontWeight.Bold else FontWeight.Normal)
                                    )
                                },
                                modifier = Modifier.weight(1f).testTag("cycle_rule_70h_8d")
                            )
                            val is60h = currentSettings.weeklyCycleRule == DriverSettingsEntity.CYCLE_US_60H_7D
                            FilterChip(
                                selected = is60h,
                                onClick = {
                                    viewModel.updateDriverSettings(
                                        currentSettings.copy(weeklyCycleRule = DriverSettingsEntity.CYCLE_US_60H_7D)
                                    )
                                },
                                label = {
                                    Text(
                                        text = currentStrings.settingsCycle60h7dChip,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (is60h) FontWeight.Bold else FontWeight.Normal)
                                    )
                                },
                                modifier = Modifier.weight(1f).testTag("cycle_rule_60h_7d")
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Full Information Beneath Chosen Country
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                SettingsRegulationInfoBox(currentSettings, currentStrings)
                }
            }
        }

            AppInfoFooter(strings = currentStrings)
            Spacer(modifier = Modifier.height(96.dp))
        }

        // THEME TAB: Solar Themes, Big Six RuneScape God Palettes & Custom Colors
        if (selectedSettingsTabIndex == 2) {
            // TIME FORMAT & DISPLAY PREFERENCES
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("time_format_settings_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currentStrings.settingsTimeFormatTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = currentStrings.settingsTimeFormatSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple(DriverSettingsEntity.TIME_FORMAT_SYSTEM, currentStrings.timeFormatMatchSystem, Icons.Default.Info),
                            Triple(DriverSettingsEntity.TIME_FORMAT_12H, currentStrings.timeFormat12Hour, Icons.Default.Schedule),
                            Triple(DriverSettingsEntity.TIME_FORMAT_24H, currentStrings.timeFormat24Hour, Icons.Default.Schedule)
                        ).forEach { (formatKey, label, icon) ->
                            FilterChip(
                                selected = currentSettings.timeFormatPref == formatKey,
                                onClick = {
                                    viewModel.updateDriverSettings(currentSettings.copy(timeFormatPref = formatKey))
                                },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(label, style = MaterialTheme.typography.labelSmall)
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberSafety500,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = currentStrings.settingsTimeFormatNote,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 15.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = currentStrings.coordinatesLookupInternetNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // DISPLAY THEME & AUTO SOLAR SWITCHING Card (Directly above Backup & Restore)
            Card(
            modifier = Modifier.fillMaxWidth().testTag("theme_selection_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Brightness4, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStrings.settingsDisplayThemeTitle,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = currentStrings.settingsDisplayThemeSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Theme Option 1: Auto (Sunrise / Sunset)
                val isAutoSun = selectedThemeMode == DriverSettingsEntity.THEME_AUTO_SUN
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isAutoSun) AmberSafety500.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .border(1.dp, if (isAutoSun) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        .clickable { selectedThemeMode = DriverSettingsEntity.THEME_AUTO_SUN }
                        .padding(12.dp)
                        .testTag("theme_option_auto_sun"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(imageVector = Icons.Default.WbSunny, contentDescription = null, tint = if (isAutoSun) AmberSafety500 else MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(currentStrings.themeAutoSolarLabel, fontWeight = FontWeight.Bold, color = if (isAutoSun) AmberSafety500 else MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(AmberSafety500.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isHomeTerminalThemeSelected) currentStrings.designatedHomeTerminal else if (isCustomPreset) currentStrings.solarBadgeCustomSolar else (matchedPreset?.localizedName(currentStrings) ?: currentStrings.solarBadgeCustomSolar),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberSafety500,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(currentStrings.themeAutoSolarSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (isAutoSun) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                    }
                }

                // If Auto Sun is selected, show status box AND location/coordinates picker beneath it
                if (isAutoSun) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auto_sun_coordinates_picker_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AmberSafety500.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (sunTimes.isDaylight) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = null,
                                    tint = if (sunTimes.isDaylight) AmberSafety500 else BlueTransit,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (sunTimes.isDaylight) currentStrings.solarDaylightActiveBanner else currentStrings.solarNightActiveBanner,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (sunTimes.isDaylight) AmberSafety500 else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = String.format(currentStrings.solarGpsStatusFormat, sunTimes.locationFormatted, if (isHomeTerminalThemeSelected) currentStrings.designatedHomeTerminal else if (isCustomPreset) currentStrings.solarLocationCustomPreset else (matchedPreset?.localizedName(currentStrings) ?: currentStrings.solarLocationCustomPreset)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(String.format(currentStrings.solarSunriseFormat, sunTimes.sunriseFormatted), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(String.format(currentStrings.solarSunsetFormat, sunTimes.sunsetFormatted), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            Text(
                                text = currentStrings.solarPresetHeaderLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            var solarPresetDropdownExpanded by remember { mutableStateOf(false) }

                            ExposedDropdownMenuBox(
                                expanded = solarPresetDropdownExpanded,
                                onExpandedChange = { solarPresetDropdownExpanded = it },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val currentPresetLabel = if (isHomeTerminalThemeSelected) {
                                    String.format(Locale.US, currentStrings.solarHomeTerminalCoordsFormat, currentStrings.designatedHomeTerminal, currentNoaaLat, kotlin.math.abs(currentNoaaLng))
                                } else if (matchedPreset != null) {
                                    val flag = if (matchedPreset.country.equals("Canada", ignoreCase = true)) "🇨🇦" else "🇺🇸"
                                    "$flag ${matchedPreset.localizedName(currentStrings)} (${matchedPreset.localizedTimeZoneGroup(currentStrings)})"
                                } else {
                                    String.format(Locale.US, currentStrings.solarCustomCoordsFormat, currentNoaaLat, kotlin.math.abs(currentNoaaLng))
                                }

                                OutlinedTextField(
                                    value = currentPresetLabel,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text(currentStrings.selectedSolarPresetHub) },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = solarPresetDropdownExpanded) },
                                    modifier = Modifier
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                        .testTag("solar_preset_dropdown"),
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                )

                                ExposedDropdownMenu(
                                    expanded = solarPresetDropdownExpanded,
                                    onDismissRequest = { solarPresetDropdownExpanded = false },
                                    modifier = Modifier.heightIn(max = 420.dp)
                                ) {
                                    // Section Header for Home Terminal
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                            .padding(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = currentStrings.designatedHomeTerminal.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.5.sp
                                            ),
                                            color = EmeraldOnDuty
                                        )
                                    }

                                    val displayTermLat = terminalLatitude.toDoubleOrNull() ?: currentSettings.terminalLatitude
                                    val displayTermLng = terminalLongitude.toDoubleOrNull() ?: currentSettings.terminalLongitude

                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "📍 ${currentStrings.designatedHomeTerminal}",
                                                        fontWeight = if (isHomeTerminalThemeSelected) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isHomeTerminalThemeSelected) EmeraldOnDuty else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "${String.format(Locale.US, "%.5f", displayTermLat)}°N, ${String.format(Locale.US, "%.5f", kotlin.math.abs(displayTermLng))}°W • ${currentStrings.solarStoredTerminalSuffix}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                if (isHomeTerminalThemeSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = EmeraldOnDuty,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            val rawTermLat = terminalLatitude.toDoubleOrNull() ?: currentSettings.terminalLatitude
                                            val rawTermLng = terminalLongitude.toDoubleOrNull() ?: currentSettings.terminalLongitude
                                            val termLat = Math.round(rawTermLat * 100000.0) / 100000.0
                                            val termLng = Math.round(rawTermLng * 100000.0) / 100000.0
                                            noaaLatitude = String.format(Locale.US, "%.5f", termLat)
                                            noaaLongitude = String.format(Locale.US, "%.5f", termLng)
                                            selectedSolarPresetName = "Home Terminal"
                                            selectedThemeMode = DriverSettingsEntity.THEME_AUTO_SUN
                                            val updated = currentSettings.copy(
                                                noaaLatitude = termLat,
                                                noaaLongitude = termLng,
                                                selectedPresetName = "Home Terminal",
                                                themeMode = DriverSettingsEntity.THEME_AUTO_SUN
                                            )
                                            viewModel.updateDriverSettings(updated)
                                            saveSuccessMessage = null
                                            geocodeStatusMessage = String.format(Locale.US, currentStrings.solarPresetStatusMessageFormat, currentStrings.designatedHomeTerminal, termLat, kotlin.math.abs(termLng))
                                            solarPresetDropdownExpanded = false
                                        },
                                        modifier = Modifier.testTag("preset_home_terminal")
                                    )

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                    TerminalPresets.TIME_ZONE_CATEGORIES.forEach { category ->
                                        // Section Header for Time Zone (East to West)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "${category.localizedTimeZoneName(currentStrings).uppercase()} (${category.timeZoneOffsetLabel})",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 0.5.sp
                                                ),
                                                color = AmberSafety500
                                            )
                                        }

                                        category.presets.forEach { preset ->
                                            val isSelected = matchedPreset?.name == preset.name
                                            val flag = if (preset.country.equals("Canada", ignoreCase = true)) "🇨🇦" else "🇺🇸"
                                            val cleanTag = "preset_" + preset.name.lowercase().replace(" ", "_").replace("(", "").replace(")", "").replace(",", "")

                                            DropdownMenuItem(
                                                text = {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = "$flag ${preset.localizedName(currentStrings)}",
                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                                color = if (isSelected) AmberSafety500 else MaterialTheme.colorScheme.onSurface
                                                            )
                                                            Text(
                                                                text = "${preset.lat}°N, ${Math.abs(preset.lng)}°W • ${preset.localizedCountry(currentStrings)}",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        if (isSelected) {
                                                            Icon(
                                                                imageVector = Icons.Default.CheckCircle,
                                                                contentDescription = null,
                                                                tint = AmberSafety500,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                },
                                                onClick = {
                                                    noaaLatitude = String.format(Locale.US, "%.5f", preset.lat)
                                                    noaaLongitude = String.format(Locale.US, "%.5f", preset.lng)
                                                    selectedSolarPresetName = preset.name
                                                    selectedThemeMode = DriverSettingsEntity.THEME_AUTO_SUN
                                                    val updated = currentSettings.copy(
                                                        noaaLatitude = preset.lat,
                                                        noaaLongitude = preset.lng,
                                                        selectedPresetName = preset.name,
                                                        themeMode = DriverSettingsEntity.THEME_AUTO_SUN
                                                    )
                                                    viewModel.updateDriverSettings(updated)
                                                    saveSuccessMessage = null
                                                    geocodeStatusMessage = String.format(Locale.US, currentStrings.solarPresetStatusMessageFormat, preset.localizedName(currentStrings), preset.lat, Math.abs(preset.lng))
                                                    solarPresetDropdownExpanded = false
                                                },
                                                modifier = Modifier.testTag(cleanTag)
                                            )
                                        }

                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = noaaLatitude,
                                    onValueChange = {
                                        noaaLatitude = it
                                        selectedSolarPresetName = "Custom"
                                        saveSuccessMessage = null
                                    },
                                    label = { Text(currentStrings.noaaLatLabel) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_noaa_latitude"),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = noaaLongitude,
                                    onValueChange = {
                                        noaaLongitude = it
                                        selectedSolarPresetName = "Custom"
                                        saveSuccessMessage = null
                                    },
                                    label = { Text(currentStrings.noaaLngLabel) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_noaa_longitude"),
                                    singleLine = true
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val rawTermLat = terminalLatitude.toDoubleOrNull() ?: currentSettings.terminalLatitude
                                    val rawTermLng = terminalLongitude.toDoubleOrNull() ?: currentSettings.terminalLongitude
                                    val termLat = Math.round(rawTermLat * 100000.0) / 100000.0
                                    val termLng = Math.round(rawTermLng * 100000.0) / 100000.0
                                    noaaLatitude = String.format(Locale.US, "%.5f", termLat)
                                    noaaLongitude = String.format(Locale.US, "%.5f", termLng)
                                    selectedSolarPresetName = "Home Terminal"
                                    selectedThemeMode = DriverSettingsEntity.THEME_AUTO_SUN
                                    val updated = currentSettings.copy(
                                        noaaLatitude = termLat,
                                        noaaLongitude = termLng,
                                        selectedPresetName = "Home Terminal",
                                        themeMode = DriverSettingsEntity.THEME_AUTO_SUN
                                    )
                                    viewModel.updateDriverSettings(updated)
                                    saveSuccessMessage = null
                                    geocodeStatusMessage = String.format(Locale.US, currentStrings.solarImportedTerminalStatusFormat, termLat, kotlin.math.abs(termLng))
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("lookup_coordinates_button"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                val displayTermLat = terminalLatitude.toDoubleOrNull() ?: currentSettings.terminalLatitude
                                val displayTermLng = terminalLongitude.toDoubleOrNull() ?: currentSettings.terminalLongitude
                                Text(
                                    text = String.format(Locale.US, currentStrings.solarUseHomeTerminalCoordsFormat, displayTermLat, kotlin.math.abs(displayTermLng)),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }

                            if (isHomeTerminalThemeSelected) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(EmeraldOnDuty.copy(alpha = 0.12f))
                                        .border(1.dp, EmeraldOnDuty.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("noaa_terminal_coords_linked_indicator")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldOnDuty,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = currentStrings.solarUsingStoredHomeTerminalNotice,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldOnDuty
                                    )
                                }
                            }

                            if (geocodeStatusMessage != null) {
                                Text(
                                    text = geocodeStatusMessage!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldOnDuty
                                )
                            }

                            Text(
                                text = currentStrings.solarCoordsDisclaimer,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                        }
                    }
                }

                // Theme Option 2: Day (Crisp daylight theme)
                val isLight = selectedThemeMode == DriverSettingsEntity.THEME_LIGHT
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isLight) AmberSafety500.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .border(1.dp, if (isLight) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        .clickable {
                            selectedThemeMode = DriverSettingsEntity.THEME_LIGHT
                            viewModel.updateDriverSettings(currentSettings.copy(themeMode = DriverSettingsEntity.THEME_LIGHT))
                        }
                        .padding(12.dp)
                        .testTag("theme_option_clean_light"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LightMode, contentDescription = null, tint = if (isLight) AmberSafety500 else MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(currentStrings.themeDayLabel, fontWeight = FontWeight.Bold, color = if (isLight) AmberSafety500 else MaterialTheme.colorScheme.onSurface)
                            Text(currentStrings.themeDaySubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (isLight) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                    }
                }

                // Theme Option 3: Night (OLED Dark theme)
                val isOled = selectedThemeMode == DriverSettingsEntity.THEME_OLED_DARK
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isOled) AmberSafety500.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .border(1.dp, if (isOled) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        .clickable {
                            selectedThemeMode = DriverSettingsEntity.THEME_OLED_DARK
                            viewModel.updateDriverSettings(currentSettings.copy(themeMode = DriverSettingsEntity.THEME_OLED_DARK))
                        }
                        .padding(12.dp)
                        .testTag("theme_option_oled_dark"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.DarkMode, contentDescription = null, tint = if (isOled) AmberSafety500 else MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(currentStrings.themeNightLabel, fontWeight = FontWeight.Bold, color = if (isOled) AmberSafety500 else MaterialTheme.colorScheme.onSurface)
                            Text(currentStrings.themeNightSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (isOled) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                    }
                }

                // Customize Theme Colors Button (Accordion Toggle)
                OutlinedButton(
                    onClick = { themeColorCustomizerExpanded = !themeColorCustomizerExpanded },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("toggle_customize_theme_colors_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentStrings.customizeThemeColorsButton,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(
                        imageVector = if (themeColorCustomizerExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = AmberSafety500
                    )
                }

                AnimatedVisibility(visible = themeColorCustomizerExpanded) {
                    // Theme Palette Configuration (Day & Night Whole-Theme Presets & Elements)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_theme_palette_card"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AmberSafety500.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = null,
                                        tint = AmberSafety500,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = currentStrings.themePaletteConfigTitle,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        if (customThemeTabSelected == 0) {
                                            val defDay = CustomThemePalette.defaultDay()
                                            customDayPaletteState = defDay
                                            viewModel.updateDriverSettings(
                                                currentSettings.copy(customDayColorsJson = defDay.toJson())
                                            )
                                        } else {
                                            val defNight = CustomThemePalette.defaultNight()
                                            customNightPaletteState = defNight
                                            viewModel.updateDriverSettings(
                                                currentSettings.copy(customNightColorsJson = defNight.toJson())
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("reset_all_custom_colors_button")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = AmberSafety500)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(currentStrings.resetAllColorsButton, style = MaterialTheme.typography.labelSmall, color = AmberSafety500)
                                }
                            }

                            // Day / Night Tabs
                            PrimaryTabRow(
                                selectedTabIndex = customThemeTabSelected,
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                contentColor = AmberSafety500,
                                modifier = Modifier.clip(RoundedCornerShape(8.dp))
                            ) {
                                Tab(
                                    selected = customThemeTabSelected == 0,
                                    onClick = { customThemeTabSelected = 0 },
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.LightMode,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = if (customThemeTabSelected == 0) AmberSafety500 else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(currentStrings.themeDayLabel, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        }
                                    },
                                    modifier = Modifier.testTag("custom_theme_day_tab")
                                )
                                Tab(
                                    selected = customThemeTabSelected == 1,
                                    onClick = { customThemeTabSelected = 1 },
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.DarkMode,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = if (customThemeTabSelected == 1) AmberSafety500 else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(currentStrings.themeNightLabel, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        }
                                    },
                                    modifier = Modifier.testTag("custom_theme_night_tab")
                                )
                            }

                            val isEditingDay = customThemeTabSelected == 0
                            val activePalette = if (isEditingDay) customDayPaletteState else customNightPaletteState
                            val activeDefaultPalette = if (isEditingDay) CustomThemePalette.defaultDay() else CustomThemePalette.defaultNight()
                            val availablePresets = if (isEditingDay) CustomThemePalette.DAY_THEME_PRESETS else CustomThemePalette.NIGHT_THEME_PRESETS

                            val matchedWholePreset = availablePresets.find { it.palette == activePalette }
                            val currentPresetLabel = matchedWholePreset?.localizedName(currentStrings) ?: if (isEditingDay) currentStrings.customDaylightPaletteName else currentStrings.customNightPaletteName

                            var wholeThemeDropdownExpanded by remember { mutableStateOf(false) }

                            // Whole Theme Presets Dropdown Menu
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (isEditingDay) currentStrings.dayThemePresetLabel else currentStrings.nightThemePresetLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isEditingDay) AmberSafety500 else BlueTransit
                                )

                                ExposedDropdownMenuBox(
                                    expanded = wholeThemeDropdownExpanded,
                                    onExpandedChange = { wholeThemeDropdownExpanded = it },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = currentPresetLabel,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text(currentStrings.themePresetCollectionLabel) },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = wholeThemeDropdownExpanded) },
                                        modifier = Modifier
                                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth()
                                            .testTag(if (isEditingDay) "day_theme_preset_dropdown" else "night_theme_preset_dropdown"),
                                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                    )

                                    ExposedDropdownMenu(
                                        expanded = wholeThemeDropdownExpanded,
                                        onDismissRequest = { wholeThemeDropdownExpanded = false },
                                        modifier = Modifier.heightIn(max = 380.dp)
                                    ) {
                                        availablePresets.forEach { preset ->
                                            val isSelected = preset.palette == activePalette
                                            val cleanTag = "preset_" + preset.id

                                            DropdownMenuItem(
                                                text = {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = preset.localizedName(currentStrings),
                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                                color = if (isSelected) AmberSafety500 else MaterialTheme.colorScheme.onSurface
                                                            )
                                                            Text(
                                                                text = preset.localizedDescription(currentStrings),
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        if (isSelected) {
                                                            Icon(
                                                                imageVector = Icons.Default.CheckCircle,
                                                                contentDescription = null,
                                                                tint = AmberSafety500,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                },
                                                onClick = {
                                                    wholeThemeDropdownExpanded = false
                                                    if (isEditingDay) {
                                                        customDayPaletteState = preset.palette
                                                        viewModel.updateDriverSettings(
                                                            currentSettings.copy(customDayColorsJson = preset.palette.toJson())
                                                        )
                                                    } else {
                                                        customNightPaletteState = preset.palette
                                                        viewModel.updateDriverSettings(
                                                            currentSettings.copy(customNightColorsJson = preset.palette.toJson())
                                                        )
                                                    }
                                                },
                                                modifier = Modifier.testTag(cleanTag)
                                            )
                                        }
                                    }
                                }
                            }

                            // Sync Day/Night Toggle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = currentStrings.syncDayNightColorsLabel,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = currentStrings.syncDayNightColorsSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = customThemeSyncDayNightState,
                                    onCheckedChange = { synced ->
                                        customThemeSyncDayNightState = synced
                                        if (synced) {
                                            if (isEditingDay) {
                                                customNightPaletteState = customDayPaletteState
                                                viewModel.updateDriverSettings(
                                                    currentSettings.copy(
                                                        customThemeSyncDayNight = true,
                                                        customNightColorsJson = customDayPaletteState.toJson()
                                                    )
                                                )
                                            } else {
                                                customDayPaletteState = customNightPaletteState
                                                viewModel.updateDriverSettings(
                                                    currentSettings.copy(
                                                        customThemeSyncDayNight = true,
                                                        customDayColorsJson = customNightPaletteState.toJson()
                                                    )
                                                )
                                            }
                                        } else {
                                            viewModel.updateDriverSettings(
                                                currentSettings.copy(customThemeSyncDayNight = false)
                                            )
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = EmeraldOnDuty,
                                        checkedBorderColor = EmeraldOnDuty,
                                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        uncheckedBorderColor = MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier.testTag("sync_day_night_colors_switch")
                                )
                            }

                            // Individual Color Element Customizer Header
                            Text(
                                text = String.format(currentStrings.customizeIndividualElementsFormat, if (isEditingDay) currentStrings.themeDayLabel else currentStrings.themeNightLabel),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            data class CategoryEntry(val key: String, val label: String, val hex: String, val defaultHex: String)

                            // List of 10 customizable theme colors
                            val categories = listOf(
                                CategoryEntry("primaryAccent", currentStrings.colorCategoryAccent, activePalette.primaryAccent, activeDefaultPalette.primaryAccent),
                                CategoryEntry("screenBackground", currentStrings.colorCategoryBackground, activePalette.screenBackground, activeDefaultPalette.screenBackground),
                                CategoryEntry("cardSurface", currentStrings.colorCategoryCard, activePalette.cardSurface, activeDefaultPalette.cardSurface),
                                CategoryEntry("primaryText", currentStrings.colorCategoryTextPrimary, activePalette.primaryText, activeDefaultPalette.primaryText),
                                CategoryEntry("mutedText", currentStrings.colorCategoryTextMuted, activePalette.mutedText, activeDefaultPalette.mutedText),
                                CategoryEntry("cardBorder", currentStrings.colorCategoryBorder, activePalette.cardBorder, activeDefaultPalette.cardBorder),
                                CategoryEntry("statusGood", currentStrings.colorCategoryStatusGood, activePalette.statusGood, activeDefaultPalette.statusGood),
                                CategoryEntry("statusTransit", currentStrings.colorCategoryStatusTransit, activePalette.statusTransit, activeDefaultPalette.statusTransit),
                                CategoryEntry("statusWarning", currentStrings.colorCategoryStatusWarning, activePalette.statusWarning, activeDefaultPalette.statusWarning),
                                CategoryEntry("statusViolation", currentStrings.colorCategoryStatusViolation, activePalette.statusViolation, activeDefaultPalette.statusViolation)
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                categories.forEach { cat ->
                                    val swatchColor = CustomThemePalette.parseHexColor(cat.hex, AmberSafety500)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                                            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                            .clickable {
                                                activeEditColorKey = cat.key
                                                activeEditColorLabel = cat.label
                                                activeEditColorInitialHex = cat.hex
                                                activeEditColorDefaultHex = cat.defaultHex
                                                activeEditColorIsDay = isEditingDay
                                            }
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                            .testTag("color_row_${cat.key}"),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(swatchColor)
                                                    .border(1.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f), CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = cat.label,
                                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = cat.hex.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = AmberSafety500
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = String.format(currentStrings.editColorCategoryDescFormat, cat.label),
                                            tint = AmberSafety500,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
            AppInfoFooter(strings = currentStrings)
            Spacer(modifier = Modifier.height(96.dp))
        }

        Spacer(modifier = Modifier.height(96.dp))
    }
}

    // Dialog: Re-run Initial Cab Setup Wizard from Settings
    if (showSetupWizardDialog) {
        FirstLaunchSetupWizardDialog(
            currentSettings = currentSettings,
            onSaveSettings = { updatedSettings ->
                viewModel.updateDriverSettings(updatedSettings)
                driverName = updatedSettings.driverName
                carrierName = updatedSettings.carrierName
                usdotNumber = updatedSettings.usdotNumber
                baseOfOperations = updatedSettings.defaultBaseOfOperations
                defaultTruck = updatedSettings.defaultTruckNumber
                defaultTrailer = updatedSettings.defaultTrailerNumber
                enableLoadCounter = updatedSettings.enableLoadCounter
                showPayTabState = updatedSettings.showPayTab
                showFuelTabState = updatedSettings.showFuelTab
                persistentNotificationEnabled = updatedSettings.persistentNotificationEnabled
                persistentNotificationIntervalMinutes = updatedSettings.persistentNotificationIntervalMinutes.coerceIn(1, 60)
                persistentNotificationIntervalInput = persistentNotificationIntervalMinutes.toString()
                terminalLatitude = String.format(Locale.US, "%.5f", updatedSettings.terminalLatitude)
                terminalLongitude = String.format(Locale.US, "%.5f", updatedSettings.terminalLongitude)
                noaaLatitude = String.format(Locale.US, "%.5f", updatedSettings.noaaLatitude)
                noaaLongitude = String.format(Locale.US, "%.5f", updatedSettings.noaaLongitude)
                saveSuccessMessage = currentStrings.settingsSavedFeedback
                showSetupWizardDialog = false
            },
            onSkip = {
                showSetupWizardDialog = false
            },
            onAcquireGpsLocation = {
                viewModel.acquireCurrentGpsLocation()
            }
        )
    }

    // Dialog: Add New Motor Carrier Profile
    if (showAddCarrierDialog) {
        var addCarrierError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = {
                showAddCarrierDialog = false
                addCarrierError = null
            },
            title = { Text(currentStrings.addCarrierDialogTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = currentStrings.carrierDialogMandatoryNotice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = newCarrierName,
                        onValueChange = {
                            newCarrierName = it
                            addCarrierError = null
                        },
                        label = { Text("${currentStrings.carrierNameFieldLabel} *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_carrier_name_input")
                    )
                    OutlinedTextField(
                        value = newCarrierUsdot,
                        onValueChange = {
                            newCarrierUsdot = it
                            addCarrierError = null
                        },
                        label = { Text("${currentStrings.carrierUsdotFieldLabel} *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_carrier_usdot_input")
                    )
                    OutlinedTextField(
                        value = newCarrierBase,
                        onValueChange = { newCarrierBase = it },
                        label = { Text(currentStrings.carrierTerminalFieldLabel) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("add_carrier_base_input")
                    )
                    if (addCarrierError != null) {
                        Text(
                            text = addCarrierError!!,
                            color = ViolationRed,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.testTag("add_carrier_error_text")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCarrierName.isBlank()) {
                            addCarrierError = currentStrings.wizardErrorCarrierNameRequired
                        } else if (newCarrierUsdot.isBlank()) {
                            addCarrierError = currentStrings.carrierUsdotRequiredError
                        } else {
                            viewModel.addCarrierProfile(newCarrierName.trim(), newCarrierUsdot.trim(), newCarrierBase.trim())
                            newCarrierName = ""
                            newCarrierUsdot = ""
                            newCarrierBase = ""
                            addCarrierError = null
                            showAddCarrierDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    modifier = Modifier.testTag("confirm_add_carrier_button")
                ) {
                    Text(currentStrings.addCarrierButtonLabel, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddCarrierDialog = false
                    addCarrierError = null
                }) {
                    Text(currentStrings.cancel)
                }
            }
        )
    }

    // Dialog: Edit Motor Carrier Profile
    carrierForEdit?.let { editingProfile ->
        var editName by remember(editingProfile.id) { mutableStateOf(editingProfile.carrierName) }
        var editUsdot by remember(editingProfile.id) { mutableStateOf(editingProfile.usdotNumber) }
        var editBase by remember(editingProfile.id) { mutableStateOf(editingProfile.baseOfOperations) }
        var editCarrierError by remember(editingProfile.id) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { carrierForEdit = null },
            title = { Text(currentStrings.editCarrierTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = currentStrings.editCarrierSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = editName,
                        onValueChange = {
                            editName = it
                            editCarrierError = null
                        },
                        label = { Text("${currentStrings.carrierNameFieldLabel} *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_carrier_name_input")
                    )
                    OutlinedTextField(
                        value = editUsdot,
                        onValueChange = {
                            editUsdot = it
                            editCarrierError = null
                        },
                        label = { Text("${currentStrings.carrierUsdotFieldLabel} *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_carrier_usdot_input")
                    )
                    OutlinedTextField(
                        value = editBase,
                        onValueChange = { editBase = it },
                        label = { Text(currentStrings.carrierTerminalFieldLabel) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("edit_carrier_base_input")
                    )
                    if (editCarrierError != null) {
                        Text(
                            text = editCarrierError!!,
                            color = ViolationRed,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.testTag("edit_carrier_error_text")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isBlank()) {
                            editCarrierError = currentStrings.wizardErrorCarrierNameRequired
                        } else if (editUsdot.isBlank()) {
                            editCarrierError = currentStrings.carrierUsdotRequiredError
                        } else {
                            val updatedProfile = editingProfile.copy(
                                carrierName = editName.trim(),
                                usdotNumber = editUsdot.trim(),
                                baseOfOperations = editBase.trim()
                            )
                            viewModel.updateCarrierProfile(updatedProfile)
                            if (editingProfile.carrierName == carrierName) {
                                carrierName = editName.trim()
                                usdotNumber = editUsdot.trim()
                                if (editBase.isNotBlank()) {
                                    baseOfOperations = editBase.trim()
                                }
                            }
                            carrierForEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    modifier = Modifier.testTag("save_carrier_edit_button")
                ) {
                    Text(currentStrings.save, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { carrierForEdit = null },
                    modifier = Modifier.testTag("cancel_carrier_edit_button")
                ) {
                    Text(currentStrings.cancel)
                }
            }
        )
    }

    // Profile Switcher Dialog
    if (showProfileSwitcherDialog) {
        ProfileSwitcherDialog(
            viewModel = viewModel,
            onDismiss = { showProfileSwitcherDialog = false },
            onOpenMergeDialog = {
                showProfileSwitcherDialog = false
                showProfileMergeDialog = true
            }
        )
    }

    // Profile Merge Dialog
    if (showProfileMergeDialog) {
        ProfileMergeDialog(
            viewModel = viewModel,
            onDismiss = { showProfileMergeDialog = false },
            onMergeCompleted = { msg ->
                saveSuccessMessage = msg
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                showProfileMergeDialog = false
            }
        )
    }

    // Add Profile Dialog
    if (showAddProfileDialog) {
        CreateProfileDialog(
            strings = currentStrings,
            onConfirm = { name, truck, pin ->
                viewModel.createNewDriverProfile(name, pin, truck) {
                    showAddProfileDialog = false
                }
            },
            onDismiss = { showAddProfileDialog = false }
        )
    }

    // Verify Current Profile PIN before Change or Clear
    if (showVerifyCurrentPinForAction != null) {
        val pendingAction = showVerifyCurrentPinForAction!!
        ProfilePinDialog(
            title = currentStrings.verifyCurrentPinTitle,
            subtitle = currentStrings.verifyCurrentPinSubtitle,
            expectedPin = currentSettings.pinCode,
            strings = currentStrings,
            onPinConfirmed = {
                showVerifyCurrentPinForAction = null
                if (pendingAction == "CLEAR") {
                    viewModel.updateProfilePin(currentSettings.id, "")
                    saveSuccessMessage = currentStrings.settingsPinClearedToast
                    Toast.makeText(context, currentStrings.settingsPinClearedToast, Toast.LENGTH_SHORT).show()
                } else {
                    showEditPinDialog = true
                }
            },
            onDismiss = { showVerifyCurrentPinForAction = null }
        )
    }

    // Edit Current Profile PIN Dialog
    if (showEditPinDialog) {
        ProfilePinDialog(
            title = if (currentSettings.pinCode.isNotBlank()) currentStrings.changePinButton else currentStrings.setPinButton,
            subtitle = currentStrings.settingsEnterPinPromptSubtitle,
            expectedPin = null,
            strings = currentStrings,
            onPinConfirmed = { newPin ->
                val finalPin = if (newPin == "0000") "" else newPin
                viewModel.updateProfilePin(currentSettings.id, finalPin)
                showEditPinDialog = false
                val feedback = if (finalPin.isBlank()) currentStrings.settingsPinClearedToast else currentStrings.settingsPinUpdatedToast
                saveSuccessMessage = feedback
                Toast.makeText(context, feedback, Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showEditPinDialog = false }
        )
    }

    // PIN Prompt When Switching to Protected Profile from Settings
    if (pinPromptForSwitchTarget != null) {
        val target = pinPromptForSwitchTarget!!
        ProfilePinDialog(
            title = String.format(currentStrings.profileEnterPinForTitle, target.driverName.ifBlank { String.format(currentStrings.activeDriverChipFormat, target.id) }),
            subtitle = currentStrings.profileProtectedSubtitle,
            expectedPin = target.pinCode,
            strings = currentStrings,
            onPinConfirmed = { pin ->
                viewModel.switchProfile(target.id, pin) { success, _ ->
                    if (success) {
                        pinPromptForSwitchTarget = null
                    }
                }
            },
            onDismiss = { pinPromptForSwitchTarget = null }
        )
    }

    // Delete Profile Confirmation Dialog
    if (profileToDelete != null) {
        val p = profileToDelete!!
        AlertDialog(
            onDismissRequest = { profileToDelete = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = ViolationRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(currentStrings.deleteProfileTitle, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = String.format(currentStrings.profileDeleteConfirmMessageFormat, p.driverName.ifBlank { String.format(currentStrings.activeDriverChipFormat, p.id) }),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = p.id
                        profileToDelete = null
                        viewModel.deleteDriverProfile(id) {
                            saveSuccessMessage = currentStrings.profileStatusDeletedToast
                            Toast.makeText(context, currentStrings.profileStatusDeletedToast, Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ViolationRed)
                ) {
                    Text(currentStrings.delete, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { profileToDelete = null }) {
                    Text(currentStrings.cancel)
                }
            }
        )
    }

    // Dialog: Interactive Color Wheel & Hex Picker for Custom Theme
    if (activeEditColorKey != null) {
        ColorWheelPickerDialog(
            title = activeEditColorLabel,
            initialHex = activeEditColorInitialHex,
            defaultHex = activeEditColorDefaultHex,
            appLanguage = currentSettings.appLanguage,
            onColorSelected = { newHex ->
                val isDay = activeEditColorIsDay
                val key = activeEditColorKey

                var newDay = customDayPaletteState
                var newNight = customNightPaletteState

                if (isDay) {
                    newDay = when (key) {
                        "primaryAccent" -> newDay.copy(primaryAccent = newHex)
                        "screenBackground" -> newDay.copy(screenBackground = newHex)
                        "cardSurface" -> newDay.copy(cardSurface = newHex)
                        "primaryText" -> newDay.copy(primaryText = newHex)
                        "mutedText" -> newDay.copy(mutedText = newHex)
                        "cardBorder" -> newDay.copy(cardBorder = newHex)
                        "statusGood" -> newDay.copy(statusGood = newHex)
                        "statusTransit" -> newDay.copy(statusTransit = newHex)
                        "statusWarning" -> newDay.copy(statusWarning = newHex)
                        "statusViolation" -> newDay.copy(statusViolation = newHex)
                        else -> newDay
                    }
                } else {
                    newNight = when (key) {
                        "primaryAccent" -> newNight.copy(primaryAccent = newHex)
                        "screenBackground" -> newNight.copy(screenBackground = newHex)
                        "cardSurface" -> newNight.copy(cardSurface = newHex)
                        "primaryText" -> newNight.copy(primaryText = newHex)
                        "mutedText" -> newNight.copy(mutedText = newHex)
                        "cardBorder" -> newNight.copy(cardBorder = newHex)
                        "statusGood" -> newNight.copy(statusGood = newHex)
                        "statusTransit" -> newNight.copy(statusTransit = newHex)
                        "statusWarning" -> newNight.copy(statusWarning = newHex)
                        "statusViolation" -> newNight.copy(statusViolation = newHex)
                        else -> newNight
                    }
                }

                customDayPaletteState = newDay
                customNightPaletteState = newNight
                activeEditColorKey = null

                viewModel.updateDriverSettings(
                    currentSettings.copy(
                        customDayColorsJson = newDay.toJson(),
                        customNightColorsJson = newNight.toJson()
                    )
                )
            },
            onDismissRequest = { activeEditColorKey = null }
        )
    }

    if (showGeofencePrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showGeofencePrivacyDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldOnDuty)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(currentStrings.geofencingPrivacyDialogTitle, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = currentStrings.geofencingPrivacyDialogMessage,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showGeofencePrivacyDialog = false
                        locationPermissionLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnDuty)
                ) {
                    Text(currentStrings.continueToPermissionButton, fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGeofencePrivacyDialog = false }) {
                    Text(currentStrings.hideCancelButton)
                }
            }
        )
    }

    if (showBackgroundPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showBackgroundPermissionRationale = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = AmberSafety500)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(currentStrings.backgroundGpsRequiredTitle, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = currentStrings.settingsBackgroundLocationRationale,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBackgroundPermissionRationale = false
                        backgroundLocationPermissionLauncher.launch(android.Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500)
                ) {
                    Text(currentStrings.allowAllTheTimeButton, fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showBackgroundPermissionRationale = false
                        viewModel.updateDriverSettings(currentSettings.copy(geofencingEnabled = true))
                    }
                ) {
                    Text(currentStrings.skipBackgroundButton, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}
}

@Composable
private fun MinuteIntervalEntryField(
    value: String,
    onValueChange: (String) -> Unit,
    minutesLabel: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val parsed = value.toIntOrNull()
    val isOutOfRange = value.isNotBlank() && (parsed == null || parsed !in 1..60)
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            onValueChange(raw.filter { it.isDigit() }.take(3))
        },
        label = { Text("$minutesLabel (1–60)") },
        supportingText = {
            Text(
                text = "$minutesLabel: 1–60",
                style = MaterialTheme.typography.labelSmall
            )
        },
        isError = isOutOfRange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}
