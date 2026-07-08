package com.example.recolautilitymanager.properties

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import com.example.recolautilitymanager.R
import com.example.recolautilitymanager.bills.BillViewModel
import com.example.recolautilitymanager.supplier.SupplierViewModel
import com.example.recolautilitymanager.tenants.TenantViewModel
import kotlin.random.Random



val Property.rent: String
    get() = price.toString()

val Property.directions: String
    get() = directionsText

val Property.location: String
    get() = city



@Composable
fun PropertyDetailsRoute(
    propertyId: Int,
    navController: NavHostController,
    propertyViewModel: PropertyViewModel,
    supplierViewModel: SupplierViewModel,
    billViewModel: BillViewModel,
    tenantViewModel: TenantViewModel
) {
    val propertyState = propertyViewModel.getPropertyById(propertyId)
        .observeAsState(null)

    val property = propertyState.value

    if (property == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val suppliers by supplierViewModel.getSuppliersForProperty(propertyId)
        .observeAsState(emptyList())

    val bills by billViewModel.getBillsForProperty(propertyId)
        .observeAsState(emptyList())

    val tenantsDb by tenantViewModel.getTenantsForProperty(propertyId)
        .observeAsState(emptyList())

    val utilitiesUi = remember(suppliers, bills) {
        suppliers
            .filter { supplier -> !supplier.type.equals("Rent", ignoreCase = true) && !supplier.name.contains("rent", ignoreCase = true)
            }
            .map { supplier ->
            val bill = bills.firstOrNull { it.supplierId == supplier.supplierId }
            UtilityBillEntry(
                type = supplier.type,
                provider = supplier.name,
                providerPhone = supplier.phoneNumber,
                monthlyCost = bill?.amount?.let { "%.2f".format(it) } ?: "",
                remainderDate = bill?.remainderDate ?: "",
                notes = bill?.notes ?: "",
                internalBillImageBytes = bill?.billImage
            )
        }
    }

    val tenantsUi = remember(tenantsDb) {
        tenantsDb.map {
            PropertyTenantEntry(
                name = it.name,
                phone = it.phoneNumber,
                email = it.email,
                notes = it.notes
            )
        }
    }

    PropertyDetailsScreen(
        property = property,
        utilities = utilitiesUi,
        tenants = tenantsUi,
        onBack = { navController.popBackStack() },
        onEditClick = {
            navController.navigate("editProperty/${property.propertyId}")
        }
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyDetailsScreen(
    property: Property,
    utilities: List<UtilityBillEntry>,
    tenants: List<PropertyTenantEntry>,
    onBack: () -> Unit,
    onEditClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Property details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
                actions = {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, null)
                    }
                }
            )
        }
    ) { pad ->

        Column(
            modifier = Modifier
                .padding(pad)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            PropertyImagesCard(
                address = property.address,
                city = property.city,
                county = property.county,
                postcode = property.postcode,
                imageBytes = property.propertyImage
            )

            PropertyInfoCard(property)
            PropertyLocationSummaryCard(
                latitude = property.latitude,
                longitude = property.longitude
            )

            TenantsSummaryCard(tenants)
            UtilitiesSummaryCard(utilities)

            Spacer(Modifier.height(24.dp))
        }
    }
}



@Composable
private fun PropertyInfoCard(property: Property) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Property information",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            InfoRow(
                icon = Icons.Default.Home,
                label = "Address",
                value = property.address
            )

            InfoRow(
                icon = Icons.Default.LocationOn,
                label = "City / Town",
                value = property.location
            )

            InfoRow(
                icon = Icons.Default.Map,
                label = "County",
                value = property.county
            )

            InfoRow(
                icon = Icons.Default.Tag,
                label = "Postcode",
                value = property.postcode
            )

            InfoRow(
                icon = Icons.Default.Explore,
                label = "Directions",
                value = property.directions
            )

            InfoRow(
                icon = Icons.Default.Bed,
                label = "Bedrooms",
                value = property.bedrooms.toString()
            )

            InfoRow(
                icon = Icons.Default.Payments,
                label = "Rent per month",
                value = "£${property.rent}"
            )

            InfoRow(
                icon = Icons.Default.People,
                label = "Tenants",
                value = property.tenantCount.toString()
            )
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}



