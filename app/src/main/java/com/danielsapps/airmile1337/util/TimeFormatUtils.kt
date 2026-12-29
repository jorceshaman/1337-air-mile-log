package com.danielsapps.airmile1337.util

import android.content.Context
import android.text.format.DateFormat
import com.danielsapps.airmile1337.data.model.DriverSettingsEntity
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object TimeFormatUtils {

    val FORMATTER_ISO_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)
    val FORMATTER_ISO_DATETIME: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)
    val FORMATTER_DATE_FULL: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.US)
    val FORMATTER_DATE_SHORT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US)
    val FORMATTER_MONTH_HEADER: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US)
    val FORMATTER_TIME_24H: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
    val FORMATTER_TIME_12H: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.US)

    private val formatterCache = ConcurrentHashMap<String, DateTimeFormatter>()

    private fun getCachedFormatter(pattern: String): DateTimeFormatter {
        return formatterCache.computeIfAbsent(pattern) {
            DateTimeFormatter.ofPattern(it, Locale.US)
        }
    }

    /**
     * Formats the given timestamp (in milliseconds) according to the user's preference
     * (12-hour, 24-hour, or system default).
     */
    fun formatTime(
        timeMillis: Long,
        timeFormatPref: String,
        context: Context,
        includeDate: String = "",
        includeTimezone: Boolean = false,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val is24Hour = when (timeFormatPref) {
            DriverSettingsEntity.TIME_FORMAT_24H -> true
            DriverSettingsEntity.TIME_FORMAT_12H -> false
            else -> DateFormat.is24HourFormat(context)
        }

        val basePattern = if (is24Hour) "HH:mm" else "h:mm a"
        val tzPattern = if (includeTimezone) " z" else ""
        val fullPattern = "$includeDate$basePattern$tzPattern"

        val formatter = getCachedFormatter(fullPattern)
        val instant = Instant.ofEpochMilli(timeMillis)
        return formatter.format(instant.atZone(zoneId))
    }

    /**
     * Returns the raw DateTimeFormatter pattern based on the user's preference.
     */
    fun getTimePattern(timeFormatPref: String, context: Context): String {
        val is24Hour = when (timeFormatPref) {
            DriverSettingsEntity.TIME_FORMAT_24H -> true
            DriverSettingsEntity.TIME_FORMAT_12H -> false
            else -> DateFormat.is24HourFormat(context)
        }
        return if (is24Hour) "HH:mm" else "h:mm a"
    }
}
