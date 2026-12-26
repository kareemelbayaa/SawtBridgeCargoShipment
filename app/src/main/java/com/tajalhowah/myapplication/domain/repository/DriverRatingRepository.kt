package com.tajalhowah.myapplication.domain.repository

import com.tajalhowah.myapplication.domain.model.DriverRating
import kotlinx.coroutines.flow.Flow

interface DriverRatingRepository {
    fun observeRating(shipmentId: String, reviewerId: String): Flow<DriverRating?>
    suspend fun submitRating(rating: DriverRating): Result<Unit>
}
