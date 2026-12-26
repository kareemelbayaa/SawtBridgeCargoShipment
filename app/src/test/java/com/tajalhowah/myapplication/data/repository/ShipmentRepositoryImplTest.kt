package com.tajalhowah.myapplication.data.repository

import com.tajalhowah.myapplication.data.remote.datasource.InMemoryBidDataSource
import com.tajalhowah.myapplication.data.remote.datasource.InMemoryShipmentDataSource
import com.tajalhowah.myapplication.data.remote.datasource.BidRemoteDataSource
import com.tajalhowah.myapplication.data.remote.dto.BidDto
import com.tajalhowah.myapplication.data.remote.dto.GeoPointDto
import com.tajalhowah.myapplication.data.remote.dto.MoneyDto
import com.tajalhowah.myapplication.data.remote.dto.ShipmentDto
import com.tajalhowah.myapplication.data.remote.dto.ShipmentLocationDto
import com.tajalhowah.myapplication.data.remote.mapper.toDomain
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShipmentRepositoryImplTest {

    private fun newStore() = InMemoryShipmentDataSource()

    private fun shipmentDto(id: String = "ship-1") = ShipmentDto(
        id = id,
        customerId = "cust-1",
        status = "PENDING_BIDS",
        cargoDescription = "بضائع",
        pickupLocation = ShipmentLocationDto(id = "p1", point = GeoPointDto(30.0, 31.0)),
        dropoffLocation = ShipmentLocationDto(id = "d1", point = GeoPointDto(31.0, 30.0)),
        createdAtEpochMs = 1_000L,
        updatedAtEpochMs = 1_000L,
    )

    @Test
    fun `observe my shipments emits mapped domain models`() = runTest {
        val store = newStore()
        val repo = ShipmentRepositoryImpl(store)
        store.createShipment(shipmentDto("ship-1"))
        val list = repo.observeMyShipments("cust-1").first()
        assertTrue(list.any { it.id == "ship-1" })
        assertEquals(ShipmentStatus.PENDING_BIDS, list.first { it.id == "ship-1" }.status)
    }

    @Test
    fun `create then get shipment round trip`() = runTest {
        val store = newStore()
        val repo = ShipmentRepositoryImpl(store)
        val dto = shipmentDto("ship-9")
        store.createShipment(dto)
        val result = repo.getShipment("ship-9")
        assertTrue(result.isSuccess)
        assertEquals("ship-9", result.getOrThrow().id)
    }

    @Test
    fun `get missing shipment returns failure`() = runTest {
        val repo = ShipmentRepositoryImpl(newStore())
        val result = repo.getShipment("does-not-exist")
        assertTrue(result.isFailure)
    }

    @Test
    fun `observe driver shipments passes driver filter to remote source`() = runTest {
        val repo = ShipmentRepositoryImpl(newStore())

        val shipments = repo.observeDriverShipments("driver-demo").first()

        assertTrue(shipments.isNotEmpty())
        assertTrue(shipments.all { it.assignedDriverId == "driver-demo" })
    }

    @Test
    fun `observe bids propagates remote failures`() = runTest {
        val remote = object : BidRemoteDataSource {
            override fun observeBidsForShipment(shipmentId: String) = flow<List<BidDto>> {
                throw IOException("network unavailable")
            }

            override fun observeBid(bidId: String) = flowOf(null)
            override suspend fun getBid(bidId: String): BidDto = error("Not used")
            override suspend fun placeBid(bid: BidDto): BidDto = error("Not used")
            override suspend fun withdrawBid(bidId: String): BidDto = error("Not used")
            override suspend fun rejectBid(bidId: String): BidDto = error("Not used")
        }

        val failure = runCatching { BidRepositoryImpl(remote).observeBidsForShipment("ship-1").first() }
            .exceptionOrNull()

        assertTrue(failure is IOException)
    }

    @Test
    fun `accept bid updates shipment and bid status`() = runTest {
        val store = newStore()
        val shipmentRepo = ShipmentRepositoryImpl(store)
        val bidRepo = BidRepositoryImpl(InMemoryBidDataSource(store))
        store.createShipment(shipmentDto("ship-1"))
        val bidDto = BidDto(
            id = "bid-1",
            shipmentId = "ship-1",
            driverId = "driver-1",
            amount = MoneyDto(minorUnits = 300_000, currencyCode = "EGP"),
            createdAtEpochMs = 1_000L,
            updatedAtEpochMs = 1_000L,
        )
        val placed = bidRepo.placeBid(bidDto.toDomainForTest())
        assertTrue(placed.isSuccess)
        val accepted = shipmentRepo.acceptBid("ship-1", "bid-1")
        assertTrue(accepted.isSuccess)
        val shipment = accepted.getOrThrow()
        assertEquals(ShipmentStatus.ACCEPTED, shipment.status)
        assertEquals("bid-1", shipment.acceptedBidId)
        assertEquals(Money(minorUnits = 300_000, currencyCode = "EGP"), shipment.finalPrice)
        val bids = bidRepo.observeBidsForShipment("ship-1").first()
        assertEquals(com.tajalhowah.myapplication.domain.model.BidStatus.ACCEPTED, bids.first().status)
    }

    private fun BidDto.toDomainForTest(): com.tajalhowah.myapplication.domain.model.Bid = toDomain()
}
