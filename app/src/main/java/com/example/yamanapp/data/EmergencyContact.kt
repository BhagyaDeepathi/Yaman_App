package com.example.yamanapp.data

data class EmergencyContact(
    val id: Int,
    val name: String,
    val number: String,
    val description: String = ""
)

data class Region(
    val id: Int,
    val name: String,
    val emergencyContacts: List<EmergencyContact>
)

// Emergency contacts data for different regions
object EmergencyContactsData {
    
    fun getAllRegions(): List<Region> {
        return listOf(
            getSriLankaContacts(),
            getIndiaContacts(),
            getThailandContacts(),
            getMalaysiaContacts(),
            getNepalContacts()
        )
    }
    
    private fun getSriLankaContacts(): Region {
        return Region(
            id = 1,
            name = "Sri Lanka",
            emergencyContacts = listOf(
                EmergencyContact(1, "Police Emergency", "119", "General police emergency services"),
                EmergencyContact(2, "Ambulance", "1990", "Medical emergency and ambulance services"),
                EmergencyContact(3, "Tourist Police", "1912", "Tourist assistance and police services"),
                EmergencyContact(4, "Fire & Rescue", "110", "Fire department and rescue services"),
                EmergencyContact(5, "Disaster Management Center", "117", "Natural disaster and emergency management")
            )
        )
    }
    
    private fun getIndiaContacts(): Region {
        return Region(
            id = 2,
            name = "India",
            emergencyContacts = listOf(
                EmergencyContact(1, "Police Emergency", "100", "General police emergency services"),
                EmergencyContact(2, "Ambulance", "108", "Medical emergency and ambulance services"),
                EmergencyContact(3, "Tourist Helpline", "1363", "Tourist assistance and information"),
                EmergencyContact(4, "Fire & Rescue", "101", "Fire department and rescue services"),
                EmergencyContact(5, "Disaster Management", "1078", "Natural disaster and emergency management")
            )
        )
    }
    
    private fun getThailandContacts(): Region {
        return Region(
            id = 3,
            name = "Thailand",
            emergencyContacts = listOf(
                EmergencyContact(1, "Police Emergency", "191", "General police emergency services"),
                EmergencyContact(2, "Ambulance", "1669", "Medical emergency and ambulance services"),
                EmergencyContact(3, "Tourist Police", "1155", "Tourist assistance and police services"),
                EmergencyContact(4, "Fire & Rescue", "199", "Fire department and rescue services"),
                EmergencyContact(5, "Highway Police", "1193", "Highway patrol and road assistance")
            )
        )
    }
    
    private fun getMalaysiaContacts(): Region {
        return Region(
            id = 4,
            name = "Malaysia",
            emergencyContacts = listOf(
                EmergencyContact(1, "Police Emergency", "999", "General police emergency services"),
                EmergencyContact(2, "Ambulance", "999", "Medical emergency and ambulance services"),
                EmergencyContact(3, "Tourist Police", "03-2149-6590", "Tourist assistance and police services"),
                EmergencyContact(4, "Fire & Rescue", "994", "Fire department and rescue services"),
                EmergencyContact(5, "Civil Defence", "991", "Civil defence and disaster management")
            )
        )
    }
    
    private fun getNepalContacts(): Region {
        return Region(
            id = 5,
            name = "Nepal",
            emergencyContacts = listOf(
                EmergencyContact(1, "Police Emergency", "100", "General police emergency services"),
                EmergencyContact(2, "Ambulance", "102", "Medical emergency and ambulance services"),
                EmergencyContact(3, "Tourist Police", "01-4247041", "Tourist assistance and police services"),
                EmergencyContact(4, "Fire & Rescue", "101", "Fire department and rescue services"),
                EmergencyContact(5, "Disaster Management", "1131", "Natural disaster and emergency management")
            )
        )
    }
    
    fun getRegionById(regionId: Int): Region? {
        return getAllRegions().find { it.id == regionId }
    }
    
    fun getDefaultRegion(): Region {
        return getSriLankaContacts() // Default to Sri Lanka
    }
}

// Safety tips for emergency situations
object SafetyTips {
    fun getEmergencyTips(): List<String> {
        return listOf(
            "Always share your hiking route and expected return time with someone reliable",
            "Carry a fully charged phone and portable power bank",
            "Download offline maps of your hiking area before starting",
            "Keep emergency contact numbers saved in your phone",
            "If possible, share your live location with trusted contacts",
            "In case of emergency, stay calm and provide clear location details",
            "If you're lost, stay in one place and make yourself visible",
            "Carry a whistle for emergency signaling",
            "Know basic first aid and carry a first aid kit",
            "Check weather conditions before starting your hike"
        )
    }
}
