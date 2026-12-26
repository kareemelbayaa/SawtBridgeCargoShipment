package com.tajalhowah.myapplication.domain.usecase

import com.tajalhowah.myapplication.domain.model.DriverRating
import com.tajalhowah.myapplication.domain.repository.DriverRatingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveDriverRatingUseCase @Inject constructor(
    private val repository: DriverRatingRepository,
) {
    operator fun invoke(shipmentId: String, reviewerId: String): Flow<DriverRating?> =
        repository.observeRating(shipmentId, reviewerId)
}

class SubmitDriverRatingUseCase @Inject constructor(
    private val repository: DriverRatingRepository,
) {
    suspend operator fun invoke(rating: DriverRating): Result<Unit> =
        repository.submitRating(rating)
}
