package com.example.alabugachat.network

import retrofit2.http.GET

data class ModelsResponseDto(
    val models: List<String>
)

interface ModelsApi {
    @GET("models/names")
    suspend fun getModels(): ModelsResponseDto
}
