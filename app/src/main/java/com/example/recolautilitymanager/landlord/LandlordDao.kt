package com.example.recolautilitymanager.landlord

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LandlordDao {
    @Query("SELECT * FROM landlords")
    fun getAll(): Flow<List<Landlord>>;
    @Insert
    suspend fun insertLandlord(landlord: Landlord) {
    }




}