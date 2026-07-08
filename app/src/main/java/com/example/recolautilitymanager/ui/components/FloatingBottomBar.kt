package com.example.recolautilitymanager.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.recolautilitymanager.navigation.Screen


@Composable
fun FloatingBottomBar(navController: NavController,  isDarkTheme: Boolean) {

    val screens = listOf(Screen.Home, Screen.Tenants, Screen.Bills, Screen.Settings)
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val activeColor = Color(0xFF05589A)
    val inactiveColor = if (isDarkTheme) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        Color(0xFF000000)
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            tonalElevation = 8.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp, 16.dp, 12.dp, 30.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {

                screens.forEach { screen ->
                    val selected = currentRoute == screen.route
                    val tintColor = if (selected) activeColor else inactiveColor

                    val (icon, label) = when (screen.route) {
                        Screen.Home.route -> Icons.Default.Home to "Home"
                        Screen.Tenants.route -> Icons.Default.Person to "Tenants"
                        Screen.Bills.route -> Icons.Default.ReceiptLong to "Bills"
                        Screen.Settings.route -> Icons.Default.Settings to "Settings"
                        else -> Icons.Default.Home to "Home"
                    }

                    Column(
                        modifier = Modifier
                            .clickable {
                                if (!selected) {
                                    navController.navigate(screen.route) {
                                        popUpTo(Screen.Home.route)
                                        launchSingleTop = true
                                    }
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = tintColor,
                            modifier = Modifier.size(24.dp)
                        )

                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tintColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}