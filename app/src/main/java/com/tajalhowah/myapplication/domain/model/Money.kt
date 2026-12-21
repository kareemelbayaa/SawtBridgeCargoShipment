package com.tajalhowah.myapplication.domain.model

import java.util.Currency

/**
 * مبلغ مالي بعملة صريحة. لا نستخدم Double للمال في أي طبقة.
 * [minorUnits] هي أصغر وحدة (قرش/سنت)، مثلاً 100 = 1.00
 */
data class Money(val minorUnits: Long, val currencyCode: String = DEFAULT_CURRENCY) {

    init {
        require(currencyCode.length == 3) { "Currency code must be ISO-4217 (3 letters): $currencyCode" }
        require(runCatching { Currency.getInstance(currencyCode.uppercase()) }.isSuccess) {
            "Unknown currency code: $currencyCode"
        }
    }

    val currency: Currency get() = Currency.getInstance(currencyCode.uppercase())

    /** القيمة العشرية للعرض فقط — لا تستخدمها في الحسابات. */
    val amount: Double get() = minorUnits / 100.0

    operator fun plus(other: Money): Money {
        requireSameCurrency(other)
        return Money(minorUnits + other.minorUnits, currencyCode)
    }

    operator fun minus(other: Money): Money {
        requireSameCurrency(other)
        return Money(minorUnits - other.minorUnits, currencyCode)
    }

    operator fun compareTo(other: Money): Int {
        requireSameCurrency(other)
        return minorUnits.compareTo(other.minorUnits)
    }

    fun isGreaterThan(other: Money): Boolean = this > other
    fun isLessThan(other: Money): Boolean = this < other

    private fun requireSameCurrency(other: Money) {
        require(currencyCode.equals(other.currencyCode, ignoreCase = true)) {
            "Currency mismatch: $currencyCode vs ${other.currencyCode}"
        }
    }

    companion object {
        const val DEFAULT_CURRENCY = "EGP"

        fun ofMajor(amount: Double, currencyCode: String = DEFAULT_CURRENCY): Money =
            Money(Math.round(amount * 100), currencyCode)

        fun zero(currencyCode: String = DEFAULT_CURRENCY) = Money(0, currencyCode)
    }
}
