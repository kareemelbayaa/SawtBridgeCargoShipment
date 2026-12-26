package com.tajalhowah.myapplication.domain.repository

import com.tajalhowah.myapplication.domain.model.TripNotificationPayload

interface ShipmentAlertNotifier {
    fun notifyNavigationStarted(payload: TripNotificationPayload): Boolean
    fun notifyPickupArrival(shipmentId: String): Boolean
}
