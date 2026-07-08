package com.example.recolautilitymanager.tenants

import androidx.room.Entity
import androidx.annotation.Keep

@Keep
@Entity(
    tableName = "tenant_bill",
    primaryKeys = ["tenantId", "billId"]
)
data class TenantBillCrossRef(
    val tenantId: Int,
    val billId: Int,
    val splitAmount: Double,
    val isPaid: Boolean = false
)
