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
    strings: com.danielsapps.airmile1337.util.AppStrings = com.danielsapps.airmile1337.util.AppLocalization.getStrings(currentSettings.appLanguage),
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
            text = if (currentSettings.isCanada()) strings.regInfoBoxTitleCanada else strings.regInfoBoxTitleUs,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = AmberSafety500
        )
        Spacer(modifier = Modifier.padding(top = 8.dp))
        Text(
            text = if (currentSettings.isCanada()) strings.regInfoBoxBodyCanada else strings.regInfoBoxBodyUs,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp
        )
    }
}
