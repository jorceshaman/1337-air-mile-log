package com.danielsapps.airmile1337.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.model.DvirInspectionEntity
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.theme.ViolationRed
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel
import com.danielsapps.airmile1337.util.AppStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DvirCategory(
    val title: String,
    val iconName: String,
    val items: List<String>
)

/**
 * Truck DVIR safety checklist (Trailer items removed).
 */
fun getLocalizedDvirCategories(strings: AppStrings): List<DvirCategory> = listOf(
    DvirCategory(
        title = strings.dvirCatInCabTitle,
        iconName = "cab",
        items = listOf(
            strings.dvirItemHorn,
            strings.dvirItemWipers,
            strings.dvirItemMirrors,
            strings.dvirItemAirGauges
        )
    ),
    DvirCategory(
        title = strings.dvirCatBrakesTitle,
        iconName = "brakes",
        items = listOf(
            strings.dvirItemServiceBrakes,
            strings.dvirItemParkingBrake
            // Trailer air lines removed from Truck DVIR
        )
    ),
    DvirCategory(
        title = strings.dvirCatSteeringTitle,
        iconName = "steering",
        items = listOf(
            strings.dvirItemSteeringPlay,
            strings.dvirItemFrontAxle
        )
    ),
    DvirCategory(
        title = strings.dvirCatLightsTitle,
        iconName = "lights",
        items = listOf(
            strings.dvirItemHeadlights,
            strings.dvirItemTurnSignals,
            strings.dvirItemMarkerLights,
            strings.dvirItemReflectors
        )
    ),
    DvirCategory(
        title = strings.dvirCatTiresTitle,
        iconName = "tires",
        items = listOf(
            strings.dvirItemTireTread,
            strings.dvirItemWheelsRims,
            strings.dvirItemHubOil
        )
    ),
    DvirCategory(
        title = strings.dvirCatCouplingTitle,
        iconName = "coupling",
        items = listOf(
            strings.dvirItemFifthWheel,
            strings.dvirItemSafetyLatch,
            strings.dvirItemConnections
        )
    ),
    DvirCategory(
        title = strings.dvirCatEmergencyTitle,
        iconName = "emergency",
        items = listOf(
            strings.dvirItemExtinguisher,
            strings.dvirItemTriangles,
            strings.dvirItemFuses
        )
    )
)

/**
 * Trailer DVIR safety checklist.
 */
fun getLocalizedTrailerDvirCategories(strings: AppStrings): List<DvirCategory> = listOf(
    DvirCategory(
        title = strings.dvirCatCouplingTitle,
        iconName = "coupling",
        items = listOf(
            strings.dvirItemFifthWheel,
            strings.dvirItemSafetyLatch,
            strings.dvirItemTrailerAirLines
        )
    ),
    DvirCategory(
        title = strings.dvirCatBrakesTitle,
        iconName = "brakes",
        items = listOf(
            strings.dvirItemServiceBrakes,
            strings.dvirItemParkingBrake
        )
    ),
    DvirCategory(
        title = strings.dvirCatLightsTitle,
        iconName = "lights",
        items = listOf(
            strings.dvirItemMarkerLights,
            strings.dvirItemReflectors
        )
    ),
    DvirCategory(
        title = strings.dvirCatTiresTitle,
        iconName = "tires",
        items = listOf(
            strings.dvirItemTireTread,
            strings.dvirItemWheelsRims,
            strings.dvirItemHubOil
        )
    )
)

