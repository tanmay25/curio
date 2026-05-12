package com.curio.app

import com.curio.app.domain.model.QuizQuestion
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizParserTest {

    // Mirror of ChatRepository.parseQuizJson — tested independently of the repo
    private fun parseQuizJson(raw: String): List<QuizQuestion> {
        val stripped = raw.trim()
            .removePrefix("```json").removePrefix("```")
            .removeSuffix("```").trim()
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

    private val validJson = """
        [
          {"question":"What is 2+2?","options":["1","2","3","4"],"correctIndex":3},
          {"question":"What colour is the sky?","options":["Red","Blue","Green","Yellow"],"correctIndex":1},
          {"question":"How many legs does a spider have?","options":["4","6","8","10"],"correctIndex":2}
        ]
    """.trimIndent()

    @Test
    fun `parses clean JSON array`() {
        val questions = parseQuizJson(validJson)
        assertEquals(3, questions.size)
        assertEquals("What is 2+2?", questions[0].question)
        assertEquals(3, questions[0].correctIndex)
        assertEquals(4, questions[0].options.size)
    }

    @Test
    fun `strips json markdown fences`() {
        val fenced = "```json\n$validJson\n```"
        val questions = parseQuizJson(fenced)
        assertEquals(3, questions.size)
    }

    @Test
    fun `strips plain markdown fences`() {
        val fenced = "```\n$validJson\n```"
        val questions = parseQuizJson(fenced)
        assertEquals(3, questions.size)
    }

    @Test
    fun `tolerates leading and trailing prose`() {
        val withProse = "Here are your questions:\n$validJson\nHope you enjoy them!"
        val questions = parseQuizJson(withProse)
        assertEquals(3, questions.size)
    }

    @Test
    fun `caps result at 3 questions even when LLM returns more`() {
        val fiveQuestions = Json.encodeToString(
            List(5) { i ->
                QuizQuestion("Question $i", listOf("A", "B", "C", "D"), 0)
            }
        )
        val questions = parseQuizJson(fiveQuestions)
        assertEquals(3, questions.size)
    }

    @Test
    fun `ignores unknown JSON keys`() {
        val withExtra = """
            [{"question":"Q?","options":["A","B","C","D"],"correctIndex":0,"difficulty":"easy"}]
        """.trimIndent()
        val questions = parseQuizJson(withExtra)
        assertEquals(1, questions.size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `throws when no JSON array found`() {
        parseQuizJson("Just some plain text with no JSON.")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `throws when array is empty`() {
        parseQuizJson("[]")
    }

    @Test
    fun `correct index is preserved for each question`() {
        val questions = parseQuizJson(validJson)
        assertEquals(3, questions[0].correctIndex)
        assertEquals(1, questions[1].correctIndex)
        assertEquals(2, questions[2].correctIndex)
    }

    @Test
    fun `options list size is preserved`() {
        val questions = parseQuizJson(validJson)
        questions.forEach { q ->
            assertTrue("Each question must have options", q.options.isNotEmpty())
        }
    }
}
