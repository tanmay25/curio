package com.curio.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class QuizQuestion(
    val question: String,
    val options: List<String>,   // always 4 items
    val correctIndex: Int        // 0–3
)
