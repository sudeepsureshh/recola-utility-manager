package com.example.recolautilitymanager.bills

data class PropertyBillsGroup(
    val propertyId: Int,
    val propertyName: String,
    val isOverdue: Boolean,
    val totalAmount: Double,
    val items: List<BillItemUI>,
    val daysUntilDue: Long? = null,
    val dueDateMillis: Long? = null,

    )
data class PropertyBillSummaryWithDueDto(
    val propertyId: Int,
    val propertyName: String,
    val dueDateMillis: Long?,
    val totalAmount: Double
)
data class BillItemUI(
    val type: String,
    val amount: Double
)
data class PropertyBillSummaryDTO(
    val propertyId: Int,
    val propertyName: String,
    val totalAmount: Double,
    val isOverdue: Int,
    val dueDateMillis: Long?,
)
data class BillItemRawDTO(
    val propertyId: Int,
    val type: String,
    val amount: Double
)
data class BillDetailsUI(
    val billId: Int,
    val type: String,
    val month: String,
    val amount: Double,
    val tenantCount: Int
)
data class BillWithTypeDTO(
    val billId: Int,
    val amount: Double,
    val billingMonth: String,
    val billDate: Long,
    val propertyId: Int,
    val supplierId: Int,
    val supplierType: String
)



