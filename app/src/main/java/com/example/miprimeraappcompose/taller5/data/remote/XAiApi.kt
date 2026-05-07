package com.example.miprimeraappcompose.taller5.data.remote

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class XAiRequest(
    val model: String,
    val input: String
)

data class XAiResponse(
    val output: String? = null,
    val message: String? = null,
    val response: String? = null
)

interface XAiApi {
    @POST("v1/responses")
    suspend fun getResponse(
        @Header("Authorization") auth: String,
        @Body request: XAiRequest
    ): XAiResponse
}
