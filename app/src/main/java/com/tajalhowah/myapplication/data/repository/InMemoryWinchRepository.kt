package com.tajalhowah.myapplication.data.repository

import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.WinchBid
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.model.WinchStatus
import com.tajalhowah.myapplication.domain.repository.WinchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemoryWinchRepository @Inject constructor() : WinchRepository {
    private val requests = MutableStateFlow<List<WinchRequest>>(emptyList())
    private val bids = MutableStateFlow<List<WinchBid>>(emptyList())

    override fun observeRequest(requestId: String) =
        requests.map { list -> list.firstOrNull { it.id == requestId } }

    override fun observeCustomerRequests(customerId: String) =
        requests.map { list -> list.filter { it.customerId == customerId }.sortedByDescending { it.createdAtEpochMs } }

    override fun observePendingRequests() =
        requests.map { list -> list.filter { it.status == WinchStatus.PENDING_BIDS }.sortedByDescending { it.createdAtEpochMs } }

    override fun observeDriverRequests(driverId: String) =
        requests.map { list -> list.filter { it.assignedDriverId == driverId }.sortedByDescending { it.updatedAtEpochMs } }

    override suspend fun createRequest(request: WinchRequest): Result<WinchRequest> {
        requests.update { it + request }
        return Result.success(request)
    }

    override suspend fun placeBid(bid: WinchBid): Result<WinchBid> {
        bids.update { it + bid }
        return Result.success(bid)
    }

    override suspend fun declineRequest(requestId: String, driverId: String): Result<Unit> =
        Result.success(Unit)

    override suspend fun acceptBid(requestId: String, bidId: String): Result<WinchRequest> {
        val request = requests.value.firstOrNull { it.id == requestId }
            ?: return Result.failure(IllegalArgumentException("Winch request not found"))
        if (request.status != WinchStatus.PENDING_BIDS || request.acceptedBidId != null) {
            return Result.failure(IllegalStateException("Winch request is not pending or already has an accepted bid"))
        }
        val bid = bids.value.firstOrNull { it.id == bidId && it.requestId == requestId }
            ?: return Result.failure(IllegalArgumentException("Winch bid not found"))

        val driverHasActiveWinch = requests.value.any { r ->
            r.assignedDriverId == bid.driverId && r.id != requestId &&
            r.status != WinchStatus.PENDING_BIDS && r.status != WinchStatus.COMPLETED && r.status != WinchStatus.CANCELLED
        }
        if (driverHasActiveWinch) {
            return Result.failure(IllegalStateException("Driver already has an active winch request"))
        }

        val updated = request.copy(
            status = WinchStatus.ACCEPTED,
            acceptedBidId = bidId,
            assignedDriverId = bid.driverId,
            finalPrice = bid.amount,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        requests.update { list -> list.map { if (it.id == requestId) updated else it } }
        bids.update { list -> list.filter { it.requestId != requestId || it.id == bidId } }
        return Result.success(updated)
    }

    override suspend fun updateStatus(requestId: String, status: WinchStatus): Result<WinchRequest> {
        val updated = requests.value.firstOrNull { it.id == requestId }
            ?.copy(status = status, updatedAtEpochMs = System.currentTimeMillis())
            ?: return Result.failure(IllegalArgumentException("Winch request not found"))
        requests.update { list -> list.map { if (it.id == requestId) updated else it } }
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
}
