package com.tajalhowah.myapplication.data.remote.datasource

import com.tajalhowah.myapplication.data.remote.SawtBridgeApi
import com.tajalhowah.myapplication.data.remote.dto.AcceptBidRequest
import com.tajalhowah.myapplication.data.remote.dto.BidDto
import com.tajalhowah.myapplication.data.remote.dto.CancelShipmentRequest
import com.tajalhowah.myapplication.data.remote.dto.DriverLocationDto
import com.tajalhowah.myapplication.data.remote.dto.ShipmentDto
import com.tajalhowah.myapplication.data.remote.dto.UpdateDriverLocationRequest
import com.tajalhowah.myapplication.data.remote.dto.UpdateShipmentStatusRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RetrofitShipmentDataSource @Inject constructor(
    private val api: SawtBridgeApi,
) : ShipmentRemoteDataSource {

    override fun observeShipment(shipmentId: String): Flow<ShipmentDto?> = flow {
        emit(api.getShipment(shipmentId))
    }

    override fun observeShipments(
        customerId: String?,
        status: String?,
        driverId: String?,
    ): Flow<List<ShipmentDto>> = flow {
        emit(api.getShipments(customerId = customerId, status = status, driverId = driverId))
    }

    override suspend fun getShipment(shipmentId: String): ShipmentDto = api.getShipment(shipmentId)

    override suspend fun createShipment(shipment: ShipmentDto): ShipmentDto = api.createShipment(shipment)

    override suspend fun updateShipmentStatus(shipmentId: String, status: String): ShipmentDto =
        api.updateShipmentStatus(shipmentId, UpdateShipmentStatusRequest(status))

    override suspend fun cancelShipment(shipmentId: String, reason: String?): ShipmentDto =
        api.cancelShipment(shipmentId, CancelShipmentRequest(reason))

    override suspend fun acceptBid(shipmentId: String, bidId: String): ShipmentDto =
        api.acceptBid(shipmentId, AcceptBidRequest(bidId))

    override suspend fun updateDriverLocation(shipmentId: String, dto: DriverLocationDto): ShipmentDto =
        api.updateDriverLocation(shipmentId, UpdateDriverLocationRequest(dto))

    override suspend fun completeShipment(shipmentId: String): ShipmentDto = api.completeShipment(shipmentId)
}

class RetrofitBidDataSource @Inject constructor(
    private val api: SawtBridgeApi,
) : BidRemoteDataSource {

    override fun observeBidsForShipment(shipmentId: String): Flow<List<BidDto>> = flow {
        emit(api.getBidsForShipment(shipmentId))
    }

    override fun observeBid(bidId: String): Flow<BidDto?> = flow {
        emit(api.getBid(bidId))
    }

    override suspend fun getBid(bidId: String): BidDto = api.getBid(bidId)

    override suspend fun placeBid(bid: BidDto): BidDto = api.placeBid(bid)

    override suspend fun withdrawBid(bidId: String): BidDto = api.withdrawBid(bidId)

    override suspend fun rejectBid(bidId: String): BidDto = api.rejectBid(bidId)
}
