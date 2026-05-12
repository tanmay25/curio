package com.curio.app

import com.curio.app.domain.model.AgeGroup
import com.curio.app.domain.prompt.DirectAnswerSystemPrompt
import com.curio.app.domain.prompt.SocraticSystemPrompt
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DirectAnswerPromptTest {

    @Test
    fun `direct prompt gives answers directly`() {
        val prompt = DirectAnswerSystemPrompt.DEFAULT
        assertTrue(
            "Direct prompt should instruct giving the answer directly",
            prompt.contains("Give the answer directly", ignoreCase = true)
        )
    }

    @Test
    fun `direct prompt does not prohibit giving answers`() {
        val prompt = DirectAnswerSystemPrompt.DEFAULT
        assertFalse(
            "Direct prompt must NOT contain the Socratic 'NEVER give the final answer' rule",
            prompt.contains("NEVER give the final answer", ignoreCase = true)
        )
    }

    @Test
    fun `direct prompt keeps voice-app length constraint`() {
        val prompt = DirectAnswerSystemPrompt.DEFAULT
        assertTrue(
            "Direct prompt should enforce short responses for voice",
            prompt.contains("2–4 sentences", ignoreCase = true)
        )
    }

    @Test
    fun `direct prompt still blocks off-topic content`() {
        val prompt = DirectAnswerSystemPrompt.DEFAULT
        assertTrue(
            "Direct prompt must still redirect off-topic questions",
            prompt.contains("question for a grown-up", ignoreCase = true)
        )
    }

    @Test
    fun `forAgeGroup YOUNG appends age note`() {
        val prompt = DirectAnswerSystemPrompt.forAgeGroup(AgeGroup.YOUNG)
        assertTrue(prompt.contains("6–8 years old", ignoreCase = true))
    }

    @Test
    fun `forAgeGroup MIDDLE appends age note`() {
        val prompt = DirectAnswerSystemPrompt.forAgeGroup(AgeGroup.MIDDLE)
        assertTrue(prompt.contains("9–11 years old", ignoreCase = true))
    }

    @Test
    fun `forAgeGroup OLDER appends age note`() {
        val prompt = DirectAnswerSystemPrompt.forAgeGroup(AgeGroup.OLDER)
        assertTrue(prompt.contains("12–14 years old", ignoreCase = true))
    }

    @Test
    fun `nameHint returns empty string for blank name`() {
        val hint = DirectAnswerSystemPrompt.nameHint("")
        assertTrue(hint.isBlank())
    }

    @Test
    fun `nameHint includes the child name`() {
        val hint = DirectAnswerSystemPrompt.nameHint("Aria")
        assertTrue(hint.contains("Aria"))
    }

    @Test
    fun `socratic and direct prompts are different`() {
        assertFalse(
            "Socratic and direct prompts must not be identical",
            SocraticSystemPrompt.DEFAULT == DirectAnswerSystemPrompt.DEFAULT
        )
    }

    @Test
    fun `socratic prompt retains never-give-answer rule`() {
        val prompt = SocraticSystemPrompt.DEFAULT
        assertTrue(
            "Socratic prompt must still contain its core guiding rule",
            prompt.contains("NEVER give the final answer", ignoreCase = true)
        )
    }
}
