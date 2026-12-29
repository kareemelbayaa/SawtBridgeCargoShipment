package com.tajalhowah.myapplication.ui.create

import androidx.lifecycle.SavedStateHandle
import com.tajalhowah.myapplication.R
import com.tajalhowah.myapplication.domain.model.AuthSession
import com.tajalhowah.myapplication.domain.model.DriverLocation
import com.tajalhowah.myapplication.domain.model.DriverProfile
import com.tajalhowah.myapplication.domain.model.Shipment
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import com.tajalhowah.myapplication.domain.model.User
import com.tajalhowah.myapplication.domain.model.VehicleType
import com.tajalhowah.myapplication.domain.repository.AuthRepository
import com.tajalhowah.myapplication.domain.repository.ShipmentRepository
import com.tajalhowah.myapplication.domain.usecase.CreateShipmentUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateShipmentViewModelTest {
    @Test
    fun routeStepRequiresAddressesAndValidEgyptianMobilePhones() {
        val viewModel = newViewModel()

        assertFalse(viewModel.validateStep(1))
        assertEquals(R.string.error_pickup_address_required, viewModel.state.value.fieldErrors["pickupAddress"])
        assertEquals(R.string.error_dropoff_address_required, viewModel.state.value.fieldErrors["dropoffAddress"])
        assertEquals(R.string.error_phone_required, viewModel.state.value.fieldErrors["pickupContactPhone"])
        assertEquals(R.string.error_phone_required, viewModel.state.value.fieldErrors["dropoffContactPhone"])

        viewModel.onPickupAddressChange("Cairo")
        viewModel.onDropoffAddressChange("Alexandria")
        viewModel.onPickupContactPhoneChange("+20 100-123-4567")
        viewModel.onDropoffContactPhoneChange("01012345678")

        assertTrue(viewModel.validateStep(1))
        assertFalse(viewModel.state.value.fieldErrors.containsKey("pickupContactPhone"))
        assertFalse(viewModel.state.value.fieldErrors.containsKey("dropoffContactPhone"))

        viewModel.onDropoffContactPhoneChange("011123")
        assertFalse(viewModel.validateStep(1))
        assertEquals(
            R.string.error_invalid_egyptian_phone,
            viewModel.state.value.fieldErrors["dropoffContactPhone"],
        )
    }

    @Test
    fun cargoStepRequiresDescriptionVehicleAndPositiveOptionalWeight() {
        val viewModel = newViewModel()

        assertFalse(viewModel.validateStep(2))
        assertEquals(R.string.error_shipment_description_required, viewModel.state.value.fieldErrors["cargoDescription"])
        assertEquals(R.string.error_vehicle_type_required, viewModel.state.value.fieldErrors["requiredVehicleType"])

        viewModel.onCargoDescriptionChange("Household boxes")
        viewModel.onVehicleTypeChange(VehicleType.entries.first())
        viewModel.onWeightChange("0")
        assertFalse(viewModel.validateStep(2))
        assertEquals(R.string.error_invalid_weight, viewModel.state.value.fieldErrors["weightKg"])

        viewModel.onWeightChange("")
        assertTrue(viewModel.validateStep(2))
        viewModel.onWeightChange("12.5")
        assertTrue(viewModel.validateStep(2))
    }

    @Test
    fun budgetStepAllowsBlankAndRequiresAnyEnteredValueToBePositive() {
        val viewModel = newViewModel()

        assertTrue(viewModel.validateStep(3))
        viewModel.onMaxBudgetChange("0")
        assertFalse(viewModel.validateStep(3))
        assertEquals(R.string.error_invalid_budget, viewModel.state.value.fieldErrors["maxBudget"])

        viewModel.onMaxBudgetChange("2500")
        assertTrue(viewModel.validateStep(3))
        assertFalse(viewModel.state.value.fieldErrors.containsKey("maxBudget"))
    }

    private fun newViewModel() = CreateShipmentViewModel(
        createShipment = CreateShipmentUseCase(EmptyShipmentRepository()),
        authRepository = EmptyAuthRepository(),
        savedStateHandle = SavedStateHandle(),
    )
}

private class EmptyAuthRepository : AuthRepository {
    override val session: Flow<AuthSession?> = flowOf(null)
    override suspend fun currentUser(): User? = null
    override suspend fun loginWithPhone(phone: String, password: String): Result<AuthSession> =
        Result.failure(UnsupportedOperationException())
    override suspend fun register(
        name: String,
        phone: String,
        password: String,
        isDriver: Boolean,
        vehicleType: VehicleType?,
        vehiclePlate: String?,
    ): Result<AuthSession> = Result.failure(UnsupportedOperationException())
    override suspend fun logout() = Unit
    override suspend fun updateDriverProfile(profile: DriverProfile): Result<DriverProfile> =
        Result.failure(UnsupportedOperationException())
    override suspend fun setDriverAvailable(available: Boolean): Result<Unit> =
        Result.failure(UnsupportedOperationException())
}

private class EmptyShipmentRepository : ShipmentRepository {
    override fun observeShipment(shipmentId: String): Flow<Shipment?> = flowOf(null)
    override fun observeMyShipments(customerId: String): Flow<List<Shipment>> = flowOf(emptyList())
    override fun observeShipmentsByStatus(status: ShipmentStatus): Flow<List<Shipment>> = flowOf(emptyList())
    override fun observeDriverShipments(driverId: String): Flow<List<Shipment>> = flowOf(emptyList())
    override fun observeAllShipments(): Flow<List<Shipment>> = flowOf(emptyList())
    override suspend fun getShipment(shipmentId: String): Result<Shipment> =
        Result.failure(UnsupportedOperationException())
    override suspend fun createShipment(shipment: Shipment): Result<Shipment> =
        Result.success(shipment)
    override suspend fun updateShipmentStatus(
        shipmentId: String,
        status: ShipmentStatus,
    ): Result<Shipment> = Result.failure(UnsupportedOperationException())
    override suspend fun cancelShipment(
        shipmentId: String,
        reason: String?,
    ): Result<Shipment> = Result.failure(UnsupportedOperationException())
    override suspend fun acceptBid(shipmentId: String, bidId: String): Result<Shipment> =
        Result.failure(UnsupportedOperationException())
    override suspend fun updateDriverLocation(
        shipmentId: String,
        location: DriverLocation,
    ): Result<Unit> = Result.success(Unit)
    override suspend fun completeShipment(shipmentId: String): Result<Shipment> =
        Result.failure(UnsupportedOperationException())
}
