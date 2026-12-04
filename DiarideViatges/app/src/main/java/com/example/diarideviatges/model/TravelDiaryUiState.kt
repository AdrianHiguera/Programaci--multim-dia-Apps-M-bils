package com.example.diarideviatges.model

/**
 * Estat de la interfície d'usuari (UI State) per a l'aplicació Diari de Viatges.
 * Mantenim la immutabilitat utilitzant data class i .copy() en el ViewModel.
 */
data class TravelDiaryUiState(
    // Camps del formulari actual
    val routeName: String = "",
    val destination: String = "",
    val difficulty: Difficulty = Difficulty.FACIL,
    val estimatedBudget: String = "",
    val date: String = "",
    val isSolo: Boolean = false,
    val notes: String = "",

    // Missatges d'error de validació en temps real
    val routeNameError: String? = null,
    val destinationError: String? = null,
    val budgetError: String? = null,
    val dateError: String? = null,

    // Estat de validació global del formulari
    val isFormValid: Boolean = false,

    // Històric de rutes guardades a l'emmagatzematge intern
    val routes: List<RouteEntry> = emptyList(),

    // Ruta seleccionada actualment per a la vista de Postal / Crònica
    val selectedRoute: RouteEntry? = null,

    // Missatge d'estat o notificació temporal per a l'usuari
    val userMessage: String? = null
)
