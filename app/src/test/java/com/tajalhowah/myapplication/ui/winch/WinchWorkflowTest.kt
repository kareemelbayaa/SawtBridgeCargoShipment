package com.tajalhowah.myapplication.ui.winch

import androidx.lifecycle.SavedStateHandle
import com.tajalhowah.myapplication.data.location.GeoMath
import com.tajalhowah.myapplication.data.repository.InMemoryWinchRepository
import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.BidStatus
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))

        val winchViewModel = WinchAvailableViewModel(repository, FakeAuthRepository(winchDriverSession()))
        assertEquals(listOf("winch-1"), winchViewModel.requests.first().map { it.request.id })

        val cargoViewModel = WinchAvailableViewModel(repository, FakeAuthRepository(cargoDriverSession()))
        assertTrue(cargoViewModel.requests.first().isEmpty())
    }

    @Test
    fun `decline hides request only for the declining driver`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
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
        val repository = InMemoryWinchRepository(backgroundScope)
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
        assertEquals(BidStatus.PENDING, bids.single().status)
        assertEquals(bids.single().createdAtEpochMs, bids.single().updatedAtEpochMs)

        val ownBid = repository.observeDriverBidForRequest("winch-1", "driver-winch-demo").first()
        assertEquals(bids.single(), ownBid)
        assertEquals(bids.single(), viewModel.requests.first().single().myBid)

        viewModel.placeBid("winch-1", 300.0)
        assertEquals(1, repository.observeBidsForRequest("winch-1").first().size)
        assertEquals(Money.ofMajor(350.0), repository.observeBidsForRequest("winch-1").first().single().amount)
        assertTrue(viewModel.bidFailed.value)

        viewModel.placeBid("winch-1", 0.0)
        assertEquals(1, repository.observeBidsForRequest("winch-1").first().size)
    }

    @Test
    fun `customer can reject bid accept another and cancel pending request`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        val bid1 = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        val bid2 = WinchBid("bid-2", "winch-1", "driver-b", Money.ofMajor(350.0), 3L)
        val bid3 = WinchBid("bid-3", "winch-1", "driver-c", Money.ofMajor(360.0), 4L)
        repository.placeBid(bid1)
        repository.placeBid(bid2)
        repository.placeBid(bid3)

        assertTrue(repository.rejectBid("winch-1", bid2.id).isSuccess)
        assertEquals(WinchStatus.PENDING_BIDS, repository.observeRequest("winch-1").first()?.status)
        val afterReject = repository.observeBidsForRequest("winch-1").first()
        assertEquals(3, afterReject.size)
        val rejected = afterReject.first { it.id == bid2.id }
        assertEquals(BidStatus.REJECTED, rejected.status)
        assertTrue(rejected.updatedAtEpochMs > rejected.createdAtEpochMs)
        assertEquals(BidStatus.PENDING, afterReject.first { it.id == bid1.id }.status)
        assertEquals(BidStatus.PENDING, afterReject.first { it.id == bid3.id }.status)

        val accepted = repository.acceptBid("winch-1", bid1.id).getOrThrow()
        assertEquals(WinchStatus.ACCEPTED, accepted.status)
        assertEquals(bid1.id, accepted.acceptedBidId)
        assertEquals("driver-a", accepted.assignedDriverId)
        assertEquals(bid1.amount, accepted.finalPrice)

        val finalBids = repository.observeBidsForRequest("winch-1").first().associateBy { it.id }
        assertEquals(3, finalBids.size)
        assertEquals(BidStatus.ACCEPTED, finalBids[bid1.id]?.status)
        assertEquals(BidStatus.REJECTED, finalBids[bid2.id]?.status)
        assertEquals(BidStatus.REJECTED, finalBids[bid3.id]?.status)
        assertTrue(finalBids[bid1.id]!!.updatedAtEpochMs > finalBids[bid1.id]!!.createdAtEpochMs)
        assertTrue(finalBids[bid3.id]!!.updatedAtEpochMs > finalBids[bid3.id]!!.createdAtEpochMs)

        val cancelled = repository.cancelRequest("winch-1").getOrThrow()
        assertEquals(WinchStatus.CANCELLED, cancelled.status)
    }

    @Test
    fun `duplicate bid is blocked while pending and after rejection`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        val bid = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        assertTrue(repository.placeBid(bid).isSuccess)

        val duplicatePending = repository.placeBid(
            WinchBid("bid-dup-pending", "winch-1", "driver-a", Money.ofMajor(390.0), 3L),
        )
        assertTrue(duplicatePending.isFailure)
        assertTrue(duplicatePending.exceptionOrNull() is IllegalStateException)

        assertTrue(repository.rejectBid("winch-1", bid.id).isSuccess)
        val rejected = repository.observeBidsForRequest("winch-1").first().single()
        assertEquals(BidStatus.REJECTED, rejected.status)
        assertEquals(WinchStatus.PENDING_BIDS, repository.observeRequest("winch-1").first()?.status)

        val duplicateAfterReject = repository.placeBid(
            WinchBid("bid-again", "winch-1", "driver-a", Money.ofMajor(380.0), 4L),
        )
        assertTrue(duplicateAfterReject.isFailure)
        assertTrue(duplicateAfterReject.exceptionOrNull() is IllegalStateException)
        assertEquals(1, repository.observeBidsForRequest("winch-1").first().size)

        val otherDriverBid = WinchBid("bid-2", "winch-1", "driver-b", Money.ofMajor(370.0), 5L)
        assertTrue(repository.placeBid(otherDriverBid).isSuccess)
        assertEquals(2, repository.observeBidsForRequest("winch-1").first().size)
    }

    @Test
    fun `incoming pending bids only include live offers for customer pending requests`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        val rejectedBid = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        val pendingBid = WinchBid("bid-2", "winch-1", "driver-b", Money.ofMajor(350.0), 3L)
        repository.placeBid(rejectedBid)
        repository.placeBid(pendingBid)
        repository.rejectBid("winch-1", rejectedBid.id)

        val offers = repository.observeIncomingPendingBids("cust-1").first()
        assertEquals(listOf(pendingBid.id), offers.map { it.bid.id })
        assertEquals("winch-1", offers.single().request.id)
        assertTrue(repository.observeIncomingPendingBids("other-customer").first().isEmpty())
    }

    @Test
    fun `customer can cancel accepted request but not completed one`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        val bid = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        repository.placeBid(bid)
        repository.acceptBid("winch-1", bid.id)

        val cancelledAccepted = repository.cancelRequest("winch-1").getOrThrow()
        assertEquals(WinchStatus.CANCELLED, cancelledAccepted.status)

        repository.createRequest(pendingWinchRequest("winch-2"))
        val bid2 = WinchBid("bid-2", "winch-2", "driver-b", Money.ofMajor(300.0), 3L)
        assertTrue(repository.placeBid(bid2).isSuccess)
        assertTrue(repository.acceptBid("winch-2", bid2.id).isSuccess)
        assertTrue(repository.updateStatus("winch-2", WinchStatus.IN_TRANSIT).isSuccess)
        assertTrue(repository.updateStatus("winch-2", WinchStatus.RESCUED).isSuccess)
        assertTrue(repository.updateStatus("winch-2", WinchStatus.COMPLETED).isSuccess)
        assertTrue(repository.cancelRequest("winch-2").isFailure)
    }

    @Test
    fun `forward status transitions include rescued and invalid jumps are rejected`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        val bid = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        repository.placeBid(bid)
        repository.acceptBid("winch-1", bid.id)

        assertTrue(repository.updateStatus("winch-1", WinchStatus.RESCUED).isFailure)
        assertTrue(repository.updateStatus("winch-1", WinchStatus.COMPLETED).isFailure)

        val inTransit = repository.updateStatus("winch-1", WinchStatus.IN_TRANSIT).getOrThrow()
        assertEquals(WinchStatus.IN_TRANSIT, inTransit.status)
        assertTrue(inTransit.updatedAtEpochMs > 0L)

        val rescued = repository.updateStatus("winch-1", WinchStatus.RESCUED).getOrThrow()
        assertEquals(WinchStatus.RESCUED, rescued.status)

        val completed = repository.updateStatus("winch-1", WinchStatus.COMPLETED).getOrThrow()
        assertEquals(WinchStatus.COMPLETED, completed.status)

        assertTrue(repository.updateStatus("winch-1", WinchStatus.IN_TRANSIT).isFailure)
    }

    @Test
    fun `rescued request still blocks driver from accepting another winch`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        repository.createRequest(pendingWinchRequest("winch-2"))
        val firstBid = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        val secondBid = WinchBid("bid-2", "winch-2", "driver-a", Money.ofMajor(350.0), 3L)
        assertTrue(repository.placeBid(firstBid).isSuccess)
        assertTrue(repository.placeBid(secondBid).isSuccess)
        assertTrue(repository.acceptBid("winch-1", firstBid.id).isSuccess)
        assertTrue(repository.updateStatus("winch-1", WinchStatus.IN_TRANSIT).isSuccess)
        assertTrue(repository.updateStatus("winch-1", WinchStatus.RESCUED).isSuccess)

        val secondAccept = repository.acceptBid("winch-2", secondBid.id)
        assertTrue(secondAccept.isFailure)
        assertTrue(secondAccept.exceptionOrNull() is IllegalStateException)

        val thirdBidResult = repository.placeBid(
            WinchBid("bid-3", "winch-2", "driver-a", Money.ofMajor(340.0), 4L),
        )
        assertTrue(thirdBidResult.isFailure)
        assertTrue(thirdBidResult.exceptionOrNull() is IllegalStateException)
    }

    @Test
    fun `busy winch driver cannot place a new bid while accepted in transit or rescued`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        val firstBid = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        assertTrue(repository.placeBid(firstBid).isSuccess)
        assertTrue(repository.acceptBid("winch-1", firstBid.id).isSuccess)
        repository.createRequest(pendingWinchRequest("winch-2"))

        val acceptedBlocked = repository.placeBid(
            WinchBid("bid-2", "winch-2", "driver-a", Money.ofMajor(390.0), 3L),
        )
        assertTrue(acceptedBlocked.isFailure)
        assertTrue(acceptedBlocked.exceptionOrNull() is IllegalStateException)

        assertTrue(repository.updateStatus("winch-1", WinchStatus.IN_TRANSIT).isSuccess)
        val inTransitBlocked = repository.placeBid(
            WinchBid("bid-3", "winch-2", "driver-a", Money.ofMajor(380.0), 4L),
        )
        assertTrue(inTransitBlocked.isFailure)
        assertTrue(inTransitBlocked.exceptionOrNull() is IllegalStateException)

        assertTrue(repository.updateStatus("winch-1", WinchStatus.RESCUED).isSuccess)
        val rescuedBlocked = repository.placeBid(
            WinchBid("bid-4", "winch-2", "driver-a", Money.ofMajor(370.0), 5L),
        )
        assertTrue(rescuedBlocked.isFailure)
        assertTrue(rescuedBlocked.exceptionOrNull() is IllegalStateException)

        assertTrue(
            repository.placeBid(
                WinchBid("bid-other", "winch-2", "driver-b", Money.ofMajor(360.0), 6L),
            ).isSuccess,
        )

        assertTrue(repository.updateStatus("winch-1", WinchStatus.COMPLETED).isSuccess)
        assertTrue(
            repository.placeBid(
                WinchBid("bid-5", "winch-2", "driver-a", Money.ofMajor(350.0), 7L),
            ).isSuccess,
        )
    }

    @Test
    fun `simulated winch movement interpolates smoothly to pickup and dropoff`() {
        val pickup = GeoPoint(30.0444, 31.2357)
        val start = WinchSimulation.approachStart(pickup)
        val offsetKm = GeoMath.distanceKm(start, pickup)
        assertEquals(1.5, offsetKm, 0.05)

        val approachPath = WinchSimulation.approachPath(pickup)
        assertTrue(approachPath.size in 8..10)
        assertEquals(pickup.latitude, approachPath.last().latitude, 0.000001)
        assertEquals(pickup.longitude, approachPath.last().longitude, 0.000001)
        var previousDistance = offsetKm
        for (point in approachPath) {
            val distance = GeoMath.distanceKm(point, pickup)
            assertTrue(distance < previousDistance)
            previousDistance = distance
        }

        val dropoff = GeoPoint(30.0626, 31.2497)
        val dropoffPath = WinchSimulation.path(pickup, dropoff)
        assertTrue(dropoffPath.size in 8..10)
        assertEquals(dropoff.latitude, dropoffPath.last().latitude, 0.000001)
        assertEquals(dropoff.longitude, dropoffPath.last().longitude, 0.000001)
        assertTrue(GeoMath.distanceKm(pickup, dropoffPath.first()) < GeoMath.distanceKm(pickup, dropoff))
    }

    @Test
    fun `repository simulation moves shared driver location to pickup then dropoff`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        val bid = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        repository.placeBid(bid)
        repository.acceptBid("winch-1", bid.id)

        val pickup = GeoPoint(30.0, 31.0, "Cairo")
        val dropoff = GeoPoint(31.0, 30.0, "Alexandria")
        val approachStart = WinchSimulation.approachStart(pickup)

        val inTransit = repository.updateStatus("winch-1", WinchStatus.IN_TRANSIT).getOrThrow()
        runCurrent()
        val initialLocation = inTransit.driverCurrentLocation?.point
        assertEquals(approachStart.latitude, initialLocation?.latitude ?: Double.NaN, 1e-6)
        assertEquals(approachStart.longitude, initialLocation?.longitude ?: Double.NaN, 1e-6)

        advanceTimeBy(WinchSimulation.STEP_DELAY_MS)
        runCurrent()
        val afterFirstTick = repository.observeRequest("winch-1").first()!!.driverCurrentLocation!!.point
        assertTrue(GeoMath.distanceKm(approachStart, afterFirstTick) > 0.0)
        assertTrue(GeoMath.distanceKm(afterFirstTick, pickup) < GeoMath.distanceKm(approachStart, pickup))

        // Re-observing the request (as a reopened tracking screen would) keeps the live truck position.
        val observedAgain = repository.observeRequest("winch-1").first()!!.driverCurrentLocation!!.point
        assertEquals(afterFirstTick.latitude, observedAgain.latitude, 1e-6)
        assertEquals(afterFirstTick.longitude, observedAgain.longitude, 1e-6)

        advanceTimeBy(WinchSimulation.STEP_DELAY_MS * WinchSimulation.DEFAULT_STEPS.toLong())
        runCurrent()
        val atPickup = repository.observeRequest("winch-1").first()!!.driverCurrentLocation!!.point
        assertEquals(pickup.latitude, atPickup.latitude, 1e-6)
        assertEquals(pickup.longitude, atPickup.longitude, 1e-6)

        val rescued = repository.updateStatus("winch-1", WinchStatus.RESCUED).getOrThrow()
        runCurrent()
        val atPickupSnap = rescued.driverCurrentLocation?.point
        assertEquals(pickup.latitude, atPickupSnap?.latitude ?: Double.NaN, 1e-6)
        assertEquals(pickup.longitude, atPickupSnap?.longitude ?: Double.NaN, 1e-6)

        advanceTimeBy(WinchSimulation.STEP_DELAY_MS * WinchSimulation.DEFAULT_STEPS.toLong())
        runCurrent()
        val atDropoff = repository.observeRequest("winch-1").first()!!.driverCurrentLocation!!.point
        assertEquals(dropoff.latitude, atDropoff.latitude, 1e-6)
        assertEquals(dropoff.longitude, atDropoff.longitude, 1e-6)

        repository.updateStatus("winch-1", WinchStatus.COMPLETED)
        advanceTimeBy(WinchSimulation.STEP_DELAY_MS * 3)
        runCurrent()
        val completed = repository.observeRequest("winch-1").first()!!
        assertEquals(WinchStatus.COMPLETED, completed.status)
        assertEquals(dropoff.latitude, completed.driverCurrentLocation!!.point.latitude, 1e-6)
        assertEquals(dropoff.longitude, completed.driverCurrentLocation!!.point.longitude, 1e-6)
    }

    @Test
    fun `rescued cancels an in flight approach and snaps the truck to pickup`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        val bid = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        repository.placeBid(bid)
        repository.acceptBid("winch-1", bid.id)
        repository.updateStatus("winch-1", WinchStatus.IN_TRANSIT)
        runCurrent()

        advanceTimeBy(WinchSimulation.STEP_DELAY_MS)
        runCurrent()
        val midApproach = repository.observeRequest("winch-1").first()!!.driverCurrentLocation!!.point
        val pickup = GeoPoint(30.0, 31.0, "Cairo")
        assertTrue(GeoMath.distanceKm(midApproach, pickup) > 0.01)

        val rescued = repository.updateStatus("winch-1", WinchStatus.RESCUED).getOrThrow()
        runCurrent()
        assertEquals(pickup.latitude, rescued.driverCurrentLocation?.point?.latitude ?: Double.NaN, 1e-6)
        assertEquals(pickup.longitude, rescued.driverCurrentLocation?.point?.longitude ?: Double.NaN, 1e-6)

        advanceTimeBy(WinchSimulation.STEP_DELAY_MS)
        runCurrent()
        val towardDropoff = repository.observeRequest("winch-1").first()!!.driverCurrentLocation!!.point
        val dropoff = GeoPoint(31.0, 30.0, "Alexandria")
        assertTrue(GeoMath.distanceKm(pickup, towardDropoff) > 0.0)
        assertTrue(GeoMath.distanceKm(towardDropoff, dropoff) < GeoMath.distanceKm(pickup, dropoff))
    }

    @Test
    fun `customer offers view model clears rejected and accepted offers live`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        val bid1 = WinchBid("bid-1", "winch-1", "driver-a", Money.ofMajor(400.0), 2L)
        val bid2 = WinchBid("bid-2", "winch-1", "driver-b", Money.ofMajor(350.0), 3L)
        repository.placeBid(bid1)
        repository.placeBid(bid2)
        val customerSession = AuthSession(
            user = User(id = "cust-1", name = "Customer", role = UserRole.CUSTOMER, createdAtEpochMs = 1L),
            accessToken = "token",
        )
        val viewModel = CustomerWinchOffersViewModel(repository, FakeAuthRepository(customerSession))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect {}
        }
        runCurrent()
        assertEquals(bid1.id, viewModel.state.value.offer?.bid?.id)

        viewModel.reject("winch-1", bid1.id)
        runCurrent()
        assertFalse(viewModel.state.value.actionFailed)
        assertEquals(bid2.id, viewModel.state.value.offer?.bid?.id)

        viewModel.accept("winch-1", bid2.id)
        runCurrent()
        assertFalse(viewModel.state.value.actionFailed)
        assertNull(viewModel.state.value.offer)
        assertEquals(WinchStatus.ACCEPTED, repository.observeRequest("winch-1").first()?.status)
    }

    @Test
    fun `driver view model reports failed status updates and emits completion on success`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        val bid = WinchBid("bid-1", "winch-1", "driver-winch-demo", Money.ofMajor(400.0), 2L)
        repository.placeBid(bid)
        repository.acceptBid("winch-1", bid.id)

        val viewModel = WinchDriverViewModel(repository, FakeAuthRepository(winchDriverSession()))
        var completedId: String? = null
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.completedRequestId.collect { completedId = it }
        }
        runCurrent()

        viewModel.complete("winch-1")
        runCurrent()
        assertTrue(viewModel.actionFailed.value)
        assertFalse(viewModel.isMutating.value)
        assertEquals(WinchStatus.ACCEPTED, repository.observeRequest("winch-1").first()?.status)

        viewModel.start("winch-1")
        runCurrent()
        assertFalse(viewModel.actionFailed.value)
        assertEquals(WinchStatus.IN_TRANSIT, repository.observeRequest("winch-1").first()?.status)

        viewModel.markRescued("winch-1")
        runCurrent()
        assertFalse(viewModel.actionFailed.value)
        assertEquals(WinchStatus.RESCUED, repository.observeRequest("winch-1").first()?.status)

        viewModel.complete("winch-1")
        runCurrent()
        assertFalse(viewModel.actionFailed.value)
        assertEquals(WinchStatus.COMPLETED, repository.observeRequest("winch-1").first()?.status)
        assertEquals("winch-1", completedId)
    }

    @Test
    fun `tracking view model advances status from latest request and surfaces failures`() = runTest {
        val repository = InMemoryWinchRepository(backgroundScope)
        repository.createRequest(pendingWinchRequest("winch-1"))
        val bid = WinchBid("bid-1", "winch-1", "driver-winch-demo", Money.ofMajor(400.0), 2L)
        repository.placeBid(bid)
        repository.acceptBid("winch-1", bid.id)

        val driverTracking = WinchTrackingViewModel(
            SavedStateHandle(mapOf("requestId" to "winch-1")),
            repository,
            FakeAuthRepository(winchDriverSession()),
        )
        driverTracking.startTrip()
        assertEquals(WinchStatus.IN_TRANSIT, repository.observeRequest("winch-1").first()?.status)
        driverTracking.markRescued()
        assertEquals(WinchStatus.RESCUED, repository.observeRequest("winch-1").first()?.status)
        driverTracking.completeTrip()
        assertEquals(WinchStatus.COMPLETED, repository.observeRequest("winch-1").first()?.status)

        repository.createRequest(pendingWinchRequest("winch-2"))
        val otherBid = WinchBid("bid-2", "winch-2", "driver-other", Money.ofMajor(300.0), 3L)
        repository.placeBid(otherBid)
        repository.acceptBid("winch-2", otherBid.id)
        val customerSession = AuthSession(
            user = User(id = "cust-1", name = "Customer", role = UserRole.CUSTOMER, createdAtEpochMs = 1L),
            accessToken = "token",
        )
        val customerTracking = WinchTrackingViewModel(
            SavedStateHandle(mapOf("requestId" to "winch-2")),
            repository,
            FakeAuthRepository(customerSession),
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            customerTracking.state.collect {}
        }
        runCurrent()

        customerTracking.startTrip()
        runCurrent()
        assertTrue(customerTracking.state.value.actionFailed)
        assertEquals(WinchStatus.ACCEPTED, repository.observeRequest("winch-2").first()?.status)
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
