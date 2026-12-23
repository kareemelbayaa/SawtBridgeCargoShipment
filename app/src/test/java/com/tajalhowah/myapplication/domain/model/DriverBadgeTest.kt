package com.tajalhowah.myapplication.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DriverBadgeTest {

    @Test
    fun `unverified driver is NONE even with high rating`() {
        assertEquals(
            DriverBadgeTier.NONE,
            DriverBadgeEvaluator.evaluate(isKycApproved = false, rating = 5.0f, completedShipments = 100),
        )
    }

    @Test
    fun `verified driver below 10 trips is VERIFIED`() {
        assertEquals(
            DriverBadgeTier.VERIFIED,
            DriverBadgeEvaluator.evaluate(isKycApproved = true, rating = 4.8f, completedShipments = 4),
        )
    }

    @Test
    fun `rating 4.49 does not reach CERTIFIED`() {
        assertEquals(
            DriverBadgeTier.VERIFIED,
            DriverBadgeEvaluator.evaluate(isKycApproved = true, rating = 4.49f, completedShipments = 10, recentCancellationRate = 0f),
        )
    }

    @Test
    fun `rating 4.5 with 10 trips and low cancel rate reaches CERTIFIED`() {
        assertEquals(
            DriverBadgeTier.CERTIFIED,
            DriverBadgeEvaluator.evaluate(isKycApproved = true, rating = 4.5f, completedShipments = 10, recentCancellationRate = 0.09f),
        )
    }

    @Test
    fun `cancel rate at least 10 percent blocks CERTIFIED`() {
        assertEquals(
            DriverBadgeTier.VERIFIED,
            DriverBadgeEvaluator.evaluate(isKycApproved = true, rating = 4.9f, completedShipments = 20, recentCancellationRate = 0.10f),
        )
    }

    @Test
    fun `null rating treated as zero`() {
        assertEquals(
            DriverBadgeTier.VERIFIED,
            DriverBadgeEvaluator.evaluate(isKycApproved = true, rating = null, completedShipments = 100),
        )
    }
}
