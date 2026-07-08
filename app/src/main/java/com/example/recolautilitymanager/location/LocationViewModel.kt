package com.example.recolautilitymanager.location

import android.location.Location
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class LocationViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState

    fun setLoading() {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null
        )
    }

    fun setLocation(lat: Double, lon: Double) {
        val location = Location("manual").apply {
            latitude = lat
            longitude = lon
        }
        _uiState.value = LocationUiState(
            isLoading = false,
            error = null,
            lastKnownLocation = location
        )
    }

    fun setError(message: String) {
        _uiState.value = LocationUiState(
            isLoading = false,
            error = message,
            lastKnownLocation = _uiState.value.lastKnownLocation
        )
    }

    fun setPermissionUnavailable() {
        setError("Location permission not granted.")
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

}