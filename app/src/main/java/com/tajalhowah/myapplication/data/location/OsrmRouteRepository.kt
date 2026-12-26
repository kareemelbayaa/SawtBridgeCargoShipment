package com.tajalhowah.myapplication.data.location

import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.RouteInfo
import com.tajalhowah.myapplication.domain.repository.RouteRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.util.Locale
import java.util.LinkedHashMap
import kotlin.coroutines.Continuation

class OsrmRouteRepository(
    private val client: OkHttpClient,
) : RouteRepository {

    private val cache = object : LinkedHashMap<RouteKey, RouteInfo>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<RouteKey, RouteInfo>?): Boolean =
            size > MAX_CACHE_ENTRIES
    }

    override suspend fun getDrivingRoute(from: GeoPoint, to: GeoPoint): Result<RouteInfo> {
        val key = RouteKey(from, to)
        cachedRoute(key)?.let { return Result.success(it) }

        return try {
            val url = buildString {
                append("https://router.project-osrm.org/route/v1/driving/")
                append(String.format(Locale.US, "%.6f,%.6f", from.longitude, from.latitude))
                append(';')
                append(String.format(Locale.US, "%.6f,%.6f", to.longitude, to.latitude))
                append("?overview=full&geometries=geojson")
            }
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", "SawtBridge Android")
                .build()
            val response = client.newCall(request).awaitResponse()
            val route = response.use {
                if (!it.isSuccessful) {
                    throw IOException("OSRM request failed with HTTP ${it.code}")
                }
                parseOsrmRoute(it.body?.string() ?: throw IOException("OSRM response body was empty"))
            }
            synchronized(cache) { cache[key] = route }
            Result.success(route)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    private fun cachedRoute(key: RouteKey): RouteInfo? = synchronized(cache) { cache[key] }

    private companion object {
        const val MAX_CACHE_ENTRIES = 32
    }

    private data class RouteKey(
        val fromLatitude: Long,
        val fromLongitude: Long,
        val toLatitude: Long,
        val toLongitude: Long,
    ) {
        constructor(from: GeoPoint, to: GeoPoint) : this(
            rounded(from.latitude),
            rounded(from.longitude),
            rounded(to.latitude),
            rounded(to.longitude),
        )

        companion object {
            private fun rounded(value: Double): Long = kotlin.math.round(value * 10_000).toLong()
        }
    }
}

internal fun parseOsrmRoute(payload: String): RouteInfo {
    val root = Json.parseToJsonElement(payload).jsonObject
    val code = root["code"]?.jsonPrimitive?.content
    if (code != "Ok") throw IOException("OSRM returned route status: ${code ?: "unknown"}")

    val route = root["routes"]?.jsonArray?.firstOrNull()?.jsonObject
        ?: throw IOException("OSRM response contained no routes")
    val distance = route["distance"].asDoubleOrThrow("distance")
    val duration = route["duration"].asDoubleOrThrow("duration")
    val coordinates = route["geometry"]?.jsonObject
        ?.get("coordinates")?.jsonArray
        ?: throw IOException("OSRM route geometry was missing")
    val points = coordinates.map { coordinate ->
        val pair = coordinate.jsonArray
        if (pair.size < 2) throw IOException("OSRM coordinate did not contain longitude and latitude")
        GeoPoint(
            latitude = pair[1].asDoubleOrThrow("latitude"),
            longitude = pair[0].asDoubleOrThrow("longitude"),
        )
    }
    if (points.isEmpty()) throw IOException("OSRM route geometry was empty")
    return RouteInfo(points, distance, duration, isFallback = false)
}

private fun JsonElement?.asDoubleOrThrow(field: String): Double {
    val value = this?.jsonPrimitive?.doubleOrNull
    if (value == null || !value.isFinite()) throw IOException("OSRM route $field was invalid")
    return value
}

private suspend fun Call.awaitResponse(): Response = suspendCancellableCoroutine { continuation ->
    continuation.invokeOnCancellation { cancel() }
    enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            if (continuation.isActive) continuation.resumeResult(Result.failure(e))
        }

        override fun onResponse(call: Call, response: Response) {
            if (continuation.isActive) {
                continuation.resumeResult(Result.success(response))
            } else {
                response.close()
            }
        }
    })
}

private fun <T> Continuation<T>.resumeResult(result: Result<T>) {
    resumeWith(result)
}
