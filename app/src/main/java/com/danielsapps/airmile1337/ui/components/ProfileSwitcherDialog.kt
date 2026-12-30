package com.danielsapps.airmile1337.ui.components

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MergeType
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.viewmodel.ShortHaulViewModel

@Composable
fun ProfileSwitcherDialog(
    viewModel: ShortHaulViewModel,
    isStartupModal: Boolean = false,
    onDismiss: () -> Unit,
    onOpenMergeDialog: () -> Unit
) {
    val profiles by viewModel.allDriverProfiles.collectAsState()
    val activeId by viewModel.activeProfileId.collectAsState()
    val currentDriverSettings by viewModel.driverSettings.collectAsState()
    val strings = remember(currentDriverSettings.appLanguage) {
        com.danielsapps.airmile1337.util.AppLocalization.getStrings(currentDriverSettings.appLanguage)
    }

    var showPinDialogForProfile by remember { mutableStateOf<DriverSettingsEntity?>(null) }
    var showCreateProfileDialog by remember { mutableStateOf(false) }

    if (showPinDialogForProfile != null) {
        val target = showPinDialogForProfile!!
        ProfilePinDialog(
            title = String.format(strings.profileEnterPinForTitle, target.driverName.ifBlank { String.format(strings.activeDriverChipFormat, target.id) }),
            subtitle = strings.profileProtectedSubtitle,
            expectedPin = target.pinCode,
            strings = strings,
            onPinConfirmed = { pin ->
                viewModel.switchProfile(target.id, pin) { success, _ ->
                    if (success) {
                        showPinDialogForProfile = null
                        onDismiss()
                    }
                }
            },
            onDismiss = { showPinDialogForProfile = null }
        )
    }

    if (showCreateProfileDialog) {
        CreateProfileDialog(
            strings = strings,
            onConfirm = { name, truck, pin ->
                viewModel.createNewDriverProfile(name, pin, truck) {
                    showCreateProfileDialog = false
                    onDismiss()
                }
            },
            onDismiss = { showCreateProfileDialog = false }
        )
    }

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
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = AmberSafety500,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = if (isStartupModal) strings.profileSwitcherStartupTitle else strings.profileSwitcherSettingsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isStartupModal) strings.profileSwitcherStartupSubtitle else strings.profileSwitcherSettingsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = !isStartupModal),
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(profiles, key = { it.id }) { profile ->
                        val isCurrent = profile.id == activeId
                        val initials = profile.driverName.trim().split(" ")
                            .filter { it.isNotBlank() }
                            .take(2)
                            .map { it.first().uppercase() }
                            .joinToString("")
                            .ifBlank { "D${profile.id}" }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (isCurrent) {
                                        onDismiss()
                                    } else if (profile.pinCode.isNotBlank()) {
                                        showPinDialogForProfile = profile
                                    } else {
                                        viewModel.switchProfile(profile.id) { success, _ ->
                                            if (success) onDismiss()
                                        }
                                    }
                                }
                                .testTag("profile_item_${profile.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) {
                                    AmberSafety500.copy(alpha = 0.12f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                }
                            ),
                            border = if (isCurrent) {
                                CardDefaults.outlinedCardBorder().copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(AmberSafety500)
                                )
                            } else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Avatar with initials
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isCurrent) AmberSafety500
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrent) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = profile.driverName.ifBlank { String.format(strings.activeDriverChipFormat, profile.id) },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (profile.pinCode.isNotBlank()) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = strings.pinProtectedDesc,
                                                tint = AmberSafety500,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }

                                    if (profile.defaultTruckNumber.isNotBlank()) {
                                        Text(
                                            text = String.format(strings.profileTruckDisplayFormat, profile.defaultTruckNumber),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (isCurrent) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(EmeraldOnDuty.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = strings.profileSwitcherActiveChip,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldOnDuty
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Actions: Add New Driver or Merge Profiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showCreateProfileDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("add_driver_profile_dialog_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = AmberSafety500
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.profileSwitcherAddProfile,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (profiles.size > 1) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenMergeDialog()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("open_merge_profiles_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MergeType,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.profileSwitcherMerge,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("close_profile_switcher_button")
            ) {
                Text(strings.hideCancelButton)
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun CreateProfileDialog(
    strings: com.danielsapps.airmile1337.util.AppStrings = com.danielsapps.airmile1337.util.AppLocalization.getStrings("en"),
    onConfirm: (name: String, truck: String, pin: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var truck by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, tint = AmberSafety500)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.profileNewDialogTitle, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text(strings.profileDriverNameLabel) },
                    placeholder = { Text(strings.placeholderDriverExample) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_profile_name_input")
                )

                OutlinedTextField(
                    value = truck,
                    onValueChange = { truck = it },
                    label = { Text(strings.profileTruckOptionalLabel) },
                    placeholder = { Text(strings.placeholderTruckUnitExample) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_profile_truck_input")
                )

                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                            pin = it
                        }
                    },
                    label = { Text(strings.profilePinOptionalLabel) },
                    placeholder = { Text(strings.profilePinLeaveBlank) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_profile_pin_input")
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isBlank()) {
                        errorMessage = strings.profileCreateErrorNameRequired
                    } else if (pin.isNotBlank() && pin.length != 4) {
                        errorMessage = strings.profileCreateErrorPinDigits
                    } else {
                        onConfirm(name.trim(), truck.trim(), pin.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                modifier = Modifier.testTag("confirm_create_profile_button")
            ) {
                Text(strings.profileCreateButton, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.hideCancelButton)
            }
        },
        shape = RoundedCornerShape(18.dp)
    )
}
