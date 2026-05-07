package com.example.miprimeraappcompose.taller4.domain.usecase

import com.example.miprimeraappcompose.taller4.domain.TransaccionRepository
import javax.inject.Inject

data class ResumenFinanciero(
    val ingresos: Double,
    val gastos: Double,
    val balance: Double
)

class ObtenerResumenUseCase @Inject constructor(
    private val repository: TransaccionRepository
) {
    suspend operator fun invoke(): ResumenFinanciero {
        val ingresos = repository.getTotalPorTipo("INGRESO") ?: 0.0
        val gastos = repository.getTotalPorTipo("GASTO") ?: 0.0
        return ResumenFinanciero(
            ingresos = ingresos,
            gastos = gastos,
            balance = ingresos - gastos
        )
    }
}
