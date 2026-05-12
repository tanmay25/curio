package com.curio.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class MessageRole { USER, ASSISTANT, SYSTEM }

@Serializable
data class Message(
    val role: MessageRole,
    val content: String,
    val timestampMs: Long = System.currentTimeMillis()
)
