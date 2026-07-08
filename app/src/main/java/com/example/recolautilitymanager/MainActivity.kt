package com.example.recolautilitymanager

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.recolautilitymanager.location.GeoLocationService
import com.example.recolautilitymanager.location.LocationViewModel
import com.example.recolautilitymanager.navigation.MainApp
import com.example.recolautilitymanager.ui.theme.ReCoLAUtilityManagerTheme

class MainActivity : ComponentActivity() {

    companion object {
        private const val GPS_LOCATION_PERMISSION_REQUEST = 1001
    }

    private val locationViewModel: LocationViewModel by viewModels()

    private var geoLocationService: GeoLocationService? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }

            ReCoLAUtilityManagerTheme(darkTheme = isDarkTheme) {
                MainApp(
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = { isDarkTheme = it },
                    locationViewModel = locationViewModel
                )
            }
        }
    }

     fun startLocationUpdates() {
        val granted = ContextCompat.checkSelfPermission(
            this,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                GPS_LOCATION_PERMISSION_REQUEST
            )
            return
        }

        if (geoLocationService == null) {
            geoLocationService = GeoLocationService(this, locationViewModel)
        }
        geoLocationService?.start()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == GPS_LOCATION_PERMISSION_REQUEST) {
            val granted = grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED

            if (granted) {
                startLocationUpdates()
            } else {
                locationViewModel.setPermissionUnavailable()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        geoLocationService?.stop()
        geoLocationService = null
    }
}

@Composable
fun FloatingBottomBar() {
    Box(modifier = Modifier.fillMaxSize()) {

        Surface(
            shape = RoundedCornerShape(30.dp),
            tonalElevation = 8.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp, 16.dp, 16.dp, 30.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { /* Home */ }) {
                    Icon(Icons.Default.Home, contentDescription = "Home")
                }
                IconButton(onClick = { /* Tenants */ }) {
                    Icon(Icons.Default.Person, contentDescription = "Tenants")
                }
                IconButton(onClick = { /* Bills */ }) {
                    Icon(Icons.Default.Receipt, contentDescription = "Bills")
                }
                IconButton(onClick = { /* Settings */ }) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            }
        }
    }
}
