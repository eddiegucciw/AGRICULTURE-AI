package com.agricultureai.app.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class Coordinates(val latitude: Double, val longitude: Double)

class LocationProvider(context: Context) {
    private val client = LocationServices.getFusedLocationProviderClient(
        context.applicationContext
    )

    @SuppressLint("MissingPermission")
    suspend fun lastKnownLocation(): Coordinates? =
        suspendCancellableCoroutine { continuation ->
            client.lastLocation
                .addOnSuccessListener { location: Location? ->
                    if (continuation.isActive) {
                        continuation.resume(
                            location?.let { Coordinates(it.latitude, it.longitude) }
                        )
                    }
                }
                .addOnFailureListener {
                    if (continuation.isActive) continuation.resume(null)
                }
        }
}
