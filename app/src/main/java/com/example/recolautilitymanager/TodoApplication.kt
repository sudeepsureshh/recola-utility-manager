package com.example.recolautilitymanager

import android.app.Application
import com.example.recolautilitymanager.landlord.LandlordRepository
import com.example.recolautilitymanager.properties.PropertyRepository
import com.example.recolautilitymanager.supplier.SupplierRepository
import com.example.recolautilitymanager.bills.BillRepository
import com.example.recolautilitymanager.tenants.TenantRepository
import com.example.recolautilitymanager.tenants.TenantBillRepository
import com.example.recolautilitymanager.payment.PaymentRepository

class TodoApplication : Application() {

    private val database by lazy { AppDatabase.getDatabase(this) }

    val landlordRepository by lazy {
        LandlordRepository(database.landlordDao())
    }

    val propertyRepository by lazy {
        PropertyRepository(database.propertyDao())
    }

    val supplierRepository by lazy {
        SupplierRepository(database.supplierDao())
    }

    val billRepository by lazy {
        BillRepository(database.billDao(), database.tenantBillDao())
    }

    val tenantRepository by lazy {
        TenantRepository(database.tenantDao())
    }

    val tenantBillRepository by lazy {
        TenantBillRepository(database.tenantBillDao())
    }

    val paymentRepository by lazy {
        PaymentRepository(
            database.paymentDao(),
            database.paymentTransactionDao(),
            database.billDao(),
            database.tenantBillDao()
        )
    }


}
