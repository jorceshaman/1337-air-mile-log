package com.danielsapps.airmile1337.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.BuildConfig
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.BlueTransit
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.util.BackupPreview

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun BackupImportTargetDialog(
    preview: BackupPreview,
    isMultiProfileEnabled: Boolean,
    currentDriverName: String,
    strings: com.danielsapps.airmile1337.util.AppStrings = com.danielsapps.airmile1337.util.AppLocalization.getStrings("en"),
    onConfirmImport: (createAsNewProfile: Boolean, newProfileName: String, mergeRecords: Boolean, restoreSettings: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var createAsNewProfile by remember { mutableStateOf(isMultiProfileEnabled) }
    var newProfileNameInput by remember {
        mutableStateOf(preview.driverName.ifBlank { strings.backupImportDefaultNewName })
    }
    var mergeRecords by remember { mutableStateOf(true) }
    var restoreSettings by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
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
                        imageVector = Icons.Default.Archive,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = strings.importBackupTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.importBackupSubtitle,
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Archive details card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = String.format(strings.backupImportDriverFormat, preview.driverName.ifBlank { strings.backupImportUnnamedDriver }),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (preview.carrierName.isNotBlank()) {
                            Text(
                                text = String.format(strings.backupImportCarrierFormat, preview.carrierName),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = String.format(strings.backupImportRecordsSummaryFormat, preview.shiftCount, preview.dvirCount) +
                                    (if (preview.fuelCount > 0) " • ${preview.fuelCount} ${strings.navFuel}" else "") +
                                    (if (preview.payRecordCount > 0) " • ${preview.payRecordCount} ${strings.navPayday}" else ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        // Build number badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (preview.hasBuildDelta) AmberSafety500.copy(alpha = 0.15f)
                                        else EmeraldOnDuty.copy(alpha = 0.15f)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (preview.buildNumber > 0) String.format(strings.backupImportBuildFormat, preview.buildNumber, preview.versionName) else preview.appVersion,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (preview.hasBuildDelta) AmberSafety500 else EmeraldOnDuty
                                )
                            }
                            if (preview.hasBuildDelta) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.backupImportAutoReconcileNotice,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // If multi-profile is enabled, give explicit destination options
                if (isMultiProfileEnabled) {
                    Text(
                        text = strings.backupImportWhereToTitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Option 1: Create New Profile
                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { createAsNewProfile = true }
                            .testTag("import_as_new_profile_option"),
                        shape = RoundedCornerShape(12.dp),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = androidx.compose.ui.graphics.SolidColor(
                                if (createAsNewProfile) AmberSafety500 else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = createAsNewProfile,
                                onClick = { createAsNewProfile = true },
                                colors = RadioButtonDefaults.colors(selectedColor = AmberSafety500)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.backupImportNewProfileTitle,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = strings.backupImportNewProfileDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (createAsNewProfile) {
                        OutlinedTextField(
                            value = newProfileNameInput,
                            onValueChange = { newProfileNameInput = it },
                            label = { Text(strings.profileNameForImportedData) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_new_profile_name_input")
                        )
                    }

                    // Option 2: Restore into Existing Profile
                    OutlinedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { createAsNewProfile = false }
                            .testTag("import_into_existing_profile_option"),
                        shape = RoundedCornerShape(12.dp),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = androidx.compose.ui.graphics.SolidColor(
                                if (!createAsNewProfile) AmberSafety500 else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = !createAsNewProfile,
                                onClick = { createAsNewProfile = false },
                                colors = RadioButtonDefaults.colors(selectedColor = AmberSafety500)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = String.format(strings.backupImportActiveProfileTitleFormat, currentDriverName.ifBlank { strings.backupImportCurrentDriver }),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = strings.backupImportActiveProfileDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Options: Merge Records & Restore Settings
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { mergeRecords = !mergeRecords }
                ) {
                    Checkbox(
                        checked = mergeRecords,
                        onCheckedChange = { mergeRecords = it },
                        colors = CheckboxDefaults.colors(checkedColor = AmberSafety500)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.backupImportMergeRecordsCheckbox,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { restoreSettings = !restoreSettings }
                ) {
                    Checkbox(
                        checked = restoreSettings,
                        onCheckedChange = { restoreSettings = it },
                        colors = CheckboxDefaults.colors(checkedColor = AmberSafety500)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.importRestoreSettingsLabel,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmImport(
                        createAsNewProfile,
                        newProfileNameInput.trim().ifBlank { preview.driverName.ifBlank { strings.backupImportDefaultNewName } },
                        mergeRecords,
                        restoreSettings
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("confirm_import_backup_button")
            ) {
                Text(strings.importStartButton, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("cancel_import_backup_button")
            ) {
                Text(strings.hideCancelButton)
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}
