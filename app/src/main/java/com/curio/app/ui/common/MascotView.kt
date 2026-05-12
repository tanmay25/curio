package com.curio.app.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.curio.app.R

enum class MascotState {
    IDLE, LISTENING, THINKING, SPEAKING
}

@Composable
fun MascotView(
    state: MascotState,
    modifier: Modifier = Modifier
) {
    val rawRes = when (state) {
        MascotState.IDLE -> R.raw.mascot_idle
        MascotState.LISTENING -> R.raw.mascot_listening
        MascotState.THINKING -> R.raw.mascot_thinking
        MascotState.SPEAKING -> R.raw.mascot_speaking
    }

    val a11yLabel = stringResource(
        when (state) {
            MascotState.IDLE -> R.string.a11y_mascot_idle
            MascotState.LISTENING -> R.string.a11y_mascot_listening
            MascotState.THINKING -> R.string.a11y_mascot_thinking
            MascotState.SPEAKING -> R.string.a11y_mascot_speaking
        }
    )

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(rawRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    if (composition != null) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = modifier
        )
    } else {
        // Animated Compose fallback — works without real Lottie files
        AnimatedOwlFallback(
            state = state,
            a11yLabel = a11yLabel,
            modifier = modifier
        )
    }
}
