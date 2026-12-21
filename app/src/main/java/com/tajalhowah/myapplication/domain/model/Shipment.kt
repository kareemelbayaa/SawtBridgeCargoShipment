package com.tajalhowah.myapplication.domain.model

data class Shipment(
    val id: String,
    val customerId: String,
    val status: ShipmentStatus = ShipmentStatus.DRAFT,
    val cargoType: CargoType = CargoType.GENERAL,
    val cargoDescription: String,
    val weightKg: Double? = null,
    val volumeCbm: Double? = null,
    val dimensionsCm: Dimensions? = null,
    val requiredVehicleTypes: List<VehicleType> = emptyList(),
    val isFragile: Boolean = false,
    val requiresLoadingHelp: Boolean = false,
    val requiresUnloadingHelp: Boolean = false,
    val loadingEquipment: String? = null,
    val pickupLocation: ShipmentLocation,
    val dropoffLocation: ShipmentLocation,
    val estimatedDistanceKm: Double? = null,
    val estimatedDurationMinutes: Int? = null,
    val scheduledPickupAtEpochMs: Long? = null,
    val scheduledDeliveryAtEpochMs: Long? = null,
    val pickupWindowStartEpochMs: Long? = null,
    val pickupWindowEndEpochMs: Long? = null,
    val urgency: Urgency = Urgency.NORMAL,
    val bidsDeadlineAtEpochMs: Long? = null,
    val maxBudget: Money? = null,
    val acceptedBidId: String? = null,
    val finalPrice: Money? = null,
    val bidCount: Int = 0,
    val lowestBidAmount: Money? = null,
    val assignedDriverId: String? = null,
    val assignedVehicleId: String? = null,
    val driverCurrentLocation: DriverLocation? = null,
    val trackingShareUrl: String? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH_ON_DELIVERY,
    val paymentStatus: PaymentStatus = PaymentStatus.UNPAID,
    val photoUrls: List<String> = emptyList(),
    val pickupPhotoUrl: String? = null,
    val deliveryPhotoUrl: String? = null,
    val deliverySignatureUrl: String? = null,
    val customerNotes: String? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val acceptedAtEpochMs: Long? = null,
    val pickedUpAtEpochMs: Long? = null,
    val deliveredAtEpochMs: Long? = null,
    val completedAtEpochMs: Long? = null,
    val cancelledAtEpochMs: Long? = null,
    val cancellationReason: String? = null
) {
    init {
        require(id.isNotBlank()) { "Shipment id must not be blank" }
        require(customerId.isNotBlank()) { "Customer id must not be blank" }
        require(cargoDescription.isNotBlank()) { "Cargo description must not be blank" }
        require(weightKg == null || weightKg > 0) { "Weight must be positive" }
        require(volumeCbm == null || volumeCbm > 0) { "Volume must be positive" }
        require(estimatedDistanceKm == null || estimatedDistanceKm >= 0) { "Distance must not be negative" }
        require(bidCount >= 0) { "Bid count must not be negative" }
        require(maxBudget == null || maxBudget.minorUnits > 0) { "Max budget must be positive" }
        if (status == ShipmentStatus.ACCEPTED || status == ShipmentStatus.ASSIGNED) {
            require(acceptedBidId != null) { "Accepted/assigned shipment must reference acceptedBidId" }
        }
    }

    val isBiddingOpen: Boolean
        get() = status.acceptsBids && (bidsDeadlineAtEpochMs == null || bidsDeadlineAtEpochMs > System.currentTimeMillis())

    fun canAcceptBids(nowEpochMs: Long = System.currentTimeMillis()): Boolean =
        status.acceptsBids && (bidsDeadlineAtEpochMs == null || bidsDeadlineAtEpochMs > nowEpochMs)

    fun withStatus(newStatus: ShipmentStatus, nowEpochMs: Long = System.currentTimeMillis()): Shipment =
        copy(
            status = newStatus,
            updatedAtEpochMs = nowEpochMs,
            acceptedAtEpochMs = if (newStatus == ShipmentStatus.ACCEPTED) nowEpochMs else acceptedAtEpochMs,
            deliveredAtEpochMs = if (newStatus == ShipmentStatus.DELIVERED) nowEpochMs else deliveredAtEpochMs,
            completedAtEpochMs = if (newStatus == ShipmentStatus.COMPLETED) nowEpochMs else completedAtEpochMs,
            cancelledAtEpochMs = if (newStatus == ShipmentStatus.CANCELLED) nowEpochMs else cancelledAtEpochMs,
        )

    fun acceptBid(bid: Bid, nowEpochMs: Long = System.currentTimeMillis()): Shipment {
        require(bid.shipmentId == id) { "Bid belongs to another shipment" }
        require(canAcceptBids(nowEpochMs)) { "Bidding is not open" }
        return copy(
            status = ShipmentStatus.ACCEPTED,
            acceptedBidId = bid.id,
            finalPrice = bid.amount,
            assignedDriverId = bid.driverId,
            updatedAtEpochMs = nowEpochMs,
            acceptedAtEpochMs = nowEpochMs,
        )
    }
}

data class Dimensions(
    val lengthCm: Double,
    val widthCm: Double,
    val heightCm: Double
) {
    init {
        require(lengthCm > 0 && widthCm > 0 && heightCm > 0) { "Dimensions must be positive" }
    }
    val volumeCbm: Double get() = (lengthCm * widthCm * heightCm) / 1_000_000.0
}
