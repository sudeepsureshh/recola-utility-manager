package com.example.recolautilitymanager.properties

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.recolautilitymanager.MainActivity
import com.example.recolautilitymanager.bills.BillViewModel
import com.example.recolautilitymanager.bills.Bills
import com.example.recolautilitymanager.lifecycleScopeOrNull
import com.example.recolautilitymanager.location.LocationUiState
import com.example.recolautilitymanager.location.LocationViewModel
import com.example.recolautilitymanager.supplier.Supplier
import com.example.recolautilitymanager.supplier.SupplierViewModel
import com.example.recolautilitymanager.tenants.*
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.ThreadLocalRandom.current

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPropertyScreen(
    navController: NavHostController,
    propertyViewModel: PropertyViewModel,
    supplierViewModel: SupplierViewModel,
    locationViewModel: LocationViewModel,
    billsViewModel: BillViewModel,
    tenantViewModel: TenantViewModel,
    tenantBillViewModel: TenantBillViewModel,
    landlordId: Int = 1
) {
    val context = LocalContext.current
    val activity = context as? MainActivity
    var formState by remember { mutableStateOf(PropertyFormState()) }
    val uiState by locationViewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var imageBytes by remember { mutableStateOf<ByteArray?>(null) }
    val imagePickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                val bmp = loadBitmapFromUri(context, it)
                imageBitmap = bmp
                imageBytes = bitmapToByteArray(bmp)
            }
        }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Property", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clickable { imagePickerLauncher.launch("image/*") },
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (imageBitmap != null) {
                        Image(
                            bitmap = imageBitmap!!.asImageBitmap(),
                            contentDescription = "Uploaded image",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, null, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Upload picture(s)")
                        }
                    }
                }
            }
            PropertyDetailsCard(
                formState = formState,
                onValueChange = { formState = it }
            )
            PropertyLocationSection(
                uiState = uiState,
                latitude = formState.latitude,
                longitude = formState.longitude,
                onLocationChanged = { lat, lon ->
                    formState = formState.copy(latitude = lat, longitude = lon)
                },
                onUseMyLocation = {
                    locationViewModel.clearError()
                    uiState.lastKnownLocation?.let { loc ->
                        formState = formState.copy(
                            latitude = loc.latitude,
                            longitude = loc.longitude
                        )
                    } ?: run {
                        locationViewModel.setLoading()
                        activity?.let { it.startLocationUpdates() }
                    }
                },
                onClearLocation = {
                    formState = formState.copy(latitude = null, longitude = null)
                }
            )
            TenantsSection(
                tenants = formState.tenants,
                onTenantsChange = { formState = formState.copy(tenants = it) }
            )
            UtilitiesSection(
                utilityBills = formState.utilityBills,
                onUtilityBillsChange = { formState = formState.copy(utilityBills = it) }
            )
            Button(
                onClick = {
                    coroutineScope.launch {
                        savePropertyWithBackend(
                            formState,
                            imageBytes,
                            landlordId,
                            propertyViewModel,
                            tenantViewModel,
                            supplierViewModel,
                            billsViewModel,
                            tenantBillViewModel,
                            context,
                            navController
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Add Property")
            }
        }
    }
}
//suspend fun savePropertyWithBackend(
//    formState: PropertyFormState,
//    imageBytes: ByteArray?,
//    landlordId: Int,
//    propertyViewModel: PropertyViewModel,
//    tenantViewModel: TenantViewModel,
//    supplierViewModel: SupplierViewModel,
//    billsViewModel: BillViewModel,
//    tenantBillViewModel: TenantBillViewModel,
//    context: android.content.Context,
//    navController: NavHostController
//) {
//    if (formState.address.isBlank() || formState.city.isBlank() ||
//        formState.postcode.isBlank() || formState.rentPerMonth.isBlank()
//    ) {
//        Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_SHORT).show()
//        return
//    }
//    val calendar = Calendar.getInstance()
//    calendar.time = Date()  // today's date
//    calendar.add(Calendar.MONTH, 1)
//    val dueDate = calendar.time
//
//    val newProp = Property(
//        landlordOwnerId = landlordId,
//        address = formState.address,
//        city = formState.city,
//        county = formState.county,
//        postcode = formState.postcode,
//        latitude = 0.0,
//        longitude = 0.0,
//        price = formState.rentPerMonth.toDouble(),
//        directionsText = formState.directions,
//        propertyImage = imageBytes,
//        tenantCount = formState.tenants.size,
//        dueDate = dueDate
//    )
//
//    propertyViewModel.insertProperty(newProp) { insertedId ->
//
//        val propertyId = insertedId.toInt()
//
//        val tenantIds = mutableListOf<Int>()
//
//        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
//        val formattedDate = formatter.format(Date())
//
//        formState.tenants.forEach { tenantEntry ->
//            val tenant = Tenants(
//                name = tenantEntry.name,
//                propertyId = propertyId,
//                phoneNumber = tenantEntry.phone,
//                email = tenantEntry.email
//            )
//
//            tenantViewModel.insertTenant(tenant) { tid ->
//                tenantIds.add(tid.toInt())
//            }
//        }
//
//
//        val rentAmount = formState.rentPerMonth.toDouble()
//        billsViewModel.insertBill(
//            Bills(
//                billId = 0,
//                supplierId = null,
//                propertyId = propertyId,
//                amount = rentAmount,
//                billingMonth = formattedDate,
//                billDate = System.currentTimeMillis(),
//                notes = "Monthly rent"
//            )
//        ) { rentBillId ->
//
//            val split = rentAmount / tenantIds.size
//            tenantIds.forEach { tid ->
//                tenantBillViewModel.insertTenantBill(
//                    TenantBillCrossRef(
//                        tenantId = tid,
//                        billId = rentBillId.toInt(),
//                        splitAmount = split,
//                        isPaid = false
//                    )
//                )
//            }
//        }
//
//
//        formState.utilityBills.forEach { util ->
//
//            supplierViewModel.insertSupplier(
//                Supplier(
//                    propertyId = propertyId,
//                    name = util.provider,
//                    type = util.type,
//                    phoneNumber = 0
//                )
//            ) { supplierId ->
//
//                val amount = util.monthlyCost.toDoubleOrNull() ?: 0.0
//
//
//                billsViewModel.insertBill(
//                    Bills(
//                        billId = 0,
//                        supplierId = supplierId.toInt(),
//                        propertyId = propertyId,
//                        amount = amount,
//                        billingMonth = formattedDate,
//                        billDate = System.currentTimeMillis(),
//                        notes = "${util.type} bill from ${util.provider}"
//                    )
//                ) { billId ->
//
//                    val splitAmount = amount / tenantIds.size
//                    tenantIds.forEach { tid ->
//                        tenantBillViewModel.insertTenantBill(
//                            TenantBillCrossRef(
//                                tenantId = tid,
//                                billId = billId.toInt(),
//                                splitAmount = splitAmount,
//                                isPaid = false
//                            )
//                        )
//                    }
//                }
//            }
//        }
//
//        Toast.makeText(context, "Property added successfully!", Toast.LENGTH_LONG).show()
//        navController.popBackStack()
//    }
//}
suspend fun savePropertyWithBackend(
    formState: PropertyFormState,
    imageBytes: ByteArray?,
    landlordId: Int,
    propertyViewModel: PropertyViewModel,
    tenantViewModel: TenantViewModel,
    supplierViewModel: SupplierViewModel,
    billsViewModel: BillViewModel,
    tenantBillViewModel: TenantBillViewModel,
    context: android.content.Context,
    navController: NavHostController
) {
    if (formState.address.isBlank() || formState.city.isBlank() ||
        formState.postcode.isBlank() || formState.rentPerMonth.isBlank()
    ) {
        Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_SHORT).show()
        return
    }
    val calendar = Calendar.getInstance()
    calendar.time = Date()
    calendar.add(Calendar.MONTH, 1)
    val dueDate = calendar.time
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val formattedDate = formatter.format(Date())

    val newProp = Property(
        landlordOwnerId = landlordId,
        address = formState.address,
        city = formState.city,
        county = formState.county,
        postcode = formState.postcode,
        latitude = formState.latitude ?: 0.0,
        longitude = formState.longitude ?: 0.0,
        price = formState.rentPerMonth.toDouble(),
        directionsText = formState.directions,
        propertyImage = imageBytes,
        tenantCount = formState.tenants.size,
        dueDate = dueDate,
        bedrooms = formState.bedrooms
    )

    propertyViewModel.insertProperty(newProp) { insertedId ->
        lifecycleScopeOrNull(context)?.launch {
            val propertyId = insertedId.toInt()
            val tenantIds = mutableListOf<Int>()
            for (tenantEntry in formState.tenants) {
                val tenant = Tenants(
                    name = tenantEntry.name,
                    propertyId = propertyId,
                    phoneNumber = tenantEntry.phone,
                    email = tenantEntry.email,
                    notes = tenantEntry.notes
                )
                val tid = tenantViewModel.insertTenantAwait(tenant)
                tenantIds.add(tid.toInt())
            }
            val rentSupplier = Supplier(
                propertyId = propertyId,
                name = "Rent",
                type = "Rent",
                phoneNumber = "07426039718"
            )
            val rentSupplierId = supplierViewModel.insertSupplierAwait(rentSupplier).toInt()
            val rentAmount = formState.rentPerMonth.toDouble()
            val rentBill = Bills(
                billId = 0,
                supplierId = rentSupplierId,
                propertyId = propertyId,
                amount = rentAmount,
                billingMonth = formattedDate,
                billDate = System.currentTimeMillis(),
                remainderDate = formattedDate,
                notes = "Monthly rent"
            )
            val rentBillId = billsViewModel.insertBillAwait(rentBill).toInt()
            val split = if (tenantIds.isNotEmpty()) rentAmount / tenantIds.size else rentAmount
            tenantIds.forEach { tid ->
                tenantBillViewModel.insertTenantBill(
                    TenantBillCrossRef(
                        tenantId = tid,
                        billId = rentBillId,
                        splitAmount = split,
                        isPaid = false
                    )
                )
            }
            for (util in formState.utilityBills) {
                val supplier = Supplier(
                    propertyId = propertyId,
                    name = util.provider,
                    type = util.type,
                    phoneNumber = util.providerPhone
                )
                val supplierId = supplierViewModel.insertSupplierAwait(supplier).toInt()
                val amount = util.monthlyCost.toDoubleOrNull() ?: 0.0
                val bill = Bills(
                    billId = 0,
                    supplierId = supplierId,
                    propertyId = propertyId,
                    amount = amount,
                    billingMonth = formattedDate,
                    billDate = System.currentTimeMillis(),
                    notes = util.notes.ifBlank { null },
                    billImage = util.internalBillImageBytes,
                    remainderDate = util.remainderDate

                )
                val billId = billsViewModel.insertBillAwait(bill).toInt()
                val splitAmount = if (tenantIds.isNotEmpty()) amount / tenantIds.size else amount
                tenantIds.forEach { tid ->
                    tenantBillViewModel.insertTenantBill(
                        TenantBillCrossRef(
                            tenantId = tid,
                            billId = billId,
                            splitAmount = splitAmount,
                            isPaid = false
                        )
                    )
                }
            }
            Toast.makeText(context, "Property added successfully!", Toast.LENGTH_LONG).show()
            navController.popBackStack()
        }
    }
}
@Composable
fun PropertyDetailsCard(
    formState: PropertyFormState,
    onValueChange: (PropertyFormState) -> Unit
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
                text = "Property Details",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            val fieldShape = RoundedCornerShape(8.dp)
            OutlinedTextField(
                value = formState.address,
                onValueChange = { onValueChange(formState.copy(address = it)) },
                label = { Text("Address") },
                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = fieldShape
            )
            OutlinedTextField(
                value = formState.city,
                onValueChange = { onValueChange(formState.copy(city = it)) },
                label = { Text("City / Town") },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = fieldShape
            )
            OutlinedTextField(
                value = formState.county,
                onValueChange = { onValueChange(formState.copy(county = it)) },
                label = { Text("County") },
                leadingIcon = { Icon(Icons.Default.Map, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = fieldShape
            )
            OutlinedTextField(
                value = formState.postcode,
                onValueChange = { onValueChange(formState.copy(postcode = it)) },
                label = { Text("Postcode") },
                leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = fieldShape
            )
            OutlinedTextField(
                value = formState.directions,
                onValueChange = { onValueChange(formState.copy(directions = it)) },
                label = { Text("Directions / Notes") },
                leadingIcon = { Icon(Icons.Default.Explore, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = fieldShape
            )
            OutlinedTextField(
                value = formState.bedrooms,
                onValueChange = { onValueChange(formState.copy(bedrooms = it)) },
                label = { Text("Total number of bedrooms") },
                leadingIcon = { Icon(Icons.Default.Explore, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = fieldShape
            )
            OutlinedTextField(
                value = formState.rentPerMonth,
                onValueChange = { onValueChange(formState.copy(rentPerMonth = it)) },
                label = { Text("Rent per month (£)") },
                leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = fieldShape
            )
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilitiesSection(
    utilityBills: List<UtilityBillEntry>,
    onUtilityBillsChange: (List<UtilityBillEntry>) -> Unit
) {
    val allUtilities = listOf("Electricity", "Gas", "Water", "Broadband", "Phone")
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Utility Details",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "For each utility, pick the type and add the provider, phone number and monthly cost.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            utilityBills.forEachIndexed { index, entry ->
                val usedTypes = utilityBills.mapIndexedNotNull { i, bill ->
                    if (i == index) null else bill.type.takeIf { it.isNotBlank() }
                }
                UtilityInputRow(
                    entry = entry,
                    allUtilities = allUtilities,
                    usedTypes = usedTypes,
                    onChange = { updated ->
                        val list = utilityBills.toMutableList()
                        list[index] = updated
                        onUtilityBillsChange(list)
                    },
                    onRemove = {
                        val list = utilityBills.toMutableList()
                        list.removeAt(index)
                        onUtilityBillsChange(list)
                    }
                )
                if (index < utilityBills.lastIndex) {
                    Divider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                }
            }
            OutlinedButton(
                onClick = { onUtilityBillsChange(utilityBills + UtilityBillEntry()) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add utility")
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilityInputRow(
    entry: UtilityBillEntry,
    allUtilities: List<String>,
    usedTypes: List<String>,
    onChange: (UtilityBillEntry) -> Unit,
    onRemove: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var billBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var billImageBytes by remember { mutableStateOf<ByteArray?>(null) }

    val billImagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val bmp = loadBitmapFromUri(context, it)
            billBitmap = bmp
            billImageBytes = bitmapToByteArray(bmp)
            onChange(entry.copy(hasBillImage = true, internalBillImageBytes = billImageBytes))
        }
    }
    val filteredTypes = allUtilities.filter { it == entry.type || it !in usedTypes }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = entry.type,
                readOnly = true,
                onValueChange = {},
                label = { Text("Utility type") },
                leadingIcon = { Icon(Icons.Default.Bolt, null) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                filteredTypes.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type) },
                        onClick = {
                            expanded = false
                            onChange(entry.copy(type = type))
                        }
                    )
                }
            }
        }
        OutlinedTextField(
            value = entry.provider,
            onValueChange = { onChange(entry.copy(provider = it)) },
            label = { Text("Provider name") },
            leadingIcon = { Icon(Icons.Default.Business, null) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = entry.providerPhone,
            onValueChange = { onChange(entry.copy(providerPhone = it)) },
            label = { Text("Provider phone") },
            leadingIcon = { Icon(Icons.Default.Phone, null) },
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = entry.monthlyCost,
                onValueChange = { onChange(entry.copy(monthlyCost = it)) },
                label = { Text("Monthly cost (£)") },
                leadingIcon = { Icon(Icons.Default.Payments, null) },
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            }
        }
        OutlinedTextField(
            value = entry.remainderDate,
            onValueChange = { newValue ->
                onChange(entry.copy(remainderDate = newValue))
            },
            label = { Text("Reminder date (optional)") },
            placeholder = { Text("2025/11/25") },
            leadingIcon = { Icon(Icons.Default.CalendarToday, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = entry.notes,
            onValueChange = { onChange(entry.copy(notes = it)) },
            label = { Text("Notes (optional)") },
            leadingIcon = { Icon(Icons.Default.Info, null) },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Bill photo (optional)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp))
                     .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { billImagePicker.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (billBitmap != null) {
                    Image(
                        bitmap = billBitmap!!.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        Icons.Default.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            OutlinedButton(
                onClick = { billImagePicker.launch("image/*") },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Upload, null)
                Spacer(Modifier.width(8.dp))
                Text("Upload")
            }
        }
    }
}
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun UtilityInputRow(
//    entry: UtilityBillEntry,
//    allUtilities: List<String>,
//    usedTypes: List<String>,
//    onChange: (UtilityBillEntry) -> Unit,
//    onRemove: () -> Unit
//) {
//    var expanded by remember { mutableStateOf(false) }
//    val context = LocalContext.current
//    var billBitmap by remember { mutableStateOf<Bitmap?>(null) }
//    var billImageBytes by remember { mutableStateOf<ByteArray?>(null) }
//    val billImagePicker = rememberLauncherForActivityResult(
//        ActivityResultContracts.GetContent()
//    ) { uri ->
//        uri?.let {
//            val bmp = loadBitmapFromUri(context, it)
//            billBitmap = bmp
//            billImageBytes = bitmapToByteArray(bmp)
//
//            onChange(entry.copy(hasBillImage = true))
//        }
//    }
//    val filteredTypes = allUtilities.filter { it == entry.type || it !in usedTypes }
//
//    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
//
//        ExposedDropdownMenuBox(
//            expanded = expanded,
//            onExpandedChange = { expanded = !expanded }
//        ) {
//            OutlinedTextField(
//                value = entry.type,
//                readOnly = true,
//                onValueChange = {},
//                label = { Text("Utility type") },
//                leadingIcon = { Icon(Icons.Default.Bolt, null) },
//                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
//                modifier = Modifier
//                    .menuAnchor()
//                    .fillMaxWidth()
//            )
//
//            ExposedDropdownMenu(
//                expanded = expanded,
//                onDismissRequest = { expanded = false }
//            ) {
//                filteredTypes.forEach { type ->
//                    DropdownMenuItem(
//                        text = { Text(type) },
//                        onClick = {
//                            expanded = false
//                            onChange(entry.copy(type = type))
//                        }
//                    )
//                }
//            }
//        }
//
//        // Provider name
//        OutlinedTextField(
//            value = entry.provider,
//            onValueChange = { onChange(entry.copy(provider = it)) },
//            label = { Text("Provider name") },
//            leadingIcon = { Icon(Icons.Default.Business, null) },
//            modifier = Modifier.fillMaxWidth()
//        )
//
//        // Provider phone
//        OutlinedTextField(
//            value = entry.providerPhone,
//            onValueChange = { onChange(entry.copy(providerPhone = it)) },
//            label = { Text("Provider phone") },
//            leadingIcon = { Icon(Icons.Default.Phone, null) },
//            modifier = Modifier.fillMaxWidth()
//        )
//
//        Row(verticalAlignment = Alignment.CenterVertically) {
//
//            OutlinedTextField(
//                value = entry.monthlyCost,
//                onValueChange = { onChange(entry.copy(monthlyCost = it)) },
//                label = { Text("Monthly cost (£)") },
//                leadingIcon = { Icon(Icons.Default.Payments, null) },
//                modifier = Modifier.weight(1f)
//            )
//
//            IconButton(
//                onClick = onRemove,
//                colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error)
//            ) {
//                Icon(Icons.Default.Delete, contentDescription = null)
//            }
//        }
//
//
//    }
//}
@Composable
fun TenantsSection(
    tenants: List<PropertyTenantEntry>,
    onTenantsChange: (List<PropertyTenantEntry>) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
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
                text = "Tenant Details (${tenants.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = "Add each tenant’s name, phone number and email for this property.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))

            tenants.forEachIndexed { index, tenant ->

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = tenant.name,
                            onValueChange = { new ->
                                val copy = tenants.toMutableList()
                                copy[index] = copy[index].copy(name = new)
                                onTenantsChange(copy)
                            },
                            label = { Text("Tenant name") },
                            leadingIcon = { Icon(Icons.Default.Person, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = tenant.phone,
                            onValueChange = { new ->
                                val copy = tenants.toMutableList()
                                copy[index] = copy[index].copy(phone = new)
                                onTenantsChange(copy)
                            },
                            label = { Text("Phone Number") },
                            leadingIcon = { Icon(Icons.Default.Phone, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = tenant.email,
                            onValueChange = { new ->
                                val copy = tenants.toMutableList()
                                copy[index] = copy[index].copy(email = new)
                                onTenantsChange(copy)
                            },
                            label = { Text("Email") },
                            leadingIcon = { Icon(Icons.Default.Email, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = tenant.notes,
                            onValueChange = { new ->
                                val list = tenants.toMutableList()
                                list[index] = list[index].copy(notes = new)
                                onTenantsChange(list)
                            },
                            label = { Text("Notes (optional)") },
                            leadingIcon = { Icon(Icons.Default.Notes, null) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false
                        )
                        if (tenants.size > 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        val copy = tenants.toMutableList()
                                        copy.removeAt(index)
                                        onTenantsChange(copy)
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Remove", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))

            }
            OutlinedButton(
                onClick = {
                    onTenantsChange(tenants + PropertyTenantEntry())
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add tenant")
            }
        }
    }
}
fun loadBitmapFromUri(context: android.content.Context, uri: Uri): Bitmap {
    return if (Build.VERSION.SDK_INT < 28) {
        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
    } else {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source)
    }
}
fun bitmapToByteArray(bitmap: Bitmap): ByteArray {
    val stream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
    return stream.toByteArray()
}
