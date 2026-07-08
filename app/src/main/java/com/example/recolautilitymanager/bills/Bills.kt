package com.example.recolautilitymanager.bills

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import com.example.recolautilitymanager.supplier.Supplier
import com.example.recolautilitymanager.properties.Property

@Entity(
    tableName = "bills",
    foreignKeys = [
        ForeignKey(
            entity = Supplier::class,
            parentColumns = ["supplierId"],
            childColumns = ["supplierId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Property::class,
            parentColumns = ["propertyId"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Bills(

    @PrimaryKey(autoGenerate = true)
    val billId: Int = 0,
    val supplierId: Int?,
    val propertyId: Int,
    val amount: Double,
    val billingMonth: String,
    val billDate: Long,
    val remainderDate: String,
    val notes: String? = null,
    val billImage: ByteArray? = null,



    )
