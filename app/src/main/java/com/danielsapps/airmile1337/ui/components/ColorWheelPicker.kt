package com.danielsapps.airmile1337.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.danielsapps.airmile1337.ui.theme.AmberSafety500
import com.danielsapps.airmile1337.ui.theme.CustomThemePalette
import kotlin.math.*

/**
 * Interactive HSV Color Wheel Picker Dialog with direct hexadecimal input,
 * brightness slider, generic industrial presets, and live preview swatch.
 */
@Composable
fun ColorWheelPickerDialog(
    title: String,
    initialHex: String,
    defaultHex: String,
    appLanguage: String = "en",
    onColorSelected: (String) -> Unit,
    onDismissRequest: () -> Unit
) {
    val strings = remember(appLanguage) { com.danielsapps.airmile1337.util.AppLocalization.getStrings(appLanguage) }
    // Parse initial color into HSV components
    val initialColor = remember(initialHex) {
        CustomThemePalette.parseHexColor(initialHex, AmberSafety500)
    }
    val defaultColor = remember(defaultHex) {
        CustomThemePalette.parseHexColor(defaultHex, AmberSafety500)
    }

    var hue by remember {
        val hsv = FloatArray(3)
        val argb = AndroidColor.argb(255, (initialColor.red * 255).toInt(), (initialColor.green * 255).toInt(), (initialColor.blue * 255).toInt())
        AndroidColor.colorToHSV(argb, hsv)
        mutableFloatStateOf(hsv[0])
    }
    var saturation by remember {
        val hsv = FloatArray(3)
        val argb = AndroidColor.argb(255, (initialColor.red * 255).toInt(), (initialColor.green * 255).toInt(), (initialColor.blue * 255).toInt())
        AndroidColor.colorToHSV(argb, hsv)
        mutableFloatStateOf(hsv[1].coerceIn(0f, 1f))
    }
    var value by remember {
        val hsv = FloatArray(3)
        val argb = AndroidColor.argb(255, (initialColor.red * 255).toInt(), (initialColor.green * 255).toInt(), (initialColor.blue * 255).toInt())
        AndroidColor.colorToHSV(argb, hsv)
        mutableFloatStateOf(hsv[2].coerceIn(0f, 1f))
    }

    val currentColor = remember(hue, saturation, value) {
        val argb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, value))
        Color(argb)
    }

    var hexInputText by remember { mutableStateOf(CustomThemePalette.toHexString(currentColor).removePrefix("#")) }
    var isHexError by remember { mutableStateOf(false) }

    // Sync hex input when HSV changes from wheel/slider
    LaunchedEffect(currentColor) {
        val calculatedHex = CustomThemePalette.toHexString(currentColor).removePrefix("#")
        if (hexInputText.uppercase() != calculatedHex) {
            hexInputText = calculatedHex
            isHexError = false
        }
    }

    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(vertical = 16.dp)
                .testTag("color_wheel_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.colorWheelTouchPrompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Reset to default button
                    IconButton(
                        onClick = {
                            val hsv = FloatArray(3)
                            val argb = AndroidColor.argb(255, (defaultColor.red * 255).toInt(), (defaultColor.green * 255).toInt(), (defaultColor.blue * 255).toInt())
                            AndroidColor.colorToHSV(argb, hsv)
                            hue = hsv[0]
                            saturation = hsv[1].coerceIn(0f, 1f)
                            value = hsv[2].coerceIn(0f, 1f)
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_category_color_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = strings.colorWheelResetDefault,
                            tint = AmberSafety500
                        )
                    }
                }

                // Live Preview Swatch Comparison
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Original
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(strings.colorWheelOriginal, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(48.dp, 32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(initialColor)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(CustomThemePalette.toHexString(initialColor), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                    }

                    Text("➔", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    // Current New
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(strings.colorWheelNewColor, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = AmberSafety500)
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(48.dp, 32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(currentColor)
                                .border(2.dp, AmberSafety500, RoundedCornerShape(6.dp))
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(CustomThemePalette.toHexString(currentColor), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp))
                    }
                }

                // Interactive HSV Color Wheel Canvas
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("color_wheel_canvas")
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val centerX = size.width / 2f
                                    val centerY = size.height / 2f
                                    val radius = size.width / 2f
                                    val dx = offset.x - centerX
                                    val dy = offset.y - centerY
                                    val dist = sqrt(dx * dx + dy * dy)
                                    val sat = (dist / radius).coerceIn(0f, 1f)

                                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                    if (angle < 0) angle += 360f

                                    hue = angle
                                    saturation = sat
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    val centerX = size.width / 2f
                                    val centerY = size.height / 2f
                                    val radius = size.width / 2f
                                    val dx = change.position.x - centerX
                                    val dy = change.position.y - centerY
                                    val dist = sqrt(dx * dx + dy * dy)
                                    val sat = (dist / radius).coerceIn(0f, 1f)

                                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                    if (angle < 0) angle += 360f

                                    hue = angle
                                    saturation = sat
                                }
                            }
                    ) {
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        val radius = size.width / 2f

                        // Draw spectrum colors in sweep gradient
                        val sweepColors = listOf(
                            Color.Red,
                            Color.Yellow,
                            Color.Green,
                            Color.Cyan,
                            Color.Blue,
                            Color.Magenta,
                            Color.Red
                        )
                        drawCircle(
                            brush = Brush.sweepGradient(sweepColors, Offset(centerX, centerY)),
                            radius = radius
                        )

                        // Radial white gradient from center outwards (saturation)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White, Color.Transparent),
                                center = Offset(centerX, centerY),
                                radius = radius
                            ),
                            radius = radius
                        )

                        // If brightness is lowered, darken wheel preview
                        if (value < 1f) {
                            drawCircle(
                                color = Color.Black.copy(alpha = 1f - value),
                                radius = radius
                            )
                        }

                        // Outer border ring
                        drawCircle(
                            color = Color.Gray.copy(alpha = 0.5f),
                            radius = radius,
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Draw selector thumb
                        val angleRad = Math.toRadians(hue.toDouble())
                        val thumbDist = saturation * radius
                        val thumbX = centerX + (thumbDist * cos(angleRad)).toFloat()
                        val thumbY = centerY + (thumbDist * sin(angleRad)).toFloat()

                        drawCircle(
                            color = Color.White,
                            radius = 10.dp.toPx(),
                            center = Offset(thumbX, thumbY)
                        )
                        drawCircle(
                            color = currentColor,
                            radius = 7.dp.toPx(),
                            center = Offset(thumbX, thumbY)
                        )
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.6f),
                            radius = 10.dp.toPx(),
                            center = Offset(thumbX, thumbY),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }

                // Brightness / Value Slider
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.colorWheelBrightness,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${(value * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AmberSafety500
                        )
                    }
                    Slider(
                        value = value,
                        onValueChange = { value = it },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = AmberSafety500,
                            activeTrackColor = AmberSafety500
                        ),
                        modifier = Modifier.testTag("color_brightness_slider")
                    )
                }

                // Direct Hexadecimal Code Input
                OutlinedTextField(
                    value = hexInputText,
                    onValueChange = { input ->
                        val clean = input.filter { it.isLetterOrDigit() }.take(8).uppercase()
                        hexInputText = clean
                        if (clean.length == 6 || clean.length == 8) {
                            try {
                                val parsed = CustomThemePalette.parseHexColor(clean, Color.Unspecified)
                                if (parsed != Color.Unspecified) {
                                    val hsv = FloatArray(3)
                                    val argb = AndroidColor.argb(255, (parsed.red * 255).toInt(), (parsed.green * 255).toInt(), (parsed.blue * 255).toInt())
                                    AndroidColor.colorToHSV(argb, hsv)
                                    hue = hsv[0]
                                    saturation = hsv[1].coerceIn(0f, 1f)
                                    value = hsv[2].coerceIn(0f, 1f)
                                    isHexError = false
                                } else {
                                    isHexError = true
                                }
                            } catch (_: Exception) {
                                isHexError = true
                            }
                        } else {
                            isHexError = clean.isNotEmpty() && clean.length < 6
                        }
                    },
                    label = { Text(strings.colorWheelHexLabel) },
                    leadingIcon = { Text("#", fontWeight = FontWeight.Bold, color = AmberSafety500) },
                    trailingIcon = {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(currentColor)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        )
                    },
                    isError = isHexError,
                    supportingText = {
                        if (isHexError) {
                            Text(strings.hexColorError, color = MaterialTheme.colorScheme.error)
                        } else {
                            Text(strings.rgbFormatHint, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("hex_code_input")
                )


                // Action Buttons (Cancel / Apply)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onDismissRequest,
                        modifier = Modifier.weight(1f).testTag("cancel_color_picker_button")
                    ) {
                        Text(strings.cancel)
                    }

                    Button(
                        onClick = {
                            val finalHex = CustomThemePalette.toHexString(currentColor)
                            onColorSelected(finalHex)
                            onDismissRequest()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberSafety500),
                        modifier = Modifier.weight(1f).testTag("apply_color_picker_button")
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.colorWheelApply, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }
    }
}
