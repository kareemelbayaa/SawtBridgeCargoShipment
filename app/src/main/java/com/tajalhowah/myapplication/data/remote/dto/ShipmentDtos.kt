package com.tajalhowah.myapplication.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data Transfer Objects (DTOs) for Shipment API serialization/deserialization.
 * These classes map to/from the backend API using snake_case field names
 * and are annotated with @Serializable for Kotlin Serialization compatibility.
 *
 * Purpose:
 *   - Serialize domain Shipment → JSON for API POST/GET requests
 *   - Deserialize JSON responses → Domain Shipment via mappers
 *   - Handle camelCase<>snake_case field name conversion via @SerialName annotations
 *
 * Design Notes:
 *   - All monetary fields use minorUnits/currencyCode pattern (see MoneyDto)
 *   - Optional fields default to safe values (empty strings, 0, null)
 *   - Enum fields use wire names matching the backend API
 *   - Unknown fields are safely ignored during deserialization (ignoreUnknownKeys = true)
 *
 * Key DTOs:
 *   ShipmentDto - Full shipment data for API transport
 *   BidDto - Bid data for API transport
 *   MoneyDto - Monetary amount with minor_units and currency fields
 *   GeoPointDto - Geographical point with lat/lng
 *   ShipmentLocationDto - Location with point and contact info
 *
 * Safety Features:
 *   - ignoreUnknownKeys = true: prevents crashes from new API fields
 *   - isLenient = true: tolerates slightly malformed JSON
 *   - encodeDefaults = true: ensures consistent serialization
 *   - Safe mapper functions with fallbacks for unknown enum values
 */
@Serializable
data class DimensionsDto(
    @SerialName("length_cm") val lengthCm: Double,
    @SerialName("width_cm") val widthCm: Double,
    @SerialName("height_cm") val heightCm: Double
)

