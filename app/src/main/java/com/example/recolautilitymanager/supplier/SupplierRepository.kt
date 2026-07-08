package com.example.recolautilitymanager.supplier

import androidx.lifecycle.LiveData

class SupplierRepository (private val supplierDao: SupplierDao){

    suspend fun insertSupplier(supplier: Supplier): Long {
        return  supplierDao.insertSupplier(supplier)
    }
    suspend fun getAllSuppliers() = supplierDao.getAllSuppliers()
    suspend fun getSuppliersByType(type: String) = supplierDao.getSuppliersByType(type)
    fun suppliersForProperty(propertyId: Int) =
        supplierDao.suppliersForProperty(propertyId)
    fun getSuppliersForProperty(propertyId: Int): LiveData<List<Supplier>> {
        return supplierDao.getSuppliersForProperty(propertyId)
    }
    suspend fun updateSupplier(supplier: Supplier) =
        supplierDao.updateSupplier(supplier)




}