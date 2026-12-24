package com.tajalhowah.myapplication.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.DriverProfile
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.User
import com.tajalhowah.myapplication.domain.model.UserRole
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.repository.SessionStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionStoreImpl @Inject constructor(
    @ApplicationContext context: Context,
) : SessionStore {

    private val prefs: SharedPreferences = runCatching {
        @Suppress("DEPRECATION")
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        @Suppress("DEPRECATION")
        EncryptedSharedPreferences.create(
            context,
            FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }.getOrElse { e ->
        throw IllegalStateException("Failed to initialize EncryptedSharedPreferences for secure session persistence", e)
    }

    private val _flow = MutableStateFlow<AuthSession?>(
        runCatching {
            val json = prefs.getString(FILE_NAME, null)
            if (json != null) AuthSessionJson.fromJson(JSONObject(json)) else null
        }.getOrNull()
    )

    override val sessionFlow: Flow<AuthSession?> = _flow

    override suspend fun save(session: AuthSession) {
        val json = AuthSessionJson.toJson(session)
        prefs.edit().putString(FILE_NAME, json).apply()
        _flow.value = session
    }

    override suspend fun clear() {
        prefs.edit().remove(FILE_NAME).apply()
        _flow.value = null
    }

    override suspend fun load(): AuthSession? {
        val json = prefs.getString(FILE_NAME, null) ?: return null
        return runCatching { AuthSessionJson.fromJson(JSONObject(json)) }.getOrNull()
    }

    private companion object {
        const val FILE_NAME = "sawt_bridge_session"
    }
}

object AuthSessionJson {

    fun toJson(session: AuthSession): String {
        val root = JSONObject()
        root.put("access_token", session.accessToken)
        root.put("refresh_token", session.refreshToken ?: JSONObject.NULL)
        root.put("expires_at", session.expiresAtEpochMs ?: JSONObject.NULL)
        root.put("user", UserJson.toJson(session.user))
        session.driverProfile?.let { root.put("driver_profile", DriverProfileJson.toJson(it)) }
        return root.toString()
    }

    fun fromJson(root: JSONObject): AuthSession {
        val user = UserJson.fromJson(root.getJSONObject("user"))
        val profile = root.optJSONObject("driver_profile")?.let { DriverProfileJson.fromJson(it) }
        return AuthSession(
            user = user,
            driverProfile = profile,
            accessToken = root.getString("access_token"),
            refreshToken = root.optStringOrNull("refresh_token"),
            expiresAtEpochMs = root.optLongOrNull("expires_at"),
        )
    }
}

object UserJson {
    fun toJson(user: User): JSONObject = JSONObject().apply {
        put("id", user.id)
        put("name", user.name)
        put("phone", user.phone ?: JSONObject.NULL)
        put("email", user.email ?: JSONObject.NULL)
        put("avatar_url", user.avatarUrl ?: JSONObject.NULL)
        put("role", user.role.name)
        put("is_verified", user.isVerified)
        put("rating", user.rating?.toDouble() ?: JSONObject.NULL)
        put("completed_shipments", user.completedShipments)
        put("created_at", user.createdAtEpochMs)
    }

    fun fromJson(json: JSONObject): User = User(
        id = json.getString("id"),
        name = json.getString("name"),
        phone = json.optStringOrNull("phone"),
        email = json.optStringOrNull("email"),
        avatarUrl = json.optStringOrNull("avatar_url"),
        role = UserRole.fromWire(json.optString("role")) ?: UserRole.CUSTOMER,
        isVerified = json.optBoolean("is_verified", false),
        rating = json.optDoubleOrNull("rating")?.toFloat(),
        completedShipments = json.optInt("completed_shipments", 0),
        createdAtEpochMs = json.optLong("created_at", System.currentTimeMillis()),
    )
}

object DriverProfileJson {
    fun toJson(profile: DriverProfile): JSONObject = JSONObject().apply {
        put("user_id", profile.userId)
        put("vehicle_id", profile.vehicleId ?: JSONObject.NULL)
        put("vehicle_type", profile.vehicleType.name)
        put("vehicle_plate", profile.vehiclePlate ?: JSONObject.NULL)
        put("vehicle_capacity_kg", profile.vehicleCapacityKg ?: JSONObject.NULL)
        put("license_number", profile.licenseNumber ?: JSONObject.NULL)
        put("is_available", profile.isAvailable)
        put("rating", profile.rating?.toDouble() ?: JSONObject.NULL)
        put("completed_shipments", profile.completedShipments)
        profile.currentLocation?.let { loc ->
            put("current_location", JSONObject().apply {
                put("lat", loc.point.latitude)
                put("lng", loc.point.longitude)
                put("label", loc.point.addressLabel ?: JSONObject.NULL)
                put("bearing", loc.bearingDegrees?.toDouble() ?: JSONObject.NULL)
                put("speed", loc.speedKmh?.toDouble() ?: JSONObject.NULL)
                put("updated_at", loc.updatedAtEpochMs)
            })
        }
    }

    fun fromJson(json: JSONObject): DriverProfile = DriverProfile(
        userId = json.getString("user_id"),
        vehicleId = json.optStringOrNull("vehicle_id"),
        vehicleType = VehicleType.entries.firstOrNull {
            it.name.equals(json.optString("vehicle_type"), ignoreCase = true)
        } ?: VehicleType.OTHER,
        vehiclePlate = json.optStringOrNull("vehicle_plate"),
        vehicleCapacityKg = json.optDoubleOrNull("vehicle_capacity_kg"),
        licenseNumber = json.optStringOrNull("license_number"),
        isAvailable = json.optBoolean("is_available", true),
        currentLocation = json.optJSONObject("current_location")?.let { loc ->
            DriverLocation(
                point = GeoPoint(
                    latitude = loc.getDouble("lat"),
                    longitude = loc.getDouble("lng"),
                    addressLabel = loc.optStringOrNull("label"),
                ),
                bearingDegrees = loc.optDoubleOrNull("bearing")?.toFloat(),
                speedKmh = loc.optDoubleOrNull("speed")?.toFloat(),
                updatedAtEpochMs = loc.optLong("updated_at", System.currentTimeMillis()),
            )
        },
        rating = json.optDoubleOrNull("rating")?.toFloat(),
        completedShipments = json.optInt("completed_shipments", 0),
    )
}

private fun JSONObject.optStringOrNull(key: String): String? {
    if (!has(key) || isNull(key)) return null
    val value = optString(key, "")
    return value.takeIf { it.isNotBlank() && it != "null" }
}

private fun JSONObject.optDoubleOrNull(key: String): Double? {
    if (!has(key) || isNull(key)) return null
    return optDouble(key, Double.NaN).takeIf { !it.isNaN() }
}

private fun JSONObject.optLongOrNull(key: String): Long? {
    if (!has(key) || isNull(key)) return null
    return optLong(key, -1L).takeIf { it >= 0 }
}
