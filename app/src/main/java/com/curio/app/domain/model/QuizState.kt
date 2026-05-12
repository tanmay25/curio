package com.curio.app.domain.model

sealed class QuizState {
    /** No quiz activity — normal chat. */
    object None : QuizState()

    /** Banner shown: "Want to test yourself?" */
    object Offering : QuizState()

    /** LLM is generating questions. */
    object Generating : QuizState()

    /**
     * Quiz in progress.
     * [selectedAnswers] is a list of the child's chosen option index (null = not yet answered)
     * for each question position.
     */
    data class InProgress(
        val questions: List<QuizQuestion>,
        val currentIndex: Int = 0,
        val revealedAnswer: Boolean = false,
        val selectedAnswers: List<Int?> = List(questions.size) { null }
    ) : QuizState()

    /** Quiz finished — show score card. */
    data class Results(val score: Int, val total: Int) : QuizState()
}
