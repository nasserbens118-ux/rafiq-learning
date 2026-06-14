package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.RafiqViewModel
import com.example.ui.screens.MainAppScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize AppConfig dynamically on startup
        com.example.data.AppConfig.init(this)
        // Initialize Arabic TTS narration for primary school children accessibility
        com.example.ui.components.RafiqTtsManager.init(this)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Initialize our unified Rafiq Learning ViewModel
                val viewModel: RafiqViewModel = viewModel()
                MainAppScreen(viewModel = viewModel)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        com.example.ui.components.RafiqTtsManager.shutdown()
    }
}
