package com.example.miprimeraappcompose.taller4.domain.model

data class Transaccion(
    val id: Int = 0,
    val descripcion: String,
    val monto: Double,
    val tipo: String, // "INGRESO" | "GASTO"
    val categoria: String,
    val fecha: Long = System.currentTimeMillis()
)
