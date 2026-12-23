package com.tajalhowah.myapplication.data.remote.mapper

import com.tajalhowah.myapplication.data.remote.dto.BidDto
import com.tajalhowah.myapplication.data.remote.dto.DimensionsDto
import com.tajalhowah.myapplication.data.remote.dto.DriverLocationDto
import com.tajalhowah.myapplication.data.remote.dto.GeoPointDto
import com.tajalhowah.myapplication.data.remote.dto.MoneyDto
import com.tajalhowah.myapplication.data.remote.dto.ShipmentDto
import com.tajalhowah.myapplication.data.remote.dto.ShipmentLocationDto
import com.tajalhowah.myapplication.domain.model.Bid
import com.tajalhowah.myapplication.domain.model.BidStatus
import com.tajalhowah.myapplication.domain.model.CargoType
import com.tajalhowah.myapplication.domain.model.Dimensions
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.PaymentMethod
import com.tajalhowah.myapplication.domain.model.PaymentStatus
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.Urgency
import com.tajalhowah.myapplication.domain.model.VehicleType

fun GeoPointDto.toDomain(): GeoPoint = GeoPoint(
    latitude = latitude,
    longitude = longitude,
    addressLabel = addressLabel,
    placeId = placeId,
)

fun GeoPoint.toDto(): GeoPointDto = GeoPointDto(
    latitude = latitude,
    longitude = longitude,
    addressLabel = addressLabel,
    placeId = placeId,
)

fun ShipmentLocationDto.toDomain(): ShipmentLocation = ShipmentLocation(
    id = id,
    point = point.toDomain(),
    contactName = contactName,
    contactPhone = contactPhone,
    notes = notes,
)

fun ShipmentLocation.toDto(): ShipmentLocationDto = ShipmentLocationDto(
    id = id,
    point = point.toDto(),
    contactName = contactName,
    contactPhone = contactPhone,
    notes = notes,
)

