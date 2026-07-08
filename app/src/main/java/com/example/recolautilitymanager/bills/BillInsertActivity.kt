//package com.example.recolautilitymanager.bills
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.viewModels
//import com.example.recolautilitymanager.TodoApplication
//import com.example.recolautilitymanager.properties.PropertyViewModel
//import com.example.recolautilitymanager.supplier.SupplierViewModel
//
//class BillInsertActivity : ComponentActivity() {
//
//    private val billViewModel: BillViewModel by viewModels {
//        BillViewModel.Factory(
//            (application as TodoApplication).billRepository
//        )
//    }
//
//    private val supplierViewModel: SupplierViewModel by viewModels {
//        SupplierViewModel.Factory(
//            (application as TodoApplication).supplierRepository
//        )
//    }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        val propertyId = intent.getIntExtra("propertyId", -1)
//
//        if (propertyId == -1) {
//            finish()
//            return
//        }
//
//        supplierViewModel.suppliersForProperty(propertyId).observe(this) { suppliers ->
//
//            setContent {
//                BillsInsertScreen(
//                    propertyId = propertyId,
//                    suppliers = suppliers,
//                    billViewModel = billViewModel,
//                    onSaved = { finish() }
//                )
//            }
//        }
//    }
//
//
//}