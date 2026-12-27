package com.tajalhowah.myapplication.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.data.location.GeocodingService
import com.tajalhowah.myapplication.data.location.PlaceSuggestion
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
)

@HiltViewModel
class LocationPickerViewModel @Inject constructor(
    private val geocodingService: GeocodingService,
) : ViewModel() {

    private val _state = MutableStateFlow(LocationSearchUiState())
    val state: StateFlow<LocationSearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null
    private var skipNext = false

    fun skipNextSearch() {
        skipNext = true
        _state.value = LocationSearchUiState()
    }

    fun search(query: String) {
        searchJob?.cancel()
        if (skipNext) {
            skipNext = false
            return
        }
        if (query.trim().length < 1) {
            _state.value = LocationSearchUiState()
            return
        }
        _state.update { it.copy(isSearching = true, hasError = false) }
        searchJob = viewModelScope.launch {
            try {
                val suggestions = geocodingService.searchPlaces(query)
                _state.value = LocationSearchUiState(suggestions = suggestions)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = LocationSearchUiState(hasError = true)
            }
        }
    }
}
