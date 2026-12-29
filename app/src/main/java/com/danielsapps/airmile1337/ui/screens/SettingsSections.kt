package com.danielsapps.airmile1337.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.ui.theme.AmberSafety500

@Composable
fun SettingsRegulationInfoBox(
    currentSettings: DriverSettingsEntity,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Text(
            text = if (currentSettings.isCanada()) "FULL CANADIAN 160 KM EXEMPTION REGULATIONS" else "FULL FMCSA 150 AIR-MILE EXEMPTION REGULATIONS",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = AmberSafety500
        )
        Spacer(modifier = Modifier.padding(top = 8.dp))
        Text(
            text = if (currentSettings.isCanada()) {
                "• 160 km Operating Radius: Driver operates exclusively within a 160-kilometer radius of the home terminal (SOR/2005-313 s. 77(3)).\n\n" +
                "• 14-Hour On-Duty Constraint: Driver does not exceed 14 hours of total on-duty time in a work shift (s. 13(2)).\n\n" +
                "• 16-Hour Elapsed Window: Driving is prohibited after 16 hours have elapsed from the start of the work shift (s. 13(3)).\n\n" +
                "• 8 Consecutive Hours Off-Duty: Driver takes at least 8 consecutive hours of off-duty rest prior to each work shift.\n\n" +
                "• ELD Mandate Exemption: Qualified short-haul drivers operating under the 160 km exemption are legally exempt from standard ELDs and RODS logbooks."
            } else {
                "• 150 Air-Mile Radius: Driver operates exclusively within a 150 nautical air-mile radius (~172.6 statute miles) of the designated normal work reporting location (49 CFR § 395.1(e)(1)).\n\n" +
                "• 14 Consecutive Hour Limit: Driver returns to the normal work reporting location and is released from duty within 14 consecutive hours.\n\n" +
                "• 10 Consecutive Hours Off-Duty: At least 10 consecutive hours off duty must separate each 14-hour on-duty shift.\n\n" +
                "• 30-Minute Rest Break Exemption: Qualified drivers operating under § 395.1(e)(1) are completely exempt from mandatory 30-minute breaks.\n\n" +
                "• ELD Mandate Exemption: Qualified short-haul drivers are legally exempt from using Electronic Logging Devices (ELDs) and standard RODS logbook grids."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp
        )
    }
}
