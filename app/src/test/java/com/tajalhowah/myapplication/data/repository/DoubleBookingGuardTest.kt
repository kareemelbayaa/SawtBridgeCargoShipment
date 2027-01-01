package com.tajalhowah.myapplication.data.repository

import com.tajalhowah.myapplication.data.remote.datasource.InMemoryShipmentDataSource
import com.tajalhowah.myapplication.data.remote.dto.*
import com.tajalhowah.myapplication.domain.model.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DoubleBookingGuardTest {

    @Test
    fun testDoubleAcceptShipmentFails() = runTest {
        val dataSource = InMemoryShipmentDataSource()
        val s = dataSource.createShipment(
            ShipmentDto(
                id = "ship-1",
                customerId = "cust-1",
                status = "PENDING_BIDS",
                cargoDescription = "Test cargo",
                pickupLocation = ShipmentLocationDto("p1", GeoPointDto(30.0, 31.0, "A")),
                dropoffLocation = ShipmentLocationDto("d1", GeoPointDto(30.1, 31.1, "B")),
                createdAtEpochMs = System.currentTimeMillis(),
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        )
        val bid1 = dataSource.placeBid(
            BidDto(
                id = "bid-1",
                shipmentId = s.id,
                driverId = "driver-a",
                amount = MoneyDto(100, "EGP"),
                status = "PENDING",
                createdAtEpochMs = System.currentTimeMillis(),
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        )
        val bid2 = dataSource.placeBid(
            BidDto(
                id = "bid-2",
                shipmentId = s.id,
                driverId = "driver-b",
                amount = MoneyDto(90, "EGP"),
                status = "PENDING",
                createdAtEpochMs = System.currentTimeMillis(),
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        )
        dataSource.acceptBid(s.id, bid1.id)
        try {
            dataSource.acceptBid(s.id, bid2.id)
            fail("Expected IllegalStateException")
        } catch (e: IllegalStateException) {
            // expected
        }
    }

    @Test
    fun testDriverWithActiveShipmentCannotAcceptOrBid() = runTest {
        val dataSource = InMemoryShipmentDataSource()
        val s1 = dataSource.createShipment(
            ShipmentDto(
                id = "ship-1",
                customerId = "cust-1",
                status = "PENDING_BIDS",
                cargoDescription = "Cargo 1",
                pickupLocation = ShipmentLocationDto("p1", GeoPointDto(30.0, 31.0, "A")),
                dropoffLocation = ShipmentLocationDto("d1", GeoPointDto(30.1, 31.1, "B")),
                createdAtEpochMs = System.currentTimeMillis(),
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        )
        val bid1 = dataSource.placeBid(
            BidDto(
                id = "bid-1",
                shipmentId = s1.id,
                driverId = "driver-a",
                amount = MoneyDto(100, "EGP"),
                status = "PENDING",
                createdAtEpochMs = System.currentTimeMillis(),
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        )
        dataSource.acceptBid(s1.id, bid1.id)

        val s2 = dataSource.createShipment(
            ShipmentDto(
                id = "ship-2",
                customerId = "cust-1",
                status = "PENDING_BIDS",
                cargoDescription = "Cargo 2",
                pickupLocation = ShipmentLocationDto("p2", GeoPointDto(30.2, 31.2, "C")),
                dropoffLocation = ShipmentLocationDto("d2", GeoPointDto(30.3, 31.3, "D")),
                createdAtEpochMs = System.currentTimeMillis(),
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        )
        try {
            dataSource.placeBid(
                BidDto(
                    id = "bid-2",
                    shipmentId = s2.id,
                    driverId = "driver-a",
                    amount = MoneyDto(80, "EGP"),
                    status = "PENDING",
                    createdAtEpochMs = System.currentTimeMillis(),
                    updatedAtEpochMs = System.currentTimeMillis(),
                )
            )
            fail("Expected IllegalStateException for active driver placing bid")
        } catch (e: IllegalStateException) {
            // expected
        }
    }

    @Test
    fun testDuplicatePendingBidFails() = runTest {
        val dataSource = InMemoryShipmentDataSource()
        val s = dataSource.createShipment(
            ShipmentDto(
                id = "ship-1",
                customerId = "cust-1",
                status = "PENDING_BIDS",
                cargoDescription = "Cargo 1",
                pickupLocation = ShipmentLocationDto("p1", GeoPointDto(30.0, 31.0, "A")),
                dropoffLocation = ShipmentLocationDto("d1", GeoPointDto(30.1, 31.1, "B")),
                createdAtEpochMs = System.currentTimeMillis(),
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        )
        dataSource.placeBid(
            BidDto(
                id = "bid-1",
                shipmentId = s.id,
                driverId = "driver-a",
                amount = MoneyDto(100, "EGP"),
                status = "PENDING",
                createdAtEpochMs = System.currentTimeMillis(),
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        )
        try {
            dataSource.placeBid(
                BidDto(
                    id = "bid-2",
                    shipmentId = s.id,
                    driverId = "driver-a",
                    amount = MoneyDto(90, "EGP"),
                    status = "PENDING",
                    createdAtEpochMs = System.currentTimeMillis(),
                    updatedAtEpochMs = System.currentTimeMillis(),
                )
            )
            fail("Expected IllegalStateException for duplicate pending bid")
        } catch (e: IllegalStateException) {
            // expected
        }
    }

    @Test
    fun testWinchDoubleAcceptAndDoubleBookingFails() = runTest {
        val winchRepo = InMemoryWinchRepository()
        val req1 = WinchRequest(
            id = "winch-1",
            customerId = "cust-1",
            pickupLocation = ShipmentLocation("p1", GeoPoint(30.0, 31.0, "A")),
            dropoffLocation = null,
            status = WinchStatus.PENDING_BIDS,
            createdAtEpochMs = System.currentTimeMillis(),
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        winchRepo.createRequest(req1)
        val now = System.currentTimeMillis()
        val bid1 = WinchBid("wbid-1", "winch-1", "driver-a", Money(100, "EGP"), now)
        val bid2 = WinchBid("wbid-2", "winch-1", "driver-b", Money(90, "EGP"), now)
        assertTrue(winchRepo.placeBid(bid1).isSuccess)

        val duplicate = winchRepo.placeBid(
            WinchBid("wbid-dup", "winch-1", "driver-a", Money(80, "EGP"), now),
        )
        assertTrue(duplicate.isFailure)
        assertTrue(duplicate.exceptionOrNull() is IllegalStateException)

        assertTrue(winchRepo.placeBid(bid2).isSuccess)

        val res1 = winchRepo.acceptBid("winch-1", bid1.id)
        assertTrue(res1.isSuccess)

        val res2 = winchRepo.acceptBid("winch-1", bid2.id)
        assertTrue(res2.isFailure)
        assertTrue(res2.exceptionOrNull() is IllegalStateException)
    }
}
