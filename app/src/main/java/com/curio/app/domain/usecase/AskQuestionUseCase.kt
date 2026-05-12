package com.curio.app.domain.usecase

import com.curio.app.data.repository.ChatRepository
import com.curio.app.domain.model.ChatMode
import com.curio.app.domain.model.Message
import com.curio.app.domain.model.MessageRole
import com.curio.app.domain.model.Subject
import javax.inject.Inject

class AskQuestionUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(
        userInput: String,
        chatMode: ChatMode = ChatMode.SOCRATIC,
        subject: Subject = Subject.OTHER
    ): Result<String> {
        val trimmed = userInput.trim()
        if (trimmed.isBlank()) return Result.failure(IllegalArgumentException("Empty input"))
        val message = Message(role = MessageRole.USER, content = trimmed)
        return chatRepository.sendMessage(message, chatMode, subject).map { it.content }
    }
}
