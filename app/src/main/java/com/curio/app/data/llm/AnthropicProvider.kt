package com.curio.app.data.llm

import com.curio.app.data.llm.dto.AnthropicMessage
import com.curio.app.data.llm.dto.AnthropicRequest
import com.curio.app.data.llm.service.AnthropicApiService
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
class AnthropicProvider @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json
) : LlmProvider {

    private var cachedService: AnthropicApiService? = null
    private var cachedBaseUrl: String = ""

    private fun getService(baseUrl: String): AnthropicApiService {
        val url = baseUrl.ifBlank { "https://api.anthropic.com/" }
        if (cachedService == null || cachedBaseUrl != url) {
            cachedService = Retrofit.Builder()
                .baseUrl(url)
                .client(okHttpClient)
                .addConverterFactory(json.asConverterFactory("application/json; charset=UTF-8".toMediaType()))
                .build()
                .create(AnthropicApiService::class.java)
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

        val apiMessages = messages
            .filter { it.role != MessageRole.SYSTEM }
            .map { AnthropicMessage(role = it.role.toAnthropicRole(), content = it.content) }

        val response = service.sendMessage(
            apiKey = config.apiKey,
            request = AnthropicRequest(
                model = config.modelName,
                maxTokens = config.maxTokens,
                system = systemPrompt,
                messages = apiMessages,
                temperature = config.temperature
            )
        )

        response.content.firstOrNull { it.type == "text" }?.text?.takeIf { it.isNotBlank() }
            ?: error("Empty response from Anthropic")
    }.also { it.onFailure { e -> Timber.e(e, "Anthropic error") } }

    private fun MessageRole.toAnthropicRole(): String = when (this) {
        MessageRole.USER -> "user"
        MessageRole.ASSISTANT -> "assistant"
        MessageRole.SYSTEM -> "user"
    }
}