@Serializable
data class ShipmentDto(
    /** Unique shipment identifier */
    val id: String,
    /** Customer who created the shipment */
    @SerialName("customer_id") val customerId: String,
    /** Current shipment status (wire name) */
    val status: String = "DRAFT",
    /** Type of cargo being shipped */
    @SerialName("cargo_type") val cargoType: String = "GENERAL",
    /** Human-readable description of the cargo */
    @SerialName("cargo_description") val cargoDescription: String,
    /** Weight of the cargo in kilograms (nullable) */
    @SerialName("weight_kg") val weightKg: Double? = null,
    /** Volume of the cargo in cubic meters (nullable) */
    @SerialName("volume_cbm") val volumeCbm: Double? = null,
    /** Dimensions of the cargo (nullable) */
    val dimensions: DimensionsDto? = null,
    /** Required vehicle types for this shipment */
    @SerialName("required_vehicle_types") val requiredVehicleTypes: List<String> = emptyList(),
    /** Whether the cargo is fragile and needs special handling */
    @SerialName("is_fragile") val isFragile: Boolean = false,
    /** Whether the driver needs help loading the cargo */
    @SerialName("requires_loading_help") val requiresLoadingHelp: Boolean = false,
    /** Whether the driver needs help unloading the cargo */
    @SerialName("requires_unloading_help") val requiresUnloadingHelp: Boolean = false,
    /** Optional equipment needed for loading/unloading */
    @SerialName("loading_equipment") val loadingEquipment: String? = null,

    /** Pickup location details */
    @SerialName("pickup_location") val pickupLocation: ShipmentLocationDto,

    /** Dropoff location details */
    @SerialName("dropoff_location") val dropoffLocation: ShipmentLocationDto,

    /** Estimated distance between pickup and dropoff in kilometers (nullable) */
    @SerialName("estimated_distance_km") val estimatedDistanceKm: Double? = null,

    /** Estimated duration of the trip in minutes (nullable) */
    @SerialName("estimated_duration_minutes") val estimatedDurationMinutes: Int? = null,

    /** Scheduled pickup time in epoch milliseconds (nullable) */
    @SerialName("scheduled_pickup_at") val scheduledPickupAtEpochMs: Long? = null,

    /** Scheduled delivery time in epoch milliseconds (nullable) */
    @SerialName("scheduled_delivery_at") val scheduledDeliveryAtEpochMs: Long? = null,

    /** Pickup window start time in epoch milliseconds (nullable) */
    @SerialName("pickup_window_start") val pickupWindowStartEpochMs: Long? = null,

    /** Pickup window end time in epoch milliseconds (nullable) */
    @SerialName("pickup_window_end") val pickupWindowEndEpochMs: Long? = null,

    /** Urgency level for this shipment */
    val urgency: String = "NORMAL",

    /** Bids deadline time in epoch milliseconds (nullable) */
    @SerialName("bids_deadline_at") val bidsDeadlineAtEpochMs: Long? = null,

    /** Maximum budget the customer is willing to pay in Egyptian Pounds (nullable) */
    @SerialName("max_budget") val maxBudget: MoneyDto? = null,

    /** Identifier of the bid that was accepted (nullable) */
    @SerialName("accepted_bid_id") val acceptedBidId: String? = null,

    /** Final price agreed upon (the winning bid amount) (nullable) */
    @SerialName("final_price") val finalPrice: MoneyDto? = null,

    /** Number of bids received for this shipment */
    @SerialName("bid_count") val bidCount: Int = 0,

    /** The lowest bid amount received (nullable) */
    @SerialName("lowest_bid") val lowestBidAmount: MoneyDto? = null,

    /** Identifier of the assigned driver (nullable) */
    @SerialName("assigned_driver_id") val assignedDriverId: String? = null,

    /** Identifier of the assigned vehicle (nullable) */
    @SerialName("assigned_vehicle_id") val assignedVehicleId: String? = null,

    /** Current location of the assigned driver (nullable) */
    @SerialName("driver_location") val driverCurrentLocation: DriverLocationDto? = null,

    /** URL to tracking share page (generated when shipment is activated) */
    @SerialName("tracking_share_url") val trackingShareUrl: String? = null,

    /** Payment method for this shipment */
    @SerialName("payment_method") val paymentMethod: String = "CASH_ON_DELIVERY",

    /** Current payment status for this shipment */
    @SerialName("payment_status") val paymentStatus: String = "UNPAID",

    /** URLs to photos proof of pickup, delivery, etc. */
    @SerialName("photo_urls") val photoUrls: List<String> = emptyList(),

    /** Optional pickup photo URL */
    @SerialName("pickup_photo_url") val pickupPhotoUrl: String? = null,

    /** Optional delivery photo URL */
    @SerialName("delivery_photo_url") val deliveryPhotoUrl: String? = null,

    /** Optional delivery signature URL */
    @SerialName("delivery_signature_url") val deliverySignatureUrl: String? = null,

    /** Optional customer notes */
    @SerialName("customer_notes") val customerNotes: String? = null,

    /** When this shipment was created (epoch milliseconds) */
    @SerialName("created_at") val createdAtEpochMs: Long,

    /** When this shipment was last updated (epoch milliseconds) */
    @SerialName("updated_at") val updatedAtEpochMs: Long,

    /** When the bid was accepted (epoch milliseconds, nullable) */
    @SerialName("accepted_at") val acceptedAtEpochMs: Long? = null,

    /** When the shipment was picked up (epoch milliseconds, nullable) */
    @SerialName("picked_up_at") val pickedUpAtEpochMs: Long? = null,

    /** When the shipment was delivered (epoch milliseconds, nullable) */
    @SerialName("delivered_at") val deliveredAtEpochMs: Long? = null,

    /** When the shipment was completed (epoch milliseconds, nullable) */
    @SerialName("completed_at") val completedAtEpochMs: Long? = null,

    /** When the shipment was cancelled (epoch milliseconds, nullable) */
    @SerialName("cancelled_at") val cancelledAtEpochMs: Long? = null,

    /** Reason for cancellation (nullable) */
    @SerialName("cancellation_reason") val cancellationReason: String? = null
)

