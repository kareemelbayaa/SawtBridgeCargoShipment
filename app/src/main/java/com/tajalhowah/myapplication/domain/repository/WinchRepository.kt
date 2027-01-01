package com.tajalhowah.myapplication.domain.repository

import com.tajalhowah.myapplication.domain.model.IncomingWinchOffer
import com.tajalhowah.myapplication.domain.model.WinchBid
import com.tajalhowah.myapplication.domain.model.WinchRequest
import com.tajalhowah.myapplication.domain.model.WinchStatus
import kotlinx.coroutines.flow.Flow

interface WinchRepository {
    fun observeRequest(requestId: String): Flow<WinchRequest?>
    fun observeCustomerRequests(customerId: String): Flow<List<WinchRequest>>
    fun observePendingRequests(): Flow<List<WinchRequest>>
    fun observePendingRequestsForDriver(driverId: String): Flow<List<WinchRequest>>
    fun observeDriverRequests(driverId: String): Flow<List<WinchRequest>>
    fun observeBidsForRequest(requestId: String): Flow<List<WinchBid>>
    fun observeDriverBidForRequest(requestId: String, driverId: String): Flow<WinchBid?>
    fun observeIncomingPendingBids(customerId: String): Flow<List<IncomingWinchOffer>>

    suspend fun createRequest(request: WinchRequest): Result<WinchRequest>
    suspend fun placeBid(bid: WinchBid): Result<WinchBid>
    suspend fun declineRequest(requestId: String, driverId: String): Result<Unit>
    suspend fun rejectBid(requestId: String, bidId: String): Result<Unit>
    suspend fun cancelRequest(requestId: String): Result<WinchRequest>
    suspend fun acceptBid(requestId: String, bidId: String): Result<WinchRequest>
    suspend fun updateStatus(requestId: String, status: WinchStatus): Result<WinchRequest>
    suspend fun updateDriverLocation(requestId: String, location: com.tajalhowah.myapplication.domain.model.DriverLocation): Result<Unit>
}
