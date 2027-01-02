package com.tajalhowah.myapplication.domain.repository

import androidx.annotation.StringRes

/**
 * Emits localized trip lifecycle notifications (in-app local notifications).
 * Implementations must be fail-safe: notification delivery problems must never break business flows.
 */
interface TripEventNotifier {
    fun notifyEvent(
        notificationId: String,
        @StringRes titleRes: Int,
        @StringRes bodyRes: Int,
        titleArgs: List<Any> = emptyList(),
        bodyArgs: List<Any> = emptyList(),
        shipmentId: String? = null,
        winchRequestId: String? = null,
    ): Boolean
}

/** Default no-op implementation used for constructor defaults and tests. */
object NoOpTripEventNotifier : TripEventNotifier {
    override fun notifyEvent(
        notificationId: String,
        @StringRes titleRes: Int,
        @StringRes bodyRes: Int,
        titleArgs: List<Any>,
        bodyArgs: List<Any>,
        shipmentId: String?,
        winchRequestId: String?,
    ): Boolean = false
}
