package com.curio.app.data.llm

import com.curio.app.data.llm.dto.OpenAiMessage
import com.curio.app.data.llm.dto.OpenAiRequest
import com.curio.app.data.llm.service.OpenAiApiService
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

// Ollama exposes an OpenAI-compatible /v1/chat/completions endpoint.
@Singleton
class OllamaProvider @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json
) : LlmProvider {

    private var cachedService: OpenAiApiService? = null
    private var cachedBaseUrl: String = ""

    private fun getService(baseUrl: String): OpenAiApiService {
        val url = baseUrl.ifBlank { "http://localhost:11434/" }
        if (cachedService == null || cachedBaseUrl != url) {
            cachedService = Retrofit.Builder()
                .baseUrl(url)
                .client(okHttpClient)
                .addConverterFactory(json.asConverterFactory("application/json; charset=UTF-8".toMediaType()))
                .build()
                .create(OpenAiApiService::class.java)
            cachedBaseUrl = url
        }
        return cachedService!!
    }

    override suspend fun chat(
        messages: List<Message>,
        systemPrompt: String,
        config: LlmConfig
    ): Result<String> = runCatching {
        val service = getService(config.baseUrl)

        val apiMessages = buildList {
            add(OpenAiMessage(role = "system", content = systemPrompt))
            addAll(
                messages
                    .filter { it.role != MessageRole.SYSTEM }
                    .map { OpenAiMessage(role = if (it.role == MessageRole.USER) "user" else "assistant", content = it.content) }
            )
        }

        val response = service.sendMessage(
            bearerToken = "Bearer ollama", // Ollama ignores the auth header; send a placeholder
            request = OpenAiRequest(
                model = config.modelName,
                messages = apiMessages,
                temperature = config.temperature,
                maxTokens = config.maxTokens
            )
        )

        response.choices.firstOrNull()?.message?.content?.takeIf { it.isNotBlank() }
            ?: error("Empty response from Ollama")
    }.also { it.onFailure { e -> Timber.e(e, "Ollama error") } }
}
