package com.danielsapps.airmile1337.util

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await


enum class GeofenceLayer(val layerNumber: Int, val title: String, val pingIntervalMinutes: Int) {
    LAYER_1_TERMINAL_HUB(1, "Terminal Hub", 55),
    LAYER_2_SAFE_CORRIDOR(2, "Safe Corridor", 20),
    LAYER_3_BUFFER(3, "Warning Buffer", 4),
    LAYER_4_EXCEEDED(4, "Boundary Exceeded", 45);

    val pingDelayMillis: Long get() = pingIntervalMinutes * 60 * 1000L

    fun localizedTitle(strings: AppStrings): String = when (this) {
        LAYER_1_TERMINAL_HUB -> strings.geofenceLayerHubTitle
        LAYER_2_SAFE_CORRIDOR -> strings.geofenceLayerCorridorTitle
        LAYER_3_BUFFER -> strings.geofenceLayerBufferTitle
        LAYER_4_EXCEEDED -> strings.geofenceLayerExceededTitle
    }
}

enum class GeofenceStatusType {
    INACTIVE,
    PINGING,
    UPDATED,
    FIX_UNAVAILABLE
}

data class GeofenceStatus(
    val layer: GeofenceLayer = GeofenceLayer.LAYER_1_TERMINAL_HUB,
    val distanceMiles: Double = 0.0,
    val maxRadiusMiles: Double = 172.6,
    val isCanada: Boolean = false,
    val lastPingTimestampMillis: Long = 0L,
    val isPinging: Boolean = false,
    val statusMessage: String = "Inactive",
    val statusType: GeofenceStatusType = GeofenceStatusType.INACTIVE,
    val deviceLat: Double = 0.0,
    val deviceLng: Double = 0.0,
    val terminalLat: Double = 0.0,
    val terminalLng: Double = 0.0
) {
    val isExceeded: Boolean get() = layer == GeofenceLayer.LAYER_4_EXCEEDED || distanceMiles > maxRadiusMiles
    val distanceUnit: String get() = if (isCanada) "km" else "mi"

    fun localizedStatus(strings: AppStrings): String = when (statusType) {
        GeofenceStatusType.INACTIVE -> strings.geofenceStatusInactive
        GeofenceStatusType.PINGING -> strings.radarPingingText
        GeofenceStatusType.UPDATED -> strings.geofenceStatusUpdated
        GeofenceStatusType.FIX_UNAVAILABLE -> strings.geofenceStatusFixUnavailable
    }
}

