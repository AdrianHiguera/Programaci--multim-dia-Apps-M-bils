package com.example.diarideviatges.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.diarideviatges.ui.screens.FormScreen
import com.example.diarideviatges.ui.screens.HistoryScreen
import com.example.diarideviatges.ui.screens.PostalScreen
import com.example.diarideviatges.viewmodel.TravelDiaryViewModel

/**
 * Destins de navegació de l'aplicació.
 */
object NavDestinations {
    const val FORM = "form"
    const val POSTAL = "postal"
    const val HISTORY = "history"
}

/**
 * Graf de navegació principal utilitzant Navigation Compose.
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: TravelDiaryViewModel
) {
    NavHost(
        navController = navController,
        startDestination = NavDestinations.FORM
    ) {
        // Pantalla 1: Formulari de Nova Ruta
        composable(NavDestinations.FORM) {
            FormScreen(
                viewModel = viewModel,
                onNavigateToPostal = { routeId ->
                    navController.navigate("${NavDestinations.POSTAL}/$routeId")
                },
                onNavigateToHistory = {
                    navController.navigate(NavDestinations.HISTORY)
                }
            )
        }

        // Pantalla 2: Targeta Visual de Viatge i Exportació (PostalScreen)
        composable(
            route = "${NavDestinations.POSTAL}/{routeId}",
            arguments = listOf(
                navArgument("routeId") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val routeId = backStackEntry.arguments?.getString("routeId")
            PostalScreen(
                viewModel = viewModel,
                routeId = routeId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Pantalla d'Històric de Rutes Desades
        composable(NavDestinations.HISTORY) {
            HistoryScreen(
                viewModel = viewModel,
                onNavigateToPostal = { routeId ->
                    navController.navigate("${NavDestinations.POSTAL}/$routeId")
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
