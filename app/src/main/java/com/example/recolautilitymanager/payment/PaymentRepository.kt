package com.example.recolautilitymanager.payment

import androidx.room.Transaction
import com.example.recolautilitymanager.bills.BillDao
import com.example.recolautilitymanager.tenants.TenantBillDao

class PaymentRepository(
    private val dao: PaymentDao,
    private val paymentTransactionDao: PaymentTransactionDao,
    private val billDao: BillDao,
    private val tenantBillDao: TenantBillDao
) {
    suspend fun insertPayment(payment: Payment) = dao.insertPayment(payment)
    fun getPaymentsForTenant(tenantId: Int) = dao.getPaymentsForTenant(tenantId)
    fun getPaymentsForBill(billId: Int) = dao.getPaymentsForBill(billId)
    suspend fun deletePayment(paymentId: Int) = dao.deletePayment(paymentId)
    @Transaction
    suspend fun applyPaymentAtomic(
        payment: Payment,
        tenantId: Int,
        billId: Int?,
        requestedAmount: Double
    ): Double {
        if (requestedAmount <= 0.0) return 0.0
        if (billId == null) {
            dao.insertPayment(payment.copy(amount = requestedAmount))
            return requestedAmount
        }
        val splitAmount: Double = tenantBillDao.getSplitAmountSync(tenantId, billId) ?: 0.0
        val alreadyPaid: Double = dao.getTotalPaymentsForTenantBill(tenantId, billId) ?: 0.0
        val remaining = (splitAmount - alreadyPaid).coerceAtLeast(0.0)
        if (remaining <= 0.0) {
            return 0.0
        }
        val toInsert = requestedAmount.coerceAtMost(remaining)
        dao.insertPayment(payment.copy(amount = toInsert))
        val totalAfter = alreadyPaid + toInsert
        if (totalAfter >= splitAmount) {
            tenantBillDao.updatePaymentStatus(tenantId, billId, true)
        }
        return toInsert
    }
}
