package com.danielsapps.airmile1337.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty

data class AppFeatureItem(
    val id: String,
    val title: String,
    val summary: String,
    val deepDetails: String,
    val badge: String,
    val icon: ImageVector = Icons.Default.CheckCircle
)

object AppFeaturesRegistry {
    fun getFeatures(strings: com.danielsapps.airmile1337.util.AppStrings): List<AppFeatureItem> = listOf(
        AppFeatureItem(
            id = "room_sqlite",
            title = strings.featRoomTitle,
            summary = strings.featRoomSummary,
            deepDetails = strings.featRoomDetails,
            badge = strings.featRoomBadge,
            icon = Icons.Default.Security
        ),
        AppFeatureItem(
            id = "multi_profile",
            title = strings.featMultiProfileTitle,
            summary = strings.featMultiProfileSummary,
            deepDetails = strings.featMultiProfileDetails,
            badge = strings.featMultiProfileBadge,
            icon = Icons.Default.Group
        ),
        AppFeatureItem(
            id = "pin_protection",
            title = strings.featPinTitle,
            summary = strings.featPinSummary,
            deepDetails = strings.featPinDetails,
            badge = strings.featPinBadge,
            icon = Icons.Default.Lock
        ),
        AppFeatureItem(
            id = "shared_fleet",
            title = strings.featSharedFleetTitle,
            summary = strings.featSharedFleetSummary,
            deepDetails = strings.featSharedFleetDetails,
            badge = strings.featSharedFleetBadge,
            icon = Icons.Default.Sync
        ),
        AppFeatureItem(
            id = "geofencing_gps",
            title = strings.featGeofencingTitle,
            summary = strings.featGeofencingSummary,
            deepDetails = strings.featGeofencingDetails,
            badge = strings.featGeofencingBadge,
            icon = Icons.Default.LocationOn
        ),
        AppFeatureItem(
            id = "hos_timer",
            title = strings.featHosTimerTitle,
            summary = strings.featHosTimerSummary,
            deepDetails = strings.featHosTimerDetails,
            badge = strings.featHosTimerBadge,
            icon = Icons.Default.Speed
        ),
        AppFeatureItem(
            id = "pdf_exports",
            title = strings.featPdfTitle,
            summary = strings.featPdfSummary,
            deepDetails = strings.featPdfDetails,
            badge = strings.featPdfBadge,
            icon = Icons.Default.PictureAsPdf
        ),
        AppFeatureItem(
            id = "dvir_inspections",
            title = strings.featDvirTitle,
            summary = strings.featDvirSummary,
            deepDetails = strings.featDvirDetails,
            badge = strings.featDvirBadge,
            icon = Icons.AutoMirrored.Filled.Assignment
        ),
        AppFeatureItem(
            id = "fuel_tracker",
            title = strings.featFuelTitle,
            summary = strings.featFuelSummary,
            deepDetails = strings.featFuelDetails,
            badge = strings.featFuelBadge,
            icon = Icons.Default.LocalGasStation
        ),
        AppFeatureItem(
            id = "payday_overtime",
            title = strings.featPaydayTitle,
            summary = strings.featPaydaySummary,
            deepDetails = strings.featPaydayDetails,
            badge = strings.featPaydayBadge,
            icon = Icons.Default.AttachMoney
        ),
        AppFeatureItem(
            id = "duty_notifications",
            title = strings.featNotificationsTitle,
            summary = strings.featNotificationsSummary,
            deepDetails = strings.featNotificationsDetails,
            badge = strings.featNotificationsBadge,
            icon = Icons.Default.Notifications
        ),
        AppFeatureItem(
            id = "backups_archive",
            title = strings.featBackupsTitle,
            summary = strings.featBackupsSummary,
            deepDetails = strings.featBackupsDetails,
            badge = strings.featBackupsBadge,
            icon = Icons.Default.Save
        ),
        AppFeatureItem(
            id = "solar_engine",
            title = strings.featSolarTitle,
            summary = strings.featSolarSummary,
            deepDetails = strings.featSolarDetails,
            badge = strings.featSolarBadge,
            icon = Icons.Default.WbSunny
        ),
        AppFeatureItem(
            id = "zero_tracking",
            title = strings.featZeroTrackingTitle,
            summary = strings.featZeroTrackingSummary,
            deepDetails = strings.featZeroTrackingDetails,
            badge = strings.featZeroTrackingBadge,
            icon = Icons.Default.CheckCircle
        )
    )
}

