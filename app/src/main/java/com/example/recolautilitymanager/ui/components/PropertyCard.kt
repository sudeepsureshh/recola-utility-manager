//package com.example.recolautilitymanager.ui.components
//
//import android.content.Intent
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.*
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Add
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import com.example.recolautilitymanager.bills.BillInsertActivity
//import com.example.recolautilitymanager.properties.Property
//
//@Composable
//fun PropertyCard(property: Property) {
//
//    val context = LocalContext.current
//
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(vertical = 10.dp),
//        shape = MaterialTheme.shapes.medium,
//        colors = CardDefaults.cardColors(containerColor = Color.White)
//    ) {
//
//        Column(modifier = Modifier.padding(16.dp)) {
//
//            // 🔹 Row with Address + + Icon
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//
//                Column {
//                    Text(
//                        text = property.address,
//                        style = MaterialTheme.typography.titleMedium,
//                        fontWeight = FontWeight.Bold
//                    )
//
//                    Text(
//                        text = "${property.city}, ${property.postcode}",
//                        style = MaterialTheme.typography.bodyMedium,
//                        color = Color.Gray
//                    )
//                }
//
//                // ➕ Add Bill Button (WORKING)
//                IconButton(
//                    onClick = {
//                        val intent = Intent(context, BillInsertActivity::class.java)
//                        intent.putExtra("propertyId", property.propertyId)
//                        context.startActivity(intent)
//                    }
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.Add,
//                        contentDescription = "Add Bill",
//                        tint = MaterialTheme.colorScheme.primary
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(10.dp))
//
//            Text(
//                text = "Bedrooms: 2",
//                style = MaterialTheme.typography.bodyMedium,
//                color = Color.DarkGray
//            )
//
//            Spacer(modifier = Modifier.height(6.dp))
//
//            // 💷 Rent
//            Text(
//                text = "£${property.price}/mo",
//                style = MaterialTheme.typography.titleMedium,
//                fontWeight = FontWeight.Bold
//            )
//        }
//    }
//}
