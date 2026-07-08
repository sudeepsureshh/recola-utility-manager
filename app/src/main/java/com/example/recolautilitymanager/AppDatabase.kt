package com.example.recolautilitymanager

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.recolautilitymanager.bills.BillDao
import com.example.recolautilitymanager.bills.Bills
import com.example.recolautilitymanager.landlord.Landlord
import com.example.recolautilitymanager.landlord.LandlordDao
import com.example.recolautilitymanager.payment.PaymentDao
import com.example.recolautilitymanager.payment.PaymentTransactionDao
import com.example.recolautilitymanager.properties.Property
import com.example.recolautilitymanager.properties.PropertyDao
import com.example.recolautilitymanager.supplier.Supplier
import com.example.recolautilitymanager.supplier.SupplierDao
import com.example.recolautilitymanager.tenants.TenantDao
import com.example.recolautilitymanager.tenants.Tenants
import com.example.recolautilitymanager.tenants.TenantBillCrossRef
import com.example.recolautilitymanager.tenants.TenantBillDao
import com.example.recolautilitymanager.payment.Payment

@Database(
    entities = [
        Landlord::class,
        Property::class,
        Supplier::class,
        Bills::class,
        Tenants::class,
        TenantBillCrossRef::class,
        Payment::class,

    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)

abstract class AppDatabase : RoomDatabase() {

    abstract fun landlordDao(): LandlordDao
    abstract fun propertyDao(): PropertyDao

    abstract fun billDao(): BillDao
    abstract fun supplierDao(): SupplierDao

    abstract fun tenantDao(): TenantDao
    abstract fun tenantBillDao(): TenantBillDao

    abstract fun paymentDao(): PaymentDao

    abstract fun paymentTransactionDao(): PaymentTransactionDao



    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "main_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
