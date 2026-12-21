package com.tajalhowah.myapplication.domain.model

data class User(
    val id: String,
    val name: String,
    val phone: String? = null,
    val email: String? = null,
    val avatarUrl: String? = null,
    val role: UserRole = UserRole.CUSTOMER,
    val isVerified: Boolean = false,
    val rating: Float? = null,
    val completedShipments: Int = 0,
    val createdAtEpochMs: Long
) {
    init {
        require(id.isNotBlank()) { "User id must not be blank" }
        require(name.isNotBlank()) { "User name must not be blank" }
        require(rating == null || rating in 0f..5f) { "Rating must be in [0,5]: $rating" }
        require(completedShipments >= 0) { "Completed shipments must not be negative" }
    }
}

data class DriverProfile(
    val userId: String,
    val vehicleId: String? = null,
    val vehicleType: VehicleType,
    val vehiclePlate: String? = null,
    val vehicleCapacityKg: Double? = null,
    val licenseNumber: String? = null,
    val isAvailable: Boolean = true,
    val rating: Float? = null,
    val completedShipments: Int = 0,
    val currentLocation: DriverLocation? = null
) {
    init {
        require(userId.isNotBlank()) { "Driver user id must not be blank" }
        require(vehicleCapacityKg == null || vehicleCapacityKg > 0) { "Vehicle capacity must be positive" }
        require(rating == null || rating in 0f..5f) { "Rating must be in [0,5]: $rating" }
        require(completedShipments >= 0) { "Completed shipments must not be negative" }
    }
}
