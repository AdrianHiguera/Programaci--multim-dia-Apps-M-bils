package com.example.ollamachat

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Client HTTP per a l'API d'Ollama (POST /api/generate).
 *
 * - Des de l'emulador, 10.0.2.2 és l'ordinador amfitrió: http://10.0.2.2:11434
 * - Des d'un mòbil físic, canvia [BASE_URL] per http://IP_DEL_TEU_ORDINADOR:11434
 *   (mateixa xarxa wifi i Ollama engegat amb OLLAMA_HOST=0.0.0.0).
 *
 * La crida de xarxa s'executa sempre fora del fil principal, a [Dispatchers.IO].
 */
class OllamaClient(
    val baseUrl: String = BASE_URL,
    private val model: String = MODEL,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    /**
     * Envia [prompt] al model i torna el camp "response" del JSON que respon Ollama.
     * Llança una [IOException] amb un missatge comprensible si alguna cosa falla.
     */
    suspend fun generate(prompt: String): String = withContext(dispatcher) {
        val connexio = URL("${baseUrl.trimEnd('/')}/api/generate").openConnection() as HttpURLConnection
        try {
            connexio.requestMethod = "POST"
            connexio.connectTimeout = 10_000
            connexio.readTimeout = 300_000
            connexio.doOutput = true
            connexio.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connexio.setRequestProperty("Accept", "application/json")

            val cos = JSONObject()
                .put("model", model)
                .put("prompt", prompt)
                .put("stream", false)
                .toString()

            connexio.outputStream.use { sortida ->
                sortida.write(cos.toByteArray(Charsets.UTF_8))
            }

            val codi = connexio.responseCode
            val flux = if (codi in 200..299) connexio.inputStream else connexio.errorStream
            val text = flux?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (codi !in 200..299) {
                val detall = try {
                    JSONObject(text).optString("error")
                } catch (_: JSONException) {
                    ""
                }
                throw IOException(
                    if (detall.isNotBlank()) "El servidor Ollama ha retornat un error: $detall"
                    else "El servidor Ollama ha retornat l'error HTTP $codi."
                )
            }

            val resposta = try {
                JSONObject(text).optString("response")
            } catch (_: JSONException) {
                throw IOException("La resposta del servidor no és un JSON vàlid.")
            }

            if (resposta.isBlank()) {
                throw IOException("El servidor Ollama ha retornat una resposta buida.")
            }
            resposta.trim()
        } finally {
            connexio.disconnect()
        }
    }

    companion object {
        /** Adreça del servidor Ollama vista des de l'emulador d'Android. */
        const val BASE_URL = "http://10.0.2.2:11434"

        /** Model descarregat al servidor Ollama (comprova'l amb `ollama list`). */
        const val MODEL = "llama3.2:latest"
    }
}
