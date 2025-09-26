package com.example.yamanapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.yamanapp.data.Category
import com.example.yamanapp.data.PopularDestination
import com.example.yamanapp.data.sampleCategories
import com.example.yamanapp.data.samplePopularDestinations
import com.example.yamanapp.navigation.BottomNavItem
import com.example.yamanapp.navigation.bottomNavItems
import com.example.yamanapp.ui.theme.YamanAppTheme
import com.example.yamanapp.ui.theme.YamanCyan
import com.example.yamanapp.ui.components.BottomNavBar

class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YamanAppTheme {
                HomeScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedBottomNavItem by remember { mutableStateOf(BottomNavItem.Home.route) }
    
    val filteredCategories = if (searchQuery.isEmpty()) {
        sampleCategories
    } else {
        sampleCategories.filter { 
            it.name.contains(searchQuery, ignoreCase = true) 
        }
    }
    
    Scaffold(
        bottomBar = {
            BottomNavBar(
                selectedItem = selectedBottomNavItem,
                onItemSelected = { route -> 
                    selectedBottomNavItem = route
                    when (route) {
                        BottomNavItem.Saved.route -> {
                            val intent = Intent(context, BookmarkActivity::class.java)
                            context.startActivity(intent)
                        }
                        BottomNavItem.Weather.route -> {
                            val intent = Intent(context, WeatherActivity::class.java)
                            context.startActivity(intent)
                        }
                        BottomNavItem.Checklist.route -> {
                            val intent = Intent(context, ChecklistActivity::class.java)
                            context.startActivity(intent)
                        }
                        BottomNavItem.Emergency.route -> {
                            val intent = Intent(context, EmergencyActivity::class.java)
                            context.startActivity(intent)
                        }
                        // Add other navigation cases as needed
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Black Header Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .padding(WindowInsets.statusBars.asPaddingValues())
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                // App Title
                Text(
                    text = "Yaman",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                // Subtitle
                Text(
                    text = "Discover hidden trails in Sri Lanka",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search destinations...") },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = "Search"
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = YamanCyan,
                        unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White
                    )
                )
            }
            
            // Main Content with Gradient Background
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White,
                                Color(0xFF35D0BA)
                            )
                        )
                    )
            ) {
                // Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                // Explore Categories Section
                Text(
                    text = "Explore Categories",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                
                // Categories Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.height(300.dp)
                ) {
                    items(filteredCategories) { category ->
                        CategoryCard(
                            category = category,
                            onClick = {
                                val intent = Intent(context, DestinationListActivity::class.java)
                                intent.putExtra("category_name", category.name)
                                context.startActivity(intent)
                            }
                        )
                    }
                }
                
                // Popular Destinations Section
                Text(
                    text = "Popular Destinations",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
                
                // Popular Destinations Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(samplePopularDestinations) { destination ->
                        PopularDestinationCard(destination = destination)
                    }
                }
                }
            }
        }
    }
}

@Composable
fun CategoryCard(
    category: Category,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Background Image
            val imageRes = when (category.imageRes) {
                "ic_cat_adventure" -> R.drawable.ic_cat_adventure
                "ic_cat_waterfall" -> R.drawable.ic_cat_waterfall
                "ic_cat_cultural" -> R.drawable.ic_cat_cultural
                "ic_cat_camping" -> R.drawable.ic_cat_camping
                else -> R.drawable.ic_cat_adventure
            }
            
            AsyncImage(
                model = imageRes,
                contentDescription = category.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            
            // Dark overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )
            
            // Category Name
            Text(
                text = category.name,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            )
        }
    }
}

@Composable
fun PopularDestinationCard(destination: PopularDestination) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .height(150.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Background Image
            val imageRes = when (destination.imageRes) {
                "img_sigiriya" -> R.drawable.img_sigiriya
                "img_pidurangala" -> R.drawable.img_pidurangala
                else -> R.drawable.img_sigiriya
            }
            
            AsyncImage(
                model = imageRes,
                contentDescription = destination.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            
            // Dark overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )
            
            // Destination Info
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = destination.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                
                // Star Rating
                Row {
                    repeat(5) { index ->
                        Text(
                            text = if (index < destination.rating.toInt()) "★" else "☆",
                            color = Color.Yellow,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
