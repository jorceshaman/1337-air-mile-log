package com.danielsapps.airmile1337.util

data class TerminalPreset(
    val name: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val timeZoneGroup: String = "Eastern Time Zone",
    val country: String = "USA"
) {
    fun localizedName(strings: AppStrings): String =
        if (name == "Detroit (default)") strings.presetDetroitDefault else name

    fun localizedCountry(strings: AppStrings): String =
        if (country.equals("Canada", ignoreCase = true)) strings.countryCanadaName else strings.countryUsaName

    fun localizedTimeZoneGroup(strings: AppStrings): String = when {
        timeZoneGroup.contains("Atlantic", ignoreCase = true) -> strings.timeZoneAtlantic
        timeZoneGroup.contains("Eastern", ignoreCase = true) -> strings.timeZoneEastern
        timeZoneGroup.contains("Central", ignoreCase = true) -> strings.timeZoneCentral
        timeZoneGroup.contains("Mountain", ignoreCase = true) -> strings.timeZoneMountain
        timeZoneGroup.contains("Pacific", ignoreCase = true) -> strings.timeZonePacific
        timeZoneGroup.contains("Alaska", ignoreCase = true) || timeZoneGroup.contains("Yukon", ignoreCase = true) -> strings.timeZoneAlaskaYukon
        else -> timeZoneGroup
    }
}

data class TimeZoneCategory(
    val timeZoneName: String,
    val timeZoneOffsetLabel: String,
    val presets: List<TerminalPreset>
) {
    fun localizedTimeZoneName(strings: AppStrings): String = when {
        timeZoneName.contains("Atlantic", ignoreCase = true) -> strings.timeZoneAtlantic
        timeZoneName.contains("Eastern", ignoreCase = true) -> strings.timeZoneEastern
        timeZoneName.contains("Central", ignoreCase = true) -> strings.timeZoneCentral
        timeZoneName.contains("Mountain", ignoreCase = true) -> strings.timeZoneMountain
        timeZoneName.contains("Pacific", ignoreCase = true) -> strings.timeZonePacific
        timeZoneName.contains("Alaska", ignoreCase = true) || timeZoneName.contains("Yukon", ignoreCase = true) -> strings.timeZoneAlaskaYukon
        else -> timeZoneName
    }
}

object TerminalPresets {

    private val SPLIT_REGEX = Regex("[,\\s.]+")

