package com.tajalhowah.myapplication.data.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.LocationManager
import android.os.Build
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.tajalhowah.myapplication.domain.model.GeoPoint
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import java.io.IOException
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class PlaceSuggestion(
    val label: String,
    val point: GeoPoint,
)

interface GeocodingService {
    suspend fun searchPlaces(query: String, limit: Int = 10): List<PlaceSuggestion>
    suspend fun reverseGeocode(point: GeoPoint): String?
    suspend fun currentLocation(): GeoPoint?
}

@Singleton
class AndroidGeocodingService @Inject constructor(
    @ApplicationContext private val context: Context,
    @Named("geocoding") private val httpClient: OkHttpClient,
) : GeocodingService {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    override suspend fun searchPlaces(query: String, limit: Int): List<PlaceSuggestion> {
        val trimmed = query.trim()
        if (trimmed.length < 1) return emptyList()

        val localMatches = getEgyptianPlaceSuggestions(trimmed, limit)
        if (trimmed.length < 2) return localMatches

        var nominatimError: IOException? = null
        val nominatimResults = try {
            lookupNominatim(trimmed, limit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            nominatimError = e
            emptyList()
        }

        val combined = (localMatches + nominatimResults).distinctBy { "${it.point.latitude},${it.point.longitude}" }
        if (combined.isNotEmpty()) return combined

        val geocoder = newGeocoder()
        val locale = appLocale()
        var addresses = geocodeName(geocoder, trimmed, limit)
        if (addresses.isEmpty() && !trimmed.contains("مصر") && !trimmed.contains("Egypt", ignoreCase = true)) {
            addresses = geocodeName(geocoder, "$trimmed, Egypt", limit)
        }
        val results = addresses.mapNotNull { address ->
            if (address.latitude == 0.0 && address.longitude == 0.0) return@mapNotNull null
            val line = address.getAddressLine(0)
            val label = line ?: listOfNotNull(
                address.locality,
                address.subAdminArea,
                address.adminArea,
            ).joinToString(if (locale.language == "ar") "، " else ", ").ifBlank { trimmed }
            PlaceSuggestion(
                label = label,
                point = GeoPoint(address.latitude, address.longitude, line ?: label),
            )
        }.distinctBy { "${it.point.latitude},${it.point.longitude}" }

        if (results.isEmpty() && nominatimError != null) {
            throw IOException("Geocoding providers are unavailable", nominatimError)
        }
        return results
    }

    override suspend fun reverseGeocode(point: GeoPoint): String? =
        geocodePoint(newGeocoder(), point.latitude, point.longitude, 1)
            .firstOrNull()
            ?.getAddressLine(0)

    override suspend fun currentLocation(): GeoPoint? {
        val fromGms = suspendCancellableCoroutine { cont ->
            fusedClient.lastLocation
                .addOnSuccessListener { location ->
                    if (cont.isActive) {
                        cont.resume(location?.let { GeoPoint(it.latitude, it.longitude) })
                    }
                }
                .addOnFailureListener { e ->
                    if (cont.isActive) cont.resumeWithException(e)
                }
                .addOnCanceledListener {
                    if (cont.isActive) cont.cancel()
                }
        }
        if (fromGms != null) return fromGms

        val manager = context.getSystemService(LocationManager::class.java) ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        for (provider in providers) {
            val last = manager.getLastKnownLocation(provider) ?: continue
            return GeoPoint(last.latitude, last.longitude)
        }
        return null
    }

    private fun newGeocoder(): Geocoder {
        return Geocoder(context, appLocale())
    }

    private fun appLocale(): Locale {
        val locales = context.resources.configuration.locales
        return if (locales.isEmpty) Locale.getDefault() else locales[0]
    }

    private suspend fun lookupNominatim(query: String, limit: Int): List<PlaceSuggestion> {
        val encodedQuery = java.net.URLEncoder.encode(query, "UTF-8")
        val url = "https://nominatim.openstreetmap.org/search?q=$encodedQuery&countrycodes=eg&format=json&addressdetails=1&limit=$limit"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "SawtBridgeCargoApp/1.0 (contact@sawtbridge.app)")
            .header("Accept-Language", "ar,en")
            .build()
        val response = httpClient.newCall(request).await()
        response.use {
            if (!it.isSuccessful) throw IOException("Nominatim returned HTTP ${it.code}")
            val body = it.body?.string() ?: return emptyList()
            val jsonArray = JSONArray(body)
            return buildList {
                for (i in 0 until jsonArray.length()) {
                    val item = jsonArray.getJSONObject(i)
                    val latitude = item.optDouble("lat", 0.0)
                    val longitude = item.optDouble("lon", 0.0)
                    if (latitude != 0.0 || longitude != 0.0) {
                        val label = item.optString("display_name", query)
                        add(PlaceSuggestion(label, GeoPoint(latitude, longitude, label)))
                    }
                }
            }.distinctBy { "${it.point.latitude},${it.point.longitude}" }
        }
    }

    private fun getEgyptianPlaceSuggestions(query: String, limit: Int): List<PlaceSuggestion> {
        val q = query.lowercase(Locale.getDefault())
        return EGYPTIAN_PRESET_PLACES.filter {
            it.label.lowercase(Locale.getDefault()).contains(q) ||
                it.point.addressLabel?.lowercase(Locale.getDefault())?.contains(q) == true
        }.take(limit)
    }

    private val EGYPTIAN_PRESET_PLACES = listOf(
        PlaceSuggestion("القاهرة (Cairo)", GeoPoint(30.0444, 31.2357, "القاهرة، مصر")),
        PlaceSuggestion("الجيزة (Giza)", GeoPoint(30.0131, 31.2089, "الجيزة، مصر")),
        PlaceSuggestion("الإسكندرية (Alexandria)", GeoPoint(31.2001, 29.9187, "الإسكندرية، مصر")),
        PlaceSuggestion("القاهرة الجديدة (New Cairo)", GeoPoint(30.0074, 31.4913, "القاهرة الجديدة، مصر")),
        PlaceSuggestion("6 أكتوبر (6th of October City)", GeoPoint(29.9575, 30.9392, "6 أكتوبر، الجيزة")),
        PlaceSuggestion("المعادي (Maadi, Cairo)", GeoPoint(29.9602, 31.2569, "المعادي، القاهرة")),
        PlaceSuggestion("مدينة نصر (Nasr City, Cairo)", GeoPoint(30.0566, 31.3306, "مدينة نصر، القاهرة")),
        PlaceSuggestion("الزمالك (Zamalek, Cairo)", GeoPoint(30.0626, 31.2197, "الزمالك، القاهرة")),
        PlaceSuggestion("الدقي (Dokki, Giza)", GeoPoint(30.0382, 31.2113, "الدقي، الجيزة")),
        PlaceSuggestion("التجمع الخامس (New Cairo 5th Settlement)", GeoPoint(30.0296, 31.4116, "التجمع الخامس، القاهرة")),
        PlaceSuggestion("العاصمة الإدارية (New Administrative Capital)", GeoPoint(29.9792, 31.3413, "العاصمة الإدارية، مصر")),
        PlaceSuggestion("العين السخنة (Ain Sokhna)", GeoPoint(29.5934, 32.3086, "العين السخنة، السويس")),
        PlaceSuggestion("الغردقة (Hurghada)", GeoPoint(27.2579, 33.8116, "الغردقة، البحر الأحمر")),
        PlaceSuggestion("شرم الشيخ (Sharm El Sheikh)", GeoPoint(27.9158, 34.3299, "شرم الشيخ، جنوب سيناء")),
        PlaceSuggestion("الإسكندرية - سموحة (Smouha, Alexandria)", GeoPoint(31.2156, 29.9483, "سموحة، الإسكندرية")),
    )

    private suspend fun geocodeName(
        geocoder: Geocoder,
        query: String,
        limit: Int,
    ): List<Address> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { continuation ->
            geocoder.getFromLocationName(query, limit) { addresses ->
                if (continuation.isActive) continuation.resume(addresses.orEmpty())
            }
        }
    } else {
        withContext(Dispatchers.IO) {
            currentCoroutineContext().ensureActive()
            @Suppress("DEPRECATION")
            geocoder.getFromLocationName(query, limit).orEmpty()
        }
    }

    private suspend fun geocodePoint(
        geocoder: Geocoder,
        latitude: Double,
        longitude: Double,
        maxResults: Int,
    ): List<Address> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { continuation ->
            geocoder.getFromLocation(latitude, longitude, maxResults) { addresses ->
                if (continuation.isActive) continuation.resume(addresses.orEmpty())
            }
        }
    } else {
        withContext(Dispatchers.IO) {
            currentCoroutineContext().ensureActive()
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(latitude, longitude, maxResults).orEmpty()
        }
    }
}

private suspend fun Call.await(): Response = suspendCancellableCoroutine { continuation ->
    continuation.invokeOnCancellation { cancel() }
    enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            if (continuation.isActive) continuation.resumeWithException(e)
        }

        override fun onResponse(call: Call, response: Response) {
            if (continuation.isActive) {
                continuation.resume(response)
            } else {
                response.close()
            }
        }
    })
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
