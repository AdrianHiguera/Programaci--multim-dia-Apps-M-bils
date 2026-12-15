package com.example.ollamachat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ollamachat.ui.PantallaPregunta
import com.example.ollamachat.ui.theme.OllamaChatTheme

class MainActivity : ComponentActivity() {

    // El ViewModel sobreviu als canvis de configuració (p. ex. girar la pantalla).
    private val viewModel: OllamaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OllamaChatTheme {
                PantallaPregunta(viewModel)
            }
        }
    }
}
