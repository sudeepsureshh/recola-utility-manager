package com.example.recolautilitymanager.tenants

import kotlinx.coroutines.flow.Flow

class TenantRepository(private val tenantDao: TenantDao) {

    suspend fun insertTenant(tenant: Tenants): Long {
        return tenantDao.insertTenant(tenant)
    }
    fun getTenantsForProperty(propertyId: Int) =
        tenantDao.getTenantsForProperty(propertyId)

    fun getAllTenants() =
        tenantDao.getAllTenants()

    fun getTenantSummaries(): Flow<List<TenantSummary>> =
        tenantDao.getTenantSummaries()

    suspend fun updateTenant(tenant: Tenants) =
        tenantDao.updateTenant(tenant)

    fun getTenantById(tenantId: Int): Flow<Tenants> =
        tenantDao.getTenantById(tenantId)

}