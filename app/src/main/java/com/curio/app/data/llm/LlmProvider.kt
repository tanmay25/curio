package com.curio.app.data.llm

import com.curio.app.domain.model.LlmConfig
import com.curio.app.domain.model.Message

interface LlmProvider {
    suspend fun chat(
        messages: List<Message>,
        systemPrompt: String,
        config: LlmConfig
    ): Result<String>
}
