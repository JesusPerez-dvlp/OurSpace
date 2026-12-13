package com.example.ourspace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ourspace.ui.navigation.OurSpaceApp
import com.example.ourspace.ui.theme.OurSpaceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OurSpaceTheme {
                OurSpaceApp()
            }
        }
    }
}