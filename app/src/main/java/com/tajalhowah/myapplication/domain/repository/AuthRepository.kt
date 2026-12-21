package com.tajalhowah.myapplication.domain.repository

import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.DriverProfile
import com.tajalhowah.myapplication.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val session: Flow<AuthSession?>

    suspend fun currentUser(): User?

    suspend fun loginWithPhone(phone: String, password: String): Result<AuthSession>

    suspend fun register(
        name: String,
        phone: String,
        password: String,
        isDriver: Boolean,
        vehicleType: com.tajalhowah.myapplication.domain.model.VehicleType? = null,
        vehiclePlate: String? = null,
    ): Result<AuthSession>

    suspend fun logout()

    suspend fun updateDriverProfile(profile: DriverProfile): Result<DriverProfile>

    suspend fun setDriverAvailable(available: Boolean): Result<Unit>
}

