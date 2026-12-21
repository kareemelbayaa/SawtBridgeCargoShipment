package com.tajalhowah.myapplication.data.repository

import com.tajalhowah.myapplication.data.remote.datasource.BidRemoteDataSource
import com.tajalhowah.myapplication.data.remote.datasource.ShipmentRemoteDataSource
import com.tajalhowah.myapplication.data.remote.mapper.toDomain
import com.tajalhowah.myapplication.data.remote.mapper.toDto
import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.repository.BidRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ShipmentRepositoryImpl @Inject constructor(
    private val remote: ShipmentRemoteDataSource,
) : ShipmentRepository {

    override fun observeShipment(shipmentId: String): Flow<Shipment?> =
        remote.observeShipment(shipmentId).map { dto -> dto?.toDomain() }

    override fun observeMyShipments(customerId: String): Flow<List<Shipment>> =
        remote.observeShipments(customerId = customerId).map { list -> list.map { it.toDomain() } }

    override fun observeShipmentsByStatus(status: ShipmentStatus): Flow<List<Shipment>> =
        remote.observeShipments(status = status.name).map { list -> list.map { it.toDomain() } }

    override fun observeDriverShipments(driverId: String): Flow<List<Shipment>> =
        remote.observeAllShipments().map { list ->
            list.map { it.toDomain() }.filter { it.assignedDriverId == driverId }
        }

    override fun observeAllShipments(): Flow<List<Shipment>> =
        remote.observeAllShipments().map { list -> list.map { it.toDomain() } }

    override suspend fun getShipment(shipmentId: String): Result<Shipment> = runCatchingDomain {
        remote.getShipment(shipmentId).toDomain()
    }

    override suspend fun createShipment(shipment: Shipment): Result<Shipment> = runCatchingDomain {
        remote.createShipment(shipment.toDto()).toDomain()
    }

    override suspend fun updateShipmentStatus(shipmentId: String, status: ShipmentStatus): Result<Shipment> =
        runCatchingDomain { remote.updateShipmentStatus(shipmentId, status.name).toDomain() }

    override suspend fun cancelShipment(shipmentId: String, reason: String?): Result<Shipment> =
        runCatchingDomain { remote.cancelShipment(shipmentId, reason).toDomain() }

    override suspend fun acceptBid(shipmentId: String, bidId: String): Result<Shipment> =
        runCatchingDomain { remote.acceptBid(shipmentId, bidId).toDomain() }

    override suspend fun updateDriverLocation(shipmentId: String, location: DriverLocation): Result<Unit> =
        runCatchingDomain {
            remote.updateDriverLocation(shipmentId, location.toDto())
            Unit
        }

    override suspend fun completeShipment(shipmentId: String): Result<Shipment> =
        runCatchingDomain { remote.completeShipment(shipmentId).toDomain() }
}

class BidRepositoryImpl @Inject constructor(
    private val remote: BidRemoteDataSource,
) : BidRepository {

    override fun observeBidsForShipment(shipmentId: String): Flow<List<Bid>> =
        remote.observeBidsForShipment(shipmentId)
            .map { list -> list.map { it.toDomain() } }
            .catch { e -> if (e is CancellationException) throw e else emit(emptyList()) }

    override fun observeBid(bidId: String): Flow<Bid?> =
        remote.observeBid(bidId).map { dto -> dto?.toDomain() }

    override suspend fun getBid(bidId: String): Result<Bid> = runCatchingDomain {
        remote.getBid(bidId).toDomain()
    }

    override suspend fun placeBid(bid: Bid): Result<Bid> = runCatchingDomain {
        remote.placeBid(bid.toDto()).toDomain()
    }

    override suspend fun withdrawBid(bidId: String): Result<Bid> = runCatchingDomain {
        remote.withdrawBid(bidId).toDomain()
    }

    override suspend fun rejectBid(bidId: String): Result<Bid> = runCatchingDomain {
        remote.rejectBid(bidId).toDomain()
    }
}

private inline fun <T> runCatchingDomain(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }
