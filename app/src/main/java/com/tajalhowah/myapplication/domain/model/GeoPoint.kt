package com.tajalhowah.myapplication.domain.model

data class GeoPoint(
    val latitude: Double,
    val longitude: Double,
    val addressLabel: String? = null,
    val placeId: String? = null,
) {
    init {
        require(latitude in -90.0..90.0) { "Latitude must be in [-90, 90]: $latitude" }
        require(longitude in -180.0..180.0) { "Longitude must be in [-180, 180]: $longitude" }
    }
}

data class ShipmentLocation(
    val id: String,
    val point: GeoPoint,
    val contactName: String? = null,
    val contactPhone: String? = null,
    val notes: String? = null,
)

data class DriverLocation(
    val point: GeoPoint,
    val bearingDegrees: Float? = null,
    val speedKmh: Float? = null,
    val updatedAtEpochMs: Long,
)
