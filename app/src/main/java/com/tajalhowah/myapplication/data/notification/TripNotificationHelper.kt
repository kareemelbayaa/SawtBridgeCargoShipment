package com.tajalhowah.myapplication.data.notification

import android.Manifest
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
    const val EXTRA_OPEN_TRACKING = "extra_open_tracking"
    private const val CHANNEL_ID = "trip_updates"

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

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_SHIPMENT_ID, payload.shipmentId)
            putExtra(EXTRA_OPEN_TRACKING, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            payload.shipmentId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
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
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(payload.shipmentId.hashCode(), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun createChannelIfNeeded(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.trip_notification_channel),
                NotificationManager.IMPORTANCE_HIGH,
            ),
        )
    }
}
