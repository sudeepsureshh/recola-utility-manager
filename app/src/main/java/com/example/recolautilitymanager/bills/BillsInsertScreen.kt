//package com.example.recolautilitymanager.bills
//
//import android.widget.Toast
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material3.Button
//import androidx.compose.material3.DropdownMenuItem
//import androidx.compose.material3.ExposedDropdownMenuBox
//import androidx.compose.material3.ExposedDropdownMenuDefaults
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Text
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.unit.dp
//import com.example.recolautilitymanager.supplier.Supplier
//import java.text.SimpleDateFormat
//import java.util.Locale
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun BillsInsertScreen(
//    propertyId: Int,
//    suppliers: List<Supplier>,
//    billViewModel: BillViewModel,
//    onSaved: () -> Unit
//) {
//    val context = LocalContext.current
//
//    // ------- State -------
//    var expanded by remember { mutableStateOf(false) }
//    var selectedSupplier by remember { mutableStateOf<Supplier?>(null) }
//
//    var amountText by remember { mutableStateOf("") }
//    var billingMonth by remember { mutableStateOf("") }
//    var billDateText by remember { mutableStateOf("") }
//    var notes by remember { mutableStateOf("") }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .verticalScroll(rememberScrollState())
//            .padding(16.dp),
//        verticalArrangement = Arrangement.spacedBy(12.dp)
//    ) {
//
//        Text("Add Bill", style = MaterialTheme.typography.headlineSmall)
//
//        if (propertyId <= 0) {
//            Text("Invalid property – cannot add bill.")
//            return@Column
//        }
//
//        Text("Select Supplier", style = MaterialTheme.typography.titleMedium)
//
//        ExposedDropdownMenuBox(
//            expanded = expanded,
//            onExpandedChange = { expanded = !expanded }
//        ) {
//            OutlinedTextField(
//                modifier = Modifier
//                    .menuAnchor()
//                    .fillMaxWidth(),
//                value = selectedSupplier?.name ?: "",
//                onValueChange = {},
//                readOnly = true,
//                label = { Text("Supplier") },
//                trailingIcon = {
//                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
//                }
//            )
//
//            ExposedDropdownMenu(
//                expanded = expanded,
//                onDismissRequest = { expanded = false }
//            ) {
//                suppliers.forEach { supplier ->
//                    DropdownMenuItem(
//                        text = { Text(supplier.name) },
//                        onClick = {
//                            selectedSupplier = supplier
//                            expanded = false
//                        }
//                    )
//                }
//            }
//        }
//
//        if (suppliers.isEmpty()) {
//            Text(
//                "No suppliers found for this property. Add suppliers first.",
//                style = MaterialTheme.typography.bodySmall
//            )
//        }
//
//        OutlinedTextField(
//            value = amountText,
//            onValueChange = { amountText = it },
//            label = { Text("Amount (£)") },
//            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//            modifier = Modifier.fillMaxWidth()
//        )
//
//        OutlinedTextField(
//            value = billingMonth,
//            onValueChange = { billingMonth = it },
//            label = { Text("Billing Month (e.g. Nov 2024)") },
//            modifier = Modifier.fillMaxWidth()
//        )
//
//        OutlinedTextField(
//            value = billDateText,
//            onValueChange = { billDateText = it },
//            label = { Text("Bill Date (dd/MM/yyyy)") },
//            modifier = Modifier.fillMaxWidth()
//        )
//
//        OutlinedTextField(
//            value = notes,
//            onValueChange = { notes = it },
//            label = { Text("Notes (optional)") },
//            modifier = Modifier.fillMaxWidth()
//        )
//
//        Button(
//            onClick = {
//                val supplier = selectedSupplier
//                val amount = amountText.toDoubleOrNull()
//
//                if (supplier == null || amount == null || billingMonth.isBlank()) {
//                    Toast.makeText(
//                        context,
//                        "Please select a supplier, enter amount and billing month",
//                        Toast.LENGTH_SHORT
//                    ).show()
//                    return@Button
//                }
//
//                val billDateMillis = parseDateToMillisOrNow(billDateText)
//
//                val bill = Bills(
//                    supplierId = supplier.supplierId,
//                    propertyId = propertyId,
//                    amount = amount,
//                    billingMonth = billingMonth,
//                    billDate = billDateMillis,
//                    notes = notes.ifBlank { null },
//                    remainderDate = null
//                )
//
//                billViewModel.insertBill(bill){
//                    onSaved()
//
//                }
//                Toast.makeText(context, "Bill saved", Toast.LENGTH_SHORT).show()
//            },
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Text("Save Bill")
//        }
//    }
//}
//
//private fun parseDateToMillisOrNow(dateStr: String): Long {
//    if (dateStr.isBlank()) return System.currentTimeMillis()
//    return try {
//        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.UK)
//        val date = sdf.parse(dateStr)
//        date?.time ?: System.currentTimeMillis()
//    } catch (_: Exception) {
//        System.currentTimeMillis()
//    }
//}
