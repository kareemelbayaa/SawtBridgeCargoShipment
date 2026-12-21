package com.tajalhowah.myapplication.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ShipmentBidTest {

    private fun location(id: String = "loc-1") = ShipmentLocation(
        id = id,
        point = GeoPoint(latitude = 30.0444, longitude = 31.2357, addressLabel = "القاهرة"),
    )

    private fun shipment(
        status: ShipmentStatus = ShipmentStatus.PENDING_BIDS,
        maxBudget: Money? = null,
        bidsDeadlineAtEpochMs: Long? = null,
        createdAtEpochMs: Long = 1_000L,
    ) = Shipment(
        id = "ship-1",
        customerId = "cust-1",
        status = status,
        cargoDescription = "بضائع عامة",
        pickupLocation = location("pickup"),
        dropoffLocation = location("drop"),
        maxBudget = maxBudget,
        bidsDeadlineAtEpochMs = bidsDeadlineAtEpochMs,
        createdAtEpochMs = createdAtEpochMs,
        updatedAtEpochMs = createdAtEpochMs,
    )

    private fun bid(
        shipmentId: String = "ship-1",
        amount: Money = Money.ofMajor(500.0),
        validUntilEpochMs: Long? = null,
    ) = Bid(
        id = "bid-1",
        shipmentId = shipmentId,
        driverId = "driver-1",
        amount = amount,
        validUntilEpochMs = validUntilEpochMs,
        createdAtEpochMs = 1_000L,
        updatedAtEpochMs = 1_000L,
    )

    @Test
    fun `money rejects currency mismatch`() {
        try {
            Money.ofMajor(1.0, "EGP") + Money.ofMajor(1.0, "USD")
            fail("Expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Currency mismatch"))
        }
    }

    @Test
    fun `money ofMajor rounds to minor units`() {
        assertEquals(50000L, Money.ofMajor(500.0).minorUnits)
        assertEquals(500.0, Money.ofMajor(500.0).amount, 0.0)
    }

    @Test
    fun `shipment with accepted status requires acceptedBidId`() {
        try {
            shipment(status = ShipmentStatus.ACCEPTED)
            fail("Expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("acceptedBidId"))
        }
    }

    @Test
    fun `acceptBid moves shipment to ACCEPTED and sets final price`() {
        val s = shipment()
        val b = bid()
        val accepted = s.acceptBid(b, nowEpochMs = 2_000L)
        assertEquals(ShipmentStatus.ACCEPTED, accepted.status)
        assertEquals("bid-1", accepted.acceptedBidId)
        assertEquals(b.amount, accepted.finalPrice)
        assertEquals("driver-1", accepted.assignedDriverId)
    }

    @Test
    fun `bidding closed after deadline`() {
        val s = shipment(bidsDeadlineAtEpochMs = 1_500L)
        assertFalse(s.canAcceptBids(nowEpochMs = 2_000L))
        assertTrue(s.canAcceptBids(nowEpochMs = 1_000L))
    }

    @Test
    fun `bid validity respects validUntil`() {
        val fresh = bid(validUntilEpochMs = 5_000L)
        assertTrue(fresh.isStillValid(nowEpochMs = 4_000L))
        assertFalse(fresh.isStillValid(nowEpochMs = 6_000L))
    }

    @Test
    fun `geo point validates ranges`() {
        try {
            GeoPoint(latitude = 999.0, longitude = 0.0)
            fail("Expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("Latitude"))
        }
    }

    @Test
    fun `status from wire is case-insensitive`() {
        assertEquals(ShipmentStatus.IN_TRANSIT, ShipmentStatus.fromWire("in_transit"))
        assertEquals(ShipmentStatus.IN_TRANSIT, ShipmentStatus.fromWire(" IN_TRANSIT "))
    }
}
