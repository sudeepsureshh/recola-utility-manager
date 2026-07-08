package com.example.recolautilitymanager.emails

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Subject
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Subject
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.recolautilitymanager.bills.BillViewModel
import com.example.recolautilitymanager.payment.PaymentViewModel
import com.example.recolautilitymanager.tenants.TenantBillViewModel
import com.example.recolautilitymanager.tenants.TenantViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailBillRequestScreen(
    tenantId: Int,
    navController: NavHostController,
    tenantViewModel: TenantViewModel,
    tenantBillViewModel: TenantBillViewModel,
    paymentViewModel: PaymentViewModel,
    billViewModel: BillViewModel
) {
    val context = LocalContext.current
    val tenant by tenantViewModel.getTenantById(tenantId).observeAsState()
    val tenantName = tenant?.name ?: "Tenant"
    val tenantEmail = tenant?.email?.takeIf { it.isNotBlank() } ?: "${tenantName.replace(" ", ".").lowercase()}@example.com"
    val propertyId = tenant?.propertyId
    val tenantBills by tenantBillViewModel.getBillsForTenant(tenantId).observeAsState(emptyList())
    val payments by paymentViewModel.getPaymentsForTenant(tenantId).observeAsState(emptyList())
    val paidByBill = payments.groupBy { it.billId ?: -1 }
        .mapValues { entry -> entry.value.sumOf { it.amount } }
        .filterKeys { it != -1 }
    val billSummaries = tenantBills.map { dto ->
        val paid = paidByBill[dto.billId] ?: 0.0
        val remaining = (dto.splitAmount - paid).coerceAtLeast(0.0)
        BillSummary(
            billId = dto.billId,
            supplierType = dto.supplierType ?: "Bill",
            billingMonth = dto.billMonth ?: "",
            originalAmount = dto.billAmount ?: dto.splitAmount,
            splitAmount = dto.splitAmount,
            amountPaid = paid,
            amountRemaining = remaining
        )
    }
    val totalRemaining = billSummaries.sumOf { it.amountRemaining }
    var subject by remember {
        mutableStateOf("Payment request – ${tenantName} – ${propertyId?.let { "Property #$it" } ?: ""}")
    }
    var howToPay by remember {
        mutableStateOf("Please pay via:\nBank transfer\nSort code: 00-00-00\nAccount: 00000000")
    }
    var extraNotes by remember { mutableStateOf("") }
    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val messageBody = buildString {
        appendLine("Hi $tenantName,")
        appendLine()
        appendLine("This is a reminder about the bills below:")
        appendLine()
        if (billSummaries.isEmpty()) {
            appendLine("No bills found for this tenant.")
        } else {
            billSummaries.forEach { b ->
                val monthText = if (b.billingMonth.isNotBlank()) " — ${b.billingMonth}" else ""
                appendLine("${b.supplierType}$monthText: £${"%.2f".format(b.amountRemaining)} remaining (split: £${"%.2f".format(b.splitAmount)})")
            }
            appendLine()
            appendLine("Total due: £${"%.2f".format(totalRemaining)}")
        }
        appendLine()
        appendLine("How to pay:")
        appendLine(howToPay.trim())
        if (extraNotes.isNotBlank()) {
            appendLine()
            appendLine("Notes:")
            appendLine(extraNotes.trim())
        }
        appendLine()
        appendLine("Contact me:")
        appendLine("Email: landlord@example.com")
        appendLine("Phone: 07123 456789")
        appendLine()
        appendLine("Best,")
        appendLine("Your landlord")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Email Tenant") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Email subject") },
                leadingIcon = { Icon(Icons.Filled.Subject, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = howToPay,
                onValueChange = { howToPay = it },
                label = { Text("How to pay") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )

            OutlinedTextField(
                value = extraNotes,
                onValueChange = { extraNotes = it },
                label = { Text("Extra landlord notes") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )

            // Email preview
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = messageBody,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Button(
                onClick = {
                    val emailIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "message/rfc822"
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(tenantEmail))
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, messageBody)
                    }
                    context.startActivity(Intent.createChooser(emailIntent, "Send Email"))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Email, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Send Email")
            }
        }
    }
}

private data class BillSummary(
    val billId: Int,
    val supplierType: String,
    val billingMonth: String,
    val originalAmount: Double,
    val splitAmount: Double,
    val amountPaid: Double,
    val amountRemaining: Double
)