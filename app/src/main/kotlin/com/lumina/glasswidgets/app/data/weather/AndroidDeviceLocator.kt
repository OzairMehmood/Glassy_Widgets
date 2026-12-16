package com.lumina.glasswidgets.app.data.weather

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.lumina.glasswidgets.app.domain.weather.DeviceLocator
import com.lumina.glasswidgets.app.domain.weather.LocationResult
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class AndroidDeviceLocator(private val context: Context) : DeviceLocator {
    override suspend fun locate(): LocationResult {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return LocationResult.PermissionDenied
        }
        val lm = context.getSystemService(LocationManager::class.java) ?: return LocationResult.Unavailable
        if (!LocationManagerCompat.isLocationEnabled(lm)) return LocationResult.Disabled
        return try {
            val provider = listOfNotNull("fused".takeIf { Build.VERSION.SDK_INT >= 31 }, LocationManager.NETWORK_PROVIDER)
                .firstOrNull { it in lm.allProviders && lm.isProviderEnabled(it) }
            val found = provider?.let { current(lm, it) } ?: lm.getProviders(true).firstNotNullOfOrNull { last(lm, it) }
            found?.let { LocationResult.Found(coarse(it.latitude), coarse(it.longitude)) } ?: LocationResult.Unavailable
        } catch (_: SecurityException) {
            LocationResult.PermissionDenied
        }
    }

    @Suppress("MissingPermission") // checked in locate(); revocation surfaces as SecurityException
    private fun last(lm: LocationManager, provider: String): Location? =
        try { lm.getLastKnownLocation(provider) } catch (_: SecurityException) { null }

    @Suppress("MissingPermission")
    private suspend fun current(lm: LocationManager, provider: String): Location? = withTimeoutOrNull(TIMEOUT_MILLIS) {
        suspendCancellableCoroutine { cont ->
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            LocationManagerCompat.getCurrentLocation(lm, provider, signal, ContextCompat.getMainExecutor(context)) { cont.resume(it) }
        }
    }

    private companion object { const val TIMEOUT_MILLIS = 10_000L }
}
