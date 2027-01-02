package com.tajalhowah.myapplication.ui.create

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.CargoType
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.Urgency
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.NoOpTripEventNotifier
import com.tajalhowah.myapplication.domain.repository.TripEventNotifier
import com.tajalhowah.myapplication.domain.usecase.CreateShipmentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class CreateShipmentUiState(
    val cargoDescription: String = "",
    val cargoType: CargoType = CargoType.GENERAL,
    val requiredVehicleType: VehicleType? = null,
    val weightKg: String = "",
    val pickupAddress: String = "",
    val dropoffAddress: String = "",
    val pickupPoint: GeoPoint = GeoPoint(30.0444, 31.2357),
    val dropoffPoint: GeoPoint = GeoPoint(31.2001, 29.9187),
    val maxBudgetMajor: String = "",
    val urgency: Urgency = Urgency.NORMAL,
    val requiresLoadingHelp: Boolean = false,
    val requiresUnloadingHelp: Boolean = false,
    val isFragile: Boolean = false,
    val pickupContactName: String = "",
    val pickupContactPhone: String = "",
    val dropoffContactName: String = "",
    val dropoffContactPhone: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: Int? = null,
    val fieldErrors: Map<String, Int> = emptyMap(),
) {
    val estimatedDistanceKm: Double?
        get() = com.tajalhowah.myapplication.data.location.GeoMath.distanceKm(pickupPoint, dropoffPoint)

    val estimatedDurationMinutes: Int?
        get() = estimatedDistanceKm?.let {
            com.tajalhowah.myapplication.data.location.GeoMath.estimatedDurationMinutes(it)
        }
}

sealed interface CreateShipmentEvent {
    data class Created(val shipmentId: String) : CreateShipmentEvent
}

