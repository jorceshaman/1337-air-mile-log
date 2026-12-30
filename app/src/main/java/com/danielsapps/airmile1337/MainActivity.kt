package com.danielsapps.airmile1337

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danielsapps.airmile1337.ui.components.ProfileMergeDialog
import com.danielsapps.airmile1337.ui.components.ProfilePinDialog
import com.danielsapps.airmile1337.ui.components.ProfileSwitcherDialog
import com.danielsapps.airmile1337.ui.screens.DashboardScreen
import com.danielsapps.airmile1337.ui.screens.DotInspectionScreen
import com.danielsapps.airmile1337.ui.screens.DvirScreen
import com.danielsapps.airmile1337.ui.screens.ExportDataScreen
import com.danielsapps.airmile1337.ui.screens.FuelScreen
import com.danielsapps.airmile1337.ui.screens.LogsScreen
import com.danielsapps.airmile1337.ui.screens.PaydayScreen
import com.danielsapps.airmile1337.ui.screens.SettingsScreen
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.MyApplicationTheme
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel

enum class NavigationTab(val title: String, val icon: ImageVector, val testTag: String) {
    SHIFT("Shift", Icons.Default.Speed, "nav_tab_shift"),
    DAILY("HOS", Icons.Default.DateRange, "nav_tab_daily"),
    DVIR("DVIR", Icons.AutoMirrored.Filled.Assignment, "nav_tab_dvir"),
    PAY_FUEL("Pay & Fuel", Icons.Default.AttachMoney, "nav_tab_pay_fuel"),
    EXPORT("Export", Icons.Default.Save, "nav_tab_export"),
    SETTINGS("Settings", Icons.Default.Settings, "nav_tab_settings")
}

class MainActivity : ComponentActivity() {

