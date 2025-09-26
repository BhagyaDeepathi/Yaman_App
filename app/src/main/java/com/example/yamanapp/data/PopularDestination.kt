package com.example.yamanapp.data

data class PopularDestination(
    val name: String,
    val imageRes: String, // drawable resource name
    val rating: Float = 5.0f
)

val samplePopularDestinations = listOf(
    PopularDestination("Sigiriya Rock", "img_sigiriya", 5.0f),
    PopularDestination("Pidurangala Rock", "img_pidurangala", 4.8f)
)
