package com.example.recolautilitymanager.properties

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recolautilitymanager.bills.BillViewModel

@Composable
fun PropertyListScreen(
    properties: List<Property>,
    billsViewModel: BillViewModel,
    onPropertyClick: (Property) -> Unit = {}


) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Properties for Landlord",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))
        if (properties.isEmpty()) {
            Text("No properties added for this landlord.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(properties) { property ->

                    val totalBillsForProperty by billsViewModel
                        .getTotalBillsForProperty(property.propertyId)
                        .observeAsState(initial = 0.0)
                    val totalPropertyCost = property.price + totalBillsForProperty
                    PropertyCard(property,
                            totalCost = totalPropertyCost,
                        onClick = { onPropertyClick(property) }

                        )
                }
            }
        }
    }
}
