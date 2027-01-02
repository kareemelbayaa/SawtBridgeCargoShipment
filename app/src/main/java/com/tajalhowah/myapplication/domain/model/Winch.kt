package com.tajalhowah.myapplication.domain.model

import com.tajalhowah.myapplication.ui.components.LocaleHelper

enum class WinchStatus(val labelAr: String, val labelEn: String) {
    PENDING_BIDS("بانتظار العروض", "Pending bids"),
    ACCEPTED("تم القبول", "Accepted"),
    IN_TRANSIT("في الطريق", "In transit"),
    RESCUED("تم الإنقاذ", "Rescued"),
    COMPLETED("مكتمل", "Completed"),
    CANCELLED("ملغي", "Cancelled");

    val label: String
        get() = if (LocaleHelper.isArabicLocale()) labelAr else labelEn
}

data class WinchRequest(
    val id: String,
    val customerId: String,
    val pickupLocation: ShipmentLocation,
    val dropoffLocation: ShipmentLocation?,
    val status: WinchStatus = WinchStatus.PENDING_BIDS,
    val vehicleType: VehicleType = VehicleType.WINCH,
    val acceptedBidId: String? = null,
    val assignedDriverId: String? = null,
    val finalPrice: Money? = null,
    val driverCurrentLocation: DriverLocation? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

data class WinchBid(
    val id: String,
    val requestId: String,
    val driverId: String,
    val amount: Money,
    val createdAtEpochMs: Long,
    val status: BidStatus = BidStatus.PENDING,
    val updatedAtEpochMs: Long = createdAtEpochMs,
    val driverName: String? = null,
    val driverRating: Float? = null,
    val driverCompletedShipments: Int = 0,
    val driverVehiclePlate: String? = null,
    val driverPhone: String? = null,
)

data class IncomingWinchOffer(
    val request: WinchRequest,
    val bid: WinchBid,
)
