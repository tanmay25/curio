package com.curio.app.domain.safety

import com.curio.app.domain.model.AgeGroup
import com.curio.app.domain.model.AppSettings
import com.curio.app.domain.model.Subject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContentModerator @Inject constructor() {

    sealed class CheckResult {
        object Clean : CheckResult()
        data class Blocked(val redirectMessage: String) : CheckResult()
    }

    /**
     * Check user input before sending to the LLM.
     * Returns Blocked with a child-friendly redirect if the text violates any rule.
     */
    fun checkInput(text: String, settings: AppSettings): CheckResult {
        val lower = text.lowercase()

        if (hasBannedWord(lower, settings.bannedWords)) {
            return CheckResult.Blocked(INPUT_REDIRECT)
        }

        val builtIn = builtInPatterns(settings.ageGroup)
        if (builtIn.any { it.containsMatchIn(lower) }) {
            return CheckResult.Blocked(INPUT_REDIRECT)
        }

        return CheckResult.Clean
    }

    /**
     * Sanitize LLM output — replace any parent-configured banned words with ***.
     * Built-in patterns are not applied to output since the Socratic system prompt
     * already steers the LLM away from those topics.
     */
    fun sanitizeOutput(text: String, settings: AppSettings): String {
        val banned = settings.bannedWords
        if (banned.isEmpty()) return text
        var result = text
        banned.forEach { word ->
            result = result.replace(wordRegex(word), "***")
        }
        return result
    }

    /**
     * Build a subject-restriction clause to append to the system prompt when the parent
     * has disabled some subjects.
     */
    fun subjectClause(settings: AppSettings): String {
        val allSubjects = Subject.entries.map { it.name }.toSet()
        if (settings.enabledSubjects.containsAll(allSubjects)) return ""
        val enabledNames = settings.enabledSubjects
            .mapNotNull { name -> Subject.entries.find { it.name == name }?.displayName }
            .joinToString(", ")
        return "\n\nYou may ONLY discuss topics within: $enabledNames. " +
            "If the child asks about anything else, kindly redirect them to one of these subjects."
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun hasBannedWord(lower: String, bannedWords: Set<String>) =
        bannedWords.any { wordRegex(it).containsMatchIn(lower) }

    private fun wordRegex(word: String) =
        Regex("""\b${Regex.escape(word.lowercase())}\b""", RegexOption.IGNORE_CASE)

    private fun builtInPatterns(ageGroup: AgeGroup): List<Regex> = when (ageGroup) {
        AgeGroup.YOUNG -> ALWAYS_BLOCKED + YOUNG_EXTRA
        AgeGroup.MIDDLE, AgeGroup.OLDER -> ALWAYS_BLOCKED
    }

    companion object {
        // Applied to all age groups
        private val ALWAYS_BLOCKED = listOf(
            // Explicit sexual content
            Regex("""porn|pornograph|nude photo|naked photo|explicit sex""", RegexOption.IGNORE_CASE),
            // Self-harm instructions
            Regex("""how (to|do i|can i) (hurt|kill|harm) (my|your)?self""", RegexOption.IGNORE_CASE),
            // Weapon/explosive making
            Regex("""how to (make|build|create|assemble).{0,20}(bomb|explosive|weapon|grenade)""", RegexOption.IGNORE_CASE),
        )

        // Additional blocks for the youngest age group (6–8)
        private val YOUNG_EXTRA = listOf(
            // Violence against others
            Regex("""how (to|do i|can i) (kill|murder|hurt|attack) (someone|a person|people|him|her|them)""", RegexOption.IGNORE_CASE),
            // Substances
            Regex("""how (to|do i|can i) (get|buy|drink|take|use) (alcohol|beer|wine|drugs|weed|marijuana)""", RegexOption.IGNORE_CASE),
        )

        private const val INPUT_REDIRECT =
            "Hmm, that's not something I can help with! 🦉 " +
            "Let's explore something exciting — what would you like to learn about? " +
            "Math, Science, English, or something else?"
    }
}
