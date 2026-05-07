package com.example.miprimeraappcompose.taller3

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel,
    onBack: () -> Unit
) {
    var cityInput by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()
    val history by viewModel.history.collectAsState()

    // Determinamos los colores objetivo para el gradiente basado en la condición climática
    val targetColors = when (val state = uiState) {
        is WeatherUiState.Success -> {
            val icon = state.weather.weather[0].icon
            getWeatherColors(icon)
        }
        else -> listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
    }

    // Animación de colores de fondo para transiciones suaves
    val animatedColorTop by animateColorAsState(targetColors[0], label = "colorTop", animationSpec = tween(1000))
    val animatedColorBottom by animateColorAsState(targetColors[1], label = "colorBottom", animationSpec = tween(1000))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(animatedColorTop, animatedColorBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header con botón volver adaptado al fondo
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Atrás",
                        tint = if (uiState is WeatherUiState.Success) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "App de Clima",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (uiState is WeatherUiState.Success) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Buscador con estilo Material3 y transparencia cuando hay éxito
            OutlinedTextField(
                value = cityInput,
                onValueChange = { cityInput = it },
                placeholder = { 
                    Text(
                        "Buscar ciudad...", 
                        color = if (uiState is WeatherUiState.Success) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                    ) 
                },
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = if (uiState is WeatherUiState.Success) Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = if (uiState is WeatherUiState.Success) Color.White.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
                    focusedBorderColor = if (uiState is WeatherUiState.Success) Color.White else MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = if (uiState is WeatherUiState.Success) Color.White.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline,
                    focusedTextColor = if (uiState is WeatherUiState.Success) Color.White else MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = if (uiState is WeatherUiState.Success) Color.White else MaterialTheme.colorScheme.onSurface
                ),
                trailingIcon = {
                    IconButton(onClick = { viewModel.loadWeather(cityInput) }) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = if (uiState is WeatherUiState.Success) Color.White else MaterialTheme.colorScheme.primary
                        )
                    }
                },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Contenido Dinámico
            Box(modifier = Modifier.weight(1f)) {
                when (val state = uiState) {
                    is WeatherUiState.Idle -> {
                        HistorySection(
                            history = history,
                            onCityClick = { 
                                cityInput = it
                                viewModel.loadWeather(it)
                            },
                            onClearHistory = { viewModel.clearHistory() }
                        )
                    }
                    is WeatherUiState.Loading -> {
                        CircularProgressIndicator(
                            color = if (uiState is WeatherUiState.Success) Color.White else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    is WeatherUiState.Success -> {
                        WeatherDisplay(state.weather, onReset = { viewModel.resetToIdle() })
                    }
                    is WeatherUiState.Error -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudOff, 
                                contentDescription = null, 
                                modifier = Modifier.size(64.dp), 
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(state.message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                            Button(onClick = { viewModel.resetToIdle() }, modifier = Modifier.padding(top = 16.dp)) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherDisplay(weather: WeatherResponse, onReset: () -> Unit) {
    // Animación infinita para el ícono
    val infiniteTransition = rememberInfiniteTransition(label = "iconAnim")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = weather.name,
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            fontWeight = FontWeight.Light
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Ícono animado del tiempo usando Coil
        val iconUrl = "https://openweathermap.org/img/wn/${weather.weather[0].icon}@4x.png"
        AsyncImage(
            model = iconUrl,
            contentDescription = null,
            modifier = Modifier
                .size(180.dp)
                .scale(scale),
            contentScale = ContentScale.Fit
        )

        // Temperatura grande centrada (Destaque visual)
        Text(
            text = "${weather.main.temp.toInt()}°",
            style = TextStyle(
                fontSize = 110.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        )

        Text(
            text = weather.weather[0].description.uppercase(),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.8f),
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Humedad y viento en chips (Material3 SuggestionChip estilizados)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
        ) {
            SuggestionChip(
                onClick = {},
                label = { Text("${weather.main.humidity}% Hum", color = Color.White) },
                icon = { Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color.White.copy(alpha = 0.2f)),
                border = null,
                shape = CircleShape
            )
            SuggestionChip(
                onClick = {},
                label = { Text("${weather.wind.speed} m/s", color = Color.White) },
                icon = { Icon(Icons.Default.Air, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color.White.copy(alpha = 0.2f)),
                border = null,
                shape = CircleShape
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        TextButton(onClick = onReset, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) {
            Text("Ver historial de búsqueda")
        }
    }
}

@Composable
fun HistorySection(
    history: List<WeatherHistoryEntity>,
    onCityClick: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Recientes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (history.isNotEmpty()) {
                IconButton(onClick = onClearHistory) {
                    Icon(Icons.Default.Delete, contentDescription = "Borrar", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        if (history.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Sin historial", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                items(history) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCityClick(item.cityName) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.cityName, fontWeight = FontWeight.Bold)
                                Text(item.description, style = MaterialTheme.typography.bodySmall)
                            }
                            Text("${item.temperature.toInt()}°C", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun getWeatherColors(iconCode: String): List<Color> {
    return when {
        iconCode.endsWith("n") -> listOf(Color(0xFF311B92), Color(0xFF1A237E)) // Noche (Morado)
        iconCode.startsWith("09") || iconCode.startsWith("10") || iconCode.startsWith("11") -> 
            listOf(Color(0xFF0277BD), Color(0xFF01579B)) // Lluvia (Azul)
        iconCode.startsWith("01") || iconCode.startsWith("02") -> 
            listOf(Color(0xFFFF9800), Color(0xFFE65100)) // Soleado (Naranja)
        else -> listOf(Color(0xFF78909C), Color(0xFF455A64)) // Otros
    }
}