    // 6 North American Time Zones ordered from East to West
    // Exactly 2 presets per time zone: 1 for USA and 1 for Canada where applicable
    // Detroit is the selected preset for USA Eastern
    val TIME_ZONE_CATEGORIES: List<TimeZoneCategory> = listOf(
        TimeZoneCategory(
            timeZoneName = "Atlantic Time Zone",
            timeZoneOffsetLabel = "UTC-4",
            presets = listOf(
                TerminalPreset(
                    name = "Halifax, NS",
                    address = "Halifax Port Logistics Terminal, 1000 Marginal Rd, Halifax, NS",
                    lat = 44.6488,
                    lng = -63.5752,
                    timeZoneGroup = "Atlantic Time Zone",
                    country = "Canada"
                ),
                TerminalPreset(
                    name = "San Juan, PR",
                    address = "San Juan Intermodal Freight Terminal, 500 Calle Muelle, San Juan, PR",
                    lat = 18.4655,
                    lng = -66.1057,
                    timeZoneGroup = "Atlantic Time Zone",
                    country = "USA"
                )
            )
        ),
        TimeZoneCategory(
            timeZoneName = "Eastern Time Zone",
            timeZoneOffsetLabel = "UTC-5",
            presets = listOf(
                TerminalPreset(
                    name = "Detroit (default)",
                    address = "Detroit Logistics Terminal, 2801 W Fort St, Detroit, MI",
                    lat = 42.3314,
                    lng = -83.0458,
                    timeZoneGroup = "Eastern Time Zone",
                    country = "USA"
                ),
                TerminalPreset(
                    name = "Toronto, ON",
                    address = "Toronto Intermodal Yard, 1000 Intermodal Dr, Brampton, ON",
                    lat = 43.6532,
                    lng = -79.3832,
                    timeZoneGroup = "Eastern Time Zone",
                    country = "Canada"
                )
            )
        ),
        TimeZoneCategory(
            timeZoneName = "Central Time Zone",
            timeZoneOffsetLabel = "UTC-6",
            presets = listOf(
                TerminalPreset(
                    name = "Chicago, IL",
                    address = "Chicago Terminal, 4200 S Pulaski Rd, Chicago, IL",
                    lat = 41.8781,
                    lng = -87.6298,
                    timeZoneGroup = "Central Time Zone",
                    country = "USA"
                ),
                TerminalPreset(
                    name = "Winnipeg, MB",
                    address = "Winnipeg Transportation Hub, 1500 Brookside Blvd, Winnipeg, MB",
                    lat = 49.8951,
                    lng = -97.1384,
                    timeZoneGroup = "Central Time Zone",
                    country = "Canada"
                )
            )
        ),
        TimeZoneCategory(
            timeZoneName = "Mountain Time Zone",
            timeZoneOffsetLabel = "UTC-7",
            presets = listOf(
                TerminalPreset(
                    name = "Denver, CO",
                    address = "Denver Intermodal Yard, 5000 E 48th Ave, Denver, CO",
                    lat = 39.7392,
                    lng = -104.9903,
                    timeZoneGroup = "Mountain Time Zone",
                    country = "USA"
                ),
                TerminalPreset(
                    name = "Calgary, AB",
                    address = "Calgary Logistics Center, 5000 50 Ave SE, Calgary, AB",
                    lat = 51.0447,
                    lng = -114.0719,
                    timeZoneGroup = "Mountain Time Zone",
                    country = "Canada"
                )
            )
        ),
        TimeZoneCategory(
            timeZoneName = "Pacific Time Zone",
            timeZoneOffsetLabel = "UTC-8",
            presets = listOf(
                TerminalPreset(
                    name = "Seattle, WA",
                    address = "Seattle Port Logistics Terminal, 2900 11th Ave SW, Seattle, WA",
                    lat = 47.6062,
                    lng = -122.3321,
                    timeZoneGroup = "Pacific Time Zone",
                    country = "USA"
                ),
                TerminalPreset(
                    name = "Vancouver, BC",
                    address = "Vancouver Port Logistics Hub, 1000 Waterfront Rd, Vancouver, BC",
                    lat = 49.2827,
                    lng = -123.1207,
                    timeZoneGroup = "Pacific Time Zone",
                    country = "Canada"
                )
            )
        ),
        TimeZoneCategory(
            timeZoneName = "Alaska / Yukon Time Zone",
            timeZoneOffsetLabel = "UTC-9 / UTC-7",
            presets = listOf(
                TerminalPreset(
                    name = "Anchorage, AK",
                    address = "Port of Alaska Logistics Hub, 2000 Anchorage Port Rd, Anchorage, AK",
                    lat = 61.2181,
                    lng = -149.9003,
                    timeZoneGroup = "Alaska / Yukon Time Zone",
                    country = "USA"
                ),
                TerminalPreset(
                    name = "Whitehorse, YT",
                    address = "Yukon Freight Terminal, 100 Industrial Rd, Whitehorse, YT",
                    lat = 60.7212,
                    lng = -135.0568,
                    timeZoneGroup = "Alaska / Yukon Time Zone",
                    country = "Canada"
                )
            )
        )
    )

