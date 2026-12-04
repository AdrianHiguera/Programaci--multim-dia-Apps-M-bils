package com.example.diarideviatges

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.diarideviatges.ui.navigation.NavGraph
import com.example.diarideviatges.ui.theme.DiariDeViatgesTheme
import com.example.diarideviatges.viewmodel.TravelDiaryViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TravelDiaryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DiariDeViatgesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    // Carregar l'històric de rutes des de l'emmagatzematge intern al reiniciar l'aplicació
                    LaunchedEffect(Unit) {
                        viewModel.loadSavedRoutes(applicationContext)
                    }

                    NavGraph(
                        navController = navController,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