class GeofenceManager(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
    private val geofencingClient: GeofencingClient =
        LocationServices.getGeofencingClient(context)

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java)
        PendingIntent.getBroadcast(
            context,
            7701,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    @SuppressLint("MissingPermission")
    fun registerGeofences(lat: Double, lng: Double, isCanada: Boolean) {
        if (!hasLocationPermission()) return

        try {
            // Layer 3 Buffer perimeter
            val bufferRadiusMeters = if (isCanada) 130_000f else 225_308f
            // Full statutory boundary (172.6 statute miles = 277,800m, Canada = 160,000m)
            val boundaryRadiusMeters = if (isCanada) 160_000f else 277_800f

            val bufferGeofence = Geofence.Builder()
                .setRequestId(GEOFENCE_BUFFER_ID)
                .setCircularRegion(lat, lng, bufferRadiusMeters)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_EXIT)
                .build()

            val boundaryGeofence = Geofence.Builder()
                .setRequestId(GEOFENCE_BOUNDARY_ID)
                .setCircularRegion(lat, lng, boundaryRadiusMeters)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_EXIT)
                .build()

            val request = GeofencingRequest.Builder()
                .setInitialTrigger(0)
                .addGeofence(bufferGeofence)
                .addGeofence(boundaryGeofence)
                .build()

            geofencingClient.addGeofences(request, geofencePendingIntent)
        } catch (_: Exception) {
        }
    }

    fun removeGeofences() {
        try {
            geofencingClient.removeGeofences(geofencePendingIntent)
        } catch (_: Exception) {
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun acquireCurrentLocation(): Location? {
        if (!hasLocationPermission()) return null

        val fusedLoc = try {
            val cancellationTokenSource = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).await() ?: fusedLocationClient.lastLocation.await()
        } catch (_: Exception) {
            null
        }
        if (fusedLoc != null) return fusedLoc

        // 100% Offline / Non-GMS Hardware GPS Fallback (for rugged cab tablets or dead zones)
        return try {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager
                ?: return null
            val gpsKnown = if (locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)) {
                locationManager.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER)
            } else null
            val netKnown = if (locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)) {
                locationManager.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER)
            } else null
            when {
                gpsKnown != null && netKnown != null ->
                    if (gpsKnown.time >= netKnown.time) gpsKnown else netKnown
                gpsKnown != null -> gpsKnown
                else -> netKnown
            }
        } catch (_: Exception) {
            null
        }
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    companion object {
        const val GEOFENCE_BUFFER_ID = "GEOFENCE_LAYER_3_BUFFER"
        const val GEOFENCE_BOUNDARY_ID = "GEOFENCE_LAYER_4_BOUNDARY"

        fun calculateDistanceInMeters(
            lat1: Double, lon1: Double,
            lat2: Double, lon2: Double
        ): Double {
            val results = FloatArray(1)
            Location.distanceBetween(lat1, lon1, lat2, lon2, results)
            return results[0].toDouble()
        }

        fun calculateDistanceInMiles(
            lat1: Double, lon1: Double,
            lat2: Double, lon2: Double
        ): Double {
            val miles = calculateDistanceInMeters(lat1, lon1, lat2, lon2) * 0.000621371
            return Math.round(miles * 10.0) / 10.0
        }

        fun calculateDistanceInKm(
            lat1: Double, lon1: Double,
            lat2: Double, lon2: Double
        ): Double {
            val km = calculateDistanceInMeters(lat1, lon1, lat2, lon2) / 1000.0
            return Math.round(km * 10.0) / 10.0
        }



        fun getGeofenceLayer(distance: Double, isCanada: Boolean): GeofenceLayer {
            val limit = if (isCanada) 160.0 else 172.6
            val hubMax = if (isCanada) 8.0 else 5.0
            val corridorMax = if (isCanada) 130.0 else 140.0

            return when {
                distance <= hubMax -> GeofenceLayer.LAYER_1_TERMINAL_HUB
                distance <= corridorMax -> GeofenceLayer.LAYER_2_SAFE_CORRIDOR
                distance <= limit -> GeofenceLayer.LAYER_3_BUFFER
                else -> GeofenceLayer.LAYER_4_EXCEEDED
            }
        }

        fun getAdaptivePingIntervalMillis(
            distance: Double,
            isCanada: Boolean,
            hasExceeded: Boolean,
            isPowerSaveMode: Boolean = false,
            settings: com.danielsapps.airmile1337.data.model.DriverSettingsEntity? = null
        ): Long {
            val intervalMinutes = if (hasExceeded) {
                settings?.geofencePingIntervalLayer4Minutes ?: GeofenceLayer.LAYER_4_EXCEEDED.pingIntervalMinutes
            } else {
                val layer = getGeofenceLayer(distance, isCanada)
                when (layer) {
                    GeofenceLayer.LAYER_1_TERMINAL_HUB -> settings?.geofencePingIntervalLayer1Minutes ?: GeofenceLayer.LAYER_1_TERMINAL_HUB.pingIntervalMinutes
                    GeofenceLayer.LAYER_2_SAFE_CORRIDOR -> settings?.geofencePingIntervalLayer2Minutes ?: GeofenceLayer.LAYER_2_SAFE_CORRIDOR.pingIntervalMinutes
                    GeofenceLayer.LAYER_3_BUFFER -> settings?.geofencePingIntervalLayer3Minutes ?: GeofenceLayer.LAYER_3_BUFFER.pingIntervalMinutes
                    GeofenceLayer.LAYER_4_EXCEEDED -> settings?.geofencePingIntervalLayer4Minutes ?: GeofenceLayer.LAYER_4_EXCEEDED.pingIntervalMinutes
                }
            }
            val clampedIntervalMinutes = intervalMinutes.coerceIn(1, 60)
            val baseMillis = clampedIntervalMinutes * 60 * 1000L
            return BatteryOptimizationHelper.scaleIntervalForPowerSave(baseMillis, isPowerSaveMode, multiplier = 1.5)
        }
    }
}
