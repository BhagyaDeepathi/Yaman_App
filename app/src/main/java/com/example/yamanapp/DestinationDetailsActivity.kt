package com.example.yamanapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.yamanapp.data.DestinationDetail
import com.example.yamanapp.data.SavedDestinations
import com.example.yamanapp.data.getDestinationDetail
import com.example.yamanapp.ui.theme.YamanAppTheme
import com.example.yamanapp.ui.theme.YamanCyan

class DestinationDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val destinationId = intent.getStringExtra("destinationId") ?: "knuckles"
        
        setContent {
            YamanAppTheme {
                DestinationDetailsScreen(
                    destinationId = destinationId,
                    onBackPressed = { finish() }
                )
            }
        }
    }
}

@Composable
fun DestinationDetailsScreen(
    destinationId: String,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val destination = remember { getDestinationDetail(destinationId) }
    var isBookmarked by remember { mutableStateOf(SavedDestinations.isBookmarked(destinationId)) }
    
    if (destination == null) {
        // Handle case where destination is not found
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Destination not found")
        }
        return
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Hero Section with Image and Overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        ) {
            // Hero Image
            val imageRes = when (destination.imageRes) {
                "img_knuckles" -> R.drawable.img_knuckles
                "img_horton" -> R.drawable.img_horton
                "img_adams_peak" -> R.drawable.img_adampeak
                else -> R.drawable.img_knuckles
            }
            
            AsyncImage(
                model = imageRes,
                contentDescription = destination.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            
            // Overlay with Back and Bookmark buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Back Button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            Color.Black.copy(alpha = 0.5f),
                            CircleShape
                        )
                        .clickable { onBackPressed() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                // Bookmark Button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            Color.Black.copy(alpha = 0.5f),
                            CircleShape
                        )
                        .clickable {
                            SavedDestinations.toggleBookmark(destinationId)
                            isBookmarked = !isBookmarked
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (isBookmarked) R.drawable.ic_bookmark1 else R.drawable.ic_bookmark
                        ),
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) YamanCyan else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        
        // Content Section
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Title Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Destination Name
                    Text(
                        text = destination.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Location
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
                            color = Color.Gray
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Rating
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
                            text = destination.rating.toString(),
                            fontSize = 14.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                // Share Button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(YamanCyan, CircleShape)
                        .clickable {
                            val shareIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, 
                                    "Check out ${destination.name} in ${destination.location}!")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share destination"))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_share1),
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // About Section
            Text(
                text = "About",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = destination.description,
                fontSize = 14.sp,
                color = Color.Black.copy(alpha = 0.8f),
                lineHeight = 20.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Tips Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Travel Tips",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    destination.tips.forEach { tip ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_info),
                                contentDescription = "Tip",
                                tint = YamanCyan,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tip,
                                fontSize = 14.sp,
                                color = Color.Black.copy(alpha = 0.8f),
                                lineHeight = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Location Section
            Text(
                text = "Location",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Offline Map Label
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_offline),
                    contentDescription = "Offline",
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Offline Map",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Coordinates
            Text(
                text = "${destination.coordinates.first}°N, ${destination.coordinates.second}°E",
                fontSize = 14.sp,
                color = Color.Black.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Offline Map Button
            Button(
                onClick = {
                    val intent = Intent(context, OfflineMapActivity::class.java).apply {
                        putExtra("location_id", getLocationIdFromDestination(destinationId))
                        putExtra("location_name", destination.name)
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_offline),
                    contentDescription = "Offline Map",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "View Offline Map",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Google Maps Button
            OutlinedButton(
                onClick = {
                    val geoUri = "geo:${destination.coordinates.first},${destination.coordinates.second}?q=${destination.coordinates.first},${destination.coordinates.second}(${destination.name})"
                    val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(geoUri))
                    mapIntent.setPackage("com.google.android.apps.maps")
                    if (mapIntent.resolveActivity(context.packageManager) != null) {
                        context.startActivity(mapIntent)
                    } else {
                        // Fallback to browser
                        val browserIntent = Intent(Intent.ACTION_VIEW, 
                            Uri.parse("https://maps.google.com/?q=${destination.coordinates.first},${destination.coordinates.second}"))
                        context.startActivity(browserIntent)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = YamanCyan),
                border = androidx.compose.foundation.BorderStroke(1.dp, YamanCyan),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "View in Google Maps",
                    color = YamanCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Offline Note
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "💡 Offline map works without internet and shows nearby locations, trails, and points of interest",
                    fontSize = 12.sp,
                    color = Color(0xFF2E7D32),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// Helper function to map destination IDs to location IDs in OfflineMapData
private fun getLocationIdFromDestination(destinationId: String): Int {
    return when (destinationId) {
        "knuckles" -> 2 // Knuckles Mountain Range
        "horton" -> 3 // Horton Plains
        "adams_peak" -> 1 // Adam's Peak
        "bambarakanda" -> 6 // Bambarakanda Falls
        "bomburu_ella" -> 7 // Sekumpul Falls (using as placeholder)
        "polonnaruwa" -> 11 // Polonnaruwa
        "dambulla" -> 10 // Dambulla Cave Temple
        "ella_rock" -> 4 // Ella Rock
        "yala" -> 18 // Yala National Park
        else -> 1 // Default to Adam's Peak
    }
}
