package com.example.recolautilitymanager.properties

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {

    @Insert
    suspend fun insert(property: Property): Long
    @Query("SELECT * FROM property_table")
    fun getAllProperties(): Flow<List<Property>>

    @Query("SELECT * FROM property_table WHERE landlordOwnerId = :landlordId")
    fun getAllPropertiesForMainLandlord(landlordId: Int): Flow<List<Property>>

    @Delete
    suspend fun deleteProperty(property: Property)

    @Query("SELECT * FROM property_table WHERE propertyId = :id LIMIT 1")
    fun getPropertyById(id: Int): LiveData<Property>

    @Update
    suspend fun updateProperty(property: Property)

    @Query("SELECT dueDate FROM property_table WHERE propertyId = :propertyId LIMIT 1")
    fun getPropertyDueDate(propertyId: Int): Flow<Long?>


    @Query("SELECT * FROM property_table WHERE isArchived = 0")
    fun getActiveProperties(): Flow<List<Property>>

    @Query("SELECT * FROM property_table WHERE isArchived = 1")
    fun getArchivedProperties(): Flow<List<Property>>

    @Query("UPDATE property_table SET isArchived = 1 WHERE propertyId = :id")
    suspend fun archiveProperty(id: Int)

    @Query("UPDATE property_table SET isArchived = 0 WHERE propertyId = :id")
    suspend fun restoreProperty(id: Int)



}