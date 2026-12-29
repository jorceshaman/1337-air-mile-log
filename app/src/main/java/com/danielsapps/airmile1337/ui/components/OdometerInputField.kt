package com.danielsapps.airmile1337.ui.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun OdometerInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholderText: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            if (newValue.all { char -> char.isDigit() }) {
                onValueChange(newValue)
            }
        },
        label = { Text(label) },
        placeholder = if (placeholderText.isNotBlank()) { { Text(placeholderText) } } else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier.testTag("input_odometer_field")
    )
}
