package com.example.miprimeraappcompose.taller4.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miprimeraappcompose.taller4.domain.TransaccionRepository
import com.example.miprimeraappcompose.taller4.domain.model.Transaccion
import com.example.miprimeraappcompose.taller4.domain.usecase.AgregarTransaccionUseCase
import com.example.miprimeraappcompose.taller4.domain.usecase.ObtenerResumenUseCase
import com.example.miprimeraappcompose.taller4.domain.usecase.ResumenFinanciero
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FinanzasViewModel @Inject constructor(
    private val repository: TransaccionRepository,
    private val agregarTransaccionUseCase: AgregarTransaccionUseCase,
    private val obtenerResumenUseCase: ObtenerResumenUseCase
) : ViewModel() {

    val transacciones = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _resumen = MutableStateFlow(ResumenFinanciero(0.0, 0.0, 0.0))
    val resumen: StateFlow<ResumenFinanciero> = _resumen.asStateFlow()

    init {
        actualizarResumen()
    }

    fun actualizarResumen() {
        viewModelScope.launch {
            _resumen.value = obtenerResumenUseCase()
        }
    }

    fun agregar(desc: String, monto: Double, tipo: String, cat: String) {
        viewModelScope.launch {
            try {
                agregarTransaccionUseCase(desc, monto, tipo, cat)
                actualizarResumen()
            } catch (e: Exception) {
                // Manejar error
            }
        }
    }

    fun eliminar(t: Transaccion) {
        viewModelScope.launch {
            repository.eliminar(t)
            actualizarResumen()
        }
    }
}
