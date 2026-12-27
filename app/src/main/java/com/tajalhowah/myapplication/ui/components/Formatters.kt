package com.tajalhowah.myapplication.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.Money
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val arabicEgypt = Locale.forLanguageTag("ar-EG")

    private fun isAr(): Boolean = com.tajalhowah.myapplication.ui.components.LocaleHelper.isArabicLocale()

    fun money(money: Money?): String {
        if (money == null) return "—"
        val major = money.minorUnits.toDouble() / 100.0
        val numberFormat = if (isAr()) {
            NumberFormat.getNumberInstance(arabicEgypt)
        } else {
            NumberFormat.getNumberInstance(Locale.US)
        }
        val formattedNumber = if (major % 1.0 == 0.0) {
            numberFormat.format(major.toLong())
        } else {
            numberFormat.apply {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }.format(major)
        }
        return "$formattedNumber ${money.currencyCode}"
    }

    fun dateTime(epochMs: Long?): String {
        if (epochMs == null) return "—"
        val format = if (isAr()) {
            SimpleDateFormat("d MMMM yyyy • hh:mm a", arabicEgypt)
        } else {
            SimpleDateFormat("d MMM yyyy • hh:mm a", Locale.US)
        }
        return format.format(Date(epochMs))
    }

    fun date(epochMs: Long?): String {
        if (epochMs == null) return "—"
        val format = if (isAr()) {
            SimpleDateFormat("d MMM yyyy", arabicEgypt)
        } else {
            SimpleDateFormat("d MMM yyyy", Locale.US)
        }
        return format.format(Date(epochMs))
    }

    @Composable
    fun timeAgo(epochMs: Long, now: Long = System.currentTimeMillis()): String {
        val diff = (now - epochMs).coerceAtLeast(0L)
        val minutes = diff / 60_000L
        return when {
            minutes < 1 -> {
                val arKey = R.string.now_ar
                val enKey = R.string.now_en
                if (isAr()) stringResource(arKey) else stringResource(enKey)
            }
            minutes < 60 -> {
                val arKey = R.string.since_minutes_ar
                val enKey = R.string.since_minutes_en
                if (isAr()) stringResource(arKey, minutes) else stringResource(enKey, minutes)
            }
            minutes < 60 * 24 -> {
                val arKey = R.string.since_hours_ar
                val enKey = R.string.since_hours_en
                if (isAr()) stringResource(arKey, minutes / 60) else stringResource(enKey, minutes / 60)
            }
            else -> {
                val arKey = R.string.since_days_ar
                val enKey = R.string.since_days_en
                if (isAr()) stringResource(arKey, minutes / (60 * 24)) else stringResource(enKey, minutes / (60 * 24))
            }
        }
    }

    fun weightKg(kg: Double?, context: android.content.Context? = null): String {
        val ctx = context ?: try { android.app.Application().applicationContext } catch (_: Throwable) { null }
        return kg?.let { "${formatDecimal(it)} ${ctx?.getString(R.string.unit_weight_kg) ?: "kg"}" } ?: "—"
    }

    fun distanceKm(km: Double?, context: android.content.Context? = null): String {
        if (km == null) return "—"
        val ctx = context ?: try { android.app.Application().applicationContext } catch (_: Throwable) { null }
        return "${formatDecimal(km)} ${ctx?.getString(R.string.unit_distance_km) ?: "km"}"
    }

    @Composable
    fun durationMinutes(minutes: Int?): String = minutes?.let {
        when {
            it < 60 -> {
                val arKey = R.string.minute_ar
                val enKey = R.string.minute_en
                if (isAr()) stringResource(arKey, it) else stringResource(enKey, it)
            }
            it % 60 == 0 -> {
                val arKey = R.string.hour_ar
                val enKey = R.string.hour_en
                if (isAr()) stringResource(arKey, it / 60) else stringResource(enKey, it / 60)
            }
            else -> {
                val arKey = R.string.hours_minutes_ar
                val enKey = R.string.hours_minutes_en
                if (isAr()) {
                    stringResource(arKey, it / 60, it % 60)
                } else {
                    val hours = it / 60
                    val minutes = it % 60
                    val hourLabel = if (hours == 1) "hour" else "hours"
                    val minuteLabel = if (minutes == 1) "minute" else "minutes"
                    "$hours $hourLabel and $minutes $minuteLabel"
                }
            }
        }
    } ?: "—"

    fun rating(value: Float?): String = value?.let { String.format(Locale.US, "%.1f", it) } ?: "—"

    private fun formatDecimal(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString()
        else String.format(Locale.US, "%.1f", value)
}
