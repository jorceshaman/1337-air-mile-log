package com.danielsapps.airmile1337.util

import android.content.Context
import android.os.PowerManager

/**
 * Energy & Battery Conservation Utility.
 *
 * Detects Android OS Battery Saver state (PowerManager.isPowerSaveMode)
 * and provides dynamic observation flows and interval scaling
 * to preserve device battery during 14-hour on-duty shifts.
 */
object BatteryOptimizationHelper {

    /**
     * Checks if Android Battery Saver mode is currently active on the device.
     */
    fun isPowerSaveMode(context: Context): Boolean {
        return try {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            powerManager?.isPowerSaveMode == true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Scales an interval in milliseconds when battery saver is active.
     */
    fun scaleIntervalForPowerSave(baseIntervalMillis: Long, isPowerSave: Boolean, multiplier: Double = 1.5): Long {
        return if (isPowerSave) {
            (baseIntervalMillis * multiplier).toLong()
        } else {
            baseIntervalMillis
        }
    }
}
