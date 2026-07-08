package com.example.recolautilitymanager.payment

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {

    @Insert
    suspend fun insertPayment(payment: Payment)

    @Query("SELECT * FROM payments WHERE tenantId = :tenantId ORDER BY date DESC")
    fun getPaymentsForTenant(tenantId: Int): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE billId = :billId ORDER BY date DESC")
    fun getPaymentsForBill(billId: Int): Flow<List<Payment>>

    @Query("DELETE FROM payments WHERE paymentId = :paymentId")
    suspend fun deletePayment(paymentId: Int)

    @Query("SELECT IFNULL(SUM(amount), 0) FROM payments WHERE tenantId = :tenantId AND billId = :billId")
    suspend fun getTotalPaymentsForTenantBill(tenantId: Int, billId: Int): Double

    @Query("SELECT IFNULL(SUM(amount),0) FROM payments WHERE tenantId = :tenantId")
    fun getTotalPaymentsForTenant(tenantId: Int): Flow<Double>
}