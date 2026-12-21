package com.tajalhowah.myapplication.data.repository

import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.DriverProfile
import com.tajalhowah.myapplication.domain.model.User
import com.tajalhowah.myapplication.domain.model.VehicleType
import kotlinx.coroutines.flow.Flow

/**
 * Domain-layer interface defining the contract for authentication operations.
 * All auth-related operations (login, register, logout, session management)
 * should go through this interface, keeping the domain layer independant
 * from data source implementations.
 *
 * Implementations:
 *   - InMemoryAuthRepository: Local mock using encrypted shared preferences
 *   - RemoteAuthRepository: Production backend API (future implementation)
 *
 * Flow-based methods return cold Flows that emit items when state changes.
 * Suspend functions return Result<T> for error handling without throwing exceptions.
 *
 * Usage in ViewModels:
 *   - Observe sessionFlow to track login state and route accordingly
 *   - Call loginWithPhone/register/logout as needed
 *   - Use currentUser() to get the current user profile
 *
 * Usage in UseCases:
 *   - ObserveSessionUseCase wraps this interface for the UI layer
 *   - LoginWithPhoneUseCase, RegisterUseCase, LogoutUseCase delegate here
 */
interface AuthRepository {

    /** Emits the current auth session, or null if not logged in */
    val session: Flow<AuthSession?>

    /** Returns the current user profile, or null if not logged in */
    suspend fun currentUser(): User?

    /** Attempts to log in with phone number and password.
     *  Validates inputs via PhoneValidator/PasswordValidator before calling backend.
     *
     * @param phone    The user's phone number (Egyptian format preferred: 010xxxxxxxx)
     * @param password The user's password (minimum 6 characters)
     * @return Result<AuthSession> Success with session on correct credentials,
     *         Failure with descriptive error message on failure
     */
    suspend fun loginWithPhone(phone: String, password: String): Result<AuthSession>

    /** Registers a new user account.
     *  Validates that phone is not already registered, password meets requirements,
     *   and optional driver fields are provided if isDriver=true.
     *
     * @param name         Full user name
     * @param phone        User's phone number
     * @param password     Password (minimum 6 characters)
     * @param isDriver     Whether this is a driver account
     * @param vehicleType  Required if isDriver=true (vehicle type the driver operates)
     * @param vehiclePlate Optional vehicle license plate number
     * @return Result<AuthSession> Success with new session on success,
     *         Failure with descriptive error message on failure
     */
    suspend fun register(
        name: String,
        phone: String,
        password: String,
        isDriver: Boolean,
        vehicleType: VehicleType? = null,
        vehiclePlate: String? = null,
    ): Result<AuthSession>

    /** Logs out the current user, clearing the stored session.
     *  Emits null in the session flow and clears encrypted preferences.
     */
    suspend fun logout()

    /** Updates the driver's profile (vehicle, license, availability status).
     *  Only callable when user is logged in as a driver.
     *
     * @param profile The new driver profile information
     * @return Result<DriverProfile> Success with updated profile, Failure on error
     */
    suspend fun updateDriverProfile(profile: DriverProfile): Result<DriverProfile>

    /** Sets the driver's availability status (available/unavailable).
     *  Only callable when user is logged in as a driver.
     *
     * @param available True if the driver is available for shipments, false otherwise
     * @return Result<Unit> Success on status update, Failure on error
     */
    suspend fun setDriverAvailable(available: Boolean): Result<Unit>
}
