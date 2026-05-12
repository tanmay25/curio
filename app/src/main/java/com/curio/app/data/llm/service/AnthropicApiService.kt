package com.curio.app.data.llm.service

import com.curio.app.data.llm.dto.AnthropicRequest
import com.curio.app.data.llm.dto.AnthropicResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST

interface AnthropicApiService {
    @POST("v1/messages")
    @Headers("anthropic-version: 2023-06-01")
    suspend fun sendMessage(
        @Header("x-api-key") apiKey: String,
        @Body request: AnthropicRequest
    ): AnthropicResponse
}
