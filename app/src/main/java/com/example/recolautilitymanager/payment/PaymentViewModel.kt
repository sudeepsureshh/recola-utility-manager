package com.example.recolautilitymanager.payment

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class PaymentViewModel(private val repo: PaymentRepository) : ViewModel() {

    private val _paymentApplied = MutableSharedFlow<Double>(replay = 0)
    val paymentApplied = _paymentApplied.asSharedFlow()
    private val _paymentSettled = MutableSharedFlow<Unit>(replay = 0)
    val paymentSettled = _paymentSettled.asSharedFlow()
    fun insertPayment(payment: Payment) {
        viewModelScope.launch {
            repo.insertPayment(payment)
        }
    }
    fun getPaymentsForTenant(tenantId: Int) =
        repo.getPaymentsForTenant(tenantId).asLiveData()
    fun getPaymentsForBill(billId: Int) =
        repo.getPaymentsForBill(billId).asLiveData()
    fun addPaymentForTenantBill(
        tenantId: Int,
        billId: Int?,
        amount: Double,
        note: String?
    ) {
        if (amount <= 0.0) return
        viewModelScope.launch {
            try {
                val payment = Payment(
                    tenantId = tenantId,
                    billId = billId,
                    amount = amount,
                    note = note,
                    date = System.currentTimeMillis()
                )
                val applied = repo.applyPaymentAtomic(
                    payment = payment,
                    tenantId = tenantId,
                    billId = billId,
                    requestedAmount = amount
                )
                if (applied > 0.0) {
                    _paymentApplied.emit(applied)
                } else {
                    _paymentSettled.emit(Unit)
                }
            } catch (t: Throwable) {
                Log.e("PaymentViewModel", "Failed to apply payment", t)
            }
        }
    }
    class Factory(private val repo: PaymentRepository) :
        ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PaymentViewModel(repo) as T
        }
    }
}