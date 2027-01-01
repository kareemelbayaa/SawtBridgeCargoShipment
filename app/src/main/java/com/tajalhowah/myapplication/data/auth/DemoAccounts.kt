package com.tajalhowah.myapplication.data.auth

import com.tajalhowah.myapplication.domain.model.DriverProfile
import com.tajalhowah.myapplication.domain.model.User
import com.tajalhowah.myapplication.domain.model.UserRole
import com.tajalhowah.myapplication.domain.model.VehicleType

data class DemoAccountSeed(
    val phone: String,
    val password: String,
    val user: User,
    val driverProfile: DriverProfile? = null,
)

/**
 * Pure-Kotlin definition of the demo accounts seeded by [InMemoryAuthRepository].
 * Kept free of Android dependencies so it can be unit-tested on the JVM.
 */
object DemoAccounts {
    const val CUSTOMER_PHONE = "01000000001"
    const val DRIVER_PHONE = "01000000002"
    const val WINCH_DRIVER_PHONE = "01000000003"
    const val PASSWORD = "123456"

    const val CUSTOMER_ID = "cust-demo"
    const val DRIVER_ID = "driver-demo"
    const val WINCH_DRIVER_ID = "driver-winch-demo"

    fun seeds(now: Long = System.currentTimeMillis()): List<DemoAccountSeed> = listOf(
        DemoAccountSeed(
            phone = CUSTOMER_PHONE,
            password = PASSWORD,
            user = User(
                id = CUSTOMER_ID,
                name = "عميل تجريبي",
                phone = CUSTOMER_PHONE,
                role = UserRole.CUSTOMER,
                isVerified = true,
                createdAtEpochMs = now,
            ),
        ),
        DemoAccountSeed(
            phone = DRIVER_PHONE,
            password = PASSWORD,
            user = User(
                id = DRIVER_ID,
                name = "Ahmed M.",
                phone = DRIVER_PHONE,
                role = UserRole.DRIVER,
                isVerified = true,
                rating = 4.8f,
                completedShipments = 42,
                createdAtEpochMs = now,
            ),
            driverProfile = DriverProfile(
                userId = DRIVER_ID,
                vehicleType = VehicleType.BOX_TRUCK,
                vehiclePlate = "أ ب ج 1234",
                isAvailable = true,
                rating = 4.8f,
                completedShipments = 42,
            ),
        ),
        DemoAccountSeed(
            phone = WINCH_DRIVER_PHONE,
            password = PASSWORD,
            user = User(
                id = WINCH_DRIVER_ID,
                name = "Karim W.",
                phone = WINCH_DRIVER_PHONE,
                role = UserRole.DRIVER,
                isVerified = true,
                rating = 4.9f,
                completedShipments = 18,
                createdAtEpochMs = now,
            ),
            driverProfile = DriverProfile(
                userId = WINCH_DRIVER_ID,
                vehicleType = VehicleType.WINCH,
                vehiclePlate = "و ن ش 4567",
                isAvailable = true,
                rating = 4.9f,
                completedShipments = 18,
            ),
        ),
    )
}
