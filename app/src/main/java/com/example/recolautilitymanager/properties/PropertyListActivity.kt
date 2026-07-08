package com.example.recolautilitymanager.properties

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.livedata.observeAsState
import com.example.recolautilitymanager.TodoApplication
import com.example.recolautilitymanager.bills.BillViewModel

class PropertyListActivity : ComponentActivity() {

    private val propertyViewModel: PropertyViewModel by viewModels {
        PropertyViewModel.Factory(
            (application as TodoApplication).propertyRepository
        )
    }
    private val billViewModel: BillViewModel by viewModels {
        BillViewModel.Factory(
            (application as TodoApplication).billRepository
        )
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        propertyViewModel.allProperties.observe(this) { properties ->
            setContent {
                MaterialTheme {
                    val properties = propertyViewModel.allProperties.observeAsState(emptyList())

                    PropertyListScreen(properties.value, billViewModel
                    )                }
            }
        }
    }
}