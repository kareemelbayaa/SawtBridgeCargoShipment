package com.tajalhowah.myapplication.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tajalhowah.myapplication.domain.repository.OnboardingStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Holds onboarding completion state exposed as `Boolean?`:
 * `null` while loading (until the first DataStore emission) so Login never flashes,
 * then `true`/`false` once persisted state is known.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val onboardingStore: OnboardingStore,
) : ViewModel() {

    private val _completed = MutableStateFlow<Boolean?>(null)
    val completed: StateFlow<Boolean?> = _completed.asStateFlow()

    init {
        viewModelScope.launch {
            onboardingStore.completedFlow.collect { completed ->
                _completed.value = completed
            }
        }
    }

    fun complete() {
        viewModelScope.launch {
            onboardingStore.markCompleted()
            _completed.value = true
        }
    }

    fun reset() {
        viewModelScope.launch {
            onboardingStore.reset()
            _completed.value = false
        }
    }
}
