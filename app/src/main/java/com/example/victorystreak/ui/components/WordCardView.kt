// ui/components/WordCardView.kt
package com.example.victorystreak.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.victorystreak.data.models.WordCard

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun WordCardView(
    card: WordCard,
    showTranslation: Boolean = false,
    onFlip: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isFront by remember { mutableStateOf(true) }
    val rotation by animateFloatAsState(
        targetValue = if (showTranslation || !isFront) 180f else 0f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "flip"
    )

    LaunchedEffect(showTranslation) {
        isFront = !showTranslation
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .aspectRatio(1.4f)
            .pointerInput(Unit) {
                detectTapGestures { onFlip() }
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                },
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = showTranslation || !isFront,
                transitionSpec = {
                    fadeIn(tween(300)) togetherWith fadeOut(tween(300))
                },
                label = "card_content"
            ) { showingBack ->
                if (showingBack) {
                    BackSide(card)
                } else {
                    FrontSide(card)
                }
            }
        }
    }
}

@Composable
private fun FrontSide(card: WordCard) {
    CardContent(
        mainText = card.word.uppercase(),
        secondaryText = card.type,
        hintText = "Tap to flip"
    )
}

@Composable
private fun BackSide(card: WordCard) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { rotationY = 180f },
        contentAlignment = Alignment.Center
    ) {
        CardContent(
            mainText = card.translation,
            secondaryText = card.example?.let { "\"$it\"" },
            hintText = null
        )
    }
}


@Composable
private fun CardContent(
    mainText: String,
    secondaryText: String?,
    hintText: String?,
    isBack: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Texto principal: se adapta al contenido
        Text(
            text = mainText,
            fontSize = 48.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center,
            lineHeight = 56.sp, // evita que se encime
            // IMPORTANTE: permite que el texto baje de línea automáticamente
            softWrap = true,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        secondaryText?.let { text ->
            Spacer(Modifier.height(24.dp))
            Text(
                text = text,
                fontSize = 20.sp,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                lineHeight = 28.sp
            )
        }

        hintText?.let { hint ->
            Spacer(Modifier.height(32.dp))
            Text(
                text = hint,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    }

}