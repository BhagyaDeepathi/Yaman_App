package com.example.yamanapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Splash screen layout
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black), // Black background
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "WHERE BETTER JOURNEYS BEGIN",
                    color = Color(0xFF35D0BA), // Mint color
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Navigate to HomeActivity after delay
            LaunchedEffect(Unit) {
                delay(1500) // 1.5 seconds
                startActivity(Intent(this@SplashActivity, HomeActivity::class.java))
                finish()
            }
        }
    }
}
