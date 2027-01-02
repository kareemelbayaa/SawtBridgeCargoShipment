package com.tajalhowah.myapplication.data.remote.datasource

import com.tajalhowah.myapplication.data.remote.dto.BidDto
import com.tajalhowah.myapplication.data.remote.dto.DriverLocationDto
import com.tajalhowah.myapplication.data.remote.dto.GeoPointDto
import com.tajalhowah.myapplication.data.remote.dto.MoneyDto
import com.tajalhowah.myapplication.data.remote.dto.ShipmentDto
import com.tajalhowah.myapplication.data.remote.dto.ShipmentLocationDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * بيانات محلية تحاكي السيرفر — تُستخدم افتراضيًا للتشغيل والتجربة بدون باك إند.
 * للتبديل للإنتاج: بدّل ربط Hilt في DataModule من هذه الكلاسات إلى Retrofit*.
 */
@Singleton
class InMemoryShipmentDataSource @Inject constructor() : ShipmentRemoteDataSource {

    private val shipments = MutableStateFlow<List<ShipmentDto>>(emptyList())
    private val bids = MutableStateFlow<List<BidDto>>(emptyList())
    private var seeded = false

    private val ACTIVE_STATUSES = setOf("ACCEPTED", "ASSIGNED", "EN_ROUTE_TO_PICKUP", "PICKUP_SCHEDULED", "ARRIVED_AT_PICKUP", "LOADING", "IN_TRANSIT", "OUT_FOR_DELIVERY", "DELIVERED")

    private fun seedIfNeeded() {
        if (seeded) return
        seeded = true
        val defaultShipment = ShipmentDto(
            id = "assigned-shipment-1",
            customerId = "cust-demo",
            status = "ACCEPTED",
            cargoType = "HEAVY_MACHINERY",
            cargoDescription = "معدات بناء ثقيلة — مشروع العاصمة الإدارية",
            weightKg = 2500.0,
            estimatedDistanceKm = 145.0,
            requiredVehicleTypes = listOf("HEAVY_TRUCK"),
            assignedDriverId = "driver-demo",
            acceptedBidId = "bid-demo-1",
            pickupLocation = ShipmentLocationDto(
                id = "p1",
                point = GeoPointDto(latitude = 30.0444, longitude = 31.2357, addressLabel = "القاهرة - المقطم"),
                contactName = "مهندس خالد",
                contactPhone = "01000000001",
            ),
            dropoffLocation = ShipmentLocationDto(
                id = "d1",
                point = GeoPointDto(latitude = 29.9792, longitude = 31.3413, addressLabel = "العاصمة الإدارية - الموقع C3"),
                contactName = "مهندس عادل",
                contactPhone = "01000000004",
            ),
            maxBudget = MoneyDto(minorUnits = 450_000, currencyCode = "EGP"),
            finalPrice = MoneyDto(minorUnits = 420_000, currencyCode = "EGP"),
            createdAtEpochMs = System.currentTimeMillis() - 7200_000L,
            updatedAtEpochMs = System.currentTimeMillis() - 3600_000L,
            acceptedAtEpochMs = System.currentTimeMillis() - 3600_000L,
        )
        shipments.value = listOf(defaultShipment)
        bids.value = listOf(
            BidDto(
                id = "bid-demo-1",
                shipmentId = defaultShipment.id,
                driverId = "driver-demo",
                amount = MoneyDto(minorUnits = 420_000, currencyCode = "EGP"),
                status = "ACCEPTED",
                vehicleType = "HEAVY_TRUCK",
                driverRating = 4.8f,
                driverCompletedShipments = 42,
                driverName = "سائق تجريبي",
                driverVehiclePlate = "أ ب ج 1234",
                driverIsVerified = true,
                driverRecentCancellationRate = 0.04f,
                createdAtEpochMs = System.currentTimeMillis() - 7200_000L,
                updatedAtEpochMs = System.currentTimeMillis() - 3600_000L,
            ),
            BidDto(
                id = "bid-demo-2",
                shipmentId = defaultShipment.id,
                driverId = "driver-verified-2",
                amount = MoneyDto(minorUnits = 435_000, currencyCode = "EGP"),
                status = "PENDING",
                vehicleType = "BOX_TRUCK",
                driverRating = 4.6f,
                driverCompletedShipments = 12,
                driverName = "أحمد سامي",
                driverVehiclePlate = "د س ه 5678",
                driverIsVerified = true,
                driverRecentCancellationRate = 0.06f,
                createdAtEpochMs = System.currentTimeMillis() - 3600_000L,
                updatedAtEpochMs = System.currentTimeMillis() - 3600_000L,
            ),
            BidDto(
                id = "bid-demo-3",
                shipmentId = defaultShipment.id,
                driverId = "driver-unverified",
                amount = MoneyDto(minorUnits = 400_000, currencyCode = "EGP"),
                status = "PENDING",
                vehicleType = "VAN",
                driverRating = 4.2f,
                driverCompletedShipments = 3,
                driverName = "محمد علي",
                driverVehiclePlate = "ص ع ف 9012",
                driverIsVerified = false,
                driverRecentCancellationRate = 0.15f,
                createdAtEpochMs = System.currentTimeMillis() - 1800_000L,
                updatedAtEpochMs = System.currentTimeMillis() - 1800_000L,
            ),
        )
    }

