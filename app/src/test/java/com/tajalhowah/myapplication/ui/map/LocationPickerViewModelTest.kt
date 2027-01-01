package com.tajalhowah.myapplication.ui.map

import com.tajalhowah.myapplication.data.location.GeocodingService
import com.tajalhowah.myapplication.data.location.PlaceSuggestion
import com.tajalhowah.myapplication.domain.model.GeoPoint
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class LocationPickerViewModelTest {

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onMapTapped resolves a readable address and keeps the tapped point`() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val service = FakeGeocodingService(reverseAddress = "شارع التحرير، الدقي، الجيزة")
        val viewModel = LocationPickerViewModel(service)
        val tapped = GeoPoint(30.0382, 31.2113)

        viewModel.onMapTapped(tapped)

        assertEquals("شارع التحرير، الدقي، الجيزة", viewModel.state.value.resolvedAddress)
        assertEquals("شارع التحرير، الدقي، الجيزة", viewModel.state.value.selectedPoint?.addressLabel)
        assertEquals(30.0382, viewModel.state.value.selectedPoint?.latitude ?: 0.0, 0.0001)
        assertEquals(31.2113, viewModel.state.value.selectedPoint?.longitude ?: 0.0, 0.0001)
        assertEquals(tapped, service.lastReverseGeocoded)
    }

    @Test
    fun `onMapTapped keeps the point when reverse geocoding fails`() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val service = FakeGeocodingService(reverseThrows = true)
        val viewModel = LocationPickerViewModel(service)
        val tapped = GeoPoint(30.0382, 31.2113)

        viewModel.onMapTapped(tapped)

        assertEquals(tapped, viewModel.state.value.selectedPoint)
        assertNull(viewModel.state.value.resolvedAddress)
        assertFalse(viewModel.state.value.hasLocationError)
    }

    @Test
    fun `useCurrentLocation populates coordinates and resolved address`() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val current = GeoPoint(30.0444, 31.2357)
        val service = FakeGeocodingService(
            reverseAddress = "القاهرة، مصر",
            currentLocationResult = current,
        )
        val viewModel = LocationPickerViewModel(service)

        viewModel.useCurrentLocation()

        val state = viewModel.state.value
        assertFalse(state.isLocating)
        assertFalse(state.hasLocationError)
        assertEquals("القاهرة، مصر", state.resolvedAddress)
        assertEquals("القاهرة، مصر", state.selectedPoint?.addressLabel)
        assertEquals(30.0444, state.selectedPoint?.latitude ?: 0.0, 0.0001)
        assertEquals(31.2357, state.selectedPoint?.longitude ?: 0.0, 0.0001)
        assertEquals(current, service.lastReverseGeocoded)
    }

    @Test
    fun `useCurrentLocation exposes loading then error when GPS is unavailable`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val gate = CompletableDeferred<GeoPoint?>()
        val service = FakeGeocodingService(currentLocationGate = gate)
        val viewModel = LocationPickerViewModel(service)

        viewModel.useCurrentLocation()
        runCurrent()
        assertTrue(viewModel.state.value.isLocating)

        gate.complete(null)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isLocating)
        assertTrue(state.hasLocationError)
        assertNull(state.selectedPoint)
        assertNull(state.resolvedAddress)
    }

    @Test
    fun `denied location permission surfaces a location error`() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        val viewModel = LocationPickerViewModel(FakeGeocodingService())

        viewModel.onLocationPermissionDenied()

        assertTrue(viewModel.state.value.hasLocationError)
        assertFalse(viewModel.state.value.isLocating)
        assertNull(viewModel.state.value.selectedPoint)
    }
}

private class FakeGeocodingService(
    private val reverseAddress: String? = "Cairo, Egypt",
    private val currentLocationResult: GeoPoint? = GeoPoint(30.0444, 31.2357),
    private val currentLocationGate: CompletableDeferred<GeoPoint?>? = null,
    private val reverseThrows: Boolean = false,
) : GeocodingService {
    var lastReverseGeocoded: GeoPoint? = null

    override suspend fun searchPlaces(query: String, limit: Int): List<PlaceSuggestion> = emptyList()

    override suspend fun reverseGeocode(point: GeoPoint): String? {
        lastReverseGeocoded = point
        if (reverseThrows) throw IOException("reverse geocoding unavailable")
        return reverseAddress
    }

    override suspend fun currentLocation(): GeoPoint? =
        if (currentLocationGate != null) currentLocationGate.await() else currentLocationResult
}
