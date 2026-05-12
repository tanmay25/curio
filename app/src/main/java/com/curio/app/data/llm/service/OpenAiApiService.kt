package com.curio.app.data.llm.service

import com.curio.app.data.llm.dto.OpenAiRequest
import com.curio.app.data.llm.dto.OpenAiResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OpenAiApiService {
    @POST("v1/chat/completions")
    suspend fun sendMessage(
        @Header("Authorization") bearerToken: String,
        @Body request: OpenAiRequest
    ): OpenAiResponse
}
