package com.example.miprimeraappcompose.taller5.domain.repository

import com.example.miprimeraappcompose.taller5.domain.model.Receta
import kotlinx.coroutines.flow.Flow

interface RecetaRepository {
    fun getFavoritas(): Flow<List<Receta>>
    suspend fun guardarFavorita(receta: Receta)
    suspend fun eliminarFavorita(receta: Receta)
    suspend fun generarRecetasConIA(ingredientes: List<String>): List<Receta>
    suspend fun esFavorita(nombre: String): Boolean
}
