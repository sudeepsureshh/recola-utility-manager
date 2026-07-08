//package com.example.recolautilitymanager.properties
//
//import android.graphics.BitmapFactory
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.material3.Card
//import androidx.compose.material3.CardDefaults
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.asImageBitmap
//import androidx.compose.ui.unit.dp
//
//@Composable
//fun PropertyItemCard(property: Property) {
//
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(10.dp),
//        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
//    ) {
//
//        Column(modifier = Modifier.padding(16.dp)) {
//
//            Text("Address: ${property.addressLine1}, ${property.city}")
//            Text("Postcode: ${property.postcode}")
//            Text("Rent: £${property.price}")
//            Text("Directions: ${property.directionsText}")
//
//            Spacer(modifier = Modifier.height(10.dp))
//
//            property.propertyImage?.let { bytes ->
//                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
//                Image(
//                    bitmap = bitmap.asImageBitmap(),
//                    contentDescription = null,
//                    modifier = Modifier.size(200.dp)
//                )
//            }
//        }
//    }
//}
//
