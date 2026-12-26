package com.tajalhowah.myapplication.data.location

import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.repository.DeviceLocationRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidDeviceLocationRepository @Inject constructor(
    private val geocodingService: GeocodingService,
) : DeviceLocationRepository {
    override suspend fun currentLocation(): GeoPoint? = geocodingService.currentLocation()
}
