package com.curio.app.ui.kids

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.curio.app.data.local.db.dao.ConversationDao
import com.curio.app.data.repository.ChatRepository
import com.curio.app.data.repository.SettingsRepository
import com.curio.app.domain.model.ChatMode
import com.curio.app.domain.model.Message
import com.curio.app.domain.model.MessageRole
import com.curio.app.domain.model.QuizState
import com.curio.app.domain.model.Subject
import com.curio.app.domain.usecase.AskQuestionUseCase
import com.curio.app.util.ImageToTextProcessor
import android.net.Uri
import com.curio.app.sound.SoundManager
import com.curio.app.voice.SpeechRecognizerWrapper
import com.curio.app.voice.TtsWrapper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val isListening: Boolean = false,
    val isThinking: Boolean = false,
    val isSpeaking: Boolean = false,
    val errorMessage: String? = null,
    val starsThisSession: Int = 0,
    val isTimeLimitReached: Boolean = false,
    val chatMode: ChatMode = ChatMode.SOCRATIC,
    val subject: Subject = Subject.OTHER,
    val isProcessingImage: Boolean = false,
    val imageError: String? = null,
    val pendingOcrText: String? = null,
    val quizState: QuizState = QuizState.None
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val askQuestionUseCase: AskQuestionUseCase,
    private val chatRepository: ChatRepository,
    private val speechRecognizer: SpeechRecognizerWrapper,
    private val ttsWrapper: TtsWrapper,
    private val settingsRepository: SettingsRepository,
    private val conversationDao: ConversationDao,
    private val soundManager: SoundManager,
    private val imageToTextProcessor: ImageToTextProcessor,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val subject: Subject = savedStateHandle.get<String>("subject")
        ?.let { name -> Subject.entries.firstOrNull { it.name == name } }
        ?: Subject.OTHER

    private val _uiState = MutableStateFlow(ChatUiState(subject = subject))
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val sessionStartMs = System.currentTimeMillis()
    private var streakUpdatedThisSession = false
    private var quizOfferedThisSession = false

    init {
        viewModelScope.launch {
            var prevStars = 0
            chatRepository.messages.collect { messages ->
                val newStars = starsFor(messages)
                if (newStars > prevStars) soundManager.playStarEarned()
                prevStars = newStars
                _uiState.update { it.copy(messages = messages, starsThisSession = newStars) }
                checkQuizOffer(messages)
            }
        }
        viewModelScope.launch {
            ttsWrapper.isSpeaking.collect { speaking ->
                _uiState.update { it.copy(isSpeaking = speaking) }
            }
        }
        viewModelScope.launch {
            speechRecognizer.state.collect { state ->
                when (state) {
                    is SpeechRecognizerWrapper.State.Listening ->
                        _uiState.update { it.copy(isListening = true) }
                    is SpeechRecognizerWrapper.State.Result -> {
                        _uiState.update { it.copy(isListening = false) }
                        sendMessage(state.text)
                    }
                    is SpeechRecognizerWrapper.State.Error ->
                        _uiState.update { it.copy(isListening = false, errorMessage = state.userMessage) }
                    is SpeechRecognizerWrapper.State.Idle ->
                        _uiState.update { it.copy(isListening = false) }
                }
            }
        }
        viewModelScope.launch {
            settingsRepository.settings.collect { s ->
                ttsWrapper.configure(s.ttsSpeedRate, s.ttsPitch, s.ttsLanguage)
            }
        }
        viewModelScope.launch {
            checkDailyLimit()
        }
    }

    fun toggleMode() {
        _uiState.update {
            val next = if (it.chatMode == ChatMode.SOCRATIC) ChatMode.DIRECT else ChatMode.SOCRATIC
            it.copy(chatMode = next)
        }
    }

    fun processPhoto(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingImage = true, imageError = null) }
            imageToTextProcessor.process(uri).fold(
                onSuccess = { text ->
                    _uiState.update { it.copy(isProcessingImage = false, pendingOcrText = text) }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isProcessingImage = false,
                            imageError = "Hmm, I couldn't read that. Try typing your question!"
                        )
                    }
                }
            )
        }
    }

    fun consumeOcrText(): String? {
        val text = _uiState.value.pendingOcrText
        _uiState.update { it.copy(pendingOcrText = null) }
        return text
    }

    // ── Quiz ──────────────────────────────────────────────────────────────────

    fun acceptQuiz() {
        val messages = _uiState.value.messages
        viewModelScope.launch {
            _uiState.update { it.copy(quizState = QuizState.Generating) }
            chatRepository.generateQuiz(messages, subject).fold(
                onSuccess = { questions ->
                    _uiState.update { it.copy(quizState = QuizState.InProgress(questions)) }
                },
                onFailure = {
                    // Fail silently — return to chat without blocking the child
                    _uiState.update {
                        it.copy(
                            quizState = QuizState.None,
                            errorMessage = "Couldn't make a quiz right now. Let's keep chatting!"
                        )
                    }
                }
            )
        }
    }

    fun dismissQuiz() {
        _uiState.update { it.copy(quizState = QuizState.None) }
    }

    fun answerQuestion(selectedIndex: Int) {
        val state = _uiState.value.quizState as? QuizState.InProgress ?: return
        if (state.revealedAnswer) return   // already answered this question
        val isCorrect = state.questions[state.currentIndex].correctIndex == selectedIndex
        if (isCorrect) soundManager.playStarEarned() else soundManager.playBlocked()
        val newAnswers = state.selectedAnswers.toMutableList().also {
            it[state.currentIndex] = selectedIndex
        }
        _uiState.update { it.copy(quizState = state.copy(revealedAnswer = true, selectedAnswers = newAnswers)) }
    }

    fun nextQuestion() {
        val state = _uiState.value.quizState as? QuizState.InProgress ?: return
        val nextIndex = state.currentIndex + 1
        if (nextIndex >= state.questions.size) {
            // Quiz complete — tally score
            val score = state.questions.indices.count { i ->
                state.selectedAnswers[i] == state.questions[i].correctIndex
            }
            // Award one bonus star per correct answer
            if (score > 0) {
                val current = settingsRepository.settings.value.totalStars
                settingsRepository.updateStars(current + score)
            }
            soundManager.playSessionStart()   // fanfare tone
            _uiState.update { it.copy(quizState = QuizState.Results(score, state.questions.size)) }
        } else {
            _uiState.update {
                it.copy(quizState = state.copy(currentIndex = nextIndex, revealedAnswer = false))
            }
        }
    }

    fun finishQuiz() {
        _uiState.update { it.copy(quizState = QuizState.None) }
    }

    fun sendMessage(text: String) {
        if (text.isBlank() || _uiState.value.isThinking || _uiState.value.isTimeLimitReached) return

        // Update daily streak on the first real message of this session
        if (!streakUpdatedThisSession) {
            streakUpdatedThisSession = true
            updateStreak()
            soundManager.playSessionStart()
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isThinking = true, errorMessage = null) }
            askQuestionUseCase(text, _uiState.value.chatMode, subject).fold(
                onSuccess = { reply ->
                    _uiState.update { it.copy(isThinking = false) }
                    ttsWrapper.speak(reply)
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isThinking = false,
                            errorMessage = e.message ?: "Oops! Let me try again in a moment."
                        )
                    }
                }
            )
        }
    }

    /** Called from the UI (main thread). Checks mic state and delegates to SpeechRecognizer. */
    fun toggleListening() {
        if (_uiState.value.isListening) {
            speechRecognizer.stopListening()
        } else {
            ttsWrapper.stop()
            val lang = settingsRepository.settings.value.ttsLanguage
            speechRecognizer.startListening(lang)
        }
    }

    fun onMicPermissionDenied() {
        _uiState.update { it.copy(errorMessage = "Microphone permission is needed for voice input") }
    }

    fun clearSession() {
        chatRepository.clearSession()
        _uiState.update { ChatUiState() }
    }

    override fun onCleared() {
        super.onCleared()
        speechRecognizer.stopListening()
        ttsWrapper.stop()

        val stars = _uiState.value.starsThisSession
        val durationSec = ((System.currentTimeMillis() - sessionStartMs) / 1000).toInt()

        // Credit stars to the running total (synchronous StateFlow update)
        if (stars > 0) {
            val current = settingsRepository.settings.value.totalStars
            settingsRepository.updateStars(current + stars)
        }

        viewModelScope.launch {
            chatRepository.saveSession(durationSeconds = durationSec, starsEarned = stars, subject = subject)
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun checkQuizOffer(messages: List<Message>) {
        if (quizOfferedThisSession) return
        if (_uiState.value.quizState != QuizState.None) return
        val assistantReplies = messages.count { it.role == MessageRole.ASSISTANT }
        if (assistantReplies >= 5) {
            quizOfferedThisSession = true
            _uiState.update { it.copy(quizState = QuizState.Offering) }
        }
    }

    private fun updateStreak() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val today = sdf.format(Date())
        val s = settingsRepository.settings.value

        if (s.lastActiveDate == today) return  // already used today

        val newStreak = if (s.lastActiveDate.isBlank()) {
            1
        } else {
            try {
                val lastDate = sdf.parse(s.lastActiveDate)!!
                val todayDate = sdf.parse(today)!!
                val diffDays = (todayDate.time - lastDate.time) / (1000L * 60 * 60 * 24)
                if (diffDays == 1L) s.currentStreakDays + 1 else 1
            } catch (_: Exception) {
                1
            }
        }
        settingsRepository.updateStreak(newStreak, today)
    }

    /**
     * 1 star per 2 Curio replies, capped at 5.
     * Example: 1–2 replies = ⭐, 3–4 = ⭐⭐, 5–6 = ⭐⭐⭐, 7–8 = ⭐⭐⭐⭐, 9+ = ⭐⭐⭐⭐⭐
     */
    private fun starsFor(messages: List<Message>): Int {
        val replies = messages.count { it.role == MessageRole.ASSISTANT }
        return when {
            replies == 0 -> 0
            replies <= 2 -> 1
            replies <= 4 -> 2
            replies <= 6 -> 3
            replies <= 8 -> 4
            else -> 5
        }
    }

    private suspend fun checkDailyLimit() {
        val limitMinutes = settingsRepository.settings.value.dailyLimitMinutes
        if (limitMinutes <= 0) return
        val usedSeconds = conversationDao.getTodayUsageSeconds(startOfDayMs()) ?: 0
        val currentSessionSeconds = (System.currentTimeMillis() - sessionStartMs) / 1000
        val totalSeconds = usedSeconds + currentSessionSeconds
        if (totalSeconds >= limitMinutes * 60L) {
            _uiState.update { it.copy(isTimeLimitReached = true) }
        }
    }

    private fun startOfDayMs(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
