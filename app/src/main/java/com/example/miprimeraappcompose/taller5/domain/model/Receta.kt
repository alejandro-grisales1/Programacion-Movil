package com.example.miprimeraappcompose.taller5.domain.model

data class Receta(
    val id: Int = 0,
    val nombre: String,
    val tiempoMinutos: Int,
    val dificultad: String,
    val pasos: List<String>,
    val calorias: Int,
    val esFavorita: Boolean = false
)
