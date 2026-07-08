//package com.example.recolautilitymanager.landlord
//
//import android.content.Context
//import androidx.room.Database
//import androidx.room.Room
//import androidx.room.RoomDatabase
//
//@Database(entities = [Landlord::class], version = 1, exportSchema = false)
//abstract class LandlordDatabase : RoomDatabase(){
//
//    abstract fun landlordDao(): LandlordDao
//    companion object{
//        @Volatile
//        private var INSTANCE: LandlordDatabase? = null
//
//    fun getDatabase(context: Context): LandlordDatabase {
//        return INSTANCE ?: synchronized(this) {
//            val instance = Room.databaseBuilder(
//                context.applicationContext,
//                LandlordDatabase::class.java,
//                "landlord_database"
//            ).build()
//            INSTANCE = instance
//            instance
//        }
//    }
//
//    }
//
//
//}