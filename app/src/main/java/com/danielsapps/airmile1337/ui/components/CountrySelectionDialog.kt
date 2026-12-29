package com.danielsapps.airmile1337.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity

@Composable
fun CountrySelectionDialog(
    initialCountry: String = DriverSettingsEntity.COUNTRY_USA,
    appLanguage: String = "en",
    onConfirm: (selectedCountry: String) -> Unit,
    onDismiss: (() -> Unit)? = null
) {
    val strings = remember(appLanguage) { com.danielsapps.airmile1337.util.AppLocalization.getStrings(appLanguage) }
    var selectedCountry by remember { mutableStateOf(initialCountry) }

    AlertDialog(
        onDismissRequest = {
            onDismiss?.invoke() ?: onConfirm(selectedCountry)
        },
        icon = {
            Icon(
                imageVector = Icons.Default.Public,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = strings.countrySelectionTitle,
                style = MaterialTheme.styleFontTitle(),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("country_selection_title")
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.countrySelectionSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // USA Card
                CountryOptionCard(
                    flag = "🇺🇸",
                    title = strings.countryOptionUsaTitle,
                    subtitle = strings.countryOptionUsaSubtitle,
                    bullets = listOf(
                        strings.countryOptionUsaBullet1,
                        strings.countryOptionUsaBullet2,
                        strings.countryOptionUsaBullet3,
                        strings.countryOptionUsaBullet4,
                        strings.countryOptionUsaBullet5
                    ),
                    isSelected = selectedCountry == DriverSettingsEntity.COUNTRY_USA,
                    testTag = "country_option_usa",
                    onClick = { selectedCountry = DriverSettingsEntity.COUNTRY_USA }
                )

                // Canada Card
                CountryOptionCard(
                    flag = "🇨🇦",
                    title = strings.countryOptionCanadaTitle,
                    subtitle = strings.countryOptionCanadaSubtitle,
                    bullets = listOf(
                        strings.countryOptionCanadaBullet1,
                        strings.countryOptionCanadaBullet2,
                        strings.countryOptionCanadaBullet3,
                        strings.countryOptionCanadaBullet4,
                        strings.countryOptionCanadaBullet5
                    ),
                    isSelected = selectedCountry == DriverSettingsEntity.COUNTRY_CANADA,
                    testTag = "country_option_canada",
                    onClick = { selectedCountry = DriverSettingsEntity.COUNTRY_CANADA }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedCountry) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("country_confirm_button"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = if (selectedCountry == DriverSettingsEntity.COUNTRY_CANADA) strings.countryContinueCanada else strings.countryContinueUsa,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    )
}

@Composable
private fun CountryOptionCard(
    flag: String,
    title: String,
    subtitle: String,
    bullets: List<String>,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = flag, fontSize = 24.sp, modifier = Modifier.padding(end = 10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                RadioButton(
                    selected = isSelected,
                    onClick = onClick
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            bullets.forEach { bullet ->
                Row(
                    modifier = Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "• ",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = bullet,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MaterialTheme.styleFontTitle() = this.typography.titleLarge
