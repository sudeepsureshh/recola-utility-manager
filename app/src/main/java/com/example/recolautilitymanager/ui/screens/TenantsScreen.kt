//package com.example.recolautilitymanager.ui.screens
//
//import android.widget.Toast
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Search
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.focus.FocusRequester
//import androidx.compose.ui.focus.focusRequester
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.navigation.NavController
//import androidx.navigation.compose.rememberNavController
//import android.content.res.Configuration
//
//
//data class Tenant(
//    val name: String,
//    val property: String,
//    val paid: Boolean
//)
//
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun TenantsScreen(navController: NavController) {
//
//    val context = LocalContext.current
//    val focusRequester = remember { FocusRequester() }
//
//    var query by remember { mutableStateOf("") }
//
//    // 🧑 Example tenants list
//    val tenants = listOf(
//        Tenant("Alice Smith", "12 Regent Street", true),
//        Tenant("Bob Johnson", "45 Baker Road", false),
//        Tenant("Charlie Brown", "16 Conway Street", true),
//        Tenant("Diana Green", "116 Cannon Hill Road", false),
//        Tenant("Edward White", "28 Kinsey Road", true)
//    )
//
//    // 🔎 Filter tenants by name or property
//    val filteredTenants = tenants.filter {
//        it.name.contains(query, ignoreCase = true) ||
//                it.property.contains(query, ignoreCase = true)
//    }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .statusBarsPadding()
//            .padding(horizontal = 16.dp, vertical = 8.dp)
//    ) {
//
//
//        Text(
//            text = "Tenants",
//            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
//            color = MaterialTheme.colorScheme.onSurface,
//            modifier = Modifier.padding(bottom = 12.dp)
//        )
//
//        // 🔹 Search bar (same style as Home page)
//        OutlinedTextField(
//            value = query,
//            onValueChange = { query = it },
//            singleLine = true,
//            leadingIcon = {
//                Icon(Icons.Default.Search, contentDescription = "Search")
//            },
//            placeholder = { Text("Search tenants...") },
//            modifier = Modifier
//                .fillMaxWidth()
//                .focusRequester(focusRequester),
//            shape = RoundedCornerShape(12.dp),
//            colors = OutlinedTextFieldDefaults.colors(
//                focusedBorderColor = MaterialTheme.colorScheme.primary,
//                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
//                focusedContainerColor = MaterialTheme.colorScheme.surface,
//                unfocusedContainerColor = MaterialTheme.colorScheme.surface
//            )
//        )
//
//        Spacer(modifier = Modifier.height(12.dp))
//
//        // 🔸 Table headers
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .background(MaterialTheme.colorScheme.surfaceVariant)
//                .padding(vertical = 8.dp, horizontal = 8.dp),
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Text(
//                text = "Tenant Name",
//                fontWeight = FontWeight.Bold,
//                modifier = Modifier.weight(1f)
//            )
//            Text(
//                text = "Property",
//                fontWeight = FontWeight.Bold,
//                modifier = Modifier.weight(1f)
//            )
//            Text(
//                text = "Status",
//                fontWeight = FontWeight.Bold,
//                modifier = Modifier.weight(1f),
//                textAlign = androidx.compose.ui.text.style.TextAlign.End
//            )
//        }
//
//        Divider()
//
//        // 🔸 Table rows
//        LazyColumn(
//            modifier = Modifier.fillMaxSize()
//        ) {
//            items(filteredTenants) { tenant ->
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(vertical = 10.dp, horizontal = 8.dp),
//                    horizontalArrangement = Arrangement.SpaceBetween,
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Text(
//                        text = tenant.name,
//                        modifier = Modifier.weight(1f)
//                    )
//                    Text(
//                        text = tenant.property,
//                        modifier = Modifier.weight(1f)
//                    )
//                    if (tenant.paid) {
//                        Text(
//                            text = "Paid",
//                            color = Color(0xFF4CAF50), // green
//                            modifier = Modifier.weight(1f),
//                            textAlign = androidx.compose.ui.text.style.TextAlign.End
//                        )
//                    } else {
//                        Text(
//                            text = "Unpaid",
//                            color = MaterialTheme.colorScheme.error,
//                            modifier = Modifier
//                                .weight(1f)
//                                .clickable {
//                                    Toast.makeText(
//                                        context,
//                                        "Navigating to Tenant Management...",
//                                        Toast.LENGTH_SHORT
//                                    ).show()
//                                    navController.navigate("tenantManagement")
//                                },
//                            textAlign = androidx.compose.ui.text.style.TextAlign.End
//                        )
//                    }
//                }
//
//                Divider()
//            }
//        }
//    }
//}
//
//@Preview(
//    name = "Tenants – Light",
//    showBackground = true,
//    showSystemUi = true
//)
//@Composable
//fun TenantsScreenLightPreview() {
//    val navController = rememberNavController()
//    TenantsScreen(navController = navController)
//}
//
//@Preview(
//    name = "Tenants – Dark",
//    showBackground = true,
//    showSystemUi = true,
//    uiMode = Configuration.UI_MODE_NIGHT_YES
//)
//@Composable
//fun TenantsScreenDarkPreview() {
//    val navController = rememberNavController()
//    TenantsScreen(navController = navController)
//}
//
//
//
