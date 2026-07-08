package com.example.recolautilitymanager.properties

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class PropertyViewModel(private val repository: PropertyRepository) : ViewModel() {

    private val mainLandlordId = 1
    fun insertProperty(property: Property, onInserted: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repository.insert(property)
            onInserted(id)
        }
    }
    fun getPropertyById(propertyId: Int): LiveData<Property> {
        return repository.getPropertyById(propertyId)
    }
    val allProperties: LiveData<List<Property>> =
        repository.allProperties.asLiveData()
    fun updateProperty(property: Property, onUpdated: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateProperty(property)
            onUpdated()
        }
    }
    val propertiesForMainLandlord: LiveData<List<Property>> =
        repository.getPropertiesForMainLandlord(mainLandlordId).asLiveData()
    fun getPropertyDueDate(propertyId: Int) = repository.getPropertyDueDate(propertyId).asLiveData()
    val activeProperties: LiveData<List<Property>> =
        repository.getActiveProperties().asLiveData()
    val archivedProperties: LiveData<List<Property>> =
        repository.getArchivedProperties().asLiveData()

    fun archiveProperty(propertyId: Int) {
        viewModelScope.launch {
            repository.archiveProperty(propertyId)
        }
    }
    fun restoreProperty(propertyId: Int) {
        viewModelScope.launch {
            repository.restoreProperty(propertyId)
        }
    }
    // Factory
    class Factory(private val repository: PropertyRepository) :
        ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PropertyViewModel(repository) as T
        }
    }


}
