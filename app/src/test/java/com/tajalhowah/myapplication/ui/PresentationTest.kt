package com.tajalhowah.myapplication.ui

import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.BidStatus
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.ui.components.Formatters
import com.tajalhowah.myapplication.ui.details.ShipmentDetailsUiState
import com.tajalhowah.myapplication.ui.shipments.ShipmentsUiState
import com.tajalhowah.myapplication.ui.tracking.TrackingSteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PresentationTest {

    private fun shipment(
        id: String = "s1",
        status: ShipmentStatus = ShipmentStatus.PENDING_BIDS,
    ) = Shipment(
        id = id,
        customerId = "cust-1",
        status = status,
        cargoDescription = "بضائع",
        pickupLocation = ShipmentLocation("p1", GeoPoint(30.0, 31.0, "القاهرة")),
        dropoffLocation = ShipmentLocation("d1", GeoPoint(31.0, 30.0, "الإسكندرية")),
        deliveredAtEpochMs = if (status == ShipmentStatus.COMPLETED) 2_000L else null,
        createdAtEpochMs = 1_000L,
        updatedAtEpochMs = 1_000L,
    )

    private fun bid(id: String, amount: Long, status: BidStatus = BidStatus.PENDING) = Bid(
        id = id,
        shipmentId = "s1",
        driverId = "driver-1",
        amount = Money(minorUnits = amount, currencyCode = "EGP"),
        status = status,
        createdAtEpochMs = 1_000L,
        updatedAtEpochMs = 1_000L,
    )

    @Test
    fun `shipments filter keeps only matching status`() {
        val state = ShipmentsUiState(
            isLoading = false,
            shipments = listOf(
                shipment("s1", ShipmentStatus.PENDING_BIDS),
                shipment("s2", ShipmentStatus.COMPLETED),
            ),
            selectedFilter = ShipmentStatus.PENDING_BIDS,
        )
        assertEquals(listOf("s1"), state.filtered.map { it.id })
    }

    @Test
    fun `details sorts bids ascending and marks lowest first`() {
        val state = ShipmentDetailsUiState(
            isLoading = false,
            shipment = shipment(),
            bids = listOf(bid("b2", 50_000), bid("b1", 30_000), bid("b3", 40_000)),
        )
        assertEquals(listOf("b1", "b3", "b2"), state.sortedBids.map { it.id })
    }

    @Test
    fun `tracking steps reachability follows lifecycle order`() {
        assertTrue(TrackingSteps.isReached(0, ShipmentStatus.IN_TRANSIT))
        assertTrue(TrackingSteps.isReached(4, ShipmentStatus.IN_TRANSIT))
        assertFalse(TrackingSteps.isReached(5, ShipmentStatus.IN_TRANSIT))
        assertEquals(
            TrackingSteps.ordered.indexOf(ShipmentStatus.IN_TRANSIT),
            TrackingSteps.indexOf(ShipmentStatus.OUT_FOR_DELIVERY),
        )
    }

    @Test
    fun `formatters handle nulls and countdown`() {
        assertEquals("—", Formatters.money(null))
        assertEquals("الآن", Formatters.timeAgo(System.currentTimeMillis()))
        val future = System.currentTimeMillis() + 2 * 60 * 60_000L
        assertTrue(Formatters.countdown(future).contains("ساعة"))
        assertEquals("انتهى الوقت", Formatters.countdown(1L))
    }
}
