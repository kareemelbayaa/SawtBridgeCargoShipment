package com.tajalhowah.myapplication.domain.repository

import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.RouteInfo

interface RouteRepository {
    suspend fun getDrivingRoute(from: GeoPoint, to: GeoPoint): Result<RouteInfo>
}
