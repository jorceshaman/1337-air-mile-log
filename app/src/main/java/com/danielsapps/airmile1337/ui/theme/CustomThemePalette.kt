package com.danielsapps.airmile1337.ui.theme

import androidx.compose.ui.graphics.Color
import org.json.JSONObject

/**
 * Data model for customized UI element colors.
 * Stores hexadecimal strings in "#RRGGBB" format.
 */
data class CustomThemePalette(
    val primaryAccent: String = "#FFB300",
    val screenBackground: String = "#F8F9FA",
    val cardSurface: String = "#FFFFFF",
    val primaryText: String = "#1A1A1A",
    val mutedText: String = "#71717A",
    val cardBorder: String = "#E4E4E7",
    val statusGood: String = "#10B981",
    val statusTransit: String = "#3B82F6",
    val statusWarning: String = "#F59E0B",
    val statusViolation: String = "#EF4444"
) {
    fun toJson(): String {
        val obj = JSONObject()
        obj.put("primaryAccent", primaryAccent)
        obj.put("screenBackground", screenBackground)
        obj.put("cardSurface", cardSurface)
        obj.put("primaryText", primaryText)
        obj.put("mutedText", mutedText)
        obj.put("cardBorder", cardBorder)
        obj.put("statusGood", statusGood)
        obj.put("statusTransit", statusTransit)
        obj.put("statusWarning", statusWarning)
        obj.put("statusViolation", statusViolation)
        return obj.toString()
    }

    companion object {
        fun defaultDay(): CustomThemePalette {
            return CustomThemePalette(
                primaryAccent = "#D97706",    // AmberSafety600
                screenBackground = "#F8FAFC", // Light crisp background
                cardSurface = "#FFFFFF",      // Pure white card
                primaryText = "#0F172A",      // Dark slate text
                mutedText = "#64748B",        // Slate muted text
                cardBorder = "#E2E8F0",       // Subtle border
                statusGood = "#059669",       // Emerald Dark
                statusTransit = "#2563EB",    // Blue Transit Dark
                statusWarning = "#EA580C",    // Warning Orange Dark
                statusViolation = "#DC2626"   // Violation Red Dark
            )
        }

        fun defaultNight(): CustomThemePalette {
            return CustomThemePalette(
                primaryAccent = "#F59E0B",    // AmberSafety500
                screenBackground = "#000000", // OLED True Black
                cardSurface = "#121212",      // OLED Elevated Card
                primaryText = "#FFFFFF",      // Pure white text
                mutedText = "#A1A1AA",        // Muted gray text
                cardBorder = "#262626",       // Dark border
                statusGood = "#10B981",       // Emerald On Duty
                statusTransit = "#3B82F6",    // Blue Transit
                statusWarning = "#F97316",    // Warning Orange
                statusViolation = "#EF4444"   // Violation Red
            )
        }

        fun fromJson(jsonStr: String?, isDay: Boolean = true): CustomThemePalette {
            val fallback = if (isDay) defaultDay() else defaultNight()
            if (jsonStr.isNullOrBlank()) return fallback
            return try {
                val obj = JSONObject(jsonStr)
                CustomThemePalette(
                    primaryAccent = obj.optString("primaryAccent", fallback.primaryAccent),
                    screenBackground = obj.optString("screenBackground", fallback.screenBackground),
                    cardSurface = obj.optString("cardSurface", fallback.cardSurface),
                    primaryText = obj.optString("primaryText", fallback.primaryText),
                    mutedText = obj.optString("mutedText", fallback.mutedText),
                    cardBorder = obj.optString("cardBorder", fallback.cardBorder),
                    statusGood = obj.optString("statusGood", fallback.statusGood),
                    statusTransit = obj.optString("statusTransit", fallback.statusTransit),
                    statusWarning = obj.optString("statusWarning", fallback.statusWarning),
                    statusViolation = obj.optString("statusViolation", fallback.statusViolation)
                )
            } catch (_: Exception) {
                fallback
            }
        }

        /**
         * Parses a hexadecimal color string into a Compose Color object.
         * Supports #RGB, #RRGGBB, #AARRGGBB, and non-hash variants.
         */
        fun parseHexColor(hexString: String, fallback: Color): Color {
            val clean = hexString.trim().removePrefix("#")
            return try {
                when (clean.length) {
                    3 -> {
                        val r = clean[0]
                        val g = clean[1]
                        val b = clean[2]
                        val expanded = "$r$r$g$g$b$b"
                        val colorInt = expanded.toLong(16)
                        Color(0xFF000000 or colorInt)
                    }
                    6 -> {
                        val colorInt = clean.toLong(16)
                        Color(0xFF000000 or colorInt)
                    }
                    8 -> {
                        val colorInt = clean.toLong(16)
                        Color(colorInt)
                    }
                    else -> fallback
                }
            } catch (_: Exception) {
                fallback
            }
        }

        /**
         * Formats a Compose Color into standard uppercase #RRGGBB string.
         */
        fun toHexString(color: Color): String {
            val red = (color.red * 255).toInt().coerceIn(0, 255)
            val green = (color.green * 255).toInt().coerceIn(0, 255)
            val blue = (color.blue * 255).toInt().coerceIn(0, 255)
            return String.format(java.util.Locale.US, "#%02X%02X%02X", red, green, blue)
        }

        /**
         * Generic, non-infringing industrial and safety color presets.
         */
        val GENERIC_PRESETS = listOf(
            GenericPresetSwatch("Safety Amber", Color(0xFFF59E0B), "#F59E0B"),
            GenericPresetSwatch("Industrial Gold", Color(0xFFEAB308), "#EAB308"),
            GenericPresetSwatch("Highway Cobalt", Color(0xFF3B82F6), "#3B82F6"),
            GenericPresetSwatch("Signal Red", Color(0xFFEF4444), "#EF4444"),
            GenericPresetSwatch("Safety Orange", Color(0xFFF97316), "#F97316"),
            GenericPresetSwatch("Inspection Emerald", Color(0xFF10B981), "#10B981"),
            GenericPresetSwatch("Fleet Slate", Color(0xFF64748B), "#64748B"),
            GenericPresetSwatch("Charcoal Dark", Color(0xFF1E293B), "#1E293B"),
            GenericPresetSwatch("OLED Black", Color(0xFF000000), "#000000"),
            GenericPresetSwatch("Arctic White", Color(0xFFFFFFFF), "#FFFFFF")
        )

        val DAY_THEME_PRESETS = listOf(
            WholeThemePreset(
                id = "light_default",
                name = "Light (default)",
                description = "Original factory crisp light theme with amber safety accents",
                palette = defaultDay()
            ),
            WholeThemePreset(
                id = "high_contrast_day",
                name = "High Contrast Day",
                description = "Maximum outdoor visibility with pure white background and solid black text",
                palette = CustomThemePalette(
                    primaryAccent = "#B45309",
                    screenBackground = "#FFFFFF",
                    cardSurface = "#F8FAFC",
                    primaryText = "#000000",
                    mutedText = "#334155",
                    cardBorder = "#0F172A",
                    statusGood = "#047857",
                    statusTransit = "#1D4ED8",
                    statusWarning = "#C2410C",
                    statusViolation = "#B91C1C"
                )
            ),
            WholeThemePreset(
                id = "highway_cobalt_day",
                name = "Highway Cobalt Day",
                description = "Clean daylight theme with vibrant royal cobalt blue accents",
                palette = CustomThemePalette(
                    primaryAccent = "#2563EB",
                    screenBackground = "#F8FAFC",
                    cardSurface = "#FFFFFF",
                    primaryText = "#0F172A",
                    mutedText = "#64748B",
                    cardBorder = "#CBD5E1",
                    statusGood = "#059669",
                    statusTransit = "#2563EB",
                    statusWarning = "#EA580C",
                    statusViolation = "#DC2626"
                )
            ),
            WholeThemePreset(
                id = "inspection_emerald_day",
                name = "Inspection Emerald Day",
                description = "Crisp daytime theme with prominent inspection green accents",
                palette = CustomThemePalette(
                    primaryAccent = "#059669",
                    screenBackground = "#F4FBF7",
                    cardSurface = "#FFFFFF",
                    primaryText = "#064E3B",
                    mutedText = "#64748B",
                    cardBorder = "#CBD5E1",
                    statusGood = "#059669",
                    statusTransit = "#2563EB",
                    statusWarning = "#EA580C",
                    statusViolation = "#DC2626"
                )
            ),
            WholeThemePreset(
                id = "fleet_slate_day",
                name = "Fleet Slate Day",
                description = "Neutral daylight theme with industrial steel slate tones",
                palette = CustomThemePalette(
                    primaryAccent = "#475569",
                    screenBackground = "#F1F5F9",
                    cardSurface = "#FFFFFF",
                    primaryText = "#1E293B",
                    mutedText = "#64748B",
                    cardBorder = "#CBD5E1",
                    statusGood = "#059669",
                    statusTransit = "#2563EB",
                    statusWarning = "#EA580C",
                    statusViolation = "#DC2626"
                )
            ),
            WholeThemePreset(
                id = "rs_god_saradomin_day",
                name = "Saradomin (Divine Blue & Gold) Day",
                description = "Divine royal blue with radiant holy gold accents and celestial light styling",
                palette = CustomThemePalette(
                    primaryAccent = "#2563EB",
                    screenBackground = "#F0F6FF",
                    cardSurface = "#FFFFFF",
                    primaryText = "#1E3A8A",
                    mutedText = "#64748B",
                    cardBorder = "#F59E0B",
                    statusGood = "#059669",
                    statusTransit = "#2563EB",
                    statusWarning = "#D97706",
                    statusViolation = "#DC2626"
                )
            ),
            WholeThemePreset(
                id = "rs_god_zamorak_day",
                name = "Zamorak (Chaos Crimson & Ash) Day",
                description = "Chaotic crimson red with volcanic ash tones and fiery daytime contrast",
                palette = CustomThemePalette(
                    primaryAccent = "#DC2626",
                    screenBackground = "#FEF2F2",
                    cardSurface = "#FFFFFF",
                    primaryText = "#7F1D1D",
                    mutedText = "#52525B",
                    cardBorder = "#991B1B",
                    statusGood = "#059669",
                    statusTransit = "#DC2626",
                    statusWarning = "#EA580C",
                    statusViolation = "#991B1B"
                )
            ),
            WholeThemePreset(
                id = "rs_god_guthix_day",
                name = "Guthix (Balance Emerald & Bronze) Day",
                description = "Equilibrium natural emerald green paired with terrestrial bronze accents",
                palette = CustomThemePalette(
                    primaryAccent = "#059669",
                    screenBackground = "#ECFDF5",
                    cardSurface = "#FFFFFF",
                    primaryText = "#064E3B",
                    mutedText = "#64748B",
                    cardBorder = "#78350F",
                    statusGood = "#059669",
                    statusTransit = "#0284C7",
                    statusWarning = "#D97706",
                    statusViolation = "#DC2626"
                )
            ),
            WholeThemePreset(
                id = "rs_god_zaros_day",
                name = "Zaros (Ancient Shadow Purple) Day",
                description = "Imperial shadow purple of the Ancient pantheon on crisp daylight parchment",
                palette = CustomThemePalette(
                    primaryAccent = "#7C3AED",
                    screenBackground = "#FAF5FF",
                    cardSurface = "#FFFFFF",
                    primaryText = "#4C1D95",
                    mutedText = "#6B7280",
                    cardBorder = "#6D28D9",
                    statusGood = "#059669",
                    statusTransit = "#7C3AED",
                    statusWarning = "#EA580C",
                    statusViolation = "#DC2626"
                )
            ),
            WholeThemePreset(
                id = "rs_god_bandos_day",
                name = "Bandos (War Ogre Olive & Iron) Day",
                description = "Brutal war ogre olive-khaki accented with forged iron trim",
                palette = CustomThemePalette(
                    primaryAccent = "#65A30D",
                    screenBackground = "#F7FEE7",
                    cardSurface = "#FFFFFF",
                    primaryText = "#365314",
                    mutedText = "#4B5563",
                    cardBorder = "#374151",
                    statusGood = "#65A30D",
                    statusTransit = "#4D7C0F",
                    statusWarning = "#D97706",
                    statusViolation = "#DC2626"
                )
            ),
            WholeThemePreset(
                id = "rs_god_armadyl_day",
                name = "Armadyl (Law Aviansie Sky Cyan) Day",
                description = "Celestial law and justice aviansie sky cyan with pristine white plumage highlights",
                palette = CustomThemePalette(
                    primaryAccent = "#0284C7",
                    screenBackground = "#F0F9FF",
                    cardSurface = "#FFFFFF",
                    primaryText = "#0C4A6E",
                    mutedText = "#64748B",
                    cardBorder = "#38BDF8",
                    statusGood = "#059669",
                    statusTransit = "#0284C7",
                    statusWarning = "#EA580C",
                    statusViolation = "#DC2626"
                )
            )
        )

        val NIGHT_THEME_PRESETS = listOf(
            WholeThemePreset(
                id = "dark_oled_default",
                name = "Dark OLED (default)",
                description = "Original factory OLED true black theme with amber safety accents",
                palette = defaultNight()
            ),
            WholeThemePreset(
                id = "high_contrast_night",
                name = "High Contrast Night",
                description = "Zero glare pitch black with razor-sharp white borders and luminous accents",
                palette = CustomThemePalette(
                    primaryAccent = "#FDE047",
                    screenBackground = "#000000",
                    cardSurface = "#080808",
                    primaryText = "#FFFFFF",
                    mutedText = "#D1D5DB",
                    cardBorder = "#FFFFFF",
                    statusGood = "#34D399",
                    statusTransit = "#60A5FA",
                    statusWarning = "#FB923C",
                    statusViolation = "#F87171"
                )
            ),
            WholeThemePreset(
                id = "highway_cobalt_night",
                name = "Highway Cobalt Night",
                description = "Deep slate night theme with vivid highway cobalt accents",
                palette = CustomThemePalette(
                    primaryAccent = "#3B82F6",
                    screenBackground = "#0F172A",
                    cardSurface = "#1E293B",
                    primaryText = "#F8FAFC",
                    mutedText = "#94A3B8",
                    cardBorder = "#334155",
                    statusGood = "#10B981",
                    statusTransit = "#3B82F6",
                    statusWarning = "#F97316",
                    statusViolation = "#EF4444"
                )
            ),
            WholeThemePreset(
                id = "inspection_emerald_night",
                name = "Inspection Emerald Night",
                description = "Dark neutral theme with glowing emerald compliance indicators",
                palette = CustomThemePalette(
                    primaryAccent = "#10B981",
                    screenBackground = "#18181B",
                    cardSurface = "#27272A",
                    primaryText = "#FAFAFA",
                    mutedText = "#A1A1AA",
                    cardBorder = "#3F3F46",
                    statusGood = "#10B981",
                    statusTransit = "#3B82F6",
                    statusWarning = "#F97316",
                    statusViolation = "#EF4444"
                )
            ),
            WholeThemePreset(
                id = "signal_orange_night",
                name = "Signal Orange Night",
                description = "Heavy-duty night theme with high-visibility caution orange accents",
                palette = CustomThemePalette(
                    primaryAccent = "#F97316",
                    screenBackground = "#0B0F19",
                    cardSurface = "#151C2C",
                    primaryText = "#F9FAFB",
                    mutedText = "#9CA3AF",
                    cardBorder = "#283548",
                    statusGood = "#10B981",
                    statusTransit = "#3B82F6",
                    statusWarning = "#F97316",
                    statusViolation = "#EF4444"
                )
            ),
            WholeThemePreset(
                id = "fleet_charcoal_night",
                name = "Fleet Charcoal Night",
                description = "Balanced charcoal dark theme with steel slate accents",
                palette = CustomThemePalette(
                    primaryAccent = "#94A3B8",
                    screenBackground = "#111827",
                    cardSurface = "#1F2937",
                    primaryText = "#F3F4F6",
                    mutedText = "#9CA3AF",
                    cardBorder = "#374151",
                    statusGood = "#10B981",
                    statusTransit = "#3B82F6",
                    statusWarning = "#F97316",
                    statusViolation = "#EF4444"
                )
            ),
            WholeThemePreset(
                id = "rs_god_saradomin_night",
                name = "Saradomin (Divine Blue & Gold) Night",
                description = "Divine royal blue with radiant holy gold borders on obsidian dark card surfaces",
                palette = CustomThemePalette(
                    primaryAccent = "#3B82F6",
                    screenBackground = "#050B14",
                    cardSurface = "#0C192C",
                    primaryText = "#F0F6FF",
                    mutedText = "#94A3B8",
                    cardBorder = "#F59E0B",
                    statusGood = "#10B981",
                    statusTransit = "#3B82F6",
                    statusWarning = "#F59E0B",
                    statusViolation = "#EF4444"
                )
            ),
            WholeThemePreset(
                id = "rs_god_zamorak_night",
                name = "Zamorak (Chaos Crimson & Ash) Night",
                description = "Chaotic crimson glow with volcanic ash charcoal and deep shadow background",
                palette = CustomThemePalette(
                    primaryAccent = "#EF4444",
                    screenBackground = "#0A0202",
                    cardSurface = "#1C0A0A",
                    primaryText = "#FEE2E2",
                    mutedText = "#9CA3AF",
                    cardBorder = "#DC2626",
                    statusGood = "#10B981",
                    statusTransit = "#EF4444",
                    statusWarning = "#F97316",
                    statusViolation = "#DC2626"
                )
            ),
            WholeThemePreset(
                id = "rs_god_guthix_night",
                name = "Guthix (Balance Emerald & Bronze) Night",
                description = "Luminous emerald balance and dark bronze trim on deep nocturnal nature darks",
                palette = CustomThemePalette(
                    primaryAccent = "#10B981",
                    screenBackground = "#020D08",
                    cardSurface = "#0B1F16",
                    primaryText = "#ECFDF5",
                    mutedText = "#9CA3AF",
                    cardBorder = "#B45309",
                    statusGood = "#10B981",
                    statusTransit = "#06B6D4",
                    statusWarning = "#F59E0B",
                    statusViolation = "#EF4444"
                )
            ),
            WholeThemePreset(
                id = "rs_god_zaros_night",
                name = "Zaros (Ancient Shadow Purple) Night",
                description = "Ancient shadow empire royal purple glowing against an absolute obsidian void",
                palette = CustomThemePalette(
                    primaryAccent = "#8B5CF6",
                    screenBackground = "#07020D",
                    cardSurface = "#150A24",
                    primaryText = "#F3E8FF",
                    mutedText = "#A855F7",
                    cardBorder = "#6D28D9",
                    statusGood = "#10B981",
                    statusTransit = "#8B5CF6",
                    statusWarning = "#F97316",
                    statusViolation = "#EF4444"
                )
            ),
            WholeThemePreset(
                id = "rs_god_bandos_night",
                name = "Bandos (War Ogre Olive & Iron) Night",
                description = "Forged iron night with high-visibility battle khaki-olive indicators",
                palette = CustomThemePalette(
                    primaryAccent = "#84CC16",
                    screenBackground = "#080C03",
                    cardSurface = "#141C0A",
                    primaryText = "#ECFCCB",
                    mutedText = "#9CA3AF",
                    cardBorder = "#4B5563",
                    statusGood = "#84CC16",
                    statusTransit = "#65A30D",
                    statusWarning = "#F97316",
                    statusViolation = "#EF4444"
                )
            ),
            WholeThemePreset(
                id = "rs_god_armadyl_night",
                name = "Armadyl (Law Aviansie Sky Cyan) Night",
                description = "Law and sky cyan aviansie luminescence over deep twilight aeronautical darks",
                palette = CustomThemePalette(
                    primaryAccent = "#38BDF8",
                    screenBackground = "#030A14",
                    cardSurface = "#08182B",
                    primaryText = "#E0F2FE",
                    mutedText = "#94A3B8",
                    cardBorder = "#0284C7",
                    statusGood = "#10B981",
                    statusTransit = "#38BDF8",
                    statusWarning = "#F59E0B",
                    statusViolation = "#EF4444"
                )
            )
        )
    }
}

