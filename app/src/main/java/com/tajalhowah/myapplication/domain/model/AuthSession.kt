package com.tajalhowah.myapplication.domain.model

enum class UserRole(val labelAr: String, val labelEn: String) {
    CUSTOMER("عميل", "Customer"),
    DRIVER("سائق", "Driver"),
    ADMIN("مدير", "Admin");

    companion object {
        fun fromWire(value: String?): UserRole? =
            entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) }
    }
}

val UserRole.label: String
    get() = if (com.tajalhowah.myapplication.ui.components.LocaleHelper.isArabicLocale()) labelAr else labelEn

/**
 * Represents an authenticated user session persisting across UI transitions.
 */
data class AuthSession(
    val user: User,
    val driverProfile: DriverProfile? = null,
    val accessToken: String,
    val refreshToken: String? = null,
    val expiresAtEpochMs: Long? = null
) {
    val userId: String get() = user.id
    val role: UserRole get() = user.role
    val isDriver: Boolean get() = user.role == UserRole.DRIVER
    val isCustomer: Boolean get() = user.role == UserRole.CUSTOMER

    fun isExpired(nowEpochMs: Long = System.currentTimeMillis()): Boolean =
        expiresAtEpochMs != null && expiresAtEpochMs <= nowEpochMs
}

object PhoneValidator {
    private val phoneRegex = Regex("^\\+?[0-9]{8,15}$")
    private val egyptMobileRegex = Regex("^\\+?20(10|11|12|15)\\d{8}$")

    fun normalize(raw: String): String = raw.trim().replace(Regex("[\\s-]"), "")

    fun isValid(raw: String): Boolean {
        val normalized = normalize(raw)
        if (!phoneRegex.matches(normalized)) return false
        if (normalized.startsWith("+20") || (normalized.startsWith("20") && normalized.length == 12)) {
            return egyptMobileRegex.matches(normalized)
        }
        return true
    }

    fun isEgyptianMobile(raw: String): Boolean = egyptMobileRegex.matches(normalize(raw))

    fun errorMessage(raw: String): String? = when {
        raw.isBlank() -> "رقم الهاتف مطلوب"
        !isValid(raw) -> "رقم هاتف غير صحيح — تأكد من الرقم أو رمز الدولة"
        else -> null
    }
}

object PasswordValidator {
    const val MIN_LENGTH = 6

    fun errorMessage(password: String): String? = when {
        password.isEmpty() -> "كلمة المرور مطلوبة"
        password.length < MIN_LENGTH -> "كلمة المرور يجب أن تكون $MIN_LENGTH أحرف على الأقل"
        else -> null
    }
}
