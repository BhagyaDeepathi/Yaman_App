package com.example.yamanapp.data

data class ChecklistItem(
    val id: Int,
    val name: String,
    var isChecked: Boolean = false
)

// Pre-populated checklist items for hiking/travel
object DefaultChecklistItems {
    fun getInitialItems(): List<ChecklistItem> {
        return listOf(
            ChecklistItem(1, "Water bottle (1-2L)", false),
            ChecklistItem(2, "First aid kit", false),
            ChecklistItem(3, "Hiking boots", false),
            ChecklistItem(4, "Rain jacket", false),
            ChecklistItem(5, "Sunscreen", false),
            ChecklistItem(6, "Insect repellent", false),
            ChecklistItem(7, "Snacks/energy bars", false),
            ChecklistItem(8, "Map/GPS device", false),
            ChecklistItem(9, "Power bank", false),
            ChecklistItem(10, "Flashlight/headlamp", false)
        )
    }
}
