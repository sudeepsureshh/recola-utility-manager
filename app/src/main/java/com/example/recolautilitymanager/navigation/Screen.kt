package com.example.recolautilitymanager.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector


sealed class Screen(
    val route: String,
    val icon: ImageVector? = null,
    val label: String? = null
) {
    object Home : Screen("home", Icons.Default.Home, "Home")
    object Tenants : Screen("tenants", Icons.Default.Person, "Tenants")
    object Bills : Screen("bills", Icons.Default.Receipt, "Bills")
    object Settings : Screen("settings", Icons.Default.Settings, "Settings")
    object TenantManagement : Screen(
        "tenantManagement/{tenantId}",
        icon = Icons.Default.Person,
        label = "Tenant Details"
    ) {
        fun createRoute(tenantId: Int) = "tenantManagement/$tenantId"
    }
    object PropertyDetails : Screen(
        route = "propertyDetails/{propertyId}",
        icon = Icons.Default.Home,
        label = "Property"
    ) {
        fun routeWithId(propertyId: Int) = "propertyDetails/$propertyId"
    }
    object BillDetails : Screen(
        route = "billDetails/{propertyId}",
        icon = Icons.Default.Info,
        label = "Bill Details"
    ) {
        fun createRoute(propertyId: Int) = "billDetails/$propertyId"
    }
    object ArchivedProperties : Screen(
        route = "archived_properties",
        icon = Icons.Default.Archive,
        label = "Archived Properties"
    )
    object Terms : Screen("terms")
    object Privacy : Screen("privacy")
    object Cookies : Screen("cookies")
}
