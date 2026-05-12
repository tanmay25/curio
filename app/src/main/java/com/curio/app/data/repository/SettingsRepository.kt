package com.curio.app.data.repository

import com.curio.app.data.local.prefs.EncryptedPrefs
import com.curio.app.domain.model.AgeGroup
import com.curio.app.domain.model.AppSettings
import com.curio.app.domain.model.LlmConfig
import com.curio.app.domain.model.LlmProviderType
import com.curio.app.domain.model.Subject
import com.curio.app.domain.prompt.SocraticSystemPrompt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val prefs: EncryptedPrefs
) {
    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        val providerName = prefs.getString(EncryptedPrefs.KEY_LLM_PROVIDER, LlmProviderType.ANTHROPIC.name)
        val provider = runCatching { LlmProviderType.valueOf(providerName) }.getOrDefault(LlmProviderType.ANTHROPIC)

        val ageName = prefs.getString(EncryptedPrefs.KEY_AGE_GROUP, AgeGroup.MIDDLE.name)
        val ageGroup = runCatching { AgeGroup.valueOf(ageName) }.getOrDefault(AgeGroup.MIDDLE)

        val defaultSubjects = Subject.entries.map { it.name }.toSet()
        val enabledSubjects = prefs.getStringSet(EncryptedPrefs.KEY_ENABLED_SUBJECTS, defaultSubjects)

        val systemPrompt = prefs.getString(
            EncryptedPrefs.KEY_SYSTEM_PROMPT,
            SocraticSystemPrompt.DEFAULT
        )

        val bannedWords = prefs.getStringSet(EncryptedPrefs.KEY_BANNED_WORDS, emptySet())

        return AppSettings(
            llmConfig = LlmConfig(
                providerType = provider,
                apiKey = prefs.getString(EncryptedPrefs.KEY_API_KEY),
                modelName = prefs.getString(EncryptedPrefs.KEY_MODEL_NAME, defaultModelFor(provider)),
                baseUrl = prefs.getString(EncryptedPrefs.KEY_BASE_URL),
                temperature = prefs.getFloat(EncryptedPrefs.KEY_TEMPERATURE, 0.7f),
                maxTokens = prefs.getInt(EncryptedPrefs.KEY_MAX_TOKENS, 512),
                systemPrompt = systemPrompt
            ),
            ageGroup = ageGroup,
            enabledSubjects = enabledSubjects,
            dailyLimitMinutes = prefs.getInt(EncryptedPrefs.KEY_DAILY_LIMIT_MINUTES, 0),
            ttsSpeedRate = prefs.getFloat(EncryptedPrefs.KEY_TTS_SPEED, 0.85f),
            ttsPitch = prefs.getFloat(EncryptedPrefs.KEY_TTS_PITCH, 1.1f),
            ttsLanguage = prefs.getString(EncryptedPrefs.KEY_TTS_LANGUAGE, "en-US"),
            adminPin = prefs.getString(EncryptedPrefs.KEY_ADMIN_PIN, "123456"),
            kidsName = prefs.getString(EncryptedPrefs.KEY_KIDS_NAME),
            bannedWords = bannedWords,
            totalStars = prefs.getInt(EncryptedPrefs.KEY_TOTAL_STARS, 0),
            currentStreakDays = prefs.getInt(EncryptedPrefs.KEY_STREAK_DAYS, 0),
            lastActiveDate = prefs.getString(EncryptedPrefs.KEY_LAST_ACTIVE_DATE)
        )
    }

    fun saveSettings(settings: AppSettings) {
        with(prefs) {
            putString(EncryptedPrefs.KEY_LLM_PROVIDER, settings.llmConfig.providerType.name)
            putString(EncryptedPrefs.KEY_API_KEY, settings.llmConfig.apiKey)
            putString(EncryptedPrefs.KEY_MODEL_NAME, settings.llmConfig.modelName)
            putString(EncryptedPrefs.KEY_BASE_URL, settings.llmConfig.baseUrl)
            putFloat(EncryptedPrefs.KEY_TEMPERATURE, settings.llmConfig.temperature)
            putInt(EncryptedPrefs.KEY_MAX_TOKENS, settings.llmConfig.maxTokens)
            putString(EncryptedPrefs.KEY_SYSTEM_PROMPT, settings.llmConfig.systemPrompt)
            putString(EncryptedPrefs.KEY_AGE_GROUP, settings.ageGroup.name)
            putStringSet(EncryptedPrefs.KEY_ENABLED_SUBJECTS, settings.enabledSubjects)
            putInt(EncryptedPrefs.KEY_DAILY_LIMIT_MINUTES, settings.dailyLimitMinutes)
            putFloat(EncryptedPrefs.KEY_TTS_SPEED, settings.ttsSpeedRate)
            putFloat(EncryptedPrefs.KEY_TTS_PITCH, settings.ttsPitch)
            putString(EncryptedPrefs.KEY_TTS_LANGUAGE, settings.ttsLanguage)
            putString(EncryptedPrefs.KEY_ADMIN_PIN, settings.adminPin)
            putString(EncryptedPrefs.KEY_KIDS_NAME, settings.kidsName)
            putStringSet(EncryptedPrefs.KEY_BANNED_WORDS, settings.bannedWords)
        }
        _settings.value = settings
    }

    fun updateStars(totalStars: Int) {
        prefs.putInt(EncryptedPrefs.KEY_TOTAL_STARS, totalStars)
        _settings.value = _settings.value.copy(totalStars = totalStars)
    }

    fun updateStreak(streakDays: Int, lastActiveDate: String) {
        prefs.putInt(EncryptedPrefs.KEY_STREAK_DAYS, streakDays)
        prefs.putString(EncryptedPrefs.KEY_LAST_ACTIVE_DATE, lastActiveDate)
        _settings.value = _settings.value.copy(
            currentStreakDays = streakDays,
            lastActiveDate = lastActiveDate
        )
    }

    fun factoryReset() {
        prefs.clearAll()
        _settings.value = AppSettings()
    }

    private fun defaultModelFor(provider: LlmProviderType): String = when (provider) {
        LlmProviderType.ANTHROPIC -> "claude-sonnet-4-6"
        LlmProviderType.OPENAI -> "gpt-4o-mini"
        LlmProviderType.GEMINI -> "gemini-1.5-flash"
        LlmProviderType.OLLAMA -> "llama3"
    }
}
