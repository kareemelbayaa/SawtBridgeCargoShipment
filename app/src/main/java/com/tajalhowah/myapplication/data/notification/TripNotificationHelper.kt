package com.tajalhowah.myapplication.data.notification

import android.Manifest
import android.media.AudioAttributes
import android.net.Uri
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.tajalhowah.myapplication.MainActivity
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.TripNotificationPayload

object TripNotificationHelper {
    const val EXTRA_SHIPMENT_ID = "extra_shipment_id"
    const val EXTRA_WINCH_REQUEST_ID = "extra_winch_request_id"
    const val EXTRA_OPEN_TRACKING = "extra_open_tracking"
    private const val CHANNEL_ID = "trip_updates_v3"

    fun hasRuntimePermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    fun hasPermission(context: Context): Boolean =
        hasRuntimePermission(context) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun post(context: Context, payload: TripNotificationPayload): Boolean {
        if (!hasPermission(context)) return false
        createChannelIfNeeded(context)

        val body = context.getString(
            R.string.trip_started_notification_body,
            payload.driverName,
            payload.driverRating,
            payload.vehicleType,
            payload.plateNumber,
            payload.phoneNumber,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_sawt_truck)
            .setContentTitle(context.getString(R.string.trip_started_notification_title))
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(trackingPendingIntent(context, payload.shipmentId, 0))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(soundUri(context))
            .build()

        return notify(context, payload.shipmentId.hashCode(), notification)
    }

    fun postPickupArrival(context: Context, shipmentId: String): Boolean {
        if (!hasPermission(context)) return false
        createChannelIfNeeded(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_sawt_truck)
            .setContentTitle(context.getString(R.string.driver_arrived_notification_title))
            .setContentText(context.getString(R.string.driver_arrived_notification_body))
            .setContentIntent(trackingPendingIntent(context, shipmentId, 1))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(soundUri(context))
            .build()
        return notify(context, shipmentId.hashCode() + 1, notification)
    }

    fun postEvent(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        shipmentId: String? = null,
        winchRequestId: String? = null,
    ): Boolean {
        if (!hasPermission(context)) return false
        createChannelIfNeeded(context)
        val contentIntent = when {
            !winchRequestId.isNullOrBlank() ->
                winchTrackingPendingIntent(context, winchRequestId, notificationId)
            !shipmentId.isNullOrBlank() ->
                trackingPendingIntent(context, shipmentId, notificationId)
            else -> launchPendingIntent(context, notificationId)
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_sawt_truck)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(soundUri(context))
            .build()
        return notify(context, notificationId, notification)
    }

    private fun soundUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.notif_truck}")

    private fun trackingPendingIntent(context: Context, shipmentId: String, requestOffset: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_SHIPMENT_ID, shipmentId)
            putExtra(EXTRA_OPEN_TRACKING, true)
        }
        return PendingIntent.getActivity(
            context,
            shipmentId.hashCode() + requestOffset,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun winchTrackingPendingIntent(
        context: Context,
        winchRequestId: String,
        requestOffset: Int,
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_WINCH_REQUEST_ID, winchRequestId)
            putExtra(EXTRA_OPEN_TRACKING, true)
        }
        return PendingIntent.getActivity(
            context,
            winchRequestId.hashCode() + requestOffset,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun launchPendingIntent(context: Context, requestOffset: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestOffset,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun notify(context: Context, id: Int, notification: android.app.Notification): Boolean =
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
            true
        } catch (_: SecurityException) {
            false
        }

    private fun createChannelIfNeeded(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.trip_notification_channel),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                setSound(soundUri(context), audioAttributes)
            },
        )
    }
}

class LocalShipmentAlertNotifier @javax.inject.Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context,
) : com.tajalhowah.myapplication.domain.repository.ShipmentAlertNotifier {
    override fun notifyNavigationStarted(payload: TripNotificationPayload): Boolean =
        TripNotificationHelper.post(context, payload)

    override fun notifyPickupArrival(shipmentId: String): Boolean =
        TripNotificationHelper.postPickupArrival(context, shipmentId)
}

class LocalTripEventNotifier @javax.inject.Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: Context,
) : com.tajalhowah.myapplication.domain.repository.TripEventNotifier {
    override fun notifyEvent(
        notificationId: String,
        titleRes: Int,
        bodyRes: Int,
        titleArgs: List<Any>,
        bodyArgs: List<Any>,
        shipmentId: String?,
        winchRequestId: String?,
    ): Boolean = try {
        val title = context.getString(titleRes, *titleArgs.toTypedArray())
        val body = context.getString(bodyRes, *bodyArgs.toTypedArray())
        TripNotificationHelper.postEvent(
            context = context,
            notificationId = notificationId.hashCode(),
            title = title,
            body = body,
            shipmentId = shipmentId,
            winchRequestId = winchRequestId,
        )
    } catch (_: Exception) {
        false
    }
}
