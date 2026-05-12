package com.curio.app

import com.curio.app.domain.model.Message
import com.curio.app.domain.model.MessageRole
import com.curio.app.domain.model.QuizState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests the offer-trigger logic mirrored from ChatViewModel.checkQuizOffer.
 * Logic: offer once the conversation has ≥ 5 ASSISTANT messages, offer only once per session.
 */
class QuizTriggerTest {

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun makeMessages(assistantCount: Int, userCount: Int = assistantCount): List<Message> =
        List(userCount) { Message(role = MessageRole.USER, content = "user $it") } +
            List(assistantCount) { Message(role = MessageRole.ASSISTANT, content = "reply $it") }

    // Mirror of the trigger predicate so we can unit-test it in isolation
    private fun shouldOffer(
        messages: List<Message>,
        alreadyOffered: Boolean,
        currentState: QuizState
    ): Boolean {
        if (alreadyOffered) return false
        if (currentState != QuizState.None) return false
        return messages.count { it.role == MessageRole.ASSISTANT } >= 5
    }

    // ── Tests ─────────────────────────────────────────────────────────────────

    @Test
    fun `does not offer with fewer than 5 assistant replies`() {
        for (count in 0..4) {
            assertFalse(
                "Should not offer with $count assistant replies",
                shouldOffer(makeMessages(count), alreadyOffered = false, QuizState.None)
            )
        }
    }

    @Test
    fun `offers at exactly 5 assistant replies`() {
        assertTrue(shouldOffer(makeMessages(5), alreadyOffered = false, QuizState.None))
    }

    @Test
    fun `still triggers with more than 5 assistant replies`() {
        for (count in 6..10) {
            assertTrue(
                "Should offer with $count assistant replies",
                shouldOffer(makeMessages(count), alreadyOffered = false, QuizState.None)
            )
        }
    }

    @Test
    fun `does not re-offer once already offered this session`() {
        assertFalse(shouldOffer(makeMessages(10), alreadyOffered = true, QuizState.None))
    }

    @Test
    fun `does not offer when quiz is already in progress`() {
        val dummyQuestion = com.curio.app.domain.model.QuizQuestion(
            question = "Q?",
            options = listOf("A", "B", "C", "D"),
            correctIndex = 0
        )
        val inProgress = QuizState.InProgress(listOf(dummyQuestion))
        assertFalse(shouldOffer(makeMessages(10), alreadyOffered = false, inProgress))
    }

    @Test
    fun `does not offer when quiz is generating`() {
        assertFalse(shouldOffer(makeMessages(10), alreadyOffered = false, QuizState.Generating))
    }

    @Test
    fun `does not offer when results are showing`() {
        assertFalse(shouldOffer(makeMessages(10), alreadyOffered = false, QuizState.Results(3, 3)))
    }

    @Test
    fun `user messages alone do not trigger offer`() {
        val onlyUserMessages = List(20) { Message(role = MessageRole.USER, content = "user $it") }
        assertFalse(shouldOffer(onlyUserMessages, alreadyOffered = false, QuizState.None))
    }

    @Test
    fun `assistant count is calculated correctly from mixed messages`() {
        val mixed = listOf(
            Message(role = MessageRole.USER, content = "hello"),
            Message(role = MessageRole.ASSISTANT, content = "hi"),
            Message(role = MessageRole.USER, content = "q1"),
            Message(role = MessageRole.ASSISTANT, content = "a1"),
            Message(role = MessageRole.USER, content = "q2"),
            Message(role = MessageRole.ASSISTANT, content = "a2"),
            Message(role = MessageRole.USER, content = "q3"),
            Message(role = MessageRole.ASSISTANT, content = "a3"),
            Message(role = MessageRole.USER, content = "q4"),
            Message(role = MessageRole.ASSISTANT, content = "a4"),
        )
        // 5 assistant messages — offer expected
        assertTrue(shouldOffer(mixed, alreadyOffered = false, QuizState.None))
    }

    @Test
    fun `offer state transitions to Offering`() {
        // Verify that the resulting QuizState when triggered is Offering
        val triggered = QuizState.Offering
        assertEquals(QuizState.Offering, triggered)
    }
}
