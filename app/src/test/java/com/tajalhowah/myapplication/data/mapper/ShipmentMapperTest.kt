package com.tajalhowah.myapplication.data.mapper

import com.tajalhowah.myapplication.data.remote.dto.BidDto
import com.tajalhowah.myapplication.data.remote.dto.GeoPointDto
import com.tajalhowah.myapplication.data.remote.dto.MoneyDto
import com.tajalhowah.myapplication.data.remote.dto.ShipmentDto
import com.tajalhowah.myapplication.data.remote.dto.ShipmentLocationDto
import com.tajalhowah.myapplication.data.remote.mapper.toDomain
import com.tajalhowah.myapplication.data.remote.mapper.toDto
import com.tajalhowah.myapplication.domain.model.BidStatus
import com.tajalhowah.myapplication.domain.model.CargoType
import com.tajalhowah.myapplication.domain.model.ShipmentStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShipmentMapperTest {

    private fun sampleDto() = ShipmentDto(
        id = "ship-1",
        customerId = "cust-1",
        status = "PENDING_BIDS",
        cargoType = "HEAVY_MACHINERY",
        cargoDescription = "حفار",
        weightKg = 1200.0,
        requiredVehicleTypes = listOf("HEAVY_TRUCK", "UNKNOWN_X"),
        pickupLocation = ShipmentLocationDto(
            id = "p1",
            point = GeoPointDto(latitude = 30.05, longitude = 31.24, addressLabel = "القاهرة"),
        ),
        dropoffLocation = ShipmentLocationDto(
            id = "d1",
            point = GeoPointDto(latitude = 31.20, longitude = 29.92, addressLabel = "الإسكندرية"),
        ),
        maxBudget = MoneyDto(minorUnits = 500_000, currencyCode = "EGP"),
        createdAtEpochMs = 1_000L,
        updatedAtEpochMs = 1_000L,
    )

    @Test
    fun `dto to domain maps enums and money`() {
        val domain = sampleDto().toDomain()
        assertEquals("ship-1", domain.id)
        assertEquals(ShipmentStatus.PENDING_BIDS, domain.status)
        assertEquals(CargoType.HEAVY_MACHINERY, domain.cargoType)
        assertEquals(500_000L, domain.maxBudget!!.minorUnits)
        assertEquals("EGP", domain.maxBudget!!.currencyCode)
        assertEquals(30.05, domain.pickupLocation.point.latitude, 0.0)
        // القيم غير المعروفة تُتجاهل بأمان
        assertEquals(1, domain.requiredVehicleTypes.size)
    }

    @Test
    fun `domain to dto round trip preserves fields`() {
        val dto = sampleDto()
        val roundTripped = dto.toDomain().toDto()
        assertEquals(dto.id, roundTripped.id)
        assertEquals(dto.status, roundTripped.status)
        assertEquals(dto.cargoDescription, roundTripped.cargoDescription)
        assertEquals(dto.maxBudget, roundTripped.maxBudget)
        assertEquals(dto.pickupLocation.point.latitude, roundTripped.pickupLocation.point.latitude, 0.0)
    }

    @Test
    fun `unknown status falls back safely`() {
        val dto = sampleDto().copy(status = "SOMETHING_NEW")
        assertEquals(ShipmentStatus.DRAFT, dto.toDomain().status)
    }

    @Test
    fun `bid mapper round trip`() {
        val dto = BidDto(
            id = "bid-1",
            shipmentId = "ship-1",
            driverId = "driver-1",
            amount = MoneyDto(minorUnits = 45_000, currencyCode = "egp"),
            status = "PENDING",
            createdAtEpochMs = 100L,
            updatedAtEpochMs = 100L,
        )
        val domain = dto.toDomain()
        assertEquals(BidStatus.PENDING, domain.status)
        assertEquals("EGP", domain.amount.currencyCode)
        val back = domain.toDto()
        assertEquals(dto.id, back.id)
        assertEquals(45_000L, back.amount.minorUnits)
        assertTrue(back.amount.currencyCode.equals("EGP", ignoreCase = true))
    }
}
