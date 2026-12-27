package com.tajalhowah.myapplication.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DriverLocationForegroundService : Service() {
    @Inject lateinit var shipmentRepository: ShipmentRepository
    @Inject lateinit var authRepository: AuthRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var shipmentId: String? = null
    private var shipmentObserver: Job? = null
    private var locationCallback: LocationCallback? = null
    private var publicationJob: Job? = null
    @Volatile private var currentShipment: Shipment? = null
    @Volatile private var currentDriverId: String? = null
    @Volatile private var lastPublished: DriverLocation? = null
    @Volatile private var latestPending: DriverLocation? = null
    @Volatile private var locationUpdatesRequested = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        val requestedShipmentId = intent?.getStringExtra(EXTRA_SHIPMENT_ID)
        if (requestedShipmentId.isNullOrBlank()) {
            stopSelf()
            return START_NOT_STICKY
        }

        startForeground(NOTIFICATION_ID, buildNotification(sharingFailed = false))
        if (shipmentId != requestedShipmentId) {
            stopLocationUpdates()
            shipmentObserver?.cancel()
            shipmentId = requestedShipmentId
            currentShipment = null
            currentDriverId = null
            lastPublished = null
            latestPending = null
            locationUpdatesRequested = false
            observeActiveTrip(requestedShipmentId)
        }
        return START_REDELIVER_INTENT
    }

    private fun observeActiveTrip(id: String) {
        shipmentObserver = serviceScope.launch {
            combine(authRepository.session, shipmentRepository.observeShipment(id)) { session, shipment ->
                session?.userId to shipment
            }.collect { (driverId, shipment) ->
                currentDriverId = driverId
                currentShipment = shipment
                when {
                    shipment?.status?.isTerminal == true -> stopSelf()
                    driverId != null && shipment != null && shipment.assignedDriverId != driverId -> stopSelf()
                    driverId != null && shipment != null && shipment.status.isLocationSharingActive() ->
                        requestLocationUpdates()
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun requestLocationUpdates() {
        if (locationUpdatesRequested) return
        val hasLocationPermission =
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        if (!hasLocationPermission) {
            updateForegroundNotification(sharingFailed = true)
            stopSelf()
            return
        }

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let(::onLocation)
            }
        }
        locationCallback = callback
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, LOCATION_INTERVAL_MS)
            .setMinUpdateIntervalMillis(MIN_LOCATION_INTERVAL_MS)
            .setMinUpdateDistanceMeters(MIN_LOCATION_DISTANCE_METERS)
            .build()
        LocationServices.getFusedLocationProviderClient(this)
            .requestLocationUpdates(request, callback, Looper.getMainLooper())
            .addOnSuccessListener { locationUpdatesRequested = true }
            .addOnFailureListener {
                updateForegroundNotification(sharingFailed = true)
                stopSelf()
            }
    }

    private fun onLocation(location: Location) {
        val candidate = DriverLocation(
            point = GeoPoint(location.latitude, location.longitude),
            bearingDegrees = location.bearing.takeIf { location.hasBearing() },
            speedKmh = (location.speed * 3.6f).takeIf { location.hasSpeed() },
            updatedAtEpochMs = location.time,
        )
        latestPending = candidate
        if (shouldPublishLocation(lastPublished, candidate)) publishLatestLocation()
    }

    private fun publishLatestLocation() {
        if (publicationJob?.isActive == true) return
        val id = shipmentId ?: return
        val driverId = currentDriverId ?: return
        val shipment = currentShipment ?: return
        if (shipment.assignedDriverId != driverId || !shipment.status.isLocationSharingActive()) return

        publicationJob = serviceScope.launch {
            val candidate = latestPending ?: return@launch
            if (!shouldPublishLocation(lastPublished, candidate)) return@launch
            try {
                shipmentRepository.updateDriverLocation(id, candidate)
                    .onSuccess {
                        lastPublished = candidate
                        if (latestPending == candidate) latestPending = null
                        updateForegroundNotification(sharingFailed = false)
                    }
                    .onFailure {
                        updateForegroundNotification(sharingFailed = true)
                    }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                updateForegroundNotification(sharingFailed = true)
            }
            val pending = latestPending
            if (pending != null && shouldPublishLocation(lastPublished, pending)) {
                publishLatestLocation()
            }
        }
    }

    private fun updateForegroundNotification(sharingFailed: Boolean) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification(sharingFailed))
    }

    private fun buildNotification(sharingFailed: Boolean): Notification {
        ensureNotificationChannel()
        return NotificationCompat.Builder(this, LOCATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_sawt_truck)
            .setContentTitle(getString(R.string.tracking_service_notification_title))
            .setContentText(
                getString(
                    if (sharingFailed) {
                        R.string.tracking_service_notification_retrying
                    } else {
                        R.string.tracking_service_notification_active
                    },
                ),
            )
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(
                LOCATION_CHANNEL_ID,
                getString(R.string.tracking_service_notification_channel),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    private fun stopLocationUpdates() {
        locationCallback?.let { callback ->
            LocationServices.getFusedLocationProviderClient(this).removeLocationUpdates(callback)
        }
        locationCallback = null
        locationUpdatesRequested = false
    }

    override fun onDestroy() {
        stopLocationUpdates()
        shipmentObserver?.cancel()
        publicationJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_SHIPMENT_ID = "driver_location_shipment_id"
        private const val ACTION_STOP = "com.tajalhowah.myapplication.action.STOP_LOCATION_SHARING"
        private const val LOCATION_CHANNEL_ID = "driver_location_sharing"
        private const val NOTIFICATION_ID = 8201
        private const val LOCATION_INTERVAL_MS = 5_000L
        private const val MIN_LOCATION_INTERVAL_MS = 3_000L
        private const val MIN_LOCATION_DISTANCE_METERS = 10f

        fun start(context: Context, shipmentId: String) {
            val intent = Intent(context, DriverLocationForegroundService::class.java)
                .putExtra(EXTRA_SHIPMENT_ID, shipmentId)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, DriverLocationForegroundService::class.java))
        }
    }
}

private fun ShipmentStatus.isLocationSharingActive(): Boolean = this in setOf(
    ShipmentStatus.EN_ROUTE_TO_PICKUP,
    ShipmentStatus.ARRIVED_AT_PICKUP,
    ShipmentStatus.LOADING,
    ShipmentStatus.IN_TRANSIT,
)
