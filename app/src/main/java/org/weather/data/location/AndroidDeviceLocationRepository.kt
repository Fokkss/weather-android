package org.weather.data.location

import android.annotation.SuppressLint
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.weather.domain.model.WeatherLocation
import org.weather.domain.repository.DeviceLocationRepository
import java.util.Locale
import kotlin.coroutines.resume

class AndroidDeviceLocationRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : DeviceLocationRepository {
    override suspend fun getCurrentLocation(): WeatherLocation? {
        if (!hasLocationPermission()) return null

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val lastKnown = locationManager.bestLastKnownLocation()
        val location = lastKnown ?: locationManager.requestSingleBestLocation()

        return location?.toWeatherLocation()
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    @Suppress("DEPRECATION")
    private suspend fun Location.toWeatherLocation(): WeatherLocation = withContext(Dispatchers.IO) {
        val address = runCatching {
            Geocoder(context, Locale.forLanguageTag("ru"))
                .getFromLocation(latitude, longitude, 1)
                ?.firstOrNull()
        }.getOrNull()

        WeatherLocation(
            name = address?.locality
                ?: address?.subAdminArea
                ?: address?.adminArea
                ?: "Текущая локация",
            country = address?.countryName,
            admin1 = address?.adminArea ?: "%.4f, %.4f".format(latitude, longitude),
            latitude = latitude,
            longitude = longitude,
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun LocationManager.bestLastKnownLocation(): Location? = withContext(Dispatchers.IO) {
        getProviders(true)
            .mapNotNull { provider ->
                runCatching { getLastKnownLocation(provider) }.getOrNull()
            }
            .maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private suspend fun LocationManager.requestSingleBestLocation(): Location? =
        suspendCancellableCoroutine { continuation ->
            val provider = when {
                isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                else -> null
            }

            if (provider == null) {
                continuation.resume(null)
                return@suspendCancellableCoroutine
            }

            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    removeUpdates(this)
                    if (continuation.isActive) continuation.resume(location)
                }

                @Deprecated("Deprecated in Android SDK")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

                override fun onProviderEnabled(provider: String) = Unit

                override fun onProviderDisabled(provider: String) {
                    removeUpdates(this)
                    if (continuation.isActive) continuation.resume(null)
                }
            }

            runCatching {
                requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (continuation.isActive) continuation.resume(null)
            }

            continuation.invokeOnCancellation { removeUpdates(listener) }
        }
}
