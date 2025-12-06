package com.example.victorystreak.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.victorystreak.data.models.WordCard
import com.example.victorystreak.data.repository.LessonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class GameMode { REVIEW, EXAM, VICTORY }

data class LessonState(
    val cards: List<WordCard> = emptyList(),
    val currentIndex: Int = 0,
    val mode: GameMode = GameMode.REVIEW,
    val showTranslation: Boolean = false,
    val userAnswer: String = "",
    val correctStreak: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

class LessonViewModel(private val repository: LessonRepository) : ViewModel() {

    private val _state = MutableStateFlow(LessonState(isLoading = true))
    val state: StateFlow<LessonState> = _state.asStateFlow()
    private var examStartIndex = 0

    fun loadLesson(fileName: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val cards = repository.loadLesson(fileName)
            if (cards.isNotEmpty()) {
                _state.value = LessonState(
                    cards = cards,
                    isLoading = false,
                    mode = GameMode.REVIEW
                )
            } else {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "No se pudo cargar la lección"
                )
            }
        }
    }

    fun flipCard() {
        _state.value = _state.value.copy(showTranslation = !_state.value.showTranslation)
    }

    fun nextCard() {
        val newIndex = (_state.value.currentIndex + 1).coerceAtMost(_state.value.cards.size - 1)
        _state.value = _state.value.copy(
            currentIndex = newIndex,
            showTranslation = false,
            userAnswer = ""
        )
    }

    fun previousCard() {
        val newIndex = (_state.value.currentIndex - 1).coerceAtLeast(0)
        _state.value = _state.value.copy(
            currentIndex = newIndex,
            showTranslation = false,
            userAnswer = ""
        )
    }

    fun startExam() {
        examStartIndex = 0
        _state.value = _state.value.copy(
            mode = GameMode.EXAM,
            showTranslation = false,
            userAnswer = "",
            correctStreak = 0
        )
    }

    fun checkAnswer() {
        val currentCard = _state.value.cards[_state.value.currentIndex]
        val correct = _state.value.userAnswer.trim()
            .equals(currentCard.translation.trim(), ignoreCase = true)

        if (correct && _state.value.userAnswer.isNotEmpty()) {
            val newStreak = _state.value.correctStreak + 1

            // Si ya completó todas → victoria
            if (newStreak >= _state.value.cards.size -1 ) {
                _state.value = _state.value.copy(
                    mode = GameMode.VICTORY,
                    correctStreak = newStreak
                )
            } else {
                // Pasa automáticamente a la siguiente
                _state.value = _state.value.copy(
                    correctStreak = newStreak,
                    userAnswer = ""
                )
                nextCard()
            }
        }
    }

    fun updateAnswer(text: String) {
        _state.value = _state.value.copy(userAnswer = text)
        if (text.isNotEmpty()) {
            checkAnswer()
        }
    }
}