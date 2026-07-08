package com.example.recolautilitymanager.properties

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.recolautilitymanager.landlord.Landlord
import java.util.Date

@Entity(
    tableName = "property_table",
    foreignKeys = [
        ForeignKey(
            entity = Landlord::class,
            parentColumns = ["landlordId"],
            childColumns = ["landlordOwnerId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Property(
    @PrimaryKey(autoGenerate = true)
    val propertyId: Int = 0,
    val landlordOwnerId: Int,
    val address: String,
    val city: String,
    val county: String,
    val postcode: String,
    val latitude: Double,
    val longitude: Double,
    val price: Double,
    val dueDate: Date,
    val directionsText: String,
    val propertyImage: ByteArray?,
    val tenantCount: Int = 0,
    val bedrooms: String,

    val isArchived: Boolean = false



)



