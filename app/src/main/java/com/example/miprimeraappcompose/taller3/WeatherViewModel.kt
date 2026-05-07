package com.example.miprimeraappcompose.taller3

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val uiState: StateFlow<WeatherUiState> = _uiState

    val history: StateFlow<List<WeatherHistoryEntity>> = repository.getHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val apiKey = "E0f8912045abb0525e5556b06a77ccfa"

    fun loadWeather(city: String) {
        if (city.isBlank()) {
            _uiState.value = WeatherUiState.Error("Por favor, ingresa una ciudad")
            return
        }

        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            try {
                val response = repository.getWeather(city, apiKey)
                _uiState.value = WeatherUiState.Success(response)
                repository.saveToHistory(response)
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error("Error: ${e.localizedMessage ?: "No se pudo obtener el clima"}")
            }
        }
    }

    fun resetToIdle() {
        _uiState.value = WeatherUiState.Idle
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}

class WeatherViewModelFactory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WeatherViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
