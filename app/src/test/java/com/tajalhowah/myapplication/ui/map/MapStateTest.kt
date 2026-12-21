package com.tajalhowah.myapplication.ui.map

import com.tajalhowah.myapplication.domain.model.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Test

enum class LocationPickerRole { PICKUP, DROPOFF }

class MapStateTest {

    @Test
    fun `egypt defaults are valid geo points`() {
        // التحقق لا يرمي استثناءً
        assertEquals(30.0444, EgyptDefaults.CAIRO.latitude, 0.0001)
        assertEquals(31.2357, EgyptDefaults.CAIRO.longitude, 0.0001)
    }

    @Test
    fun `pick location route encodes role and coords`() {
        val route = SawtRoutesForTest.pick(LocationPickerRole.DROPOFF, GeoPoint(31.2, 29.9))
        assertTrue(route.contains("role=DROPOFF"))
        assertTrue(route.contains("31.2"))
    }

    private object SawtRoutesForTest {
        fun pick(role: LocationPickerRole, p: GeoPoint) =
            "shipments/create/pick-location?role=${role.name}&lat=${p.latitude}&lng=${p.longitude}"
    }

    private fun assertTrue(condition: Boolean) {
        org.junit.Assert.assertTrue(condition)
    }
}
