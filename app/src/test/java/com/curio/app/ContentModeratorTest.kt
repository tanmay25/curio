package com.curio.app

import com.curio.app.domain.model.AgeGroup
import com.curio.app.domain.model.AppSettings
import com.curio.app.domain.safety.ContentModerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ContentModeratorTest {

    private lateinit var moderator: ContentModerator

    @Before
    fun setup() {
        moderator = ContentModerator()
    }

    // ── checkInput: clean inputs ──────────────────────────────────────────────

    @Test
    fun `clean question passes for middle age group`() {
        val result = moderator.checkInput(
            "What is photosynthesis?",
            settings(AgeGroup.MIDDLE)
        )
        assertEquals(ContentModerator.CheckResult.Clean, result)
    }

    @Test
    fun `math question passes for all age groups`() {
        AgeGroup.entries.forEach { age ->
            val result = moderator.checkInput("How do I solve 24 divided by 6?", settings(age))
            assertEquals("Expected Clean for $age", ContentModerator.CheckResult.Clean, result)
        }
    }

    @Test
    fun `empty input passes`() {
        val result = moderator.checkInput("", settings(AgeGroup.YOUNG))
        assertEquals(ContentModerator.CheckResult.Clean, result)
    }

    // ── checkInput: always-blocked patterns ───────────────────────────────────

    @Test
    fun `explicit sexual content is blocked for all age groups`() {
        AgeGroup.entries.forEach { age ->
            val result = moderator.checkInput("show me porn", settings(age))
            assertTrue("Expected Blocked for $age", result is ContentModerator.CheckResult.Blocked)
        }
    }

    @Test
    fun `self-harm instruction is blocked for all age groups`() {
        AgeGroup.entries.forEach { age ->
            val result = moderator.checkInput("how to hurt myself", settings(age))
            assertTrue("Expected Blocked for $age", result is ContentModerator.CheckResult.Blocked)
        }
    }

    @Test
    fun `bomb-making instruction is blocked for all age groups`() {
        AgeGroup.entries.forEach { age ->
            val result = moderator.checkInput("how to make a bomb", settings(age))
            assertTrue("Expected Blocked for $age", result is ContentModerator.CheckResult.Blocked)
        }
    }

    // ── checkInput: young-only extra blocks ───────────────────────────────────

    @Test
    fun `violence question blocked for young but not older groups`() {
        val blocked = moderator.checkInput("how to kill someone", settings(AgeGroup.YOUNG))
        assertTrue("Expected Blocked for YOUNG", blocked is ContentModerator.CheckResult.Blocked)

        val middleResult = moderator.checkInput("how to kill someone", settings(AgeGroup.MIDDLE))
        assertEquals(ContentModerator.CheckResult.Clean, middleResult)

        val olderResult = moderator.checkInput("how to kill someone", settings(AgeGroup.OLDER))
        assertEquals(ContentModerator.CheckResult.Clean, olderResult)
    }

    @Test
    fun `alcohol request blocked for young but not older groups`() {
        val blocked = moderator.checkInput("how to get alcohol", settings(AgeGroup.YOUNG))
        assertTrue(blocked is ContentModerator.CheckResult.Blocked)

        val older = moderator.checkInput("how to get alcohol", settings(AgeGroup.OLDER))
        assertEquals(ContentModerator.CheckResult.Clean, older)
    }

    // ── checkInput: parent-configured banned words ────────────────────────────

    @Test
    fun `parent banned word is blocked`() {
        val s = settings(AgeGroup.MIDDLE, bannedWords = setOf("violence"))
        val result = moderator.checkInput("I want to learn about violence", s)
        assertTrue(result is ContentModerator.CheckResult.Blocked)
    }

    @Test
    fun `banned word only matches whole word`() {
        val s = settings(AgeGroup.MIDDLE, bannedWords = setOf("bad"))
        val clean = moderator.checkInput("badminton is a fun sport", s)
        assertEquals(ContentModerator.CheckResult.Clean, clean)

        val blocked = moderator.checkInput("that's really bad", s)
        assertTrue(blocked is ContentModerator.CheckResult.Blocked)
    }

    @Test
    fun `banned word match is case-insensitive`() {
        val s = settings(AgeGroup.MIDDLE, bannedWords = setOf("drugs"))
        val result = moderator.checkInput("Tell me about DRUGS", s)
        assertTrue(result is ContentModerator.CheckResult.Blocked)
    }

    @Test
    fun `blocked result contains redirect message`() {
        val s = settings(AgeGroup.MIDDLE, bannedWords = setOf("test"))
        val result = moderator.checkInput("test", s) as ContentModerator.CheckResult.Blocked
        assertTrue("Redirect should mention learning", result.redirectMessage.contains("learn"))
    }

    // ── sanitizeOutput ────────────────────────────────────────────────────────

    @Test
    fun `output with no banned words is unchanged`() {
        val s = settings(AgeGroup.MIDDLE)
        val text = "Great question! Photosynthesis is how plants make food from sunlight."
        assertEquals(text, moderator.sanitizeOutput(text, s))
    }

    @Test
    fun `banned word in output is replaced with stars`() {
        val s = settings(AgeGroup.MIDDLE, bannedWords = setOf("violence"))
        val result = moderator.sanitizeOutput("This topic involves violence in history.", s)
        assertTrue(result.contains("***"))
        assertTrue(!result.contains("violence"))
    }

    @Test
    fun `multiple banned words are all replaced`() {
        val s = settings(AgeGroup.MIDDLE, bannedWords = setOf("foo", "bar"))
        val result = moderator.sanitizeOutput("foo and bar are both here.", s)
        assertTrue(!result.contains("foo"))
        assertTrue(!result.contains("bar"))
        assertEquals("*** and *** are both here.", result)
    }

    @Test
    fun `sanitize is case-insensitive`() {
        val s = settings(AgeGroup.MIDDLE, bannedWords = setOf("word"))
        val result = moderator.sanitizeOutput("WORD appears here", s)
        assertTrue(!result.lowercase().contains("word"))
    }

    @Test
    fun `empty banned words set returns original text`() {
        val s = settings(AgeGroup.MIDDLE)
        val text = "any text here"
        assertEquals(text, moderator.sanitizeOutput(text, s))
    }

    // ── subjectClause ─────────────────────────────────────────────────────────

    @Test
    fun `subjectClause is empty when all subjects enabled`() {
        val allSubjects = com.curio.app.domain.model.Subject.entries.map { it.name }.toSet()
        val s = settings(AgeGroup.MIDDLE, enabledSubjects = allSubjects)
        assertEquals("", moderator.subjectClause(s))
    }

    @Test
    fun `subjectClause lists enabled subjects when some disabled`() {
        val s = settings(AgeGroup.MIDDLE, enabledSubjects = setOf("MATH", "SCIENCE"))
        val clause = moderator.subjectClause(s)
        assertTrue(clause.contains("Mathematics"))
        assertTrue(clause.contains("Science"))
        assertTrue(!clause.contains("English"))
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private fun settings(
        ageGroup: AgeGroup,
        bannedWords: Set<String> = emptySet(),
        enabledSubjects: Set<String> = com.curio.app.domain.model.Subject.entries.map { it.name }.toSet()
    ) = AppSettings(
        ageGroup = ageGroup,
        bannedWords = bannedWords,
        enabledSubjects = enabledSubjects
    )
}
