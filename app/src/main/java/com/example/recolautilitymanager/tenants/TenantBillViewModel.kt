package com.example.recolautilitymanager.tenants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class TenantBillViewModel(private val repo: TenantBillRepository) : ViewModel() {

    fun insertTenantBill(crossRef: TenantBillCrossRef) {
        viewModelScope.launch {
            repo.insertTenantBill(crossRef)
        }
    }
    fun getBillsForTenant(tenantId: Int) =
        repo.getBillsForTenant(tenantId).asLiveData()

    fun getTenantsForBill(billId: Int) =
        repo.getTenantsForBill(billId).asLiveData()

    fun updatePaymentStatus(tenantId: Int, billId: Int, paid: Boolean) {
        viewModelScope.launch {
            repo.updatePaymentStatus(tenantId, billId, paid)
        }
    }
    fun getTotalUnpaidAmount() =
        repo.getTotalUnpaidAmount().asLiveData()

    fun updateSplitAmount(tenantId: Int, billId: Int, newSplit: Double) {
        viewModelScope.launch {
            repo.updateSplitAmount(tenantId, billId, newSplit)
        }
    }
    fun getTenantsForBills(billId: Int) =
        repo.getTenantsForBills(billId).asLiveData()

    class Factory(private val repo: TenantBillRepository) :
        ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TenantBillViewModel(repo) as T
        }
    }


}