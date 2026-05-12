package com.curio.app.domain.model

enum class ChatMode {
    /** Socratic mode — Curio guides the child with questions, never gives the answer directly. */
    SOCRATIC,

    /** Direct mode — Curio gives a clear, concise factual answer and may ask one follow-up. */
    DIRECT
}
