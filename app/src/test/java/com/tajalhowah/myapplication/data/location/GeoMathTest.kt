package com.tajalhowah.myapplication.data.location

import com.tajalhowah.myapplication.domain.model.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeoMathTest {

    @Test
    fun `cairo to alexandria distance is realistic`() {
        val cairo = GeoPoint(30.0444, 31.2357)
        val alex = GeoPoint(31.2001, 29.9187)
        val distance = GeoMath.distanceKm(cairo, alex)
        // المسافة الحقيقية ~180 كم على خط الطول — نتحقق من النطاق
        assertTrue("distance=$distance", distance in 160.0..200.0)
    }

    @Test
    fun `same point distance is zero`() {
        val p = GeoPoint(30.0, 31.0)
        assertEquals(0.0, GeoMath.distanceKm(p, p), 0.001)
    }

    @Test
    fun `duration estimate scales with distance`() {
        assertEquals(0, GeoMath.estimatedDurationMinutes(0.0))
        assertTrue(GeoMath.estimatedDurationMinutes(110.0, 55.0) in 119..121)
    }

    @Test
    fun `bounds center averages points`() {
        val center = GeoMath.boundsCenter(listOf(GeoPoint(0.0, 0.0), GeoPoint(10.0, 20.0)))
        assertEquals(5.0, center.latitude, 0.001)
        assertEquals(10.0, center.longitude, 0.001)
    }
}
