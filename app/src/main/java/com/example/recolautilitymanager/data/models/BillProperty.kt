package com.example.recolautilitymanager.data.models

data class BillProperty(
    val id: Int,
    val propertyName: String,
    val location: String,
    val utilities: List<String>,
    val totalAmount: Int,      // e.g. 120 (meaning £120)
    val isOverdue: Boolean     // true = show overdue badge
)