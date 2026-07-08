package com.example.recolautilitymanager.landlord

import androidx.annotation.WorkerThread

class LandlordRepository (private val landlordDao: LandlordDao) {

    @WorkerThread
    suspend fun insertLandlord(landlord: Landlord) {
        landlordDao.insertLandlord(landlord)
    }
}