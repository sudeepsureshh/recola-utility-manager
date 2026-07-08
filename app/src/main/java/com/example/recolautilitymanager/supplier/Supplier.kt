package com.example.recolautilitymanager.supplier

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import com.example.recolautilitymanager.properties.Property


@Entity(
    tableName = "suppliers",
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["propertyId"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Supplier(
    @PrimaryKey(autoGenerate = true)
    val supplierId: Int = 0,
    val propertyId: Int,

    val name : String,
    val type : String,
    val phoneNumber : String
)
