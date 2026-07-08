package com.example.recolautilitymanager.landlord

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class LandlordViewModel(private val repository: LandlordRepository) : ViewModel() {

    fun insert(landlord: Landlord) = viewModelScope.launch{
        repository.insertLandlord(landlord)
    }
    class Factory(private val repository: LandlordRepository) :
        ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LandlordViewModel(repository) as T
        }
    }
}