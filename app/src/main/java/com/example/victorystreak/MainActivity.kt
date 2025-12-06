// MainActivity.kt
package com.example.victorystreak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.victorystreak.data.repository.LessonRepository
import com.example.victorystreak.ui.screens.LanguageSelectionScreen
import com.example.victorystreak.ui.screens.LessonScreen
import com.example.victorystreak.ui.theme.VictoryStreakTheme
import com.example.victorystreak.viewmodel.LanguageSelectionViewModel
import com.example.victorystreak.viewmodel.LessonViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = LessonRepository(this)

        setContent {
            VictoryStreakTheme {
                var selectedLesson by remember { mutableStateOf<String?>(null) }

                if (selectedLesson == null) {
                    LanguageSelectionScreen(
                        viewModel = LanguageSelectionViewModel(repository),
                        onLanguageSelected = { fileName ->
                            selectedLesson = fileName
                        }
                    )
                } else {
                    val lessonViewModel = remember { LessonViewModel(repository) }
                    LessonScreen(lessonViewModel)

                    LaunchedEffect(selectedLesson) {
                        lessonViewModel.loadLesson(selectedLesson!!)
                    }
                }
            }
        }
    }
}