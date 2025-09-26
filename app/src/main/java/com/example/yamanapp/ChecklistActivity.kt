package com.example.yamanapp

import android.content.Intent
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yamanapp.data.ChecklistItem
import com.example.yamanapp.navigation.BottomNavItem
import com.example.yamanapp.ui.components.BottomNavBar
import com.example.yamanapp.ui.theme.YamanAppTheme
import com.example.yamanapp.ui.theme.YamanCyan
import com.example.yamanapp.viewmodel.ChecklistViewModel

class ChecklistActivity : ComponentActivity() {
    private val checklistViewModel: ChecklistViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            YamanAppTheme {
                ChecklistScreen(
                    viewModel = checklistViewModel,
                    onBackPressed = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreen(
    viewModel: ChecklistViewModel,
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val checklistItems = viewModel.checklistItems
    val newItemText by viewModel.newItemText
    val keyboardController = LocalSoftwareKeyboardController.current
    var selectedBottomNavItem by remember { mutableStateOf(BottomNavItem.Checklist.route) }
    
    val (checkedCount, totalCount) = viewModel.getProgress()
    val progressPercentage = viewModel.getProgressPercentage()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Packing Checklist",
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
                        BottomNavItem.Emergency.route -> {
                            val intent = Intent(context, EmergencyActivity::class.java)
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
            // Progress Section
            ProgressSection(
                checkedCount = checkedCount,
                totalCount = totalCount,
                progressPercentage = progressPercentage
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Add New Item Section
            AddItemSection(
                newItemText = newItemText,
                onTextChange = { viewModel.updateNewItemText(it) },
                onAddItem = { 
                    viewModel.addItem(newItemText)
                    keyboardController?.hide()
                }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Checklist Items
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(checklistItems) { item ->
                    ChecklistItemCard(
                        item = item,
                        onToggleChecked = { viewModel.toggleItemChecked(item) },
                        onDelete = { viewModel.removeItem(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressSection(
    checkedCount: Int,
    totalCount: Int,
    progressPercentage: Float
) {
    Column {
        Text(
            text = "$checkedCount of $totalCount items packed",
            fontSize = 16.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        LinearProgressIndicator(
            progress = progressPercentage,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = YamanCyan,
            trackColor = Color.Gray.copy(alpha = 0.3f)
        )
    }
}

@Composable
fun AddItemSection(
    newItemText: String,
    onTextChange: (String) -> Unit,
    onAddItem: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = newItemText,
            onValueChange = onTextChange,
            placeholder = {
                Text(
                    text = "Add new item...",
                    color = Color.Gray
                )
            },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = YamanCyan,
                unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = YamanCyan
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = { onAddItem() }
            ),
            singleLine = true
        )
        
        FloatingActionButton(
            onClick = onAddItem,
            modifier = Modifier.size(56.dp),
            containerColor = YamanCyan,
            contentColor = Color.White
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Item"
            )
        }
    }
}

@Composable
fun ChecklistItemCard(
    item: ChecklistItem,
    onToggleChecked: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isChecked) {
                YamanCyan.copy(alpha = 0.1f)
            } else {
                Color.White
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Checkbox
                if (item.isChecked) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                color = YamanCyan,
                                shape = CircleShape
                            )
                            .clickable { onToggleChecked() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_check),
                            contentDescription = "Checked",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                color = Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onToggleChecked() }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    color = Color.Gray.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Item text
                Text(
                    text = item.name,
                    fontSize = 16.sp,
                    color = if (item.isChecked) Color.Gray else Color.Black,
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Delete button
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Item",
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
