package com.example.recolautilitymanager.tenants

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.SemiBold
import androidx.compose.ui.unit.dp
import kotlin.math.abs
private fun daysUntilDue(dueDateMillis: Long?): Long? {
    if (dueDateMillis == null) return null
    val now = System.currentTimeMillis()
    val diff = dueDateMillis - now
    return diff / (1000L * 60 * 60 * 24)
}
@Composable
private fun dueBadge(days: Long?): Triple<String, Color, Color> {
    if (days == null) return Triple("", Color.Transparent, Color.Transparent)

    return when {
        days < 0 -> {
            val d = abs(days)
            Triple(
                if (d == 1L) "Overdue by 1 day" else "Overdue by $d days",
                MaterialTheme.colorScheme.error,
                MaterialTheme.colorScheme.onError
            )
        }

        days == 0L -> Triple(
            "Due today",
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.onPrimary
        )

        days == 1L -> Triple(
            "Due tomorrow",
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.onPrimary
        )

        else -> Triple(
            "Due in $days days",
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.onTertiary
        )
    }
}

@Composable
fun TenantCard(
    tenant: TenantSummary,
    onClick: () -> Unit = {},
    onStatusClick: () -> Unit = {}
) {
    val days = if (!tenant.isPaid) daysUntilDue(tenant.dueDateMillis) else null
    val (badgeText, badgeBg, badgeTextColor) = dueBadge(days)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        ),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .heightIn(min = 100.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tenant.propertyName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (!tenant.isPaid && badgeText.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeBg,
                        tonalElevation = 4.dp
                    ) {
                        Text(
                            text = badgeText,
                            color = badgeTextColor,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tenant.tenantName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (tenant.isPaid) {
                    val paidGreen = Color(0xFF4CAF50)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = paidGreen.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, paidGreen)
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
                                tint = paidGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Paid",
                                color = paidGreen,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (!tenant.isPaid && tenant.amountDue > 0.0) {
                    Text(
                        text = "Due: £${"%.2f".format(tenant.amountDue)}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
