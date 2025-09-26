package com.example.yamanapp.navigation

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val iconRes: String
) {
    object Home : BottomNavItem("home", "Home", "ic_home1")
    object Saved : BottomNavItem("saved", "Saved", "ic_bookmark1")
    object Weather : BottomNavItem("weather", "Weather", "ic_weather1")
    object Checklist : BottomNavItem("checklist", "Checklist", "ic_checklist1")
    object Emergency : BottomNavItem("emergency", "Emergency", "ic_emergency1")
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Saved,
    BottomNavItem.Weather,
    BottomNavItem.Checklist,
    BottomNavItem.Emergency
)
