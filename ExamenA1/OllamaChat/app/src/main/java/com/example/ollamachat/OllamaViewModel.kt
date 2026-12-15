package com.example.ollamachat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Un parell pregunta/resposta ja resolt, per a l'historial. */
data class Intercanvi(
    val pregunta: String,
    val resposta: String,
)

/** Estat únic de la pantalla. La UI només llegeix aquest objecte i el pinta. */
data class UiState(
    val pregunta: String = "",
    val resposta: String = "",
    val carregant: Boolean = false,
    val error: String? = null,
    val historial: List<Intercanvi> = emptyList(),
)

class OllamaViewModel(
    private val client: OllamaClient = OllamaClient(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    /** Es crida cada vegada que l'usuari escriu al camp de text. */
    fun canviarPregunta(novaPregunta: String) {
        _uiState.update { it.copy(pregunta = novaPregunta) }
    }

    /**
     * L'usuari ha denegat el permís de xarxa local (necessari a Android 17+):
     * ho mostrem com un error més de la pantalla en lloc de deixar l'app penjada.
     */
    fun informarPermisDenegat() {
        _uiState.update {
            it.copy(
                carregant = false,
                resposta = "",
                error = "Cal concedir el permís «Dispositius propers» perquè l'app pugui " +
                    "connectar amb Ollama a la xarxa local. Pots activar-lo a " +
                    "Configuració > Aplicacions > OllamaChat > Permisos.",
            )
        }
    }

    /** Envia la pregunta al servidor Ollama i actualitza l'estat amb la resposta o l'error. */
    fun preguntar() {
        val estat = _uiState.value
        val pregunta = estat.pregunta.trim()
        if (pregunta.isEmpty() || estat.carregant) return

        _uiState.update { it.copy(carregant = true, resposta = "", error = null) }

        viewModelScope.launch {
            try {
                val resposta = client.generate(pregunta)
                _uiState.update {
                    it.copy(
                        carregant = false,
                        resposta = resposta,
                        error = null,
                        historial = listOf(Intercanvi(pregunta, resposta)) + it.historial,
                    )
                }
            } catch (e: CancellationException) {
                // No empassem la cancel·lació de la corrutina.
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        carregant = false,
                        resposta = "",
                        error = missatgeError(e),
                    )
                }
            }
        }
    }

    private fun missatgeError(e: Exception): String = when (e) {
        is SocketTimeoutException ->
            "Temps d'espera esgotat: el servidor Ollama ha trigat massa a respondre."

        is ConnectException, is UnknownHostException ->
            "No s'ha pogut connectar amb el servidor Ollama (${client.baseUrl}). " +
                "Comprova que està engegat i que l'adreça és correcta."

        is IOException ->
            e.message ?: "Error de connexió amb el servidor Ollama."

        else ->
            "Error inesperat: ${e.message ?: e.javaClass.simpleName}"
    }
}
