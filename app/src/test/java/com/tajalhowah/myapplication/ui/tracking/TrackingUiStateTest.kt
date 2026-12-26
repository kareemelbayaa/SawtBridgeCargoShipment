package com.tajalhowah.myapplication.ui.tracking

import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.User
import com.tajalhowah.myapplication.domain.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackingUiStateTest {

    @Test
    fun `next status follows shipment lifecycle`() {
        val transitions = mapOf(
            ShipmentStatus.ACCEPTED to ShipmentStatus.EN_ROUTE_TO_PICKUP,
            ShipmentStatus.ASSIGNED to ShipmentStatus.EN_ROUTE_TO_PICKUP,
            ShipmentStatus.PICKUP_SCHEDULED to ShipmentStatus.ARRIVED_AT_PICKUP,
            ShipmentStatus.EN_ROUTE_TO_PICKUP to ShipmentStatus.ARRIVED_AT_PICKUP,
            ShipmentStatus.ARRIVED_AT_PICKUP to ShipmentStatus.LOADING,
            ShipmentStatus.LOADING to ShipmentStatus.IN_TRANSIT,
            ShipmentStatus.IN_TRANSIT to ShipmentStatus.COMPLETED,
            ShipmentStatus.OUT_FOR_DELIVERY to ShipmentStatus.COMPLETED,
            ShipmentStatus.DELIVERED to ShipmentStatus.COMPLETED,
        )

        transitions.forEach { (current, expected) ->
            assertEquals(expected, TrackingUiState(shipment = shipment(current)).nextStatus)
        }
        assertEquals(null, TrackingUiState(shipment = shipment(ShipmentStatus.COMPLETED)).nextStatus)
    }

    @Test
    fun `tracking timeline uses six active trip steps and normalizes legacy statuses`() {
        assertEquals(
            listOf(
                ShipmentStatus.ACCEPTED,
                ShipmentStatus.EN_ROUTE_TO_PICKUP,
                ShipmentStatus.ARRIVED_AT_PICKUP,
                ShipmentStatus.LOADING,
                ShipmentStatus.IN_TRANSIT,
                ShipmentStatus.COMPLETED,
            ),
            TrackingSteps.ordered,
        )
        assertFalse(ShipmentStatus.PICKUP_SCHEDULED in TrackingSteps.ordered)
        assertFalse(ShipmentStatus.DELIVERED in TrackingSteps.ordered)
        assertEquals(
            TrackingSteps.ordered.indexOf(ShipmentStatus.EN_ROUTE_TO_PICKUP),
            TrackingSteps.indexOf(ShipmentStatus.PICKUP_SCHEDULED),
        )
        assertEquals(
            TrackingSteps.ordered.indexOf(ShipmentStatus.COMPLETED),
            TrackingSteps.indexOf(ShipmentStatus.DELIVERED),
        )
    }

    @Test
    fun `only the assigned driver can update shipment status`() {
        val shipment = shipment(ShipmentStatus.IN_TRANSIT)
        val assignedDriver = TrackingUiState(
            shipment = shipment,
            currentSession = session(UserRole.DRIVER, "driver-1"),
        )
        val otherDriver = TrackingUiState(
            shipment = shipment,
            currentSession = session(UserRole.DRIVER, "driver-2"),
        )
        val customer = TrackingUiState(
            shipment = shipment,
            currentSession = session(UserRole.CUSTOMER, "shipper-1"),
        )

        assertTrue(assignedDriver.isAssignedDriver)
        assertFalse(otherDriver.isAssignedDriver)
        assertFalse(customer.isAssignedDriver)
    }

    private fun shipment(status: ShipmentStatus) = Shipment(
        id = "shipment-1",
        customerId = "shipper-1",
        status = status,
        cargoDescription = "Cargo",
        pickupLocation = ShipmentLocation("pickup", GeoPoint(30.0, 31.0)),
        dropoffLocation = ShipmentLocation("dropoff", GeoPoint(31.0, 30.0)),
        assignedDriverId = "driver-1",
        acceptedBidId = if (status == ShipmentStatus.ACCEPTED || status == ShipmentStatus.ASSIGNED) "bid-1" else null,
        createdAtEpochMs = 1L,
        updatedAtEpochMs = 1L,
    )

    private fun session(role: UserRole, id: String) = AuthSession(
        user = User(
            id = id,
            name = id,
            role = role,
            createdAtEpochMs = 1L,
        ),
        accessToken = "demo-token",
    )
}
