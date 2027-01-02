package com.tajalhowah.myapplication.ui.details

import com.tajalhowah.myapplication.domain.model.*
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.BidRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CustomerCargoOffersViewModelTest {

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `viewModel observes pending bids for customer shipments and exposes top offer`() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))

        val customer = User(
            id = "cust-1",
            name = "Test Customer",
            phone = "01012345678",
            role = UserRole.CUSTOMER,
            createdAtEpochMs = 1L,
        )
        val authSession = AuthSession(user = customer, accessToken = "token")
        val authRepository = object : AuthRepository {
            override val session = MutableStateFlow<AuthSession?>(authSession)
            override suspend fun currentUser(): User? = customer
            override suspend fun loginWithPhone(phone: String, password: String) = Result.success(authSession)
            override suspend fun register(
                name: String,
                phone: String,
                password: String,
                isDriver: Boolean,
                vehicleType: VehicleType?,
                vehiclePlate: String?,
            ) = Result.success(authSession)
            override suspend fun logout() {}
            override suspend fun updateDriverProfile(profile: DriverProfile) = Result.success(profile)
            override suspend fun setDriverAvailable(available: Boolean) = Result.success(Unit)
        }

        val shipment = Shipment(
            id = "ship-1",
            customerId = "cust-1",
            status = ShipmentStatus.PENDING_BIDS,
            cargoDescription = "Furniture",
            pickupLocation = ShipmentLocation("Cairo", GeoPoint(30.0, 31.0)),
            dropoffLocation = ShipmentLocation("Giza", GeoPoint(31.0, 30.0)),
            createdAtEpochMs = 100L,
            updatedAtEpochMs = 100L,
        )

        val bid = Bid(
            id = "bid-1",
            shipmentId = "ship-1",
            driverId = "driver-1",
            amount = Money(50000),
            status = BidStatus.PENDING,
            createdAtEpochMs = 200L,
            updatedAtEpochMs = 200L,
            driverName = "Driver Ahmed",
            driverRating = 4.9f,
        )

        val shipmentRepo = object : ShipmentRepository {
            override fun observeShipment(shipmentId: String) = flowOf(shipment)
            override fun observeMyShipments(customerId: String) = flowOf(listOf(shipment))
            override fun observeShipmentsByStatus(status: ShipmentStatus): Flow<List<Shipment>> = flowOf(emptyList())
            override fun observeDriverShipments(driverId: String): Flow<List<Shipment>> = flowOf(emptyList())
            override fun observeAllShipments(): Flow<List<Shipment>> = flowOf(emptyList())
            override suspend fun getShipment(shipmentId: String) = Result.success(shipment)
            override suspend fun createShipment(shipment: Shipment) = Result.success(shipment)
            override suspend fun updateShipmentStatus(shipmentId: String, status: ShipmentStatus) = Result.success(shipment)
            override suspend fun cancelShipment(shipmentId: String, reason: String?) = Result.success(shipment)
            override suspend fun acceptBid(shipmentId: String, bidId: String) = Result.success(shipment)
            override suspend fun updateDriverLocation(shipmentId: String, location: DriverLocation) = Result.success(Unit)
            override suspend fun completeShipment(shipmentId: String) = Result.success(shipment)
        }

        val bidRepo = object : BidRepository {
            override fun observeBidsForShipment(shipmentId: String) = flowOf(listOf(bid))
            override fun observeBid(bidId: String) = flowOf(bid)
            override suspend fun getBid(bidId: String) = Result.success(bid)
            override suspend fun placeBid(bid: Bid) = Result.success(bid)
            override suspend fun withdrawBid(bidId: String) = Result.success(bid)
            override suspend fun rejectBid(bidId: String) = Result.success(bid)
        }

        val viewModel = CustomerCargoOffersViewModel(shipmentRepo, bidRepo, authRepository)
        val state = viewModel.state.first { it.offer != null }

        assertNotNull(state.offer)
        assertEquals("ship-1", state.offer?.shipment?.id)
        assertEquals("bid-1", state.offer?.bid?.id)
        assertEquals("Driver Ahmed", state.offer?.bid?.driverName)
    }
}
