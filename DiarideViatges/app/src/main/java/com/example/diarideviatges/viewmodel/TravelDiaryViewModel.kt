package com.example.diarideviatges.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.diarideviatges.data.InternalStorageManager
import com.example.diarideviatges.model.Difficulty
import com.example.diarideviatges.model.RouteEntry
import com.example.diarideviatges.model.TravelDiaryUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel per gestionar la lògica de negoci, validació de formulari i persistència (MVVM).
 * Mantenim l'estat reactiu utilitzant StateFlow i actualitzacions immutables amb .copy().
 */
class TravelDiaryViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TravelDiaryUiState())
    val uiState: StateFlow<TravelDiaryUiState> = _uiState.asStateFlow()

    /**
     * Inicialitza i carregar l'històric de rutes guardades a l'emmagatzematge intern privat.
     */
    fun loadSavedRoutes(context: Context) {
        val loadedRoutes = InternalStorageManager.loadRoutes(context)
        _uiState.update { currentState ->
            currentState.copy(routes = loadedRoutes)
        }
    }

    // --- Mètodes d'actualització del formulari ---

    fun onRouteNameChanged(name: String) {
        _uiState.update { currentState ->
            val newState = currentState.copy(routeName = name)
            validateForm(newState)
        }
    }

    fun onDestinationChanged(destination: String) {
        _uiState.update { currentState ->
            val newState = currentState.copy(destination = destination)
            validateForm(newState)
        }
    }

    fun onDifficultyChanged(difficulty: Difficulty) {
        _uiState.update { currentState ->
            val newState = currentState.copy(difficulty = difficulty)
            validateForm(newState)
        }
    }

    fun onBudgetChanged(budget: String) {
        _uiState.update { currentState ->
            val newState = currentState.copy(estimatedBudget = budget)
            validateForm(newState)
        }
    }

    fun onDateChanged(date: String) {
        _uiState.update { currentState ->
            val newState = currentState.copy(date = date)
            validateForm(newState)
        }
    }

    fun onIsSoloChanged(isSolo: Boolean) {
        _uiState.update { currentState ->
            val newState = currentState.copy(isSolo = isSolo)
            validateForm(newState)
        }
    }

    fun onNotesChanged(notes: String) {
        _uiState.update { currentState ->
            val newState = currentState.copy(notes = notes)
            validateForm(newState)
        }
    }

    /**
     * Valida els camps del formulari en temps real i actualitza els missatges d'error.
     */
    private fun validateForm(state: TravelDiaryUiState): TravelDiaryUiState {
        val routeNameError = if (state.routeName.isBlank()) "El nom de la ruta és obligatori" else null
        val destinationError = if (state.destination.isBlank()) "El destí és obligatori" else null

        val budgetVal = state.estimatedBudget.toDoubleOrNull()
        val budgetError = when {
            state.estimatedBudget.isBlank() -> "El pressupost és obligatori"
            budgetVal == null -> "El pressupost ha de ser un número vàlid"
            budgetVal <= 0 -> "El pressupost ha de ser superior a 0"
            else -> null
        }

        val dateError = if (state.date.isBlank()) "La data és obligatòria" else null

        val isValid = routeNameError == null &&
                destinationError == null &&
                budgetError == null &&
                dateError == null

        return state.copy(
            routeNameError = routeNameError,
            destinationError = destinationError,
            budgetError = budgetError,
            dateError = dateError,
            isFormValid = isValid
        )
    }

    /**
     * Desa la ruta actual introduïda al formulari a l'emmagatzematge intern (diari_viatges.json)
     * i reinicia els camps del formulari.
     */
    fun saveCurrentRoute(context: Context): RouteEntry? {
        val current = _uiState.value
        if (!current.isFormValid) return null

        val budgetDouble = current.estimatedBudget.toDoubleOrNull() ?: 0.0
        val newRoute = RouteEntry(
            routeName = current.routeName.trim(),
            destination = current.destination.trim(),
            difficulty = current.difficulty,
            estimatedBudget = budgetDouble,
            date = current.date,
            isSolo = current.isSolo,
            notes = current.notes.trim()
        )

        val updatedRoutes = current.routes + newRoute
        val success = InternalStorageManager.saveRoutes(context, updatedRoutes)

        if (success) {
            _uiState.update { state ->
                state.copy(
                    routes = updatedRoutes,
                    selectedRoute = newRoute,
                    // Reiniciem el formulari
                    routeName = "",
                    destination = "",
                    difficulty = Difficulty.FACIL,
                    estimatedBudget = "",
                    date = "",
                    isSolo = false,
                    notes = "",
                    routeNameError = null,
                    destinationError = null,
                    budgetError = null,
                    dateError = null,
                    isFormValid = false,
                    userMessage = "Ruta guardada correctament a l'emmagatzematge intern!"
                )
            }
            return newRoute
        } else {
            _uiState.update { it.copy(userMessage = "Error en desar la ruta.") }
            return null
        }
    }

    /**
     * Selecciona una ruta concreta per mostrar a la PostalScreen.
     */
    fun selectRouteById(id: String) {
        val route = _uiState.value.routes.find { it.id == id }
        _uiState.update { it.copy(selectedRoute = route) }
    }

    /**
     * Elimina una ruta de l'històric i actualitza el fitxer JSON intern.
     */
    fun deleteRoute(context: Context, routeId: String) {
        val updatedList = _uiState.value.routes.filterNot { it.id == routeId }
        InternalStorageManager.saveRoutes(context, updatedList)
        _uiState.update { it.copy(routes = updatedList) }
    }

    /**
     * Exporta la crònica d'una ruta a un fitxer extern triat per l'usuari mitjançant SAF.
     */
    fun exportRouteToUri(context: Context, uri: Uri, route: RouteEntry): Boolean {
        val markdownContent = InternalStorageManager.generateMarkdownChronicle(route)
        val success = InternalStorageManager.writeContentToUri(context, uri, markdownContent)
        if (success) {
            _uiState.update { it.copy(userMessage = "Crònica exportada amb èxit!") }
        } else {
            _uiState.update { it.copy(userMessage = "Error en exportar la crònica.") }
        }
        return success
    }

    /**
     * Crea un Intent d'Android ACTION_SEND per compartir el text de la crònica per WhatsApp, Correu, etc.
     */
    fun createShareIntent(route: RouteEntry): Intent {
        val content = InternalStorageManager.generateMarkdownChronicle(route)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Crònica de Viatge: ${route.routeName}")
            putExtra(Intent.EXTRA_TEXT, content)
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