@Composable
fun UtilitiesSummaryCard(
    utilities: List<UtilityBillEntry>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Utilities",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (utilities.isEmpty()) {
                Text(
                    text = "No utilities recorded for this property yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                utilities.forEach { entry ->
                    UtilitySummaryRow(entry)
                }

                Spacer(modifier = Modifier.height(4.dp))

                val total = utilities.sumOf { it.monthlyCost.toDoubleOrNull() ?: 0.0 }
                Text(
                    text = "Total utilities: £${"%.2f".format(total)} / month",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun UtilitySummaryRow(entry: UtilityBillEntry) {

    var showImageDialog by remember { mutableStateOf(false) }

    val billImage = entry.internalBillImageBytes

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        val iconColor = when (entry.type) {
            "Electricity" -> Color(0xFFFFC107)
            "Gas"         -> Color(0xFFF4511E)
            "Water"       -> Color(0xFF03A9F4)
            "Broadband"   -> Color(0xFF9C27B0)
            "Phone"       -> Color(0xFF4CAF50)
            else          -> MaterialTheme.colorScheme.primary
        }

        Box(
            modifier = Modifier
                .size(10.dp)
                .background(iconColor, shape = CircleShape)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {

            Text(
                text = entry.type,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = entry.provider,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (entry.providerPhone.isNotBlank()) {
                Text(
                    text = entry.providerPhone,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (entry.remainderDate.isNotBlank()) {
                Text(
                    text = "Reminder: ${entry.remainderDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Notes
            if (entry.notes.isNotBlank()) {
                Text(
                    text = entry.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (billImage != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clickable { showImageDialog = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Bill photo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Photo attached • Tap to view",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Text(
            text = if (entry.monthlyCost.isNotBlank()) "£${entry.monthlyCost} / mo" else "—",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }

    if (showImageDialog && billImage != null) {
        Dialog(onDismissRequest = { showImageDialog = false }) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Bill Photo",
                        style = MaterialTheme.typography.titleMedium
                    )

                    val bitmap = BitmapFactory.decodeByteArray(billImage, 0, billImage.size)
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Button(
                        onClick = { showImageDialog = false },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}



@Composable
fun TenantsSummaryCard(
    tenants: List<PropertyTenantEntry>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Tenants",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (tenants.isEmpty()) {
                Text(
                    text = "No tenants recorded for this property yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                tenants.forEach { t ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = t.name,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (t.phone.isNotBlank()) {
                                Text(
                                    text = t.phone,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (t.email.isNotBlank()) {
                                Text(
                                    text = t.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (t.notes.isNotBlank()) {
                                Text(
                                    text = t.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}



@Composable
private fun PropertyImagesCard(
    address: String,
    city: String,
    postcode: String,
    county: String,
    imageBytes: ByteArray?
) {
    val pages = remember(imageBytes) {
        if (imageBytes != null) listOf(ImagePage.Bytes(imageBytes))
        else listOf(ImagePage.Placeholder)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        )
    ) {
        Column(Modifier.padding(bottom = 12.dp)) {

            val pagerState = rememberPagerState(
                initialPage = 0,
                pageCount = { pages.size }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                HorizontalPager(state = pagerState) { index ->

                    when (val page = pages[index]) {

                        is ImagePage.Bytes -> {
                            val bitmap = remember(page.bytes) {
                                BitmapFactory.decodeByteArray(
                                    page.bytes, 0, page.bytes.size
                                )?.asImageBitmap()
                            }

                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else PlaceholderImage()
                        }

                        ImagePage.Placeholder -> PlaceholderImage()
                    }
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp, 8.dp)
            ) {
                Text(address, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("$city, $county · $postcode", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PlaceholderImage() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Text("No image available", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}


private sealed class ImagePage {
    data class Bytes(val bytes: ByteArray) : ImagePage()
    object Placeholder : ImagePage()
}

@Composable
fun PropertyLocationSummaryCard(
    latitude: Double?,
    longitude: Double?
) {

    val (displayLat, displayLon) = remember(latitude, longitude) {
        if (latitude != null && longitude != null) {
            latitude to longitude
        } else {
            val randomLat = 53.3800 + Random.nextDouble(-0.01, 0.01)
            val randomLon = -1.4700 + Random.nextDouble(-0.01, 0.01)
            randomLat to randomLon
        }
    }

    var showMapDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {


            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Property location",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Property location",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }


            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showMapDialog = true }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.sheffieldmap),
                    contentDescription = "Property map",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )


                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(40.dp)
                        .background(
                            color = Color.White.copy(alpha = 0.9f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = "Property pin",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Text(
                text = "Approx. coordinates: ${"%.5f".format(displayLat)}, ${
                    "%.5f".format(
                        displayLon
                    )
                }",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }


    if (showMapDialog) {
        Dialog(onDismissRequest = { showMapDialog = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Property location",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.sheffieldmap),
                            contentDescription = "Property map large",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(48.dp)
                                .background(
                                    color = Color.White.copy(alpha = 0.9f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = "Property pin",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Text(
                        text = "Approx. coordinates: ${"%.5f".format(displayLat)}, ${
                            "%.5f".format(
                                displayLon
                            )
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = { showMapDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}
