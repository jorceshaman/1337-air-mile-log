package com.danielsapps.airmile1337.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin

/**
 * Result data class for calculated sunrise and sunset times for a terminal location.
 */
data class SunTimes(
    val sunriseMillis: Long,
    val sunsetMillis: Long,
    val isDaylight: Boolean,
    val sunriseFormatted: String,
    val sunsetFormatted: String,
    val locationFormatted: String
)

/**
 * Offline Astronomical Sunrise & Sunset Calculator implementing the standard
 * Spencer / NOAA solar position algorithm.
 *
 * This allows automatic daylight/night theme switching without external API
 * calls or internet access, ensuring 100% reliability in remote terminals.
 */
object SunTimesCalculator {

    // Zenith for official civil sunrise/sunset (90° 50' accounting for atmospheric refraction & solar disc)
    private const val ZENITH_OFFICIAL_DEG = 90.833

    fun calculate(
        latitude: Double,
        longitude: Double,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): SunTimes {
        val zonedDateTime = Instant.ofEpochMilli(nowMillis).atZone(zoneId)
        val localDate = zonedDateTime.toLocalDate()

        val times = calculateSolarDay(latitude, longitude, localDate, zoneId)

        val isDaylight = if (times != null) {
            nowMillis in times.first..times.second
        } else {
            // Polar region heuristic
            latitude >= 0.0
        }

        val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.US)
        val sunriseMillis = times?.first ?: (nowMillis - 6 * 3600 * 1000L)
        val sunsetMillis = times?.second ?: (nowMillis + 6 * 3600 * 1000L)

        val sunriseFormatted = if (times != null) {
            Instant.ofEpochMilli(sunriseMillis).atZone(zoneId).format(timeFormatter)
        } else "N/A"

        val sunsetFormatted = if (times != null) {
            Instant.ofEpochMilli(sunsetMillis).atZone(zoneId).format(timeFormatter)
        } else "N/A"

        val latDir = if (latitude >= 0) "N" else "S"
        val lngDir = if (longitude >= 0) "E" else "W"
        val locationFormatted = String.format(
            Locale.US,
            "%.5f°%s, %.5f°%s",
            abs(latitude), latDir, abs(longitude), lngDir
        )

        return SunTimes(
            sunriseMillis = sunriseMillis,
            sunsetMillis = sunsetMillis,
            isDaylight = isDaylight,
            sunriseFormatted = sunriseFormatted,
            sunsetFormatted = sunsetFormatted,
            locationFormatted = locationFormatted
        )
    }

    /**
     * Calculates Pair(sunriseEpochMillis, sunsetEpochMillis) for the given terminal location and calendar date.
     */
    private fun calculateSolarDay(
        latitude: Double,
        longitude: Double,
        date: LocalDate,
        zoneId: ZoneId
    ): Pair<Long, Long>? {
        val dayOfYear = date.dayOfYear
        val gamma = 2.0 * Math.PI / 365.0 * (dayOfYear - 1)

        // Equation of time in minutes (Spencer formula)
        val eqTimeMinutes = 229.18 * (
            0.000075 +
            0.001868 * cos(gamma) -
            0.032077 * sin(gamma) -
            0.014615 * cos(2.0 * gamma) -
            0.040849 * sin(2.0 * gamma)
        )

        // Solar declination in radians
        val declinationRad = 0.006918 -
            0.399912 * cos(gamma) +
            0.070257 * sin(gamma) -
            0.006758 * cos(2.0 * gamma) +
            0.000907 * sin(2.0 * gamma) -
            0.002697 * cos(3.0 * gamma) +
            0.00148 * sin(3.0 * gamma)

        val latRad = Math.toRadians(latitude)
        val zenithRad = Math.toRadians(ZENITH_OFFICIAL_DEG)

        val cosHourAngle = (cos(zenithRad) - sin(latRad) * sin(declinationRad)) /
            (cos(latRad) * cos(declinationRad))

        if (cosHourAngle > 1.0 || cosHourAngle < -1.0) {
            // Polar night (never rises) or midnight sun (never sets)
            return null
        }

        val hourAngleDeg = Math.toDegrees(acos(cosHourAngle))
        val hourAngleHours = hourAngleDeg / 15.0

        // Time offset between timezone meridian and local longitude
        val localMidnight = date.atStartOfDay(zoneId)
        val offsetSeconds = zoneId.rules.getOffset(localMidnight.toInstant()).totalSeconds
        val tzHours = offsetSeconds / 3600.0
        val timeCorrectionHours = tzHours - (longitude / 15.0)

        // Solar noon in local civil hours
        val solarNoonHours = 12.0 + timeCorrectionHours - (eqTimeMinutes / 60.0)

        val sunriseCivilHours = solarNoonHours - hourAngleHours
        val sunsetCivilHours = solarNoonHours + hourAngleHours

        val sunriseMillis = localMidnight.plusSeconds((sunriseCivilHours * 3600.0).roundToLong()).toInstant().toEpochMilli()
        val sunsetMillis = localMidnight.plusSeconds((sunsetCivilHours * 3600.0).roundToLong()).toInstant().toEpochMilli()

        return Pair(sunriseMillis, sunsetMillis)
    }
}
