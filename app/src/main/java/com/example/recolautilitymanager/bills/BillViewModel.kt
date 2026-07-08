package com.example.recolautilitymanager.bills

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class BillViewModel(private val repository: BillRepository) : ViewModel() {
    fun insertBill(bill: Bills) {
        viewModelScope.launch {
            repository.insertBill(bill)
        }
    }
    fun insertBill(bill: Bills, onInserted: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repository.insertBill(bill)
            onInserted(id)
        }
    }
    fun getPropertyName(propertyId: Int) =
        repository.getPropertyName(propertyId).asLiveData()
    fun getTenantCountForBill(billId: Int) =
        repository.getTenantCountForBill(billId).asLiveData()


//    val groupedBills = repository.getBillsGroupedByProperty().asLiveData()

    val groupedBills = repository.getBillsGroupedByProperty()
        .onEach { bills ->
            android.util.Log.d("BillViewModel", "groupedBills: $bills")
        }
        .asLiveData()



    fun getBillsForProperty(propertyId: Int) =
        repository.getBillsForProperty(propertyId).asLiveData()

    fun updateBill(bill: Bills) {
        viewModelScope.launch {
            repository.updateBill(bill)
        }
    }

    fun getBillsWithType(propertyId: Int) =
        repository.getBillsWithType(propertyId).asLiveData()

    suspend fun insertBillAwait(bill: Bills): Long =
        suspendCoroutine { cont ->
            this.insertBill(bill) { id -> cont.resume(id) }
        }

    fun getTotalBillsForProperty(propertyId: Int) : androidx.lifecycle.LiveData<Double> {
        return repository.getTotalBillsForProperty(propertyId).asLiveData()
    }




    class Factory(private val repository: BillRepository) :
        ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BillViewModel(repository) as T
        }
    }

    fun getBillById(billId: Int): LiveData<BillWithTypeDTO?> =
        repository.getBillById(billId)



}