    private val viewModel: ShortHaulViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val shift = viewModel.activeShift.value
            val settings = viewModel.driverSettings.value
            val isOnDuty = shift != null && shift.status == com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY
            if (isOnDuty && settings.persistentNotificationEnabled) {
                com.danielsapps.airmile1337.util.DutyForegroundService.start(
                    context = applicationContext,
                    forceEnable = true,
                    profileId = settings.id,
                    truckNumber = shift.truckNumber.ifBlank { settings.defaultTruckNumber },
                    baseOfOperations = shift.baseOfOperations.ifBlank { settings.defaultBaseOfOperations },
                    signInTimeMillis = shift.signInTimeMillis,
                    appLanguage = settings.appLanguage
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.danielsapps.airmile1337.util.AppLocalization.init(applicationContext)
        try {
            com.danielsapps.airmile1337.util.DutyNotificationHelper.createNotificationChannel(applicationContext)
        } catch (_: Throwable) {
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        enableEdgeToEdge()
        setContent {
            val driverSettings by viewModel.driverSettings.collectAsState()
            MyApplicationTheme(
                themeMode = driverSettings.themeMode,
                customDayColorsJson = driverSettings.customDayColorsJson,
                customNightColorsJson = driverSettings.customNightColorsJson,
                noaaLatitude = driverSettings.noaaLatitude,
                noaaLongitude = driverSettings.noaaLongitude
            ) {
                MainAppContainer(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val settings = viewModel.driverSettings.value
        val shift = viewModel.activeShift.value
        val isOnDuty = shift != null && shift.status == com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_ON_DUTY
        if (isOnDuty && settings.persistentNotificationEnabled && com.danielsapps.airmile1337.util.BackupStorageHelper.isNotificationPermissionGranted(this)) {
            com.danielsapps.airmile1337.util.DutyForegroundService.start(
                context = applicationContext,
                forceEnable = true,
                profileId = settings.id,
                truckNumber = shift.truckNumber.ifBlank { settings.defaultTruckNumber },
                baseOfOperations = shift.baseOfOperations.ifBlank { settings.defaultBaseOfOperations },
                signInTimeMillis = shift.signInTimeMillis,
                appLanguage = settings.appLanguage
            )
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.triggerImmediateAutoSave()
    }

    override fun onStop() {
        super.onStop()
        viewModel.triggerImmediateAutoSave()
    }
}

@Composable
fun MainAppContainer(viewModel: ShortHaulViewModel) {
    val driverSettings by viewModel.driverSettings.collectAsState()
    val isSettingsLoaded by viewModel.isSettingsLoaded.collectAsState()
    val strings = remember(driverSettings.appLanguage) {
        com.danielsapps.airmile1337.util.AppLocalization.getStrings(driverSettings.appLanguage)
    }

    var selectedTabOrdinal by rememberSaveable { mutableIntStateOf(NavigationTab.SHIFT.ordinal) }
    var dailySubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Logs, 1 = DVIR
    var payFuelSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Pay, 1 = Fuel
    val currentTab = NavigationTab.entries.getOrElse(selectedTabOrdinal) { NavigationTab.SHIFT }

    var showProfileSwitcherDialog by rememberSaveable { mutableStateOf(false) }
    var showProfileMergeDialog by rememberSaveable { mutableStateOf(false) }
    var hasCheckedStartupProfile by rememberSaveable { mutableStateOf(false) }
    var isRoadsideInspectionMode by rememberSaveable { mutableStateOf(false) }
    var isAppLaunchPinUnlocked by rememberSaveable { mutableStateOf(false) }
    var isPayrollTabPinUnlocked by rememberSaveable { mutableStateOf(false) }
    var showPayrollPinDialog by rememberSaveable { mutableStateOf(false) }

    val activeShift by viewModel.activeShift.collectAsState()

    var isStartupProfilePrompt by rememberSaveable { mutableStateOf(false) }

    // Startup check: If multi-user profile is enabled and driver is off-duty, present full-screen Profile Switcher
    androidx.compose.runtime.LaunchedEffect(isSettingsLoaded, driverSettings.isMultiProfileEnabled, activeShift, hasCheckedStartupProfile) {
        if (isSettingsLoaded && !hasCheckedStartupProfile) {
            val isOffDuty = activeShift == null || activeShift?.status == com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity.STATUS_OFF_DUTY
            if (driverSettings.isMultiProfileEnabled && isOffDuty) {
                isStartupProfilePrompt = true
                showProfileSwitcherDialog = true
            }
            hasCheckedStartupProfile = true
        }
    }

    // Re-lock Payroll tab whenever the driver navigates away from Pay or enters Inspection Mode
    androidx.compose.runtime.LaunchedEffect(currentTab, isRoadsideInspectionMode, payFuelSubTab, driverSettings.showPayTab, driverSettings.showFuelTab) {
        val isViewingPay = currentTab == NavigationTab.PAY_FUEL &&
            driverSettings.showPayTab &&
            (!driverSettings.showFuelTab || payFuelSubTab == 0)
        if (!isViewingPay || isRoadsideInspectionMode) {
            isPayrollTabPinUnlocked = false
        }
    }

    val willShowPayOnEntry = driverSettings.showPayTab && (!driverSettings.showFuelTab || payFuelSubTab == 0)
    val onSelectTab: (NavigationTab) -> Unit = { tab ->
        if (tab == NavigationTab.PAY_FUEL && willShowPayOnEntry && driverSettings.isPinRequiredForPayrollTab() && !isPayrollTabPinUnlocked) {
            showPayrollPinDialog = true
        } else {
            selectedTabOrdinal = tab.ordinal
        }
    }

    // Full-Screen App Launch PIN Lock (when Opening App PIN protection is enabled)
    if (driverSettings.isPinRequiredForAppLaunch() && !isAppLaunchPinUnlocked && !showProfileSwitcherDialog) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("app_launch_pin_lock_screen")
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                ProfilePinDialog(
                    title = strings.unlockAppLaunchPinTitle,
                    subtitle = strings.unlockAppLaunchPinSubtitle,
                    expectedPin = driverSettings.pinCode,
                    strings = strings,
                    onPinConfirmed = {
                        isAppLaunchPinUnlocked = true
                    },
                    onDismiss = {
                        // App launch lock cannot be dismissed without valid PIN
                    }
                )
            }
        }
        return
    }

    if (showPayrollPinDialog) {
        ProfilePinDialog(
            title = strings.unlockPayrollTabPinTitle,
            subtitle = strings.unlockPayrollTabPinSubtitle,
            expectedPin = driverSettings.pinCode,
            strings = strings,
            onPinConfirmed = {
                showPayrollPinDialog = false
                payFuelSubTab = 0
                isPayrollTabPinUnlocked = true
                selectedTabOrdinal = NavigationTab.PAY_FUEL.ordinal
            },
            onDismiss = {
                showPayrollPinDialog = false
            }
        )
    }

    // Full-Screen Locked Roadside Inspection Mode (Hides Bottom Bar, Navigation Rail & Personal Tabs)
    if (isRoadsideInspectionMode) {
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            DotInspectionScreen(
                viewModel = viewModel,
                onNavigateBack = { isRoadsideInspectionMode = false },
                modifier = Modifier.padding(innerPadding)
            )
        }
        return
    }

    if (showProfileSwitcherDialog) {
        ProfileSwitcherDialog(
            viewModel = viewModel,
            isStartupModal = isStartupProfilePrompt,
            onDismiss = {
                showProfileSwitcherDialog = false
                isStartupProfilePrompt = false
                isAppLaunchPinUnlocked = true
            },
            onOpenMergeDialog = { showProfileMergeDialog = true }
        )
    }

    if (showProfileMergeDialog) {
        ProfileMergeDialog(
            viewModel = viewModel,
            onDismiss = { showProfileMergeDialog = false },
            onMergeCompleted = { /* merge complete */ }
        )
    }

    // BackHandler: return to primary Shift screen from any secondary tab
    BackHandler(enabled = currentTab != NavigationTab.SHIFT) {
        selectedTabOrdinal = NavigationTab.SHIFT.ordinal
    }

    val visibleTabs = remember(driverSettings.showPayTab, driverSettings.showFuelTab, driverSettings.showDvirTab) {
        NavigationTab.entries.filter { tab ->
            when (tab) {
                NavigationTab.PAY_FUEL -> driverSettings.showPayTab || driverSettings.showFuelTab
                NavigationTab.DVIR -> driverSettings.showDvirTab
                else -> true
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(driverSettings.showPayTab, driverSettings.showFuelTab, driverSettings.showDvirTab, currentTab) {
        if (!driverSettings.showPayTab && !driverSettings.showFuelTab && currentTab == NavigationTab.PAY_FUEL) {
            selectedTabOrdinal = NavigationTab.SHIFT.ordinal
        }
        if (!driverSettings.showPayTab && driverSettings.showFuelTab && payFuelSubTab == 0) {
            payFuelSubTab = 1
        }
        if (driverSettings.showPayTab && !driverSettings.showFuelTab && payFuelSubTab == 1) {
            payFuelSubTab = 0
        }
        if (!driverSettings.showDvirTab && currentTab == NavigationTab.DVIR) {
            selectedTabOrdinal = NavigationTab.SHIFT.ordinal
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                if (driverSettings.isMultiProfileEnabled) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "1337 Air Mile",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = AmberSafety500
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Active driver profile chip
                                AssistChip(
                                    onClick = { showProfileSwitcherDialog = true },
                                    label = {
                                        Text(
                                            text = driverSettings.driverName.ifBlank { String.format(strings.activeDriverChipFormat, driverSettings.id) },
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(AmberSafety500),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = strings.switchDriverButton,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("top_bar_profile_chip")
                                )

                                IconButton(
                                    onClick = { isRoadsideInspectionMode = true },
                                    modifier = Modifier.testTag("top_bar_dot_inspection_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = strings.roadsideInspectionTitle,
                                        tint = AmberSafety500
                                    )
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        visibleTabs.forEach { tab ->
                            val isSelected = tab == currentTab
                            val localizedTitle = when (tab) {
                                NavigationTab.SHIFT -> strings.navShift
                                NavigationTab.DAILY -> strings.navDaily
                                NavigationTab.DVIR -> strings.navDvir
                                NavigationTab.PAY_FUEL -> when {
                                    driverSettings.showPayTab && driverSettings.showFuelTab -> strings.navPayAndFuel
                                    driverSettings.showPayTab -> strings.navPayday
                                    else -> strings.navFuel
                                }
                                NavigationTab.EXPORT -> strings.navExport
                                NavigationTab.SETTINGS -> strings.navSettings
                            }
                            val tabIcon = when (tab) {
                                NavigationTab.PAY_FUEL -> if (!driverSettings.showPayTab && driverSettings.showFuelTab) {
                                    Icons.Default.LocalGasStation
                                } else {
                                    Icons.Default.AttachMoney
                                }
                                else -> tab.icon
                            }
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon,
                                        contentDescription = localizedTitle,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = localizedTitle,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = AmberSafety500,
                                    indicatorColor = AmberSafety500,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        visibleTabs.forEach { tab ->
                            val isSelected = tab == currentTab
                            val localizedTitle = when (tab) {
                                NavigationTab.SHIFT -> strings.navShift
                                NavigationTab.DAILY -> strings.navDaily
                                NavigationTab.DVIR -> strings.navDvir
                                NavigationTab.PAY_FUEL -> when {
                                    driverSettings.showPayTab && driverSettings.showFuelTab -> strings.navPayAndFuel
                                    driverSettings.showPayTab -> strings.navPayday
                                    else -> strings.navFuel
                                }
                                NavigationTab.EXPORT -> strings.navExport
                                NavigationTab.SETTINGS -> strings.navSettings
                            }
                            val tabIcon = when (tab) {
                                NavigationTab.PAY_FUEL -> if (!driverSettings.showPayTab && driverSettings.showFuelTab) {
                                    Icons.Default.LocalGasStation
                                } else {
                                    Icons.Default.AttachMoney
                                }
                                else -> tab.icon
                            }
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon,
                                        contentDescription = localizedTitle,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = localizedTitle,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = AmberSafety500,
                                    indicatorColor = AmberSafety500,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        NavigationTab.SHIFT -> DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToDvir = { selectedTabOrdinal = NavigationTab.DVIR.ordinal },
                            onNavigateToDailySummary = {
                                dailySubTab = 0
                                selectedTabOrdinal = NavigationTab.DAILY.ordinal
                            },
                            onNavigateToSettings = { selectedTabOrdinal = NavigationTab.SETTINGS.ordinal },
                            onOpenDotInspection = { isRoadsideInspectionMode = true }
                        )

                        NavigationTab.DAILY -> {
                            val activeDailySubTab = if (dailySubTab > 1) 0 else dailySubTab
                            Column(modifier = Modifier.fillMaxSize()) {
                                PrimaryTabRow(
                                    selectedTabIndex = activeDailySubTab,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = AmberSafety500
                                ) {
                                    Tab(
                                        selected = activeDailySubTab == 0,
                                        onClick = { dailySubTab = 0 },
                                        text = { Text(strings.logsSubTab, fontWeight = FontWeight.Bold) },
                                        modifier = Modifier.testTag("daily_sub_tab_logs")
                                    )
                                    Tab(
                                        selected = activeDailySubTab == 1,
                                        onClick = { dailySubTab = 1 },
                                        text = { Text(strings.dvirSubTab, fontWeight = FontWeight.Bold) },
                                        modifier = Modifier.testTag("daily_sub_tab_dvir")
                                    )
                                }

                                when (activeDailySubTab) {
                                    1 -> DvirScreen(viewModel = viewModel)
                                    else -> LogsScreen(viewModel = viewModel)
                                }
                            }
                        }

                        NavigationTab.DVIR -> DvirScreen(
                            viewModel = viewModel
                        )

                        NavigationTab.PAY_FUEL -> {
                            if (driverSettings.showPayTab && driverSettings.showFuelTab) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    PrimaryTabRow(
                                        selectedTabIndex = payFuelSubTab,
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = AmberSafety500
                                    ) {
                                        Tab(
                                            selected = payFuelSubTab == 0,
                                            onClick = {
                                                if (driverSettings.isPinRequiredForPayrollTab() && !isPayrollTabPinUnlocked) {
                                                    showPayrollPinDialog = true
                                                } else {
                                                    payFuelSubTab = 0
                                                }
                                            },
                                            text = { Text(strings.navPayday, fontWeight = FontWeight.Bold) },
                                            modifier = Modifier.testTag("pay_fuel_sub_tab_pay")
                                        )
                                        Tab(
                                            selected = payFuelSubTab == 1,
                                            onClick = { payFuelSubTab = 1 },
                                            text = { Text(strings.navFuel, fontWeight = FontWeight.Bold) },
                                            modifier = Modifier.testTag("pay_fuel_sub_tab_fuel")
                                        )
                                    }

                                    when (payFuelSubTab) {
                                        1 -> FuelScreen(viewModel = viewModel)
                                        else -> PaydayScreen(viewModel = viewModel)
                                    }
                                }
                            } else if (driverSettings.showPayTab) {
                                PaydayScreen(viewModel = viewModel)
                            } else {
                                FuelScreen(viewModel = viewModel)
                            }
                        }

                        NavigationTab.EXPORT -> ExportDataScreen(
                            viewModel = viewModel
                        )

                        NavigationTab.SETTINGS -> SettingsScreen(
                            viewModel = viewModel,
                            onOpenDotInspection = { isRoadsideInspectionMode = true }
                        )
                    }
                }
            }
        }
    }
}
