package com.tajalhowah.myapplication.ui.winch

import com.tajalhowah.myapplication.data.repository.InMemoryWinchRepository
import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.DriverProfile
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.User
import com.tajalhowah.myapplication.domain.model.UserRole
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.model.WinchBid
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import com.tajalhowah.myapplication.ui.driver.DriverAvailableViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WinchWorkflowTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `winch driver sees no cargo shipments while cargo driver sees them`() = runTest {
        val shipments = FakeShipmentRepository(listOf(pendingShipment("s1")))

        val winchViewModel = DriverAvailableViewModel(shipments, FakeAuthRepository(winchDriverSession()))
        assertTrue(winchViewModel.state.value.shipments.isEmpty())

        val cargoViewModel = DriverAvailableViewModel(shipments, FakeAuthRepository(cargoDriverSession()))
        assertEquals(listOf("s1"), cargoViewModel.state.value.shipments.map { it.id })
    }

    @Test
    fun `winch feed is only visible to winch drivers`() = runTest {
        val repository = InMemoryWinchRepository()
        repository.createRequest(pendingWinchRequest("winch-1"))

        val winchViewModel = WinchAvailableViewModel(repository, FakeAuthRepository(winchDriverSession()))
        assertEquals(listOf("winch-1"), winchViewModel.requests.first().map { it.id })

        val cargoViewModel = WinchAvailableViewModel(repository, FakeAuthRepository(cargoDriverSession()))
        assertTrue(cargoViewModel.requests.first().isEmpty())
    }

    @Test
    fun `decline hides request only for the declining driver`() = runTest {
        val repository = InMemoryWinchRepository()
        repository.createRequest(pendingWinchRequest("winch-1"))

        repository.declineRequest("winch-1", "driver-winch-demo")

        assertTrue(repository.observePendingRequestsForDriver("driver-winch-demo").first().isEmpty())
        assertEquals(
            listOf("winch-1"),
            repository.observePendingRequestsForDriver("driver-other").first().map { it.id },
        )
    }

    @Test
    fun `placing a bid does not auto accept the request`() = runTest {
        val repository = InMemoryWinchRepository()
        repository.createRequest(pendingWinchRequest("winch-1"))
        val viewModel = WinchAvailableViewModel(repository, FakeAuthRepository(winchDriverSession()))

        viewModel.placeBid("winch-1", 350.0)

        val request = repository.observeRequest("winch-1").first()!!
        assertEquals(WinchStatus.PENDING_BIDS, request.status)
        assertNull(request.acceptedBidId)
        assertNull(request.assignedDriverId)
        assertNull(request.finalPrice)

        val bids = repository.observeBidsForRequest("winch-1").first()
        assertEquals(1, bids.size)
        assertEquals("driver-winch-demo", bids.single().driverId)
        assertEquals(Money.ofMajor(350.0), bids.single().amount)

        viewModel.placeBid("winch-1", 0.0)
        assertEquals(1, repository.observeBidsForRequest("winch-1").first().size)
    }

    @Test
    fun `customer can reject bid accept another and cancel pending request`() = runTest {
        val repository = InMemoryWinchRepository()
        repository.createRequest(pendingWinchRequest("winch-1"))
        val bid1 = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        val bid2 = WinchBid("bid-2", "winch-1", "driver-b", Money.ofMajor(350.0), 3L)
        repository.placeBid(bid1)
        repository.placeBid(bid2)

        assertTrue(repository.rejectBid("winch-1", bid2.id).isSuccess)
        assertEquals(listOf(bid1.id), repository.observeBidsForRequest("winch-1").first().map { it.id })

        val accepted = repository.acceptBid("winch-1", bid1.id).getOrThrow()
        assertEquals(WinchStatus.ACCEPTED, accepted.status)
        assertEquals(bid1.id, accepted.acceptedBidId)
        assertEquals("driver-a", accepted.assignedDriverId)
        assertEquals(bid1.amount, accepted.finalPrice)

        val cancelled = repository.cancelRequest("winch-1").getOrThrow()
        assertEquals(WinchStatus.CANCELLED, cancelled.status)
    }

    @Test
    fun `customer can cancel accepted request but not completed one`() = runTest {
        val repository = InMemoryWinchRepository()
        repository.createRequest(pendingWinchRequest("winch-1"))
        val bid = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        repository.placeBid(bid)
        repository.acceptBid("winch-1", bid.id)

        val cancelledAccepted = repository.cancelRequest("winch-1").getOrThrow()
        assertEquals(WinchStatus.CANCELLED, cancelledAccepted.status)

        repository.createRequest(pendingWinchRequest("winch-2"))
        repository.updateStatus("winch-2", WinchStatus.COMPLETED)
        assertTrue(repository.cancelRequest("winch-2").isFailure)
    }

    private fun pendingWinchRequest(id: String) = WinchRequest(
        id = id,
        customerId = "cust-1",
        pickupLocation = ShipmentLocation("pickup-$id", GeoPoint(30.0, 31.0, "Cairo")),
        dropoffLocation = ShipmentLocation("dropoff-$id", GeoPoint(31.0, 30.0, "Alexandria")),
        createdAtEpochMs = 1L,
        updatedAtEpochMs = 1L,
    )

    private fun pendingShipment(id: String) = Shipment(
        id = id,
        customerId = "cust-1",
        status = ShipmentStatus.PENDING_BIDS,
        cargoDescription = "Cargo",
        pickupLocation = ShipmentLocation("pickup-$id", GeoPoint(30.0, 31.0)),
        dropoffLocation = ShipmentLocation("dropoff-$id", GeoPoint(31.0, 30.0)),
        createdAtEpochMs = 1L,
        updatedAtEpochMs = 1L,
    )

    private fun winchDriverSession() = driverSession("driver-winch-demo", VehicleType.WINCH)

    private fun cargoDriverSession() = driverSession("driver-cargo", VehicleType.BOX_TRUCK)

    private fun driverSession(userId: String, vehicleType: VehicleType) = AuthSession(
        user = User(
            id = userId,
            name = "Driver",
            role = UserRole.DRIVER,
            createdAtEpochMs = 1L,
        ),
        driverProfile = DriverProfile(userId = userId, vehicleType = vehicleType),
        accessToken = "token",
    )
}

