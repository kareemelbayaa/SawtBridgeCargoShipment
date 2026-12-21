package com.tajalhowah.myapplication.data.auth

import android.content.Context
import android.content.SharedPreferences
import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.DriverProfile
import com.tajalhowah.myapplication.domain.model.User
import com.tajalhowah.myapplication.domain.model.UserRole
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.SessionStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * مصادقة محلية تحاكي السيرفر — تُستخدم حتى ربط الباك إند الحقيقي.
 * الحسابات التجريبية المزروعة:
 * - عميل: 01000000001 / 123456  (cust-demo — الشحنات التجريبية الحالية)
 * - سائق: 01000000002 / 123456  (driver-demo)
 * أي رقم هاتف مسجل عند التسجيل يُحفظ محليًا ويمكن الدخول به لاحقًا عبر إعادة تشغيل التطبيق.
 */
@Singleton
class InMemoryAuthRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sessionStore: SessionStore,
) : AuthRepository {

    override val session: Flow<AuthSession?> = sessionStore.sessionFlow

    private data class StoredAccount(
        val user: User,
        val password: String,
        val driverProfile: DriverProfile? = null,
    )

    private val prefs: SharedPreferences = context.getSharedPreferences("auth_accounts", Context.MODE_PRIVATE)
    private val accounts: MutableMap<String, StoredAccount> = mutableMapOf()

    init {
        loadAccounts()
        seedDemoAccounts()
    }

    private fun JSONObject.optStringNullable(key: String): String? {
        return if (!has(key) || isNull(key)) null else optString(key, "").takeIf { it.isNotBlank() }
    }

    private fun JSONObject.optDoubleNullable(key: String): Double? {
        return if (!has(key) || isNull(key)) null else optDouble(key, Double.NaN).takeIf { !it.isNaN() }
    }

    private fun loadAccounts() {
        val json = prefs.getString("accounts", null) ?: return
        try {
            val root = JSONObject(json)
            val keys = root.keys()
            while (keys.hasNext()) {
                val phone = keys.next()
                val accountJson = root.getJSONObject(phone)
                val userJson = accountJson.getJSONObject("user")
                val phoneOpt = userJson.optString("phone")
                val user = User(
                    id = userJson.getString("id"),
                    name = userJson.getString("name"),
                    phone = phoneOpt.takeIf { it.isNotBlank() },
                    role = UserRole.fromWire(userJson.optString("role")) ?: UserRole.CUSTOMER,
                    isVerified = userJson.optBoolean("is_verified", false),
                    rating = userJson.optDoubleNullable("rating")?.toFloat(),
                    completedShipments = userJson.optInt("completed_shipments", 0),
                    createdAtEpochMs = userJson.optLong("created_at", System.currentTimeMillis()),
                )
                val password = accountJson.getString("password")
                val profileJson = accountJson.optJSONObject("driver_profile")
                val profile = if (profileJson != null) {
                    DriverProfile(
                        userId = profileJson.getString("user_id"),
                        vehicleType = VehicleType.entries.firstOrNull {
                            it.name.equals(profileJson.optString("vehicle_type"), ignoreCase = true)
                        } ?: VehicleType.OTHER,
                        vehiclePlate = profileJson.optStringNullable("vehicle_plate"),
                        isAvailable = profileJson.optBoolean("is_available", true),
                        rating = profileJson.optDoubleNullable("rating")?.toFloat(),
                        completedShipments = profileJson.optInt("completed_shipments", 0),
                    )
                } else null
                accounts[phone] = StoredAccount(user, password, profile)
            }
        } catch (e: Exception) {
            // Corrupted accounts file — start fresh
        }
    }

    private fun saveAccount(phone: String, account: StoredAccount) {
        prefs.edit().putString("accounts", accountsToJson()).apply()
    }

    private fun accountsToJson(): String {
        val root = JSONObject()
        accounts.forEach { (phone, account) ->
            val userJson = JSONObject().apply {
                put("id", account.user.id)
                put("name", account.user.name)
                put("phone", account.user.phone ?: JSONObject.NULL)
                put("role", account.user.role.name)
                put("is_verified", account.user.isVerified)
                put("rating", account.user.rating ?: JSONObject.NULL)
                put("completed_shipments", account.user.completedShipments)
                put("created_at", account.user.createdAtEpochMs)
            }
            val accountJson = JSONObject().apply {
                put("user", userJson)
                put("password", account.password)
                account.driverProfile?.let { profile ->
                    put("driver_profile", JSONObject().apply {
                        put("user_id", profile.userId)
                        put("vehicle_type", profile.vehicleType.name)
                        put("vehicle_plate", profile.vehiclePlate ?: JSONObject.NULL)
                        put("is_available", profile.isAvailable)
                        put("rating", profile.rating ?: JSONObject.NULL)
                        put("completed_shipments", profile.completedShipments)
                    })
                }
            }
            root.put(phone, accountJson)
        }
        return root.toString()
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
        val storedAccount = StoredAccount(user, password, profile)
        accounts[phone] = storedAccount
        saveAccount(phone, storedAccount)
        val session = storedAccount.toSession()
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
