package com.example.yamanapp.data

data class DestinationDetail(
    val id: String,
    val name: String,
    val imageRes: String,
    val location: String,
    val rating: Float,
    val description: String,
    val tips: List<String>,
    val coordinates: Pair<Double, Double> // latitude, longitude
)

// Sample destination details
val sampleDestinationDetails = mapOf(
    "knuckles" to DestinationDetail(
        id = "knuckles",
        name = "Knuckles Mountain Range",
        imageRes = "img_knuckles",
        location = "Central Province, Sri Lanka",
        rating = 4.8f,
        description = "The Knuckles Mountain Range, named for its resemblance to a set of knuckles on a closed fist, is a stunning UNESCO World Heritage site in central Sri Lanka. With elevations ranging from 900 to 1,900 meters, it offers diverse ecosystems from lush forests to misty peaks, making it a biodiversity hotspot.\n\nEndemic species of flora and fauna, making it a hiker's paradise with well-marked trails through cloud forests. The area is known for its dramatic landscapes, including waterfalls, streams, and unique rock formations.\n\nPicturesque villages, and terraced rice fields.",
        tips = listOf(
            "Best visited during January to March or July to September",
            "Permits required for certain trails - obtain from Forest Department",
            "Bring warm clothing as temperatures drop significantly at night",
            "Carry sufficient water and snacks as there are limited facilities"
        ),
        coordinates = Pair(7.4689, 80.7831)
    ),
    "horton" to DestinationDetail(
        id = "horton",
        name = "Horton Plains Trail",
        imageRes = "img_horton",
        location = "Nuwara Eliya, Sri Lanka",
        rating = 4.0f,
        description = "A stunning plateau at the edge of the central highlands, featuring World's End, a sheer cliff with a 4,000-foot drop and spectacular panoramic views. The trail winds through cloud forests and grasslands, offering unique wildlife viewing opportunities including sambar deer and endemic bird species.",
        tips = listOf(
            "Start early morning to avoid mist at World's End",
            "Entry permits required - book in advance",
            "Wear sturdy hiking boots for rocky terrain",
            "Bring layers as weather can change quickly"
        ),
        coordinates = Pair(6.8077, 80.7963)
    ),
    "adams_peak" to DestinationDetail(
        id = "adams_peak",
        name = "Adam's Peak Trail",
        imageRes = "img_adams_peak",
        location = "Ratnapura, Sri Lanka",
        rating = 4.5f,
        description = "Sacred mountain with a challenging night hike to witness the sunrise from the summit. The trail is dotted with tea plantations and ancient temples, making it both a spiritual and adventurous journey. The peak is revered by multiple religions and offers breathtaking 360-degree views.",
        tips = listOf(
            "Start climbing around 2-3 AM for sunrise",
            "Pilgrimage season is December to May",
            "Bring headlamp and warm clothes",
            "Stay hydrated and take regular breaks"
        ),
        coordinates = Pair(6.8094, 80.4994)
    ),
    "bambarakanda" to DestinationDetail(
        id = "bambarakanda",
        name = "Bambarakanda Falls",
        imageRes = "img_bambarakanda",
        location = "Badulla District, Sri Lanka",
        rating = 4.6f,
        description = "The tallest waterfall in Sri Lanka, standing at 263 meters, surrounded by pine forests. This magnificent cascade plunges down from the Horton Plains, creating a spectacular sight especially during the monsoon season.\n\nThe waterfall is easily accessible by road and offers excellent photography opportunities. The surrounding area is rich in biodiversity with endemic flora and fauna.\n\nBest visited during the rainy season when the water flow is at its peak.",
        tips = listOf(
            "Best visited during monsoon season (May to September)",
            "Wear non-slip shoes as rocks can be slippery",
            "Bring waterproof camera protection",
            "Early morning visits offer the best lighting for photography"
        ),
        coordinates = Pair(6.7167, 80.9833)
    ),
    "bomburu" to DestinationDetail(
        id = "bomburu",
        name = "Bomburu Ella Falls",
        imageRes = "img_bomburu",
        location = "Nuwara Eliya District, Sri Lanka",
        rating = 4.5f,
        description = "A wide and scenic waterfall, also known as Perawella Falls, made up of multiple smaller cascades. Located in the hill country, this waterfall offers a serene and peaceful environment surrounded by lush greenery.\n\nThe falls are particularly beautiful during the rainy season when all the cascades are flowing at full capacity. The area around the falls is perfect for picnics and nature photography.\n\nThe multi-tiered structure creates natural pools that are safe for swimming.",
        tips = listOf(
            "Visit during rainy season for maximum water flow",
            "Natural pools are safe for swimming",
            "Perfect spot for picnics and family outings",
            "Bring insect repellent as the area can be buggy"
        ),
        coordinates = Pair(6.9167, 80.8000)
    ),
    "sigiriya" to DestinationDetail(
        id = "sigiriya",
        name = "Sigiriya Rock Fortress",
        imageRes = "img_sigiriya",
        location = "Matale District, Sri Lanka",
        rating = 4.8f,
        description = "An ancient rock fortress and UNESCO World Heritage Site, also known as the Lion Rock, famous for its frescoes and ruins. Rising 200 meters above the surrounding plains, Sigiriya is one of Sri Lanka's most iconic landmarks.\n\nBuilt in the 5th century AD by King Kashyapa, this archaeological wonder features ancient frescoes, mirror walls with ancient graffiti, and elaborate water gardens. The climb to the summit offers breathtaking panoramic views of the surrounding countryside.\n\nThe site showcases advanced ancient engineering and urban planning, making it a testament to Sri Lankan civilization.",
        tips = listOf(
            "Start early morning to avoid crowds and heat",
            "Wear comfortable climbing shoes with good grip",
            "Bring plenty of water and sun protection",
            "Photography is restricted in certain areas - follow guidelines"
        ),
        coordinates = Pair(7.9570, 80.7603)
    )
)

// In-memory storage for saved destinations
object SavedDestinations {
    private val savedDestinationIds = mutableSetOf<String>()
    
    fun isBookmarked(destinationId: String): Boolean {
        return savedDestinationIds.contains(destinationId)
    }
    
    fun toggleBookmark(destinationId: String) {
        if (savedDestinationIds.contains(destinationId)) {
            savedDestinationIds.remove(destinationId)
        } else {
            savedDestinationIds.add(destinationId)
        }
    }
    
    fun getSavedDestinations(): List<DestinationDetail> {
        return savedDestinationIds.mapNotNull { id ->
            getDestinationDetail(id)
        }
    }
    
    fun getSavedDestinationIds(): Set<String> {
        return savedDestinationIds.toSet()
    }
    
    fun clearAll() {
        savedDestinationIds.clear()
    }
}

fun getDestinationDetail(destinationId: String): DestinationDetail? {
    return sampleDestinationDetails[destinationId]
}
