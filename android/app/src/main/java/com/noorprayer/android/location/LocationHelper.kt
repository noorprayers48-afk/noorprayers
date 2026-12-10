package com.noorprayer.android.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.noorprayer.shared.model.LocationCoordinate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

class LocationHelper(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(): Result<LocationCoordinate> = withContext(Dispatchers.IO) {
        try {
            val cts = CancellationTokenSource()
            val location = suspendCancellableCoroutine { cont ->
                fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { loc -> cont.resume(loc) }
                    .addOnFailureListener { cont.resume(null) }
                cont.invokeOnCancellation { cts.cancel() }
            } ?: return@withContext Result.failure(IllegalStateException("GPS location unavailable"))

            var city = "Current Location"
            var country = ""
            try {
                @Suppress("DEPRECATION")
                val addresses = Geocoder(context, Locale.getDefault())
                    .getFromLocation(location.latitude, location.longitude, 1)
                val first = addresses?.firstOrNull()
                if (first != null) {
                    city = first.locality ?: first.subAdminArea ?: first.adminArea ?: city
                    country = first.countryName ?: ""
                }
            } catch (_: Exception) {
                // Geocoder offline fallback keeps coordinates accurate
            }

            Result.success(
                LocationCoordinate(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    cityName = city,
                    countryName = country,
                    timezoneId = TimeZone.getDefault().id,
                    isGps = true
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