    // Complete list of all presets, preserving legacy compatibility
    val ALL: List<TerminalPreset> = TIME_ZONE_CATEGORIES.flatMap { it.presets } + listOf(
        TerminalPreset(
            name = "Toledo, OH",
            address = "Toledo Intermodal Terminal, 300 Central Ave, Toledo, OH",
            lat = 41.6528,
            lng = -83.5379,
            timeZoneGroup = "Eastern Time Zone",
            country = "USA"
        ),
        TerminalPreset(
            name = "Duluth, MN",
            address = "Duluth Port & Rail Terminal, 1200 Port Terminal Dr, Duluth, MN",
            lat = 46.7867,
            lng = -92.1005,
            timeZoneGroup = "Central Time Zone",
            country = "USA"
        ),
        TerminalPreset(
            name = "Dallas, TX",
            address = "DFW Logistics Hub, 2400 E Airport Fwy, Irving, TX",
            lat = 32.8373,
            lng = -96.9536,
            timeZoneGroup = "Central Time Zone",
            country = "USA"
        ),
        TerminalPreset(
            name = "Atlanta, GA",
            address = "Atlanta Freight Terminal, 1500 Southside Pkwy, Atlanta, GA",
            lat = 33.7490,
            lng = -84.3880,
            timeZoneGroup = "Eastern Time Zone",
            country = "USA"
        ),
        TerminalPreset(
            name = "Los Angeles, CA",
            address = "LA Basin Terminal, 2100 E 7th St, Los Angeles, CA",
            lat = 34.0353,
            lng = -118.2256,
            timeZoneGroup = "Pacific Time Zone",
            country = "USA"
        ),
        TerminalPreset(
            name = "Montreal, QC",
            address = "Montreal Freight Depot, 2000 Rue Saint-Patrick, Montreal, QC",
            lat = 45.5017,
            lng = -73.5673,
            timeZoneGroup = "Eastern Time Zone",
            country = "Canada"
        ),
        TerminalPreset(
            name = "Windsor, ON",
            address = "Windsor Cross-Border Depot, 3500 E.C. Row Ave, Windsor, ON",
            lat = 42.3149,
            lng = -83.0364,
            timeZoneGroup = "Eastern Time Zone",
            country = "Canada"
        )
    )

    private val INDEXED_PRESETS: List<Triple<TerminalPreset, String, String>> by lazy {
        ALL.map { preset ->
            Triple(
                preset,
                preset.name.substringBefore(" (").uppercase(),
                preset.address.uppercase()
            )
        }
    }

    /**
     * Finds a matching TerminalPreset if the address or city matches any known hub.
     */
    fun findMatchingPreset(address: String): TerminalPreset? {
        val raw = address.trim()
        if (raw.isEmpty()) return null
        val upper = raw.uppercase()
        return INDEXED_PRESETS.firstOrNull { (_, shortNameUpper, addrUpper) ->
            upper.contains(shortNameUpper) || addrUpper == upper
        }?.first
    }

