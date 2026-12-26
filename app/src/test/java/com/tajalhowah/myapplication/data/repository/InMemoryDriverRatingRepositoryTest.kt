package com.tajalhowah.myapplication.data.repository

import com.tajalhowah.myapplication.domain.model.DriverRating
import com.tajalhowah.myapplication.domain.model.DriverRatingTag
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryDriverRatingRepositoryTest {

    @Test
    fun `submit rating is observable and duplicate submission is rejected`() = runTest {
        val repository = InMemoryDriverRatingRepository()
        val rating = DriverRating(
            shipmentId = "shipment-1",
            reviewerId = "shipper-1",
            driverId = "driver-1",
            stars = 4,
            tags = setOf(DriverRatingTag.ON_TIME, DriverRatingTag.POLITE),
            note = "Careful delivery",
            createdAtEpochMs = 1L,
        )

        assertTrue(repository.submitRating(rating).isSuccess)
        assertEquals(rating, repository.observeRating("shipment-1", "shipper-1").first())
        assertTrue(repository.submitRating(rating).isFailure)
    }
}
