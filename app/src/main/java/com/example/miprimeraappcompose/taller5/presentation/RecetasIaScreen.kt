package com.example.miprimeraappcompose.taller5.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.miprimeraappcompose.taller5.domain.model.Receta
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecetasIaScreen(
    viewModel: RecetasViewModel,
    onBack: () -> Unit,
    onNavigateToDetail: (Receta) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recetas Generadas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val state = uiState) {
                is RecetasUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is RecetasUiState.Success -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(state.recetas) { receta ->
                            TypewriterRecetaCard(
                                receta = receta,
                                onSave = { viewModel.toggleFavorito(receta) },
                                onClick = { onNavigateToDetail(receta) }
                            )
                        }
                    }
                }
                is RecetasUiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {}
            }
        }
    }
}

@Composable
fun TypewriterRecetaCard(
    receta: Receta,
    onSave: () -> Unit,
    onClick: () -> Unit
) {
    var displayedText by remember { mutableStateOf("") }
    val fullText = "Calorías: ${receta.calorias} kcal\n${receta.pasos.firstOrNull() ?: ""}"

    LaunchedEffect(receta) {
        displayedText = ""
        fullText.forEach { char ->
            displayedText += char
            delay(20) // Efecto typewriter
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = receta.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                FavoriteButton(onSave = onSave)
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SuggestionChip(onClick = {}, label = { Text("${receta.tiempoMinutos} min") })
                SuggestionChip(onClick = {}, label = { Text(receta.dificultad) })
            }

            Text(
                text = displayedText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun FavoriteButton(onSave: () -> Unit) {
    var isFavorite by remember { mutableStateOf(false) }
    val color by animateColorAsState(
        targetValue = if (isFavorite) Color.Red else Color.Gray,
        label = "FavoriteColor"
    )

    IconButton(onClick = {
        isFavorite = !isFavorite
        onSave()
    }) {
        Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = "Favorito",
            tint = color
        )
    }
}