    /**
     * 100% Offline detection of the IANA Time Zone ID (e.g., "America/Detroit", "America/Chicago")
     * from a terminal address string and/or latitude/longitude coordinates.
     */
    fun detectTimeZoneId(
        address: String,
        lat: Double = 0.0,
        lng: Double = 0.0
    ): String? {
        val raw = address.trim()
        if (raw.isNotEmpty()) {
            val upper = raw.uppercase()

            // 1. Check exact or partial match against known TerminalPresets
            val matchedPreset = findMatchingPreset(raw)
            if (matchedPreset != null) {
                return groupToZoneId(matchedPreset.timeZoneGroup, matchedPreset.country == "Canada")
            }

            // 2. Check specific multi-zone or non-DST city/region keywords first
            when {
                upper.contains("EL PASO") || upper.contains("JUAREZ") -> return "America/Denver"
                upper.contains("PHOENIX") || upper.contains("TUCSON") || upper.contains("FLAGSTAFF") ||
                    upper.contains("MESA, AZ") || upper.contains("ARIZONA") -> return "America/Phoenix"
                upper.contains("PENSACOLA") || upper.contains("PANAMA CITY, FL") -> return "America/Chicago"
                upper.contains("GARY, IN") || upper.contains("EVANSVILLE, IN") || upper.contains("HAMMOND, IN") -> return "America/Chicago"
                upper.contains("DETROIT") || upper.contains("GRAND RAPIDS") || upper.contains("LANSING") ||
                    upper.contains("FLINT") || upper.contains("ANN ARBOR") || upper.contains("MICHIGAN") -> return "America/Detroit"
                upper.contains("HONOLULU") || upper.contains("HAWAII") -> return "Pacific/Honolulu"
                upper.contains("ANCHORAGE") || upper.contains("FAIRBANKS") || upper.contains("JUNEAU") ||
                    upper.contains("ALASKA") -> return "America/Anchorage"
                upper.contains("SAN JUAN") || upper.contains("PUERTO RICO") -> return "America/Puerto_Rico"
                upper.contains("ST. JOHN'S") || upper.contains("NEWFOUNDLAND") -> return "America/St_Johns"
                upper.contains("HALIFAX") || upper.contains("NOVA SCOTIA") || upper.contains("NEW BRUNSWICK") ||
                    upper.contains("MONCTON") || upper.contains("PRINCE EDWARD ISLAND") -> return "America/Halifax"
                upper.contains("TORONTO") || upper.contains("BRAMPTON") || upper.contains("MISSISSAUGA") ||
                    upper.contains("WINDSOR") || upper.contains("OTTAWA") || upper.contains("HAMILTON") ||
                    upper.contains("MONTREAL") || upper.contains("QUEBEC") || upper.contains("ONTARIO") -> return "America/Toronto"
                upper.contains("WINNIPEG") || upper.contains("MANITOBA") -> return "America/Winnipeg"
                upper.contains("REGINA") || upper.contains("SASKATOON") || upper.contains("SASKATCHEWAN") -> return "America/Regina"
                upper.contains("CALGARY") || upper.contains("EDMONTON") || upper.contains("ALBERTA") -> return "America/Edmonton"
                upper.contains("VANCOUVER") || upper.contains("SURREY") || upper.contains("VICTORIA") ||
                    upper.contains("BRITISH COLUMBIA") -> return "America/Vancouver"
                upper.contains("WHITEHORSE") || upper.contains("YUKON") -> return "America/Whitehorse"
            }

            // 3. Tokenize for 2-letter US State or Canadian Province postal abbreviations
            // Matches tokens like ", MI", " MI ", " MI 48209", ", ON", etc.
            val tokens = upper.split(SPLIT_REGEX).filter { it.isNotBlank() }
            for (i in tokens.indices.reversed()) {
                val token = tokens[i]
                if (token.length == 2 && token.all { it.isLetter() }) {
                    val zoneFromCode = stateOrProvinceCodeToZoneId(token)
                    if (zoneFromCode != null) return zoneFromCode
                }
            }

            // 4. Full US State names
            STATE_NAME_TO_ZONE.entries.firstOrNull { (stateName, _) ->
                upper.contains(stateName)
            }?.let { return it.value }
        }

        // 5. Coordinate-based fallback if valid non-zero coordinates are provided
        if (lat != 0.0 || lng != 0.0) {
            return detectTimeZoneFromCoordinates(lat, lng)
        }

        return null
    }

    fun detectTimeZoneFromCoordinates(lat: Double, lng: Double): String? {
        if (lat == 0.0 && lng == 0.0) return null
        val isCanadaLat = lat >= 48.0 || (lat >= 43.0 && lng in -82.5..-52.0)
        return when {
            lng < -130.0 -> if (lat >= 59.5 && lng >= -141.0) "America/Whitehorse" else "America/Anchorage"
            lng < -114.5 -> if (isCanadaLat) "America/Vancouver" else "America/Los_Angeles"
            lng < -101.0 -> {
                if (!isCanadaLat && lat in 31.3..37.0 && lng in -114.8..-109.0) {
                    "America/Phoenix"
                } else if (isCanadaLat) {
                    "America/Edmonton"
                } else {
                    "America/Denver"
                }
            }
            lng < -85.5 -> if (isCanadaLat) "America/Winnipeg" else "America/Chicago"
            lng < -67.0 -> {
                if (!isCanadaLat && lat in 41.7..47.5 && lng in -86.5..-82.4) {
                    "America/Detroit"
                } else if (isCanadaLat) {
                    "America/Toronto"
                } else {
                    "America/New_York"
                }
            }
            lng < -52.0 -> if (lat < 25.0) "America/Puerto_Rico" else "America/Halifax"
            else -> null
        }
    }

    private fun groupToZoneId(group: String, isCanada: Boolean): String {
        return when {
            group.contains("Atlantic", ignoreCase = true) -> if (isCanada) "America/Halifax" else "America/Puerto_Rico"
            group.contains("Eastern", ignoreCase = true) -> if (isCanada) "America/Toronto" else "America/Detroit"
            group.contains("Central", ignoreCase = true) -> if (isCanada) "America/Winnipeg" else "America/Chicago"
            group.contains("Mountain", ignoreCase = true) -> if (isCanada) "America/Edmonton" else "America/Denver"
            group.contains("Pacific", ignoreCase = true) -> if (isCanada) "America/Vancouver" else "America/Los_Angeles"
            group.contains("Alaska", ignoreCase = true) || group.contains("Yukon", ignoreCase = true) ->
                if (isCanada) "America/Whitehorse" else "America/Anchorage"
            else -> "America/New_York"
        }
    }

