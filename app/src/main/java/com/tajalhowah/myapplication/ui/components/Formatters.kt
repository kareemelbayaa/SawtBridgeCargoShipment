package com.tajalhowah.myapplication.ui.components

import com.tajalhowah.myapplication.domain.model.Money
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val arabicEgypt = Locale.forLanguageTag("ar-EG")

    fun money(money: Money?): String {
        if (money == null) return "—"
        val major = money.minorUnits.toDouble() / 100.0
        val number = if (major % 1.0 == 0.0) {
            NumberFormat.getNumberInstance(arabicEgypt).format(major.toLong())
        } else {
            NumberFormat.getNumberInstance(arabicEgypt).apply {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }.format(major)
        }
        return "$number ${money.currencyCode}"
    }

    fun dateTime(epochMs: Long?): String {
        if (epochMs == null) return "—"
        return SimpleDateFormat("d MMMM yyyy • hh:mm a", arabicEgypt).format(Date(epochMs))
    }

    fun date(epochMs: Long?): String {
        if (epochMs == null) return "—"
        return SimpleDateFormat("d MMM yyyy", arabicEgypt).format(Date(epochMs))
    }

    fun timeAgo(epochMs: Long, now: Long = System.currentTimeMillis()): String {
        val diff = (now - epochMs).coerceAtLeast(0L)
        val minutes = diff / 60_000L
        return when {
            minutes < 1 -> "الآن"
            minutes < 60 -> "منذ $minutes دقيقة"
            minutes < 60 * 24 -> "منذ ${minutes / 60} ساعة"
            else -> "منذ ${minutes / (60 * 24)} يوم"
        }
    }

    fun weightKg(kg: Double?): String = kg?.let { "${formatDecimal(it)} كجم" } ?: "—"

    fun distanceKm(km: Double?): String {
        if (km == null) return "—"
        val unit = if (Locale.getDefault().language.equals("ar", ignoreCase = true)) "كم" else "km"
        return "${formatDecimal(km)} $unit"
    }

    fun durationMinutes(minutes: Int?): String = minutes?.let {
        when {
            it < 60 -> "$it دقيقة"
            it % 60 == 0 -> "${it / 60} ساعة"
            else -> "${it / 60} ساعة و${it % 60} دقيقة"
        }
    } ?: "—"

    fun countdown(deadlineEpochMs: Long?, now: Long = System.currentTimeMillis()): String {
        if (deadlineEpochMs == null) return "بدون موعد نهائي"
        val remaining = deadlineEpochMs - now
        if (remaining <= 0) return "انتهى الوقت"
        val totalMinutes = remaining / 60_000L
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val minutes = totalMinutes % 60
        return when {
            days > 0 -> "تبقّى $days يوم و${hours} ساعة"
            hours > 0 -> "تبقّى $hours ساعة و$minutes دقيقة"
            else -> "تبقّى $minutes دقيقة"
        }
    }

    fun rating(value: Float?): String = value?.let { String.format(Locale.US, "%.1f", it) } ?: "—"

    private fun formatDecimal(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString()
        else String.format(Locale.US, "%.1f", value)
}
