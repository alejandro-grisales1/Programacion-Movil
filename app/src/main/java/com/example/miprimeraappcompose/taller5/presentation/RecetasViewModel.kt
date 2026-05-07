package com.example.miprimeraappcompose.taller5.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miprimeraappcompose.taller5.domain.model.Receta
import com.example.miprimeraappcompose.taller5.domain.repository.RecetaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class RecetasUiState {
    object Idle : RecetasUiState()
    object Loading : RecetasUiState()
    data class Success(val recetas: List<Receta>) : RecetasUiState()
    data class Error(val message: String) : RecetasUiState()
}

@HiltViewModel
class RecetasViewModel @Inject constructor(
    private val repository: RecetaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecetasUiState>(RecetasUiState.Idle)
    val uiState: StateFlow<RecetasUiState> = _uiState.asStateFlow()

    private val _favoritas = MutableStateFlow<List<Receta>>(emptyList())
    val favoritas: StateFlow<List<Receta>> = _favoritas.asStateFlow()

    private val _ingredientes = MutableStateFlow<List<String>>(emptyList())
    val ingredientes: StateFlow<List<String>> = _ingredientes.asStateFlow()

    private val _recetaSeleccionada = MutableStateFlow<Receta?>(null)
    val recetaSeleccionada: StateFlow<Receta?> = _recetaSeleccionada.asStateFlow()

    init {
        cargarFavoritas()
    }

    private fun cargarFavoritas() {
        viewModelScope.launch {
            repository.getFavoritas().collect {
                _favoritas.value = it
            }
        }
    }

    fun setIngredientes(ingredientes: List<String>) {
        _ingredientes.value = ingredientes
    }

    fun agregarIngrediente(ingrediente: String) {
        _ingredientes.value = _ingredientes.value + ingrediente
    }

    fun eliminarIngrediente(ingrediente: String) {
        _ingredientes.value = _ingredientes.value.filter { it != ingrediente }
    }

    fun generarRecetas() {
        viewModelScope.launch {
            _uiState.value = RecetasUiState.Loading
            try {
                val recetas = repository.generarRecetasConIA(_ingredientes.value)
                _uiState.value = RecetasUiState.Success(recetas)
            } catch (e: Exception) {
                _uiState.value = RecetasUiState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun toggleFavorito(receta: Receta) {
        viewModelScope.launch {
            val esFavorita = repository.esFavorita(receta.nombre)
            if (esFavorita) {
                repository.eliminarFavorita(receta)
            } else {
                repository.guardarFavorita(receta)
            }
        }
    }
    
    fun seleccionarReceta(receta: Receta) {
        _recetaSeleccionada.value = receta
    }
}
