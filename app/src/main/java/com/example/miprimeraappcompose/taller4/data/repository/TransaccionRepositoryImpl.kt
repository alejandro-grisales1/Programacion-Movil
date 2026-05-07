package com.example.miprimeraappcompose.taller4.data.repository

import com.example.miprimeraappcompose.taller4.data.TransaccionDao
import com.example.miprimeraappcompose.taller4.data.TransaccionEntity
import com.example.miprimeraappcompose.taller4.domain.TransaccionRepository
import com.example.miprimeraappcompose.taller4.domain.model.Transaccion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TransaccionRepositoryImpl @Inject constructor(
    private val dao: TransaccionDao
) : TransaccionRepository {

    override fun getAll(): Flow<List<Transaccion>> {
        return dao.getAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTotalPorTipo(tipo: String): Double? {
        return dao.getTotalPorTipo(tipo)
    }

    override suspend fun insertar(t: Transaccion) {
        dao.insertar(t.toEntity())
    }

    override suspend fun eliminar(t: Transaccion) {
        dao.eliminar(t.toEntity())
    }

    // Mappers
    private fun TransaccionEntity.toDomain() = Transaccion(
        id = id,
        descripcion = descripcion,
        monto = monto,
        tipo = tipo,
        categoria = categoria,
        fecha = fecha
    )

    private fun Transaccion.toEntity() = TransaccionEntity(
        id = id,
        descripcion = descripcion,
        monto = monto,
        tipo = tipo,
        categoria = categoria,
        fecha = fecha
    )
}
