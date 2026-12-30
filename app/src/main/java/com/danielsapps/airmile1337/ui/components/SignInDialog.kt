package com.danielsapps.airmile1337.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.repository.RestComplianceCheck
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.theme.WarningOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInDialog(
    defaultBaseOfOperations: String,
    defaultTruckNumber: String,
    defaultTrailerNumber: String,
    savedTrailers: List<String> = emptyList(),
    defaultStartOdometer: Int = 0,
    restCheck: RestComplianceCheck,
    driverSettings: com.danielsapps.airmile1337.data.model.DriverSettingsEntity,
    onDismiss: () -> Unit,
    onConfirmSignIn: (baseOfOps: String, truck: String, trailer: String, odo: Int, confirmed150: Boolean, notes: String, saveTrailerToList: Boolean) -> Unit
) {
    val isCanada = driverSettings.isCanada()
    val distanceUnit = driverSettings.getDistanceUnit()
    val requiredRestHours = driverSettings.getRequiredRestHours()
    val strings = remember(driverSettings.appLanguage) { com.danielsapps.airmile1337.util.AppLocalization.getStrings(driverSettings.appLanguage) }
    var baseOfOperations by remember { mutableStateOf(defaultBaseOfOperations) }
    var truckNumber by remember { mutableStateOf(defaultTruckNumber) }
    var trailerNumber by remember { mutableStateOf(defaultTrailerNumber) }
    var startOdometerText by remember { mutableStateOf(if (defaultStartOdometer > 0) defaultStartOdometer.toString() else "") }
    var is150Confirmed by remember { mutableStateOf(true) }
    var saveTrailerToList by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }

    val context = LocalContext.current
    val currentTime = com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(System.currentTimeMillis(), driverSettings.timeFormatPref, context, includeDate = "", includeTimezone = false) + SimpleDateFormat(", MMM d", Locale.US).format(Date())

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("sign_in_dialog"),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Business,
                    contentDescription = null,
                    tint = AmberSafety500,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = strings.signInTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = String.format(Locale.US, strings.reportingTimeHeaderFormat, currentTime),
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
                    .verticalScroll(rememberScrollState())
            ) {
                // Rest Compliance Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (restCheck.compliant) EmeraldOnDuty.copy(alpha = 0.12f) else WarningOrange.copy(alpha = 0.12f))
                        .border(
                            1.dp,
                            if (restCheck.compliant) EmeraldOnDuty.copy(alpha = 0.4f) else WarningOrange.copy(alpha = 0.4f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (restCheck.compliant) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (restCheck.compliant) EmeraldOnDuty else WarningOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (restCheck.compliant) {
                                    String.format(Locale.US, strings.restMetBannerFormat, requiredRestHours)
                                } else {
                                    String.format(Locale.US, strings.restCautionBannerFormat, requiredRestHours)
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (restCheck.compliant) EmeraldOnDuty else WarningOrange
                            )
                            Text(
                                text = String.format(Locale.US, strings.restElapsedBannerDescFormat, restCheck.formatOffDutyHours(strings), requiredRestHours),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Primary Terminal Location (Required)
                Text(
                    text = strings.terminalLocationRequired,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = baseOfOperations,
                    onValueChange = { baseOfOperations = it },
                    placeholder = { Text(strings.terminalAddressPlaceholder) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_base_of_operations"),
                    singleLine = false,
                    maxLines = 2
                )


                Spacer(modifier = Modifier.height(12.dp))

                // Vehicle Details (Vertically stacked for clear typing space)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = truckNumber,
                        onValueChange = { truckNumber = it },
                        label = { Text(strings.truckNumberField) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_truck_number"),
                        singleLine = true
                    )

                    TrailerSelectorRow(
                        trailerNumber = trailerNumber,
                        onTrailerChange = { trailerNumber = it },
                        savedTrailers = savedTrailers,
                        label = strings.trailerNumberField
                    )
                }

                // Checkbox: Save trailer to list
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = saveTrailerToList,
                        onCheckedChange = { saveTrailerToList = it },
                        colors = CheckboxDefaults.colors(checkedColor = AmberSafety500)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.saveTrailerToListLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Starting Odometer
                OdometerInputField(
                    value = startOdometerText,
                    onValueChange = { startOdometerText = it },
                    label = "${strings.startingOdometerField} ($distanceUnit)",
                    placeholderText = strings.odometerReadingPlaceholder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_start_odometer")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Exemption Certification Checkbox
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = is150Confirmed,
                        onCheckedChange = { is150Confirmed = it },
                        colors = CheckboxDefaults.colors(checkedColor = AmberSafety500),
                        modifier = Modifier.testTag("checkbox_150_air_mile")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCanada) {
                            strings.certify160KmCanada
                        } else {
                            strings.certify150AirMileUs
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val odo = startOdometerText.toIntOrNull() ?: 0
                    onConfirmSignIn(baseOfOperations, truckNumber, trailerNumber, odo, is150Confirmed, notes, saveTrailerToList)
                },
                enabled = baseOfOperations.isNotBlank() && is150Confirmed,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnDuty),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("confirm_sign_in_button"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = strings.reportForDutyButton,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    color = MaterialTheme.colorScheme.onTertiary
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(strings.cancel, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