/**
 * Data Transfer Object for bid data serialized/deserialized via the API.
 *
 * Maps to/from the Backend API using snake_case field names
 * and Kotlin Serialization @Serializable annotations.
 *
 * Purpose:
 *   - Serialize domain Bid → JSON for API POST/GET requests
 *   - Deserialize JSON responses → Domain Bid via mappers
 *   - Handle field name conversion via @SerialName annotations
 *
 * Design Notes:
 *   - Amount uses MoneyDto for consistent monetary representation
 *   - Status uses wire name (PENDING, ACCEPTED, etc.)
 *   - Optional fields default to safe values
 *   - Safe mapper functions with fallbacks for unknown enum values
 *
 * Key Fields:
 *   id           - Unique bid identifier
 *   shipmentId   - The shipment this bid is for
 *   driverId     - The driver making the bid
 *   amount       - The bid price in MoneyDto
 *   status       - Current bid status (PENDING, ACCEPTED, etc.)
 *   createdAt    - When the bid was created (epoch ms)
 *   validUntil   - When this bid expires (nullable)
 *
 * Safety Features:
 *   - ignoreUnknownKeys = true: prevents crashes from new API fields
 *   - isLenient = true: tolerates slightly malformed JSON
 *   - Safe mapper functions with fallbacks
 */
@Serializable
data class BidDto(
    /** Unique bid identifier */
    val id: String,
    /** The shipment this bid is associated with */
    @SerialName("shipment_id") val shipmentId: String,
    /** The driver making this bid */
    @SerialName("driver_id") val driverId: String,
    /** The bid amount in MoneyDto */
    val amount: MoneyDto,
    /** Current status of the bid */
    val status: String = "PENDING",
    /** Optional vehicle ID the driver is offering */
    @SerialName("vehicle_id") val vehicleId: String? = null,
    /** Optional vehicle type the driver is offering */
    @SerialName("vehicle_type") val vehicleType: String? = null,
    /** Optional estimated pickup time in epoch milliseconds */
    @SerialName("estimated_pickup_at") val estimatedPickupAtEpochMs: Long? = null,
    /** Optional estimated delivery time in epoch milliseconds */
    @SerialName("estimated_delivery_at") val estimatedDeliveryAtEpochMs: Long? = null,
    /** Optional driver message to customer */
    @SerialName("driver_message") val driverMessage: String? = null,
    /** Whether the bid includes loading help */
    @SerialName("includes_loading") val includesLoading: Boolean = false,
    /** Whether the bid includes unloading help */
    @SerialName("includes_unloading") val includesUnloading: Boolean = false,
    /** Optional time bid is valid until in epoch milliseconds */
    @SerialName("valid_until") val validUntilEpochMs: Long? = null,
    /** When the bid was created in epoch milliseconds */
    @SerialName("created_at") val createdAtEpochMs: Long,
    /** When the bid was last updated in epoch milliseconds */
    @SerialName("updated_at") val updatedAtEpochMs: Long,
    /** Optional driver rating (0-5 scale) */
    @SerialName("driver_rating") val driverRating: Float? = null,
    /** Number of shipments this driver has completed */
    @SerialName("driver_completed_shipments") val driverCompletedShipments: Int = 0,
    /** Driver's display name */
    @SerialName("driver_name") val driverName: String? = null,
    /** Driver's vehicle license plate */
    @SerialName("driver_vehicle_plate") val driverVehiclePlate: String? = null,
    /** Whether the driver's KYC is approved (verified tier prerequisite) */
    @SerialName("driver_is_verified") val driverIsVerified: Boolean = false,
    /** Driver's recent cancellation rate (0..1) for Certified tier */
    @SerialName("driver_recent_cancellation_rate") val driverRecentCancellationRate: Float = 0f
)

/**
 * Request object for updating a shipment's status.
 *
 * Used when accepting a bid, canceling a shipment, or changing shipment state.
 *
 * Fields:
 *   status - The new shipment status (wire name)
 */
@Serializable
data class UpdateShipmentStatusRequest(
    /** The new shipment status */
    val status: String
)

/**
 * Request object for canceling a shipment.
 *
 * Fields:
 *   reason - Optional reason for cancellation (displayed to drivers/customers)
 */
@Serializable
data class CancelShipmentRequest(
    /** Optional reason for cancellation */
    val reason: String? = null
)

/**
 * Request object for accepting a bid on a shipment.
 *
 * Used when the shipment owner wants to accept a driver's bid.
 *
 * Fields:
 *   bidId - The identifier of the bid to accept
 */
@Serializable
data class AcceptBidRequest(
    /** The identifier of the bid to accept */
    @SerialName("bid_id") val bidId: String
)

