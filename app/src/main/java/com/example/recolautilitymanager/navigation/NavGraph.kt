package com.example.recolautilitymanager.navigation

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.recolautilitymanager.TodoApplication
import com.example.recolautilitymanager.bills.BillDetailsScreen
import com.example.recolautilitymanager.bills.BillSplitScreen
import com.example.recolautilitymanager.bills.BillViewModel
import com.example.recolautilitymanager.bills.BillsScreen
import com.example.recolautilitymanager.emails.EmailBillRequestScreen
import com.example.recolautilitymanager.location.LocationViewModel
import com.example.recolautilitymanager.payment.PaymentViewModel
import com.example.recolautilitymanager.properties.AddPropertyScreen
import com.example.recolautilitymanager.properties.EditPropertyRoute
import com.example.recolautilitymanager.properties.PropertyDetailsRoute
import com.example.recolautilitymanager.properties.PropertyViewModel
import com.example.recolautilitymanager.supplier.SupplierViewModel
import com.example.recolautilitymanager.tenants.TenantBillViewModel
import com.example.recolautilitymanager.tenants.TenantViewModel
import com.example.recolautilitymanager.tenants.TenantsScreen
import com.example.recolautilitymanager.ui.screens.*
import com.example.recolautilitymanager.tenants.TenantManagementScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    listState: LazyListState,
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit,
    locationViewModel: LocationViewModel
) {
    val app = LocalContext.current.applicationContext as TodoApplication
    val propertyViewModel: PropertyViewModel = viewModel(
        factory = PropertyViewModel.Factory(app.propertyRepository)
    )
    val supplierViewModel: SupplierViewModel = viewModel(
        factory = SupplierViewModel.Factory(app.supplierRepository)
    )
    val billsViewModel: BillViewModel = viewModel(
        factory = BillViewModel.Factory(app.billRepository)
    )
    val tenantViewModel: TenantViewModel = viewModel(
        factory = TenantViewModel.Factory(app.tenantRepository)
    )
    val tenantBillViewModel: TenantBillViewModel = viewModel(
        factory = TenantBillViewModel.Factory(app.tenantBillRepository)
    )
    val paymentViewModel: PaymentViewModel = viewModel(
        factory = PaymentViewModel.Factory(app.paymentRepository)
    )
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                listState = listState,
                navController = navController,
                propertyViewModel = propertyViewModel,
                tenantBillViewModel = tenantBillViewModel,
                tenantViewModel = tenantViewModel,
                billsViewModel = billsViewModel,
               locationViewModel = locationViewModel
            )
        }
        composable(
            route = "billDetails/{propertyId}"
        ) { backStackEntry ->
            val propertyId =
                backStackEntry.arguments?.getString("propertyId")?.toIntOrNull() ?: 0
            BillDetailsScreen(
                propertyId = propertyId,
                navController = navController,
                billViewModel = billsViewModel
            )
        }
        composable(Screen.Tenants.route) {
            TenantsScreen(
                navController = navController,
                tenantViewModel = tenantViewModel
            )
        }
        composable(Screen.Bills.route) {
            BillsScreen(
                navController = navController,
                billViewModel = billsViewModel
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                navController = navController,
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle
            )
        }
        composable("addProperty") {
            AddPropertyScreen(
                navController = navController,
                propertyViewModel = propertyViewModel,
                supplierViewModel = supplierViewModel,
                billsViewModel = billsViewModel,
                tenantViewModel = tenantViewModel,
                tenantBillViewModel = tenantBillViewModel,
                locationViewModel = locationViewModel,
                landlordId = 1
            )
        }
        composable("propertyDetails/{propertyId}") { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getString("propertyId")?.toIntOrNull() ?: 0

            PropertyDetailsRoute(
                propertyId = propertyId,
                navController = navController,
                propertyViewModel = propertyViewModel,
                supplierViewModel = supplierViewModel,
                billViewModel = billsViewModel,
                tenantViewModel = tenantViewModel
            )
        }
        composable(
            route = "tenantManagement/{tenantId}",
            arguments = listOf(navArgument("tenantId") { type = NavType.IntType })
        ) { backStackEntry ->
            val tenantIdArg = backStackEntry.arguments?.getInt("tenantId")
            val tenantId = tenantIdArg ?: run {
                navController.popBackStack()
                return@composable
            }
            TenantManagementScreen(
                tenantId = tenantId,
                tenantViewModel= tenantViewModel,
                tenantBillViewModel = tenantBillViewModel,
                paymentViewModel = paymentViewModel,
                billsViewModel = billsViewModel,
                propertyViewModel = propertyViewModel,
                navController = navController,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "editProperty/{propertyId}",
            arguments = listOf(navArgument("propertyId") { type = NavType.IntType })
        ) { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getInt("propertyId") ?: 0
            EditPropertyRoute(
                propertyId = propertyId,
                navController = navController,
                propertyViewModel = propertyViewModel,
                supplierViewModel = supplierViewModel,
                billViewModel = billsViewModel,
                tenantViewModel = tenantViewModel,
                tenantBillViewModel = tenantBillViewModel
            )
        }
        composable(
            route = "billSplit/{billId}",
            arguments = listOf(navArgument("billId") { type = NavType.IntType })
        ) { backStackEntry ->
            val billId = backStackEntry.arguments?.getInt("billId") ?: run {
                navController.popBackStack()
                return@composable
            }
            BillSplitScreen(
                billId = billId,
                billViewModel = billsViewModel,
                tenantBillViewModel = tenantBillViewModel,
                navController = navController
            )
        }
        composable(
            route = "emailTenant/{tenantId}",
            arguments = listOf(navArgument("tenantId") { type = NavType.IntType })
        ) { backStackEntry ->
            val tenantId = backStackEntry.arguments?.getInt("tenantId") ?: 0
            EmailBillRequestScreen(
                tenantId = tenantId,
                navController = navController,
                tenantViewModel = tenantViewModel,
                tenantBillViewModel = tenantBillViewModel,
                paymentViewModel = paymentViewModel,
                billViewModel = billsViewModel
            )
        }

        composable(Screen.Terms.route)   { TermsScreen(navController = navController) }
        composable(Screen.Privacy.route) { PrivacyScreen(navController = navController) }
        composable(Screen.Cookies.route) { CookiesScreen(navController = navController) }
        composable("archived_properties") {
            ArchivedPropertiesScreen(
                navController = navController,
                propertyViewModel = propertyViewModel,
                billsViewModel = billsViewModel
            )
        }
    }
}