    override fun observeShipment(shipmentId: String): Flow<ShipmentDto?> {
        seedIfNeeded()
        return shipments.map { list -> list.firstOrNull { it.id == shipmentId } }
    }

    override fun observeShipments(customerId: String?, status: String?, driverId: String?): Flow<List<ShipmentDto>> {
        seedIfNeeded()
        return shipments.map { list ->
            list.filter { shipment ->
                (customerId == null || shipment.customerId == customerId) &&
                    (driverId == null || shipment.assignedDriverId == driverId) &&
                    (status == null || shipment.status.equals(status, ignoreCase = true))
            }
        }
    }

    // --- للسائق: كل الشحنات (مفلترة لاحقًا في الـ Repository حسب الدور) ---
    override fun observeAllShipments(): Flow<List<ShipmentDto>> {
        seedIfNeeded()
        return shipments
    }

    override fun observeDriverBids(driverId: String): Flow<List<BidDto>> {
        seedIfNeeded()
        return bids.map { list -> list.filter { it.driverId == driverId } }
    }

    override suspend fun getShipment(shipmentId: String): ShipmentDto {
        seedIfNeeded()
        delay(SIMULATED_LATENCY_MS)
        return shipments.value.firstOrNull { it.id == shipmentId }
            ?: throw NoSuchElementException("Shipment not found: $shipmentId")
    }

    override suspend fun createShipment(shipment: ShipmentDto): ShipmentDto {
        seedIfNeeded()
        delay(SIMULATED_LATENCY_MS)
        val toStore = if (shipment.id.isBlank()) shipment.copy(id = UUID.randomUUID().toString()) else shipment
        shipments.update { it + toStore }
        return toStore
    }

    override suspend fun updateShipmentStatus(shipmentId: String, status: String): ShipmentDto {
        seedIfNeeded()
        delay(SIMULATED_LATENCY_MS)
        val shipment = shipments.value.firstOrNull { it.id == shipmentId }
            ?: throw NoSuchElementException("Shipment not found: $shipmentId")
        val currentStatus = shipment.status.uppercase()
        if (currentStatus == "COMPLETED" || currentStatus == "CANCELLED") {
            throw IllegalStateException("Cannot update shipment from terminal state: $currentStatus")
        }
        val now = System.currentTimeMillis()
        var updated: ShipmentDto? = null
        shipments.update { list ->
            list.map { s ->
                if (s.id == shipmentId) {
                    s.copy(
                        status = status.uppercase(),
                        updatedAtEpochMs = now,
                        pickedUpAtEpochMs = if (status.equals("IN_TRANSIT", true) && s.pickedUpAtEpochMs == null) now else s.pickedUpAtEpochMs,
                        deliveredAtEpochMs = if (status.equals("DELIVERED", true)) now else s.deliveredAtEpochMs,
                        completedAtEpochMs = if (status.equals("COMPLETED", true)) now else s.completedAtEpochMs,
                    ).also { updated = it }
                } else s
            }
        }
        return updated ?: throw NoSuchElementException("Shipment not found: $shipmentId")
    }

