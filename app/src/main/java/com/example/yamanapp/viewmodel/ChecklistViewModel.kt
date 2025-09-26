package com.example.yamanapp.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.yamanapp.data.ChecklistItem
import com.example.yamanapp.data.DefaultChecklistItems

class ChecklistViewModel : ViewModel() {
    
    // Mutable state list for checklist items (survives recomposition)
    private val _checklistItems = mutableStateListOf<ChecklistItem>()
    val checklistItems: List<ChecklistItem> = _checklistItems
    
    // New item text field state
    private val _newItemText = mutableStateOf("")
    val newItemText = _newItemText
    
    // Next ID for new items
    private var nextId = 11
    
    init {
        // Initialize with default items
        _checklistItems.addAll(DefaultChecklistItems.getInitialItems())
    }
    
    fun addItem(itemName: String) {
        if (itemName.isNotBlank()) {
            val newItem = ChecklistItem(
                id = nextId++,
                name = itemName.trim(),
                isChecked = false
            )
            _checklistItems.add(newItem)
            _newItemText.value = "" // Clear the text field
        }
    }
    
    fun removeItem(item: ChecklistItem) {
        _checklistItems.remove(item)
    }
    
    fun toggleItemChecked(item: ChecklistItem) {
        val index = _checklistItems.indexOf(item)
        if (index != -1) {
            _checklistItems[index] = item.copy(isChecked = !item.isChecked)
        }
    }
    
    fun updateNewItemText(text: String) {
        _newItemText.value = text
    }
    
    fun getProgress(): Pair<Int, Int> {
        val checkedCount = _checklistItems.count { it.isChecked }
        val totalCount = _checklistItems.size
        return Pair(checkedCount, totalCount)
    }
    
    fun getProgressPercentage(): Float {
        val (checked, total) = getProgress()
        return if (total > 0) checked.toFloat() / total.toFloat() else 0f
    }
    
    fun clearAllItems() {
        _checklistItems.clear()
    }
    
    fun resetToDefaults() {
        _checklistItems.clear()
        _checklistItems.addAll(DefaultChecklistItems.getInitialItems())
        nextId = 11
    }
}

// ViewModel Factory
class ChecklistViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChecklistViewModel::class.java)) {
            return ChecklistViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
