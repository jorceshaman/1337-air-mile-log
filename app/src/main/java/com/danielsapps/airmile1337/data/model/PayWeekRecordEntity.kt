package com.danielsapps.airmile1337.data.model

import androidx.room.Entity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Itemized miscellaneous earning entry (e.g. Holiday pay, detention, safety bonus).
 */
data class MiscEarningItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String = "",
    val amount: Double = 0.0
)

/**
 * Stores driver week-specific overrides and records:
 * - Days worked checkmarks (for Daily pay)
 * - Load counts per day (for Per Load pay)
 * - Itemized Holiday / Miscellaneous earnings
 */
@Entity(
    tableName = "pay_week_records",
    primaryKeys = ["driverProfileId", "weekStartEpochDay"]
)
data class PayWeekRecordEntity(
    val weekStartEpochDay: Long, // Epoch day of the start of this specific pay week
    val driverProfileId: Int = 1,
    val daysWorkedMask: Int = 0, // Bitmask for Sunday (bit 0) through Saturday (bit 6)
    val dailyLoadCountsJson: String = "[0,0,0,0,0,0,0]",
    val miscEarningsJson: String = "[]",
    val manualDailyHoursJson: String = "[0.0,0.0,0.0,0.0,0.0,0.0,0.0]"
) {
    /**
     * Parses manual hours per day for indices 0..6 (Sunday-first or week start-relative).
     */
    fun getManualHours(): List<Double> {
        val result = MutableList(7) { 0.0 }
        try {
            val array = JSONArray(manualDailyHoursJson)
            for (i in 0 until minOf(array.length(), 7)) {
                result[i] = array.optDouble(i, 0.0)
            }
        } catch (_: Exception) {
            // default zeroes
        }
        return result
    }

    /**
     * Returns a copy with updated manual hours for a specific day.
     */
    fun withManualHours(dayIndex: Int, hours: Double): PayWeekRecordEntity {
        if (dayIndex !in 0..6) return this
        val current = getManualHours().toMutableList()
        current[dayIndex] = maxOf(0.0, hours)
        val array = JSONArray()
        current.forEach { array.put(it) }
        return copy(manualDailyHoursJson = array.toString())
    }

    /**
     * Checks if a day (0=Sunday ... 6=Saturday) is marked as worked.
     */
    fun isDayWorked(dayIndex: Int): Boolean {
        if (dayIndex !in 0..6) return false
        return (daysWorkedMask and (1 shl dayIndex)) != 0
    }

    /**
     * Returns a copy with the specified day toggled/set.
     */
    fun withDayWorked(dayIndex: Int, worked: Boolean): PayWeekRecordEntity {
        if (dayIndex !in 0..6) return this
        val newMask = if (worked) {
            daysWorkedMask or (1 shl dayIndex)
        } else {
            daysWorkedMask and (1 shl dayIndex).inv()
        }
        return copy(daysWorkedMask = newMask)
    }

    /**
     * Total number of days worked in this week.
     */
    fun totalDaysWorked(): Int {
        var count = 0
        for (i in 0..6) {
            if (isDayWorked(i)) count++
        }
        return count
    }

    /**
     * Parses load count per day for indices 0..6 (Sunday-first).
     */
    fun getLoadCounts(): List<Int> {
        val result = MutableList(7) { 0 }
        try {
            val array = JSONArray(dailyLoadCountsJson)
            for (i in 0 until minOf(array.length(), 7)) {
                result[i] = array.optInt(i, 0)
            }
        } catch (_: Exception) {
            // default zeroes
        }
        return result
    }

    /**
     * Returns a copy with updated load count for a specific day.
     */
    fun withLoadCount(dayIndex: Int, count: Int): PayWeekRecordEntity {
        if (dayIndex !in 0..6) return this
        val current = getLoadCounts().toMutableList()
        current[dayIndex] = maxOf(0, count)
        val array = JSONArray()
        current.forEach { array.put(it) }
        return copy(dailyLoadCountsJson = array.toString())
    }

    /**
     * Total loads in this week.
     */
    fun totalLoads(): Int {
        return getLoadCounts().sum()
    }

    /**
     * Parses itemized miscellaneous earnings for the week.
     */
    fun getMiscEarnings(): List<MiscEarningItem> {
        val list = mutableListOf<MiscEarningItem>()
        try {
            val array = JSONArray(miscEarningsJson)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    MiscEarningItem(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        title = obj.optString("title", ""),
                        amount = obj.optDouble("amount", 0.0)
                    )
                )
            }
        } catch (_: Exception) {
            // empty
        }
        return list
    }

    /**
     * Returns a copy with an added or updated miscellaneous earning item.
     */
    fun withAddedMiscEarning(item: MiscEarningItem): PayWeekRecordEntity {
        val current = getMiscEarnings().toMutableList()
        current.add(item)
        val array = JSONArray()
        current.forEach {
            val obj = JSONObject()
            obj.put("id", it.id)
            obj.put("title", it.title)
            obj.put("amount", it.amount)
            array.put(obj)
        }
        return copy(miscEarningsJson = array.toString())
    }

    /**
     * Returns a copy with an item removed.
     */
    fun withRemovedMiscEarning(itemId: String): PayWeekRecordEntity {
        val current = getMiscEarnings().filter { it.id != itemId }
        val array = JSONArray()
        current.forEach {
            val obj = JSONObject()
            obj.put("id", it.id)
            obj.put("title", it.title)
            obj.put("amount", it.amount)
            array.put(obj)
        }
        return copy(miscEarningsJson = array.toString())
    }

    /**
     * Total miscellaneous amount for the week.
     */
    fun totalMiscAmount(): Double {
        return getMiscEarnings().sumOf { it.amount }
    }
}
