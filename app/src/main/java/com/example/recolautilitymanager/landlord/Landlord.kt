package com.example.recolautilitymanager.landlord

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Landlord data class representing a landlord entity in the database
@Entity(tableName = "landlords")
data class Landlord(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "landlordId")
    val landlordId: Int = 0,
    @ColumnInfo(name = "name")
    val name : String,
    @ColumnInfo(name = "email")
    val email : String,
    @ColumnInfo(name = "phoneNumber")
    val phoneNumber : Long,
    @ColumnInfo(name = "address")
    val address : String
)
