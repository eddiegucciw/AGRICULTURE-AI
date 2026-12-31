package com.agricultureai.app.data

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class Coordinates(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float? = null
)

/**
 * Call only after the app has obtained ACCESS_COARSE_LOCATION or
 * ACCESS_FINE_LOCATION at runtime. A fresh fix is preferred over cached data.
 */
class LocationProvider(context: Context) {
    private val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)

    @SuppressLint("MissingPermission")
    suspend fun currentLocation(): Coordinates? =
        suspendCancellableCoroutine { continuation ->
            val cancellation = CancellationTokenSource()
            continuation.invokeOnCancellation { cancellation.cancel() }

            client.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellation.token
            ).addOnSuccessListener { location ->
                if (continuation.isActive) {
                    continuation.resume(
                        location?.let {
                            Coordinates(it.latitude, it.longitude, it.accuracy)
                        }
                    )
                }
            }.addOnFailureListener {
                if (continuation.isActive) continuation.resume(null)
            }
        }

    @SuppressLint("MissingPermission")
    suspend fun lastKnownLocation(): Coordinates? =
        suspendCancellableCoroutine { continuation ->
            client.lastLocation.addOnSuccessListener { location ->
                if (continuation.isActive) {
                    continuation.resume(
                        location?.let {
                            Coordinates(it.latitude, it.longitude, it.accuracy)
                        }
                    )
                }
            }.addOnFailureListener {
                if (continuation.isActive) continuation.resume(null)
            }
        }
}
