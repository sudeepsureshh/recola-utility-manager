    package com.example.recolautilitymanager.bills

    import android.annotation.SuppressLint
    import android.util.Log
    import android.widget.Toast
    import androidx.compose.animation.core.animateFloatAsState
    import androidx.compose.animation.core.tween
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.FlowRow
    import androidx.compose.foundation.layout.Row
    import androidx.compose.foundation.layout.Spacer
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.height
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.width
    import androidx.compose.foundation.rememberScrollState
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.foundation.verticalScroll
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.automirrored.filled.ArrowBack
    import androidx.compose.material.icons.filled.Description
    import androidx.compose.material.icons.filled.Payments
    import androidx.compose.material.icons.filled.Person
    import androidx.compose.material3.Button
    import androidx.compose.material3.Card
    import androidx.compose.material3.CardDefaults
    import androidx.compose.material3.ExperimentalMaterial3Api
    import androidx.compose.material3.Icon
    import androidx.compose.material3.IconButton
    import androidx.compose.material3.LinearProgressIndicator
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.OutlinedButton
    import androidx.compose.material3.OutlinedTextField
    import androidx.compose.material3.Scaffold
    import androidx.compose.material3.Text
    import androidx.compose.material3.TopAppBar
    import androidx.compose.material3.surfaceColorAtElevation
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.derivedStateOf
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.livedata.observeAsState
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.rememberCoroutineScope
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.unit.dp
    import androidx.navigation.NavHostController
    import com.example.recolautilitymanager.tenants.TenantBillViewModel
    import kotlinx.coroutines.launch
    import kotlin.math.abs
    import kotlin.math.max
    import kotlin.math.round
    data class SplitEntry(
        val name: String,
        val percentage: String
    )
    private data class SplitEntryUI(
        val tenantId: Int,
        val name: String,
        val percentage: String
    )
    @SuppressLint("UnrememberedMutableState")
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun BillSplitScreen(
        billId: Int,
        billViewModel: BillViewModel,
        tenantBillViewModel: TenantBillViewModel,
        navController: NavHostController
    ) {
        val scope = rememberCoroutineScope()
        val scrollState = rememberScrollState()
        val billDto by billViewModel.getBillById(billId).observeAsState(null)
        val tenantRows by tenantBillViewModel.getTenantsForBills(billId).observeAsState(emptyList())
        Log.d("BillSplitScreen", "tenantRows: $tenantRows")
        var splitEntries by remember(billId, tenantRows) {
            mutableStateOf(
                tenantRows.map { row ->
                    val initialPercent = if (billDto?.amount != null && row.splitAmount >= 0.0) {
                        if (billDto!!.amount > 0) (row.splitAmount / billDto!!.amount) * 100.0 else 0.0
                    } else 100.0 / max(tenantRows.size, 1)
                    SplitEntryUI(
                        tenantId = row.tenantId,
                        name = row.tenantName,
                        percentage = initialPercent.toPercentString(4)
                    )
                }
            )
        }
        LaunchedEffect(billId, billDto?.amount, tenantRows.map { it.tenantId }) {
            if (splitEntries.isEmpty() && tenantRows.isNotEmpty()) {
                splitEntries = tenantRows.map { row ->
                    val initialPercent = if (billDto?.amount != null && row.splitAmount >= 0.0) {
                        if (billDto!!.amount > 0) (row.splitAmount / billDto!!.amount) * 100.0 else 0.0
                    } else 100.0 / max(tenantRows.size, 1)
                    SplitEntryUI(row.tenantId, row.tenantName, initialPercent.toPercentString(4))
                }
            } else {
                val existingByTenant = splitEntries.associateBy { it.tenantId }
                splitEntries = tenantRows.map { row ->
                    existingByTenant[row.tenantId]
                        ?: SplitEntryUI(row.tenantId, row.tenantName, (100.0 / max(tenantRows.size, 1)).toPercentString(4))
                }
            }
        }
        val totalAmount = billDto?.amount ?: 0.0
        val allocatedPercentage by derivedStateOf {
            splitEntries.sumOf { it.percentage.toDoubleOrNull() ?: 0.0 }
        }
        val remainingPercentage = 100.0 - allocatedPercentage
        val animatedProgress by animateFloatAsState(
            targetValue = ((allocatedPercentage / 100.0).toFloat()).coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 400),
            label = "allocationProgress"
        )
        val context = LocalContext.current
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = billDto?.supplierType ?: "Bill split",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp))
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text(text = "Bill name", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(text = billDto?.supplierType ?: "—", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text(text = "Total amount", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(text = "£${"%.2f".format(totalAmount)}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
                Text(text = "Who pays what?", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    maxItemsInEachRow = 2
                ) {
                    splitEntries.forEachIndexed { idx, entry ->
                        SplitBox(
                            modifier = Modifier.width(160.dp),
                            name = entry.name,
                            percentage = entry.percentage,
                            amount = totalAmount * (entry.percentage.toDoubleOrNull() ?: 0.0) / 100.0,
                            onPercentageChange = { newText ->
                                val cleaned = newText.filter { it.isDigit() || it == '.' }
                                splitEntries = splitEntries.mapIndexed { i, old ->
                                    if (i == idx) old.copy(percentage = cleaned) else old
                                }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = animatedProgress,
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                val statusText = when {
                    remainingPercentage > 0.05 -> "Allocated ${"%.1f".format(allocatedPercentage)}% — ${"%.1f".format(remainingPercentage)}% left"
                    remainingPercentage < -0.05 -> "Over-allocated by ${"%.1f".format(-remainingPercentage)}%"
                    else -> "Perfect! 100% allocated."
                }
                Text(text = statusText, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.weight(1f))
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = {
                            val per = if (splitEntries.isEmpty()) 0.0 else 100.0 / splitEntries.size
                            splitEntries = splitEntries.map { it.copy(percentage = per.toPercentString(4)) }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Equal split")
                    }
                    Button(
                        onClick = {
                            val computed = splitEntries.map { it.tenantId to ((totalAmount * (it.percentage.toDoubleOrNull() ?: 0.0) / 100.0)) }
                            val rounded = computed.map { (tid, amt) -> tid to (round(amt * 100) / 100.0) }.toMutableList()
                            val sumRounded = rounded.sumOf { it.second }
                            val diff = (round(totalAmount * 100) / 100.0) - sumRounded
                            if (abs(diff) >= 0.01 && rounded.isNotEmpty()) {
                                val (tid0, a0) = rounded[0]
                                rounded[0] = tid0 to (a0 + diff)
                            }
                            scope.launch {
                                rounded.forEach { (tid, amt) ->
                                    tenantBillViewModel.updateSplitAmount(tid, billId, amt)
                                }
                                Toast.makeText(
                                    context,
                                    "Updated successfully",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Update split")
                    }
                }
            }
        }
    }
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun SplitBox(
        modifier: Modifier = Modifier,
        name: String,
        percentage: String,
        amount: Double,
        onPercentageChange: (String) -> Unit
    ) {
        Card(
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = percentage,
                    onValueChange = onPercentageChange,
                    singleLine = true,
                    label = { Text("%") },
                    modifier = Modifier.fillMaxWidth()
                )
                Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), textAlign = TextAlign.Center)
                Text(text = "£${"%.2f".format(amount)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    private fun List<SplitEntry>.equalSplit(): List<SplitEntry> {
        if (isEmpty()) return this
        val per = 100.0 / size
        return map { it.copy(percentage = per.toPercentString()) }
    }
    private fun Double.toPercentString(precision: Int = 6): String {
        return "%.${precision}f".format(this)
            .trimEnd('0')
            .trimEnd('.')
    }