package com.example.yamanapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yamanapp.data.LocationType
import com.example.yamanapp.data.MapLocation
import com.example.yamanapp.data.MapRegion
import com.example.yamanapp.data.OfflineMapData
import com.example.yamanapp.ui.theme.YamanAppTheme
import com.example.yamanapp.ui.theme.YamanCyan
import kotlin.math.roundToInt

class OfflineMapActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val locationId = intent.getIntExtra("location_id", 1)
        val locationName = intent.getStringExtra("location_name") ?: "Unknown Location"

        setContent {
            YamanAppTheme {
                OfflineMapScreen(
                    locationId = locationId,
                    locationName = locationName,
                    onBackPressed = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineMapScreen(
    locationId: Int,
    locationName: String,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val mapRegion = remember { OfflineMapData.getMapRegionForLocation(locationId) }
    var selectedLocation by remember { mutableStateOf<MapLocation?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Offline Map - $locationName",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            if (mapRegion != null) {
                // Map Canvas
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp)
                        .padding(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        OfflineMapCanvas(
                            mapRegion = mapRegion,
                            selectedLocation = selectedLocation,
                            onLocationClick = { location -> selectedLocation = location },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Map legend
                        Card(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Text(
                                    text = "Legend",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                LegendItem("🏔️", "Mountains", Color(0xFF8BC34A))
                                LegendItem("💧", "Waterfalls", Color(0xFF2196F3))
                                LegendItem("🏛️", "Temples", Color(0xFFFF9800))
                                LegendItem("🏙️", "Cities", Color(0xFF9C27B0))
                            }
                        }
                    }
                }

                // Location details
                if (selectedLocation != null) {
                    LocationDetailsCard(
                        location = selectedLocation!!,
                        onNavigateClick = {
                            // Open Google Maps
                            val geoUri =
                                "geo:${selectedLocation!!.latitude},${selectedLocation!!.longitude}?q=${selectedLocation!!.name}"
                            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(geoUri))
                            if (intent.resolveActivity(context.packageManager) != null) {
                                context.startActivity(intent)
                            }
                        }
                    )
                }

                // Nearby locations list
                Text(
                    text = "Nearby Locations",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp, 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(mapRegion.locations) { location ->
                        LocationListItem(
                            location = location,
                            isSelected = selectedLocation?.id == location.id,
                            onClick = { selectedLocation = location }
                        )
                    }
                }
            } else {
                // Error state
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "No Map",
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Map data not available for this location",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OfflineMapCanvas(
    mapRegion: MapRegion,
    selectedLocation: MapLocation?,
    onLocationClick: (MapLocation) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    Canvas(modifier = modifier.clickable { }) {
        val mapWidth = size.width
        val mapHeight = size.height

        // Draw map background
        drawSriLankaOutline(mapWidth, mapHeight)

        // Draw locations
        mapRegion.locations.forEach { location ->
            val (x, y) = OfflineMapData.latLngToScreen(
                location.latitude,
                location.longitude,
                mapWidth,
                mapHeight
            )

            val markerColor = when (location.type) {
                LocationType.MOUNTAIN -> Color(0xFF8BC34A)
                LocationType.WATERFALL -> Color(0xFF2196F3)
                LocationType.TEMPLE -> Color(0xFFFF9800)
                LocationType.CITY -> Color(0xFF9C27B0)
                LocationType.CAMPSITE -> Color(0xFF4CAF50)
                LocationType.VIEWPOINT -> Color(0xFFE91E63)
            }

            val isSelected = selectedLocation?.id == location.id
            val markerRadius = if (isSelected) 12f else 8f

            drawCircle(
                color = markerColor,
                radius = markerRadius,
                center = Offset(x, y)
            )

            if (isSelected) {
                drawCircle(
                    color = Color.White,
                    radius = markerRadius + 2f,
                    center = Offset(x, y),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                )
            }

            drawContext.canvas.nativeCanvas.drawText(
                location.name,
                x,
                y - markerRadius - 10f,
                android.graphics.Paint().apply {
                    color = android.graphics.Color.BLACK
                    textSize = 24f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                }
            )
        }
    }
}

fun DrawScope.drawSriLankaOutline(mapWidth: Float, mapHeight: Float) {
    val outlineColor = Color(0xFF4CAF50).copy(alpha = 0.3f)
    val borderColor = Color(0xFF2E7D32)

    val path = androidx.compose.ui.graphics.Path().apply {
        moveTo(mapWidth * 0.5f, mapHeight * 0.1f)
        cubicTo(mapWidth * 0.8f, mapHeight * 0.2f, mapWidth * 0.9f, mapHeight * 0.4f, mapWidth * 0.85f, mapHeight * 0.6f)
        cubicTo(mapWidth * 0.8f, mapHeight * 0.8f, mapWidth * 0.6f, mapHeight * 0.9f, mapWidth * 0.5f, mapHeight * 0.85f)
        cubicTo(mapWidth * 0.4f, mapHeight * 0.9f, mapWidth * 0.2f, mapHeight * 0.8f, mapWidth * 0.15f, mapHeight * 0.6f)
        cubicTo(mapWidth * 0.1f, mapHeight * 0.4f, mapWidth * 0.2f, mapHeight * 0.2f, mapWidth * 0.5f, mapHeight * 0.1f)
        close()
    }

    drawPath(path = path, color = outlineColor)
    drawPath(path = path, color = borderColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
}

@Composable
fun LegendItem(emoji: String, label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 10.sp, color = Color.Black)
    }
}

@Composable
fun LocationDetailsCard(
    location: MapLocation,
    onNavigateClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = location.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = location.type.name.lowercase().replaceFirstChar { it.uppercase() },
                        fontSize = 14.sp,
                        color = YamanCyan,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    if (location.description.isNotEmpty()) {
                        Text(
                            text = location.description,
                            fontSize = 14.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Row(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = "📍 ${location.latitude.toString().take(7)}, ${location.longitude.toString().take(7)}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        if (location.elevation > 0) {
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "⛰️ ${location.elevation}m",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
                Button(
                    onClick = onNavigateClick,
                    colors = ButtonDefaults.buttonColors(containerColor = YamanCyan),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Directions,   // ✅ FIXED
                        contentDescription = "Navigate",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Navigate",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun LocationListItem(
    location: MapLocation,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) YamanCyan.copy(alpha = 0.1f) else Color.White
        ),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, YamanCyan) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val emoji = when (location.type) {
                LocationType.MOUNTAIN -> "🏔️"
                LocationType.WATERFALL -> "💧"
                LocationType.TEMPLE -> "🏛️"
                LocationType.CITY -> "🏙️"
                LocationType.CAMPSITE -> "🏕️"
                LocationType.VIEWPOINT -> "👁️"
            }
            Text(text = emoji, fontSize = 20.sp, modifier = Modifier.padding(end = 12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = location.name, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                Text(text = location.type.name.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 12.sp, color = Color.Gray)
                if (location.elevation > 0) {
                    Text(text = "${location.elevation}m elevation", fontSize = 11.sp, color = Color.Gray)
                }
            }
            val distance = OfflineMapData.calculateDistance(
                OfflineMapData.SRI_LANKA_CENTER_LAT,
                OfflineMapData.SRI_LANKA_CENTER_LNG,
                location.latitude,
                location.longitude
            )
            Text(text = "${distance.roundToInt()}km", fontSize = 12.sp, color = Color.Gray)
        }
    }
}