    override suspend fun cancelShipment(shipmentId: String, reason: String?): ShipmentDto {
        seedIfNeeded()
        delay(SIMULATED_LATENCY_MS)
        val shipment = shipments.value.firstOrNull { it.id == shipmentId }
            ?: throw NoSuchElementException("Shipment not found: $shipmentId")
        val statusUpper = shipment.status.uppercase()
        if (statusUpper == "DELIVERED" || statusUpper == "COMPLETED" || statusUpper == "CANCELLED") {
            throw IllegalStateException("Cannot cancel shipment in terminal state: $statusUpper")
        }
        val now = System.currentTimeMillis()
        var updated: ShipmentDto? = null
        shipments.update { list ->
            list.map { s ->
                if (s.id == shipmentId) {
                    s.copy(
                        status = "CANCELLED",
                        updatedAtEpochMs = now,
                        cancelledAtEpochMs = now,
                        cancellationReason = reason,
                    ).also { updated = it }
                } else s
            }
        }
        return updated ?: throw NoSuchElementException("Shipment not found: $shipmentId")
    }

    override suspend fun acceptBid(shipmentId: String, bidId: String): ShipmentDto {
        seedIfNeeded()
        delay(SIMULATED_LATENCY_MS)
        val shipment = shipments.value.firstOrNull { it.id == shipmentId }
            ?: throw NoSuchElementException("Shipment not found: $shipmentId")
        if (shipment.status != "PENDING_BIDS" || shipment.acceptedBidId != null) {
            throw IllegalStateException("Shipment is not pending or already has an accepted bid")
        }
        val bid = bids.value.firstOrNull { it.id == bidId && it.shipmentId == shipmentId }
            ?: throw NoSuchElementException("Bid not found for shipment: $bidId")
        if (bid.status != "PENDING") {
            throw IllegalStateException("Bid is not pending")
        }
        val driverHasActive = shipments.value.any { s ->
            s.assignedDriverId == bid.driverId && s.id != shipmentId && ACTIVE_STATUSES.contains(s.status.uppercase())
        }
        if (driverHasActive) {
            throw IllegalStateException("Driver already has an active shipment")
        }
        val now = System.currentTimeMillis()
        bids.update { list ->
            list.map { b ->
                if (b.id == bidId) {
                    b.copy(status = "ACCEPTED", updatedAtEpochMs = now)
                } else if (b.shipmentId == shipmentId && b.status == "PENDING") {
                    b.copy(status = "REJECTED", updatedAtEpochMs = now)
                } else b
            }
        }
        var updated: ShipmentDto? = null
        shipments.update { list ->
            list.map { s ->
                if (s.id == shipmentId) {
                    s.copy(
                        status = "ACCEPTED",
                        acceptedBidId = bidId,
                        finalPrice = bid.amount,
                        assignedDriverId = bid.driverId,
                        assignedVehicleId = bid.vehicleId,
                        bidCount = 0,
                        updatedAtEpochMs = now,
                        acceptedAtEpochMs = now,
                    ).also { updated = it }
                } else s
            }
        }
        return updated ?: throw NoSuchElementException("Shipment not found: $shipmentId")
    }

    override suspend fun updateDriverLocation(shipmentId: String, dto: DriverLocationDto): ShipmentDto {
        seedIfNeeded()
        var updated: ShipmentDto? = null
        shipments.update { list ->
            list.map { s ->
                if (s.id == shipmentId) s.copy(driverCurrentLocation = dto, updatedAtEpochMs = System.currentTimeMillis()).also { updated = it } else s
            }
        }
        return updated ?: throw NoSuchElementException("Shipment not found: $shipmentId")
    }

