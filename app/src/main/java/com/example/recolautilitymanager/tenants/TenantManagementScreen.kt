package com.example.recolautilitymanager.tenants

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import com.example.recolautilitymanager.payment.BreakdownItem
import com.example.recolautilitymanager.payment.PaymentRecord
import java.text.SimpleDateFormat
import java.util.*
import com.example.recolautilitymanager.payment.PaymentViewModel
import com.example.recolautilitymanager.bills.BillViewModel
import com.example.recolautilitymanager.properties.PropertyViewModel
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantManagementScreen(
    tenantId: Int,
    navController: NavHostController,
    tenantViewModel: TenantViewModel,
    tenantBillViewModel: TenantBillViewModel,
    billsViewModel: BillViewModel,
    paymentViewModel: PaymentViewModel,
    propertyViewModel: PropertyViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val tenant by tenantViewModel.getTenantById(tenantId).observeAsState()
    val tenantName = tenant?.name ?: "Tenant #$tenantId"
    val propertyIdFromTenant = tenant?.propertyId

    val propertyName: String = if (propertyIdFromTenant != null) {
        val propName by billsViewModel.getPropertyName(propertyIdFromTenant).observeAsState(initial = "")
        propName.ifBlank { "Property" }
    } else "Property"

    val billDtos by tenantBillViewModel.getBillsForTenant(tenantId).observeAsState(emptyList())
    val payments by paymentViewModel.getPaymentsForTenant(tenantId).observeAsState(emptyList())

    val dueDateMillis: Long? by if (propertyIdFromTenant != null) {
        propertyViewModel.getPropertyDueDate(propertyIdFromTenant).observeAsState(initial = null)
    } else {
        remember { mutableStateOf<Long?>(null) }
    }

    val daysRemainingLong: Long? = remember(dueDateMillis) { daysUntilDue(dueDateMillis) }
    val daysRemainingInt: Int? = daysRemainingLong?.toInt()

    val paidByBill: Map<Int, Double> = remember(payments) {
        payments.groupBy { it.billId ?: -1 }
            .mapValues { it.value.sumOf { p -> p.amount } }
            .filterKeys { it != -1 }
    }

    Log.d("TenantScreen", "billDtos=$billDtos")
    Log.d("TenantScreen", "payments=$payments")


    val remainingPerBill = billDtos.associate { dto ->
        val paidAmount = paidByBill[dto.billId] ?: 0.0
        val remaining = (dto.splitAmount - paidAmount).coerceAtLeast(0.0)
        dto.billId to remaining
    }

    val originalTotal = billDtos.sumOf { it.splitAmount }
    val amountDue = remainingPerBill.values.sum()
    val paidSoFar = payments.sumOf { it.amount }
    val initialAmount = originalTotal

    Log.d("TenantScreen", "initialAmount=$initialAmount paidSoFar=$paidSoFar")

    val breakdownItems = remember(billDtos, payments) {
        billDtos.map { dto ->
            val remaining = remainingPerBill[dto.billId] ?: dto.splitAmount
            val label = dto.supplierType ?: dto.billMonth ?: "Bill ${dto.billId}"

            val icon = when {
                label.contains("rent", true) -> Icons.Default.Home
                label.contains("electric", true) -> Icons.Default.Bolt
                label.contains("gas", true) -> Icons.Default.Whatshot
                label.contains("water", true) -> Icons.Default.InvertColors
                label.contains("broad", true) || label.contains("wifi", true) -> Icons.Default.Wifi
                else -> Icons.Default.Home
            }

            BreakdownItem(label = label, amount = remaining, icon = icon)
        }
    }

    val paymentHistory = remember(payments) {
        val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        payments.map { p ->
            PaymentRecord(
                date = fmt.format(Date(p.date)),
                amount = p.amount,
                note = p.note ?: ""
            )
        }
    }

    var paymentInput by remember { mutableStateOf("") }

    var selectedBillId by remember { mutableStateOf(billDtos.firstOrNull()?.billId) }

    var selectedBillLabel by remember {
        mutableStateOf(
            billDtos.firstOrNull()?.supplierType
                ?: billDtos.firstOrNull()?.billMonth
                ?: billDtos.firstOrNull()?.billId?.let { "Bill $it" }
                ?: ""
        )
    }

    var billMenuExpanded by remember { mutableStateOf(false) }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tenant bill",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                TenantHeaderCard(
                    propertyName = propertyName,
                    tenantName = tenantName,
                    isFullyPaid = payments.isNotEmpty() && remainingPerBill.values.sum() <= 0.0 // simple heuristic
                )

                if (breakdownItems.isNotEmpty()) {
                    val rows = breakdownItems.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { row ->
                            BreakdownRow(row)
                        }
                    }
                }

                TenantAmountDueCard(
                    amountDue = amountDue,
                    initialAmount = initialAmount,
                    daysRemaining = daysRemainingInt
                )

                if (paymentHistory.isNotEmpty()) {
                    PaymentHistoryCard(paymentHistory = paymentHistory)
                }

                Text(
                    text = "Add a bill payment",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                if (billDtos.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = billMenuExpanded,
                        onExpandedChange = { billMenuExpanded = !billMenuExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedBillLabel,
                            readOnly = true,
                            onValueChange = {},
                            label = { Text("Bill") },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = billMenuExpanded
                                )
                            }
                        )

                        ExposedDropdownMenu(
                            expanded = billMenuExpanded,
                            onDismissRequest = { billMenuExpanded = false }
                        ) {
                            billDtos.forEach { dto ->
                                val label = dto.supplierType ?: dto.billMonth ?: "Bill ${dto.billId}"
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        selectedBillId = dto.billId
                                        selectedBillLabel = label
                                        billMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = paymentInput,
                    onValueChange = { paymentInput = it },
                    label = { Text("Payment amount (£)") },
                    leadingIcon = { Icon(Icons.Default.Payments, null) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        val amount = paymentInput.toDoubleOrNull()
                        if (amount == null || amount <= 0.0) {
                            Toast.makeText(context, "Enter valid amount", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        paymentViewModel.addPaymentForTenantBill(
                            tenantId = tenantId,
                            billId = selectedBillId,
                            amount = amount,
                            note = "$selectedBillLabel payment"
                        )

                        paymentInput = ""
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Add payment")
                }

                OutlinedButton(
                    onClick = {
                        navController.navigate("emailTenant/$tenantId")

                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Email, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Email tenant")
                }
            }
        }
    }
}


@Composable
fun TenantAmountDueCard(
    amountDue: Double,
    initialAmount: Double,
    daysRemaining: Int?
) {
    val paidSoFar = (initialAmount - amountDue).coerceAtLeast(0.0)
    val progress = if (initialAmount <= 0) 0f else (paidSoFar / initialAmount).toFloat().coerceIn(0f, 1f)

    val (badgeText, badgeColor) = when {
        daysRemaining == null -> "" to MaterialTheme.colorScheme.surface // no badge if unknown
        daysRemaining > 0 -> {
            val suffix = if (daysRemaining == 1) "day" else "days"
            "Due in $daysRemaining $suffix" to MaterialTheme.colorScheme.tertiary
        }
        daysRemaining == 0 -> "Due today" to MaterialTheme.colorScheme.primary
        else -> {
            val overdueDays = -daysRemaining
            val suffix = if (overdueDays == 1) "day" else "days"
            "Overdue by $overdueDays $suffix" to MaterialTheme.colorScheme.error
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 150.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Amount Due",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (badgeText.isNotEmpty()) {
                    Surface(shape = RoundedCornerShape(50), color = badgeColor) {
                        Text(
                            text = badgeText,
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(0.dp))
                }
            }

            Text(
                text = "£${"%.2f".format(amountDue)}",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = if (amountDue > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
                Text(
                    text = "Paid £${"%.2f".format(paidSoFar)} of £${"%.2f".format(initialAmount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (amountDue > 0) {
                Text(
                    text = "Record a payment below to reduce this balance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


@Composable
private fun TenantHeaderCard(
    propertyName: String,
    tenantName: String,
    isFullyPaid: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) { Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Tenant",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tenantName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Property",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = propertyName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isFullyPaid) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    val paidGreen = Color(0xFF4CAF50)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = paidGreen.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, paidGreen)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Paid",
                                tint = paidGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Paid",
                                color = paidGreen,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}


private fun daysUntilDue(dueDateMillis: Long?): Long? {
    if (dueDateMillis == null) return null
    val now = System.currentTimeMillis()
    val diff = dueDateMillis - now
    return diff / (1000L * 60 * 60 * 24)
}
@Composable
private fun dueBadge(daysRemaining: Int?): Triple<String, Color, Color> {
    if (daysRemaining == null) return Triple("", Color.Transparent, Color.Transparent)

    return when {
        daysRemaining < 0 -> {
            val overdueDays = kotlin.math.abs(daysRemaining)
            val txt = if (overdueDays == 1) "Overdue by 1 day" else "Overdue by $overdueDays days"
            Triple(txt, MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError)
        }
        daysRemaining == 0 -> Triple(
            "Due today",
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer
        )
        daysRemaining == 1 -> Triple(
            "Due tomorrow",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
        else -> Triple(
            "Due in $daysRemaining days",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}


@Composable
private fun BreakdownRow(
    items: List<BreakdownItem>,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = when (items.size) {
        1 -> Arrangement.Center
        else -> Arrangement.spacedBy(12.dp)
    }) {
        items.forEach { item ->
            val weight = if (items.size == 1) 0.65f else 1f
            BreakdownItemCard(item = item, modifier = Modifier.weight(weight))
        }
    }
}

@Composable
private fun BreakdownItemCard(
    item: BreakdownItem,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier, shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = item.icon, contentDescription = item.label, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = item.label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            }

            Text(text = "£${"%.2f".format(item.amount)}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun PaymentHistoryCard(
    paymentHistory: List<PaymentRecord>
) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp))) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Payment history", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)

            paymentHistory.forEach { payment ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = payment.date, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        if (payment.note.isNotBlank()) {
                            Text(text = payment.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Text(text = "£${"%.2f".format(payment.amount)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
