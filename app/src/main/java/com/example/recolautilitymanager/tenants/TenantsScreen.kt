package com.example.recolautilitymanager.tenants

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recolautilitymanager.navigation.Screen
import java.util.concurrent.TimeUnit

private enum class TenantFilter { ALL, DUE_SOON, OVERDUE }


private fun daysUntilDue(dueDateMillis: Long?): Long? {
    if (dueDateMillis == null) return null
    val now = System.currentTimeMillis()
    val diff = dueDateMillis - now
    return TimeUnit.MILLISECONDS.toDays(diff)
}

private fun isDueSoon(dueDateMillis: Long?, windowDays: Long): Boolean {
    val d = daysUntilDue(dueDateMillis) ?: return false
    return d in 0..windowDays
}
private fun isOverdue(dueDateMillis: Long?): Boolean {
    val d = daysUntilDue(dueDateMillis) ?: return false
    return d < 0
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantsScreen(
    navController: NavController,
    tenantViewModel: TenantViewModel,
    dueSoonWindowDays: Long = 7

) {
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(TenantFilter.ALL) }


    val tenants by tenantViewModel.tenants.observeAsState(emptyList())

    val allCount = tenants.size
    val dueSoonCount = tenants.count { !it.isPaid && isDueSoon(it.dueDateMillis, dueSoonWindowDays) }
    val overdueCount = tenants.count { !it.isPaid && isOverdue(it.dueDateMillis) }

    val searchFiltered = tenants.filter {
        it.tenantName.contains(query, ignoreCase = true) ||
                it.propertyName.contains(query, ignoreCase = true)
    }

    val filteredTenants = when (activeFilter) {
        TenantFilter.ALL -> searchFiltered
        TenantFilter.DUE_SOON -> searchFiltered.filter { !it.isPaid && isDueSoon(it.dueDateMillis, dueSoonWindowDays) }
        TenantFilter.OVERDUE -> searchFiltered.filter { !it.isPaid && isOverdue(it.dueDateMillis) }
    }


    
    

    Scaffold { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Text(
                text = "Tenants",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                textAlign = TextAlign.Start
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    tonalElevation = 2.dp,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search tenants")
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = {
                                    query = ""
                                    focusManager.clearFocus()
                                }) {
                                    Icon(
                                        Icons.AutoMirrored.Default.ArrowBack,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        },
                        placeholder = { Text("Search by tenant or property...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }

//            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeFilter == TenantFilter.ALL,
                    onClick = { activeFilter = TenantFilter.ALL },
                    label = { Text("All ($allCount)") }
                )

                FilterChip(
                    selected = activeFilter == TenantFilter.DUE_SOON,
                    onClick = { activeFilter = TenantFilter.DUE_SOON },
                    label = { Text("Due soon ($dueSoonCount)") }
                )

                FilterChip(
                    selected = activeFilter == TenantFilter.OVERDUE,
                    onClick = { activeFilter = TenantFilter.OVERDUE },
                    label = { Text("Overdue ($overdueCount)") }
                )
            }

//            Spacer(modifier = Modifier.height(12.dp))

            if (filteredTenants.isEmpty()) {
                val message = when {
                    query.isNotBlank() -> "No tenants match your search."
                    activeFilter == TenantFilter.DUE_SOON && dueSoonCount == 0 ->
                        "No tenants are due soon."

                    activeFilter == TenantFilter.OVERDUE && overdueCount == 0 ->
                        "No overdue tenants."

                    else -> "No tenants found."
                }

                Text(
                    text = message,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp, top = 8.dp)
                ) {
                    items(filteredTenants) { tenant ->
                        TenantCard(
                            tenant = tenant,
                            onClick = {
                                if (!tenant.isPaid) {
                                    navController.navigate(
                                        Screen.TenantManagement.createRoute(tenant.tenantId)
                                    )
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Tenant is fully paid.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onStatusClick = {
                                if (!tenant.isPaid) {
                                    navController.navigate(
                                        Screen.TenantManagement.createRoute(tenant.tenantId)
                                    )
                                }
                            }
                        )
                    }
                }

            }
        }
    }
}
