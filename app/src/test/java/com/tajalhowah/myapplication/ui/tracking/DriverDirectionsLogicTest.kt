package com.tajalhowah.myapplication.ui.tracking

import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DriverDirectionsLogicTest {

    @Test
    fun `selects pickup and dropoff legs from shipment lifecycle`() {
        listOf(
            ShipmentStatus.ACCEPTED,
            ShipmentStatus.ASSIGNED,
            ShipmentStatus.PICKUP_SCHEDULED,
            ShipmentStatus.LOADING,
        ).forEach { assertEquals(DriverRouteLeg.TO_PICKUP, selectRouteLeg(it)) }
        listOf(
            ShipmentStatus.IN_TRANSIT,
            ShipmentStatus.OUT_FOR_DELIVERY,
            ShipmentStatus.DELIVERED,
        ).forEach { assertEquals(DriverRouteLeg.TO_DROPOFF, selectRouteLeg(it)) }
        assertEquals(null, selectRouteLeg(ShipmentStatus.COMPLETED))
    }

    @Test
    fun `driver button and status progression skips pickup scheduled`() {
        assertEquals(
            DriverDirectionsAction.START_NAVIGATION,
            driverDirectionsAction(ShipmentStatus.ACCEPTED, isNavigating = false),
        )
        assertEquals(
            DriverDirectionsAction.START_LOADING,
            driverDirectionsAction(ShipmentStatus.ACCEPTED, isNavigating = true),
        )
        assertEquals(
            DriverDirectionsAction.START_LOADING,
            driverDirectionsAction(ShipmentStatus.ASSIGNED, isNavigating = true),
        )
        assertEquals(
            DriverDirectionsAction.START_TRANSIT,
            driverDirectionsAction(ShipmentStatus.LOADING, isNavigating = true),
        )
        assertEquals(
            DriverDirectionsAction.END_TRIP,
            driverDirectionsAction(ShipmentStatus.IN_TRANSIT, isNavigating = true),
        )

        assertEquals(null, statusAfterDriverAction(DriverDirectionsAction.START_NAVIGATION))
        assertEquals(ShipmentStatus.LOADING, statusAfterDriverAction(DriverDirectionsAction.START_LOADING))
        assertEquals(ShipmentStatus.IN_TRANSIT, statusAfterDriverAction(DriverDirectionsAction.START_TRANSIT))
        assertEquals(ShipmentStatus.COMPLETED, statusAfterDriverAction(DriverDirectionsAction.END_TRIP))
        assertEquals(
            DriverDirectionsAction.START_LOADING,
            driverDirectionsAction(ShipmentStatus.PICKUP_SCHEDULED, isNavigating = false),
        )
    }

    @Test
    fun `direct route fallback provides ordered endpoints and estimates`() {
        val from = GeoPoint(30.0, 31.0)
        val to = GeoPoint(30.5, 31.5)

        val route = buildDirectFallbackRoute(from, to)

        assertEquals(listOf(from, to), route.points)
        assertTrue(route.distanceMeters > 0.0)
        assertTrue(route.durationSeconds > 0.0)
        assertTrue(route.isFallback)
    }
}
