package com.example.recolautilitymanager.payment

import androidx.compose.ui.graphics.vector.ImageVector

data class BreakdownItem(
    val label: String,
    val amount: Double,
    val icon: ImageVector
)

data class PaymentRecord(
    val date: String,
    val amount: Double,
    val note: String
)



