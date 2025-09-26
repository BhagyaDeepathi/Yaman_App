package com.example.yamanapp.data

import com.example.yamanapp.R

data class Destination(
    val id: String,
    val name: String,
    val location: String,
    val rating: Float,
    val description: String,
    val imageRes: Int, // Now uses R.drawable reference
    val category: String
)

// Sample destinations for different categories
val sampleDestinations = mapOf(
    "Adventure Trails" to listOf(
        Destination(
            id = "knuckles",
            name = "Knuckles Mountain Range",
            location = "Central Province, Sri Lanka",
            rating = 5.0f,
            description = "Explore the misty mountains and hidden valleys of the Knuckles Mountain Range, a UNESCO World Heritage site with diverse ecosystems and breathtaking views.",
            imageRes = R.drawable.img_knuckles,
            category = "Adventure Trails"
        ),
        Destination(
            id = "horton",
            name = "Horton Plains Trail",
            location = "Nuwara Eliya, Sri Lanka",
            rating = 4.0f,
            description = "A stunning plateau at the edge of the central highlands, featuring World's End, a sheer cliff with a 4,000-foot drop and spectacular panoramic views.",
            imageRes = R.drawable.img_horton,
            category = "Adventure Trails"
        ),
        Destination(
            id = "adams_peak",
            name = "Adam's Peak Trail",
            location = "Ratnapura, Sri Lanka",
            rating = 4.5f,
            description = "Sacred mountain with a challenging night hike to witness the sunrise from the summit. The trail is dotted with tea plantations and ancient temples.",
            imageRes = R.drawable.img_adampeak,
            category = "Adventure Trails"
        )
    ),
    "Secret Waterfalls" to listOf(
        Destination(
            id = "bambarakanda",
            name = "Bambarakanda Falls",
            location = "Badulla District, Sri Lanka",
            rating = 4.6f,
            description = "The tallest waterfall in Sri Lanka, standing at 263 meters, surrounded by pine forests.",
            imageRes = R.drawable.img_bambarakanda,
            category = "Secret Waterfalls"
        ),
        Destination(
            id = "bomburu",
            name = "Bomburu Ella Falls",
            location = "Nuwara Eliya District, Sri Lanka",
            rating = 4.5f,
            description = "A wide and scenic waterfall, also known as Perawella Falls, made up of multiple smaller cascades.",
            imageRes = R.drawable.img_bomburu,
            category = "Secret Waterfalls"
        )
    ),
    "Cultural Gems" to listOf(
        Destination(
            id = "polonnaruwa",
            name = "Ancient Polonnaruwa",
            location = "North Central Province, Sri Lanka",
            rating = 4.7f,
            description = "Medieval capital with well-preserved ruins, ancient temples, and intricate stone carvings showcasing Sri Lanka's rich cultural heritage.",
            imageRes = R.drawable.img_polonnaruwa,
            category = "Cultural Gems"
        ),
        Destination(
            id = "dambulla",
            name = "Dambulla Cave Temple",
            location = "Central Province, Sri Lanka",
            rating = 4.6f,
            description = "Ancient Buddhist temple complex carved into rock caves, featuring stunning murals and over 150 Buddha statues dating back 2,000 years.",
            imageRes = R.drawable.img_dambulla,
            category = "Cultural Gems"
        )
    ),
    "Camping Spots" to listOf(
        Destination(
            id = "ella_camp",
            name = "Ella Rock Campsite",
            location = "Ella, Sri Lanka",
            rating = 4.4f,
            description = "Scenic camping spot with panoramic views of tea plantations and valleys. Perfect for stargazing and sunrise photography.",
            imageRes = R.drawable.img_ella_camp,
            category = "Camping Spots"
        ),
        Destination(
            id = "yala_camp",
            name = "Yala Wilderness Camp",
            location = "Yala National Park, Sri Lanka",
            rating = 4.3f,
            description = "Wild camping experience in Sri Lanka's most famous national park, with chances to spot leopards, elephants, and exotic birds.",
            imageRes = R.drawable.img_yala_camp,
            category = "Camping Spots"
        )
    ),
    "Heritage Sites" to listOf(
        Destination(
            id = "sigiriya",
            name = "Sigiriya Rock Fortress",
            location = "Matale District, Sri Lanka",
            rating = 4.8f,
            description = "An ancient rock fortress and UNESCO World Heritage Site, also known as the Lion Rock, famous for its frescoes and ruins.",
            imageRes = R.drawable.img_sigiriya,
            category = "Heritage Sites"
        )
    )
)

fun getDestinationsForCategory(category: String): List<Destination> {
    return sampleDestinations[category] ?: emptyList()
}
