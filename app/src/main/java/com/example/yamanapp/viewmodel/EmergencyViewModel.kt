package com.example.yamanapp.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.yamanapp.data.EmergencyContact
import com.example.yamanapp.data.EmergencyContactsData
import com.example.yamanapp.data.Region
import com.example.yamanapp.data.SafetyTips

class EmergencyViewModel : ViewModel() {
    
    // Available regions
    private val _availableRegions = mutableStateOf<List<Region>>(emptyList())
    val availableRegions = _availableRegions
    
    // Selected region
    private val _selectedRegion = mutableStateOf(EmergencyContactsData.getDefaultRegion())
    val selectedRegion = _selectedRegion
    
    // Emergency contacts for selected region
    private val _emergencyContacts = mutableStateOf(_selectedRegion.value.emergencyContacts)
    val emergencyContacts = _emergencyContacts
    
    // Safety tips
    private val _safetyTips = mutableStateOf(SafetyTips.getEmergencyTips())
    val safetyTips = _safetyTips
    
    // Dropdown expanded state
    private val _isDropdownExpanded = mutableStateOf(false)
    val isDropdownExpanded = _isDropdownExpanded
    
    init {
        // Initialize regions data
        loadRegions()
    }
    
    private fun loadRegions() {
        try {
            val regions = EmergencyContactsData.getAllRegions()
            println("Loading regions: ${regions.size} regions found")
            regions.forEach { region ->
                println("Region: ${region.name} with ${region.emergencyContacts.size} contacts")
            }
            _availableRegions.value = regions
        } catch (e: Exception) {
            println("Error loading regions: ${e.message}")
            _availableRegions.value = emptyList()
        }
    }
    
    fun selectRegion(region: Region) {
        _selectedRegion.value = region
        _emergencyContacts.value = region.emergencyContacts
        _isDropdownExpanded.value = false
    }
    
    fun toggleDropdown() {
        _isDropdownExpanded.value = !_isDropdownExpanded.value
    }
    
    fun setDropdownExpanded(expanded: Boolean) {
        _isDropdownExpanded.value = expanded
    }
    
    fun closeDropdown() {
        _isDropdownExpanded.value = false
    }
    
    fun getContactById(contactId: Int): EmergencyContact? {
        return _emergencyContacts.value.find { it.id == contactId }
    }
    
    fun refreshData() {
        _availableRegions.value = EmergencyContactsData.getAllRegions()
        val currentRegionId = _selectedRegion.value.id
        val updatedRegion = EmergencyContactsData.getRegionById(currentRegionId)
        if (updatedRegion != null) {
            _selectedRegion.value = updatedRegion
            _emergencyContacts.value = updatedRegion.emergencyContacts
        }
    }
}

// ViewModel Factory
class EmergencyViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EmergencyViewModel::class.java)) {
            return EmergencyViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
