package com.tajalhowah.myapplication.domain.usecase

import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.repository.BidRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveShipmentUseCase(
    private val shipmentRepository: ShipmentRepository,
) {
    operator fun invoke(shipmentId: String): Flow<Shipment?> =
        shipmentRepository.observeShipment(shipmentId)
}

class ObserveMyShipmentsUseCase(
    private val shipmentRepository: ShipmentRepository,
) {
    operator fun invoke(customerId: String): Flow<List<Shipment>> =
        shipmentRepository.observeMyShipments(customerId)
}

class CreateShipmentUseCase(
    private val shipmentRepository: ShipmentRepository,
) {
    suspend operator fun invoke(shipment: Shipment): Result<Shipment> {
        require(shipment.canAcceptBids()) { "Shipment must be in a biddable state to create" }
        return shipmentRepository.createShipment(shipment)
    }
}

class ObserveBidsUseCase(
    private val bidRepository: BidRepository,
) {
    operator fun invoke(shipmentId: String): Flow<List<Bid>> =
        bidRepository.observeBidsForShipment(shipmentId)
}

class PlaceBidUseCase(
    private val bidRepository: BidRepository,
    private val shipmentRepository: ShipmentRepository,
) {
    suspend operator fun invoke(bid: Bid): Result<Bid> {
        val shipment = shipmentRepository.getShipment(bid.shipmentId).getOrElse { return Result.failure(it) }
        if (!shipment.canAcceptBids()) {
            return Result.failure(IllegalStateException("Bidding closed for shipment ${shipment.id}"))
        }
        if (!bid.isStillValid()) {
            return Result.failure(IllegalStateException("Bid is no longer valid"))
        }
        return bidRepository.placeBid(bid)
    }
}

class AcceptBidUseCase(
    private val shipmentRepository: ShipmentRepository,
    private val bidRepository: BidRepository,
) {
    suspend operator fun invoke(shipmentId: String, bidId: String): Result<Shipment> {
        val bid = bidRepository.getBid(bidId).getOrElse { return Result.failure(it) }
        if (bid.shipmentId != shipmentId) {
            return Result.failure(IllegalArgumentException("Bid does not belong to shipment $shipmentId"))
        }
        if (!bid.isStillValid()) {
            return Result.failure(IllegalStateException("Bid is no longer valid"))
        }
        return shipmentRepository.acceptBid(shipmentId, bidId)
    }
}

class RejectBidUseCase @Inject constructor(
    private val bidRepository: BidRepository,
) {
    suspend operator fun invoke(bidId: String): Result<Bid> =
        bidRepository.rejectBid(bidId)
}

class CancelShipmentUseCase(
    private val shipmentRepository: ShipmentRepository,
) {
    suspend operator fun invoke(shipmentId: String, reason: String? = null): Result<Shipment> =
        shipmentRepository.cancelShipment(shipmentId, reason)
}

class UpdateShipmentStatusUseCase(
    private val shipmentRepository: ShipmentRepository,
) {
    suspend operator fun invoke(shipmentId: String, status: ShipmentStatus): Result<Shipment> =
        shipmentRepository.updateShipmentStatus(shipmentId, status)
}

class TrackShipmentUseCase(
    private val shipmentRepository: ShipmentRepository,
) {
    operator fun invoke(shipmentId: String): Flow<Shipment?> =
        shipmentRepository.observeShipment(shipmentId)
}
