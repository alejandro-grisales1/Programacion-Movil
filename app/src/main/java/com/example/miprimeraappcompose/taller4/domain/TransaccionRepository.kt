package com.example.miprimeraappcompose.taller4.domain

import com.example.miprimeraappcompose.taller4.domain.model.Transaccion
import kotlinx.coroutines.flow.Flow

interface TransaccionRepository {
    fun getAll(): Flow<List<Transaccion>>
    suspend fun getTotalPorTipo(tipo: String): Double?
    suspend fun insertar(t: Transaccion)
    suspend fun eliminar(t: Transaccion)
}
