package com.example.miprimeraappcompose.taller5.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.miprimeraappcompose.taller5.domain.model.Receta

@Entity(tableName = "recetas")
data class RecetaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val tiempoMinutos: Int,
    val dificultad: String,
    val pasos: String, // Guardaremos como String separado por pipe |
    val calorias: Int
)

fun RecetaEntity.toDomain() = Receta(
    id = id,
    nombre = nombre,
    tiempoMinutos = tiempoMinutos,
    dificultad = dificultad,
    pasos = pasos.split("|"),
    calorias = calorias,
    esFavorita = true
)

fun Receta.toEntity() = RecetaEntity(
    nombre = nombre,
    tiempoMinutos = tiempoMinutos,
    dificultad = dificultad,
    pasos = pasos.joinToString("|"),
    calorias = calorias
)
