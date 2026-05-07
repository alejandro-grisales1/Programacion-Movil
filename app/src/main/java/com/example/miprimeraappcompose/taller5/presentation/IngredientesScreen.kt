package com.example.miprimeraappcompose.taller5.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngredientesScreen(
    viewModel: RecetasViewModel,
    onBack: () -> Unit,
    onNavigateToGenerating: () -> Unit
) {
    val ingredientes by viewModel.ingredientes.collectAsState()
    var nuevoIngrediente by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ingredientes Detectados") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = nuevoIngrediente,
                    onValueChange = { nuevoIngrediente = it },
                    label = { Text("Agregar ingrediente") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    if (nuevoIngrediente.isNotBlank()) {
                        viewModel.agregarIngrediente(nuevoIngrediente)
                        nuevoIngrediente = ""
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(ingredientes) { ingrediente ->
                    ListItem(
                        headlineContent = { Text(ingrediente) },
                        trailingContent = {
                            IconButton(onClick = { viewModel.eliminarIngrediente(ingrediente) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                            }
                        }
                    )
                }
            }

            Button(
                onClick = {
                    viewModel.generarRecetas()
                    onNavigateToGenerating()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = ingredientes.isNotEmpty()
            ) {
                Text("Generar Recetas con IA")
            }
        }
    }
}
