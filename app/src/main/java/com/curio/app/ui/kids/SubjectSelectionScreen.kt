package com.curio.app.ui.kids

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.curio.app.domain.model.Subject

private data class SubjectCardData(
    val subject: Subject,
    val emoji: String,
    val containerColor: Color,
    val contentColor: Color,
    val label: String
)

private val subjectCards = listOf(
    SubjectCardData(Subject.MATH, "🔢", Color(0xFFBBDEFB), Color(0xFF0D47A1), "Mathematics"),
    SubjectCardData(Subject.ENGLISH, "📖", Color(0xFFC8E6C9), Color(0xFF1B5E20), "English"),
    SubjectCardData(Subject.SCIENCE, "🔬", Color(0xFFE1BEE7), Color(0xFF4A148C), "Science"),
    SubjectCardData(Subject.GK, "🌍", Color(0xFFFFE0B2), Color(0xFFBF360C), "General Knowledge"),
    SubjectCardData(Subject.STORIES, "📚", Color(0xFFF8BBD9), Color(0xFF880E4F), "Stories"),
    SubjectCardData(Subject.SOCIAL_STUDIES, "🏛️", Color(0xFFD7CCC8), Color(0xFF3E2723), "Social Studies"),
    SubjectCardData(Subject.STATISTICS, "📊", Color(0xFFB2DFDB), Color(0xFF004D40), "Statistics"),
)

@Composable
fun SubjectSelectionScreen(
    onSubjectSelected: (Subject) -> Unit,
    onBack: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()
    val enabledSubjectNames = settings.enabledSubjects

    // Cards to show: only subjects enabled by admin, in the defined display order
    val visibleCards = subjectCards.filter { it.subject.name in enabledSubjectNames }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "What are we learning today?",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Pick a subject to get started!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // "Any Subject" — full-width card
            AnySubjectCard(onClick = { onSubjectSelected(Subject.OTHER) })

            Spacer(modifier = Modifier.height(16.dp))

            // Subject cards in 2-column rows
            val rows = visibleCards.chunked(2)
            rows.forEach { rowCards ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowCards.forEach { card ->
                        SubjectCard(
                            data = card,
                            modifier = Modifier.weight(1f),
                            onClick = { onSubjectSelected(card.subject) }
                        )
                    }
                    // If odd number in the last row, fill the gap with an empty box
                    if (rowCards.size == 1) {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AnySubjectCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Any Subject — explore any topic" },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = "🌐", fontSize = 28.sp)
            Spacer(modifier = Modifier.padding(horizontal = 8.dp))
            Text(
                text = "Any Subject",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SubjectCard(
    data: SubjectCardData,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(120.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "${data.label} subject" },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = data.containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = data.emoji, fontSize = 36.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = data.label,
                style = MaterialTheme.typography.labelLarge,
                color = data.contentColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}
