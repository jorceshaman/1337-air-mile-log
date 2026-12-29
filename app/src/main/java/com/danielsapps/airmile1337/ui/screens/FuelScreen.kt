package com.danielsapps.airmile1337.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.model.FuelEntryEntity
import com.danielsapps.airmile1337.ui.components.FuelFillDialog
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel
import com.danielsapps.airmile1337.util.AppLocalization
import java.util.Locale

@Composable
fun FuelScreen(
    viewModel: ShortHaulViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val driverSettings by viewModel.driverSettings.collectAsState()
    val allFuelEntries by viewModel.allFuelEntries.collectAsState()
    val currentStrings = remember(driverSettings.appLanguage) {
        AppLocalization.getStrings(driverSettings.appLanguage)
    }

    val isCanada = driverSettings.isCanada()
    val volumeUnit = if (isCanada) currentStrings.fuelUnitLitres else currentStrings.fuelUnitGallons
    val economyUnit = if (isCanada) currentStrings.fuelUnitL100km else currentStrings.fuelUnitMpg

    var showAddDialog by remember { mutableStateOf(false) }
    var entryToDelete by remember { mutableStateOf<FuelEntryEntity?>(null) }
    var showThresholdSettings by remember { mutableStateOf(false) }
    var showHideFuelConfirmDialog by rememberSaveable { mutableStateOf(false) }

    // Threshold text states
    var targetMpgText by remember(driverSettings) {
        mutableStateOf(String.format(Locale.US, "%.1f", driverSettings.fuelTargetMpg))
    }
    var warningMpgText by remember(driverSettings) {
        mutableStateOf(String.format(Locale.US, "%.1f", driverSettings.fuelWarningMpg))
    }
    var targetL100kmText by remember(driverSettings) {
        mutableStateOf(String.format(Locale.US, "%.1f", driverSettings.fuelTargetL100km))
    }
    var warningL100kmText by remember(driverSettings) {
        mutableStateOf(String.format(Locale.US, "%.1f", driverSettings.fuelWarningL100km))
    }

    // Aggregations
    val totalVolume = allFuelEntries.sumOf { it.quantity }
    val totalSpend = allFuelEntries.sumOf { it.totalCost }
    val validEconomies = allFuelEntries.mapNotNull { it.calculatedEconomy }
    val avgEconomy = if (validEconomies.isNotEmpty()) validEconomies.average() else null

    // Determine color badge for average
    val avgEconomyColor: Color = if (avgEconomy != null) {
        if (isCanada) {
            when {
                avgEconomy <= driverSettings.fuelTargetL100km -> EmeraldOnDuty
                avgEconomy <= driverSettings.fuelWarningL100km -> AmberSafety500
                else -> MaterialTheme.colorScheme.error
            }
        } else {
            when {
                avgEconomy >= driverSettings.fuelTargetMpg -> EmeraldOnDuty
                avgEconomy >= driverSettings.fuelWarningMpg -> AmberSafety500
                else -> MaterialTheme.colorScheme.error
            }
        }
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Economy & Spend Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fuel_hero_summary_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(AmberSafety500.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalGasStation,
                                    contentDescription = null,
                                    tint = AmberSafety500,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = currentStrings.fuelTrackerTitle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (isCanada) currentStrings.fuelTrackerSubtitleCanada else currentStrings.fuelTrackerSubtitleUs,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Config button
                        IconButton(
                            onClick = { showThresholdSettings = !showThresholdSettings },
                            modifier = Modifier.testTag("toggle_fuel_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = currentStrings.fuelConfigureThresholds,
                                tint = if (showThresholdSettings) AmberSafety500 else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                    // Stats Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = currentStrings.fuelAvgEconomy,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (avgEconomy != null) {
                                    String.format(Locale.US, "%.1f %s", avgEconomy, economyUnit)
                                } else {
                                    currentStrings.fuelBaselinePending
                                },
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = avgEconomyColor
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = currentStrings.fuelTotalSpend,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.US, "$%.2f", totalSpend),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = AmberSafety500
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = String.format(Locale.US, currentStrings.fuelTotalVolumeFormat, totalVolume, volumeUnit),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(Locale.US, currentStrings.fuelFillUpsRecordedFormat, allFuelEntries.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Configurable Color Thresholds & Dashboard Toggle Card (expandable)
        if (showThresholdSettings) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fuel_threshold_settings_card"),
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
                            Icon(imageVector = Icons.Default.Tune, contentDescription = null, tint = AmberSafety500, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = currentStrings.fuelThresholdsCardTitle,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = if (isCanada) currentStrings.fuelThresholdsDescCanada else currentStrings.fuelThresholdsDescUs,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (isCanada) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = targetL100kmText,
                                    onValueChange = { targetL100kmText = it },
                                    label = { Text(currentStrings.fuelTargetL100kmLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth().testTag("fuel_target_l100km_input"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = warningL100kmText,
                                    onValueChange = { warningL100kmText = it },
                                    label = { Text(currentStrings.fuelWarningL100kmLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth().testTag("fuel_warning_l100km_input"),
                                    singleLine = true
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = targetMpgText,
                                    onValueChange = { targetMpgText = it },
                                    label = { Text(currentStrings.fuelTargetMpgLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth().testTag("fuel_target_mpg_input"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = warningMpgText,
                                    onValueChange = { warningMpgText = it },
                                    label = { Text(currentStrings.fuelWarningMpgLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth().testTag("fuel_warning_mpg_input"),
                                    singleLine = true
                                )
                            }
                        }

                        // Save Thresholds Button
                        Button(
                            onClick = {
                                val tMpg = targetMpgText.toDoubleOrNull() ?: driverSettings.fuelTargetMpg
                                val wMpg = warningMpgText.toDoubleOrNull() ?: driverSettings.fuelWarningMpg
                                val tL = targetL100kmText.toDoubleOrNull() ?: driverSettings.fuelTargetL100km
                                val wL = warningL100kmText.toDoubleOrNull() ?: driverSettings.fuelWarningL100km

                                viewModel.updateDriverSettings(
                                    driverSettings.copy(
                                        fuelTargetMpg = tMpg,
                                        fuelWarningMpg = wMpg,
                                        fuelTargetL100km = tL,
                                        fuelWarningL100km = wL
                                    )
                                )
                                Toast.makeText(context, currentStrings.fuelThresholdsSavedFeedback, Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.align(Alignment.End).testTag("save_fuel_thresholds_button")
                        ) {
                            Text(currentStrings.fuelSaveThresholdsButton, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Dashboard Quick Fuel Fill switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentStrings.fuelQuickFuelDashboardTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = currentStrings.fuelQuickFuelDashboardSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = driverSettings.quickFuelFillOnDashboard,
                                onCheckedChange = { checked ->
                                    viewModel.updateDriverSettings(driverSettings.copy(quickFuelFillOnDashboard = checked))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EmeraldOnDuty,
                                    checkedBorderColor = EmeraldOnDuty,
                                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.testTag("toggle_dashboard_quick_fuel")
                            )
                        }
                    }
                }
            }
        }

        // Primary Action Bar: Add Fill
        item {
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("add_fuel_entry_button")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = currentStrings.fuelLogFillUpButton,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        // Section Title: History
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentStrings.fuelLogsSectionTitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = String.format(Locale.US, currentStrings.fuelEntriesCountFormat, allFuelEntries.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Fuel Entries List or Empty State
        if (allFuelEntries.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fuel_empty_state_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalGasStation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = currentStrings.fuelNoLogsTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = currentStrings.fuelNoLogsDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(
                items = allFuelEntries,
                key = { it.id },
                contentType = { "fuel_entry" }
            ) { entry ->
                FuelEntryCard(
                    entry = entry,
                    driverSettings = driverSettings,
                    currentStrings = currentStrings,
                    onDelete = { entryToDelete = entry }
                )
            }
        }

        // Option to hide fuel tab within the tab at the very bottom
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hide_fuel_tab_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentStrings.hideFuelTabButton,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentStrings.hideFuelTabCardSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { showHideFuelConfirmDialog = true },
                        modifier = Modifier.testTag("hide_fuel_tab_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(imageVector = Icons.Default.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = currentStrings.hideConfirmButton, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Confirmation Dialog for Hiding the Fuel Tab
    if (showHideFuelConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showHideFuelConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.VisibilityOff,
                    contentDescription = null,
                    tint = AmberSafety500,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = currentStrings.hideFuelTabDialogTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = currentStrings.hideFuelTabDialogMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showHideFuelConfirmDialog = false
                        viewModel.updateDriverSettings(driverSettings.copy(showFuelTab = false))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                    modifier = Modifier.testTag("confirm_hide_fuel_tab_button")
                ) {
                    Text(
                        text = currentStrings.hideConfirmButton,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showHideFuelConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_hide_fuel_tab_button")
                ) {
                    Text(currentStrings.hideCancelButton)
                }
            }
        )
    }

    // Add Fuel Fill Dialog
    if (showAddDialog) {
        FuelFillDialog(
            driverSettings = driverSettings,
            existingEntries = allFuelEntries,
            initialTruckNumber = driverSettings.defaultTruckNumber,
            onDismiss = { showAddDialog = false },
            onSave = { odo, qty, price, station, city, dateEpoch, metric, truck, notes ->
                viewModel.addFuelEntry(
                    odometer = odo,
                    quantity = qty,
                    pricePerUnit = price,
                    stationName = station,
                    cityState = city,
                    dateEpochDay = dateEpoch,
                    isMetric = metric,
                    truckNumber = truck,
                    notes = notes
                )
                showAddDialog = false
                Toast.makeText(context, currentStrings.fuelFillUpRecorded, Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Delete Confirmation Dialog
    if (entryToDelete != null) {
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            title = { Text(currentStrings.fuelDeleteDialogTitle) },
            text = {
                Text(String.format(Locale.US, currentStrings.fuelDeleteDialogText, entryToDelete!!.formattedDate(), entryToDelete!!.odometer.toString()))
            },
            confirmButton = {
                Button(
                    onClick = {
                        entryToDelete?.let { viewModel.deleteFuelEntry(it.id) }
                        entryToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(currentStrings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { entryToDelete = null }) {
                    Text(currentStrings.cancel)
                }
            }
        )
    }
}

@Composable
private fun FuelEntryCard(
    entry: FuelEntryEntity,
    driverSettings: com.danielsapps.airmile1337.data.model.DriverSettingsEntity,
    currentStrings: com.danielsapps.airmile1337.util.AppStrings,
    onDelete: () -> Unit
) {
    val isCanada = entry.isMetric
    val eco = entry.calculatedEconomy
    val ecoColor = if (eco != null) {
        if (isCanada) {
            when {
                eco <= driverSettings.fuelTargetL100km -> EmeraldOnDuty
                eco <= driverSettings.fuelWarningL100km -> AmberSafety500
                else -> MaterialTheme.colorScheme.error
            }
        } else {
            when {
                eco >= driverSettings.fuelTargetMpg -> EmeraldOnDuty
                eco >= driverSettings.fuelWarningMpg -> AmberSafety500
                else -> MaterialTheme.colorScheme.error
            }
        }
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fuel_entry_card_${entry.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header Row: Date & Station + Delete Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.formattedDate(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = AmberSafety500
                    )
                    val locationTitle = listOf(entry.stationName, entry.cityState).filter { it.isNotBlank() }.joinToString(" • ")
                    Text(
                        text = locationTitle.ifBlank { currentStrings.fuelUnspecifiedLocation },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }

                // Economy Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ecoColor.copy(alpha = 0.15f))
                        .border(1.dp, ecoColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = entry.formattedEconomy(currentStrings.fuelInitialBaseline),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = ecoColor
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("delete_fuel_entry_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = currentStrings.delete,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))

            // Details Row: Odometer, Quantity, Price, Total Cost
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = currentStrings.fuelOdometerHeader,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format(Locale.US, "%,d %s", entry.odometer, if (isCanada) "km" else "mi"),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Column {
                    Text(
                        text = if (isCanada) currentStrings.fuelVolumeHeaderCanada else currentStrings.fuelVolumeHeaderUs,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f", entry.quantity),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Column {
                    Text(
                        text = currentStrings.fuelPriceHeader,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format(Locale.US, "$%.3f", entry.pricePerUnit),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = currentStrings.fuelCostHeader,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format(Locale.US, "$%.2f", entry.totalCost),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = AmberSafety500
                    )
                }
            }

            if (entry.truckNumber.isNotBlank() || entry.notes.isNotBlank()) {
                val extras = listOf(
                    if (entry.truckNumber.isNotBlank()) String.format(Locale.US, currentStrings.fuelUnitNumberPrefix, entry.truckNumber) else null,
                    if (entry.notes.isNotBlank()) entry.notes else null
                ).filterNotNull().joinToString(" • ")
                Text(
                    text = extras,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
