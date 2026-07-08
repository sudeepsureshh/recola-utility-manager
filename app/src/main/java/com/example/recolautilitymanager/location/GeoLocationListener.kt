package com.example.recolautilitymanager.location

import android.location.Location
import android.location.LocationListener
import android.os.Bundle
import android.util.Log

class GeoLocationListener :  LocationListener {
    lateinit var locationViewModel: LocationViewModel

    override
    fun onLocationChanged(location: Location) {
        Log.d("GeoLocationListener", "New location: ${location.latitude}, ${location.longitude}")
        locationViewModel.setLocation(location.latitude, location.longitude)
    }
    @Deprecated("Deprecated in Java")
    override
    fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
    }
    override fun onProviderEnabled(provider: String) {
    }
    override fun onProviderDisabled(provider: String) {
        locationViewModel.setError("Location provider disabled.")
    }

}