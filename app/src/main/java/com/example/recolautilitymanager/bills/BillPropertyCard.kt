package com.example.recolautilitymanager.bills

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.FlowRow
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BillPropertyCard(
    property: PropertyBillsGroup,
    onClick: () -> Unit = {}
) {
    val utilities = property.items.map { it.type }
    val baseHeight = 100.dp
    val extraHeight = ((utilities.size - 2).coerceAtLeast(0) * 4).dp
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .heightIn(min = baseHeight + extraHeight)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = property.propertyName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                val days = property.daysUntilDue

                if (property.isOverdue) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.error
                    ) {
                        Text(
                            "Overdue",
                            color = MaterialTheme.colorScheme.onError,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    if (days != null) {
                        when {
                            days < 0L -> {
                                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.error) {
                                    Text(
                                        text = "Overdue",
                                        color = MaterialTheme.colorScheme.onError,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            days == 0L -> {
                                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.tertiaryContainer) {
                                    Text(
                                        "Due today",
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            days == 1L -> {
                                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                                    Text(
                                        "Due tomorrow",
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            else -> {
                                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primary) {
                                    Text(
                                        "Due in ${days} days",
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            BillUtilitiesRow(utilities)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                property.dueDateMillis?.let { dueMillis ->
                    val formatted = formatDate(dueMillis)
                    Text(
                        text = "Due: $formatted",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Total: £${"%.2f".format(property.totalAmount)}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

        }
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BillUtilitiesRow(utilities: List<String>) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        maxItemsInEachRow = 3
    ) {
        utilities.forEach { type ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 2.dp
                ) {
                    Box(modifier = Modifier.padding(8.dp)) {
                        UtilityIcon(type)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = type,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
@Composable
fun UtilityIcon(type: String, modifier: Modifier = Modifier) {
    val (icon, tint) = when (type) {
        "Rent"        -> Icons.Default.Payments to  Color(0xFF3F51B5)
        "Electricity" -> Icons.Default.Bolt to Color(0xFFFFC107)
        "Gas"         -> Icons.Default.Whatshot to Color(0xFFF4511E)
        "Water"       -> Icons.Default.InvertColors to Color(0xFF03A9F4)
        "Phone"       -> Icons.Default.Call to Color(0xFF4CAF50)
        "Broadband"   -> Icons.Default.Wifi to Color(0xFF9C27B0)
        else          -> Icons.Default.HelpOutline to MaterialTheme.colorScheme.primary
    }
    Icon(
        imageVector = icon,
        contentDescription = type,
        tint = tint,
        modifier = modifier.size(40.dp)
    )
}
private fun formatDate(ms: Long): String {
    val sdf = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    return sdf.format(Date(ms))
}
