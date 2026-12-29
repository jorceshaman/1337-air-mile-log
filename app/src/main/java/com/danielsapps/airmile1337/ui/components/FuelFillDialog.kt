package com.danielsapps.airmile1337.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.data.model.FuelEntryEntity
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FuelFillDialog(
    driverSettings: DriverSettingsEntity,
    existingEntries: List<FuelEntryEntity>,
    initialTruckNumber: String = driverSettings.defaultTruckNumber,
    onDismiss: () -> Unit,
    onSave: (
        odometer: Long,
        quantity: Double,
        pricePerUnit: Double,
        stationName: String,
        cityState: String,
        dateEpochDay: Long,
        isMetric: Boolean,
        truckNumber: String,
        notes: String
    ) -> Unit
) {
    val currentStrings = remember(driverSettings.appLanguage) {
        com.danielsapps.airmile1337.util.AppLocalization.getStrings(driverSettings.appLanguage)
    }

    val isCanada = driverSettings.isCanada()
    val volumeUnit = if (isCanada) currentStrings.fuelUnitLitres else currentStrings.fuelUnitGallons
    val priceUnit = if (isCanada) currentStrings.fuelUnitPriceLitre else currentStrings.fuelUnitPriceGallon
    val economyUnit = if (isCanada) currentStrings.fuelUnitL100km else currentStrings.fuelUnitMpg

    var odometerText by remember {
        // Pre-fill with recent odometer if available, else empty
        val recentOdo = existingEntries.maxByOrNull { it.odometer }?.odometer
        mutableStateOf(recentOdo?.toString() ?: "")
    }
    var quantityText by remember { mutableStateOf("") }
    var pricePerUnitText by remember { mutableStateOf("") }
    var stationName by remember { mutableStateOf("") }
    var cityState by remember { mutableStateOf("") }
    var truckNumber by remember { mutableStateOf(initialTruckNumber) }
    var notes by remember { mutableStateOf("") }

    var selectedDateEpochDay by remember { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val formattedDate = remember(selectedDateEpochDay) {
        val date = LocalDate.ofEpochDay(selectedDateEpochDay)
        date.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US))
    }

    // Live calculations
    val parsedOdo = odometerText.toLongOrNull() ?: 0L
    val parsedQty = quantityText.toDoubleOrNull() ?: 0.0
    val parsedPrice = pricePerUnitText.toDoubleOrNull() ?: 0.0

    val calculatedTotalCost by remember(parsedQty, parsedPrice) {
        derivedStateOf { parsedQty * parsedPrice }
    }

    // Preview fuel economy
    val previewEconomy by remember(parsedOdo, parsedQty, isCanada, existingEntries) {
        derivedStateOf {
            val previous = existingEntries.filter { it.odometer < parsedOdo }.maxByOrNull { it.odometer }
            if (previous != null && parsedOdo > previous.odometer && parsedQty > 0.0) {
                val distance = (parsedOdo - previous.odometer).toDouble()
                if (isCanada) {
                    (parsedQty / distance) * 100.0
                } else {
                    distance / parsedQty
                }
            } else {
                null
            }
        }
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocalGasStation,
                    contentDescription = null,
                    tint = AmberSafety500,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = currentStrings.fuelFillDialogTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )
                    Text(
                        text = if (isCanada) currentStrings.fuelFillDialogSubtitleCanada else currentStrings.fuelFillDialogSubtitleUs,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live Economy & Total Cost Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = currentStrings.fuelTotalCost,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format(Locale.US, "$%.2f", calculatedTotalCost),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = AmberSafety500
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = String.format(Locale.US, currentStrings.fuelEstimatedEconomyFormat, economyUnit),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (previewEconomy != null) {
                                    String.format(Locale.US, "%.1f %s", previewEconomy, economyUnit)
                                } else {
                                    currentStrings.fuelInitialBaseline
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = if (previewEconomy != null) EmeraldOnDuty else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Date Picker row
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fuel_dialog_date_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = String.format(Locale.US, currentStrings.fuelFillDateButtonFormat, formattedDate),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                // Odometer Reading
                OutlinedTextField(
                    value = odometerText,
                    onValueChange = {
                        odometerText = it.filter { char -> char.isDigit() }
                        errorMessage = null
                    },
                    label = { Text(if (isCanada) currentStrings.fuelOdometerLabelCanada else currentStrings.fuelOdometerLabelUs) },
                    placeholder = { Text(currentStrings.fuelOdometerPlaceholder) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fuel_dialog_odometer_input")
                )

                // Volume & Price per unit (Stacked for clear layout)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = {
                            quantityText = it
                            errorMessage = null
                        },
                        label = { Text("$volumeUnit *") },
                        placeholder = { Text(if (isCanada) currentStrings.fuelQuantityPlaceholderCanada else currentStrings.fuelQuantityPlaceholderUs) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fuel_dialog_quantity_input")
                    )

                    OutlinedTextField(
                        value = pricePerUnitText,
                        onValueChange = {
                            pricePerUnitText = it
                            errorMessage = null
                        },
                        label = { Text("$priceUnit *") },
                        placeholder = { Text(if (isCanada) currentStrings.fuelPricePlaceholderCanada else currentStrings.fuelPricePlaceholderUs) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fuel_dialog_price_input")
                    )
                }

                // Station Name & City/State
                OutlinedTextField(
                    value = stationName,
                    onValueChange = { stationName = it },
                    label = { Text(currentStrings.fuelStationLabel) },
                    placeholder = { Text(if (isCanada) currentStrings.fuelStationPlaceholderCanada else currentStrings.fuelStationPlaceholderUs) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fuel_dialog_station_input")
                )

                OutlinedTextField(
                    value = cityState,
                    onValueChange = { cityState = it },
                    label = { Text(if (isCanada) currentStrings.fuelCityStateLabelCanada else currentStrings.fuelCityStateLabelUs) },
                    placeholder = { Text(if (isCanada) currentStrings.fuelCityStatePlaceholderCanada else currentStrings.fuelCityStatePlaceholderUs) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fuel_dialog_city_state_input")
                )

                // Truck Number & Notes
                OutlinedTextField(
                    value = truckNumber,
                    onValueChange = { truckNumber = it },
                    label = { Text(currentStrings.fuelVehicleLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fuel_dialog_truck_input")
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(currentStrings.fuelNotesLabel) },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fuel_dialog_notes_input")
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("fuel_dialog_error_text")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val odo = odometerText.toLongOrNull()
                    val qty = quantityText.toDoubleOrNull()
                    val price = pricePerUnitText.toDoubleOrNull()

                    if (odo == null || odo <= 0L) {
                        errorMessage = currentStrings.fuelErrorOdometer
                        return@Button
                    }
                    if (qty == null || qty <= 0.0) {
                        errorMessage = String.format(Locale.US, currentStrings.fuelErrorQuantity, volumeUnit)
                        return@Button
                    }
                    if (price == null || price < 0.0) {
                        errorMessage = currentStrings.fuelErrorPrice
                        return@Button
                    }

                    onSave(
                        odo,
                        qty,
                        price,
                        stationName.trim(),
                        cityState.trim(),
                        selectedDateEpochDay,
                        isCanada,
                        truckNumber.trim(),
                        notes.trim()
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("fuel_dialog_save_button")
            ) {
                Text(currentStrings.fuelSaveFillUpButton, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("fuel_dialog_cancel_button")
            ) {
                Text(currentStrings.fuelCancelButton)
            }
        }
    )

    // Optional Material3 Date Picker Dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.ofEpochDay(selectedDateEpochDay)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val localDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.of("UTC"))
                            .toLocalDate()
                        selectedDateEpochDay = localDate.toEpochDay()
                    }
                    showDatePicker = false
                }) {
                    Text(currentStrings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(currentStrings.cancel)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
