// data/repository/LessonRepository.kt (actualizado)
package com.example.victorystreak.data.repository

import android.content.Context
import com.example.victorystreak.data.models.WordCard
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.io.IOException

data class Language(
    val fileName: String,
    val displayName: String,
    val flagEmoji: String? = null
)

class LessonRepository(private val context: Context) {
    private val moshi = Moshi.Builder().build()
    private val listType = Types.newParameterizedType(List::class.java, WordCard::class.java)
    private val adapter = moshi.adapter<List<WordCard>>(listType)

    // Detecta automáticamente todos los JSONs en assets/lessons/
    fun getAvailableLanguages(): List<Language> {
        return try {
            val files = context.assets.list("lessons") ?: emptyArray()
            files.filter { it.endsWith(".json") }
                .map { fileName ->
                    val cleanName = fileName.removeSuffix(".json").replace("_", " ")
                        .replace("lesson", "")
                        .trim()
                        .split(" ")
                        .joinToString(" ") { it.capitalize() }

                    val displayName = when {
                        fileName.contains("spanish") -> "Spanish"
                        fileName.contains("french") -> "French"
                        fileName.contains("german") -> "Germany"
                        fileName.contains("italian") -> "Italian"
                        fileName.contains("japanese") -> "Japanese"
                        else -> cleanName
                    }

                    Language(
                        fileName = fileName,
                        displayName = displayName,
                        flagEmoji = when {
                            fileName.contains("spanish") -> "Spain Flag"
                            fileName.contains("french") -> "France Flag"
                            fileName.contains("german") -> "Germany Flag"
                            fileName.contains("italian") -> "Italy Flag"
                            fileName.contains("japanese") -> "Japan Flag"
                            else -> null
                        }
                    )
                }
                .sortedBy { it.displayName }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun loadLesson(fileName: String): List<WordCard> {
        return try {
            val json = context.assets.open("lessons/$fileName")
                .bufferedReader().use { it.readText() }
            adapter.fromJson(json) ?: emptyList()
        } catch (e: IOException) {
            e.printStackTrace()
            emptyList()
        }
    }
}