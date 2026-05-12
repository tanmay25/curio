package com.curio.app.data.repository

import com.curio.app.data.llm.AnthropicProvider
import com.curio.app.data.llm.GeminiProvider
import com.curio.app.data.llm.LlmProvider
import com.curio.app.data.llm.OllamaProvider
import com.curio.app.data.llm.OpenAiProvider
import com.curio.app.data.local.db.dao.ConversationDao
import com.curio.app.data.local.db.entity.ConversationEntity
import com.curio.app.domain.model.ChatMode
import com.curio.app.domain.model.LlmProviderType
import com.curio.app.domain.model.Message
import com.curio.app.domain.model.MessageRole
import com.curio.app.domain.model.QuizQuestion
import com.curio.app.domain.model.Subject
import com.curio.app.domain.prompt.DirectAnswerSystemPrompt
import com.curio.app.domain.prompt.QuizSystemPrompt
import com.curio.app.domain.prompt.SocraticSystemPrompt
import kotlinx.serialization.decodeFromString
import com.curio.app.domain.safety.ContentModerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val anthropicProvider: AnthropicProvider,
    private val openAiProvider: OpenAiProvider,
    private val geminiProvider: GeminiProvider,
    private val ollamaProvider: OllamaProvider,
    private val contentModerator: ContentModerator,
    private val conversationDao: ConversationDao,
    private val json: Json
) {
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private var sessionId = UUID.randomUUID().toString()
    private var sessionStartMs = System.currentTimeMillis()

    suspend fun sendMessage(
        userMessage: Message,
        chatMode: ChatMode = ChatMode.SOCRATIC,
        subject: Subject = Subject.OTHER
    ): Result<Message> {
        val withUser = _messages.value + userMessage
        _messages.value = withUser

        val settings = settingsRepository.settings.value
        val config = settings.llmConfig

        if (config.apiKey.isBlank()) {
            return Result.failure(
                IllegalStateException("Please ask a grown-up to set up Curio in the settings.")
            )
        }

        // ── Input moderation ─────────────────────────────────────────────────
        val inputCheck = contentModerator.checkInput(userMessage.content, settings)
        if (inputCheck is ContentModerator.CheckResult.Blocked) {
            val redirect = Message(role = MessageRole.ASSISTANT, content = inputCheck.redirectMessage)
            _messages.value = _messages.value + redirect
            return Result.success(redirect)
        }

        // ── Build system prompt with mode, subject focus, admin restrictions, name ─
        val basePrompt = config.systemPrompt.ifBlank {
            when (chatMode) {
                ChatMode.DIRECT -> DirectAnswerSystemPrompt.forAgeGroup(settings.ageGroup)
                ChatMode.SOCRATIC -> SocraticSystemPrompt.forAgeGroup(settings.ageGroup)
            }
        }
        val systemPrompt = basePrompt +
            SocraticSystemPrompt.subjectFocus(subject) +
            contentModerator.subjectClause(settings) +
            SocraticSystemPrompt.nameHint(settings.kidsName)

        // ── LLM call + output moderation ─────────────────────────────────────
        return getProvider(config.providerType)
            .chat(messages = withUser, systemPrompt = systemPrompt, config = config)
            .map { text ->
                val sanitized = contentModerator.sanitizeOutput(text, settings)
                val reply = Message(role = MessageRole.ASSISTANT, content = sanitized)
                _messages.value = _messages.value + reply
                reply
            }
            .onFailure { Timber.e(it, "LLM call failed") }
    }

    fun clearSession() {
        _messages.value = emptyList()
        sessionId = UUID.randomUUID().toString()
        sessionStartMs = System.currentTimeMillis()
    }

    suspend fun saveSession(
        durationSeconds: Int,
        starsEarned: Int,
        subject: Subject = Subject.OTHER
    ) {
        val snapshot = _messages.value
        if (snapshot.isEmpty()) return
        runCatching {
            conversationDao.insert(
                ConversationEntity(
                    sessionId = sessionId,
                    messagesJson = json.encodeToString(snapshot),
                    subject = subject.displayName,
                    startedAtMs = sessionStartMs,
                    durationSeconds = durationSeconds,
                    starsEarned = starsEarned
                )
            )
        }.onFailure { Timber.e(it, "Failed to save conversation") }
    }

    suspend fun generateQuiz(
        conversationMessages: List<Message>,
        subject: Subject
    ): Result<List<QuizQuestion>> {
        val settings = settingsRepository.settings.value
        val config = settings.llmConfig
        if (config.apiKey.isBlank()) {
            return Result.failure(IllegalStateException("API key not configured"))
        }
        return getProvider(config.providerType)
            .chat(
                messages = conversationMessages,
                systemPrompt = QuizSystemPrompt.build(subject),
                config = config
            )
            .mapCatching { raw -> parseQuizJson(raw) }
            .onFailure { Timber.e(it, "Quiz generation failed") }
    }

    private fun parseQuizJson(raw: String): List<QuizQuestion> {
        // Strip optional markdown code fences the LLM sometimes wraps JSON in
        val stripped = raw.trim()
            .removePrefix("```json").removePrefix("```")
            .removeSuffix("```").trim()
        // Find outermost JSON array bounds — tolerates leading/trailing prose
        val start = stripped.indexOf('[')
        val end = stripped.lastIndexOf(']')
        require(start != -1 && end > start) { "No JSON array found in quiz response" }
        val jsonArray = stripped.substring(start, end + 1)
        val questions = Json { ignoreUnknownKeys = true }
            .decodeFromString<List<QuizQuestion>>(jsonArray)
            .take(3)
        require(questions.isNotEmpty()) { "Quiz response contained no questions" }
        return questions
    }

    private fun getProvider(type: LlmProviderType): LlmProvider = when (type) {
        LlmProviderType.ANTHROPIC -> anthropicProvider
        LlmProviderType.OPENAI -> openAiProvider
        LlmProviderType.GEMINI -> geminiProvider
        LlmProviderType.OLLAMA -> ollamaProvider
    }
}
