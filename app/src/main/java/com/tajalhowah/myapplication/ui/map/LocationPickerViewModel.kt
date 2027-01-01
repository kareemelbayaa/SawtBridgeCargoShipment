package com.tajalhowah.myapplication.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.data.location.GeocodingService
import com.tajalhowah.myapplication.data.location.PlaceSuggestion
import com.tajalhowah.myapplication.domain.model.GeoPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LocationSearchUiState(
    val suggestions: List<PlaceSuggestion> = emptyList(),
    val isSearching: Boolean = false,
    val hasError: Boolean = false,
    val selectedPoint: GeoPoint? = null,
    val resolvedAddress: String? = null,
    val isLocating: Boolean = false,
    val locationError: Boolean = false,
) {
    val hasLocationError: Boolean
        get() = locationError
}

@HiltViewModel
class LocationPickerViewModel @Inject constructor(
    private val geocodingService: GeocodingService,
) : ViewModel() {

    private val _state = MutableStateFlow(LocationSearchUiState())
    val state: StateFlow<LocationSearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null
    private var locationJob: Job? = null
    private var skipNext = false

    fun skipNextSearch() {
        searchJob?.cancel()
        skipNext = true
        _state.update {
            it.copy(
                suggestions = emptyList(),
                isSearching = false,
                hasError = false,
            )
        }
    }

    fun search(query: String) {
        searchJob?.cancel()
        if (skipNext) {
            skipNext = false
            return
        }
        if (query.trim().length < 1) {
            _state.update {
                it.copy(
                    suggestions = emptyList(),
                    isSearching = false,
                    hasError = false,
                )
            }
            return
        }
        _state.update { it.copy(isSearching = true, hasError = false) }
        searchJob = viewModelScope.launch {
            try {
                val suggestions = geocodingService.searchPlaces(query)
                _state.update {
                    it.copy(
                        suggestions = suggestions,
                        isSearching = false,
                        hasError = false,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        suggestions = emptyList(),
                        isSearching = false,
                        hasError = true,
                    )
                }
            }
        }
    }

    fun onMapTapped(point: GeoPoint) {
        searchJob?.cancel()
        locationJob?.cancel()
        _state.update {
            it.copy(
                suggestions = emptyList(),
                isSearching = false,
                hasError = false,
                selectedPoint = point,
                resolvedAddress = point.addressLabel,
                isLocating = false,
                locationError = false,
            )
        }
        locationJob = viewModelScope.launch {
            try {
                val address = geocodingService.reverseGeocode(point)
                if (!address.isNullOrBlank()) {
                    val resolved = point.copy(addressLabel = address)
                    _state.update {
                        it.copy(
                            selectedPoint = resolved,
                            resolvedAddress = address,
                        )
                    }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                // Keep the tapped point; the screen shows a friendly fallback label instead of coordinates.
            }
        }
    }

    fun useCurrentLocation() {
        searchJob?.cancel()
        locationJob?.cancel()
        _state.update {
            it.copy(
                suggestions = emptyList(),
                isSearching = false,
                hasError = false,
                isLocating = true,
                locationError = false,
            )
        }
        locationJob = viewModelScope.launch {
            val point = try {
                geocodingService.currentLocation()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                null
            }
            if (point == null) {
                _state.update { it.copy(isLocating = false, locationError = true) }
                return@launch
            }
            val address = try {
                geocodingService.reverseGeocode(point)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                null
            }
            val resolved = if (!address.isNullOrBlank()) {
                point.copy(addressLabel = address)
            } else {
                point
            }
            _state.update {
                it.copy(
                    isLocating = false,
                    locationError = false,
                    selectedPoint = resolved,
                    resolvedAddress = resolved.addressLabel,
                )
            }
        }
    }

    fun onLocationPermissionDenied() {
        locationJob?.cancel()
        _state.update { it.copy(isLocating = false, locationError = true) }
    }

    fun onSuggestionSelected(point: GeoPoint) {
        searchJob?.cancel()
        locationJob?.cancel()
        skipNext = true
        _state.update {
            it.copy(
                suggestions = emptyList(),
                isSearching = false,
                hasError = false,
                selectedPoint = point,
                resolvedAddress = point.addressLabel,
                isLocating = false,
                locationError = false,
            )
        }
    }
}
