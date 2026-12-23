package com.tajalhowah.myapplication.ui.create

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.model.CargoType
import com.tajalhowah.myapplication.domain.model.GeoPoint
import com.tajalhowah.myapplication.domain.model.Money
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentLocation
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.Urgency
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.usecase.CreateShipmentUseCase
import com.tajalhowah.myapplication.ui.components.LocaleHelper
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
    val pickupAddress: String = "القاهرة — مدينة نصر",
    val dropoffAddress: String = "الإسكندرية — سموحة",
    val pickupPoint: GeoPoint = GeoPoint(30.0444, 31.2357, "القاهرة — مدينة نصر"),
    val dropoffPoint: GeoPoint = GeoPoint(31.2001, 29.9187, "الإسكندرية — سموحة"),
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
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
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
            _state.update { it.copy(fieldErrors = errors, errorMessage = if (LocaleHelper.isArabicLocale()) "راجع الحقول المطلوبة" else "Please review the highlighted fields") }
            return
        }

        _state.update { it.copy(isSubmitting = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val customerId = authRepository.currentUser()?.id
            if (customerId == null) {
                _state.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = if (LocaleHelper.isArabicLocale()) "يرجى تسجيل الدخول أولاً" else "Please sign in first",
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
                    _events.send(CreateShipmentEvent.Created(created.id))
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: (if (LocaleHelper.isArabicLocale()) "تعذر إنشاء الشحنة" else "Could not create shipment"),
                        )
                    }
                }
        }
    }

    private fun validate(state: CreateShipmentUiState): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (state.cargoDescription.isBlank()) errors["cargoDescription"] = if (LocaleHelper.isArabicLocale()) "وصف الشحنة مطلوب" else "Shipment description is required"
        if (state.pickupAddress.isBlank()) errors["pickupAddress"] = if (LocaleHelper.isArabicLocale()) "عنوان الاستلام مطلوب" else "Pickup address is required"
        if (state.dropoffAddress.isBlank()) errors["dropoffAddress"] = if (LocaleHelper.isArabicLocale()) "عنوان التسليم مطلوب" else "Dropoff address is required"
        val weight = state.weightKg.toDoubleOrNull()
        if (state.weightKg.isNotBlank() && (weight == null || weight <= 0)) {
            errors["weightKg"] = if (LocaleHelper.isArabicLocale()) "الوزن يجب أن يكون أكبر من صفر" else "Weight must be greater than zero"
        }
        val budget = state.maxBudgetMajor.toDoubleOrNull()
        if (state.maxBudgetMajor.isNotBlank() && (budget == null || budget <= 0)) {
            errors["maxBudget"] = if (LocaleHelper.isArabicLocale()) "الميزانية يجب أن تكون أكبر من صفر" else "Budget must be greater than zero"
        }
        return errors
    }
}