@Composable
fun DvirScreen(
    viewModel: ShortHaulViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeShift by viewModel.activeShift.collectAsState()
    val driverSettings by viewModel.driverSettings.collectAsState()
    val allDvirs by viewModel.allDvirs.collectAsState()
    val strings = remember(driverSettings.appLanguage) {
        com.danielsapps.airmile1337.util.AppLocalization.getStrings(driverSettings.appLanguage)
    }
    val dvirCategories = remember(strings) { getLocalizedDvirCategories(strings) }
    val trailerCategories = remember(strings) { getLocalizedTrailerDvirCategories(strings) }

    // Popup state for Pre-Trip and Post-Trip inspections
    var activeInspectionTypePopup by rememberSaveable { mutableStateOf<String?>(null) }

    var selectedDvirForDetails by remember { mutableStateOf<DvirInspectionEntity?>(null) }
    var dvirPendingDeletion by remember { mutableStateOf<DvirInspectionEntity?>(null) }
    var dvirPendingRepairCert by remember { mutableStateOf<DvirInspectionEntity?>(null) }
    var repairCertifierInput by remember { mutableStateOf("") }
    var repairNotesInput by remember { mutableStateOf("") }
    var repairStatusChoice by remember { mutableStateOf(DvirInspectionEntity.REPAIR_STATUS_CORRECTED) }

    // SINGLE SCREEN LAYOUT: Launch buttons at the top, archive/history list below
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column {
                        Text(
                            text = strings.dvirTitle.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AmberSafety500
                        )
                        Text(
                            text = driverSettings.getDvirStandardLabel(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AmberSafety500.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${allDvirs.size} ${strings.archiveSubTab}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AmberSafety500
                        )
                    }
                }
            }
        }

        // Quick Launch Inspection Cards (Pre-Trip & Post-Trip popups - Stacked for clear layout)
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Pre-Trip Inspection Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeInspectionTypePopup = DvirInspectionEntity.TYPE_PRE_TRIP }
                        .testTag("card_start_pre_trip"),
                    colors = CardDefaults.cardColors(
                        containerColor = AmberSafety500.copy(alpha = 0.10f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = AmberSafety500,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.preTripTab.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = AmberSafety500
                            )
                        }

                        Text(
                            text = strings.dvirPreTripDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = { activeInspectionTypePopup = DvirInspectionEntity.TYPE_PRE_TRIP },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("button_start_pre_trip"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = strings.startPreTripButton,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }

                // Post-Trip Inspection Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeInspectionTypePopup = DvirInspectionEntity.TYPE_POST_TRIP }
                        .testTag("card_start_post_trip"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Assignment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.postTripTab.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = strings.dvirPostTripDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedButton(
                            onClick = { activeInspectionTypePopup = DvirInspectionEntity.TYPE_POST_TRIP },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("button_start_post_trip"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = strings.startPostTripButton,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Section Title: Inspection Archive & History
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = strings.dvirHistoryArchiveTitle.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = String.format(strings.dvirReportsCountFormat, allDvirs.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Archive List Items
        if (allDvirs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Assignment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = strings.dvirArchiveEmptyPrompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(
                items = allDvirs,
                key = { it.id },
                contentType = { "dvir_card" }
            ) { dvir ->
                val dateFormatted = com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(dvir.timestampMillis, driverSettings.timeFormatPref, context, includeDate = "MMM d, yyyy • ")
                val isTrailer = dvir.vehicleType == DvirInspectionEntity.VEHICLE_TRAILER
                val vehicleLabel = if (isTrailer) {
                    "${strings.dvirVehicleTypeTrailer} #${dvir.trailerNumber}"
                } else if (dvir.truckNumber.isNotBlank() && dvir.trailerNumber.isNotBlank()) {
                    "${strings.dvirVehicleTypeTruck} #${dvir.truckNumber} • ${strings.dvirVehicleTypeTrailer} #${dvir.trailerNumber}"
                } else {
                    "${strings.dvirVehicleTypeTruck} #${dvir.truckNumber}"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedDvirForDetails = dvir }
                        .testTag("dvir_card_${dvir.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${dvir.normalizedType} — $vehicleLabel",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = dateFormatted,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when {
                                                dvir.isSatisfactory -> EmeraldOnDuty.copy(alpha = 0.2f)
                                                dvir.isDefectResolved -> AmberSafety500.copy(alpha = 0.2f)
                                                else -> ViolationRed.copy(alpha = 0.2f)
                                            }
                                        )
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = when {
                                            dvir.isSatisfactory -> strings.complianceGood.uppercase()
                                            dvir.isDefectResolved -> "REPAIRED / CERTIFIED"
                                            else -> strings.defectsNoted.uppercase()
                                        },
                                        color = when {
                                            dvir.isSatisfactory -> EmeraldOnDuty
                                            dvir.isDefectResolved -> AmberSafety500
                                            else -> ViolationRed
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }

                                IconButton(
                                    onClick = { dvirPendingDeletion = dvir },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_dvir_${dvir.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = strings.delete,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (dvir.odometer > 0 && !isTrailer) {
                            Text(
                                text = "${strings.odometerLabel}: ${dvir.odometer} ${driverSettings.getDistanceUnit()}" +
                                        if (dvir.trailerNumber.isNotBlank()) " • ${strings.trailerNumberLabel}: ${dvir.trailerNumber}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (isTrailer && dvir.trailerNumber.isNotBlank()) {
                            Text(
                                text = "${strings.trailerNumberLabel}: ${dvir.trailerNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (dvir.defectsSummary.isNotBlank()) {
                            Text(
                                text = dvir.defectsSummary,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = if (dvir.isSatisfactory || dvir.isDefectResolved) MaterialTheme.colorScheme.onSurface else ViolationRed
                            )
                        }

                        if (!dvir.isSatisfactory) {
                            if (dvir.isDefectResolved) {
                                Text(
                                    text = String.format(strings.dvirRepairSignOffFormat, if (dvir.repairStatus == DvirInspectionEntity.REPAIR_STATUS_NOT_NEEDED) strings.dvirRepairUnnecessary else strings.dvirDefectsCorrected, dvir.repairCertifiedBy) +
                                            if (dvir.repairNotes.isNotBlank()) " (${dvir.repairNotes})" else "",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = EmeraldOnDuty
                                )
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        repairCertifierInput = driverSettings.driverName
                                        repairNotesInput = ""
                                        repairStatusChoice = DvirInspectionEntity.REPAIR_STATUS_CORRECTED
                                        dvirPendingRepairCert = dvir
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .testTag("certify_dvir_repair_${dvir.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Build,
                                        contentDescription = null,
                                        tint = AmberSafety500,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (driverSettings.isCanada()) strings.dvirCertifyRepairCanadaButton else strings.dvirCertifyRepairUsButton,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AmberSafety500
                                    )
                                }
                            }
                        }

                        Text(
                            text = "${strings.signatureLabel}: ${dvir.driverSignature}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberSafety500
                        )
                    }
                }
            }
        }

        // Always display the bottom navigation bar toggle card inside LazyColumn
        item(key = "dvir_bottom_tab_toggle_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .testTag("dvir_bottom_tab_toggle_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.dvirShowNavBannerTitle,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.dvirShowNavBannerSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = driverSettings.showDvirTab,
                        onCheckedChange = { viewModel.updateDriverSettings(driverSettings.copy(showDvirTab = it)) },
                        modifier = Modifier.testTag("dvir_show_bottom_tab_switch")
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    // INSPECTION POP-UP SCREEN
    if (activeInspectionTypePopup != null) {
        val inspectionType = activeInspectionTypePopup!!
        DvirInspectionPopupDialog(
            inspectionType = inspectionType,
            activeShift = activeShift,
            driverSettings = driverSettings,
            strings = strings,
            dvirCategories = dvirCategories,
            trailerCategories = trailerCategories,
            onDismiss = { activeInspectionTypePopup = null },
            onSubmit = { isBoth, truckNum, trailerNum, odo, isSatisfactory, defects, failedItems, signature ->
                if (isBoth) {
                    viewModel.saveBothDvir(
                        inspectionType = inspectionType,
                        truckNumber = truckNum,
                        trailerNumber = trailerNum,
                        odometer = odo,
                        isSatisfactory = isSatisfactory,
                        defectsSummary = defects,
                        failedItems = failedItems,
                        driverSignature = signature
                    )
                } else {
                    val isTrailer = truckNum.isBlank() && trailerNum.isNotBlank()
                    viewModel.saveDvir(
                        inspectionType = inspectionType,
                        truckNumber = truckNum,
                        trailerNumber = trailerNum,
                        odometer = odo,
                        isSatisfactory = isSatisfactory,
                        defectsSummary = defects,
                        failedItems = failedItems,
                        driverSignature = signature,
                        vehicleType = if (isTrailer) DvirInspectionEntity.VEHICLE_TRAILER else DvirInspectionEntity.VEHICLE_TRUCK
                    )
                }
                activeInspectionTypePopup = null
            }
        )
    }

    // Inspection Details Dialog
    if (selectedDvirForDetails != null) {
        val dvir = selectedDvirForDetails!!
        val isTrailer = dvir.vehicleType == DvirInspectionEntity.VEHICLE_TRAILER
        val vehicleLabel = if (isTrailer) {
            "${strings.dvirVehicleTypeTrailer} #${dvir.trailerNumber}"
        } else if (dvir.truckNumber.isNotBlank() && dvir.trailerNumber.isNotBlank()) {
            "${strings.dvirVehicleTypeTruck} #${dvir.truckNumber} • ${strings.dvirVehicleTypeTrailer} #${dvir.trailerNumber}"
        } else {
            "${strings.dvirVehicleTypeTruck} #${dvir.truckNumber}"
        }
        val context = LocalContext.current
        val dateFormatted = com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(dvir.timestampMillis, driverSettings.timeFormatPref, context, includeDate = "MMM d, yyyy • ")

        AlertDialog(
            onDismissRequest = { selectedDvirForDetails = null },
            title = {
                Text(
                    text = strings.dvirViewDetailsTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "${dvir.normalizedType} — $vehicleLabel", fontWeight = FontWeight.Bold, color = AmberSafety500)
                    Text(text = dateFormatted, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider()
                    if (dvir.odometer > 0 && !isTrailer) {
                        Text(text = "${strings.odometerLabel}: ${dvir.odometer} ${driverSettings.getDistanceUnit()}")
                    }
                    if (dvir.trailerNumber.isNotBlank()) {
                        Text(text = "${strings.trailerNumberLabel}: ${dvir.trailerNumber}")
                    }
                    Text(
                        text = if (dvir.isSatisfactory) strings.noDefectsFound else strings.defectsNoted,
                        fontWeight = FontWeight.Bold,
                        color = if (dvir.isSatisfactory) EmeraldOnDuty else ViolationRed
                    )
                    if (dvir.failedItems.isNotBlank()) {
                        Text(text = "Defects: ${dvir.failedItems}", color = ViolationRed, style = MaterialTheme.typography.bodySmall)
                    }
                    if (dvir.defectsSummary.isNotBlank()) {
                        Text(text = "Notes: ${dvir.defectsSummary}", style = MaterialTheme.typography.bodySmall)
                    }
                    if (!dvir.isSatisfactory) {
                        if (dvir.isDefectResolved) {
                            val repairedDate = if (dvir.repairedAtMillis > 0L) {
                                com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(dvir.repairedAtMillis, driverSettings.timeFormatPref, context, includeDate = "MMM d, yyyy • ")
                            } else ""
                            Text(
                                text = "✓ Repair Sign-Off: ${if (dvir.repairStatus == DvirInspectionEntity.REPAIR_STATUS_NOT_NEEDED) "Need Not Be Corrected for Safe Operation" else "Defects Corrected"}\nCertified By: ${dvir.repairCertifiedBy}${if (repairedDate.isNotBlank()) " on $repairedDate" else ""}${if (dvir.repairNotes.isNotBlank()) "\nMechanic Notes: ${dvir.repairNotes}" else ""}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = EmeraldOnDuty
                            )
                        } else {
                            Button(
                                onClick = {
                                    repairCertifierInput = driverSettings.driverName
                                    repairNotesInput = ""
                                    repairStatusChoice = DvirInspectionEntity.REPAIR_STATUS_CORRECTED
                                    dvirPendingRepairCert = dvir
                                    selectedDvirForDetails = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.dvirCertifyRepairShortButton,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Text(text = "${strings.signatureLabel}: ${dvir.driverSignature}", style = MaterialTheme.typography.labelSmall, color = AmberSafety500)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        dvirPendingDeletion = dvir
                        selectedDvirForDetails = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ViolationRed)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedDvirForDetails = null }) {
                    Text(strings.close)
                }
            }
        )
    }

    // Defect Repair Certification Dialog (§ 396.11(a)(3) / NSC Standard 13)
    if (dvirPendingRepairCert != null) {
        val dvirToCertify = dvirPendingRepairCert!!
        AlertDialog(
            onDismissRequest = { dvirPendingRepairCert = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = AmberSafety500)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (driverSettings.isCanada()) strings.dvirRepairDialogTitleCanada else strings.dvirRepairDialogTitleUs,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (driverSettings.isCanada()) {
                            "Before operating a vehicle with noted defects, a mechanic or authorized carrier agent must certify that the defect has been repaired or does not affect safe operation (NSC Standard 13)."
                        } else {
                            "Under 49 CFR § 396.11(a)(3), before requiring or permitting a driver to operate a vehicle with reported defects, the motor carrier or mechanic must certify that the defect has been repaired or that repair is unnecessary for safe operation."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (dvirToCertify.failedItems.isNotBlank()) {
                        Text(
                            text = "${strings.dvirDefectsPrefix}${dvirToCertify.failedItems}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = ViolationRed
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isRepaired = repairStatusChoice == DvirInspectionEntity.REPAIR_STATUS_CORRECTED
                        OutlinedButton(
                            onClick = { repairStatusChoice = DvirInspectionEntity.REPAIR_STATUS_CORRECTED },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isRepaired) EmeraldOnDuty.copy(alpha = 0.15f) else androidx.compose.ui.graphics.Color.Transparent
                            ),
                            modifier = Modifier.weight(1f).testTag("repair_choice_corrected")
                        ) {
                            Text(
                                text = strings.dvirDefectsRepairedChoice,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isRepaired) EmeraldOnDuty else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        val isUnnecessary = repairStatusChoice == DvirInspectionEntity.REPAIR_STATUS_NOT_NEEDED
                        OutlinedButton(
                            onClick = { repairStatusChoice = DvirInspectionEntity.REPAIR_STATUS_NOT_NEEDED },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isUnnecessary) AmberSafety500.copy(alpha = 0.15f) else androidx.compose.ui.graphics.Color.Transparent
                            ),
                            modifier = Modifier.weight(1f).testTag("repair_choice_unnecessary")
                        ) {
                            Text(
                                text = strings.dvirSafeWithoutRepairChoice,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isUnnecessary) AmberSafety500 else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    OutlinedTextField(
                        value = repairCertifierInput,
                        onValueChange = { repairCertifierInput = it },
                        label = { Text(strings.dvirMechanicSignatureLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("repair_certifier_input")
                    )

                    OutlinedTextField(
                        value = repairNotesInput,
                        onValueChange = { repairNotesInput = it },
                        label = { Text(strings.dvirRepairNotesLabel) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("repair_notes_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.certifyDvirRepair(
                            dvir = dvirToCertify,
                            repairStatus = repairStatusChoice,
                            certifiedBy = repairCertifierInput.ifBlank { driverSettings.driverName.ifBlank { "Authorized Mechanic" } },
                            repairNotes = repairNotesInput
                        )
                        dvirPendingRepairCert = null
                    },
                    enabled = repairCertifierInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnDuty),
                    modifier = Modifier.testTag("confirm_dvir_repair_cert_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.dvirCertifyAndSignButton, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { dvirPendingRepairCert = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (dvirPendingDeletion != null) {
        val dvir = dvirPendingDeletion!!
        AlertDialog(
            onDismissRequest = { dvirPendingDeletion = null },
            title = {
                Text(
                    text = strings.dvirDeleteConfirmTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(text = strings.dvirDeleteConfirmMessage)
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteDvir(dvir.id)
                        dvirPendingDeletion = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ViolationRed)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { dvirPendingDeletion = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

/**
 * Fullscreen / modal popup dialog for performing Pre-Trip and Post-Trip vehicle inspections.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DvirInspectionPopupDialog(
    inspectionType: String,
    activeShift: ShortHaulShiftEntity?,
    driverSettings: DriverSettingsEntity,
    strings: AppStrings,
    dvirCategories: List<DvirCategory>,
    trailerCategories: List<DvirCategory>,
    onDismiss: () -> Unit,
    onSubmit: (
        isBoth: Boolean,
        truckNumber: String,
        trailerNumber: String,
        odometer: Int,
        isSatisfactory: Boolean,
        defectsSummary: String,
        failedItems: List<String>,
        driverSignature: String
    ) -> Unit
) {
    // Flow Step: 0 = Setup & Vehicle Options, 1 = Walkaround, 2 = Sign-off
    var flowStep by rememberSaveable { mutableIntStateOf(0) }

    // Option: inspect both truck and trailer simultaneously
    var inspectBothTruckAndTrailer by rememberSaveable { mutableStateOf(false) }
    var vehicleType by rememberSaveable { mutableStateOf(DvirInspectionEntity.VEHICLE_TRUCK) }

    var truckNumber by rememberSaveable {
        mutableStateOf(activeShift?.truckNumber?.ifBlank { driverSettings.defaultTruckNumber } ?: driverSettings.defaultTruckNumber)
    }
    var trailerNumber by rememberSaveable {
        mutableStateOf(activeShift?.trailerNumber?.ifBlank { driverSettings.defaultTrailerNumber } ?: driverSettings.defaultTrailerNumber)
    }
    var trailerDropdownExpanded by remember { mutableStateOf(false) }
    val savedTrailersList = remember(driverSettings.savedTrailers) { driverSettings.getSavedTrailersList() }

    var odometerText by rememberSaveable {
        mutableStateOf(if ((activeShift?.startOdometer ?: 0) > 0) activeShift!!.startOdometer.toString() else "")
    }
    var signatureName by rememberSaveable { mutableStateOf(driverSettings.driverName) }
    var defectsNote by rememberSaveable { mutableStateOf("") }
    var validationErrorMessage by remember { mutableStateOf<String?>(null) }

    val defectItems = remember { mutableStateListOf<String>() }

    // Categories to inspect
    val activeCategories = remember(inspectBothTruckAndTrailer, vehicleType, dvirCategories, trailerCategories) {
        if (inspectBothTruckAndTrailer) {
            dvirCategories + trailerCategories
        } else if (vehicleType == DvirInspectionEntity.VEHICLE_TRAILER) {
            trailerCategories
        } else {
            dvirCategories
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // POPUP TOP BAR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "$inspectionType INSPECTION",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AmberSafety500
                        )
                        Text(
                            text = if (driverSettings.isCanada()) "NSC Standard 13 Daily Vehicle Inspection" else "FMCSA § 396.11 Driver Vehicle Inspection Report",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_dvir_popup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.close,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // STEP PROGRESS BAR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("1. ${strings.dvirStep0Title}", "2. ${strings.dvirStep1Title}", "3. ${strings.dvirStep2Title}").forEachIndexed { idx, label ->
                        val isActive = flowStep == idx
                        val isPast = flowStep > idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        isActive -> AmberSafety500
                                        isPast -> EmeraldOnDuty
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isActive || isPast) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // FLOW STEP 0: VEHICLE SETUP & SELECTION
                    if (flowStep == 0) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(14.dp),
                                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = strings.dvirStep1OptionsVehicleHeader,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                        color = AmberSafety500
                                    )

                                    // Checkbox: Do both Truck and Trailer DVIR at once
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (inspectBothTruckAndTrailer) AmberSafety500.copy(alpha = 0.12f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                            )
                                            .clickable { inspectBothTruckAndTrailer = !inspectBothTruckAndTrailer }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = inspectBothTruckAndTrailer,
                                            onCheckedChange = { inspectBothTruckAndTrailer = it },
                                            colors = CheckboxDefaults.colors(checkedColor = AmberSafety500),
                                            modifier = Modifier.testTag("checkbox_inspect_both")
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = strings.dvirBothTruckAndTrailer,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = strings.dvirCertifiesBothSimultaneously,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    // If NOT inspecting both at once, let driver toggle Truck vs Trailer
                                    if (!inspectBothTruckAndTrailer) {
                                        Text(
                                            text = strings.dvirVehicleTypeLabel.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Button(
                                                onClick = { vehicleType = DvirInspectionEntity.VEHICLE_TRUCK },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (vehicleType == DvirInspectionEntity.VEHICLE_TRUCK) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 44.dp)
                                                    .testTag("select_vehicle_truck"),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.LocalShipping,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                    tint = if (vehicleType == DvirInspectionEntity.VEHICLE_TRUCK) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    strings.dvirVehicleTypeTruck,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    color = if (vehicleType == DvirInspectionEntity.VEHICLE_TRUCK) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            Button(
                                                onClick = { vehicleType = DvirInspectionEntity.VEHICLE_TRAILER },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (vehicleType == DvirInspectionEntity.VEHICLE_TRAILER) AmberSafety500 else MaterialTheme.colorScheme.surfaceVariant
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 44.dp)
                                                    .testTag("select_vehicle_trailer"),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DirectionsCar,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                    tint = if (vehicleType == DvirInspectionEntity.VEHICLE_TRAILER) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    strings.dvirVehicleTypeTrailer,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    color = if (vehicleType == DvirInspectionEntity.VEHICLE_TRAILER) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }

                                    // Vehicle Unit Inputs
                                    if (inspectBothTruckAndTrailer) {
                                        // Both Truck and Trailer Inputs
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = truckNumber,
                                                onValueChange = { truckNumber = it },
                                                label = { Text(strings.truckNumberLabel) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("dvir_step0_truck"),
                                                singleLine = true
                                            )

                                            ExposedDropdownMenuBox(
                                                expanded = trailerDropdownExpanded && savedTrailersList.isNotEmpty(),
                                                onExpandedChange = { trailerDropdownExpanded = it },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                OutlinedTextField(
                                                    value = trailerNumber,
                                                    onValueChange = {
                                                        trailerNumber = it
                                                        trailerDropdownExpanded = true
                                                    },
                                                    label = { Text(strings.trailerNumberLabel) },
                                                    trailingIcon = {
                                                        if (savedTrailersList.isNotEmpty()) {
                                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = trailerDropdownExpanded)
                                                        }
                                                    },
                                                    modifier = Modifier
                                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                                                        .fillMaxWidth()
                                                        .testTag("dvir_step0_trailer"),
                                                    singleLine = true,
                                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                                )

                                                if (savedTrailersList.isNotEmpty()) {
                                                    ExposedDropdownMenu(
                                                        expanded = trailerDropdownExpanded,
                                                        onDismissRequest = { trailerDropdownExpanded = false }
                                                    ) {
                                                        savedTrailersList.forEach { savedTrailer ->
                                                            DropdownMenuItem(
                                                                text = { Text(savedTrailer) },
                                                                onClick = {
                                                                    trailerNumber = savedTrailer
                                                                    trailerDropdownExpanded = false
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else if (vehicleType == DvirInspectionEntity.VEHICLE_TRUCK) {
                                        // Truck DVIR ONLY (No trailer field on truck DVIR)
                                        OutlinedTextField(
                                            value = truckNumber,
                                            onValueChange = { truckNumber = it },
                                            label = { Text(strings.truckNumberLabel) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("dvir_step0_truck"),
                                            singleLine = true
                                        )
                                    } else {
                                        // Trailer DVIR ONLY
                                        ExposedDropdownMenuBox(
                                            expanded = trailerDropdownExpanded && savedTrailersList.isNotEmpty(),
                                            onExpandedChange = { trailerDropdownExpanded = it },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            OutlinedTextField(
                                                value = trailerNumber,
                                                onValueChange = {
                                                    trailerNumber = it
                                                    trailerDropdownExpanded = true
                                                },
                                                label = { Text(strings.trailerNumberLabel) },
                                                trailingIcon = {
                                                    if (savedTrailersList.isNotEmpty()) {
                                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = trailerDropdownExpanded)
                                                    }
                                                },
                                                modifier = Modifier
                                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                                                    .fillMaxWidth()
                                                    .testTag("dvir_step0_trailer"),
                                                singleLine = true,
                                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                            )

                                            if (savedTrailersList.isNotEmpty()) {
                                                ExposedDropdownMenu(
                                                    expanded = trailerDropdownExpanded,
                                                    onDismissRequest = { trailerDropdownExpanded = false }
                                                ) {
                                                    savedTrailersList.forEach { savedTrailer ->
                                                        DropdownMenuItem(
                                                            text = { Text(savedTrailer) },
                                                            onClick = {
                                                                trailerNumber = savedTrailer
                                                                trailerDropdownExpanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (inspectBothTruckAndTrailer || vehicleType == DvirInspectionEntity.VEHICLE_TRUCK) {
                                        OutlinedTextField(
                                            value = odometerText,
                                            onValueChange = { if (it.all { char -> char.isDigit() }) odometerText = it },
                                            label = { Text("${strings.odometerLabel} (${driverSettings.getDistanceUnit()})") },
                                            placeholder = { Text(strings.dvirOdometerPlaceholder) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("dvir_step0_odometer"),
                                            singleLine = true
                                        )
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                                    // Option 1: Fast Express Pass (All Items Pass)
                                    Button(
                                        onClick = {
                                            defectItems.clear()
                                            defectsNote = ""
                                            flowStep = 2 // Skip directly to sign-off
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnDuty),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("dvir_express_pass_button"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onTertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = strings.dvirExpressPass,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            color = MaterialTheme.colorScheme.onTertiary
                                        )
                                    }

                                    // Option 2: Step-by-step Walkaround
                                    OutlinedButton(
                                        onClick = { flowStep = 1 },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("dvir_start_walkaround_button"),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = strings.dvirStartWalkaround,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // FLOW STEP 1: WALKAROUND INSPECTION
                    if (flowStep == 1) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.dvirWalkaroundChecklistTitle.uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedButton(
                                    onClick = {
                                        defectItems.clear()
                                        defectsNote = ""
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(strings.dvirPassAllButton, color = EmeraldOnDuty, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        activeCategories.forEach { category ->
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(12.dp),
                                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = category.title.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                            color = AmberSafety500
                                        )

                                        category.items.forEach { checkItem ->
                                            val hasDefect = defectItems.contains(checkItem)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (hasDefect) ViolationRed.copy(alpha = 0.15f)
                                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                    )
                                                    .clickable {
                                                        if (hasDefect) defectItems.remove(checkItem) else defectItems.add(checkItem)
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = checkItem,
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontWeight = if (hasDefect) FontWeight.Bold else FontWeight.Normal
                                                    ),
                                                    color = if (hasDefect) ViolationRed else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )

                                                Box(
                                                    modifier = Modifier
                                                        .size(26.dp)
                                                        .clip(CircleShape)
                                                        .background(if (hasDefect) ViolationRed else EmeraldOnDuty.copy(alpha = 0.2f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = if (hasDefect) Icons.Default.Close else Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = if (hasDefect) MaterialTheme.colorScheme.onError else EmeraldOnDuty,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (defectItems.isNotEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(12.dp),
                                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ViolationRed))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = String.format(strings.dvirDefectDescriptionCountFormat, defectItems.size),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = ViolationRed
                                        )
                                        OutlinedTextField(
                                            value = defectsNote,
                                            onValueChange = { defectsNote = it },
                                            placeholder = { Text(strings.dvirDefectsPlaceholder) },
                                            modifier = Modifier.fillMaxWidth(),
                                            maxLines = 3
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { flowStep = 0 },
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(strings.wizardBackButton, textAlign = TextAlign.Center, maxLines = 1)
                                }

                                Button(
                                    onClick = { flowStep = 2 },
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = strings.dvirProceedSignoff,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }

                    // FLOW STEP 2: CERTIFICATION & SIGN-OFF
                    if (flowStep == 2) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(14.dp),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(
                                        if (defectItems.isEmpty()) EmeraldOnDuty else ViolationRed
                                    )
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = strings.dvirStep3CertificationHeader,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                        color = if (defectItems.isEmpty()) EmeraldOnDuty else ViolationRed
                                    )

                                    // Inspection Summary Box
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (defectItems.isEmpty()) EmeraldOnDuty.copy(alpha = 0.15f)
                                                else ViolationRed.copy(alpha = 0.15f)
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (defectItems.isEmpty()) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = if (defectItems.isEmpty()) EmeraldOnDuty else ViolationRed,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = if (defectItems.isEmpty()) "ALL SAFETY ITEMS SATISFACTORY" else "${defectItems.size} DEFECT(S) RECORDED",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = if (defectItems.isEmpty()) EmeraldOnDuty else ViolationRed
                                                )
                                                Text(
                                                    text = if (defectItems.isEmpty()) {
                                                        "Vehicle certified safe to operate under ${driverSettings.getDvirStandardLabel()}"
                                                    } else {
                                                        "Defects: ${defectItems.joinToString(", ")}"
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    // Vehicle Info Overview
                                    val vehicleOverviewText = if (inspectBothTruckAndTrailer) {
                                        "Truck #$truckNumber • Trailer #${trailerNumber.ifBlank { "N/A" }}"
                                    } else if (vehicleType == DvirInspectionEntity.VEHICLE_TRAILER) {
                                        "Trailer #${trailerNumber.ifBlank { "N/A" }}"
                                    } else {
                                        "Truck #$truckNumber"
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = vehicleOverviewText,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (inspectBothTruckAndTrailer || vehicleType == DvirInspectionEntity.VEHICLE_TRUCK) {
                                                    "Odometer: ${odometerText.ifBlank { "0" }} ${driverSettings.getDistanceUnit()} • $inspectionType"
                                                } else {
                                                    inspectionType
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        TextButton(
                                            onClick = { flowStep = 0 },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(strings.edit, color = AmberSafety500, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }

                                    OutlinedTextField(
                                        value = signatureName,
                                        onValueChange = {
                                            signatureName = it
                                            validationErrorMessage = null
                                        },
                                        label = { Text(strings.dvirSignatureNameRequired) },
                                        placeholder = { Text(driverSettings.driverName.ifBlank { strings.dvirDriverNamePlaceholder }) },
                                        trailingIcon = {
                                            if (signatureName.isBlank() && driverSettings.driverName.isNotBlank()) {
                                                TextButton(
                                                    onClick = { signatureName = driverSettings.driverName },
                                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                                ) {
                                                    Text(strings.dvirAutofill, color = AmberSafety500, style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("dvir_final_signature"),
                                        singleLine = true
                                    )

                                    Text(
                                        text = if (driverSettings.isCanada()) {
                                            "Pursuant to Canadian NSC Standard 13, the driver must complete a daily vehicle inspection and sign certifying the vehicle is safe to operate or defects have been noted."
                                        } else {
                                            "Pursuant to 49 CFR § 396.11, the driver must sign the report certifying that in their judgment the safety components are in good working order or defects have been noted."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    if (validationErrorMessage != null) {
                                        Text(
                                            text = validationErrorMessage!!,
                                            color = ViolationRed,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            val finalTruck = truckNumber.trim().ifBlank {
                                                activeShift?.truckNumber?.trim().orEmpty().ifBlank {
                                                    driverSettings.defaultTruckNumber.trim()
                                                }
                                            }
                                            val finalTrailer = trailerNumber.trim().ifBlank {
                                                activeShift?.trailerNumber?.trim().orEmpty().ifBlank {
                                                    driverSettings.defaultTrailerNumber.trim()
                                                }
                                            }

                                            if (inspectBothTruckAndTrailer) {
                                                if (finalTruck.isBlank()) {
                                                    validationErrorMessage = "Truck number is required. Please enter your Truck #."
                                                    return@Button
                                                }
                                                if (finalTrailer.isBlank()) {
                                                    validationErrorMessage = "Trailer number is required. Please enter your Trailer #."
                                                    return@Button
                                                }
                                            } else if (vehicleType == DvirInspectionEntity.VEHICLE_TRUCK && finalTruck.isBlank()) {
                                                validationErrorMessage = "Truck number is required. Please enter your Truck #."
                                                return@Button
                                            } else if (vehicleType == DvirInspectionEntity.VEHICLE_TRAILER && finalTrailer.isBlank()) {
                                                validationErrorMessage = "Trailer number is required. Please enter your Trailer #."
                                                return@Button
                                            }

                                            val finalSignature = signatureName.trim().ifBlank {
                                                driverSettings.driverName.trim().ifBlank {
                                                    "Driver Signature On File"
                                                }
                                            }

                                            val odo = if (inspectBothTruckAndTrailer || vehicleType == DvirInspectionEntity.VEHICLE_TRUCK) {
                                                odometerText.toIntOrNull() ?: (activeShift?.startOdometer ?: 0)
                                            } else {
                                                0
                                            }
                                            val isSatisfactory = defectItems.isEmpty()
                                            val summaryText = if (isSatisfactory) strings.noDefectsFound else defectsNote.ifBlank { "${strings.defectsNoted}: ${defectItems.joinToString()}" }

                                            onSubmit(
                                                inspectBothTruckAndTrailer,
                                                if (inspectBothTruckAndTrailer || vehicleType == DvirInspectionEntity.VEHICLE_TRUCK) finalTruck else "",
                                                if (inspectBothTruckAndTrailer || vehicleType == DvirInspectionEntity.VEHICLE_TRAILER) finalTrailer else "",
                                                odo,
                                                isSatisfactory,
                                                summaryText,
                                                defectItems.toList(),
                                                finalSignature
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (defectItems.isEmpty()) EmeraldOnDuty else AmberSafety500
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 50.dp)
                                            .testTag("dvir_complete_button"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (defectItems.isEmpty()) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = if (defectItems.isEmpty()) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (defectItems.isEmpty()) "Certify & Submit DVIR (Satisfactory)" else "Submit DVIR with Defects",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                ),
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                color = if (defectItems.isEmpty()) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary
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
}