    override suspend fun completeShipment(shipmentId: String): ShipmentDto = updateShipmentStatus(shipmentId, "COMPLETED")

    // --- bids (داخلي لهذا المصدر) ---
    fun observeBids(shipmentId: String): Flow<List<BidDto>> {
        seedIfNeeded()
        return bids.map { list -> list.filter { it.shipmentId == shipmentId } }
    }

    fun observeBidById(bidId: String): Flow<BidDto?> {
        seedIfNeeded()
        return bids.map { list -> list.firstOrNull { it.id == bidId } }
    }

    suspend fun getBidById(bidId: String): BidDto {
        seedIfNeeded()
        delay(SIMULATED_LATENCY_MS)
        return bids.value.firstOrNull { it.id == bidId } ?: throw NoSuchElementException("Bid not found: $bidId")
    }

    suspend fun placeBid(bid: BidDto): BidDto {
        seedIfNeeded()
        delay(SIMULATED_LATENCY_MS)
        val shipment = shipments.value.firstOrNull { it.id == bid.shipmentId }
            ?: throw NoSuchElementException("Shipment not found: ${bid.shipmentId}")
        if (shipment.status != "PENDING_BIDS" || shipment.acceptedBidId != null) {
            throw IllegalStateException("Shipment is not accepting bids")
        }
        val driverHasActive = shipments.value.any { s ->
            s.assignedDriverId == bid.driverId && ACTIVE_STATUSES.contains(s.status.uppercase())
        }
        if (driverHasActive) {
            throw IllegalStateException("Driver already has an active shipment")
        }
        val existingBid = bids.value.any { b ->
            b.shipmentId == bid.shipmentId && b.driverId == bid.driverId &&
                (b.status == "PENDING" || b.status == "REJECTED" || b.status == "ACCEPTED")
        }
        if (existingBid) {
            throw IllegalStateException("Driver already has a bid on this shipment")
        }

        val toStore = if (bid.id.isBlank()) bid.copy(id = UUID.randomUUID().toString()) else bid
        bids.update { it + toStore }
        // تحديث عدّاد الشحنة وأقل سعر
        shipments.update { list ->
            list.map { s ->
                if (s.id == toStore.shipmentId) {
                    val currentBids = bids.value.filter { it.shipmentId == s.id && it.status == "PENDING" }
                    val lowest = currentBids.minByOrNull { it.amount.minorUnits }?.amount
                    s.copy(bidCount = currentBids.size, lowestBidAmount = lowest, updatedAtEpochMs = System.currentTimeMillis())
                } else s
            }
        }
        return toStore
    }

    suspend fun withdrawBidById(bidId: String): BidDto = changeBidStatus(bidId, "WITHDRAWN")
    suspend fun rejectBidById(bidId: String): BidDto = changeBidStatus(bidId, "REJECTED")

    private suspend fun changeBidStatus(bidId: String, status: String): BidDto {
        seedIfNeeded()
        delay(SIMULATED_LATENCY_MS)
        var updated: BidDto? = null
        bids.update { list ->
            list.map { b -> if (b.id == bidId) b.copy(status = status, updatedAtEpochMs = System.currentTimeMillis()).also { updated = it } else b }
        }
        return updated ?: throw NoSuchElementException("Bid not found: $bidId")
    }

    companion object { const val SIMULATED_LATENCY_MS = 120L }
}

@Singleton
class InMemoryBidDataSource @Inject constructor(
    private val store: InMemoryShipmentDataSource,
) : BidRemoteDataSource {

    override fun observeBidsForShipment(shipmentId: String): Flow<List<BidDto>> = store.observeBids(shipmentId)
    override fun observeBid(bidId: String): Flow<BidDto?> = store.observeBidById(bidId)
    override suspend fun getBid(bidId: String): BidDto = store.getBidById(bidId)
    override suspend fun placeBid(bid: BidDto): BidDto = store.placeBid(bid)
    override suspend fun withdrawBid(bidId: String): BidDto = store.withdrawBidById(bidId)
    override suspend fun rejectBid(bidId: String): BidDto = store.rejectBidById(bidId)
}
