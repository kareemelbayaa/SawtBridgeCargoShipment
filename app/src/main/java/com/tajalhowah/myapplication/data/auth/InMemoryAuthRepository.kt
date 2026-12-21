package com.tajalhowah.myapplication.data.auth

import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.DriverProfile
import com.tajalhowah.myapplication.domain.model.User
import com.tajalhowah.myapplication.domain.model.UserRole
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.SessionStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * مصادقة محلية تحاكي السيرفر — تُستخدم حتى ربط الباك إند الحقيقي.
 * الحسابات التجريبية المزروعة:
 * - عميل: 01000000001 / 123456  (cust-demo — الشحنات التجريبية الحالية)
 * - سائق: 01000000002 / 123456  (driver-demo)
 * أي رقم هاتف مسجل عند التسجيل يُحفظ محليًا ويمكن الدخول به لاحقًا.
 */
@Singleton
class InMemoryAuthRepository @Inject constructor(
    private val sessionStore: SessionStore,
) : AuthRepository {

    override val session: Flow<AuthSession?> = sessionStore.sessionFlow

    private data class StoredAccount(
        val user: User,
        val password: String,
        val driverProfile: DriverProfile? = null,
    )

    private val accounts: MutableMap<String, StoredAccount> = mutableMapOf()

    init {
        seedDemoAccounts()
    }

    private fun seedDemoAccounts() {
        val now = System.currentTimeMillis()
        val demoCustomer = User(
            id = "cust-demo",
            name = "عميل تجريبي",
            phone = DEMO_CUSTOMER_PHONE,
            role = UserRole.CUSTOMER,
            isVerified = true,
            createdAtEpochMs = now,
        )
        accounts[DEMO_CUSTOMER_PHONE] = StoredAccount(demoCustomer, DEMO_PASSWORD)

        val demoDriver = User(
            id = "driver-demo",
            name = "سائق تجريبي",
            phone = DEMO_DRIVER_PHONE,
            role = UserRole.DRIVER,
            isVerified = true,
            rating = 4.8f,
            completedShipments = 42,
            createdAtEpochMs = now,
        )
        val profile = DriverProfile(
            userId = demoDriver.id,
            vehicleType = VehicleType.HEAVY_TRUCK,
            vehiclePlate = "أ ب ج 1234",
            isAvailable = true,
            rating = 4.8f,
            completedShipments = 42,
        )
        accounts[DEMO_DRIVER_PHONE] = StoredAccount(demoDriver, DEMO_PASSWORD, profile)
    }

    override suspend fun currentUser(): User? = sessionStore.load()?.user

    override suspend fun loginWithPhone(phone: String, password: String): Result<AuthSession> {
        delay(SIMULATED_LATENCY_MS)
        val account = accounts[phone]
            ?: return Result.failure(IllegalArgumentException("لا يوجد حساب بهذا الرقم — سجّل أولًا"))
        if (account.password != password) {
            return Result.failure(IllegalArgumentException("كلمة المرور غير صحيحة"))
        }
        val session = account.toSession()
        sessionStore.save(session)
        return Result.success(session)
    }

    override suspend fun register(
        name: String,
        phone: String,
        password: String,
        isDriver: Boolean,
        vehicleType: VehicleType?,
        vehiclePlate: String?,
    ): Result<AuthSession> {
        delay(SIMULATED_LATENCY_MS)
        if (accounts.containsKey(phone)) {
            return Result.failure(IllegalArgumentException("هذا الرقم مسجل مسبقًا — سجّل دخولك"))
        }
        if (isDriver && vehicleType == null) {
            return Result.failure(IllegalArgumentException("اختر نوع المركبة للسائق"))
        }
        val now = System.currentTimeMillis()
        val user = User(
            id = UUID.randomUUID().toString(),
            name = name,
            phone = phone,
            role = if (isDriver) UserRole.DRIVER else UserRole.CUSTOMER,
            createdAtEpochMs = now,
        )
        val profile = if (isDriver) {
            DriverProfile(
                userId = user.id,
                vehicleType = requireNotNull(vehicleType),
                vehiclePlate = vehiclePlate?.trim()?.ifBlank { null },
                isAvailable = true,
            )
        } else null
        accounts[phone] = StoredAccount(user, password, profile)
        val session = StoredAccount(user, password, profile).toSession()
        sessionStore.save(session)
        return Result.success(session)
    }

    override suspend fun logout() {
        delay(120)
        sessionStore.clear()
    }

    override suspend fun updateDriverProfile(profile: DriverProfile): Result<DriverProfile> {
        val current = sessionStore.load()
            ?: return Result.failure(IllegalStateException("لا توجد جلسة نشطة"))
        val updated = current.copy(driverProfile = profile)
        val phone = current.user.phone
        if (phone != null && accounts.containsKey(phone)) {
            accounts[phone] = accounts[phone]!!.copy(driverProfile = profile)
        }
        sessionStore.save(updated)
        return Result.success(profile)
    }

    override suspend fun setDriverAvailable(available: Boolean): Result<Unit> {
        val current = sessionStore.load()
            ?: return Result.failure(IllegalStateException("لا توجد جلسة نشطة"))
        val profile = current.driverProfile ?: return Result.failure(IllegalStateException("المستخدم ليس سائقًا"))
        updateDriverProfile(profile.copy(isAvailable = available))
        return Result.success(Unit)
    }

    private fun StoredAccount.toSession(): AuthSession = AuthSession(
        user = user,
        driverProfile = driverProfile,
        accessToken = "local-token-${user.id}-${System.currentTimeMillis()}",
        expiresAtEpochMs = System.currentTimeMillis() + SESSION_TTL_MS,
    )

    companion object {
        const val DEMO_CUSTOMER_PHONE = "01000000001"
        const val DEMO_DRIVER_PHONE = "01000000002"
        const val DEMO_PASSWORD = "123456"
        private const val SIMULATED_LATENCY_MS = 350L
        private const val SESSION_TTL_MS = 30L * 24 * 60 * 60 * 1000L
    }
}
