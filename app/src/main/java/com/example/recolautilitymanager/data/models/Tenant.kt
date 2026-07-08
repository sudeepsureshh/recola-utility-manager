package com.example.recolautilitymanager.data.models

data class Tenant(
    val id: Int,
    val name: String,
    val propertyName: String,
    val isPaid: Boolean,
    val amountDue: Int? = null // null or 0 if no outstanding amount
)
