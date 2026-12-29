package com.danielsapps.airmile1337.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrailerSelectorRow(
    trailerNumber: String,
    onTrailerChange: (String) -> Unit,
    savedTrailers: List<String>,
    label: String,
    modifier: Modifier = Modifier,
    placeholderText: String = ""
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = trailerNumber,
            onValueChange = onTrailerChange,
            label = { Text(label) },
            placeholder = if (placeholderText.isNotBlank()) { { Text(placeholderText) } } else null,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_trailer_number")
        )
        if (savedTrailers.isNotEmpty()) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                savedTrailers.take(4).forEach { saved ->
                    AssistChip(
                        onClick = { onTrailerChange(saved) },
                        label = { Text(saved, style = MaterialTheme.typography.labelSmall) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    )
                }
            }
        }
    }
}
