package com.example.miprimeraappcompose.taller5.data.repository

import com.example.miprimeraappcompose.taller5.data.local.RecetaDao
import com.example.miprimeraappcompose.taller5.data.local.toDomain
import com.example.miprimeraappcompose.taller5.data.local.toEntity
import com.example.miprimeraappcompose.taller5.data.remote.GroqApi
import com.example.miprimeraappcompose.taller5.data.remote.GroqMessage
import com.example.miprimeraappcompose.taller5.data.remote.GroqRequest
import com.example.miprimeraappcompose.taller5.domain.model.Receta
import com.example.miprimeraappcompose.taller5.domain.repository.RecetaRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RecetaRepositoryImpl @Inject constructor(
    private val dao: RecetaDao,
    private val groqApi: GroqApi
) : RecetaRepository {

    override fun getFavoritas(): Flow<List<Receta>> =
        dao.getAllFavoritas().map { entities -> entities.map { it.toDomain() } }

    override suspend fun guardarFavorita(receta: Receta) {
        dao.insertReceta(receta.toEntity())
    }

    override suspend fun eliminarFavorita(receta: Receta) {
        dao.deleteReceta(receta.toEntity())
    }

    override suspend fun esFavorita(nombre: String): Boolean = dao.isFavorita(nombre)

    override suspend fun generarRecetasConIA(ingredientes: List<String>): List<Receta> {
        val prompt = """
            Genera 3 recetas creativas usando estos ingredientes: ${ingredientes.joinToString()}.
            Responde ÚNICAMENTE con un JSON array con este formato:
            [
              {
                "nombre": "Nombre de la receta",
                "tiempoMinutos": 30,
                "dificultad": "Media",
                "pasos": ["Paso 1", "Paso 2"],
                "calorias": 450
              }
            ]
        """.trimIndent()

        return try {
            val response = groqApi.getCompletion(
                auth = "Bearer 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",
                request = GroqRequest(
                    model = "llama-3.1-8b-instant",
                    messages = listOf(
                        GroqMessage(role = "user", content = prompt)
                    )
                )
            )
            
            val content = response.choices.firstOrNull()?.message?.content ?: ""
            val jsonString = content.replace("```json", "").replace("```", "").trim()

            val type = object : TypeToken<List<Receta>>() {}.type
            Gson().fromJson(jsonString, type)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
