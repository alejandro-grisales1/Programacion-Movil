package com.example.miprimeraappcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.miprimeraappcompose.taller1.Taller1App
import com.example.miprimeraappcompose.taller2.ListaTareasScreen
import com.example.miprimeraappcompose.taller3.*
import com.example.miprimeraappcompose.taller4.presentation.FinanzasScreen
import com.example.miprimeraappcompose.taller4.presentation.FinanzasViewModel
import com.example.miprimeraappcompose.taller5.navigation.Taller5NavGraph
import com.example.miprimeraappcompose.ui.theme.MiPrimeraAppComposeTheme
import dagger.hilt.android.AndroidEntryPoint

sealed class Pantalla {
    object Menu : Pantalla()
    object Taller1 : Pantalla()
    object Taller2 : Pantalla()
    object Taller3 : Pantalla()
    object Taller4 : Pantalla()
    object Taller5 : Pantalla()
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiPrimeraAppComposeTheme {
                var pantallaActual by remember { mutableStateOf<Pantalla>(Pantalla.Menu) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
                        when (pantallaActual) {
                            is Pantalla.Menu -> MenuPrincipal(
                                onNavigate = { pantallaActual = it }
                            )
                            is Pantalla.Taller1 -> Taller1App(
                                nombre = "Alejandro",
                                onBack = { pantallaActual = Pantalla.Menu }
                            )
                            is Pantalla.Taller2 -> ListaTareasScreen(
                                onBack = { pantallaActual = Pantalla.Menu }
                            )
                            is Pantalla.Taller3 -> {
                                val context = LocalContext.current
                                val database = remember { WeatherDatabase.getDatabase(context) }
                                val api = remember { WeatherApi.create() }
                                val repository = remember { WeatherRepository(api, database.weatherDao()) }
                                val weatherViewModel: WeatherViewModel = viewModel(
                                    factory = WeatherViewModelFactory(repository)
                                )
                                WeatherScreen(
                                    viewModel = weatherViewModel,
                                    onBack = { pantallaActual = Pantalla.Menu }
                                )
                            }
                            is Pantalla.Taller4 -> {
                                val finanzasViewModel: FinanzasViewModel = hiltViewModel()
                                FinanzasScreen(
                                    viewModel = finanzasViewModel,
                                    onBack = { pantallaActual = Pantalla.Menu }
                                )
                            }
                            is Pantalla.Taller5 -> {
                                Taller5NavGraph(onBackToMenu = { pantallaActual = Pantalla.Menu })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MenuPrincipal(onNavigate: (Pantalla) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Mis Talleres",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Button(
            onClick = { onNavigate(Pantalla.Taller1) },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Text("1. Taller #1 (Presentación)")
        }

        Button(
            onClick = { onNavigate(Pantalla.Taller2) },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Text("2. Taller #2 (Lista de Tareas)")
        }

        Button(
            onClick = { onNavigate(Pantalla.Taller3) },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Text("3. Taller #3 (App de Clima REST)")
        }

        Button(
            onClick = { onNavigate(Pantalla.Taller4) },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Text("4. Taller #4 (Finanzas Hilt/Room)")
        }

        Button(
            onClick = { onNavigate(Pantalla.Taller5) },
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Text("5. Taller #5 (IA Recetas)")
        }
    }
}
