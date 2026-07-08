//package com.example.recolautilitymanager.landlord
//
//import android.os.Bundle
//import android.widget.Toast
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.viewModels
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.material3.Button
//import androidx.compose.material3.Card
//import androidx.compose.material3.CardDefaults
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Text
//import androidx.compose.runtime.*
//import androidx.compose.runtime.livedata.observeAsState
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.unit.dp
//import com.example.recolautilitymanager.TodoApplication
//
//class LandlordInsert : ComponentActivity() {
//
//    val viewModel: LandlordViewModel by viewModels {
//        LandlordViewModel.LandlordViewModelFactory(
//            (application as TodoApplication).landlordRepository
//        )
//    }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        setContent {
//
//            // Screen switch controller
//            var showInsert by remember { mutableStateOf(true) }
//
//            MaterialTheme {
//
//                if (showInsert) {
//
//                    LandlordInsertScreen { landlord ->
//                        viewModel.insert(landlord)
//                        Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show()
//                        showInsert = false
//                    }
//
//                } else {
//
//                    LandlordListScreen(viewModel)
//
//                }
//            }
//        }
//    }
//
//    // ================= INSERT SCREEN ======================
//
//    @Composable
//    fun LandlordInsertScreen(onSave: (Landlord) -> Unit) {
//
//        var name by remember { mutableStateOf("") }
//        var email by remember { mutableStateOf("") }
//        var phone by remember { mutableStateOf("") }
//        var address by remember { mutableStateOf("") }
//
//        val context = LocalContext.current
//
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(12.dp),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//
//            OutlinedTextField(
//                value = name,
//                onValueChange = { name = it },
//                label = { Text("Name") },
//                modifier = Modifier.fillMaxWidth()
//            )
//
//            OutlinedTextField(
//                value = email,
//                onValueChange = { email = it },
//                label = { Text("Email") },
//                modifier = Modifier.fillMaxWidth()
//            )
//
//            OutlinedTextField(
//                value = phone,
//                onValueChange = { phone = it },
//                label = { Text("Phone Number") },
//                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                modifier = Modifier.fillMaxWidth()
//            )
//
//            OutlinedTextField(
//                value = address,
//                onValueChange = { address = it },
//                label = { Text("Address") },
//                modifier = Modifier.fillMaxWidth()
//            )
//
//            Button(
//                onClick = {
//                    val phoneLong = phone.toLongOrNull()
//
//                    if (name.isNotEmpty() && email.isNotEmpty() &&
//                        phoneLong != null && address.isNotEmpty()
//                    ) {
//
//                        onSave(
//                            Landlord(
//                                name = name,
//                                email = email,
//                                phoneNumber = phoneLong,
//                                address = address
//                            )
//                        )
//
//                        // Clear fields after saving
//                        name = ""
//                        email = ""
//                        phone = ""
//                        address = ""
//
//                    } else {
//                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
//                    }
//                }
//            ) {
//                Text("Save Landlord")
//            }
//        }
//    }
//
//    // ================= LANDLORD LIST SCREEN ======================
//
//    @Composable
//    fun LandlordListScreen(viewModel: LandlordViewModel) {
//
//        val landlordList by viewModel.allLandlord.observeAsState(emptyList())
//
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//
//            Text(
//                text = "All Landlords",
//                style = MaterialTheme.typography.headlineSmall,
//                modifier = Modifier.align(Alignment.CenterHorizontally)
//            )
//
//            if (landlordList.isEmpty()) {
//                Text(
//                    text = "No landlords added yet.",
//                    modifier = Modifier.align(Alignment.CenterHorizontally)
//                )
//            } else {
//
//                LazyColumn(
//                    verticalArrangement = Arrangement.spacedBy(8.dp)
//                ) {
//                    items(landlordList) { landlord ->
//                        LandlordItemCard(landlord)
//               }
//                }
//            }
//        }
//    }
//
//
//    @Composable
//    fun LandlordItemCard(landlord: Landlord) {
//
//        Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(4.dp),
//            shape = MaterialTheme.shapes.medium,
//            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//        ) {
//
//            Column(modifier = Modifier.padding(16.dp)) {
//                Text("Name: ${landlord.name}", style = MaterialTheme.typography.bodyLarge)
//                Text("Email: ${landlord.email}", style = MaterialTheme.typography.bodyMedium)
//                Text("Phone: ${landlord.phoneNumber}", style = MaterialTheme.typography.bodyMedium)
//                Text("Address: ${landlord.address}", style = MaterialTheme.typography.bodyMedium)
//            }
//        }
//    }
//}
