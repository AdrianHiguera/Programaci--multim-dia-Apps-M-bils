package com.example.diarideviatges.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Nivell de dificultat de la ruta.
 */
enum class Difficulty(val displayName: String) {
    FACIL("Fàcil"),
    MODERADA("Moderada"),
    EXIGENT("Exigent");

    companion object {
        fun fromString(value: String): Difficulty {
            return entries.find { it.displayName.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true) }
                ?: FACIL
        }
    }
}

/**
 * Data class immutable que representa una ruta enregistrada al diari de viatges.
 */
data class RouteEntry(
    val id: String = UUID.randomUUID().toString(),
    val routeName: String,
    val destination: String,
    val difficulty: Difficulty,
    val estimatedBudget: Double,
    val date: String,
    val isSolo: Boolean,
    val notes: String
) {
    /**
     * Converteix l'objecte RouteEntry a JSONObject per a la serielització interna.
     */
    fun toJson(): JSONObject {
        val json = JSONObject()
        json.put("id", id)
        json.put("routeName", routeName)
        json.put("destination", destination)
        json.put("difficulty", difficulty.name)
        json.put("estimatedBudget", estimatedBudget)
        json.put("date", date)
        json.put("isSolo", isSolo)
        json.put("notes", notes)
        return json
    }

    companion object {
        /**
         * Crea un objecte RouteEntry des d'un JSONObject.
         */
        fun fromJson(json: JSONObject): RouteEntry {
            val difficultyStr = json.optString("difficulty", "FACIL")
            val diff = Difficulty.fromString(difficultyStr)
            return RouteEntry(
                id = json.optString("id", UUID.randomUUID().toString()),
                routeName = json.optString("routeName", ""),
                destination = json.optString("destination", ""),
                difficulty = diff,
                estimatedBudget = json.optDouble("estimatedBudget", 0.0),
                date = json.optString("date", ""),
                isSolo = json.optBoolean("isSolo", false),
                notes = json.optString("notes", "")
            )
        }
    }
}

/**
 * Funció d'extensió per convertir una llista de RouteEntry a JSONArray.
 */
fun List<RouteEntry>.toJsonArray(): JSONArray {
    val array = JSONArray()
    for (entry in this) {
        array.put(entry.toJson())
    }
    return array
}

/**
 * Funció d'extensió per convertir un JSONArray a llista de RouteEntry.
 */
fun JSONArray.toRouteEntryList(): List<RouteEntry> {
    val list = mutableListOf<RouteEntry>()
    for (i in 0 until length()) {
        val obj = getJSONObject(i)
        list.add(RouteEntry.fromJson(obj))
    }
    return list
}
