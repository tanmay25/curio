package com.curio.app.data.llm

import com.curio.app.data.llm.dto.GeminiContent
import com.curio.app.data.llm.dto.GeminiGenerationConfig
import com.curio.app.data.llm.dto.GeminiPart
import com.curio.app.data.llm.dto.GeminiRequest
import com.curio.app.data.llm.dto.GeminiSystemInstruction
import com.curio.app.data.llm.service.GeminiApiService
import com.curio.app.domain.model.LlmConfig
import com.curio.app.domain.model.Message
import com.curio.app.domain.model.MessageRole
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiProvider @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json
) : LlmProvider {

    // Gemini always uses the same base URL
    private val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json; charset=UTF-8".toMediaType()))
            .build()
            .create(GeminiApiService::class.java)
    }

    override suspend fun chat(
        messages: List<Message>,
        systemPrompt: String,
        config: LlmConfig
    ): Result<String> = runCatching {
        val contents = messages
            .filter { it.role != MessageRole.SYSTEM }
            .map { msg ->
                GeminiContent(
                    role = if (msg.role == MessageRole.USER) "user" else "model",
                    parts = listOf(GeminiPart(msg.content))
                )
            }

        val response = service.generateContent(
            model = config.modelName,
            apiKey = config.apiKey,
            request = GeminiRequest(
                contents = contents,
                systemInstruction = GeminiSystemInstruction(listOf(GeminiPart(systemPrompt))),
                generationConfig = GeminiGenerationConfig(
                    temperature = config.temperature,
                    maxOutputTokens = config.maxTokens
                )
            )
        )

        response.error?.let { error("Gemini error ${it.code}: ${it.message}") }

        response.candidates?.firstOrNull()
            ?.content?.parts?.firstOrNull()?.text?.takeIf { it.isNotBlank() }
            ?: error("Empty response from Gemini")
    }.also { it.onFailure { e -> Timber.e(e, "Gemini error") } }
}
