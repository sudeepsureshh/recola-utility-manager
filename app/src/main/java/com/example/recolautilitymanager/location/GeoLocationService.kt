package com.example.recolautilitymanager.location

import android.content.Context
import android.location.LocationManager
import android.util.Log

class GeoLocationService(
    context: Context,
    private val locationViewModel: LocationViewModel
) {

    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private var listener: GeoLocationListener? = null

    fun start() {
        try {
            locationViewModel.setLoading()

            if (listener == null) {
                listener = GeoLocationListener().also {
                    it.locationViewModel = locationViewModel
                }
            }

            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000L,
                10f,
                listener!!
            )

            val lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            if (lastKnown != null) {
                locationViewModel.setLocation(lastKnown.latitude, lastKnown.longitude)
            }

        } catch (ex: SecurityException) {
            Log.e("GeoLocationService", "No permission for location", ex)
            locationViewModel.setPermissionUnavailable()
        }
    }

    fun stop() {
        listener?.let { locationManager.removeUpdates(it) }
        listener = null
    }
}