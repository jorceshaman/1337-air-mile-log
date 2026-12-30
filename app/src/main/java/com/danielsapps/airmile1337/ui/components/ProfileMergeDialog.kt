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
import androidx.compose.material.icons.automirrored.filled.MergeType
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.ViolationRed
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileMergeDialog(
    viewModel: ShortHaulViewModel,
    onDismiss: () -> Unit,
    onMergeCompleted: (String) -> Unit
) {
    val profiles by viewModel.allDriverProfiles.collectAsState()
    val activeId by viewModel.activeProfileId.collectAsState()
    val currentDriverSettings by viewModel.driverSettings.collectAsState()
    val strings = remember(currentDriverSettings.appLanguage) {
        com.danielsapps.airmile1337.util.AppLocalization.getStrings(currentDriverSettings.appLanguage)
    }
    val context = LocalContext.current

    var sourceProfileId by remember {
        mutableStateOf(profiles.firstOrNull { it.id != activeId }?.id ?: profiles.firstOrNull()?.id ?: 1)
    }
    var destinationProfileId by remember {
        mutableStateOf(activeId)
    }

    var sourcePinInput by remember { mutableStateOf("") }
    var destPinInput by remember { mutableStateOf("") }
    var sourceDropdownExpanded by remember { mutableStateOf(false) }
    var destDropdownExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isMerging by remember { mutableStateOf(false) }

    val sourceProfile = profiles.firstOrNull { it.id == sourceProfileId }
    val destProfile = profiles.firstOrNull { it.id == destinationProfileId }

    AlertDialog(
        onDismissRequest = { if (!isMerging) onDismiss() },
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
                        imageVector = Icons.AutoMirrored.Filled.MergeType,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = strings.mergeProfilesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.mergeProfilesSubtitle,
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
                // Info Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = AmberSafety500.copy(alpha = 0.08f)),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500.copy(alpha = 0.4f)))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = AmberSafety500,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.mergeProfilesWarning,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // 1. Source Profile Dropdown
                Text(
                    text = strings.mergeSourceProfileTitle,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ExposedDropdownMenuBox(
                    expanded = sourceDropdownExpanded,
                    onExpandedChange = { sourceDropdownExpanded = !sourceDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = "${sourceProfile?.let { it.driverName.ifBlank { String.format(strings.activeDriverChipFormat, it.id) } }.orEmpty()} ${if (sourceProfile?.pinCode?.isNotBlank() == true) "🔒" else ""}",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sourceDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("source_profile_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = sourceDropdownExpanded,
                        onDismissRequest = { sourceDropdownExpanded = false }
                    ) {
                        profiles.forEach { p ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(p.driverName.ifBlank { String.format(strings.activeDriverChipFormat, p.id) })
                                        if (p.pinCode.isNotBlank()) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp), tint = AmberSafety500)
                                        }
                                    }
                                },
                                onClick = {
                                    sourceProfileId = p.id
                                    sourceDropdownExpanded = false
                                    errorMessage = null
                                }
                            )
                        }
                    }
                }

                // If Source Profile requires PIN
                if (sourceProfile?.pinCode?.isNotBlank() == true) {
                    OutlinedTextField(
                        value = sourcePinInput,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) sourcePinInput = it },
                        label = { Text(strings.enterSourceDriverPin) },
                        placeholder = { Text(strings.fourDigitPinPlaceholder) },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = AmberSafety500) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("source_pin_input")
                    )
                }

                // Arrow indicator
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // 2. Destination Profile Dropdown
                Text(
                    text = strings.mergeDestProfileTitle,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ExposedDropdownMenuBox(
                    expanded = destDropdownExpanded,
                    onExpandedChange = { destDropdownExpanded = !destDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = "${destProfile?.let { it.driverName.ifBlank { String.format(strings.activeDriverChipFormat, it.id) } }.orEmpty()} ${if (destProfile?.pinCode?.isNotBlank() == true) "🔒" else ""}",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = destDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("dest_profile_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = destDropdownExpanded,
                        onDismissRequest = { destDropdownExpanded = false }
                    ) {
                        profiles.forEach { p ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(p.driverName.ifBlank { String.format(strings.activeDriverChipFormat, p.id) })
                                        if (p.pinCode.isNotBlank()) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp), tint = AmberSafety500)
                                        }
                                    }
                                },
                                onClick = {
                                    destinationProfileId = p.id
                                    destDropdownExpanded = false
                                    errorMessage = null
                                }
                            )
                        }
                    }
                }

                // If Destination Profile requires PIN
                if (destProfile?.pinCode?.isNotBlank() == true) {
                    OutlinedTextField(
                        value = destPinInput,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) destPinInput = it },
                        label = { Text(strings.enterDestinationDriverPin) },
                        placeholder = { Text(strings.fourDigitPinPlaceholder) },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = AmberSafety500) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dest_pin_input")
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = ViolationRed,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (sourceProfileId == destinationProfileId) {
                        errorMessage = strings.mergeErrorSameProfile
                        return@Button
                    }
                    if (sourceProfile?.pinCode?.isNotBlank() == true && sourcePinInput.isBlank()) {
                        errorMessage = strings.mergeErrorSourcePinRequired
                        return@Button
                    }
                    if (destProfile?.pinCode?.isNotBlank() == true && destPinInput.isBlank()) {
                        errorMessage = strings.mergeErrorDestPinRequired
                        return@Button
                    }

                    isMerging = true
                    viewModel.mergeDriverProfiles(
                        sourceId = sourceProfileId,
                        destinationId = destinationProfileId,
                        sourcePin = sourcePinInput.ifBlank { null },
                        destPin = destPinInput.ifBlank { null },
                        context = context
                    ) { success, msg ->
                        isMerging = false
                        if (success) {
                            onMergeCompleted(msg ?: strings.mergeSuccessDefault)
                            onDismiss()
                        } else {
                            errorMessage = msg ?: strings.mergeErrorFailedDefault
                        }
                    }
                },
                enabled = !isMerging,
                colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("execute_merge_profiles_button")
            ) {
                Text(if (isMerging) strings.mergeInProgress else strings.mergeConfirmButton, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isMerging,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(strings.hideCancelButton)
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}
