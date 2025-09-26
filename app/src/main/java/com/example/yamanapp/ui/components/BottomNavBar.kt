package com.example.yamanapp.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import com.example.yamanapp.R
import com.example.yamanapp.navigation.BottomNavItem
import com.example.yamanapp.navigation.bottomNavItems
import com.example.yamanapp.ui.theme.YamanCyan

@Composable
fun BottomNavBar(
    selectedItem: String,
    onItemSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.Black,
        contentColor = Color.White
    ) {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                icon = {
                    val iconRes = when (item.iconRes) {
                        "ic_home1" -> R.drawable.ic_home1
                        "ic_bookmark1" -> R.drawable.ic_bookmark1
                        "ic_weather1" -> R.drawable.ic_weather1
                        "ic_checklist1" -> R.drawable.ic_checklist1
                        "ic_emergency1" -> R.drawable.ic_emergency1
                        else -> R.drawable.ic_home1
                    }
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = item.title,
                        tint = if (selectedItem == item.route) YamanCyan else Color.White
                    )
                },
                label = {
                    Text(
                        text = item.title,
                        color = if (selectedItem == item.route) YamanCyan else Color.White,
                        fontSize = 12.sp
                    )
                },
                selected = selectedItem == item.route,
                onClick = { onItemSelected(item.route) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = YamanCyan,
                    unselectedIconColor = Color.White,
                    selectedTextColor = YamanCyan,
                    unselectedTextColor = Color.White,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}
