package com.tajalhowah.myapplication.domain.repository

import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import kotlinx.coroutines.flow.Flow

interface ShipmentRepository {

    fun observeShipment(shipmentId: String): Flow<Shipment?>

    fun observeMyShipments(customerId: String): Flow<List<Shipment>>

    fun observeShipmentsByStatus(status: ShipmentStatus): Flow<List<Shipment>>

    /** كل الشحنات المُسندة لهذا السائق (assignedDriverId == driverId) عبر كل الحالات. */
    fun observeDriverShipments(driverId: String): Flow<List<Shipment>>

    /** كل الشحنات المسجلة — للسائق لاستعراض المتاحة (تُفلتر لاحقًا حسب مزايدة مفتوحة). */
    fun observeAllShipments(): Flow<List<Shipment>>

    suspend fun getShipment(shipmentId: String): Result<Shipment>

    suspend fun createShipment(shipment: Shipment): Result<Shipment>

    suspend fun updateShipmentStatus(
        shipmentId: String,
        status: ShipmentStatus,
    ): Result<Shipment>

    suspend fun cancelShipment(
        shipmentId: String,
        reason: String? = null,
    ): Result<Shipment>

    suspend fun acceptBid(shipmentId: String, bidId: String): Result<Shipment>

    suspend fun updateDriverLocation(
        shipmentId: String,
        location: DriverLocation,
    ): Result<Unit>

    suspend fun completeShipment(shipmentId: String): Result<Shipment>
}

interface BidRepository {

    fun observeBidsForShipment(shipmentId: String): Flow<List<Bid>>

    fun observeBid(bidId: String): Flow<Bid?>

    suspend fun getBid(bidId: String): Result<Bid>

    suspend fun placeBid(bid: Bid): Result<Bid>

    suspend fun withdrawBid(bidId: String): Result<Bid>

    suspend fun rejectBid(bidId: String): Result<Bid>
}
