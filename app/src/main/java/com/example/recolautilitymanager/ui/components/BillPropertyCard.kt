package com.example.recolautilitymanager.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import com.example.recolautilitymanager.data.models.BillProperty

@Composable
fun BillPropertyCard(
    bill: BillProperty,
    onClick: () -> Unit = {}
) {
    // Base height reduced a bit – content naturally grows if needed
    val baseHeight = 100.dp
    val extraHeight = ((bill.utilities.size - 2).coerceAtLeast(0) * 4).dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .heightIn(min = baseHeight + extraHeight)
        ) {
            // 🔹 Top row: property name + (optional) Overdue badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = bill.propertyName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                if (bill.isOverdue) {
                    // Small red pill badge
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFE53935)
                    ) {
                        Text(
                            text = "Overdue",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp)) // space between title and icons

            // 🔹 Icon grid with labels
            BillUtilitiesRow(bill = bill)

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 Bottom row: total amount aligned to the end
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Total: £${bill.totalAmount}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun UtilityIcon(type: String, modifier: Modifier = Modifier) {
    val (icon, tint) = when (type) {
        "Electricity" -> Icons.Default.Bolt to Color(0xFFFFC107)
        "Gas"         -> Icons.Default.Whatshot to Color(0xFFF4511E)
        "Water"       -> Icons.Default.InvertColors to Color(0xFF03A9F4)
        "Phone"       -> Icons.Default.Call to Color(0xFF4CAF50)
        "Broadband"   -> Icons.Default.Wifi to Color(0xFF9C27B0)
        else          -> Icons.Default.HelpOutline to MaterialTheme.colorScheme.onSurface
    }

    Icon(
        imageVector = icon,
        contentDescription = type,
        tint = tint,
        modifier = modifier.size(40.dp)  // slightly bigger, looks premium
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BillUtilitiesRow(bill: BillProperty) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,       // spreads icon+label columns across width
        verticalArrangement = Arrangement.spacedBy(16.dp),     // space between rows
        maxItemsInEachRow = 3                                  // adjust if you prefer
    ) {
        bill.utilities.forEach { util ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                // Icon with subtle "chip" background
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 2.dp
                ) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                    ) {
                        UtilityIcon(
                            type = util
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Label text under icon
                Text(
                    text = util,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
