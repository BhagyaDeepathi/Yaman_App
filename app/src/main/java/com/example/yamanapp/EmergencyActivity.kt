package com.example.yamanapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yamanapp.data.EmergencyContact
import com.example.yamanapp.data.Region
import com.example.yamanapp.navigation.BottomNavItem
import com.example.yamanapp.ui.components.BottomNavBar
import com.example.yamanapp.ui.theme.YamanAppTheme
import com.example.yamanapp.ui.theme.YamanCyan
import com.example.yamanapp.viewmodel.EmergencyViewModel

class EmergencyActivity : ComponentActivity() {
    private val emergencyViewModel: EmergencyViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            YamanAppTheme {
                EmergencyScreen(
                    viewModel = emergencyViewModel,
                    onBackPressed = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(
    viewModel: EmergencyViewModel,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val selectedRegion by viewModel.selectedRegion
    val availableRegions by viewModel.availableRegions
    val emergencyContacts by viewModel.emergencyContacts
    val isDropdownExpanded by viewModel.isDropdownExpanded
    var selectedBottomNavItem by remember { mutableStateOf(BottomNavItem.Emergency.route) }
    
    // Debug logging
    LaunchedEffect(availableRegions) {
        println("EmergencyScreen - Available regions updated: ${availableRegions.size}")
        availableRegions.forEach { region ->
            println("EmergencyScreen - Region: ${region.name}")
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Emergency Contacts",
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
                    when (route) {
                        BottomNavItem.Home.route -> {
                            val intent = Intent(context, HomeActivity::class.java)
                            context.startActivity(intent)
                        }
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
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFF35D0BA).copy(alpha = 0.3f)
                        )
                    )
                )
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Region Selection Dropdown
            RegionSelectionDropdown(
                selectedRegion = selectedRegion,
                availableRegions = if (availableRegions.isEmpty()) {
                    // Fallback test data
                    listOf(
                        Region(1, "Sri Lanka", emptyList()),
                        Region(2, "India", emptyList()),
                        Region(3, "Thailand", emptyList()),
                        Region(4, "Malaysia", emptyList()),
                        Region(5, "Nepal", emptyList())
                    )
                } else availableRegions,
                isExpanded = isDropdownExpanded,
                onExpandedChange = { expanded -> viewModel.setDropdownExpanded(expanded) },
                onRegionSelected = { region -> viewModel.selectRegion(region) }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Emergency Warning Card
            EmergencyWarningCard()
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Emergency Contacts List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(emergencyContacts) { contact ->
                    EmergencyContactCard(
                        contact = contact,
                        onCallClicked = { phoneNumber ->
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:$phoneNumber")
                            }
                            context.startActivity(intent)
                        }
                    )
                }
                
                // Safety Tips Card
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    SafetyTipsCard()
                }
            }
        }
    }
}

@Composable
fun RegionSelectionDropdown(
    selectedRegion: Region,
    availableRegions: List<Region>,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onRegionSelected: (Region) -> Unit
) {
    Column {
        Text(
            text = "Select Region",
            fontSize = 16.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Show expanded list or collapsed card
        if (isExpanded) {
            // Expanded state - show all regions as cards
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(8.dp)
                ) {
                    // Header with close button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Region",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                        
                        IconButton(
                            onClick = { onExpandedChange(false) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Close",
                                tint = Color.Gray,
                                modifier = Modifier.rotate(180f)
                            )
                        }
                    }
                    
                    Divider(color = Color.Gray.copy(alpha = 0.3f))
                    
                    // Region options
                    availableRegions.forEach { region ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    println("Selected region: ${region.name}")
                                    onRegionSelected(region)
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (region.id == selectedRegion.id) 
                                    YamanCyan.copy(alpha = 0.1f) else Color.Transparent
                            )
                        ) {
                            Text(
                                text = region.name,
                                fontSize = 16.sp,
                                color = Color.Black,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    
                    // Show message if no regions
                    if (availableRegions.isEmpty()) {
                        Text(
                            text = "No regions available",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        } else {
            // Collapsed state - show selected region
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { 
                        println("Opening dropdown, available regions: ${availableRegions.size}")
                        onExpandedChange(true) 
                    },
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedRegion.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                    
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown Arrow",
                        tint = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun EmergencyWarningCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Warning",
                tint = Color(0xFFD32F2F),
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = "In case of emergency during your hike, call the appropriate number below. If possible, share your location coordinates from your phone's map app.",
                fontSize = 14.sp,
                color = Color(0xFFD32F2F),
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun EmergencyContactCard(
    contact: EmergencyContact,
    onCallClicked: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = contact.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                
                Text(
                    text = contact.number,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            
            // Call Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = YamanCyan,
                        shape = CircleShape
                    )
                    .clickable { onCallClicked(contact.number) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "Call ${contact.name}",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun SafetyTipsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Safety Tips",
                    tint = Color(0xFF7B1FA2),
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = "Safety Tip",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF7B1FA2)
                )
            }
            
            Text(
                text = "Always share your hiking route and expected return time with someone reliable. Carry a fully charged phone and portable power bank.",
                fontSize = 14.sp,
                color = Color(0xFF4A148C),
                lineHeight = 20.sp
            )
        }
    }
}
