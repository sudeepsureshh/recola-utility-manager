package com.example.recolautilitymanager.properties

import androidx.lifecycle.LiveData
import kotlinx.coroutines.flow.Flow

class PropertyRepository(private val propertyDao: PropertyDao) {

    val allProperties: Flow<List<Property>> = propertyDao.getAllProperties()
    fun getPropertiesForMainLandlord(landlordId: Int): Flow<List<Property>> {
        return propertyDao.getAllPropertiesForMainLandlord(landlordId)
    }
    suspend fun insert(property: Property): Long {
        return propertyDao.insert(property)
    }
    fun getPropertyById(id: Int): LiveData<Property> =
        propertyDao.getPropertyById(id)
    suspend fun updateProperty(property: Property) =
        propertyDao.updateProperty(property)
    fun getPropertyDueDate(propertyId: Int): Flow<Long?> =
        propertyDao.getPropertyDueDate(propertyId)
    fun getActiveProperties(): Flow<List<Property>> {
        return propertyDao.getActiveProperties()
    }
    fun getArchivedProperties(): Flow<List<Property>> {
        return propertyDao.getArchivedProperties()
    }
    suspend fun archiveProperty(propertyId: Int) {
        propertyDao.archiveProperty(propertyId)
    }
    suspend fun restoreProperty(propertyId: Int) {
        propertyDao.restoreProperty(propertyId)
    }





}