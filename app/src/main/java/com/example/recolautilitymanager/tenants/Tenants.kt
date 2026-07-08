package com.example.recolautilitymanager.tenants

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.recolautilitymanager.properties.Property

@Entity(
    tableName = "tenants",
    foreignKeys = [
        ForeignKey(
            entity = Property::class,
            parentColumns = ["propertyId"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Tenants(
    @PrimaryKey(autoGenerate = true)
    val tenantId: Int = 0,
    val name: String,
    val email: String,
    val phoneNumber: String,
    val propertyId: Int,
    val notes : String,


)
