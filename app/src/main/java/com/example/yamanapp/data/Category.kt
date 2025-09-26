package com.example.yamanapp.data

data class Category(
    val name: String,
    val imageRes: String // drawable resource name
)

val sampleCategories = listOf(
    Category("Adventure Trails", "ic_cat_adventure"),
    Category("Secret Waterfalls", "ic_cat_waterfall"),
    Category("Cultural Gems", "ic_cat_cultural"),
    Category("Camping Spots", "ic_cat_camping")
)
