package com.example.miprimeraappcompose.taller5.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaDao {
    @Query("SELECT * FROM recetas")
    fun getAllFavoritas(): Flow<List<RecetaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReceta(receta: RecetaEntity)

    @Delete
    suspend fun deleteReceta(receta: RecetaEntity)
    
    @Query("SELECT EXISTS(SELECT 1 FROM recetas WHERE nombre = :nombre)")
    suspend fun isFavorita(nombre: String): Boolean
}
