package com.tajalhowah.myapplication.domain.model

data class TripNotificationPayload(
    val shipmentId: String,
    val driverName: String,
    val driverRating: String,
    val vehicleType: String,
    val plateNumber: String,
    val phoneNumber: String,
)
