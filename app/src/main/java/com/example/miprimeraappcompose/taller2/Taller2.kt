package com.example.miprimeraappcompose.taller2

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

data class Tarea(
    val id: Long,
    val titulo: String,
    val completada: Boolean = false,
    val descripcion: String = "Sin descripción adicional."
)

@Composable
fun ListaTareasScreen(onBack: () -> Unit) {
    var listaTareas by remember { mutableStateOf(listOf<Tarea>()) }
    var mostrarDialogo by remember { mutableStateOf(false) }
    var textoNuevaTarea by remember { mutableStateOf("") }
    var textoDescripcionTarea by remember { mutableStateOf("") }
    var errorValidacion by remember { mutableStateOf(false) }

    // Estado para la navegación "Detalle" interna
    var tareaSeleccionada by remember { mutableStateOf<Tarea?>(null) }

    if (tareaSeleccionada != null) {
        // VISTA DETALLE
        PantallaDetalleTarea(
            tarea = tareaSeleccionada!!,
            onBack = { tareaSeleccionada = null }
        )
    } else {
        // VISTA LISTA
        Surface(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
                Text("Taller 02: Mi Lista", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = { mostrarDialogo = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("＋ Agregar Nueva Tarea")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier.weight(1f)) {
                    if (listaTareas.isEmpty()) {
                        Text("No hay tareas.", modifier = Modifier.align(Alignment.Center))
                    } else {
                        LazyColumn {
                            items(listaTareas, key = { it.id }) { tarea ->
                                TareaItem(
                                    tarea = tarea,
                                    onCheckedChange = { check ->
                                        listaTareas = listaTareas.map { if (it.id == tarea.id) it.copy(completada = check) else it }
                                    },
                                    onClick = { tareaSeleccionada = tarea }
                                )
                            }
                        }
                    }
                }

                Button(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Volver al Menú")
                }
            }
        }
    }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = {
                mostrarDialogo = false
                errorValidacion = false
            },
            title = { Text("Nueva Tarea") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextField(
                        value = textoNuevaTarea,
                        onValueChange = {
                            textoNuevaTarea = it
                            if (it.isNotBlank()) errorValidacion = false
                        },
                        label = { Text("Título") },
                        placeholder = { Text("¿Qué hay que hacer?") },
                        isError = errorValidacion,
                        supportingText = {
                            if (errorValidacion) Text("El título no puede estar vacío")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    TextField(
                        value = textoDescripcionTarea,
                        onValueChange = { textoDescripcionTarea = it },
                        label = { Text("Descripción") },
                        placeholder = { Text("Añade más detalles...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (textoNuevaTarea.isNotBlank()) {
                        val descripcionFinal = if (textoDescripcionTarea.isBlank()) 
                            "Sin descripción adicional." 
                        else 
                            textoDescripcionTarea
                            
                        listaTareas = listaTareas + Tarea(
                            id = System.currentTimeMillis(), 
                            titulo = textoNuevaTarea,
                            descripcion = descripcionFinal
                        )
                        textoNuevaTarea = ""
                        textoDescripcionTarea = ""
                        mostrarDialogo = false
                        errorValidacion = false
                    } else {
                        errorValidacion = true
                    }
                }) { Text("Agregar") }
            },
            dismissButton = {
                TextButton(onClick = { 
                    mostrarDialogo = false
                    textoNuevaTarea = ""
                    textoDescripcionTarea = ""
                }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun TareaItem(tarea: Tarea, onCheckedChange: (Boolean) -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).animateContentSize()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (tarea.completada) MaterialTheme.colorScheme.surface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = tarea.completada, onCheckedChange = onCheckedChange)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = tarea.titulo,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (tarea.completada) TextDecoration.LineThrough else null
            )
            Spacer(modifier = Modifier.weight(1f))
            Text("Ver >", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun PantallaDetalleTarea(tarea: Tarea, onBack: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Detalle de Tarea", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(tarea.titulo, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))

            Text("Estado:", fontWeight = FontWeight.Bold)
            Text(if (tarea.completada) "✅ Completada" else "⏳ Pendiente")

            Spacer(modifier = Modifier.height(16.dp))

            Text("Descripción:", fontWeight = FontWeight.Bold)
            Text(tarea.descripcion)

            Spacer(modifier = Modifier.weight(1f))

            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Volver a la Lista")
            }
        }
    }
}
