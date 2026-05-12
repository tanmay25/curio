package com.curio.app.ui.common

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Compose-animated owl placeholder shown when a Lottie composition is unavailable.
 * Each [MascotState] has a distinct motion so the child can tell Curio's mood at a glance.
 */
@Composable
fun AnimatedOwlFallback(
    state: MascotState,
    a11yLabel: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "owl")

    // IDLE — gentle vertical bob
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (state == MascotState.IDLE) -5f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )

    // LISTENING — scale pulse
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (state == MascotState.LISTENING) 1.10f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // THINKING — head tilt left ↔ right
    val tilt by transition.animateFloat(
        initialValue = if (state == MascotState.THINKING) -14f else 0f,
        targetValue = if (state == MascotState.THINKING) 14f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )

    // SPEAKING — alpha flicker
    val alpha by transition.animateFloat(
        initialValue = if (state == MascotState.SPEAKING) 0.55f else 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(270),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    val bgColor = when (state) {
        MascotState.IDLE -> MaterialTheme.colorScheme.primaryContainer
        MascotState.LISTENING -> MaterialTheme.colorScheme.errorContainer
        MascotState.THINKING -> MaterialTheme.colorScheme.secondaryContainer
        MascotState.SPEAKING -> MaterialTheme.colorScheme.tertiaryContainer
    }

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer { translationY = bob.dp.toPx() }
            .scale(pulse)
            .rotate(tilt)
            .graphicsLayer { this.alpha = alpha }
            .clip(CircleShape)
            .background(bgColor)
            .semantics { contentDescription = a11yLabel }
    ) {
        Text(
            text = "🦉",
            fontSize = (maxWidth.value * 0.52f).sp
        )
    }
}
