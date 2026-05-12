package com.curio.app

import com.curio.app.domain.model.AgeGroup
import com.curio.app.domain.prompt.SocraticSystemPrompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SocraticPromptTest {

    @Test
    fun `default prompt contains core rules`() {
        val prompt = SocraticSystemPrompt.DEFAULT
        assertTrue("Prompt must forbid giving direct answers", prompt.contains("NEVER give the final answer"))
        assertTrue("Prompt must address children", prompt.contains("children"))
        assertTrue("Prompt must require guiding questions", prompt.contains("guiding question"))
    }

    @Test
    fun `default prompt requires short responses for voice`() {
        assertTrue(SocraticSystemPrompt.DEFAULT.contains("voice app"))
    }

    @Test
    fun `age group prompt contains age-specific note`() {
        AgeGroup.entries.forEach { group ->
            val prompt = SocraticSystemPrompt.forAgeGroup(group)
            assertTrue("Prompt for $group should contain default", prompt.contains("NEVER give the final answer"))
            assertTrue("Prompt for $group should contain age note", prompt.contains("AGE NOTE"))
        }
    }

    @Test
    fun `young age group prompt targets 6-8 years`() {
        val prompt = SocraticSystemPrompt.forAgeGroup(AgeGroup.YOUNG)
        assertTrue(prompt.contains("6–8"))
    }

    @Test
    fun `middle age group prompt targets 9-11 years`() {
        val prompt = SocraticSystemPrompt.forAgeGroup(AgeGroup.MIDDLE)
        assertTrue(prompt.contains("9–11"))
    }

    @Test
    fun `older age group prompt targets 12-14 years`() {
        val prompt = SocraticSystemPrompt.forAgeGroup(AgeGroup.OLDER)
        assertTrue(prompt.contains("12–14"))
    }

    @Test
    fun `prompt does not contain placeholder text`() {
        val prompt = SocraticSystemPrompt.DEFAULT
        assertFalse("Prompt should not have TODO", prompt.contains("TODO"))
        assertFalse("Prompt should not have FIXME", prompt.contains("FIXME"))
    }

    // ── nameHint ──────────────────────────────────────────────────────────────

    @Test
    fun `nameHint returns empty string for blank name`() {
        assertEquals("", SocraticSystemPrompt.nameHint(""))
        assertEquals("", SocraticSystemPrompt.nameHint("   "))
    }

    @Test
    fun `nameHint contains the child's name`() {
        val hint = SocraticSystemPrompt.nameHint("Aarav")
        assertTrue(hint.contains("Aarav"))
    }

    @Test
    fun `nameHint instructs model to use name in responses`() {
        val hint = SocraticSystemPrompt.nameHint("Priya")
        assertTrue(hint.contains("Address them by name"))
    }

    @Test
    fun `nameHint instructs model not to overuse the name`() {
        val hint = SocraticSystemPrompt.nameHint("Emma")
        assertTrue(hint.contains("once or twice"))
    }

    @Test
    fun `forAgeGroup plus nameHint composes correctly`() {
        val prompt = SocraticSystemPrompt.forAgeGroup(AgeGroup.MIDDLE) +
            SocraticSystemPrompt.nameHint("Rohan")
        assertTrue(prompt.contains("NEVER give the final answer"))
        assertTrue(prompt.contains("AGE NOTE"))
        assertTrue(prompt.contains("Rohan"))
    }
}
