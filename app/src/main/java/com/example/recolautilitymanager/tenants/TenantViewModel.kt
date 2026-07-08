package com.example.recolautilitymanager.tenants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class TenantViewModel(private val repo: TenantRepository) : ViewModel() {

    fun insertTenant(tenant: Tenants, onInserted: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repo.insertTenant(tenant)
            onInserted(id)
        }
    }
    val tenants = repo.getTenantSummaries().asLiveData()
    fun getTenantsForProperty(propertyId: Int) =
        repo.getTenantsForProperty(propertyId).asLiveData()

    fun getAllTenants() =
        repo.getAllTenants().asLiveData()

    fun updateTenant(tenant: Tenants) {
        viewModelScope.launch {
            repo.updateTenant(tenant)
        }
    }

    fun getTenantById(tenantId: Int) =
        repo.getTenantById(tenantId).asLiveData()

    suspend fun insertTenantAwait(tenant: Tenants): Long =
        suspendCoroutine { cont ->
            this.insertTenant(tenant) { id -> cont.resume(id) }
        }

    class Factory(private val repo: TenantRepository) :
        ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TenantViewModel(repo) as T
        }
    }
}