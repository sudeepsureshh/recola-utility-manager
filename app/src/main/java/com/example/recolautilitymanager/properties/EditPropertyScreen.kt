package com.example.recolautilitymanager.properties

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.recolautilitymanager.bills.BillViewModel
import com.example.recolautilitymanager.navigation.Screen
import com.example.recolautilitymanager.supplier.SupplierViewModel
import com.example.recolautilitymanager.tenants.TenantBillViewModel
import com.example.recolautilitymanager.tenants.TenantViewModel
@Composable
fun EditPropertyRoute(
    propertyId: Int,
    navController: NavHostController,
    propertyViewModel: PropertyViewModel,
    supplierViewModel: SupplierViewModel,
    billViewModel: BillViewModel,
    tenantViewModel: TenantViewModel,
    tenantBillViewModel: TenantBillViewModel
) {
    val context = LocalContext.current

    val property by propertyViewModel.getPropertyById(propertyId).observeAsState(null)
    val suppliers by supplierViewModel.getSuppliersForProperty(propertyId).observeAsState(emptyList())
    val bills by billViewModel.getBillsForProperty(propertyId).observeAsState(emptyList())
    val tenantsDb by tenantViewModel.getTenantsForProperty(propertyId).observeAsState(emptyList())
    if (property == null) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    val utilitiesUi = remember(suppliers, bills) {
        suppliers
            .filter { it.type != "Rent" }
            .map { supplier ->
                val bill = bills.firstOrNull { it.supplierId == supplier.supplierId }
                UtilityBillEntry(
                    type = supplier.type,
                    provider = supplier.name,
                    providerPhone = supplier.phoneNumber,
                    monthlyCost = bill?.amount?.toString() ?: "",
                    notes = bill?.notes ?: "",
                    remainderDate = bill?.remainderDate ?: "",
                    internalBillImageBytes = bill?.billImage
                )
            }
    }
    val tenantsUi = remember(tenantsDb) {
        tenantsDb.map {
            PropertyTenantEntry(
                it.name,
                it.phoneNumber,
                it.email,
                it.notes
            )
        }
    }
    fun handleSave(
        updatedProperty: Property,
        updatedUtilities: List<UtilityBillEntry>,
        updatedTenants: List<PropertyTenantEntry>
    ) {
        propertyViewModel.updateProperty(updatedProperty)
        tenantsDb.forEachIndexed { index, old ->
            val new = updatedTenants[index]
            tenantViewModel.updateTenant(
                old.copy(
                    name = new.name,
                    phoneNumber = new.phone,
                    email = new.email,
                    notes = new.notes
                )
            )
        }
        val rentSupplier = suppliers.firstOrNull { it.type == "Rent" }
        val rentBill = rentSupplier?.let { supplier ->
            bills.firstOrNull { it.supplierId == supplier.supplierId }
        }
        if (rentBill != null) {
            val rentAmount = updatedProperty.price
            val rentSplit =
                if (tenantsDb.isNotEmpty()) rentAmount / tenantsDb.size
                else rentAmount
            tenantsDb.forEach { tenant ->
                tenantBillViewModel.updateSplitAmount(
                    tenantId = tenant.tenantId,
                    billId = rentBill.billId,
                    newSplit = rentSplit
                )
            }
        }
        suppliers.filter { it.type != "Rent" }.forEach { supplier ->
            val util = updatedUtilities.firstOrNull { it.type == supplier.type } ?: return@forEach

            supplierViewModel.updateSupplier(
                supplier.copy(
                    name = util.provider,
                    phoneNumber = util.providerPhone
                )
            )
            val bill = bills.firstOrNull { it.supplierId == supplier.supplierId } ?: return@forEach
            val amount = util.monthlyCost.toDoubleOrNull() ?: return@forEach
            billViewModel.updateBill(
                bill.copy(
                    amount = amount,
                    notes = util.notes.ifBlank { null },
                    remainderDate = util.remainderDate,
                    billImage = util.internalBillImageBytes
                )
            )
            val split =
                if (tenantsDb.isNotEmpty()) amount / tenantsDb.size
                else amount
            tenantsDb.forEach {
                tenantBillViewModel.updateSplitAmount(
                    it.tenantId,
                    bill.billId,
                    split
                )
            }
        }
        Toast.makeText(context, "Property updated", Toast.LENGTH_SHORT).show()
        navController.popBackStack()
    }
    EditPropertyScreen(
        navController,
        property!!,
        utilitiesUi,
        tenantsUi,
        ::handleSave,
        onArchive = {
            propertyViewModel.updateProperty(
                property!!.copy(isArchived = true)
            )
            Toast.makeText(
                context,
                "Property archived",
                Toast.LENGTH_SHORT
            ).show()
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Home.route) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPropertyScreen(
    navController: NavHostController,
    property: Property,
    initialUtilities: List<UtilityBillEntry>,
    initialTenants: List<PropertyTenantEntry>,
    onSave: (Property, List<UtilityBillEntry>, List<PropertyTenantEntry>) -> Unit,
    onArchive: () -> Unit
) {
    val scroll = rememberScrollState()
    var address by remember { mutableStateOf(property.address) }
    var city by remember { mutableStateOf(property.city) }
    var county by remember { mutableStateOf(property.county) }
    var postcode by remember { mutableStateOf(property.postcode) }
    var directions by remember { mutableStateOf(property.directionsText) }
    var bedrooms by remember { mutableStateOf(property.bedrooms) }
    var rent by remember { mutableStateOf(property.price.toString()) }
    var menuExpanded by remember { mutableStateOf(false) }
    val tenants = remember { mutableStateListOf(*initialTenants.toTypedArray()) }
    val utilities = remember { mutableStateListOf(*initialUtilities.toTypedArray()) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Edit property",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    ) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    if (!property.isArchived) {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Archive property") },
                                leadingIcon = {
                                    Icon(Icons.Default.Archive, contentDescription = null)
                                },
                                onClick = {
                                    menuExpanded = false
                                    onArchive()
                                }
                            )
                        }
                    }
                }

            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Property details",style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        address,
                        { address = it },
                        label = { Text("Address") },
                        leadingIcon = {
                            Icon(Icons.Default.Home,
                                "Address"
                            )
                        }, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(city, { city = it }, label = { Text("City / Town") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, "City / Town") },
                                modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(county, { county = it }, label = { Text("County") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, "County") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(postcode, { postcode = it }, label = { Text("Postcode") },
                        leadingIcon = { Icon(Icons.Default.Tag, "Postcode") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(directions, { directions = it }, label = { Text("Directions / notes") },
                        leadingIcon = { Icon(Icons.Default.Map, "Directions") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(bedrooms, { bedrooms = it }, label = { Text("Bedrooms") },
                        leadingIcon = { Icon(Icons.Default.Bed, "Bedrooms") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(rent, { rent = it }, label = { Text("Rent per month (£)") },
                        leadingIcon = { Icon(Icons.Default.Payments, "Rent") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true

                    )
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    Arrangement.spacedBy(12.dp))
                {
                    Text("Tenants", style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                        color = MaterialTheme.colorScheme.onSurface
                        )
                    Text(
                        "Add or edit the tenants linked to this property.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    tenants.forEachIndexed { index, tenant ->
                        TenantEditCard(
                            tenant = tenant,
                            onChange = { tenants[index] = it },
                            onRemove = { if (tenants.size > 1) tenants.removeAt(index) }
                        )
                    }
                    OutlinedButton(
                        onClick = { tenants.add(PropertyTenantEntry()) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Default.Add,
                            "Add tenant",
                            modifier = Modifier.size(18.dp)
                            )
                        Spacer(Modifier.width(6.dp))
                        Text("Add tenant")
                    }
                    Text(
                        "Total tenants in this property: ${tenants.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp))
                {
                    Text("Utilities", style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    utilities.forEachIndexed { i, u ->
                        UtilityEditCard(u, { utilities[i] = it }) {
                            utilities.removeAt(i)
                        }
                    }

                    OutlinedButton(onClick = { utilities.add(UtilityBillEntry()) }) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add utility")
                    }
                }
            }

            Button(
                onClick = {
                    onSave(
                        property.copy(
                            address = address,
                            city = city,
                            county = county,
                            postcode = postcode,
                            directionsText = directions,
                            bedrooms = bedrooms,
                            price = rent.toDoubleOrNull() ?: property.price
                        ),
                        utilities,
                        tenants
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save changes")
            }
        }
    }
}
@Composable
fun TenantEditCard(
    tenant: PropertyTenantEntry,
    onChange: (PropertyTenantEntry) -> Unit,
    onRemove: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {

            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    tenant.name,
                    { onChange(tenant.copy(name = it)) },
                    label = { Text("Tenant name") },
                    leadingIcon = { Icon(Icons.Default.Person, "Tenant name") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                }
            }
            OutlinedTextField(
                tenant.phone,
                { onChange(tenant.copy(phone = it)) },
                label = { Text("Phone number") },
                leadingIcon = { Icon(Icons.Default.Phone, "Phone") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                tenant.email,
                { onChange(tenant.copy(email = it)) },
                label = { Text("Email address") },
                leadingIcon = { Icon(Icons.Default.Email, "Email") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                tenant.notes,
                { onChange(tenant.copy(notes = it)) },
                label = { Text("Notes (optional)") },
                leadingIcon = { Icon(Icons.Default.Notes, "Notes") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                minLines = 2
            )
        }
    }
}
@Composable
fun UtilityEditCard(
    entry: UtilityBillEntry,
    onChange: (UtilityBillEntry) -> Unit,
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    var preview by remember { mutableStateOf(entry.internalBillImageBytes) }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val bmp = BitmapFactory.decodeStream(
                context.contentResolver.openInputStream(it)
            )
            val bytes = bitmapToByteArray(bmp)
            preview = bytes
            onChange(entry.copy(internalBillImageBytes = bytes))
        }
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = entry.type,
                    onValueChange = { onChange(entry.copy(type = it)) },
                    label = { Text("Utility type (e.g. Electricity)") },
                    leadingIcon = {
                        Icon(Icons.Default.Bolt, contentDescription = null)
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                Spacer(Modifier.width(8.dp))

                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove utility",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            OutlinedTextField(
                value = entry.provider,
                onValueChange = { onChange(entry.copy(provider = it)) },
                label = { Text("Provider") },
                leadingIcon = {
                    Icon(Icons.Default.Business, contentDescription = null)
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = entry.providerPhone,
                onValueChange = { onChange(entry.copy(providerPhone = it)) },
                label = { Text("Provider phone (optional)") },
                leadingIcon = {
                    Icon(Icons.Default.Phone, contentDescription = null)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = entry.monthlyCost,
                onValueChange = { onChange(entry.copy(monthlyCost = it)) },
                label = { Text("Monthly cost (£)") },
                leadingIcon = {
                    Icon(Icons.Default.Payments, contentDescription = null)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = entry.remainderDate,
                onValueChange = { onChange(entry.copy(remainderDate = it)) },
                label = { Text("Reminder date (optional)") },
                leadingIcon = {
                    Icon(Icons.Default.CalendarToday, contentDescription = null)
                },
                placeholder = { Text("e.g. 2025-03-15") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = entry.notes,
                onValueChange = { onChange(entry.copy(notes = it)) },
                label = { Text("Notes (optional)") },
                leadingIcon = {
                    Icon(Icons.Default.Info, contentDescription = null)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                minLines = 2
            )
            Text(
                text = "Bill photo (optional)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (preview != null) {
                    Image(
                        bitmap = BitmapFactory
                            .decodeByteArray(preview!!, 0, preview!!.size)
                            .asImageBitmap(),
                        contentDescription = "Bill image",
                        modifier = Modifier
                            .size(90.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedButton(
                        onClick = { picker.launch("image/*") },
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Upload / change photo")
                    }

                    if (preview != null) {
                        TextButton(
                            onClick = {
                                preview = null
                                onChange(entry.copy(internalBillImageBytes = null))
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Remove photo",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

