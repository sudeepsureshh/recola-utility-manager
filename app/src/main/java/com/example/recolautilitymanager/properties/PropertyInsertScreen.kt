//package com.example.recolautilitymanager.properties
//
//import android.content.Context
//import android.graphics.Bitmap
//import android.graphics.ImageDecoder
//import android.net.Uri
//import android.os.Build
//import android.provider.MediaStore
//import android.widget.Toast
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Add
//import androidx.compose.material.icons.filled.Remove
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.asImageBitmap
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.unit.dp
//import com.example.recolautilitymanager.landlord.Landlord
//import com.example.recolautilitymanager.supplier.Supplier
//import com.example.recolautilitymanager.supplier.SupplierViewModel
//import java.io.ByteArrayOutputStream
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun PropertyInsertScreen(
//    landlords: List<Landlord>,
//    propertyViewModel: PropertyViewModel,
//    supplierViewModel: SupplierViewModel
//) {
//    val context = LocalContext.current
//
//    // STATES ------------------
//    var selectedLandlord by remember { mutableStateOf<Landlord?>(null) }
//    var addressLine1 by remember { mutableStateOf("") }
//    var addressLine2 by remember { mutableStateOf("") }
//    var city by remember { mutableStateOf("") }
//    var county by remember { mutableStateOf("") }
//    var postcode by remember { mutableStateOf("") }
//    var latitude by remember { mutableStateOf("") }
//    var longitude by remember { mutableStateOf("") }
//    var price by remember { mutableStateOf("") }
//    var directionsText by remember { mutableStateOf("") }
//
//    // Suppliers
//    var gasSupplier by remember { mutableStateOf("") }
//    var electricSupplier by remember { mutableStateOf("") }
//    var waterSupplier by remember { mutableStateOf("") }
//    var telephoneSupplier by remember { mutableStateOf("") }
//    var broadbandSupplier by remember { mutableStateOf("") }
//    var utilitiesExpanded by remember { mutableStateOf(false) }
//
//    // Image
//    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }
//    var imageByteArray by remember { mutableStateOf<ByteArray?>(null) }
//
//    val imagePickerLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.GetContent()
//    ) { uri ->
//        uri?.let {
//            val bitmap = loadBitmapFromUri(context, it)
//            imageBitmap = bitmap
//            imageByteArray = bitmapToByteArray(bitmap)
//        }
//    }
//
//    // UI ------------------
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .verticalScroll(rememberScrollState())
//            .padding(16.dp),
//        verticalArrangement = Arrangement.spacedBy(12.dp)
//    ) {
//
//        Text("Add New Property", style = MaterialTheme.typography.headlineSmall)
//
//        // Select Landlord
//        Text("Select Landlord:")
//        landlords.forEach { landlord ->
//            Button(onClick = { selectedLandlord = landlord }) {
//                Text("Choose ${landlord.name}")
//            }
//        }
//
//        // Address fields
//        OutlinedTextField(addressLine1, { addressLine1 = it }, label = { Text("Address Line 1") }, modifier = Modifier.fillMaxWidth())
//        OutlinedTextField(addressLine2, { addressLine2 = it }, label = { Text("Address Line 2 (Optional)") }, modifier = Modifier.fillMaxWidth())
//        OutlinedTextField(city, { city = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth())
//        OutlinedTextField(county, { county = it }, label = { Text("County") }, modifier = Modifier.fillMaxWidth())
//        OutlinedTextField(postcode, { postcode = it }, label = { Text("Postcode") }, modifier = Modifier.fillMaxWidth())
//
//        // Geo
//        OutlinedTextField(latitude, { latitude = it }, label = { Text("Latitude") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
//        OutlinedTextField(longitude, { longitude = it }, label = { Text("Longitude") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
//
//        // Price
//        OutlinedTextField(price, { price = it }, label = { Text("Rent Price (£)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
//
//        // Directions
//        OutlinedTextField(directionsText, { directionsText = it }, label = { Text("How to Find the Property") }, modifier = Modifier.fillMaxWidth())
//
//        // Utility section (collapsible)
//        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
//            Text("Utility Suppliers", style = MaterialTheme.typography.titleMedium)
//            IconButton(onClick = { utilitiesExpanded = !utilitiesExpanded }) {
//                Icon(if (utilitiesExpanded) Icons.Default.Remove else Icons.Default.Add, null)
//            }
//        }
//
//        if (utilitiesExpanded) {
//            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
//                OutlinedTextField(gasSupplier, { gasSupplier = it }, label = { Text("Gas Supplier") })
//                OutlinedTextField(electricSupplier, { electricSupplier = it }, label = { Text("Electric Supplier") })
//                OutlinedTextField(waterSupplier, { waterSupplier = it }, label = { Text("Water Supplier") })
//                OutlinedTextField(telephoneSupplier, { telephoneSupplier = it }, label = { Text("Telephone Supplier") })
//                OutlinedTextField(broadbandSupplier, { broadbandSupplier = it }, label = { Text("Broadband Supplier") })
//            }
//        }
//
//        // Image
//        Button(onClick = { imagePickerLauncher.launch("image/*") }) {
//            Text("Pick Property Image")
//        }
//
//        imageBitmap?.let {
//            Image(bitmap = it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(150.dp))
//        }
//
//        // SAVE BUTTON -----------------------
//        Button(
//            onClick = {
//                val lat = latitude.toDoubleOrNull()
//                val long = longitude.toDoubleOrNull()
//                val rent = price.toDoubleOrNull()
//
//                if (selectedLandlord == null ||
//                    addressLine1.isBlank() || city.isBlank() || county.isBlank() || postcode.isBlank() ||
//                    lat == null || long == null || rent == null ||
//                    directionsText.isBlank()
//                ) {
//                    Toast.makeText(context, "Please fill required fields", Toast.LENGTH_SHORT).show()
//                    return@Button
//                }
//
//                // Insert property
//                propertyViewModel.insertProperty(
//                    Property(
//                        landlordOwnerId = selectedLandlord!!.landlordId,
//                        addressLine1 = addressLine1,
//                        addressLine2 = addressLine2.takeIf { it.isNotBlank() },
//                        city = city,
//                        county = county,
//                        postcode = postcode,
//                        latitude = lat,
//                        longitude = long,
//                        price = rent,
//                        directionsText = directionsText,
//                        propertyImage = imageByteArray
//                    )
//                ) { propertyId ->
//                    var newPropertyId = propertyId.toInt()
//
//
//                    // Insert suppliers linked to property
//                    if (gasSupplier.isNotBlank())
//                        supplierViewModel.insertSupplier(
//                            Supplier(
//                                supplierId = 0,
//                                propertyId = newPropertyId,
//                                name = gasSupplier,
//                                type = "Gas",
//                                phoneNumber = 0,
//                                notes = ""
//                            )
//                        )
//
//                    if (electricSupplier.isNotBlank())
//                        supplierViewModel.insertSupplier(
//                            Supplier(
//                                supplierId = 0,
//                                propertyId = newPropertyId,
//                                name = electricSupplier,
//                                type = "Electricity",
//                                phoneNumber = 0,
//                                notes = ""
//                            )
//                        )
//
//                    if (waterSupplier.isNotBlank())
//                        supplierViewModel.insertSupplier(
//                            Supplier(
//                                supplierId = 0,
//                                propertyId = newPropertyId,
//                                name = waterSupplier,
//                                type = "Water",
//                                phoneNumber = 0,
//                                notes = ""
//                            )
//                        )
//
//                    if (telephoneSupplier.isNotBlank())
//                        supplierViewModel.insertSupplier(
//                            Supplier(
//                                supplierId = 0,
//                                propertyId = newPropertyId,
//                                name = telephoneSupplier,
//                                type = "Telephone",
//                                phoneNumber = 0,
//                                notes = ""
//                            )
//                        )
//
//                    if (broadbandSupplier.isNotBlank())
//                        supplierViewModel.insertSupplier(
//                            Supplier(
//                                supplierId = 0,
//                                propertyId = newPropertyId,
//                                name = broadbandSupplier,
//                                type = "Broadband",
//                                phoneNumber = 0,
//                                notes = ""
//                            )
//                        )
//
//                    Toast.makeText(context, "Property & Suppliers Saved!", Toast.LENGTH_LONG).show()
//                }
//
//            },
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Text("Save Property")
//        }
//    }
//}
//
//
//// ----------------- HELPERS -------------------
//
//fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap {
//    return if (Build.VERSION.SDK_INT < 28)
//        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
//    else {
//        val source = ImageDecoder.createSource(context.contentResolver, uri)
//        ImageDecoder.decodeBitmap(source)
//    }
//}
//
//fun bitmapToByteArray(bitmap: Bitmap): ByteArray {
//    val stream = ByteArrayOutputStream()
//    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
//    return stream.toByteArray()
//}
