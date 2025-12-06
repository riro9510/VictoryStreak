package com.example.victorystreak.data.models

// WordCard.kt
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WordCard(
    val id: Int,
    val word: String,
    val translation: String,
    val example: String? = null,
    val type: String? = null
)