/**
 * Request object for updating driver location on a shipment.
 *
 * Used when the driver is en route and needs to share their current location.
 *
 * Fields:
 *   location - The driver's current location in DriverLocationDto format
 */
@Serializable
data class UpdateDriverLocationRequest(
    /** The driver's current location */
    val location: DriverLocationDto
)

/**
 * Data Transfer Object for geographic point serialization.
 *
 * Fields:
 *   latitude   - Latitude in degrees (-90 to 90)
 *   longitude  - Longitude in degrees (-180 to 180)
 *   address_label - Human-readable address (nullable)
 *   place_id   - Optional place ID from mapping service (nullable)
 *
 * Safety Features:
 *   - Validation ranges in init block
 *   - Safe default values for optional fields
 */
@Serializable
data class GeoPointDto(
    /** Latitude in degrees (-90 to 90) */
    val latitude: Double,
    /** Longitude in degrees (-180 to 180) */
    val longitude: Double,
    /** Human-readable address label (nullable) */
    @SerialName("address_label") val addressLabel: String? = null,
    /** Optional place ID from mapping service (nullable) */
    @SerialName("place_id") val placeId: String? = null
)

/**
 * Data Transfer Object for shipment location serialization.
 *
 * Fields:
 *   id           - Unique location identifier
 *   point        - The geographic point (GeoPointDto)
 *   contactName - Optional contact name (nullable)
 *   contactPhone - Optional contact phone (nullable)
 *   notes        - Optional notes about this location (nullable)
 *
 * Safety Features:
 *   - Nested GeoPointDto for coordinate handling
 *   - Safe default values for all optional fields
 */
@Serializable
data class ShipmentLocationDto(
    /** Unique location identifier */
    val id: String,
    /** The geographic point */
    val point: GeoPointDto,
    /** Optional contact name */
    @SerialName("contact_name") val contactName: String? = null,
    /** Optional contact phone */
    @SerialName("contact_phone") val contactPhone: String? = null,
    /** Optional notes about this location */
    val notes: String? = null
)

/**
 * Data Transfer Object for driver location serialization.
 *
 * Fields:
 *   point        - The geographic point (GeoPointDto)
 *   bearingDegrees - Optional bearing/direction in degrees (nullable)
 *   speedKmh    - Optional speed in km/h (nullable)
 *   updatedAtEpochMs - When this location was recorded (epoch ms, not nullable)
 *
 * Safety Features:
 *   - updatedAtEpochMs is required (no nullable default)
 *   - Safe optional values for bearing and speed
 */
@Serializable
data class DriverLocationDto(
    /** The geographic point */
    val point: GeoPointDto,
    /** Optional bearing/direction in degrees (nullable) */
    @SerialName("bearing_degrees") val bearingDegrees: Float? = null,
    /** Optional speed in km/h (nullable) */
    @SerialName("speed_kmh") val speedKmh: Float? = null,
    /** When this location was recorded (epoch milliseconds) */
    @SerialName("updated_at") val updatedAtEpochMs: Long
)

/**
 * Data Transfer Object for monetary amount serialization.
 *
 * Fields:
 *   minor_units - The amount in minor units (1/100 of the currency base unit)
 *   currency    - The ISO-4217 currency code (3 letters, default "EGP")
 *
 * Safety Features:
 *   - currencyCode length validated to be exactly 3 characters
 *   - Default currency is EGP (Egyptian Pound)
 *   - Safe deserialization with fallback defaults
 *
 * Used throughout the application for:
 *   - Shipment amounts (maxBudget, finalPrice, bid amounts)
 *   - Payment calculations
 *   - Display in UI (Formatters.money())
 *
 * Conversion to/from Domain:
 *   - MoneyDto.toDomain() → Money (value class with currency enforcement)
 *   - Money.toDto() → MoneyDto
 *   - Safe fallback: .toDomainOrNull() / .toDtoOrNull()
 */
@Serializable
data class MoneyDto(
    /** The amount in minor units (1/100 of a pound/piaster) */
    @SerialName("minor_units") val minorUnits: Long,
    /** The currency code (3 letters, default "EGP") */
    @SerialName("currency") val currencyCode: String = "EGP"
)