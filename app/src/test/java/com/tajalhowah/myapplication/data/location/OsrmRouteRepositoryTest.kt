package com.tajalhowah.myapplication.data.location

import com.tajalhowah.myapplication.domain.model.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class OsrmRouteRepositoryTest {

    @Test
    fun `parses OSRM GeoJSON coordinates from longitude latitude to latitude longitude`() {
        val route = parseOsrmRoute(
            """
            {
              "code": "Ok",
              "routes": [{
                "distance": 1234.5,
                "duration": 95.0,
                "geometry": {
                  "type": "LineString",
                  "coordinates": [[31.2, 30.1], [31.4, 30.3]]
                }
              }]
            }
            """.trimIndent(),
        )

        assertEquals(listOf(GeoPoint(30.1, 31.2), GeoPoint(30.3, 31.4)), route.points)
        assertEquals(1234.5, route.distanceMeters, 0.0)
        assertEquals(95.0, route.durationSeconds, 0.0)
        assertFalse(route.isFallback)
    }
}
