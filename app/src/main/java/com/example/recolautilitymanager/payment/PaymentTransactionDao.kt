package com.example.recolautilitymanager.payment

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class  PaymentTransactionDao {
    @Insert
    protected abstract suspend fun insertPaymentInternal(payment: Payment)
    @Query("""
        SELECT splitAmount FROM tenant_bill
        WHERE tenantId = :tenantId AND billId = :billId
        LIMIT 1
    """)
    protected abstract suspend fun getSplitAmountForTenantBill(tenantId: Int, billId: Int): Double?
    @Query("""
        UPDATE tenant_bill
        SET splitAmount = :newSplit
        WHERE tenantId = :tenantId AND billId = :billId
    """)
    protected abstract suspend fun updateSplitAmountInternal(tenantId: Int, billId: Int, newSplit: Double)
    @Query("""
        UPDATE tenant_bill
        SET isPaid = :paid
        WHERE tenantId = :tenantId AND billId = :billId
    """)
    protected abstract suspend fun updatePaymentStatusInternal(tenantId: Int, billId: Int, paid: Boolean)
    @Transaction
    open suspend fun applyPaymentAtomic(
        payment: Payment,
        tenantId: Int,
        billId: Int?,
        appliedAmount: Double
    ) {
        insertPaymentInternal(payment)
        if (billId == null) {
            return
        }
        val currentSplit = getSplitAmountForTenantBill(tenantId, billId) ?: 0.0
        val remaining = (currentSplit - appliedAmount).coerceAtLeast(0.0)
        updateSplitAmountInternal(tenantId, billId, remaining)
        if (remaining <= 0.0) {
            updatePaymentStatusInternal(tenantId, billId, true)
        }
    }
}