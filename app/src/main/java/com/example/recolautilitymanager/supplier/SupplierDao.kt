package com.example.recolautilitymanager.supplier

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface
SupplierDao {

    @Insert
    suspend fun insertSupplier(supplier: Supplier): Long
    @Query("SELECT * FROM suppliers")
    suspend fun getAllSuppliers(): List<Supplier>

    @Query("SELECT * FROM suppliers WHERE type = :type")
    suspend fun getSuppliersByType(type: String): List<Supplier>

    @Query("SELECT * FROM suppliers WHERE propertyId = :propertyId")
    fun suppliersForProperty(propertyId: Int): Flow<List<Supplier>>

    @Query("SELECT * FROM suppliers WHERE propertyId = :propertyId")
    fun getSuppliersForProperty(propertyId: Int): LiveData<List<Supplier>>

    @Update
    suspend fun updateSupplier(supplier: Supplier)




}