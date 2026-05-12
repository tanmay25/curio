package com.curio.app.data.local.prefs

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EncryptedPrefs @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    // commit() is used instead of apply() — EncryptedSharedPreferences has known async-flush
    // quirks on some devices; synchronous commit guarantees the write lands on disk immediately.
    fun putString(key: String, value: String) { prefs.edit().putString(key, value).commit() }
    fun getString(key: String, default: String = ""): String = prefs.getString(key, default) ?: default

    fun putInt(key: String, value: Int) { prefs.edit().putInt(key, value).commit() }
    fun getInt(key: String, default: Int = 0): Int = prefs.getInt(key, default)

    fun putFloat(key: String, value: Float) { prefs.edit().putFloat(key, value).commit() }
    fun getFloat(key: String, default: Float = 0f): Float = prefs.getFloat(key, default)

    fun putBoolean(key: String, value: Boolean) { prefs.edit().putBoolean(key, value).commit() }
    fun getBoolean(key: String, default: Boolean = false): Boolean = prefs.getBoolean(key, default)

    fun putStringSet(key: String, value: Set<String>) { prefs.edit().putStringSet(key, value).commit() }
    fun getStringSet(key: String, default: Set<String> = emptySet()): Set<String> =
        prefs.getStringSet(key, default) ?: default

    fun remove(key: String) { prefs.edit().remove(key).commit() }

    fun clearAll() { prefs.edit().clear().commit() }

    companion object {
        private const val PREFS_NAME = "curio_encrypted_prefs"

        // Keys
        const val KEY_LLM_PROVIDER = "llm_provider"
        const val KEY_API_KEY = "api_key"
        const val KEY_MODEL_NAME = "model_name"
        const val KEY_BASE_URL = "base_url"
        const val KEY_TEMPERATURE = "temperature"
        const val KEY_MAX_TOKENS = "max_tokens"
        const val KEY_SYSTEM_PROMPT = "system_prompt"
        const val KEY_AGE_GROUP = "age_group"
        const val KEY_ENABLED_SUBJECTS = "enabled_subjects"
        const val KEY_DAILY_LIMIT_MINUTES = "daily_limit_minutes"
        const val KEY_TTS_SPEED = "tts_speed"
        const val KEY_TTS_PITCH = "tts_pitch"
        const val KEY_TTS_LANGUAGE = "tts_language"
        const val KEY_ADMIN_PIN = "admin_pin"
        const val KEY_KIDS_NAME = "kids_name"
        const val KEY_BANNED_WORDS = "banned_words"
        const val KEY_TOTAL_STARS = "total_stars"
        const val KEY_STREAK_DAYS = "streak_days"
        const val KEY_LAST_ACTIVE_DATE = "last_active_date"
    }
}
