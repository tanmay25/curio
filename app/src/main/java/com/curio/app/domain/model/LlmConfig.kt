package com.curio.app.domain.model

enum class LlmProviderType {
    ANTHROPIC,
    OPENAI,
    GEMINI,
    OLLAMA
}

data class LlmConfig(
    val providerType: LlmProviderType = LlmProviderType.ANTHROPIC,
    val apiKey: String = "",
    val modelName: String = "claude-sonnet-4-6",
    val baseUrl: String = "",
    val temperature: Float = 0.7f,
    val maxTokens: Int = 512,
    val systemPrompt: String = ""
)
