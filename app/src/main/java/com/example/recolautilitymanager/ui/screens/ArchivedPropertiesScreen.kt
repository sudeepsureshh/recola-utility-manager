package com.example.recolautilitymanager.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.recolautilitymanager.bills.BillViewModel
import com.example.recolautilitymanager.properties.Property
import com.example.recolautilitymanager.properties.PropertyCard
import com.example.recolautilitymanager.properties.PropertyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchivedPropertiesScreen(
    navController: NavHostController,
    propertyViewModel: PropertyViewModel,
    billsViewModel: BillViewModel,
) {
    val archivedProperties by propertyViewModel
        .archivedProperties
        .observeAsState(emptyList())

    var confirmUnarchive by remember { mutableStateOf<Property?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Archived properties",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { padding ->

        if (archivedProperties.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No archived properties",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                archivedProperties.forEach { property ->
                    val totalBillsForProperty by billsViewModel
                        .getTotalBillsForProperty(property.propertyId)
                        .observeAsState(0.0)

                    ArchivedPropertyItem(
                        property = property,
                        totalCost = totalBillsForProperty,
                        onRestore = { confirmUnarchive = property }
                    )


                }
            }
        }
    }

    confirmUnarchive?.let { property ->
        AlertDialog(
            onDismissRequest = { confirmUnarchive = null },
            title = { Text("Restore property?") },
            text = {
                Text(
                    "This will make the property active again. " +
                            "All tenants and bills will reappear."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        propertyViewModel.restoreProperty(property.propertyId)
                        Toast.makeText(
                            navController.context,
                            "Property restored",
                            Toast.LENGTH_SHORT
                        ).show()
                        confirmUnarchive = null
                        navController.navigate("home") {
                            popUpTo("settings") { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                ) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmUnarchive = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ArchivedPropertyCard(
    property: Property,
    onUnarchive: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = property.address,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "${property.city}, ${property.postcode}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = onUnarchive,
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(
                    Icons.Default.Unarchive,
                    contentDescription = null
                )
                Spacer(Modifier.width(6.dp))
                Text("Restore property")
            }
        }
    }
}

@Composable
fun ArchivedPropertyItem(
    property: Property,
    totalCost: Double,
    onRestore: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        PropertyCard(
            property = property,
            totalCost = totalCost,
            onClick = {}
        )

        OutlinedButton(
            onClick = onRestore,
            modifier = Modifier.align(Alignment.End)
        ) {
            Icon(
                imageVector = Icons.Default.Unarchive,
                contentDescription = null
            )
            Spacer(Modifier.width(6.dp))
            Text("Restore property")
        }
    }
}


