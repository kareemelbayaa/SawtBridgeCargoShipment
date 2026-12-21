package com.tajalhowah.myapplication.domain.usecase

import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.PasswordValidator
import com.tajalhowah.myapplication.domain.model.PhoneValidator
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveSessionUseCase(private val auth: AuthRepository) {
    operator fun invoke(): Flow<AuthSession?> = auth.session
}

class LoginWithPhoneUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(phone: String, password: String): Result<AuthSession> {
        PhoneValidator.errorMessage(phone)?.let { return Result.failure(IllegalArgumentException(it)) }
        PasswordValidator.errorMessage(password)?.let { return Result.failure(IllegalArgumentException(it)) }
        val normalized = PhoneValidator.normalize(phone)
        return auth.loginWithPhone(normalized, password)
    }
}

class RegisterUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(
        name: String,
        phone: String,
        password: String,
        isDriver: Boolean,
        vehicleType: VehicleType? = null,
        vehiclePlate: String? = null,
    ): Result<AuthSession> {
        if (name.isBlank()) return Result.failure(IllegalArgumentException("الاسم مطلوب"))
        PhoneValidator.errorMessage(phone)?.let { return Result.failure(IllegalArgumentException(it)) }
        PasswordValidator.errorMessage(password)?.let { return Result.failure(IllegalArgumentException(it)) }
        if (isDriver && vehicleType == null) {
            return Result.failure(IllegalArgumentException("اختر نوع المركبة للسائق"))
        }
        return auth.register(name.trim(), PhoneValidator.normalize(phone), password, isDriver, vehicleType, vehiclePlate)
    }
}

class LogoutUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke() = auth.logout()
}
