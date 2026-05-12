package com.curio.app.data.llm.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnthropicRequest(
    val model: String,
    @SerialName("max_tokens") val maxTokens: Int,
    val system: String,
    val messages: List<AnthropicMessage>,
    val temperature: Float = 0.7f
)

@Serializable
data class AnthropicMessage(
    val role: String,
    val content: String
)

@Serializable
data class AnthropicResponse(
    val content: List<AnthropicContent> = emptyList(),
    @SerialName("stop_reason") val stopReason: String? = null,
    val error: AnthropicErrorDetail? = null
)

@Serializable
data class AnthropicContent(
    val type: String,
    val text: String = ""
)

@Serializable
data class AnthropicErrorDetail(
    val type: String = "",
    val message: String = ""
)
