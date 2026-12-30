package com.danielsapps.airmile1337.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a single vehicle fuel fill-up transaction.
 * Supports both US Gallons / Miles / MPG and Canadian Litres / Kilometers / L/100km.
 */
@Entity(
    tableName = "fuel_entries",
    indices = [
        Index("timestampMillis"),
        Index("dateEpochDay"),
        Index("odometer"),
        Index("driverProfileId"),
        Index(value = ["driverProfileId", "odometer", "timestampMillis"])
    ]
)
data class FuelEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val driverProfileId: Int = 1,
    val timestampMillis: Long = System.currentTimeMillis(),
    val dateEpochDay: Long = java.time.LocalDate.now().toEpochDay(),
    val odometer: Long = 0L,
    val quantity: Double = 0.0,            // Gallons (US) or Litres (Canada)
    val pricePerUnit: Double = 0.0,        // Price per gallon or price per litre
    val totalCost: Double = 0.0,           // Total amount paid ($)
    val stationName: String = "",          // e.g. "Pilot Flying J", "Love's", "Petro-Pass"
    val cityState: String = "",            // e.g. "Toledo, OH" or "Windsor, ON"
    val calculatedEconomy: Double? = null, // MPG (US) or L/100km (Canada). Null for first baseline fill.
    val isMetric: Boolean = false,         // true = Litres & L/100km, false = Gallons & MPG
    val truckNumber: String = "",
    val notes: String = ""
) {
    /**
     * Formatted date string (e.g. "Nov 3, 2026")
     */
    fun formattedDate(): String = formattedDate(java.util.Locale.US)

    /**
     * Locale-aware formatted date string.
     */
    fun formattedDate(locale: java.util.Locale, unknownDateLabel: String = "Unknown Date"): String {
        return try {
            val date = java.time.LocalDate.ofEpochDay(dateEpochDay)
            date.format(java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy", locale))
        } catch (_: Exception) {
            unknownDateLabel
        }
    }

    /**
     * Formatted economy badge text (e.g. "7.4 MPG" or "34.2 L/100km" or "Initial Baseline")
     */
    fun formattedEconomy(): String = formattedEconomy("Initial Baseline")

    /**
     * Localized economy badge text with translated baseline label.
     */
    fun formattedEconomy(initialBaselineLabel: String): String {
        return when {
            calculatedEconomy == null -> initialBaselineLabel
            isMetric -> String.format(java.util.Locale.US, "%.1f L/100km", calculatedEconomy)
            else -> String.format(java.util.Locale.US, "%.1f MPG", calculatedEconomy)
        }
    }
}
