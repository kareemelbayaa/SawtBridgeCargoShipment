package com.tajalhowah.myapplication.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DriverBadgeTest {

    @Test
    fun unverified_driver_is_none() {
        assertEquals(
            DriverBadgeTier.NONE,
            DriverBadgeEvaluator.evaluate(isKycApproved = false, rating = 5.0f, completedShipments = 100),
        )
    }

    @Test
    fun verified_driver_below_10_trips() {
        assertEquals(
            DriverBadgeTier.VERIFIED,
            DriverBadgeEvaluator.evaluate(isKycApproved = true, rating = 4.8f, completedShipments = 4),
        )
    }

    @Test
    fun rating_below_4_5_does_not_reach_certified() {
        assertEquals(
            DriverBadgeTier.VERIFIED,
            DriverBadgeEvaluator.evaluate(isKycApproved = true, rating = 4.49f, completedShipments = 10, recentCancellationRate = 0f),
        )
    }

    @Test
    fun rating_4_5_with_10_trips_reaches_certified() {
        assertEquals(
            DriverBadgeTier.CERTIFIED,
            DriverBadgeEvaluator.evaluate(isKycApproved = true, rating = 4.5f, completedShipments = 10, recentCancellationRate = 0.09f),
        )
    }

    @Test
    fun cancel_rate_blocks_certified() {
        assertEquals(
            DriverBadgeTier.VERIFIED,
            DriverBadgeEvaluator.evaluate(isKycApproved = true, rating = 4.9f, completedShipments = 20, recentCancellationRate = 0.10f),
        )
    }

    @Test
    fun null_rating_treated_as_zero() {
        assertEquals(
            DriverBadgeTier.VERIFIED,
            DriverBadgeEvaluator.evaluate(isKycApproved = true, rating = null, completedShipments = 100),
        )
    }
}