@HiltViewModel
class CreateShipmentViewModel @Inject constructor(
    private val createShipment: CreateShipmentUseCase,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle,
    private val tripEventNotifier: TripEventNotifier = NoOpTripEventNotifier,
) : ViewModel() {

    private val _state = MutableStateFlow(CreateShipmentUiState())
    val state: StateFlow<CreateShipmentUiState> = _state.asStateFlow()

    private val _events = Channel<CreateShipmentEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onCargoDescriptionChange(value: String) = _state.update { it.copy(cargoDescription = value) }
    fun onCargoTypeChange(value: CargoType) = _state.update { it.copy(cargoType = value) }
    fun onVehicleTypeChange(value: VehicleType?) = _state.update { it.copy(requiredVehicleType = value) }
    fun onWeightChange(value: String) = _state.update { it.copy(weightKg = value.filter { c -> c.isDigit() || c == '.' }) }
    fun onPickupAddressChange(value: String) = _state.update { it.copy(pickupAddress = value) }
    fun onDropoffAddressChange(value: String) = _state.update { it.copy(dropoffAddress = value) }
    fun onPickupPointSelected(point: GeoPoint) = _state.update {
        it.copy(
            pickupPoint = point,
            pickupAddress = point.addressLabel ?: it.pickupAddress,
        )
    }
    fun onDropoffPointSelected(point: GeoPoint) = _state.update {
        it.copy(
            dropoffPoint = point,
            dropoffAddress = point.addressLabel ?: it.dropoffAddress,
        )
    }
    fun onPickupContactNameChange(value: String) = _state.update { it.copy(pickupContactName = value) }
    fun onPickupContactPhoneChange(value: String) = _state.update { it.copy(pickupContactPhone = value.filter { c -> c.isDigit() || c == '+' }) }
    fun onDropoffContactNameChange(value: String) = _state.update { it.copy(dropoffContactName = value) }
    fun onDropoffContactPhoneChange(value: String) = _state.update { it.copy(dropoffContactPhone = value.filter { c -> c.isDigit() || c == '+' }) }
    fun onMaxBudgetChange(value: String) = _state.update { it.copy(maxBudgetMajor = value.filter { c -> c.isDigit() || c == '.' }) }
    fun onUrgencyChange(value: Urgency) = _state.update { it.copy(urgency = value) }
    fun onLoadingHelpChange(value: Boolean) = _state.update { it.copy(requiresLoadingHelp = value) }
    fun onUnloadingHelpChange(value: Boolean) = _state.update { it.copy(requiresUnloadingHelp = value) }
    fun onFragileChange(value: Boolean) = _state.update { it.copy(isFragile = value) }

    fun submit() {
        val current = _state.value
        if (current.isSubmitting) return

        val errors = validate(current)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors, errorMessage = R.string.error_review_fields) }
            return
        }

        _state.update { it.copy(isSubmitting = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val customerId = authRepository.currentUser()?.id
            if (customerId == null) {
                _state.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = R.string.error_not_signed_in,
                    )
                }
                return@launch
            }

            val now = System.currentTimeMillis()
            val weight = current.weightKg.toDoubleOrNull()
            val budget = current.maxBudgetMajor.toDoubleOrNull()?.let { Money.ofMajor(it) }

            val shipment = Shipment(
                id = UUID.randomUUID().toString(),
                customerId = customerId,
                status = ShipmentStatus.PENDING_BIDS,
                cargoType = current.cargoType,
                cargoDescription = current.cargoDescription.trim(),
                weightKg = weight,
                requiredVehicleTypes = listOfNotNull(current.requiredVehicleType),
                isFragile = current.isFragile,
                requiresLoadingHelp = current.requiresLoadingHelp,
                requiresUnloadingHelp = current.requiresUnloadingHelp,
                pickupLocation = ShipmentLocation(
                    id = "pickup-${UUID.randomUUID()}",
                    point = current.pickupPoint.copy(addressLabel = current.pickupAddress.trim()),
                    contactName = current.pickupContactName.trim().ifBlank { null },
                    contactPhone = current.pickupContactPhone.trim().ifBlank { null },
                ),
                dropoffLocation = ShipmentLocation(
                    id = "drop-${UUID.randomUUID()}",
                    point = current.dropoffPoint.copy(addressLabel = current.dropoffAddress.trim()),
                    contactName = current.dropoffContactName.trim().ifBlank { null },
                    contactPhone = current.dropoffContactPhone.trim().ifBlank { null },
                ),
                estimatedDistanceKm = current.estimatedDistanceKm,
                estimatedDurationMinutes = current.estimatedDurationMinutes,
                urgency = current.urgency,
                maxBudget = budget,
                bidsDeadlineAtEpochMs = now + 24 * 60 * 60 * 1000L,
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            )

            createShipment(shipment)
                .onSuccess { created ->
                    _state.update { it.copy(isSubmitting = false) }
                    tripEventNotifier.notifyEvent(
                        notificationId = "shipment-created-${created.id}",
                        titleRes = R.string.notif_shipment_created_title,
                        bodyRes = R.string.notif_shipment_created_body,
                        bodyArgs = listOf(
                            created.dropoffLocation.point.addressLabel
                                ?: current.dropoffAddress.trim(),
                        ),
                        shipmentId = created.id,
                    )
                    _events.send(CreateShipmentEvent.Created(created.id))
                }
                .onFailure { e ->
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = R.string.error_create_shipment,
                        )
                    }
                }
        }
    }

    fun validateStep(step: Int): Boolean {
        val current = _state.value
        val errors = validateStep(current, step)
        val stepFields = when (step) {
            1 -> setOf("pickupAddress", "dropoffAddress", "pickupContactPhone", "dropoffContactPhone")
            2 -> setOf("cargoDescription", "requiredVehicleType", "weightKg")
            3 -> setOf("maxBudget")
            else -> emptySet()
        }
        _state.update { state ->
            state.copy(fieldErrors = (state.fieldErrors - stepFields) + errors)
        }
        return errors.isEmpty()
    }

    private fun validate(state: CreateShipmentUiState): Map<String, Int> =
        (1..3).flatMap { step -> validateStep(state, step).entries }
            .associate { it.key to it.value }

    private fun validateStep(state: CreateShipmentUiState, step: Int): Map<String, Int> {
        val errors = mutableMapOf<String, Int>()
        when (step) {
            1 -> {
                if (state.pickupAddress.isBlank()) {
                    errors["pickupAddress"] = R.string.error_pickup_address_required
                }
                if (state.dropoffAddress.isBlank()) {
                    errors["dropoffAddress"] = R.string.error_dropoff_address_required
                }
                validatePhone(state.pickupContactPhone)?.let {
                    errors["pickupContactPhone"] = it
                }
                validatePhone(state.dropoffContactPhone)?.let {
                    errors["dropoffContactPhone"] = it
                }
            }
            2 -> {
                if (state.cargoDescription.isBlank()) {
                    errors["cargoDescription"] = R.string.error_shipment_description_required
                }
                if (state.requiredVehicleType == null) {
                    errors["requiredVehicleType"] = R.string.error_vehicle_type_required
                }
                val weight = state.weightKg.toDoubleOrNull()
                if (state.weightKg.isNotBlank() && (weight == null || weight <= 0)) {
                    errors["weightKg"] = R.string.error_invalid_weight
                }
            }
            3 -> {
                val budget = state.maxBudgetMajor.toDoubleOrNull()
                if (state.maxBudgetMajor.isNotBlank() && (budget == null || budget <= 0)) {
                    errors["maxBudget"] = R.string.error_invalid_budget
                }
            }
        }
        return errors
    }

    private fun validatePhone(value: String): Int? {
        if (value.isBlank()) return R.string.error_phone_required
        val normalized = value.replace(Regex("[\\s-]"), "")
        return if (EGYPTIAN_MOBILE_REGEX.matches(normalized)) {
            null
        } else {
            R.string.error_invalid_egyptian_phone
        }
    }

    private companion object {
        val EGYPTIAN_MOBILE_REGEX = Regex("^(\\+20|0)?1[0125]\\d{8}$")
    }
}
