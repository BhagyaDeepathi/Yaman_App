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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.yamanapp.data.DestinationDetail
import com.example.yamanapp.data.SavedDestinations
import com.example.yamanapp.navigation.BottomNavItem
import com.example.yamanapp.ui.theme.YamanAppTheme
import com.example.yamanapp.ui.theme.YamanCyan
import com.example.yamanapp.ui.components.BottomNavBar

class BookmarkActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            YamanAppTheme {
                BookmarkScreen(
                    onBackPressed = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarkScreen(
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    var savedDestinations by remember { mutableStateOf(SavedDestinations.getSavedDestinations()) }
    var selectedBottomNavItem by remember { mutableStateOf(BottomNavItem.Saved.route) }
    
    // Refresh saved destinations when screen is displayed
    LaunchedEffect(Unit) {
        savedDestinations = SavedDestinations.getSavedDestinations()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Saved Destinations",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black
                )
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedItem = selectedBottomNavItem,
                onItemSelected = { route -> 
                    selectedBottomNavItem = route
                    // Handle navigation to other screens if needed
                    when (route) {
                        BottomNavItem.Home.route -> {
                            val intent = Intent(context, HomeActivity::class.java)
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
                .background(Color.White)
                .padding(paddingValues)
        ) {
            if (savedDestinations.isEmpty()) {
                // Empty State
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bookmark),
                        contentDescription = "No bookmarks",
                        tint = Color.Gray.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "No saved places yet.",
                        fontSize = 18.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Start exploring and bookmark your favorite destinations!",
                        fontSize = 14.sp,
                        color = Color.Gray.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Saved Destinations Count
                Text(
                    text = "${savedDestinations.size} saved destinations",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                
                // Saved Destinations List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(savedDestinations) { destination ->
                        BookmarkCard(
                            destination = destination,
                            onClick = {
                                val intent = Intent(context, DestinationDetailsActivity::class.java)
                                intent.putExtra("destinationId", destination.id)
                                context.startActivity(intent)
                            },
                            onBookmarkToggle = {
                                SavedDestinations.toggleBookmark(destination.id)
                                savedDestinations = SavedDestinations.getSavedDestinations()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarkCard(
    destination: DestinationDetail,
    onClick: () -> Unit = {},
    onBookmarkToggle: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Destination Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                // Load image based on destination
                val imageRes = when (destination.imageRes) {
                    "img_knuckles" -> R.drawable.img_knuckles
                    "img_horton" -> R.drawable.img_horton
                    "img_adams_peak" -> R.drawable.img_adampeak
                    "img_bambarakanda" -> R.drawable.img_bambarakanda
                    "img_bomburu" -> R.drawable.img_bomburu
                    "img_sigiriya" -> R.drawable.img_sigiriya
                    else -> R.drawable.img_sigiriya
                }
                
                AsyncImage(
                    model = imageRes,
                    contentDescription = destination.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    contentScale = ContentScale.Crop
                )
                
                // Bookmark button overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(36.dp)
                        .background(
                            Color.Black.copy(alpha = 0.5f),
                            RoundedCornerShape(18.dp)
                        )
                        .clickable { onBookmarkToggle() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bookmark1),
                        contentDescription = "Remove bookmark",
                        tint = YamanCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            // Destination Details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Destination Name
                Text(
                    text = destination.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Location with Icon
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_location),
                        contentDescription = "Location",
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    Text(
                        text = destination.location,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Star Rating
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) { index ->
                        Text(
                            text = if (index < destination.rating.toInt()) "★" else "☆",
                            color = if (index < destination.rating.toInt()) Color(0xFFFFD700) else Color.Gray,
                            fontSize = 16.sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = "${destination.rating}",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Description
                Text(
                    text = destination.description,
                    fontSize = 14.sp,
                    color = Color.Black.copy(alpha = 0.7f),
                    lineHeight = 20.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
