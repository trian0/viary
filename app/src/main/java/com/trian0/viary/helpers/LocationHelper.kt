package com.trian0.viary.helpers

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

class LocationBatch(
    val locations: List<Location>,
    val processed: CompletableDeferred<Unit>? = null,
)

class LocationHelper(context: Context) {

    private companion object {
        const val TRACKING_INTERVAL_MS = 3_000L
        const val TRACKING_MIN_DISTANCE_METERS = 5f
        const val TRACKING_MAX_DELAY_MS = 15_000L
        const val FLUSH_TIMEOUT_MS = 3_000L
    }

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    private var trackingSink: SendChannel<LocationBatch>? = null

    fun locationUpdates(intervalMs: Long = 1_000L): Flow<Location> =
        locationBatches(intervalMs).map { it.locations.last() }

    fun trackingBatches(): Flow<LocationBatch> = locationBatches(
        intervalMs = TRACKING_INTERVAL_MS,
        minDistanceMeters = TRACKING_MIN_DISTANCE_METERS,
        maxDelayMs = TRACKING_MAX_DELAY_MS,
        onOpen = { trackingSink = it },
    )

    suspend fun flushTracking() {
        val sink = trackingSink ?: return
        withTimeoutOrNull(FLUSH_TIMEOUT_MS.milliseconds) {
            suspendCancellableCoroutine { continuation ->
                fusedClient.flushLocations().addOnCompleteListener { continuation.resume(Unit) }
            }
            val processed = CompletableDeferred<Unit>()
            if (sink.trySend(LocationBatch(emptyList(), processed)).isSuccess) processed.await()
        }
    }

    @SuppressLint("MissingPermission")
    private fun locationBatches(
        intervalMs: Long,
        minDistanceMeters: Float = 0f,
        maxDelayMs: Long = 0L,
        onOpen: (SendChannel<LocationBatch>) -> Unit = {},
    ): Flow<LocationBatch> = callbackFlow {
        val request = LocationRequest.Builder(intervalMs)
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMinUpdateDistanceMeters(minDistanceMeters)
            .setMaxUpdateDelayMillis(maxDelayMs)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                if (result.locations.isNotEmpty()) trySend(LocationBatch(result.locations))
            }
        }

        fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
        onOpen(channel)

        awaitClose { fusedClient.removeLocationUpdates(callback) }
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? {
        val location = suspendCancellableCoroutine { continuation ->
            val cancelTokenSource = CancellationTokenSource()

            continuation.invokeOnCancellation { cancelTokenSource.cancel() }

            fusedClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancelTokenSource.token
            ).addOnSuccessListener { location ->
                continuation.resume(location)
            }.addOnFailureListener {
                continuation.resume(null)
            }
        }

        if (location != null) return location

        val lastLocation = suspendCancellableCoroutine { continuation ->
            fusedClient.lastLocation
                .addOnSuccessListener { continuation.resume(it) }
                .addOnFailureListener { continuation.resume(null) }
        }

        val ageMs = lastLocation?.let { System.currentTimeMillis() - it.time }
        val isRecent = ageMs != null && ageMs < TimeUnit.MINUTES.toMillis(5)

        return if (isRecent) lastLocation else null
    }
}