    private fun stateOrProvinceCodeToZoneId(code: String): String? {
        return when (code.uppercase()) {
            // Canadian Provinces & Territories
            "NL" -> "America/St_Johns"
            "NS", "NB", "PE" -> "America/Halifax"
            "QC", "ON", "NU" -> "America/Toronto"
            "MB" -> "America/Winnipeg"
            "SK" -> "America/Regina"
            "AB", "NT" -> "America/Edmonton"
            "BC" -> "America/Vancouver"
            "YT" -> "America/Whitehorse"
            // US Eastern
            "MI" -> "America/Detroit"
            "ME", "NH", "VT", "MA", "RI", "CT", "NY", "NJ", "PA", "DE", "MD", "DC",
            "VA", "WV", "NC", "SC", "GA", "FL", "OH", "IN", "KY" -> "America/New_York"
            // US Central
            "IL", "WI", "MN", "IA", "MO", "AR", "LA", "ND", "SD", "NE", "KS", "OK",
            "TX", "AL", "MS", "TN" -> "America/Chicago"
            // US Mountain
            "MT", "WY", "CO", "NM", "UT", "ID" -> "America/Denver"
            "AZ" -> "America/Phoenix"
            // US Pacific & Non-Contiguous
            "WA", "OR", "CA", "NV" -> "America/Los_Angeles"
            "AK" -> "America/Anchorage"
            "HI" -> "Pacific/Honolulu"
            "PR", "VI" -> "America/Puerto_Rico"
            else -> null
        }
    }

    private val STATE_NAME_TO_ZONE: Map<String, String> = mapOf(
        "MICHIGAN" to "America/Detroit",
        "MAINE" to "America/New_York",
        "NEW HAMPSHIRE" to "America/New_York",
        "VERMONT" to "America/New_York",
        "MASSACHUSETTS" to "America/New_York",
        "RHODE ISLAND" to "America/New_York",
        "CONNECTICUT" to "America/New_York",
        "NEW YORK" to "America/New_York",
        "NEW JERSEY" to "America/New_York",
        "PENNSYLVANIA" to "America/New_York",
        "DELAWARE" to "America/New_York",
        "MARYLAND" to "America/New_York",
        "VIRGINIA" to "America/New_York",
        "WEST VIRGINIA" to "America/New_York",
        "NORTH CAROLINA" to "America/New_York",
        "SOUTH CAROLINA" to "America/New_York",
        "GEORGIA" to "America/New_York",
        "FLORIDA" to "America/New_York",
        "OHIO" to "America/New_York",
        "INDIANA" to "America/New_York",
        "KENTUCKY" to "America/New_York",
        "ILLINOIS" to "America/Chicago",
        "WISCONSIN" to "America/Chicago",
        "MINNESOTA" to "America/Chicago",
        "IOWA" to "America/Chicago",
        "MISSOURI" to "America/Chicago",
        "ARKANSAS" to "America/Chicago",
        "LOUISIANA" to "America/Chicago",
        "NORTH DAKOTA" to "America/Chicago",
        "SOUTH DAKOTA" to "America/Chicago",
        "NEBRASKA" to "America/Chicago",
        "KANSAS" to "America/Chicago",
        "OKLAHOMA" to "America/Chicago",
        "TEXAS" to "America/Chicago",
        "ALABAMA" to "America/Chicago",
        "MISSISSIPPI" to "America/Chicago",
        "TENNESSEE" to "America/Chicago",
        "MONTANA" to "America/Denver",
        "WYOMING" to "America/Denver",
        "COLORADO" to "America/Denver",
        "NEW MEXICO" to "America/Denver",
        "UTAH" to "America/Denver",
        "IDAHO" to "America/Denver",
        "ARIZONA" to "America/Phoenix",
        "WASHINGTON" to "America/Los_Angeles",
        "OREGON" to "America/Los_Angeles",
        "CALIFORNIA" to "America/Los_Angeles",
        "NEVADA" to "America/Los_Angeles"
    )
}
