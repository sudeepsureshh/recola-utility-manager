package com.example.recolautilitymanager.location

import android.location.Location

data class LocationUiState (

    val isLoading: Boolean = false,
    val error: String? = null,
    val lastKnownLocation: Location? = null


)
