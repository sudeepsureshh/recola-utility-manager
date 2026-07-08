package com.example.recolautilitymanager.payment

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val paymentId: Int = 0,
    val tenantId: Int,
    val billId: Int?,
    val amount: Double,
    val note: String?,
    val date: Long = System.currentTimeMillis()
)