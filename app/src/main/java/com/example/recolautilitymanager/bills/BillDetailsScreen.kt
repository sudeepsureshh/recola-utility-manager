package com.example.recolautilitymanager.bills

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillDetailsScreen(
    propertyId: Int,
    billViewModel: BillViewModel,
    navController: NavHostController
) {
    val bills by billViewModel.getBillsWithType(propertyId).observeAsState(emptyList())
    val propertyName by billViewModel.getPropertyName(propertyId).observeAsState("")
    val billItems = bills.map { bill -> val tenantCount by billViewModel.getTenantCountForBill(bill.billId).observeAsState(0)

        BillDetailsUI(
            billId = bill.billId,
            type = bill.supplierType,
            month = bill.billingMonth,
            amount = bill.amount,
            tenantCount = tenantCount
        )
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Bill list",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
        ) {

            Text(
                text = propertyName,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
            val context = LocalContext.current
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(billItems) { item ->
                    BillHistoryCard(
                        item = item,
                        onClick = {
                            if (item.tenantCount <= 1) {
                                Toast.makeText(
                                    context,
                                    "Cannot split this bill — only one tenant lives at this property.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                navController.navigate(
                                    "billSplit/${item.billId}"
                                )
                            }

                        }
                    )
                }
            }
        }
    }
}
@Composable
private fun BillHistoryCard(
    item: BillDetailsUI,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BillTypeIcon(type = item.type)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${item.type} — ${item.month}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "£${"%.2f".format(item.amount)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(item.tenantCount) { index ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .offset(x = (-4 * index).dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Tenant",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${item.tenantCount} tenants",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
@Composable
private fun BillTypeIcon(type: String) {
    val (icon, tint) = when (type) {
        "Rent"        -> Icons.Default.Payments to  Color(0xFF3F51B5)
        "Electricity" -> Icons.Default.Bolt to Color(0xFFFFC107)
        "Gas"         -> Icons.Default.Whatshot to Color(0xFFF4511E)
        "Water"       -> Icons.Default.InvertColors to Color(0xFF03A9F4)
        "Broadband"   -> Icons.Default.Wifi to Color(0xFF9C27B0)
        "Phone"       -> Icons.Default.Call to Color(0xFF4CAF50)
        else          -> Icons.Default.ReceiptLong to MaterialTheme.colorScheme.primary
    }
    Icon(
        imageVector = icon,
        contentDescription = type,
        tint = tint,
        modifier = Modifier.size(26.dp)
    )
}



