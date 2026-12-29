package com.danielsapps.airmile1337.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.remember
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import com.danielsapps.airmile1337.util.SunTimesCalculator

/**
 * Creates a dynamic Material 3 ColorScheme based on a user-customized palette.
 */
fun createCustomColorScheme(palette: CustomThemePalette, isDark: Boolean): ColorScheme {
    val primaryColor = CustomThemePalette.parseHexColor(palette.primaryAccent, if (isDark) AmberSafety500 else AmberSafety600)
    val bgColor = CustomThemePalette.parseHexColor(palette.screenBackground, if (isDark) OledBlack else LightBackground)
    val cardColor = CustomThemePalette.parseHexColor(palette.cardSurface, if (isDark) OledCard else LightSurface)
    val primaryTextColor = CustomThemePalette.parseHexColor(palette.primaryText, if (isDark) OledTextLight else LightTextDark)
    val mutedTextColor = CustomThemePalette.parseHexColor(palette.mutedText, if (isDark) OledTextMuted else LightTextMuted)
    val borderColor = CustomThemePalette.parseHexColor(palette.cardBorder, if (isDark) OledBorder else LightBorder)
    val transitColor = CustomThemePalette.parseHexColor(palette.statusTransit, BlueTransit)
    val dutyColor = CustomThemePalette.parseHexColor(palette.statusGood, if (isDark) EmeraldOnDuty else EmeraldDark)
    val violationColor = CustomThemePalette.parseHexColor(palette.statusViolation, ViolationRed)

    return if (isDark) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = Color.Black,
            primaryContainer = primaryColor.copy(alpha = 0.8f),
            onPrimaryContainer = Color.White,
            secondary = transitColor,
            onSecondary = Color.White,
            secondaryContainer = transitColor.copy(alpha = 0.3f),
            onSecondaryContainer = Color.White,
            tertiary = dutyColor,
            onTertiary = Color.Black,
            background = bgColor,
            onBackground = primaryTextColor,
            surface = cardColor,
            onSurface = primaryTextColor,
            surfaceVariant = borderColor,
            onSurfaceVariant = mutedTextColor,
            error = violationColor,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = primaryColor.copy(alpha = 0.15f),
            onPrimaryContainer = primaryColor,
            secondary = transitColor,
            onSecondary = Color.White,
            secondaryContainer = transitColor.copy(alpha = 0.15f),
            onSecondaryContainer = transitColor,
            tertiary = dutyColor,
            onTertiary = Color.White,
            tertiaryContainer = dutyColor.copy(alpha = 0.15f),
            onTertiaryContainer = dutyColor,
            background = bgColor,
            onBackground = primaryTextColor,
            surface = cardColor,
            onSurface = primaryTextColor,
            surfaceVariant = borderColor,
            onSurfaceVariant = mutedTextColor,
            error = violationColor,
            onError = Color.White
        )
    }
}

@Composable
fun MyApplicationTheme(
    themeMode: String = DriverSettingsEntity.THEME_OLED_DARK,
    customDayColorsJson: String = "",
    customNightColorsJson: String = "",
    noaaLatitude: Double = 42.3314,
    noaaLongitude: Double = -83.0458,
    currentTimeMillis: Long = System.currentTimeMillis(),
    content: @Composable () -> Unit
) {
    val isDaylight = remember(noaaLatitude, noaaLongitude, currentTimeMillis / 60000L) {
        SunTimesCalculator.calculate(noaaLatitude, noaaLongitude, currentTimeMillis).isDaylight
    }

    val dayPalette = remember(customDayColorsJson) {
        CustomThemePalette.fromJson(customDayColorsJson, isDay = true)
    }
    val nightPalette = remember(customNightColorsJson) {
        CustomThemePalette.fromJson(customNightColorsJson, isDay = false)
    }

    val colorScheme = remember(themeMode, isDaylight, dayPalette, nightPalette) {
        when (themeMode) {
            DriverSettingsEntity.THEME_LIGHT -> createCustomColorScheme(dayPalette, isDark = false)
            DriverSettingsEntity.THEME_OLED_DARK -> createCustomColorScheme(nightPalette, isDark = true)
            DriverSettingsEntity.THEME_AUTO_SUN -> {
                if (isDaylight) createCustomColorScheme(dayPalette, isDark = false)
                else createCustomColorScheme(nightPalette, isDark = true)
            }
            DriverSettingsEntity.THEME_CUSTOM -> createCustomColorScheme(dayPalette, isDark = false)
            else -> createCustomColorScheme(nightPalette, isDark = true)
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
