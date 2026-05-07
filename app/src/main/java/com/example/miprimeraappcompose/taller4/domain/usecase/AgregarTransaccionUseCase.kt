package com.example.miprimeraappcompose.taller4.domain.usecase

import com.example.miprimeraappcompose.taller4.domain.TransaccionRepository
import com.example.miprimeraappcompose.taller4.domain.model.Transaccion
import javax.inject.Inject

class AgregarTransaccionUseCase @Inject constructor(
    private val repository: TransaccionRepository
) {
    suspend operator fun invoke(descripcion: String, monto: Double, tipo: String, categoria: String) {
        if (descripcion.isBlank()) throw IllegalArgumentException("La descripción no puede estar vacía")
        if (monto <= 0) throw IllegalArgumentException("El monto debe ser mayor a cero")
        
        val transaccion = Transaccion(
            descripcion = descripcion,
            monto = monto,
            tipo = tipo,
            categoria = categoria
        )
        repository.insertar(transaccion)
    }
}
