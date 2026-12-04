package com.example.diarideviatges.data

import android.content.Context
import android.net.Uri
import com.example.diarideviatges.model.RouteEntry
import com.example.diarideviatges.model.toJsonArray
import com.example.diarideviatges.model.toRouteEntryList
import org.json.JSONArray
import java.io.File
import java.util.Locale

/**
 * Gestor d'emmagatzematge intern i extern de l'aplicació.
 * - Emmagatzematge intern (filesDir): Fitxer JSON privat persistent 'diari_viatges.json'.
 * - Emmagatzematge extern (Storage Access Framework / SAF): Exportació a fitxers .md / .txt.
 */
object InternalStorageManager {

    private const val FILE_NAME = "diari_viatges.json"

    /**
     * Desa la llista completa de rutes a l'emmagatzematge intern privat (context.filesDir).
     */
    fun saveRoutes(context: Context, routes: List<RouteEntry>): Boolean {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            val jsonArray = routes.toJsonArray()
            file.writeText(jsonArray.toString(2))
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Carrega l'històric de rutes des de l'emmagatzematge intern privat (context.filesDir).
     */
    fun loadRoutes(context: Context): List<RouteEntry> {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return emptyList()

        return try {
            val content = file.readText()
            if (content.isBlank()) return emptyList()
            val jsonArray = JSONArray(content)
            jsonArray.toRouteEntryList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * Genera el text formatat en Markdown/Text plano de la crònica de la ruta.
     */
    fun generateMarkdownChronicle(route: RouteEntry): String {
        val soloStatus = if (route.isSolo) "Ruta realitzada en solitari 🧭" else "Ruta realitzada en grup / acompanyat 👥"
        val notesText = if (route.notes.isBlank()) "Sense notes addicionals." else route.notes

        return """
            # 🗺️ CRÒNICA DE RUTA: ${route.routeName}
            
            **📍 Destí:** ${route.destination}
            **📅 Data:** ${route.date}
            **⚡ Dificultat:** ${route.difficulty.displayName}
            **💰 Pressupost Estimat:** ${String.format(Locale.getDefault(), "%.2f", route.estimatedBudget)} €
            **👤 Modalitat:** $soloStatus
            
            ---
            
            ## 📝 Relat de l'Experiència & Notes
            $notesText
            
            ---
            *Generat automàticament des de l'aplicació Diari de Viatges*
        """.trimIndent()
    }

    /**
     * Escriu el contingut de la crònica a un fitxer seleccionat per l'usuari mitjançant SAF (Storage Access Framework).
     */
    fun writeContentToUri(context: Context, uri: Uri, content: String): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(content.toByteArray(Charsets.UTF_8))
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
