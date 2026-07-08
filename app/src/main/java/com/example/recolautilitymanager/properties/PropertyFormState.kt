package com.example.recolautilitymanager.properties

data class UtilityBillEntry(
    val type: String = "",
    val provider: String = "",
    val monthlyCost: String = "",
    val providerPhone : String = "",
    val notes: String = "",
    val hasBillImage: Boolean = false,
    var internalBillImageBytes: ByteArray? = null,
    val remainderDate: String = ""
)

data class PropertyFormState(
    val address: String = "",
    val city: String = "",
    val county: String = "",
    val postcode: String = "",
    val rentPerMonth: String = "",
    val tenantCount: String = "",
    val directions: String = "",
    val tenants: List<PropertyTenantEntry> = emptyList(),
    val utilityBills: List<UtilityBillEntry> = emptyList(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val bedrooms: String =  ""
)

data class PropertyTenantEntry(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val notes: String = "",
)

data class EditableUtility(
    val type: String = "",
    val provider: String = "",
    val cost: String = ""
)

data class EditableTenant(
    val name: String = "",
    val phone: String = "",
    val email: String = ""
)

