package com.danielsapps.airmile1337.ui.components

import android.Manifest
import android.location.Location
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.danielsapps.airmile1337.data.model.CarrierProfile
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.BlueTransit
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.theme.ViolationRed
import com.danielsapps.airmile1337.util.AppLocalization
import com.danielsapps.airmile1337.util.BackupStorageHelper
import com.danielsapps.airmile1337.util.TerminalPresets
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.launch

/**
 * Unified First-Launch Setup Wizard Dialog.
 *
 * Streamlines initial app onboarding into a smooth 5-step flow:
 * 0. Welcome & Optional 14-Feature Overview
 * 1. Language, Operating Country (USA / Canada) & Weekly Cycle Rule (70h/8d, 60h/7d, CA 70h/7d)
 * 2. Driver Identity, Home Terminal Address, Offline GPS Lookup & Auto-Detected Time Zone Lock
 * 3. Motor Carrier Selection & Addition (USDOT / NSC-CVOR)
 * 4. Driver 4-Digit PIN Security (Individual or All 3 Scopes: App Launch, Inspection, Payroll) & Multi-Driver Tablet Mode
 * 5. Cab Tools (Pay Tab, Fuel Tab, Shift Load Counter), Live Duty Notifications, Geofencing & Automatic Backups
 */
@Composable
fun FirstLaunchSetupWizardDialog(
    currentSettings: DriverSettingsEntity,
    onSaveSettings: (DriverSettingsEntity) -> Unit,
    onSkip: () -> Unit,
    onAcquireGpsLocation: (suspend () -> Location?)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val totalSteps = 5
    var currentStep by remember { mutableIntStateOf(0) }
    var showCapabilitiesOverviewDialog by remember { mutableStateOf(false) }

    // Step 1: Language, Country Jurisdiction & Weekly Cycle Rule
    var selectedLanguage by remember {
        mutableStateOf(currentSettings.appLanguage.ifBlank { AppLocalization.LANGUAGE_EN })
    }
    var selectedCountry by remember {
        mutableStateOf(currentSettings.countryMode.ifBlank { DriverSettingsEntity.COUNTRY_USA })
    }
    var selectedCycleRule by remember {
        mutableStateOf(
            if (currentSettings.countryMode == DriverSettingsEntity.COUNTRY_CANADA) {
                DriverSettingsEntity.CYCLE_CA_70H_7D
            } else {
                currentSettings.weeklyCycleRule.ifBlank { DriverSettingsEntity.CYCLE_US_70H_8D }
            }
        )
    }

    val strings = remember(selectedLanguage) {
        AppLocalization.getStrings(selectedLanguage, context)
    }
    val availableLanguages = remember { AppLocalization.getAllLanguages(context) }

    // Step 2: Driver & Home Terminal info + Offline GPS & Auto-Detected Time Zone
    var driverNameInput by remember { mutableStateOf(currentSettings.driverName) }
    var terminalAddressInput by remember { mutableStateOf(currentSettings.defaultBaseOfOperations) }
    var terminalLat by remember { mutableDoubleStateOf(currentSettings.terminalLatitude) }
    var terminalLng by remember { mutableDoubleStateOf(currentSettings.terminalLongitude) }
    var lockedTimeZoneId by remember { mutableStateOf(currentSettings.terminalTimeZoneId) }
    var gpsStatusFeedback by remember { mutableStateOf<String?>(null) }
    var defaultTruckInput by remember { mutableStateOf(currentSettings.defaultTruckNumber) }
    var defaultTrailerInput by remember { mutableStateOf(currentSettings.defaultTrailerNumber) }

    val detectedTimeZoneId = remember(terminalAddressInput, terminalLat, terminalLng) {
        TerminalPresets.detectTimeZoneId(terminalAddressInput, terminalLat, terminalLng)
    }
    val effectiveTimeZoneId = lockedTimeZoneId.takeIf { it.isNotBlank() }
        ?: detectedTimeZoneId
        ?: java.time.ZoneId.systemDefault().id

    // Step 3: Carrier management
    fun parseCarriers(json: String, defName: String, defDot: String, defBase: String): List<CarrierProfile> {
        if (json.isBlank()) {
            return if (defName.isNotBlank() || defDot.isNotBlank()) {
                listOf(CarrierProfile(id = "default", carrierName = defName, usdotNumber = defDot, baseOfOperations = defBase))
            } else emptyList()
        }
        return json.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size >= 4) {
                CarrierProfile(id = parts[0], carrierName = parts[1], usdotNumber = parts[2], baseOfOperations = parts[3])
            } else if (parts.size >= 3) {
                CarrierProfile(id = UUID.randomUUID().toString(), carrierName = parts[0], usdotNumber = parts[1], baseOfOperations = parts[2])
            } else null
        }
    }

    var carrierList by remember {
        mutableStateOf(
            parseCarriers(
                currentSettings.carrierProfilesJson,
                currentSettings.carrierName,
                currentSettings.usdotNumber,
                currentSettings.defaultBaseOfOperations
            )
        )
    }
    var selectedCarrierId by remember {
        mutableStateOf(carrierList.firstOrNull { it.carrierName == currentSettings.carrierName }?.id ?: carrierList.firstOrNull()?.id ?: "")
    }
    var newCarrierName by remember { mutableStateOf("") }
    var newCarrierUsdot by remember { mutableStateOf("") }
    var newCarrierBase by remember { mutableStateOf("") }
    var isAddingCarrierInline by remember { mutableStateOf(carrierList.isEmpty()) }
    var carrierErrorMessage by remember { mutableStateOf<String?>(null) }

    // Step 4: Driver PIN Protection (Standalone & Multi-Profile) & Shared Tablet Mode
    var pinCodeInput by remember { mutableStateOf(currentSettings.pinCode) }
    var pinRequireAppLaunch by remember { mutableStateOf(currentSettings.pinRequireOnAppLaunch) }
    var pinRequireInspectionExit by remember { mutableStateOf(currentSettings.pinRequireOnInspectionExit) }
    var pinRequirePayrollTab by remember { mutableStateOf(currentSettings.pinRequireOnPayrollTab) }
    var showPinEntryDialog by remember { mutableStateOf(false) }
    var isMultiProfile by remember { mutableStateOf(currentSettings.isMultiProfileEnabled) }
    var isSharedFleet by remember { mutableStateOf(currentSettings.isSharedFleetEnabled) }

    // Step 5: Cab Tools, Notifications, Geofencing & Scheduled Backups
    var showPayTab by remember { mutableStateOf(currentSettings.showPayTab) }
    var showFuelTab by remember { mutableStateOf(currentSettings.showFuelTab) }
    var showDvirTab by remember { mutableStateOf(currentSettings.showDvirTab) }
    var enableLoadCounter by remember { mutableStateOf(currentSettings.enableLoadCounter) }

    var persistentNotificationEnabled by remember { mutableStateOf(currentSettings.persistentNotificationEnabled) }
    var persistentNotificationIntervalInput by remember {
        mutableStateOf(currentSettings.persistentNotificationIntervalMinutes.coerceIn(1, 60).toString())
    }
    var showSamsungPriorityDialog by remember { mutableStateOf(false) }
    var isNotificationPermissionGranted by remember {
        mutableStateOf(BackupStorageHelper.isNotificationPermissionGranted(context))
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isNotificationPermissionGranted = granted
        if (granted) {
            persistentNotificationEnabled = true
        }
    }

    var geofencingEnabled by remember { mutableStateOf(currentSettings.geofencingEnabled) }
    var showBackgroundRationaleDialog by remember { mutableStateOf(false) }

    val backgroundLocationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        geofencingEnabled = granted
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            showBackgroundRationaleDialog = true
        } else {
            geofencingEnabled = false
        }
    }

    var scheduledBackupEnabled by remember { mutableStateOf(currentSettings.scheduledBackupEnabled) }
    var scheduledBackupFreq by remember { mutableStateOf(currentSettings.scheduledBackupFrequency) }
    var backupFolderUri by remember { mutableStateOf(currentSettings.backupFolderUri) }
    var backupFolderDisplayName by remember { mutableStateOf(currentSettings.backupFolderDisplayName) }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            BackupStorageHelper.takePersistablePermission(context, treeUri)
            val displayName = BackupStorageHelper.getFolderDisplayName(context, treeUri.toString())
            backupFolderUri = treeUri.toString()
            backupFolderDisplayName = displayName
            scheduledBackupEnabled = true
        }
    }

    var stepValidationError by remember { mutableStateOf<String?>(null) }

    fun finishAndSave() {
        // Auto-save inline carrier if entered
        var finalCarrierList = carrierList
        var finalSelectedCarrierId = selectedCarrierId
        if (isAddingCarrierInline && newCarrierName.isNotBlank() && newCarrierUsdot.isNotBlank()) {
            val newProfile = CarrierProfile(
                id = UUID.randomUUID().toString(),
                carrierName = newCarrierName.trim(),
                usdotNumber = newCarrierUsdot.trim(),
                baseOfOperations = newCarrierBase.trim().ifBlank { terminalAddressInput.trim() }
            )
            finalCarrierList = finalCarrierList + newProfile
            finalSelectedCarrierId = newProfile.id
        }

        val activeCarrier = finalCarrierList.find { it.id == finalSelectedCarrierId } ?: finalCarrierList.firstOrNull()
        val serializedCarriers = finalCarrierList.joinToString(";") { "${it.id}|${it.carrierName}|${it.usdotNumber}|${it.baseOfOperations}" }

        val finalZoneId = lockedTimeZoneId.ifBlank {
            TerminalPresets.detectTimeZoneId(terminalAddressInput.trim(), terminalLat, terminalLng) ?: ""
        }

        val updated = currentSettings.copy(
            appLanguage = selectedLanguage,
            hasPromptedLanguageSelection = true,
            countryMode = selectedCountry,
            hasPromptedCountrySelection = true,
            weeklyCycleRule = if (selectedCountry == DriverSettingsEntity.COUNTRY_CANADA) {
                DriverSettingsEntity.CYCLE_CA_70H_7D
            } else {
                selectedCycleRule
            },
            driverName = driverNameInput.trim(),
            defaultBaseOfOperations = terminalAddressInput.trim(),
            terminalLatitude = terminalLat,
            terminalLongitude = terminalLng,
            terminalTimeZoneId = finalZoneId,
            noaaLatitude = terminalLat,
            noaaLongitude = terminalLng,
            selectedPresetName = "Home Terminal",
            defaultTruckNumber = defaultTruckInput.trim(),
            defaultTrailerNumber = defaultTrailerInput.trim(),
            carrierName = activeCarrier?.carrierName ?: currentSettings.carrierName,
            usdotNumber = activeCarrier?.usdotNumber ?: currentSettings.usdotNumber,
            carrierProfilesJson = serializedCarriers,
            pinCode = pinCodeInput.trim(),
            pinRequireOnAppLaunch = pinRequireAppLaunch,
            pinRequireOnInspectionExit = pinRequireInspectionExit,
            pinRequireOnPayrollTab = pinRequirePayrollTab,
            isMultiProfileEnabled = isMultiProfile,
            isSharedFleetEnabled = isSharedFleet,
            showPayTab = showPayTab,
            showFuelTab = showFuelTab,
            showDvirTab = showDvirTab,
            enableLoadCounter = enableLoadCounter,
            persistentNotificationEnabled = persistentNotificationEnabled,
            persistentNotificationIntervalMinutes = persistentNotificationIntervalInput.toIntOrNull()?.coerceIn(1, 60)
                ?: currentSettings.persistentNotificationIntervalMinutes.coerceIn(1, 60),
            geofencingEnabled = geofencingEnabled,
            scheduledBackupEnabled = scheduledBackupEnabled,
            scheduledBackupFrequency = scheduledBackupFreq,
            backupFolderUri = backupFolderUri,
            backupFolderDisplayName = backupFolderDisplayName,
            hasPromptedInitialSetup = true,
            hasSeenAppFeatures = true
        )
        onSaveSettings(updated)
    }

    fun validateAndAdvance() {
        stepValidationError = null
        when (currentStep) {
            2 -> {
                if (driverNameInput.isBlank()) {
                    stepValidationError = if (selectedCountry == DriverSettingsEntity.COUNTRY_CANADA) {
                        strings.wizardErrorDriverNameRequiredCanada
                    } else {
                        strings.wizardErrorDriverNameRequiredUs
                    }
                    return
                }
                if (terminalAddressInput.isBlank()) {
                    stepValidationError = strings.wizardErrorTerminalAddressRequired
                    return
                }
                currentStep++
            }
            3 -> {
                if (isAddingCarrierInline && newCarrierName.isNotBlank() && newCarrierUsdot.isNotBlank()) {
                    val newProfile = CarrierProfile(
                        id = UUID.randomUUID().toString(),
                        carrierName = newCarrierName.trim(),
                        usdotNumber = newCarrierUsdot.trim(),
                        baseOfOperations = newCarrierBase.trim().ifBlank { terminalAddressInput.trim() }
                    )
                    carrierList = (carrierList + newProfile).toMutableList()
                    selectedCarrierId = newProfile.id
                    newCarrierName = ""
                    newCarrierUsdot = ""
                    newCarrierBase = ""
                    isAddingCarrierInline = false
                }
                currentStep++
            }
            else -> {
                currentStep++
            }
        }
    }

    if (showPinEntryDialog) {
        ProfilePinDialog(
            title = if (pinCodeInput.isNotBlank()) strings.changePinButton else strings.setPinButton,
            subtitle = strings.settingsEnterPinPromptSubtitle,
            expectedPin = null,
            strings = strings,
            onPinConfirmed = { entered ->
                pinCodeInput = if (entered == "0000") "" else entered
                showPinEntryDialog = false
            },
            onDismiss = { showPinEntryDialog = false }
        )
    }

    if (showCapabilitiesOverviewDialog) {
        AppFeaturesFirstLaunchDialog(
            onDismiss = { showCapabilitiesOverviewDialog = false },
            strings = strings
        )
    }

    AlertDialog(
        onDismissRequest = { /* Modal must be acted on */ },
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .heightIn(max = 720.dp)
            .testTag("first_launch_setup_wizard_dialog"),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AmberSafety500.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (currentStep) {
                                1 -> Icons.Default.Public
                                2 -> Icons.Default.Person
                                3 -> Icons.Default.Business
                                4 -> Icons.Default.Security
                                5 -> Icons.Default.Tune
                                else -> Icons.Default.Tune
                            },
                            contentDescription = null,
                            tint = AmberSafety500,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentStep == 0) {
                                strings.wizardWelcomeTitle
                            } else {
                                String.format(strings.wizardCabSetupTitle, currentStep, totalSteps)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = when (currentStep) {
                                0 -> strings.wizardOptInPrompt
                                1 -> strings.wizardStepLangCountryTitle
                                2 -> strings.wizardStep1Title
                                3 -> strings.wizardStep2Title
                                4 -> strings.wizardSecurityAndProfilesTitle
                                5 -> strings.wizardToolsAlertsBackupsTitle
                                else -> strings.wizardWelcomeTitle
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Interactive Step Progress Bar for Steps 1..5
                if (currentStep in 1..totalSteps) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (stepIdx in 1..totalSteps) {
                            val isCompleted = stepIdx < currentStep
                            val isActive = stepIdx == currentStep
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        when {
                                            isActive -> AmberSafety500
                                            isCompleted -> EmeraldOnDuty
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .clickable(enabled = stepIdx < currentStep) {
                                        stepValidationError = null
                                        currentStep = stepIdx
                                    }
                            )
                        }
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (stepValidationError != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(ViolationRed.copy(alpha = 0.15f))
                            .border(1.dp, ViolationRed.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = ViolationRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stepValidationError!!,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = ViolationRed
                        )
                    }
                }

                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "wizard_step_content"
                ) { step ->
                    when (step) {
                        0 -> {
                            // Step 0: Welcome Opt-in + Quick Language Pill + Optional Capabilities Overview
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Quick Language Selector Bar right on the Welcome screen
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Translate,
                                        contentDescription = null,
                                        tint = AmberSafety500,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    availableLanguages.forEach { lang ->
                                        val isSelected = selectedLanguage == lang.code
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { selectedLanguage = lang.code },
                                            label = {
                                                Text(
                                                    text = lang.nativeName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AmberSafety500.copy(alpha = 0.2f),
                                                selectedLabelColor = AmberSafety500
                                            )
                                        )
                                    }
                                }

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = strings.wizardOptInPrompt,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = strings.wizardOptInDesc,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AmberSafety500.copy(alpha = 0.1f))
                                        .border(1.dp, AmberSafety500.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Tune, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.wizardOptInTimeEstimate,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showCapabilitiesOverviewDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wizard_view_capabilities_button")
                                ) {
                                    Icon(Icons.Default.Security, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.wizardViewAllCapabilitiesButton,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }

                        1 -> {
                            // Step 1: Language, Country Jurisdiction & Weekly Cycle Rule
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = strings.wizardStepLangCountryDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // 1A: Display Language Chips
                                Text(
                                    text = strings.selectLanguageTitle.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AmberSafety500
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    availableLanguages.forEach { option ->
                                        val isSelected = selectedLanguage == option.code
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { selectedLanguage = option.code },
                                            label = {
                                                Text(
                                                    text = option.nativeName,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AmberSafety500.copy(alpha = 0.2f),
                                                selectedLabelColor = AmberSafety500
                                            ),
                                            modifier = Modifier.testTag("wizard_lang_${option.code}")
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                // 1B: Operating Country (USA vs Canada)
                                Text(
                                    text = strings.wizardJurisdictionSectionLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AmberSafety500
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val isUsa = selectedCountry == DriverSettingsEntity.COUNTRY_USA
                                    val isCanada = selectedCountry == DriverSettingsEntity.COUNTRY_CANADA

                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isUsa) AmberSafety500.copy(alpha = 0.15f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                        ),
                                        border = BorderStroke(
                                            width = if (isUsa) 2.dp else 1.dp,
                                            color = if (isUsa) AmberSafety500 else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                selectedCountry = DriverSettingsEntity.COUNTRY_USA
                                                if (selectedCycleRule == DriverSettingsEntity.CYCLE_CA_70H_7D) {
                                                    selectedCycleRule = DriverSettingsEntity.CYCLE_US_70H_8D
                                                }
                                            }
                                            .testTag("country_option_usa")
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(strings.wizardJurisdictionUsaTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text(strings.wizardJurisdictionUsaDesc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }

                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isCanada) AmberSafety500.copy(alpha = 0.15f)
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                        ),
                                        border = BorderStroke(
                                            width = if (isCanada) 2.dp else 1.dp,
                                            color = if (isCanada) AmberSafety500 else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                selectedCountry = DriverSettingsEntity.COUNTRY_CANADA
                                                selectedCycleRule = DriverSettingsEntity.CYCLE_CA_70H_7D
                                            }
                                            .testTag("country_option_canada")
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(strings.wizardJurisdictionCanadaTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text(strings.wizardJurisdictionCanadaDesc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                // 1C: Weekly Cycle Rule
                                Text(
                                    text = strings.wizardWeeklyCycleSectionLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AmberSafety500
                                )

                                if (selectedCountry == DriverSettingsEntity.COUNTRY_USA) {
                                    listOf(
                                        Triple(DriverSettingsEntity.CYCLE_US_70H_8D, strings.wizardUsCycle70h8dTitle, strings.wizardUsCycle70h8dDesc),
                                        Triple(DriverSettingsEntity.CYCLE_US_60H_7D, strings.wizardUsCycle60h7dTitle, strings.wizardUsCycle60h7dDesc)
                                    ).forEach { (ruleKey, title, desc) ->
                                        val isRuleSelected = selectedCycleRule == ruleKey
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isRuleSelected) AmberSafety500.copy(alpha = 0.12f)
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isRuleSelected) AmberSafety500 else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable { selectedCycleRule = ruleKey }
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isRuleSelected,
                                                onClick = { selectedCycleRule = ruleKey },
                                                colors = RadioButtonDefaults.colors(selectedColor = AmberSafety500)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                                Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(EmeraldOnDuty.copy(alpha = 0.12f))
                                            .border(1.dp, EmeraldOnDuty.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = EmeraldOnDuty, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(strings.wizardCanadaCycle70h7dTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                            Text(strings.wizardCanadaCycle70h7dDesc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            // Step 2: Driver Identity, Home Terminal, Offline GPS & Time Zone
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = strings.wizardStep1Desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = driverNameInput,
                                    onValueChange = {
                                        driverNameInput = it
                                        stepValidationError = null
                                    },
                                    label = { Text(strings.wizardDriverNameRequired) },
                                    placeholder = { Text(strings.placeholderDriverExample) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("wizard_input_driver_name")
                                )

                                OutlinedTextField(
                                    value = terminalAddressInput,
                                    onValueChange = {
                                        terminalAddressInput = it
                                        stepValidationError = null
                                        val autoZone = TerminalPresets.detectTimeZoneId(it, terminalLat, terminalLng)
                                        if (autoZone != null) {
                                            lockedTimeZoneId = autoZone
                                        }
                                    },
                                    label = { Text(strings.wizardTerminalAddressRequired) },
                                    placeholder = { Text(if (selectedCountry == DriverSettingsEntity.COUNTRY_CANADA) strings.placeholderTerminalAddressCanada else strings.placeholderTerminalAddressUs) },
                                    maxLines = 2,
                                    modifier = Modifier.fillMaxWidth().testTag("wizard_input_terminal_address")
                                )

                                if (onAcquireGpsLocation != null) {
                                    OutlinedButton(
                                        onClick = {
                                            coroutineScope.launch {
                                                val loc = onAcquireGpsLocation()
                                                if (loc != null) {
                                                    val roundedLat = Math.round(loc.latitude * 100000.0) / 100000.0
                                                    val roundedLng = Math.round(loc.longitude * 100000.0) / 100000.0
                                                    terminalLat = roundedLat
                                                    terminalLng = roundedLng
                                                    val autoZone = TerminalPresets.detectTimeZoneId(terminalAddressInput, roundedLat, roundedLng)
                                                    if (autoZone != null) lockedTimeZoneId = autoZone
                                                    gpsStatusFeedback = String.format(Locale.US, strings.wizardGpsFixFormat, roundedLat, kotlin.math.abs(roundedLng), effectiveTimeZoneId)
                                                } else {
                                                    gpsStatusFeedback = strings.wizardGpsUnavailableMessage
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("wizard_use_gps_terminal_button")
                                    ) {
                                        Icon(Icons.Default.MyLocation, contentDescription = null, tint = EmeraldOnDuty, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.useCurrentGpsOfflineButton, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                }

                                if (gpsStatusFeedback != null) {
                                    Text(
                                        text = gpsStatusFeedback!!,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldOnDuty
                                    )
                                }

                                // Auto-Detected Home Terminal Time Zone Row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            text = strings.homeTerminalTimeZoneTitle,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (lockedTimeZoneId.isNotBlank()) {
                                                String.format(strings.timeZoneLockedFormat, effectiveTimeZoneId)
                                            } else {
                                                String.format(strings.timeZoneAutoDetectedFormat, effectiveTimeZoneId)
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldOnDuty
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            lockedTimeZoneId = if (lockedTimeZoneId == effectiveTimeZoneId) "" else effectiveTimeZoneId
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("wizard_lock_timezone_button")
                                    ) {
                                        Text(
                                            text = if (lockedTimeZoneId == effectiveTimeZoneId && lockedTimeZoneId.isNotBlank()) {
                                                strings.lockedZoneButton
                                            } else {
                                                strings.lockZoneButton
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = defaultTruckInput,
                                        onValueChange = { defaultTruckInput = it },
                                        label = { Text(strings.wizardDefaultTruckOptional) },
                                        placeholder = { Text(strings.placeholderTruckUnitExample) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("wizard_input_default_truck")
                                    )
                                    OutlinedTextField(
                                        value = defaultTrailerInput,
                                        onValueChange = { defaultTrailerInput = it },
                                        label = { Text(strings.wizardDefaultTrailerOptional) },
                                        placeholder = { Text(strings.placeholderTrailerUnit) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("wizard_input_default_trailer")
                                    )
                                }
                            }
                        }

                        3 -> {
                            // Step 3: Motor Carrier Selection & Addition
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = strings.wizardStep2Desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (carrierList.isNotEmpty()) {
                                    Text(strings.wizardSelectCarrierLabel.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AmberSafety500)
                                    carrierList.forEach { carrier ->
                                        val isSelected = carrier.id == selectedCarrierId || (selectedCarrierId.isBlank() && carrier == carrierList.first())
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) AmberSafety500.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                                .border(1.dp, if (isSelected) AmberSafety500 else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                                .clickable { selectedCarrierId = carrier.id }
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Default.Business, contentDescription = null, tint = if (isSelected) AmberSafety500 else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(carrier.carrierName.ifBlank { strings.carrierLabel }, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                                    Text(
                                                        text = if (selectedCountry == DriverSettingsEntity.COUNTRY_CANADA) String.format(strings.carrierNumberShortPrefixCanadaFormat, carrier.usdotNumber) else String.format(strings.carrierNumberShortPrefixUsFormat, carrier.usdotNumber),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            if (isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(EmeraldOnDuty.copy(alpha = 0.15f))
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(strings.profileSwitcherActiveChip, color = EmeraldOnDuty, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }
                                    }
                                }

                                if (isAddingCarrierInline || carrierList.isEmpty()) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(strings.wizardAddCarrierButton.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AmberSafety500)
                                            OutlinedTextField(
                                                value = newCarrierName,
                                                onValueChange = {
                                                    newCarrierName = it
                                                    carrierErrorMessage = null
                                                },
                                                label = { Text(strings.wizardCarrierNameRequired) },
                                                placeholder = { Text(strings.placeholderCarrierName) },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth().testTag("wizard_input_new_carrier_name")
                                            )
                                            OutlinedTextField(
                                                value = newCarrierUsdot,
                                                onValueChange = {
                                                    newCarrierUsdot = it
                                                    carrierErrorMessage = null
                                                },
                                                label = { Text(strings.wizardCarrierNumberRequired) },
                                                placeholder = { Text(strings.placeholderCarrierNumber) },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth().testTag("wizard_input_new_carrier_usdot")
                                            )
                                            OutlinedTextField(
                                                value = newCarrierBase,
                                                onValueChange = { newCarrierBase = it },
                                                label = { Text(strings.wizardCarrierBaseOptional) },
                                                placeholder = { Text(terminalAddressInput.ifBlank { strings.placeholderCityState }) },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth().testTag("wizard_input_new_carrier_base")
                                            )

                                            if (carrierErrorMessage != null) {
                                                Text(carrierErrorMessage!!, color = ViolationRed, style = MaterialTheme.typography.bodySmall)
                                            }

                                            Button(
                                                onClick = {
                                                    if (newCarrierName.isBlank()) {
                                                        carrierErrorMessage = strings.wizardErrorCarrierNameRequired
                                                        return@Button
                                                    }
                                                    if (newCarrierUsdot.isBlank()) {
                                                        carrierErrorMessage = strings.wizardErrorCarrierNumberRequired
                                                        return@Button
                                                    }
                                                    val newP = CarrierProfile(
                                                        id = UUID.randomUUID().toString(),
                                                        carrierName = newCarrierName.trim(),
                                                        usdotNumber = newCarrierUsdot.trim(),
                                                        baseOfOperations = newCarrierBase.trim().ifBlank { terminalAddressInput.trim() }
                                                    )
                                                    carrierList = carrierList + newP
                                                    selectedCarrierId = newP.id
                                                    newCarrierName = ""
                                                    newCarrierUsdot = ""
                                                    newCarrierBase = ""
                                                    isAddingCarrierInline = false
                                                    carrierErrorMessage = null
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth().testTag("wizard_save_new_carrier_button")
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(strings.wizardSaveCarrierButton, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { isAddingCarrierInline = true },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("+ ${strings.wizardAddCarrierButton}")
                                    }
                                }
                            }
                        }

                        4 -> {
                            // Step 4: Driver PIN Security (Standalone & Multi-Profile) & Shared Tablet Mode
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = strings.wizardSecurityAndProfilesDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // 4A: Optional 4-Digit Driver PIN & Scope Toggles
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(
                                                    imageVector = Icons.Default.Lock,
                                                    contentDescription = null,
                                                    tint = if (pinCodeInput.isNotBlank()) EmeraldOnDuty else AmberSafety500,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(strings.pinSecurityTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                                    Text(
                                                        text = if (pinCodeInput.isNotBlank()) strings.pinConfiguredStatus else strings.pinNotSetStatus,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (pinCodeInput.isNotBlank()) EmeraldOnDuty else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                if (pinCodeInput.isNotBlank()) {
                                                    OutlinedButton(
                                                        onClick = { pinCodeInput = "" },
                                                        shape = RoundedCornerShape(8.dp),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                                    ) {
                                                        Text(strings.clearPinButton, style = MaterialTheme.typography.labelSmall, color = ViolationRed)
                                                    }
                                                }
                                                Button(
                                                    onClick = { showPinEntryDialog = true },
                                                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.testTag("wizard_set_pin_button")
                                                ) {
                                                    Text(
                                                        text = if (pinCodeInput.isNotBlank()) strings.changePinButton else strings.setPinButton,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = MaterialTheme.colorScheme.onPrimary
                                                    )
                                                }
                                            }
                                        }

                                        if (pinCodeInput.isNotBlank()) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                            Text(
                                                text = strings.pinScopeSectionTitle,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = AmberSafety500
                                            )

                                            val allThreeEnabled = pinRequireAppLaunch && pinRequireInspectionExit && pinRequirePayrollTab

                                            // Enable All 3 Toggle
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (allThreeEnabled) AmberSafety500.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                    Text(strings.pinScopeEnableAll3Label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                                    Text(strings.pinScopeEnableAll3Desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Switch(
                                                    checked = allThreeEnabled,
                                                    onCheckedChange = { enableAll ->
                                                        pinRequireAppLaunch = enableAll
                                                        pinRequireInspectionExit = enableAll
                                                        pinRequirePayrollTab = enableAll
                                                    },
                                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AmberSafety500),
                                                    modifier = Modifier.testTag("wizard_pin_scope_all_three")
                                                )
                                            }

                                            // Individual Scope 1: Opening the App
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                    Text(strings.pinScopeAppLaunchLabel, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                                    Text(strings.pinScopeAppLaunchDesc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Switch(
                                                    checked = pinRequireAppLaunch,
                                                    onCheckedChange = { pinRequireAppLaunch = it },
                                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldOnDuty),
                                                    modifier = Modifier.testTag("wizard_pin_scope_app_launch")
                                                )
                                            }

                                            // Individual Scope 2: DOT Inspection Mode
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                    Text(strings.pinScopeInspectionLabel, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                                    Text(strings.pinScopeInspectionDesc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Switch(
                                                    checked = pinRequireInspectionExit,
                                                    onCheckedChange = { pinRequireInspectionExit = it },
                                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldOnDuty),
                                                    modifier = Modifier.testTag("wizard_pin_scope_inspection")
                                                )
                                            }

                                            // Individual Scope 3: Payroll / Pay Tab
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                    Text(strings.pinScopePayrollLabel, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                                                    Text(strings.pinScopePayrollDesc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                Switch(
                                                    checked = pinRequirePayrollTab,
                                                    onCheckedChange = {
                                                        pinRequirePayrollTab = it
                                                        if (it) showPayTab = true
                                                    },
                                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldOnDuty),
                                                    modifier = Modifier.testTag("wizard_pin_scope_payroll")
                                                )
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                // 4B: Multi-Driver Shared Cab Mode
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.Group, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(strings.wizardMultiDriverTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text(strings.wizardMultiDriverSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Switch(
                                        checked = isMultiProfile,
                                        onCheckedChange = { isMultiProfile = it },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AmberSafety500),
                                        modifier = Modifier.testTag("wizard_toggle_multi_profile")
                                    )
                                }

                                if (isMultiProfile) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(strings.wizardSharedFleetTitle, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                                Text(strings.wizardSharedFleetSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Switch(
                                                checked = isSharedFleet,
                                                onCheckedChange = { isSharedFleet = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AmberSafety500)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        5 -> {
                            // Step 5: Consolidated Cab Tools (Pay, Fuel, Load Counter), Live Duty Notifications, Geofencing & Backups
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = strings.wizardToolsAlertsBackupsDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // 5A: Optional Cab Tabs & Load Counter
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Default.AttachMoney, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(strings.wizardPayEngineTitle, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                                    Text(strings.wizardPayEngineSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            Switch(
                                                checked = showPayTab,
                                                onCheckedChange = { showPayTab = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AmberSafety500),
                                                modifier = Modifier.testTag("wizard_toggle_pay_tab")
                                            )
                                        }

                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Default.LocalGasStation, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(strings.wizardFuelTrackerTitle, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                                    Text(strings.wizardFuelTrackerSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            Switch(
                                                checked = showFuelTab,
                                                onCheckedChange = { showFuelTab = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AmberSafety500),
                                                modifier = Modifier.testTag("wizard_toggle_fuel_tab")
                                            )
                                        }

                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Default.Assignment, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(strings.settingsShowDvirNavTitle, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                                    Text(strings.settingsShowDvirNavSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            Switch(
                                                checked = showDvirTab,
                                                onCheckedChange = { showDvirTab = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AmberSafety500),
                                                modifier = Modifier.testTag("wizard_toggle_dvir_tab")
                                            )
                                        }

                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(strings.wizardLoadCounterTitle, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                                    Text(strings.wizardLoadCounterSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            Switch(
                                                checked = enableLoadCounter,
                                                onCheckedChange = { enableLoadCounter = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AmberSafety500),
                                                modifier = Modifier.testTag("wizard_toggle_load_counter")
                                            )
                                        }
                                    }
                                }

                                // 5B: Live Duty Notifications & Update Interval
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Default.Notifications, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(strings.wizardNotificationTickerTitle, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                                    Text(strings.wizardNotificationTickerSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            Switch(
                                                checked = persistentNotificationEnabled,
                                                onCheckedChange = { enable ->
                                                    persistentNotificationEnabled = enable
                                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isNotificationPermissionGranted) {
                                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                    }
                                                },
                                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AmberSafety500),
                                                modifier = Modifier.testTag("wizard_toggle_notifications")
                                            )
                                        }

                                        if (persistentNotificationEnabled) {
                                            val parsedInterval = persistentNotificationIntervalInput.toIntOrNull()
                                            val isIntervalInvalid = persistentNotificationIntervalInput.isNotBlank() && (parsedInterval == null || parsedInterval !in 1..60)
                                            OutlinedTextField(
                                                value = persistentNotificationIntervalInput,
                                                onValueChange = { raw ->
                                                    persistentNotificationIntervalInput = raw.filter { it.isDigit() }.take(3)
                                                },
                                                label = { Text("${strings.minutesField} (1–60)") },
                                                supportingText = {
                                                    Text(
                                                        text = "${strings.minutesField}: 1–60",
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                },
                                                isError = isIntervalInvalid,
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("wizard_notif_interval_input")
                                            )

                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isNotificationPermissionGranted) {
                                                Button(
                                                    onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.fillMaxWidth().testTag("wizard_grant_notification_button")
                                                ) {
                                                    Text(strings.wizardGrantNotificationButton, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                                                }
                                            }

                                            if (com.danielsapps.airmile1337.util.DutyNotificationHelper.isSamsungDevice()) {
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Text(
                                                            text = strings.wizardSamsungTitle,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = AmberSafety500
                                                        )
                                                        Text(
                                                            text = String.format(strings.wizardSamsungDesc, strings.notifChannelDutyName),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                        OutlinedButton(
                                                            onClick = { showSamsungPriorityDialog = true },
                                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                            shape = RoundedCornerShape(6.dp),
                                                            modifier = Modifier.fillMaxWidth().testTag("wizard_samsung_channel_settings_button")
                                                        ) {
                                                            Text(strings.wizardSamsungButton, style = MaterialTheme.typography.labelSmall)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 5C: Distance Compliance Geofencing
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(strings.wizardGeofencingGpsTitle, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                                Text(strings.wizardGeofencingGpsSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Switch(
                                            checked = geofencingEnabled,
                                            onCheckedChange = { enable ->
                                                if (enable) {
                                                    locationPermissionLauncher.launch(
                                                        arrayOf(
                                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                                        )
                                                    )
                                                } else {
                                                    geofencingEnabled = false
                                                }
                                            },
                                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AmberSafety500),
                                            modifier = Modifier.testTag("wizard_toggle_geofencing")
                                        )
                                    }
                                }

                                // 5D: Scheduled Automatic Backups
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Default.Schedule, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(strings.scheduledBackupTitle, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                                    Text(strings.scheduledBackupSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            Switch(
                                                checked = scheduledBackupEnabled,
                                                onCheckedChange = { scheduledBackupEnabled = it },
                                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AmberSafety500),
                                                modifier = Modifier.testTag("wizard_toggle_scheduled_backup")
                                            )
                                        }

                                        if (scheduledBackupEnabled) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                listOf("WEEKLY" to strings.scheduledFreqWeekly, "MONTHLY" to strings.scheduledFreqMonthly).forEach { (key, label) ->
                                                    FilterChip(
                                                        selected = scheduledBackupFreq == key,
                                                        onClick = { scheduledBackupFreq = key },
                                                        label = { Text(label) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = AmberSafety500,
                                                            selectedLabelColor = Color.White
                                                        ),
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }

                                            OutlinedButton(
                                                onClick = { folderPickerLauncher.launch(null) },
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (backupFolderDisplayName.isNotBlank()) backupFolderDisplayName else strings.wizardChooseFolderButton,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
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
        },
        confirmButton = {
            if (currentStep == 0) {
                Button(
                    onClick = { currentStep = 1 },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("wizard_start_button")
                ) {
                    Text(strings.wizardStartButton, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                }
            } else if (currentStep < totalSteps) {
                Button(
                    onClick = { validateAndAdvance() },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("wizard_next_step_button")
                ) {
                    Text(strings.wizardNextButton, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onPrimary)
                }
            } else {
                Button(
                    onClick = { finishAndSave() },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnDuty),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("wizard_finish_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.wizardFinishButton, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        },
        dismissButton = {
            if (currentStep == 0) {
                TextButton(
                    onClick = { onSkip() },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("wizard_skip_initial_button")
                ) {
                    Text(strings.wizardSkipButton)
                }
            } else if (currentStep > 1) {
                TextButton(
                    onClick = {
                        stepValidationError = null
                        currentStep--
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("wizard_back_step_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.wizardBackButton)
                }
            } else {
                TextButton(
                    onClick = { finishAndSave() },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("wizard_finish_early_button")
                ) {
                    Text(strings.wizardFinishEarlyButton)
                }
            }
        },
        shape = RoundedCornerShape(20.dp)
    )

    if (showBackgroundRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showBackgroundRationaleDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = AmberSafety500)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.wizardBackgroundGpsRationaleTitle, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.wizardBackgroundGpsRationaleMessage,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBackgroundRationaleDialog = false
                        backgroundLocationPermissionLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500)
                ) {
                    Text(strings.wizardAllowAllTheTime, fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showBackgroundRationaleDialog = false
                        geofencingEnabled = true
                    }
                ) {
                    Text(strings.wizardForegroundOnly, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (showSamsungPriorityDialog) {
        SamsungPriorityGuidanceDialog(
            strings = strings,
            onDismiss = { showSamsungPriorityDialog = false },
            onOpenSettings = {
                showSamsungPriorityDialog = false
                com.danielsapps.airmile1337.util.DutyNotificationHelper.openChannelSettings(context)
            },
            onOpenLockScreenSettings = {
                showSamsungPriorityDialog = false
                com.danielsapps.airmile1337.util.DutyNotificationHelper.openLockScreenNotificationSettings(context)
            }
        )
    }
}
