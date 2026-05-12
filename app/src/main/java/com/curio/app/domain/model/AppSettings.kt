package com.curio.app.domain.model

data class AppSettings(
    val llmConfig: LlmConfig = LlmConfig(),
    val ageGroup: AgeGroup = AgeGroup.MIDDLE,
    val enabledSubjects: Set<String> = Subject.entries.map { it.name }.toSet(),
    val dailyLimitMinutes: Int = 0, // 0 = no limit
    val ttsSpeedRate: Float = 0.85f,
    val ttsPitch: Float = 1.1f,
    val ttsLanguage: String = "en-US",
    val adminPin: String = "123456",
    val kidsName: String = "",
    val bannedWords: Set<String> = emptySet(),
    val totalStars: Int = 0,
    val currentStreakDays: Int = 0,
    val lastActiveDate: String = ""
)

enum class Subject(val displayName: String) {
    ENGLISH("English"),
    MATH("Mathematics"),
    SCIENCE("Science"),
    SOCIAL_STUDIES("Social Studies"),
    GK("General Knowledge"),
    STATISTICS("Statistics"),
    STORIES("Stories"),
    OTHER("Other")
}
