package com.tajalhowah.myapplication.data.repository

import com.tajalhowah.myapplication.domain.model.BidStatus
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.IncomingWinchOffer
import com.tajalhowah.myapplication.domain.model.WinchBid
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.domain.repository.WinchRepository
import com.tajalhowah.myapplication.ui.winch.WinchSimulation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryWinchRepository(
    private val simulationScope: CoroutineScope,
) : WinchRepository {
    @Inject
    constructor() : this(CoroutineScope(SupervisorJob() + Dispatchers.Default))

    private val requests = MutableStateFlow<List<WinchRequest>>(emptyList())
    private val bids = MutableStateFlow<List<WinchBid>>(emptyList())
    private val declinedRequests = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    private val simulationJobs = ConcurrentHashMap<String, Job>()

    override fun observeRequest(requestId: String) =
        requests.map { list -> list.firstOrNull { it.id == requestId } }

    override fun observeCustomerRequests(customerId: String) =
        requests.map { list -> list.filter { it.customerId == customerId }.sortedByDescending { it.createdAtEpochMs } }

    override fun observePendingRequests() =
        requests.map { list -> list.filter { it.status == WinchStatus.PENDING_BIDS }.sortedByDescending { it.createdAtEpochMs } }

    override fun observePendingRequestsForDriver(driverId: String): Flow<List<WinchRequest>> =
        combine(requests, declinedRequests) { list, declinedMap ->
            val declined = declinedMap[driverId] ?: emptySet()
            list.filter { it.status == WinchStatus.PENDING_BIDS && it.id !in declined }
                .sortedByDescending { it.createdAtEpochMs }
        }

    override fun observeDriverRequests(driverId: String) =
        requests.map { list -> list.filter { it.assignedDriverId == driverId }.sortedByDescending { it.updatedAtEpochMs } }

    override fun observeBidsForRequest(requestId: String) =
        bids.map { list -> list.filter { it.requestId == requestId }.sortedBy { it.createdAtEpochMs } }

    override fun observeDriverBidForRequest(requestId: String, driverId: String): Flow<WinchBid?> =
        bids.map { list -> list.firstOrNull { it.requestId == requestId && it.driverId == driverId } }

    override fun observeIncomingPendingBids(customerId: String): Flow<List<IncomingWinchOffer>> =
        combine(requests, bids) { requestList, bidList ->
            val pendingRequests = requestList
                .filter { it.customerId == customerId && it.status == WinchStatus.PENDING_BIDS }
                .associateBy { it.id }
            bidList
                .filter { it.status == BidStatus.PENDING && it.requestId in pendingRequests }
                .sortedBy { it.createdAtEpochMs }
                .mapNotNull { bid ->
                    pendingRequests[bid.requestId]?.let { request -> IncomingWinchOffer(request, bid) }
                }
        }

    override suspend fun createRequest(request: WinchRequest): Result<WinchRequest> {
        requests.update { it + request }
        return Result.success(request)
    }

    override suspend fun placeBid(bid: WinchBid): Result<WinchBid> {
        val driverHasActiveWinch = requests.value.any { request ->
            request.assignedDriverId == bid.driverId &&
                request.status in setOf(WinchStatus.ACCEPTED, WinchStatus.IN_TRANSIT, WinchStatus.RESCUED)
        }
        if (driverHasActiveWinch) {
            return Result.failure(
                IllegalStateException("Driver ${bid.driverId} already has an active winch request"),
            )
        }
        val alreadyBid = bids.value.any {
            it.requestId == bid.requestId && it.driverId == bid.driverId
        }
        if (alreadyBid) {
            return Result.failure(
                IllegalStateException(
                    "Driver ${bid.driverId} already has a bid on winch request ${bid.requestId}",
                ),
            )
        }
        bids.update { it + bid }
        return Result.success(bid)
    }

    override suspend fun declineRequest(requestId: String, driverId: String): Result<Unit> {
        declinedRequests.update { map ->
            val current = map[driverId] ?: emptySet()
            map + (driverId to (current + requestId))
        }
        return Result.success(Unit)
    }

    override suspend fun rejectBid(requestId: String, bidId: String): Result<Unit> {
        val request = requests.value.firstOrNull { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Winch request not found"))
        if (request.status != WinchStatus.PENDING_BIDS) {
            return Result.failure(IllegalStateException("Winch request is not accepting bid changes"))
        }
        val bid = bids.value.firstOrNull { it.id == bidId && it.requestId == requestId }
            ?: return Result.failure(IllegalArgumentException("Winch bid not found"))
        if (bid.status != BidStatus.PENDING) {
            return Result.failure(IllegalStateException("Only pending winch bids can be rejected"))
        }
        val now = System.currentTimeMillis()
        bids.update { list ->
            list.map { existing ->
                if (existing.id == bidId && existing.requestId == requestId) {
                    existing.copy(status = BidStatus.REJECTED, updatedAtEpochMs = now)
                } else {
                    existing
                }
            }
        }
        return Result.success(Unit)
    }

    override suspend fun cancelRequest(requestId: String): Result<WinchRequest> {
        val request = requests.value.firstOrNull { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Winch request not found"))
        if (request.status != WinchStatus.PENDING_BIDS && request.status != WinchStatus.ACCEPTED) {
            return Result.failure(IllegalStateException("Winch request cannot be cancelled in status ${request.status}"))
        }
        val updated = request.copy(
            status = WinchStatus.CANCELLED,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        requests.update { list -> list.map { if (it.id == requestId) updated else it } }
        stopSimulation(requestId)
        return Result.success(updated)
    }

    override suspend fun acceptBid(requestId: String, bidId: String): Result<WinchRequest> {
        val request = requests.value.firstOrNull { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Winch request not found"))
        if (request.status != WinchStatus.PENDING_BIDS || request.acceptedBidId != null) {
            return Result.failure(IllegalStateException("Winch request is not pending or already has an accepted bid"))
        }
        val bid = bids.value.firstOrNull { it.id == bidId && it.requestId == requestId }
            ?: return Result.failure(IllegalArgumentException("Winch bid not found"))
        if (bid.status != BidStatus.PENDING) {
            return Result.failure(IllegalStateException("Only pending winch bids can be accepted"))
        }

        val driverHasActiveWinch = requests.value.any { r ->
            r.assignedDriverId == bid.driverId && r.id != requestId &&
            r.status != WinchStatus.PENDING_BIDS && r.status != WinchStatus.COMPLETED && r.status != WinchStatus.CANCELLED
        }
        if (driverHasActiveWinch) {
            return Result.failure(IllegalStateException("Driver already has an active winch request"))
        }

        val now = System.currentTimeMillis()
        val updated = request.copy(
            status = WinchStatus.ACCEPTED,
            acceptedBidId = bidId,
            assignedDriverId = bid.driverId,
            finalPrice = bid.amount,
            updatedAtEpochMs = now,
        )
        requests.update { list -> list.map { if (it.id == requestId) updated else it } }
        bids.update { list ->
            list.map { existing ->
                if (existing.requestId != requestId) {
                    existing
                } else if (existing.id == bidId) {
                    existing.copy(status = BidStatus.ACCEPTED, updatedAtEpochMs = now)
                } else if (existing.status == BidStatus.PENDING) {
                    existing.copy(status = BidStatus.REJECTED, updatedAtEpochMs = now)
                } else {
                    existing
                }
            }
        }
        return Result.success(updated)
    }

    override suspend fun updateStatus(requestId: String, status: WinchStatus): Result<WinchRequest> {
        val request = requests.value.firstOrNull { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Winch request not found"))
        val allowed = when (request.status) {
            WinchStatus.ACCEPTED -> status == WinchStatus.IN_TRANSIT
            WinchStatus.IN_TRANSIT -> status == WinchStatus.RESCUED
            WinchStatus.RESCUED -> status == WinchStatus.COMPLETED
            else -> false
        }
        if (!allowed) {
            return Result.failure(
                IllegalStateException("Invalid winch status transition: ${request.status} -> $status"),
            )
        }
        val now = System.currentTimeMillis()
        val pickup = request.pickupLocation.point
        val dropoff = request.dropoffLocation?.point
        val simulationStart = when (status) {
            WinchStatus.IN_TRANSIT -> WinchSimulation.approachStart(pickup)
            WinchStatus.RESCUED -> pickup
            else -> null
        }
        val updated = request.copy(
            status = status,
            driverCurrentLocation = simulationStart?.let { DriverLocation(point = it, updatedAtEpochMs = now) }
                ?: request.driverCurrentLocation,
            updatedAtEpochMs = now,
        )
        requests.update { list -> list.map { if (it.id == requestId) updated else it } }

        when (status) {
            WinchStatus.IN_TRANSIT -> {
                val start = WinchSimulation.approachStart(pickup)
                startSimulation(requestId) {
                    for (point in WinchSimulation.path(start, pickup)) {
                        delay(WinchSimulation.STEP_DELAY_MS)
                        updateSimulationLocation(requestId, point)
                    }
                }
            }
            WinchStatus.RESCUED -> {
                if (dropoff != null) {
                    startSimulation(requestId) {
                        for (point in WinchSimulation.path(pickup, dropoff)) {
                            delay(WinchSimulation.STEP_DELAY_MS)
                            updateSimulationLocation(requestId, point)
                        }
                    }
                } else {
                    stopSimulation(requestId)
                }
            }
            WinchStatus.COMPLETED, WinchStatus.CANCELLED -> stopSimulation(requestId)
            else -> Unit
        }
        return Result.success(updated)
    }

    override suspend fun updateDriverLocation(requestId: String, location: DriverLocation): Result<Unit> {
        requests.update { list ->
            list.map {
                if (it.id == requestId) it.copy(driverCurrentLocation = location, updatedAtEpochMs = System.currentTimeMillis()) else it
            }
        }
        return Result.success(Unit)
    }

    private fun startSimulation(requestId: String, block: suspend () -> Unit) {
        stopSimulation(requestId)
        val job = simulationScope.launch {
            try {
                block()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                // Keep the shared repository usable if a simulated location update fails.
            }
        }
        simulationJobs[requestId] = job
        job.invokeOnCompletion { simulationJobs.remove(requestId, job) }
    }

    private fun stopSimulation(requestId: String) {
        simulationJobs.remove(requestId)?.cancel()
    }

    private suspend fun updateSimulationLocation(requestId: String, point: GeoPoint) {
        updateDriverLocation(
            requestId,
            DriverLocation(point = point, updatedAtEpochMs = System.currentTimeMillis()),
        ).getOrThrow()
    }
}
