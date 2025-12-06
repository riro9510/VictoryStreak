// ui/screens/LessonScreen.kt
package com.example.victorystreak.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.victorystreak.ui.components.WordCardView
import com.example.victorystreak.viewmodel.GameMode
import com.example.victorystreak.viewmodel.LessonViewModel
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit

@Composable
fun LessonScreen(viewModel: LessonViewModel) {
    val state by viewModel.state.collectAsState()
    val focusManager = LocalFocusManager.current

    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (state.error != null) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            Text("Error: ${state.error}", color = MaterialTheme.colorScheme.error)
        }
        return
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            when (state.mode) {
                GameMode.REVIEW -> {
                    ReviewMode(
                        state = state,
                        onFlip = { viewModel.flipCard() },
                        onNext = { viewModel.nextCard() },
                        onPrevious = { viewModel.previousCard() },
                        onStartExam = { viewModel.startExam() }
                    )
                }
                GameMode.EXAM -> {
                    ExamMode(
                        state = state,
                        onAnswerChange = { viewModel.updateAnswer(it) },
                        onNext = { viewModel.nextCard() },
                        onPrevious = { viewModel.previousCard() }
                    )
                }
                GameMode.VICTORY -> {
                    VictoryScreen(streak = state.correctStreak)
                }
            }
        }

        // Confetti cuando ganas
        if (state.mode == GameMode.VICTORY) {
            KonfettiView(
                modifier = Modifier.fillMaxSize(),
                parties = listOf(
                    Party(
                        speed = 0f,
                        maxSpeed = 30f,
                        damping = 0.9f,
                        spread = 360,
                        emitter = Emitter(duration = 3, TimeUnit.SECONDS).max(300)
                    )
                )
            )
        }
    }
}

@Composable
fun ReviewMode(
    state: com.example.victorystreak.viewmodel.LessonState,
    onFlip: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onStartExam: () -> Unit
) {
    val card = state.cards[state.currentIndex]

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tarjeta centrada verticalmente
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WordCardView(
                card = card,
                showTranslation = state.showTranslation,
                onFlip = onFlip,
                modifier = Modifier.padding(24.dp)
            )
        }

        // Botones de navegación
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(onClick = onPrevious, enabled = state.currentIndex > 0) {
                Text("<")
            }

            Button(onClick = onNext, enabled = state.currentIndex < state.cards.size - 1) {
                Text(">")
            }
        }

        // Botón para examen
        Button(
            onClick = onStartExam,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 16.dp)
        ) {
            Text("Examn Mode", fontSize = 18.sp)
        }
    }
}

@Composable
fun ExamMode(
    state: com.example.victorystreak.viewmodel.LessonState,
    onAnswerChange: (String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val card = state.cards[state.currentIndex]
    val userInput = state.userAnswer.trim()
    val correctAnswer = card.translation.trim()
    val isCorrect = userInput.equals(correctAnswer, ignoreCase = true)
    val hasAnswered = userInput.isNotEmpty()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Streak
        Text(
            text = "Streak: ${state.correctStreak}",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 40.dp)
        )

        // Palabra principal + feedback
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        !hasAnswered -> MaterialTheme.colorScheme.primaryContainer
                        isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.errorContainer
                    }
                )
            ) {
                Box(modifier = Modifier.padding(48.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = card.word,
                        fontSize = 56.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            OutlinedTextField(
                value = state.userAnswer,
                onValueChange = onAnswerChange,
                label = { Text("Write in English") },
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(horizontal = 24.dp),
                singleLine = true,
                enabled = !isCorrect, // bloquea después de acertar
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            )

            // Feedback inmediato
            AnimatedVisibility(visible = hasAnswered) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Icon(
                        imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Error,
                        contentDescription = null,
                        tint = if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = if (isCorrect) "Perfect!" else "Try again",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onPrevious,
                enabled = state.currentIndex > 0
            ) {
                Text("Back", fontSize = 18.sp)
            }

            Button(
                onClick = onNext,
                enabled = state.currentIndex < state.cards.size - 1 || isCorrect
            ) {
                Text("Next", fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun VictoryScreen(streak: Int) {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("#1", fontSize = 120.sp, fontWeight = FontWeight.ExtraBold)
            Text("¡VICTORY STREAK!", fontSize = 40.sp, fontWeight = FontWeight.Bold)
            Text("$streak in a row", fontSize = 28.sp)
        }
    }
}