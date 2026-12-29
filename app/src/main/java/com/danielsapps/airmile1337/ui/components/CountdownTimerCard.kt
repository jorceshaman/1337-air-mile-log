package com.danielsapps.airmile1337.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.EmeraldOnDuty
import com.danielsapps.airmile1337.ui.theme.SlateBorder600
import com.danielsapps.airmile1337.ui.theme.SlateCard700
import com.danielsapps.airmile1337.ui.theme.ViolationRed
import com.danielsapps.airmile1337.ui.theme.WarningOrange
import com.danielsapps.airmile1337.ui.viewmodel.ShiftComplianceState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CountdownTimerCard(
    signInTimeMillis: Long,
    remainingMillis: Long,
    elapsedMillis: Long,
    complianceState: ShiftComplianceState,
    driverSettings: com.danielsapps.airmile1337.data.model.DriverSettingsEntity,
    modifier: Modifier = Modifier,
    remaining16hMillis: Long = 0L,
    is16HourExemptionActive: Boolean = false
) {
    val isCanada = driverSettings.isCanada()
    val appLanguage = driverSettings.appLanguage
    val strings = androidx.compose.runtime.remember(appLanguage) { com.danielsapps.airmile1337.util.AppLocalization.getStrings(appLanguage) }
    val maxShiftMillis = if (!isCanada && is16HourExemptionActive) 16L * 60 * 60 * 1000L else 14L * 60 * 60 * 1000L
    val progress = (elapsedMillis.toFloat() / maxShiftMillis.toFloat()).coerceIn(0f, 1f)

    val stateColor by animateColorAsState(
        targetValue = when (complianceState) {
            ShiftComplianceState.COMPLIANT_NORMAL -> EmeraldOnDuty
            ShiftComplianceState.COMPLIANT_WARNING -> AmberSafety500
            ShiftComplianceState.COMPLIANT_URGENT -> WarningOrange
            ShiftComplianceState.EXCEEDED_VIOLATION -> ViolationRed
            ShiftComplianceState.OFF_DUTY -> Color.Gray
        },
        label = "stateColor"
    )

    val timeText = if (remainingMillis > 0) {
        val totalSec = remainingMillis / 1000
        val hrs = totalSec / 3600
        val mins = (totalSec % 3600) / 60
        val secs = totalSec % 60
        String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    } else {
        val overtimeSec = Math.abs(remainingMillis) / 1000
        val hrs = overtimeSec / 3600
        val mins = (overtimeSec % 3600) / 60
        val secs = overtimeSec % 60
        String.format(Locale.US, "+%02d:%02d:%02d", hrs, mins, secs)
    }

    val window16hText = if (remaining16hMillis > 0) {
        val totalSec = remaining16hMillis / 1000
        val hrs = totalSec / 3600
        val mins = (totalSec % 3600) / 60
        val secs = totalSec % 60
        String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    } else {
        val overtimeSec = Math.abs(remaining16hMillis) / 1000
        val hrs = overtimeSec / 3600
        val mins = (overtimeSec % 3600) / 60
        val secs = overtimeSec % 60
        String.format(Locale.US, "+%02d:%02d:%02d", hrs, mins, secs)
    }

    val elapsedHours = elapsedMillis / (1000 * 60 * 60)
    val elapsedMins = (elapsedMillis / (1000 * 60)) % 60

    val context = LocalContext.current
    val startTimeFormatted = com.danielsapps.airmile1337.util.TimeFormatUtils.formatTime(signInTimeMillis, driverSettings.timeFormatPref, context)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("countdown_timer_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(stateColor.copy(alpha = 0.5f)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header (Stacked to prevent compliance tag squishing at large font scales)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (complianceState == ShiftComplianceState.EXCEEDED_VIOLATION) Icons.Default.Warning else Icons.Default.HourglassTop,
                        contentDescription = strings.timerShiftContentDesc,
                        tint = stateColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            isCanada -> strings.shiftWindowCanadaTitle
                            is16HourExemptionActive -> strings.shiftWindow16hTitle
                            else -> strings.shiftWindow14hTitle
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                // Compliance Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(stateColor.copy(alpha = 0.15f))
                        .border(1.dp, stateColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when (complianceState) {
                            ShiftComplianceState.COMPLIANT_NORMAL -> if (is16HourExemptionActive) "16H ${strings.compliantBadge.uppercase()}" else strings.compliantBadge.uppercase()
                            ShiftComplianceState.COMPLIANT_WARNING -> strings.timerWindowUnder2h
                            ShiftComplianceState.COMPLIANT_URGENT -> strings.timerUrgentUnder1h
                            ShiftComplianceState.EXCEEDED_VIOLATION -> if (isCanada || is16HourExemptionActive) strings.timerExceeded16h else strings.timerExceeded14h
                            ShiftComplianceState.OFF_DUTY -> strings.statusOffDuty
                        },
                        color = stateColor,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Large Digital Display
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    color = if (complianceState == ShiftComplianceState.EXCEEDED_VIOLATION) ViolationRed else MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.testTag("timer_countdown_display")
            )

            Text(
                text = if (remainingMillis >= 0) {
                    if (isCanada) strings.maxOnDutyRemainingCanada else strings.timeRemainingBeforeRelease
                } else {
                    if (isCanada) strings.exceeded14hOnDutyCanada else strings.exceeded14hConsecutive
                },
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (complianceState == ShiftComplianceState.EXCEEDED_VIOLATION) ViolationRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (complianceState == ShiftComplianceState.EXCEEDED_VIOLATION) FontWeight.Bold else FontWeight.Normal
                )
            )

            // In Canada mode: Show 16-Hour Elapsed Work Shift Window
            if (isCanada) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = strings.elapsedWindow16hPrefix,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = window16hText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (remaining16hMillis <= 0) ViolationRed else MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Indicator
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = stateColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom Shift Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = strings.reportedOnDutyLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = startTimeFormatted,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = strings.elapsedOnDutyLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${elapsedHours}h ${elapsedMins}m",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
