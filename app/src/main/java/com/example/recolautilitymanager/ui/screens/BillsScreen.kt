package com.example.recolautilitymanager.ui.screens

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.recolautilitymanager.data.models.BillProperty
import com.example.recolautilitymanager.navigation.Screen
import com.example.recolautilitymanager.ui.components.BillPropertyCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillsScreen(navController: NavController) {

    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    var query by remember { mutableStateOf("") }

    // Example fake bills data
    val billProperties = listOf(
        BillProperty(
            id = 1,
            propertyName = "12 Regent Street",
            location = "Birmingham",
            utilities = listOf("Electricity", "Water", "Gas", "Broadband"),
            totalAmount = 142,
            isOverdue = true
        ),
        BillProperty(
            id = 2,
            propertyName = "45 Baker Road",
            location = "Sheffield",
            utilities = listOf("Electricity", "Water", "Gas"),
            totalAmount = 98,
            isOverdue = false
        ),
        BillProperty(
            id = 3,
            propertyName = "16 Conway Street",
            location = "Sheffield",
            utilities = listOf("Electricity", "Water", "Broadband"),
            totalAmount = 120,
            isOverdue = true
        )
    )

    // Filter by property name or location
    val filteredBills = billProperties.filter {
        it.propertyName.contains(query, ignoreCase = true) ||
                it.location.contains(query, ignoreCase = true)
    }

    Scaffold { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {

            // Title
            Text(
                text = "Bills",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                textAlign = TextAlign.Start
            )

            // Search bar (similar style to other screens)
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
                            Icon(Icons.Default.Search, contentDescription = "Search Bills")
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
                        placeholder = { Text("Search by property or location...") },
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

            if (filteredBills.isEmpty()) {
                Text(
                    text = "No properties match your search.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            } else {
                // 🔹 HERE is your LazyColumn using BillPropertyCard
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp, top = 8.dp)
                ) {
                    items(filteredBills) { bill ->
                        BillPropertyCard(
                            bill = bill,
                            onClick = {
                                // 🔗 Navigate to BillDetailsScreen
                                navController.navigate(
                                    Screen.BillDetails.createRoute(bill.id)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
