package com.tajalhowah.myapplication.ui.winch

import com.tajalhowah.myapplication.domain.model.GeoPoint

object WinchSimulation {
    const val APPROACH_OFFSET_KM = 1.5
    const val DEFAULT_STEPS = 9
    const val STEP_DELAY_MS = 1_000L
    private const val KM_PER_LATITUDE_DEGREE = 111.0

    fun approachStart(
        pickup: GeoPoint,
        offsetKm: Double = APPROACH_OFFSET_KM,
    ): GeoPoint {
        val latitudeDelta = offsetKm / KM_PER_LATITUDE_DEGREE
        return GeoPoint(
            latitude = (pickup.latitude - latitudeDelta).coerceIn(-90.0, 90.0),
            longitude = pickup.longitude.coerceIn(-180.0, 180.0),
        )
    }

    fun interpolate(
        start: GeoPoint,
        end: GeoPoint,
        fraction: Float,
    ): GeoPoint {
        val clamped = fraction.coerceIn(0f, 1f)
        return GeoPoint(
            latitude = start.latitude + (end.latitude - start.latitude) * clamped,
            longitude = start.longitude + (end.longitude - start.longitude) * clamped,
        )
    }

    fun path(
        start: GeoPoint,
        end: GeoPoint,
        steps: Int = DEFAULT_STEPS,
    ): List<GeoPoint> {
        val count = steps.coerceAtLeast(1)
        return (1..count).map { index ->
            interpolate(start, end, index.toFloat() / count)
        }
    }

    fun approachPath(
        pickup: GeoPoint,
        steps: Int = DEFAULT_STEPS,
    ): List<GeoPoint> = path(approachStart(pickup), pickup, steps)
}
