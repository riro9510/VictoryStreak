package com.example.victorystreak.viewmodel

import androidx.lifecycle.ViewModel
import com.example.victorystreak.data.repository.Language
import com.example.victorystreak.data.repository.LessonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LanguageSelectionState(
    val languages: List<Language> = emptyList(),
    val isLoading: Boolean = true,
    val showCustomDialog: Boolean = false,
    val customJsonText: String = ""
)

class LanguageSelectionViewModel(
    private val repository: LessonRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LanguageSelectionState())
    val state: StateFlow<LanguageSelectionState> = _state.asStateFlow()

    init {
        loadLanguages()
    }

    fun loadLanguages() {
        _state.value = _state.value.copy(isLoading = true)
        val languages = repository.getAvailableLanguages()
        _state.value = _state.value.copy(
            languages = languages,
            isLoading = false
        )
    }

    fun showCustomDialog() {
        _state.value = _state.value.copy(showCustomDialog = true)
    }

    fun hideCustomDialog() {
        _state.value = _state.value.copy(showCustomDialog = false, customJsonText = "")
    }

    fun updateCustomJson(text: String) {
        _state.value = _state.value.copy(customJsonText = text)
    }
}