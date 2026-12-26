package com.tajalhowah.myapplication.data.remote.datasource

import com.tajalhowah.myapplication.data.remote.dto.ShipmentDto
import kotlinx.coroutines.flow.Flow

interface ShipmentRemoteDataSource {
    fun observeShipment(shipmentId: String): Flow<ShipmentDto?>
    fun observeShipments(
        customerId: String? = null,
        status: String? = null,
        driverId: String? = null,
    ): Flow<List<ShipmentDto>>
    fun observeAllShipments(): Flow<List<ShipmentDto>> = observeShipments()
    fun observeDriverBids(driverId: String): Flow<List<com.tajalhowah.myapplication.data.remote.dto.BidDto>> =
        kotlinx.coroutines.flow.flowOf(emptyList())
    suspend fun getShipment(shipmentId: String): ShipmentDto
    suspend fun createShipment(shipment: ShipmentDto): ShipmentDto
    suspend fun updateShipmentStatus(shipmentId: String, status: String): ShipmentDto
    suspend fun cancelShipment(shipmentId: String, reason: String?): ShipmentDto
    suspend fun acceptBid(shipmentId: String, bidId: String): ShipmentDto
    suspend fun updateDriverLocation(shipmentId: String, dto: com.tajalhowah.myapplication.data.remote.dto.DriverLocationDto): ShipmentDto
    suspend fun completeShipment(shipmentId: String): ShipmentDto
}

interface BidRemoteDataSource {
    fun observeBidsForShipment(shipmentId: String): Flow<List<com.tajalhowah.myapplication.data.remote.dto.BidDto>>
    fun observeBid(bidId: String): Flow<com.tajalhowah.myapplication.data.remote.dto.BidDto?>
    suspend fun getBid(bidId: String): com.tajalhowah.myapplication.data.remote.dto.BidDto
    suspend fun placeBid(bid: com.tajalhowah.myapplication.data.remote.dto.BidDto): com.tajalhowah.myapplication.data.remote.dto.BidDto
    suspend fun withdrawBid(bidId: String): com.tajalhowah.myapplication.data.remote.dto.BidDto
    suspend fun rejectBid(bidId: String): com.tajalhowah.myapplication.data.remote.dto.BidDto
}
