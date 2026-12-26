package com.tajalhowah.myapplication.domain.model

data class RouteInfo(
    val points: List<GeoPoint>,
    val distanceMeters: Double,
    val durationSeconds: Double,
    val isFallback: Boolean,
)
