package com.tajalhowah.myapplication.ui.winch

import com.tajalhowah.myapplication.domain.model.*
import com.tajalhowah.myapplication.ui.shipments.CustomerActivityItem
import com.tajalhowah.myapplication.ui.shipments.ShipmentFilter
import com.tajalhowah.myapplication.ui.shipments.ShipmentsUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WinchOfferAndFeedMergingTest {

    @Test
    fun `WinchBid carries driver enrichment details`() {
        val bid = WinchBid(
            id = "bid-1",
            requestId = "req-1",
            driverId = "driver-1",
            amount = Money.ofMajor(800.0),
            createdAtEpochMs = 123456789L,
            driverName = "محمود حسن",
            driverRating = 4.9f,
            driverCompletedShipments = 150,
            driverVehiclePlate = "و ن ش 4567",
        )
        assertEquals("محمود حسن", bid.driverName)
        assertEquals(4.9f, bid.driverRating)
        assertEquals(150, bid.driverCompletedShipments)
        assertEquals("و ن ش 4567", bid.driverVehiclePlate)
    }

    @Test
    fun `ShipmentsUiState unifies and filters cargo shipments and winch requests correctly`() {
        val shipment = Shipment(
            id = "ship-1",
            customerId = "cust-1",
            status = ShipmentStatus.IN_TRANSIT,
            cargoDescription = "Cargo load",
            pickupLocation = ShipmentLocation("p", GeoPoint(30.0, 31.0)),
            dropoffLocation = ShipmentLocation("d", GeoPoint(31.0, 30.0)),
            createdAtEpochMs = 100L,
            updatedAtEpochMs = 100L,
        )

        val winchRequest = WinchRequest(
            id = "winch-1",
            customerId = "cust-1",
            pickupLocation = ShipmentLocation("p", GeoPoint(30.0, 31.0)),
            dropoffLocation = ShipmentLocation("d", GeoPoint(31.0, 30.0)),
            status = WinchStatus.PENDING_BIDS,
            createdAtEpochMs = 200L,
            updatedAtEpochMs = 200L,
        )

        val state = ShipmentsUiState(
            isLoading = false,
            shipments = listOf(shipment),
            winchRequests = listOf(winchRequest),
            pendingWinchBidCounts = mapOf("winch-1" to 2),
            selectedFilter = ShipmentFilter.ALL,
        )

        val items = state.unifiedItems
        assertEquals(2, items.size)
        // Active items sorted first
        assertTrue(items[0] is CustomerActivityItem.Winch)
        assertTrue(items[1] is CustomerActivityItem.Cargo)
    }
}