data class GenericPresetSwatch(
    val name: String,
    val color: Color,
    val hexString: String
)

data class WholeThemePreset(
    val id: String,
    val name: String,
    val description: String,
    val palette: CustomThemePalette
) {
    fun localizedName(strings: com.danielsapps.airmile1337.util.AppStrings): String = when (id) {
        "light_default" -> strings.presetLightDefault
        "high_contrast_day" -> strings.presetHighContrastDay
        "highway_cobalt_day" -> strings.presetHighwayCobaltDay
        "inspection_emerald_day" -> strings.presetInspectionEmeraldDay
        "fleet_slate_day" -> strings.presetFleetSlateDay
        "rs_god_saradomin_day" -> strings.presetSaradominDay
        "rs_god_zamorak_day" -> strings.presetZamorakDay
        "rs_god_guthix_day" -> strings.presetGuthixDay
        "rs_god_zaros_day" -> strings.presetZarosDay
        "rs_god_bandos_day" -> strings.presetBandosDay
        "rs_god_armadyl_day" -> strings.presetArmadylDay
        "dark_oled_default" -> strings.presetDarkOledDefault
        "high_contrast_night" -> strings.presetHighContrastNight
        "highway_cobalt_night" -> strings.presetHighwayCobaltNight
        "inspection_emerald_night" -> strings.presetInspectionEmeraldNight
        "signal_orange_night" -> strings.presetSignalOrangeNight
        "fleet_charcoal_night" -> strings.presetFleetCharcoalNight
        "rs_god_saradomin_night" -> strings.presetSaradominNight
        "rs_god_zamorak_night" -> strings.presetZamorakNight
        "rs_god_guthix_night" -> strings.presetGuthixNight
        "rs_god_zaros_night" -> strings.presetZarosNight
        "rs_god_bandos_night" -> strings.presetBandosNight
        "rs_god_armadyl_night" -> strings.presetArmadylNight
        else -> name
    }

    fun localizedDescription(strings: com.danielsapps.airmile1337.util.AppStrings): String = when (id) {
        "light_default" -> strings.presetLightDefaultDesc
        "high_contrast_day" -> strings.presetHighContrastDayDesc
        "highway_cobalt_day" -> strings.presetHighwayCobaltDayDesc
        "inspection_emerald_day" -> strings.presetInspectionEmeraldDayDesc
        "fleet_slate_day" -> strings.presetFleetSlateDayDesc
        "rs_god_saradomin_day" -> strings.presetSaradominDayDesc
        "rs_god_zamorak_day" -> strings.presetZamorakDayDesc
        "rs_god_guthix_day" -> strings.presetGuthixDayDesc
        "rs_god_zaros_day" -> strings.presetZarosDayDesc
        "rs_god_bandos_day" -> strings.presetBandosDayDesc
        "rs_god_armadyl_day" -> strings.presetArmadylDayDesc
        "dark_oled_default" -> strings.presetDarkOledDefaultDesc
        "high_contrast_night" -> strings.presetHighContrastNightDesc
        "highway_cobalt_night" -> strings.presetHighwayCobaltNightDesc
        "inspection_emerald_night" -> strings.presetInspectionEmeraldNightDesc
        "signal_orange_night" -> strings.presetSignalOrangeNightDesc
        "fleet_charcoal_night" -> strings.presetFleetCharcoalNightDesc
        "rs_god_saradomin_night" -> strings.presetSaradominNightDesc
        "rs_god_zamorak_night" -> strings.presetZamorakNightDesc
        "rs_god_guthix_night" -> strings.presetGuthixNightDesc
        "rs_god_zaros_night" -> strings.presetZarosNightDesc
        "rs_god_bandos_night" -> strings.presetBandosNightDesc
        "rs_god_armadyl_night" -> strings.presetArmadylNightDesc
        else -> description
    }
}
