package com.tajalhowah.myapplication.testing

import androidx.annotation.StringRes
import com.tajalhowah.myapplication.domain.repository.TripEventNotifier

/** Test fake that never delivers notifications. */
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
