//package com.example.recolautilitymanager.properties
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.viewModels
//import androidx.compose.material3.MaterialTheme
//import androidx.lifecycle.Observer
//import com.example.recolautilitymanager.TodoApplication
//import com.example.recolautilitymanager.landlord.LandlordViewModel
//import com.example.recolautilitymanager.supplier.SupplierViewModel
//
//class PropertyInsertActivity : ComponentActivity() {
//
//    private val propertyViewModel: PropertyViewModel by viewModels {
//        PropertyViewModel.Factory(
//            (application as TodoApplication).propertyRepository
//        )
//    }
//
//    private val landlordViewModel: LandlordViewModel by viewModels {
//        LandlordViewModel.LandlordViewModelFactory(
//            (application as TodoApplication).landlordRepository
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
//        landlordViewModel.allLandlord.observe(this, Observer { landlords ->
//            setContent {
//                MaterialTheme {
//                    PropertyInsertScreen(
//                        landlords = landlords,
//                        propertyViewModel = propertyViewModel,
//                        supplierViewModel = supplierViewModel
//                    )
//                }
//            }
//        })
//    }
//}
