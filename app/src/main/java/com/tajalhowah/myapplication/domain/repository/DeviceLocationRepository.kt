package com.tajalhowah.myapplication.domain.repository

import com.tajalhowah.myapplication.domain.model.GeoPoint

interface DeviceLocationRepository {
    suspend fun currentLocation(): GeoPoint?
}
