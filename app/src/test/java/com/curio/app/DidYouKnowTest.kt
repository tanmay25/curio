package com.curio.app

import com.curio.app.domain.didyouknow.DidYouKnow
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DidYouKnowTest {

    @Test
    fun `facts list is not empty`() {
        assertTrue(DidYouKnow.facts.isNotEmpty())
    }

    @Test
    fun `random returns a non-blank string`() {
        val fact = DidYouKnow.random()
        assertNotNull(fact)
        assertFalse(fact.isBlank())
    }

    @Test
    fun `random result is always from the facts list`() {
        repeat(50) {
            val fact = DidYouKnow.random()
            assertTrue("random() returned a string not in facts: $fact", DidYouKnow.facts.contains(fact))
        }
    }

    @Test
    fun `all facts are non-blank`() {
        DidYouKnow.facts.forEach { fact ->
            assertFalse("Found blank fact in list", fact.isBlank())
        }
    }

    @Test
    fun `at least 10 distinct facts exist`() {
        assertTrue("Expected at least 10 facts", DidYouKnow.facts.size >= 10)
    }

    @Test
    fun `no duplicate facts`() {
        val unique = DidYouKnow.facts.toSet()
        assertTrue(
            "Duplicate facts detected: ${DidYouKnow.facts.size} total, ${unique.size} unique",
            unique.size == DidYouKnow.facts.size
        )
    }
}
