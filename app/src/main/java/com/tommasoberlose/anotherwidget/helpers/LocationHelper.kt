package com.tommasoberlose.anotherwidget.helpers

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import com.tommasoberlose.anotherwidget.global.Preferences
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

object LocationHelper {

    /**
     * Saves the current approximate location, if Android lets us read it. In the background it
     * usually does not, and the last saved location stays in use.
     */
    @SuppressLint("MissingPermission")
    suspend fun updateDeviceLocation(context: Context) {
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val location = client.lastLocation.awaitOrNull() ?: run {
                // A new or just restarted phone often has no "last" location yet.
                val cancellation = CancellationTokenSource()
                try {
                    withTimeoutOrNull(15_000) {
                        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellation.token).awaitOrNull()
                    }
                } finally {
                    cancellation.cancel()
                }
            }
            if (location != null) {
                Preferences.customLocationLat = location.latitude.toString()
                Preferences.customLocationLon = location.longitude.toString()
            }
        } catch (e: SecurityException) {
            Log.w("LocationHelper", "Location is not available", e)
        }
    }

    private suspend fun <T> Task<T>.awaitOrNull(): T? = suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { continuation.resume(if (it.isSuccessful) it.result else null) }
    }
}
