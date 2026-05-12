package com.curio.app.ui.kids

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.curio.app.R
import com.curio.app.domain.model.QuizState

@Composable
fun QuizOverlay(
    quizState: QuizState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val show = quizState is QuizState.Generating ||
        quizState is QuizState.InProgress ||
        quizState is QuizState.Results

    if (!show) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = quizState,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "quiz_overlay"
        ) { state ->
            when (state) {
                is QuizState.Generating -> GeneratingContent()
                is QuizState.InProgress -> InProgressContent(
                    state = state,
                    onAnswer = onAnswer,
                    onNext = onNext,
                    onDismiss = onDismiss
                )
                is QuizState.Results -> ResultsContent(
                    state = state,
                    onFinish = onFinish
                )
                else -> {}
            }
        }
    }
}

@Composable
private fun GeneratingContent() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(32.dp)
    ) {
        CircularProgressIndicator(modifier = Modifier.size(48.dp))
        Text(
            text = stringResource(R.string.quiz_generating),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun InProgressContent(
    state: QuizState.InProgress,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit
) {
    val question = state.questions[state.currentIndex]
    val selectedAnswer = state.selectedAnswers[state.currentIndex]

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(
                        R.string.quiz_question_counter,
                        state.currentIndex + 1,
                        state.questions.size
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(32.dp)
                        .align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.quiz_close),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = question.question,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            question.options.forEachIndexed { index, option ->
                val isSelected = selectedAnswer == index
                val isCorrect = index == question.correctIndex
                val containerColor = when {
                    !state.revealedAnswer -> if (isSelected)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                    isCorrect -> Color(0xFF2E7D32).copy(alpha = 0.18f)
                    isSelected -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val contentColor = when {
                    !state.revealedAnswer -> if (isSelected)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                    isCorrect -> Color(0xFF1B5E20)
                    isSelected -> MaterialTheme.colorScheme.onErrorContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                OutlinedButton(
                    onClick = { if (!state.revealedAnswer) onAnswer(index) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = containerColor,
                        contentColor = contentColor
                    )
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (state.revealedAnswer) {
                val isCorrect = selectedAnswer == question.correctIndex
                Text(
                    text = if (isCorrect)
                        stringResource(R.string.quiz_correct)
                    else
                        stringResource(R.string.quiz_wrong),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isCorrect) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (state.currentIndex + 1 < state.questions.size)
                            stringResource(R.string.quiz_next)
                        else
                            stringResource(R.string.quiz_finish)
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultsContent(
    state: QuizState.Results,
    onFinish: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = stringResource(R.string.quiz_results_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.quiz_results_score, state.score, state.total),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = when {
                    state.score == state.total -> stringResource(R.string.quiz_results_perfect)
                    state.score >= state.total / 2 -> stringResource(R.string.quiz_results_good)
                    else -> stringResource(R.string.quiz_results_keep_trying)
                },
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
            if (state.score > 0) {
                Text(
                    text = stringResource(R.string.quiz_results_stars, state.score),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Button(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.quiz_results_done))
            }
        }
    }
}
