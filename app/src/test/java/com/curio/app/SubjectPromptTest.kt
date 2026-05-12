package com.curio.app

import com.curio.app.domain.model.Subject
import com.curio.app.domain.prompt.DirectAnswerSystemPrompt
import com.curio.app.domain.prompt.SocraticSystemPrompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubjectPromptTest {

    // ── subjectFocus content checks ───────────────────────────────────────────

    @Test
    fun `math focus contains mathematics keyword`() {
        assertTrue(SocraticSystemPrompt.subjectFocus(Subject.MATH).contains("Mathematics", ignoreCase = true))
    }

    @Test
    fun `english focus contains english keyword`() {
        assertTrue(SocraticSystemPrompt.subjectFocus(Subject.ENGLISH).contains("English", ignoreCase = true))
    }

    @Test
    fun `science focus contains science keyword`() {
        assertTrue(SocraticSystemPrompt.subjectFocus(Subject.SCIENCE).contains("Science", ignoreCase = true))
    }

    @Test
    fun `gk focus contains general knowledge keyword`() {
        assertTrue(SocraticSystemPrompt.subjectFocus(Subject.GK).contains("General Knowledge", ignoreCase = true))
    }

    @Test
    fun `stories focus contains stories keyword`() {
        val focus = SocraticSystemPrompt.subjectFocus(Subject.STORIES)
        assertTrue(focus.contains("Stories", ignoreCase = true))
    }

    @Test
    fun `stories focus allows narrating stories`() {
        val focus = SocraticSystemPrompt.subjectFocus(Subject.STORIES)
        assertTrue(focus.contains("narrate", ignoreCase = true))
    }

    @Test
    fun `OTHER subject returns empty string`() {
        val focus = SocraticSystemPrompt.subjectFocus(Subject.OTHER)
        assertTrue("OTHER subject focus should be blank", focus.isBlank())
    }

    @Test
    fun `social studies focus contains social studies keyword`() {
        assertTrue(SocraticSystemPrompt.subjectFocus(Subject.SOCIAL_STUDIES).contains("Social Studies", ignoreCase = true))
    }

    @Test
    fun `statistics focus contains statistics keyword`() {
        assertTrue(SocraticSystemPrompt.subjectFocus(Subject.STATISTICS).contains("Statistics", ignoreCase = true))
    }

    // ── DirectAnswerSystemPrompt delegates to SocraticSystemPrompt ────────────

    @Test
    fun `direct prompt subjectFocus matches socratic for all subjects`() {
        Subject.entries.forEach { subject ->
            assertEquals(
                "subjectFocus must be identical between both prompt objects for $subject",
                SocraticSystemPrompt.subjectFocus(subject),
                DirectAnswerSystemPrompt.subjectFocus(subject)
            )
        }
    }

    // ── STORIES enum entry exists ─────────────────────────────────────────────

    @Test
    fun `STORIES subject exists in Subject enum`() {
        val names = Subject.entries.map { it.name }
        assertTrue("Subject enum must contain STORIES", names.contains("STORIES"))
    }

    @Test
    fun `STORIES has correct displayName`() {
        assertEquals("Stories", Subject.STORIES.displayName)
    }

    // ── Subject focus included in composed prompt ─────────────────────────────

    @Test
    fun `math subject focus is prepended to system prompt`() {
        val focus = SocraticSystemPrompt.subjectFocus(Subject.MATH)
        assertTrue(focus.startsWith("\n\nSESSION FOCUS:"))
    }
}
