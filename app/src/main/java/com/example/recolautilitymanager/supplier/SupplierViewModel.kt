package com.example.recolautilitymanager.supplier

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class SupplierViewModel (private val repo: SupplierRepository) : ViewModel() {

        fun insertSupplier(supplier: Supplier) {
            viewModelScope.launch {
                repo.insertSupplier(supplier)
            }
        }
    fun insertSupplier(supplier: Supplier, onInserted: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repo.insertSupplier(supplier)
            onInserted(id)
        }
    }
    fun getSuppliersForProperty(propertyId: Int): LiveData<List<Supplier>> {
        return repo.getSuppliersForProperty(propertyId)
    }
    fun suppliersForProperty(propertyId: Int) =
        repo.suppliersForProperty(propertyId).asLiveData()

    fun updateSupplier(supplier: Supplier) {
        viewModelScope.launch {
            repo.updateSupplier(supplier)
        }
    }

    suspend fun insertSupplierAwait(supplier: Supplier): Long =
        suspendCoroutine { cont ->
            this.insertSupplier(supplier) { id -> cont.resume(id) }
        }



    class Factory(private val repo: SupplierRepository) :
        ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SupplierViewModel(repo) as T
        }
    }
}