package com.tajalhowah.myapplication.data.location

import android.content.Context
import android.location.Geocoder
import android.location.LocationManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.tajalhowah.myapplication.domain.model.GeoPoint
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class PlaceSuggestion(
    val label: String,
    val point: GeoPoint,
)

interface GeocodingService {
    suspend fun searchPlaces(query: String, limit: Int = 6): List<PlaceSuggestion>
    suspend fun reverseGeocode(point: GeoPoint): String?
    suspend fun currentLocation(): GeoPoint?
}

@Singleton
class AndroidGeocodingService @Inject constructor(
    @ApplicationContext private val context: Context,
) : GeocodingService {

    private val geocoder: Geocoder = Geocoder(context, Locale.forLanguageTag("ar-EG"))
    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    override suspend fun searchPlaces(query: String, limit: Int): List<PlaceSuggestion> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return emptyList()
        return withContext(Dispatchers.IO) {
            try {
                @Suppress("DEPRECATION")
                val results = geocoder.getFromLocationName(trimmed, limit)
                results.orEmpty().mapNotNull { address ->
                    // Address.latitude/longitude تكون 0.0 عند غياب الإحداثيات
                    if (address.latitude != 0.0 || address.longitude != 0.0) {
                        val line = runCatching { address.getAddressLine(0) }.getOrNull()
                        PlaceSuggestion(
                            label = line ?: listOfNotNull(
                                address.locality, address.subAdminArea, address.adminArea,
                            ).joinToString("، ").ifBlank { trimmed },
                            point = GeoPoint(
                                latitude = address.latitude,
                                longitude = address.longitude,
                                addressLabel = line,
                            ),
                        )
                    } else null
                }
            } catch (e: IOException) {
                emptyList()
            } catch (e: IllegalArgumentException) {
                emptyList()
            }
        }
    }

    override suspend fun reverseGeocode(point: GeoPoint): String? = withContext(Dispatchers.IO) {
        try {
            @Suppress("DEPRECATION")
            val results = geocoder.getFromLocation(point.latitude, point.longitude, 1)
            results.orEmpty().firstOrNull()?.let { runCatching { it.getAddressLine(0) }.getOrNull() }
        } catch (e: IOException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    override suspend fun currentLocation(): GeoPoint? {
        val fromGms = runCatching {
            suspendCancellableCoroutine { cont ->
                fusedClient.lastLocation
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            cont.resume(GeoPoint(location.latitude, location.longitude))
                        } else {
                            cont.resume(null)
                        }
                    }
                    .addOnFailureListener { e -> cont.resumeWithException(e) }
                    .addOnCanceledListener { cont.cancel() }
            }
        }.getOrNull()
        if (fromGms != null) return fromGms

        // احتياطي: آخر موقع معروف من أي مزود
        val manager = context.getSystemService(LocationManager::class.java) ?: return null
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        for (provider in providers) {
            val last = runCatching { manager.getLastKnownLocation(provider) }.getOrNull() ?: continue
            return GeoPoint(last.latitude, last.longitude)
        }
        return null
    }
}

object GeoMath {
    private const val EARTH_RADIUS_KM = 6371.0

    fun distanceKm(a: GeoPoint, b: GeoPoint): Double {
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLon = Math.toRadians(b.longitude - a.longitude)
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val h = sin2(dLat / 2) + cos(lat1) * cos(lat2) * sin2(dLon / 2)
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(h).coerceIn(0.0, 1.0))
    }

    fun estimatedDurationMinutes(distanceKm: Double, avgSpeedKmh: Double = 55.0): Int {
        if (distanceKm <= 0 || avgSpeedKmh <= 0) return 0
        return Math.round(distanceKm / avgSpeedKmh * 60.0).toInt().coerceAtLeast(1)
    }

    fun boundsCenter(points: List<GeoPoint>): GeoPoint {
        require(points.isNotEmpty()) { "points must not be empty" }
        val centerLat = points.map { it.latitude }.average()
        val centerLon = points.map { it.longitude }.average()
        return GeoPoint(centerLat, centerLon)
    }

    private fun sin2(x: Double) = Math.sin(x) * Math.sin(x)
    private fun cos(x: Double) = Math.cos(x)
}
