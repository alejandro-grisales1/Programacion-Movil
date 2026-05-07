package com.example.miprimeraappcompose.taller5.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.miprimeraappcompose.taller5.domain.model.Receta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioRecetasScreen(
    viewModel: RecetasViewModel,
    onBackToMenu: () -> Unit,
    onNavigateToCamera: () -> Unit,
    onNavigateToDetail: (Receta) -> Unit
) {
    val favoritas by viewModel.favoritas.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Recetas Favoritas") },
                navigationIcon = {
                    IconButton(onClick = onBackToMenu) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver al Menú")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCamera) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Detectar Ingredientes")
            }
        }
    ) { padding ->
        if (favoritas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No tienes recetas guardadas.")
                    Text("¡Escanea ingredientes para empezar!")
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(padding)
            ) {
                items(favoritas) { receta ->
                    RecetaCard(receta = receta, onClick = { onNavigateToDetail(receta) })
                }
            }
        }
    }
}

@Composable
fun RecetaCard(receta: Receta, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = receta.nombre, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(text = "${receta.tiempoMinutos} min • ${receta.dificultad}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
