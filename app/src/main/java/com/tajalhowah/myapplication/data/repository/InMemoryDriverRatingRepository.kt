package com.tajalhowah.myapplication.data.repository

import com.tajalhowah.myapplication.domain.model.DriverRating
import com.tajalhowah.myapplication.domain.repository.DriverRatingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryDriverRatingRepository @Inject constructor() : DriverRatingRepository {

    private val ratings = MutableStateFlow<Map<Pair<String, String>, DriverRating>>(emptyMap())
    private val submitMutex = Mutex()

    override fun observeRating(shipmentId: String, reviewerId: String): Flow<DriverRating?> =
        ratings.map { it[shipmentId to reviewerId] }

    override suspend fun submitRating(rating: DriverRating): Result<Unit> = try {
        submitMutex.withLock {
            val key = rating.shipmentId to rating.reviewerId
            check(key !in ratings.value) { "This shipment has already been rated by this customer" }
            ratings.update { it + (key to rating) }
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
