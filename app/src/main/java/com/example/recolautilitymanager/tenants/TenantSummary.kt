package com.example.recolautilitymanager.tenants

data class TenantSummary(

    val tenantId: Int,
    val tenantName: String,
    val propertyName: String,
    val isPaid: Boolean,
    val amountDue: Double,
    val dueDateMillis: Long?

)

