package com.tajalhowah.myapplication.data.location

import com.tajalhowah.myapplication.domain.model.DriverLocation

internal fun shouldPublishLocation(
    lastPublished: DriverLocation?,
    candidate: DriverLocation,
    intervalMs: Long = 10_000L,
    distanceMeters: Double = 50.0,
): Boolean {
    if (lastPublished == null) return true
    val elapsed = candidate.updatedAtEpochMs - lastPublished.updatedAtEpochMs
    val movedMeters = GeoMath.distanceKm(lastPublished.point, candidate.point) * 1000.0
    return elapsed >= intervalMs || movedMeters >= distanceMeters
}
