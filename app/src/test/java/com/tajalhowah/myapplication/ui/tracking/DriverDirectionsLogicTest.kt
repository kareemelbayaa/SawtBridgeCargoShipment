package com.tajalhowah.myapplication.ui.tracking

import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.asCurrentTripStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DriverDirectionsLogicTest {
    private fun shipment(status: ShipmentStatus) = Shipment(
        id = "shipment-1",
        customerId = "shipper-1",
        status = status,
        cargoDescription = "Cargo",
        pickupLocation = ShipmentLocation("pickup", GeoPoint(30.0, 31.0)),
        dropoffLocation = ShipmentLocation("dropoff", GeoPoint(31.0, 30.0)),
        acceptedBidId = if (status == ShipmentStatus.ACCEPTED || status == ShipmentStatus.ASSIGNED) "bid-1" else null,
        createdAtEpochMs = 1L,
        updatedAtEpochMs = 1L,
    )

    @Test
    fun `selects pickup and dropoff legs from shipment lifecycle`() {
        listOf(
            ShipmentStatus.ACCEPTED,
            ShipmentStatus.ASSIGNED,
            ShipmentStatus.PICKUP_SCHEDULED,
            ShipmentStatus.EN_ROUTE_TO_PICKUP,
            ShipmentStatus.ARRIVED_AT_PICKUP,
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
        assertEquals(DriverDirectionsAction.START_NAVIGATION, driverDirectionsAction(ShipmentStatus.ACCEPTED))
        assertEquals(DriverDirectionsAction.START_NAVIGATION, driverDirectionsAction(ShipmentStatus.ASSIGNED))
        assertEquals(null, driverDirectionsAction(ShipmentStatus.EN_ROUTE_TO_PICKUP))
        assertEquals(null, driverDirectionsAction(ShipmentStatus.PICKUP_SCHEDULED))
        assertEquals(DriverDirectionsAction.START_LOADING, driverDirectionsAction(ShipmentStatus.ARRIVED_AT_PICKUP))
        assertEquals(DriverDirectionsAction.START_TRANSIT, driverDirectionsAction(ShipmentStatus.LOADING))
        assertEquals(DriverDirectionsAction.END_TRIP, driverDirectionsAction(ShipmentStatus.IN_TRANSIT))

        assertEquals(
            ShipmentStatus.EN_ROUTE_TO_PICKUP,
            statusAfterDriverAction(DriverDirectionsAction.START_NAVIGATION),
        )
        assertEquals(ShipmentStatus.LOADING, statusAfterDriverAction(DriverDirectionsAction.START_LOADING))
        assertEquals(ShipmentStatus.IN_TRANSIT, statusAfterDriverAction(DriverDirectionsAction.START_TRANSIT))
        assertEquals(ShipmentStatus.COMPLETED, statusAfterDriverAction(DriverDirectionsAction.END_TRIP))
        assertEquals(ShipmentStatus.EN_ROUTE_TO_PICKUP.asCurrentTripStatus(), ShipmentStatus.PICKUP_SCHEDULED.asCurrentTripStatus())
        assertTrue(ShipmentStatus.EN_ROUTE_TO_PICKUP.isActive)
        assertTrue(ShipmentStatus.ARRIVED_AT_PICKUP.isActive)
    }

    @Test
    fun `demo arrival moves current location to pickup then dropoff`() {
        val pickup = GeoPoint(30.0, 31.0)

        assertEquals(GeoPoint(29.99, 30.99), demoStartPoint(pickup))
        assertFalse(DriverDirectionsUiState(shipment = shipment(ShipmentStatus.IN_TRANSIT)).hasArrived)
        assertTrue(
            DriverDirectionsUiState(
                shipment = shipment(ShipmentStatus.IN_TRANSIT),
                isSimulatedArrival = true,
            ).hasArrived,
        )
        assertTrue(ShipmentStatus.COMPLETED.isTerminal)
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
