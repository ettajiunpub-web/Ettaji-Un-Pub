package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ai.AiMediaService
import com.example.ui.screens.GalleryMainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.util.configureAppCheck
import com.example.viewmodel.GalleryViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: GalleryViewModel by viewModels()
    private val aiService by lazy { AiMediaService() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        // Enable edge-to-edge
        enableEdgeToEdge()

        // STEP 2: Initialize UI
        setContent {
            MyApplicationTheme {
                GalleryMainScreen(
                    viewModel = viewModel,
                    aiService = aiService
                )
            }
        }
    }
}
