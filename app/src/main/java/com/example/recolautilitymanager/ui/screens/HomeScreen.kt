package com.example.recolautilitymanager.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.recolautilitymanager.MainActivity
import com.example.recolautilitymanager.bills.BillViewModel
import com.example.recolautilitymanager.distanceMeters
import com.example.recolautilitymanager.location.LocationViewModel
import com.example.recolautilitymanager.navigation.Screen
import com.example.recolautilitymanager.properties.PropertyCard
import com.example.recolautilitymanager.properties.PropertyViewModel
import com.example.recolautilitymanager.tenants.TenantBillViewModel
import com.example.recolautilitymanager.tenants.TenantViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    listState: LazyListState,
    navController: NavHostController,
    propertyViewModel: PropertyViewModel,
    tenantBillViewModel: TenantBillViewModel,
    tenantViewModel: TenantViewModel,
    billsViewModel: BillViewModel,
    locationViewModel: LocationViewModel,
) {
    val context = LocalContext.current
    val activity = context as? MainActivity
    val uiState by locationViewModel.uiState.collectAsState()
    val currentLocation = uiState.lastKnownLocation

    val focusManager = LocalFocusManager.current
    remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }

    var sortByNearest by remember { mutableStateOf(false) }
    var rotated by remember { mutableStateOf(false) }

    val tenantSummaries by tenantViewModel.tenants.observeAsState(emptyList())
    val unpaidCount = tenantSummaries.count { !it.isPaid }

    val totalUnpaidAmount by tenantBillViewModel.getTotalUnpaidAmount()
        .observeAsState(0.0)
    val totalAmountDue = totalUnpaidAmount.toInt()

//    val properties by propertyViewModel.propertiesForMainLandlord.observeAsState(emptyList())
    val properties by propertyViewModel.activeProperties.observeAsState(emptyList())


    val baseList = remember(query, properties) {
        if (query.isEmpty()) properties
        else properties.filter {
            it.address.contains(query, ignoreCase = true) ||
                    it.city.contains(query, ignoreCase = true)
        }
    }

    val displayedProperties = remember(sortByNearest, currentLocation, baseList) {
        if (sortByNearest && currentLocation != null) {
            baseList.sortedBy { property ->
                val lat = property.latitude
                val lon = property.longitude
                if (lat != null && lon != null) {
                    distanceMeters(
                        currentLocation.latitude,
                        currentLocation.longitude,
                        lat, lon
                    )
                } else {
                    Double.MAX_VALUE
                }
            }
        } else baseList
    }

    LaunchedEffect(listState.firstVisibleItemScrollOffset) {
        focusManager.clearFocus()
    }

    Scaffold { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { focusManager.clearFocus() }
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Welcome Back, Rohan!",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
//                    IconButton(onClick = {
//                        hasNotification = !hasNotification
//                        Toast.makeText(context, "Notifications coming soon!", Toast.LENGTH_SHORT).show()
//                    }) {
//                        Icon(Icons.Default.Notifications, contentDescription = null)
//                    }
                    IconButton(onClick = {
                        navController.navigate(Screen.Settings.route)
                    }) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = "Profile",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val focusRequester = remember { FocusRequester() }
                Surface(
                    tonalElevation = 2.dp,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = {
                                    query = ""
                                    focusManager.clearFocus()
                                }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                }
                            }
                        },
                        placeholder = { Text("Search properties...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }

                val rotation by animateFloatAsState(
                    targetValue = if (rotated) 180f else 0f
                )
                val iconColor by animateColorAsState(
                    targetValue = if (sortByNearest) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.primary
                )

                IconButton(
                    onClick = {
                        sortByNearest = !sortByNearest

                        if (sortByNearest && currentLocation == null) {
                            Toast.makeText(context, "Getting location…", Toast.LENGTH_SHORT).show()
                            activity?.startLocationUpdates()
                        }

                        coroutineScope.launch {
                            rotated = true
                            delay(300)
                            rotated = false
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Sort,
                        contentDescription = "Sort",
                        tint = iconColor,
                        modifier = Modifier.graphicsLayer { rotationZ = rotation }
                    )
                }
            }

            if (sortByNearest) {
                val helperText = when {
                    currentLocation != null ->
                        "Sorted by distance from your current location."
                    uiState.isLoading ->
                        "Getting your location… displaying properties in default order."
                    uiState.error != null ->
                        "Could not access location (${uiState.error}). Showing default order."
                    else ->
                        "Sorting requires your location."
                }

                Text(
                    text = helperText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(12.dp))
                TotalAmountDueCard(totalAmountDue)
                Spacer(Modifier.height(8.dp))
                QuickStatsRow(
                    totalProperties = properties.size,
                    totalTenants = properties.sumOf { it.tenantCount },
                    unpaidCount = unpaidCount
                )
                Spacer(Modifier.height(12.dp))
                Divider()
                Spacer(Modifier.height(6.dp))
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(displayedProperties) { property ->

                    val totalBillsForProperty by billsViewModel
                        .getTotalBillsForProperty(property.propertyId)
                        .observeAsState(0.0)

                    PropertyCard(
                        property = property,
                        totalCost = totalBillsForProperty,
                        onClick = {
                            navController.navigate("propertyDetails/${property.propertyId}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TotalAmountDueCard(totalAmountDue: Int) {

    var targetAmount by remember { mutableStateOf(0) }

    LaunchedEffect(totalAmountDue) {
        targetAmount = totalAmountDue
    }
    val animatedAmount by animateIntAsState(
        targetValue = targetAmount,
        animationSpec = tween(
            durationMillis = 1200,
            easing = EaseInOut
        ),
        label = "amountAnimation"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 110.dp)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Total Amount Due",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "£$animatedAmount",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
@Composable
fun QuickStatsRow(
    totalProperties: Int,
    totalTenants: Int,
    unpaidCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        StatChip("Properties", totalProperties.toString(), Modifier.weight(1f))
        StatChip("Tenants", totalTenants.toString(), Modifier.weight(1f))
        StatChip("Unpaid", unpaidCount.toString(), Modifier.weight(1f))
    }
}
@Composable
fun StatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp,
        modifier = modifier.padding(horizontal = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