private class FakeAuthRepository(initialSession: AuthSession?) : AuthRepository {
    private val sessionFlow = MutableStateFlow(initialSession)
    override val session: Flow<AuthSession?> = sessionFlow
    override suspend fun currentUser(): User? = sessionFlow.value?.user
    override suspend fun loginWithPhone(phone: String, password: String): Result<AuthSession> =
        Result.failure(UnsupportedOperationException())
    override suspend fun register(
        name: String,
        phone: String,
        password: String,
        isDriver: Boolean,
        vehicleType: VehicleType?,
        vehiclePlate: String?,
    ): Result<AuthSession> = Result.failure(UnsupportedOperationException())
    override suspend fun logout() = Unit
    override suspend fun updateDriverProfile(profile: DriverProfile): Result<DriverProfile> =
        Result.failure(UnsupportedOperationException())
    override suspend fun setDriverAvailable(available: Boolean): Result<Unit> =
        Result.failure(UnsupportedOperationException())
}

private class FakeShipmentRepository(
    private val shipments: List<Shipment>,
) : ShipmentRepository {
    override fun observeShipment(shipmentId: String): Flow<Shipment?> =
        flowOf(shipments.firstOrNull { it.id == shipmentId })
    override fun observeMyShipments(customerId: String): Flow<List<Shipment>> = flowOf(emptyList())
    override fun observeShipmentsByStatus(status: ShipmentStatus): Flow<List<Shipment>> = flowOf(emptyList())
    override fun observeDriverShipments(driverId: String): Flow<List<Shipment>> = flowOf(emptyList())
    override fun observeAllShipments(): Flow<List<Shipment>> = flowOf(shipments)
    override suspend fun getShipment(shipmentId: String): Result<Shipment> =
        Result.failure(UnsupportedOperationException())
    override suspend fun createShipment(shipment: Shipment): Result<Shipment> =
        Result.failure(UnsupportedOperationException())
    override suspend fun updateShipmentStatus(
        shipmentId: String,
        status: ShipmentStatus,
    ): Result<Shipment> = Result.failure(UnsupportedOperationException())
    override suspend fun cancelShipment(
        shipmentId: String,
        reason: String?,
    ): Result<Shipment> = Result.failure(UnsupportedOperationException())
    override suspend fun acceptBid(shipmentId: String, bidId: String): Result<Shipment> =
        Result.failure(UnsupportedOperationException())
    override suspend fun updateDriverLocation(
        shipmentId: String,
        location: DriverLocation,
    ): Result<Unit> = Result.failure(UnsupportedOperationException())
    override suspend fun completeShipment(shipmentId: String): Result<Shipment> =
        Result.failure(UnsupportedOperationException())
}