/**
 * Reusable App Features & Offline Assurance Module.
 *
 * Provides an interactive accordion listing all 100% offline features, with:
 * - Dropdown chevron arrows on each feature line to expand into technical and compliance details
 * - "Expand All" / "Collapse All" quick action buttons
 * - Modern Material Design 3 cards with vibrant status badges
 */
@Composable
fun AppFeaturesContent(
    modifier: Modifier = Modifier,
    isEmbeddedInCard: Boolean = true,
    strings: com.danielsapps.airmile1337.util.AppStrings = com.danielsapps.airmile1337.util.AppLocalization.getStrings("en")
) {
    val features = remember(strings) { AppFeaturesRegistry.getFeatures(strings) }
    var expandedItemIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val allExpanded = expandedItemIds.size == features.size

    fun toggleExpandAll() {
        expandedItemIds = if (allExpanded) {
            emptySet()
        } else {
            features.map { it.id }.toSet()
        }
    }

    fun toggleItem(id: String) {
        expandedItemIds = if (expandedItemIds.contains(id)) {
            expandedItemIds - id
        } else {
            expandedItemIds + id
        }
    }

    val content = @Composable {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isEmbeddedInCard) 16.dp else 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(EmeraldOnDuty.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldOnDuty,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.offlineCapabilityTitle,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp),
                            color = EmeraldOnDuty,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.offlineCapabilitySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                TextButton(
                    onClick = { toggleExpandAll() },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("toggle_expand_all_features_button")
                ) {
                    Text(
                        text = if (allExpanded) strings.collapseAll else strings.expandAll,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = AmberSafety500
                    )
                }
            }

            Text(
                text = strings.offlineCapabilityIntro,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                modifier = Modifier.padding(vertical = 2.dp)
            )

            // Accordion List
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                features.forEach { feature ->
                    val isExpanded = expandedItemIds.contains(feature.id)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                1.dp,
                                if (isExpanded) EmeraldOnDuty.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { toggleItem(feature.id) }
                            .testTag("feature_item_${feature.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isExpanded) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                            }
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldOnDuty.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = feature.icon,
                                            contentDescription = null,
                                            tint = EmeraldOnDuty,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = feature.title,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f, fill = false),
                                                maxLines = if (isExpanded) 2 else 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(EmeraldOnDuty.copy(alpha = 0.15f))
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = feature.badge,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                                    color = EmeraldOnDuty
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = feature.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                IconButton(
                                    onClick = { toggleItem(feature.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("chevron_${feature.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (isExpanded) strings.collapseAll else strings.expandAll,
                                        tint = if (isExpanded) EmeraldOnDuty else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            // Expanded detail body
                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                                            .border(BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)), RoundedCornerShape(8.dp))
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = feature.deepDetails,
                                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                            color = MaterialTheme.colorScheme.onSurface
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

    if (isEmbeddedInCard) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .testTag("offline_assurance_card"),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, EmeraldOnDuty.copy(alpha = 0.5f))
        ) {
            content()
        }
    } else {
        Box(modifier = modifier.fillMaxWidth()) {
            content()
        }
    }
}

/**
 * Full-Screen Dialog displayed on first startup directly after user initial setup selections.
 */
@Composable
fun AppFeaturesFirstLaunchDialog(
    onDismiss: () -> Unit,
    strings: com.danielsapps.airmile1337.util.AppStrings = com.danielsapps.airmile1337.util.AppLocalization.getStrings("en")
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .heightIn(max = 720.dp)
            .testTag("app_features_first_launch_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(EmeraldOnDuty.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldOnDuty,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = strings.appFeaturesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = strings.appFeaturesSubtitle,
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
                    .padding(vertical = 4.dp)
            ) {
                AppFeaturesContent(
                    isEmbeddedInCard = false,
                    strings = strings
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnDuty),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("dismiss_app_features_dialog_button")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.gotItLetsDrive, fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}
