package com.curio.app.domain.model

data class Conversation(
    val id: Long = 0,
    val sessionId: String,
    val messages: List<Message>,
    val subject: String = "",
    val startedAtMs: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val starsEarned: Int = 0
)
