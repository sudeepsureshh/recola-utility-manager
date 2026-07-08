package com.example.recolautilitymanager.tenants

import kotlinx.coroutines.flow.Flow

class TenantBillRepository(private val dao: TenantBillDao) {

    suspend fun insertTenantBill(crossRef: TenantBillCrossRef) {
        dao.insertTenantBill(crossRef)
    }
    fun getBillsForTenant(tenantId: Int) =
        dao.getBillsForTenant(tenantId)

    fun getTenantsForBill(billId: Int) =
        dao.getTenantsForBill(billId)
    fun getTenantsForBills(billId: Int) =
        dao.getTenantsForBills(billId)
    suspend fun updatePaymentStatus(tenantId: Int, billId: Int, paid: Boolean) {
        dao.updatePaymentStatus(tenantId, billId, paid)
    }
    suspend fun updateSplitAmount(tenantId: Int, billId: Int, newSplit: Double) =
        dao.updateSplitAmount(tenantId, billId, newSplit)
    fun getTotalUnpaidAmount() = dao.getTotalUnpaidAmount()

    fun getTotalUnpaidForTenant(tenantId: Int): Flow<Double> =
        dao.getTotalUnpaidForTenant(tenantId)






}