fun DriverLocationDto.toDomain(): DriverLocation = DriverLocation(
    point = point.toDomain(),
    bearingDegrees = bearingDegrees,
    speedKmh = speedKmh,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun DriverLocation.toDto(): DriverLocationDto = DriverLocationDto(
    point = point.toDto(),
    bearingDegrees = bearingDegrees,
    speedKmh = speedKmh,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun MoneyDto.toDomain(): Money = Money(
    minorUnits = minorUnits,
    currencyCode = currencyCode.uppercase(),
)

fun Money.toDto(): MoneyDto = MoneyDto(
    minorUnits = minorUnits,
    currencyCode = currencyCode.uppercase(),
)

fun DimensionsDto.toDomain(): Dimensions = Dimensions(
    lengthCm = lengthCm,
    widthCm = widthCm,
    heightCm = heightCm,
)

fun Dimensions.toDto(): DimensionsDto = DimensionsDto(
    lengthCm = lengthCm,
    widthCm = widthCm,
    heightCm = heightCm,
)

fun MoneyDto?.toDomainOrNull(): Money? = this?.toDomain()
fun Money?.toDtoOrNull(): MoneyDto? = this?.toDto()

fun ShipmentDto.toDomain(): Shipment = Shipment(
    id = id,
    customerId = customerId,
    status = ShipmentStatus.fromWire(status) ?: ShipmentStatus.DRAFT,
    cargoType = CargoType.entries.firstOrNull { it.name.equals(cargoType.trim(), ignoreCase = true) }
        ?: CargoType.GENERAL,
    cargoDescription = cargoDescription,
    weightKg = weightKg,
    volumeCbm = volumeCbm,
    dimensionsCm = dimensions?.toDomain(),
    requiredVehicleTypes = requiredVehicleTypes.mapNotNull { wire ->
        VehicleType.entries.firstOrNull { it.name.equals(wire.trim(), ignoreCase = true) }
    },
    isFragile = isFragile,
    requiresLoadingHelp = requiresLoadingHelp,
    requiresUnloadingHelp = requiresUnloadingHelp,
    loadingEquipment = loadingEquipment,
    pickupLocation = pickupLocation.toDomain(),
    dropoffLocation = dropoffLocation.toDomain(),
    estimatedDistanceKm = estimatedDistanceKm,
    estimatedDurationMinutes = estimatedDurationMinutes,
    scheduledPickupAtEpochMs = scheduledPickupAtEpochMs,
    scheduledDeliveryAtEpochMs = scheduledDeliveryAtEpochMs,
    pickupWindowStartEpochMs = pickupWindowStartEpochMs,
    pickupWindowEndEpochMs = pickupWindowEndEpochMs,
    urgency = Urgency.entries.firstOrNull { it.name.equals(urgency.trim(), ignoreCase = true) }
        ?: Urgency.NORMAL,
    bidsDeadlineAtEpochMs = bidsDeadlineAtEpochMs,
    maxBudget = maxBudget.toDomainOrNull(),
    acceptedBidId = acceptedBidId,
    finalPrice = finalPrice.toDomainOrNull(),
    bidCount = bidCount,
    lowestBidAmount = lowestBidAmount.toDomainOrNull(),
    assignedDriverId = assignedDriverId,
    assignedVehicleId = assignedVehicleId,
    driverCurrentLocation = driverCurrentLocation?.toDomain(),
    trackingShareUrl = trackingShareUrl,
    paymentMethod = PaymentMethod.entries.firstOrNull {
        it.name.equals(paymentMethod.trim(), ignoreCase = true)
    } ?: PaymentMethod.CASH_ON_DELIVERY,
    paymentStatus = PaymentStatus.entries.firstOrNull {
        it.name.equals(paymentStatus.trim(), ignoreCase = true)
    } ?: PaymentStatus.UNPAID,
    photoUrls = photoUrls,
    pickupPhotoUrl = pickupPhotoUrl,
    deliveryPhotoUrl = deliveryPhotoUrl,
    deliverySignatureUrl = deliverySignatureUrl,
    customerNotes = customerNotes,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    acceptedAtEpochMs = acceptedAtEpochMs,
    pickedUpAtEpochMs = pickedUpAtEpochMs,
    deliveredAtEpochMs = deliveredAtEpochMs,
    completedAtEpochMs = completedAtEpochMs,
    cancelledAtEpochMs = cancelledAtEpochMs,
    cancellationReason = cancellationReason,
)

fun Shipment.toDto(): ShipmentDto = ShipmentDto(
    id = id,
    customerId = customerId,
    status = status.name,
    cargoType = cargoType.name,
    cargoDescription = cargoDescription,
    weightKg = weightKg,
    volumeCbm = volumeCbm,
    dimensions = dimensionsCm?.toDto(),
    requiredVehicleTypes = requiredVehicleTypes.map { it.name },
    isFragile = isFragile,
    requiresLoadingHelp = requiresLoadingHelp,
    requiresUnloadingHelp = requiresUnloadingHelp,
    loadingEquipment = loadingEquipment,
    pickupLocation = pickupLocation.toDto(),
    dropoffLocation = dropoffLocation.toDto(),
    estimatedDistanceKm = estimatedDistanceKm,
    estimatedDurationMinutes = estimatedDurationMinutes,
    scheduledPickupAtEpochMs = scheduledPickupAtEpochMs,
    scheduledDeliveryAtEpochMs = scheduledDeliveryAtEpochMs,
    pickupWindowStartEpochMs = pickupWindowStartEpochMs,
    pickupWindowEndEpochMs = pickupWindowEndEpochMs,
    urgency = urgency.name,
    bidsDeadlineAtEpochMs = bidsDeadlineAtEpochMs,
    maxBudget = maxBudget.toDtoOrNull(),
    acceptedBidId = acceptedBidId,
    finalPrice = finalPrice.toDtoOrNull(),
    bidCount = bidCount,
    lowestBidAmount = lowestBidAmount.toDtoOrNull(),
    assignedDriverId = assignedDriverId,
    assignedVehicleId = assignedVehicleId,
    driverCurrentLocation = driverCurrentLocation?.toDto(),
    trackingShareUrl = trackingShareUrl,
    paymentMethod = paymentMethod.name,
    paymentStatus = paymentStatus.name,
    photoUrls = photoUrls,
    pickupPhotoUrl = pickupPhotoUrl,
    deliveryPhotoUrl = deliveryPhotoUrl,
    deliverySignatureUrl = deliverySignatureUrl,
    customerNotes = customerNotes,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    acceptedAtEpochMs = acceptedAtEpochMs,
    pickedUpAtEpochMs = pickedUpAtEpochMs,
    deliveredAtEpochMs = deliveredAtEpochMs,
    completedAtEpochMs = completedAtEpochMs,
    cancelledAtEpochMs = cancelledAtEpochMs,
    cancellationReason = cancellationReason,
)

fun BidDto.toDomain(): Bid = Bid(
    id = id,
    shipmentId = shipmentId,
    driverId = driverId,
    amount = amount.toDomain(),
    status = BidStatus.fromWire(status) ?: BidStatus.PENDING,
    vehicleId = vehicleId,
    vehicleType = vehicleType?.let { wire ->
        VehicleType.entries.firstOrNull { it.name.equals(wire.trim(), ignoreCase = true) }
    },
    estimatedPickupAtEpochMs = estimatedPickupAtEpochMs,
    estimatedDeliveryAtEpochMs = estimatedDeliveryAtEpochMs,
    driverMessage = driverMessage,
    includesLoading = includesLoading,
    includesUnloading = includesUnloading,
    validUntilEpochMs = validUntilEpochMs,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    driverRating = driverRating,
    driverCompletedShipments = driverCompletedShipments,
    driverName = driverName,
    driverVehiclePlate = driverVehiclePlate,
    driverIsVerified = driverIsVerified,
    driverRecentCancellationRate = driverRecentCancellationRate,
)

fun Bid.toDto(): BidDto = BidDto(
    id = id,
    shipmentId = shipmentId,
    driverId = driverId,
    amount = amount.toDto(),
    status = status.name,
    vehicleId = vehicleId,
    vehicleType = vehicleType?.name,
    estimatedPickupAtEpochMs = estimatedPickupAtEpochMs,
    estimatedDeliveryAtEpochMs = estimatedDeliveryAtEpochMs,
    driverMessage = driverMessage,
    includesLoading = includesLoading,
    includesUnloading = includesUnloading,
    validUntilEpochMs = validUntilEpochMs,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    driverRating = driverRating,
    driverCompletedShipments = driverCompletedShipments,
    driverName = driverName,
    driverVehiclePlate = driverVehiclePlate,
    driverIsVerified = driverIsVerified,
    driverRecentCancellationRate = driverRecentCancellationRate,
)
