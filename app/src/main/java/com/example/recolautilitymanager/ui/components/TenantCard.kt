package com.example.recolautilitymanager.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.recolautilitymanager.data.models.Tenant

@Composable
fun TenantCard(
    tenant: Tenant,
    onClick: () -> Unit = {},
    onStatusClick: () -> Unit = {}
) {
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
                .heightIn(min = 100.dp)
        ) {
            // 🔹 Top row: property name + unpaid badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tenant.propertyName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                if (!tenant.isPaid) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFE53935),
                        tonalElevation = 4.dp       // 🔹 Slight pop effect
                    ) {
                        Text(
                            text = "Unpaid",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium.copy(   // 🔹 Larger text
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 6.dp)   // 🔹 More space
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 Middle row: tenant name + (only show status when PAID)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tenant.name,
                    style = MaterialTheme.typography.bodyLarge
                )

                if (tenant.isPaid) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF4CAF50).copy(alpha = 0.15f),  // 🔹 Soft background
                        border = BorderStroke(1.dp, Color(0xFF4CAF50))  // 🔹 Subtle green border
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .clickable { onStatusClick() },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Paid",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Paid",
                                color = Color(0xFF4CAF50),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
                else {
                    // For unpaid, we don't show "Unpaid" here to avoid duplication
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }

            // 🔹 Bottom: only show amount due if unpaid and > 0
            if (!tenant.isPaid && tenant.amountDue != null && tenant.amountDue > 0) {
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Due: £${tenant.amountDue}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}