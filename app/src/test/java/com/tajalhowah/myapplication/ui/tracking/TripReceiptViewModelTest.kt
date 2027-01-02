package com.tajalhowah.myapplication.ui.tracking

import androidx.lifecycle.SavedStateHandle
import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.BidStatus
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.IncomingWinchOffer
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.WinchBid
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.domain.repository.BidRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import com.tajalhowah.myapplication.domain.repository.WinchRepository
import com.tajalhowah.myapplication.domain.usecase.TrackShipmentUseCase
import kotlin.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class TripReceiptViewModelTest {

    private fun shipmentWithPrice(finalPrice: Money?) = Shipment(
        id = "shipment-1",
        customerId = "customer-1",
        status = ShipmentStatus.COMPLETED,
        cargoDescription = "Cargo",
        pickupLocation = ShipmentLocation("pickup", GeoPoint(30.0, 31.0)),
        dropoffLocation = ShipmentLocation("dropoff", GeoPoint(31.0, 30.0)),
        finalPrice = finalPrice,
        createdAtEpochMs = 1L,
        updatedAtEpochMs = 1L,
    )

    private fun winchRequestWithPrice(finalPrice: Money?) = WinchRequest(
        id = "request-1",
        customerId = "customer-1",
        pickupLocation = ShipmentLocation("pickup", GeoPoint(30.0, 31.0)),
        dropoffLocation = ShipmentLocation("dropoff", GeoPoint(31.0, 30.0)),
        status = WinchStatus.COMPLETED,
        finalPrice = finalPrice,
        createdAtEpochMs = 1L,
        updatedAtEpochMs = 1L,
    )

    @Test
    fun `shipmentId loads finalPrice from shipment`() = runTest {
        val price = Money(125_050)
        val shipment = shipmentWithPrice(price)
        val viewModel = TripReceiptViewModel(
            SavedStateHandle(mapOf("shipmentId" to "shipment-1")),
            TrackShipmentUseCase(fakeShipmentRepo(flowOf<Shipment?>(shipment))),
            fakeWinchRepo(flowOf<WinchRequest?>(null)),
            fakeBidRepo(),
        )

        val state = viewModel.state.first { !it.isLoading }
        assertEquals(price, state.price)
        assertEquals(shipment, state.shipment)
        assertFalse(state.isLoading)
    }

    @Test
    fun `shipmentId with acceptedBidId loads acceptedBid`() = runTest {
        val shipment = shipmentWithPrice(null).copy(acceptedBidId = "bid-1")
        val bid = Bid(
            id = "bid-1",
            shipmentId = shipment.id,
            driverId = "driver-1",
            amount = Money(125_000),
            createdAtEpochMs = 1L,
            updatedAtEpochMs = 1L,
            driverRating = 4.8f,
            driverName = "Ahmed Hassan",
            driverVehiclePlate = "ABC 1234",
        )
        val viewModel = TripReceiptViewModel(
            SavedStateHandle(mapOf("shipmentId" to shipment.id)),
            TrackShipmentUseCase(fakeShipmentRepo(flowOf<Shipment?>(shipment))),
            fakeWinchRepo(flowOf<WinchRequest?>(null)),
            fakeBidRepo(bid),
        )

        val state = viewModel.state.first { !it.isLoading }
        assertEquals("Ahmed Hassan", state.acceptedBid?.driverName)
        assertEquals(4.8f, state.acceptedBid?.driverRating)
        assertEquals("ABC 1234", state.acceptedBid?.driverVehiclePlate)
    }

    @Test
    fun `requestId loads finalPrice from winch request`() = runTest {
        val price = Money(300_000)
        val request = winchRequestWithPrice(price)
        val viewModel = TripReceiptViewModel(
            SavedStateHandle(mapOf("requestId" to "request-1")),
            TrackShipmentUseCase(fakeShipmentRepo(flowOf<Shipment?>(null))),
            fakeWinchRepo(flowOf<WinchRequest?>(request)),
            fakeBidRepo(),
        )

        val state = viewModel.state.first { !it.isLoading }
        assertEquals(price, state.price)
        assertEquals(request, state.winchRequest)
        assertFalse(state.isLoading)
    }

    @Test
    fun `requestId with acceptedBidId loads acceptedWinchBid without wrapping as cargo bid`() = runTest {
        val request = winchRequestWithPrice(Money(300_000)).copy(
            acceptedBidId = "winch-bid-1",
            assignedDriverId = "driver-winch",
        )
        val winchBid = WinchBid(
            id = "winch-bid-1",
            requestId = request.id,
            driverId = "driver-winch",
            amount = Money(300_000),
            createdAtEpochMs = 2L,
            status = BidStatus.ACCEPTED,
            updatedAtEpochMs = 3L,
            driverName = "Winch Driver",
            driverRating = 4.9f,
            driverCompletedShipments = 7,
            driverVehiclePlate = "WNCH 123",
            driverPhone = "01000000003",
        )
        val viewModel = TripReceiptViewModel(
            SavedStateHandle(mapOf("requestId" to request.id)),
            TrackShipmentUseCase(fakeShipmentRepo(flowOf<Shipment?>(null))),
            fakeWinchRepo(flowOf<WinchRequest?>(request), bids = listOf(winchBid)),
            fakeBidRepo(),
        )

        val state = viewModel.state.first { !it.isLoading }
        assertNull(state.acceptedBid)
        assertEquals(winchBid, state.acceptedWinchBid)
        assertEquals("Winch Driver", state.acceptedWinchBid?.driverName)
        assertEquals(4.9f, state.acceptedWinchBid?.driverRating)
        assertEquals("WNCH 123", state.acceptedWinchBid?.driverVehiclePlate)
    }

    @Test
    fun `no ids sets loading false and price null`() = runTest {
        val viewModel = TripReceiptViewModel(
            SavedStateHandle(),
            TrackShipmentUseCase(fakeShipmentRepo(flowOf<Shipment?>(null))),
            fakeWinchRepo(flowOf<WinchRequest?>(null)),
            fakeBidRepo(),
        )

        val state = viewModel.state.first { !it.isLoading }
        assertFalse(state.isLoading)
        assertNull(state.price)
        assertNull(state.shipment)
        assertNull(state.winchRequest)
    }

    private fun fakeBidRepo(bid: Bid? = null): BidRepository =
        object : BidRepository {
            override fun observeBidsForShipment(shipmentId: String): Flow<List<Bid>> =
                flowOf(emptyList())

            override fun observeBid(bidId: String): Flow<Bid?> = flowOf(bid)

            override suspend fun getBid(bidId: String): Result<Bid> =
                if (bid != null) Result.success(bid)
                else Result.failure(IllegalStateException("not found"))

            override suspend fun placeBid(bid: Bid): Result<Bid> =
                Result.failure(IllegalStateException("not used"))

            override suspend fun withdrawBid(bidId: String): Result<Bid> =
                Result.failure(IllegalStateException("not used"))

            override suspend fun rejectBid(bidId: String): Result<Bid> =
                Result.failure(IllegalStateException("not used"))
        }

    private fun fakeShipmentRepo(flow: Flow<Shipment?>): ShipmentRepository =
        object : ShipmentRepository {
            override fun observeShipment(shipmentId: String): Flow<Shipment?> = flow
            override fun observeMyShipments(customerId: String): Flow<List<Shipment>> =
                flowOf<List<Shipment>>(emptyList())
            override fun observeShipmentsByStatus(status: ShipmentStatus): Flow<List<Shipment>> =
                flowOf<List<Shipment>>(emptyList())
            override fun observeDriverShipments(driverId: String): Flow<List<Shipment>> =
                flowOf<List<Shipment>>(emptyList())
            override fun observeAllShipments(): Flow<List<Shipment>> =
                flowOf<List<Shipment>>(emptyList())
            override suspend fun getShipment(shipmentId: String): Result<Shipment> =
                Result.failure(IllegalStateException("not used"))
            override suspend fun createShipment(shipment: Shipment): Result<Shipment> =
                Result.failure(IllegalStateException("not used"))
            override suspend fun updateShipmentStatus(
                shipmentId: String,
                status: ShipmentStatus,
            ): Result<Shipment> = Result.failure(IllegalStateException("not used"))
            override suspend fun cancelShipment(
                shipmentId: String,
                reason: String?,
            ): Result<Shipment> = Result.failure(IllegalStateException("not used"))
            override suspend fun acceptBid(shipmentId: String, bidId: String): Result<Shipment> =
                Result.failure(IllegalStateException("not used"))
            override suspend fun updateDriverLocation(
                shipmentId: String,
                location: DriverLocation,
            ): Result<Unit> = Result.failure(IllegalStateException("not used"))
            override suspend fun completeShipment(shipmentId: String): Result<Shipment> =
                Result.failure(IllegalStateException("not used"))
        }

    private fun fakeWinchRepo(
        flow: Flow<WinchRequest?>,
        bids: List<WinchBid> = emptyList(),
    ): WinchRepository =
        object : WinchRepository {
            override fun observeRequest(requestId: String): Flow<WinchRequest?> = flow
            override fun observeCustomerRequests(customerId: String): Flow<List<WinchRequest>> =
                flowOf<List<WinchRequest>>(emptyList())
            override fun observePendingRequests(): Flow<List<WinchRequest>> =
                flowOf<List<WinchRequest>>(emptyList())
            override fun observePendingRequestsForDriver(driverId: String): Flow<List<WinchRequest>> =
                flowOf<List<WinchRequest>>(emptyList())
            override fun observeDriverRequests(driverId: String): Flow<List<WinchRequest>> =
                flowOf<List<WinchRequest>>(emptyList())
            override fun observeBidsForRequest(requestId: String): Flow<List<WinchBid>> =
                flowOf(bids)
            override fun observeDriverBidForRequest(
                requestId: String,
                driverId: String,
            ): Flow<WinchBid?> = flowOf<WinchBid?>(null)
            override fun observeIncomingPendingBids(
                customerId: String,
            ): Flow<List<IncomingWinchOffer>> = flowOf<List<IncomingWinchOffer>>(emptyList())
            override suspend fun createRequest(request: WinchRequest): Result<WinchRequest> =
                Result.failure(IllegalStateException("not used"))
            override suspend fun placeBid(bid: WinchBid): Result<WinchBid> =
                Result.failure(IllegalStateException("not used"))
            override suspend fun declineRequest(
                requestId: String,
                driverId: String,
            ): Result<Unit> = Result.failure(IllegalStateException("not used"))
            override suspend fun rejectBid(
                requestId: String,
                bidId: String,
            ): Result<Unit> = Result.failure(IllegalStateException("not used"))
            override suspend fun cancelRequest(
                requestId: String,
            ): Result<WinchRequest> = Result.failure(IllegalStateException("not used"))
            override suspend fun acceptBid(
                requestId: String,
                bidId: String,
            ): Result<WinchRequest> = Result.failure(IllegalStateException("not used"))
            override suspend fun updateStatus(
                requestId: String,
                status: WinchStatus,
            ): Result<WinchRequest> = Result.failure(IllegalStateException("not used"))
            override suspend fun updateDriverLocation(
                requestId: String,
                location: DriverLocation,
            ): Result<Unit> = Result.failure(IllegalStateException("not used"))
        }
}
