package com.danielsapps.airmile1337.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import com.danielsapps.airmile1337.data.model.ShortHaulShiftEntity
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.theme.SlateBorder600
import com.danielsapps.airmile1337.ui.theme.SlateCard700
import com.danielsapps.airmile1337.ui.theme.ViolationRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SignOutDialog(
    activeShift: ShortHaulShiftEntity,
    elapsedMillis: Long,
    driverSettings: com.danielsapps.airmile1337.data.model.DriverSettingsEntity,
    onDismiss: () -> Unit,
    onConfirmSignOut: (endOdometer: Int, notes: String) -> Unit
) {
    val isCanada = driverSettings.isCanada()
    val distanceUnit = driverSettings.getDistanceUnit()
    val strings = remember(driverSettings.appLanguage) { com.danielsapps.airmile1337.util.AppLocalization.getStrings(driverSettings.appLanguage) }
    var endOdometerText by remember { mutableStateOf(if (activeShift.startOdometer > 0) activeShift.startOdometer.toString() else "") }
    var notes by remember(activeShift.id, activeShift.notes) { mutableStateOf(activeShift.userNotes) }
    var confirmedReturnedToBase by remember { mutableStateOf(true) }
    val localizedGeneratedPreview = remember(activeShift.notes, activeShift.generatedNotes, activeShift.offDutyBreakMinutes, activeShift.breakStartTimeMillis, strings) {
        val totalBreakMins = activeShift.getTotalBreakMinutesAt(System.currentTimeMillis())
        val previewGen = com.danielsapps.airmile1337.data.model.GeneratedShiftNotes.withBreakMinutes(
            activeShift.effectiveGeneratedNotes,
            totalBreakMins
        )
        com.danielsapps.airmile1337.data.model.GeneratedShiftNotes.formatLocalized(
            generatedNotes = previewGen,
            strings = strings,
            includeOffDutyLabel = false
        )
    }

    val elapsedHours = elapsedMillis / (1000 * 60 * 60)
    val elapsedMins = (elapsedMillis / (1000 * 60)) % 60
    val maxShiftHours = if (isCanada) 16 else 14
    val isUnderLimit = elapsedMillis <= (maxShiftHours.toLong() * 60 * 60 * 1000L)

    val context = LocalContext.current
    val currentTime = com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(System.currentTimeMillis(), driverSettings.timeFormatPref, context) + SimpleDateFormat(", MMM d", Locale.US).format(Date())

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("sign_out_dialog"),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    tint = AmberSafety500,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = strings.signOutTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = String.format(Locale.US, strings.releaseTimeHeaderFormat, currentTime),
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
                // Shift Compliance Result Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isUnderLimit) EmeraldOnDuty.copy(alpha = 0.12f) else ViolationRed.copy(alpha = 0.12f))
                        .border(
                            1.dp,
                            if (isUnderLimit) EmeraldOnDuty.copy(alpha = 0.4f) else ViolationRed.copy(alpha = 0.4f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isUnderLimit) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (isUnderLimit) EmeraldOnDuty else ViolationRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isUnderLimit) {
                                    String.format(strings.signOutShiftUnderLimitFormat, maxShiftHours)
                                } else {
                                    String.format(strings.signOutShiftExceededLimitFormat, maxShiftHours)
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isUnderLimit) EmeraldOnDuty else ViolationRed
                            )
                            Text(
                                text = if (isCanada) {
                                    String.format(strings.signOutTotalDutyTimeFormatCanada, elapsedHours, elapsedMins)
                                } else {
                                    String.format(strings.signOutTotalDutyTimeFormatUs, elapsedHours, elapsedMins)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Base of Operations reminder
                Text(
                    text = String.format(strings.signOutReleaseLocationFormat, activeShift.baseOfOperations),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Ending Odometer
                OdometerInputField(
                    value = endOdometerText,
                    onValueChange = { endOdometerText = it },
                    label = "${strings.endingOdometerField} ($distanceUnit)",
                    placeholderText = strings.odometerReadingPlaceholder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_end_odometer")
                )

                val startOdo = activeShift.startOdometer
                val endOdo = endOdometerText.toIntOrNull() ?: startOdo
                val distanceTraveled = (endOdo - startOdo).coerceAtLeast(0)

                if (startOdo > 0 && endOdo >= startOdo) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${strings.totalDistance}: $distanceTraveled $distanceUnit",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = AmberSafety500
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Shift Notes (User-entered)
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.shiftNotesRouteSummaryField) },
                    placeholder = { Text(strings.notesWorkSummaryPlaceholder) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                if (localizedGeneratedPreview.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .padding(8.dp)
                    ) {
                        Column {
                            Text(
                                text = strings.exportSectionNotes.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AmberSafety500
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = localizedGeneratedPreview,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Confirmation Checkbox
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = confirmedReturnedToBase,
                        onCheckedChange = { confirmedReturnedToBase = it },
                        colors = CheckboxDefaults.colors(checkedColor = AmberSafety500),
                        modifier = Modifier.testTag("checkbox_returned_base")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCanada) {
                            strings.signOutCertifyReturnedCanada
                        } else {
                            strings.signOutCertifyReturnedUs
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
                    val endOdo = endOdometerText.toIntOrNull() ?: activeShift.startOdometer
                    onConfirmSignOut(endOdo, notes)
                },
                enabled = confirmedReturnedToBase,
                colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("confirm_sign_out_button"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = strings.completeShiftSignOutButton,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    color = MaterialTheme.colorScheme.onPrimary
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
