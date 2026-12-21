package com.tajalhowah.myapplication.data.repository

import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import kotlinx.coroutines.flow.Flow

/**
 * Domain-layer interface defining the contract for shipment data operations.
 * All business logic related to shipments should go through this interface,
 * keeping the domain layer independent from data source implementations.
 *
 * Implementations:
 *   - ShipmentRepositoryImpl: Uses InMemoryShipmentDataSource (default) or Retrofit (production)
 *   - Mock implementations for testing
 *
 * Flow-based methods return cold Flows that emit items when data changes.
 * Suspend functions return Result<T> for error handling without exceptions.
 *
 * Usage:
 *   - ViewModels observe these flows to update UI
 *   - UseCases call suspend functions for one-off operations
 *   - Tests can provide mock implementations
 */
interface ShipmentRepository {

    /** Emits the current shipment with the given ID, or null if not found */
    fun observeShipment(shipmentId: String): Flow<Shipment?>

    /** Emits all shipments for a given customer ID */
    fun observeMyShipments(customerId: String): Flow<List<Shipment>>

    /** Emits all shipments filtered by status */
    fun observeShipmentsByStatus(status: ShipmentStatus): Flow<List<Shipment>>

    /** Gets a single shipment by ID, returning Success/Failure result */
    suspend fun getShipment(shipmentId: String): Result<Shipment>

    /** Creates a new shipment; returns Success/Failure result */
    suspend fun createShipment(shipment: Shipment): Result<Shipment>

    /** Updates the status of a shipment; returns Success/Failure result */
    suspend fun updateShipmentStatus(shipmentId: String, status: ShipmentStatus): Result<Shipment>

    /** Cancels a shipment with an optional reason; returns Success/Failure result */
    suspend fun cancelShipment(shipmentId: String, reason: String? = null): Result<Shipment>

    /** Accepts a bid on a shipment; transitions status to ACCEPTED */
    suspend fun acceptBid(shipmentId: String, bidId: String): Result<Shipment>

    /** Updates the driver's current location for a shipment */
    suspend fun updateDriverLocation(shipmentId: String, location: DriverLocation): Result<Unit>

    /** Completes a shipment (final status transition) */
    suspend fun completeShipment(shipmentId: String): Result<Shipment>
}

/**
 * Domain-layer interface defining the contract for bid data operations.
 * Handles all bid-related operations: placing, withdrawing, rejecting bids.
 *
 * Implementations:
 *   - BidRepositoryImpl: Uses InMemoryBidDataSource (default) or RemoteDataSource (production)
 *
 * Flow-based methods return cold Flows; suspend functions return Result<T>.
 *
 * Usage:
 *   - ViewModels observe bid flows to display bid lists and status
 *   - UseCases call suspend functions for bid operations
 *   - Driver UI observes available bids and my-bids flows
 */
interface BidRepository {

    /** Emits all bids for a given shipment ID */
    fun observeBidsForShipment(shipmentId: String): Flow<List<Bid>>

    /** Emits a single bid by ID, or null if not found */
    fun observeBid(bidId: String): Flow<Bid?>

    /** Gets a single bid by ID, returning Success/Failure result */
    suspend fun getBid(bidId: String): Result<Bid>

    /** Places a new bid on a shipment; returns Success/Failure result */
    suspend fun placeBid(bid: Bid): Result<Bid>

    /** Withdraws an existing bid; returns the withdrawn bid result */
    suspend fun withdrawBid(bidId: String): Result<Bid>

    /** Rejects an existing bid; returns the rejected bid result */
    suspend fun rejectBid(bidId: String): Result<Bid>
}
