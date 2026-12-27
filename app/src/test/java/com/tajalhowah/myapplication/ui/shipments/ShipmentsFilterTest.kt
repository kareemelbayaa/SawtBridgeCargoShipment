package com.tajalhowah.myapplication.ui.shipments

import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Test

class ShipmentsFilterTest {

    private fun shipment(status: ShipmentStatus) = Shipment(
        id = "shipment-${status.name}",
        customerId = "customer-1",
        status = status,
        cargoDescription = "Cargo",
        pickupLocation = ShipmentLocation("pickup", GeoPoint(30.0, 31.0)),
        dropoffLocation = ShipmentLocation("dropoff", GeoPoint(31.0, 30.0)),
        acceptedBidId = if (status == ShipmentStatus.ACCEPTED || status == ShipmentStatus.ASSIGNED) "bid-1" else null,
        createdAtEpochMs = 1L,
        updatedAtEpochMs = 1L,
    )

    private val allStatuses = listOf(
        ShipmentStatus.DRAFT,
        ShipmentStatus.PENDING_BIDS,
        ShipmentStatus.BIDS_CLOSED,
        ShipmentStatus.ACCEPTED,
        ShipmentStatus.ASSIGNED,
        ShipmentStatus.PICKUP_SCHEDULED,
        ShipmentStatus.EN_ROUTE_TO_PICKUP,
        ShipmentStatus.ARRIVED_AT_PICKUP,
        ShipmentStatus.LOADING,
        ShipmentStatus.IN_TRANSIT,
        ShipmentStatus.OUT_FOR_DELIVERY,
        ShipmentStatus.DELIVERED,
        ShipmentStatus.COMPLETED,
        ShipmentStatus.CANCELLED,
        ShipmentStatus.FAILED,
        ShipmentStatus.DISPUTED,
    )

    @Test
    fun `ALL filter returns every shipment`() {
        val state = uiState(allStatuses, ShipmentFilter.ALL)
        assertEquals(allStatuses.size, state.filtered.size)
    }

    @Test
    fun `ACTIVE filter includes bidding and in-transit statuses`() {
        val activeExpected = listOf(
            ShipmentStatus.DRAFT,
            ShipmentStatus.PENDING_BIDS,
            ShipmentStatus.BIDS_CLOSED,
            ShipmentStatus.ACCEPTED,
            ShipmentStatus.ASSIGNED,
            ShipmentStatus.PICKUP_SCHEDULED,
            ShipmentStatus.EN_ROUTE_TO_PICKUP,
            ShipmentStatus.ARRIVED_AT_PICKUP,
            ShipmentStatus.LOADING,
            ShipmentStatus.IN_TRANSIT,
            ShipmentStatus.OUT_FOR_DELIVERY,
        )
        val state = uiState(allStatuses, ShipmentFilter.ACTIVE)
        assertEquals(activeExpected.size, state.filtered.size)
        assertEquals(activeExpected, state.filtered.map { it.status })
    }

    @Test
    fun `ACTIVE filter excludes terminal and cancelled statuses`() {
        val state = uiState(allStatuses, ShipmentFilter.ACTIVE)
        assertEquals(0, state.filtered.count { it.status == ShipmentStatus.DELIVERED })
        assertEquals(0, state.filtered.count { it.status == ShipmentStatus.COMPLETED })
        assertEquals(0, state.filtered.count { it.status == ShipmentStatus.CANCELLED })
        assertEquals(0, state.filtered.count { it.status == ShipmentStatus.FAILED })
        assertEquals(0, state.filtered.count { it.status == ShipmentStatus.DISPUTED })
    }

    @Test
    fun `DONE filter includes only DELIVERED and COMPLETED`() {
        val state = uiState(allStatuses, ShipmentFilter.DONE)
        assertEquals(2, state.filtered.size)
        assertEquals(setOf(ShipmentStatus.DELIVERED, ShipmentStatus.COMPLETED), state.filtered.map { it.status }.toSet())
    }

    @Test
    fun `CANCELLED filter includes CANCELLED, FAILED, and DISPUTED`() {
        val state = uiState(allStatuses, ShipmentFilter.CANCELLED)
        assertEquals(3, state.filtered.size)
        assertEquals(setOf(ShipmentStatus.CANCELLED, ShipmentStatus.FAILED, ShipmentStatus.DISPUTED), state.filtered.map { it.status }.toSet())
    }

    private fun uiState(statuses: List<ShipmentStatus>, filter: ShipmentFilter): ShipmentsUiState =
        ShipmentsUiState(
            isLoading = false,
            shipments = statuses.map { shipment(it) },
            selectedFilter = filter,
        )
}
