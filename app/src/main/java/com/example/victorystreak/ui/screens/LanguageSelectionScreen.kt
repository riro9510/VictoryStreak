// ui/screens/LanguageSelectionScreen.kt
package com.example.victorystreak.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.victorystreak.viewmodel.LanguageSelectionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelectionScreen(
    viewModel: LanguageSelectionViewModel,
    onLanguageSelected: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Victory Streak", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.languages.isEmpty()) {
                Text("No se encontraron lecciones", modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.languages) { language ->
                        Card(
                            onClick = { onLanguageSelected(language.fileName) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,  // Globo terráqueo perfecto
                                    contentDescription = "Idioma",
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    text = language.displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    /*item {
                        OutlinedButton(
                            onClick = { viewModel.showCustomDialog() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cargar mi propio JSON")
                        }
                    }*/
                }
            }
        }
    }

   /* if (state.showCustomDialog) {
        CustomJsonDialog(
            currentText = state.customJsonText,
            onTextChange = { viewModel.updateCustomJson(it) },
            onDismiss = { viewModel.hideCustomDialog() },
            onConfirm = {
                // Aquí podrías guardar el JSON o pasarlo directamente
                // Por ahora solo cerramos (puedes extenderlo)
                viewModel.hideCustomDialog()
            }
        )
    }*/
}

/*@Composable
fun CustomJsonDialog(
    currentText: String,
    onTextChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Pega tu JSON personalizado", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = currentText,
                    onValueChange = onTextChange,
                    placeholder = { Text("""[{"id":1,"word":"Hello","translation":"Hola"}]""") },
                    modifier = Modifier.height(200.dp),
                    maxLines = 10
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Button(onClick = onConfirm) { Text("Cargar") }
                }
            }
        }
    }
}*/