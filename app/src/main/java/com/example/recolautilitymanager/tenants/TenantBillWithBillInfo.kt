package com.example.recolautilitymanager.tenants

data class TenantBillWithBillInfo(

    val tenantId: Int,
    val billId: Int,
    val splitAmount: Double,
    val isPaid: Boolean,

    val billAmount: Double,
    val billMonth: String,
    val supplierType: String
)

data class TenantWithSplit(
    val tenantId: Int,
    val tenantName: String,
    val splitAmount: Double,
    val isPaid: Boolean
)
