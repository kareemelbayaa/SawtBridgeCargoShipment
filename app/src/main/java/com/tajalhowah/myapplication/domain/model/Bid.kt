package com.tajalhowah.myapplication.domain.model

/**
 * Domain entity representing a driver's bid on a shipment.
 */
data class Bid(
    val id: String,
    val shipmentId: String,
    val driverId: String,
    val amount: Money,
    val status: BidStatus = BidStatus.PENDING,
    val vehicleId: String? = null,
    val vehicleType: VehicleType? = null,
    val estimatedPickupAtEpochMs: Long? = null,
    val estimatedDeliveryAtEpochMs: Long? = null,
    val driverMessage: String? = null,
    val includesLoading: Boolean = false,
    val includesUnloading: Boolean = false,
    val validUntilEpochMs: Long? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val driverRating: Float? = null,
    val driverCompletedShipments: Int = 0,
    val driverName: String? = null,
    val driverVehiclePlate: String? = null,
    val driverIsVerified: Boolean = false,
    val driverRecentCancellationRate: Float = 0f,
    val driverPhone: String? = null
) {

    /** Computed two-tier driver trust badge shared with Stage 4 Smart Wave Dispatch ranking. */
    val driverBadgeTier: DriverBadgeTier
        get() = DriverBadgeEvaluator.evaluate(
            isKycApproved = driverIsVerified,
            rating = driverRating,
            completedShipments = driverCompletedShipments,
            recentCancellationRate = driverRecentCancellationRate,
        )
    init {
        require(id.isNotBlank()) { "Bid id must not be blank" }
        require(shipmentId.isNotBlank()) { "Shipment id must not be blank" }
        require(driverId.isNotBlank()) { "Driver id must not be blank" }
        require(amount.minorUnits > 0) { "Bid amount must be positive" }
        require(driverCompletedShipments >= 0) { "Completed shipments must not be negative" }
        require(driverRating == null || driverRating in 0f..5f) { "Rating must be in [0,5]: $driverRating" }
        require(
            estimatedPickupAtEpochMs == null || estimatedDeliveryAtEpochMs == null ||
                estimatedPickupAtEpochMs <= estimatedDeliveryAtEpochMs
        ) { "Estimated pickup must be before estimated delivery" }
        require(
            validUntilEpochMs == null || validUntilEpochMs >= createdAtEpochMs
        ) { "Valid-until must not be before creation" }
    }

    fun isStillValid(nowEpochMs: Long = System.currentTimeMillis()): Boolean =
        status == BidStatus.PENDING && (validUntilEpochMs == null || validUntilEpochMs > nowEpochMs)

    fun withStatus(newStatus: BidStatus, nowEpochMs: Long = System.currentTimeMillis()): Bid =
        copy(status = newStatus, updatedAtEpochMs = nowEpochMs)
}

enum class BidStatus(
    val labelAr: String,
    val labelEn: String
) {
    PENDING("قيد الانتظار", "Pending"),
    ACCEPTED("مقبول", "Accepted"),
    REJECTED("مرفوض", "Rejected"),
    WITHDRAWN("مسحوب", "Withdrawn"),
    EXPIRED("منتهٍ", "Expired");

    companion object {
        fun fromWire(value: String?): BidStatus? =
            entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) }
    }
}

val BidStatus.label: String
    get() = if (com.tajalhowah.myapplication.ui.components.LocaleHelper.isArabicLocale()) labelAr else labelEn
