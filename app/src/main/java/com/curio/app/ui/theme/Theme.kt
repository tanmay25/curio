package com.curio.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CurioLightColorScheme = lightColorScheme(
    primary = CurioBlue40,
    onPrimary = Color.White,
    primaryContainer = CurioBlue90,
    onPrimaryContainer = CurioBlue10,
    secondary = CurioYellow40,
    onSecondary = Color.White,
    secondaryContainer = CurioYellow90,
    onSecondaryContainer = CurioYellow10,
    tertiary = CurioGreen40,
    onTertiary = Color.White,
    tertiaryContainer = CurioGreen90,
    onTertiaryContainer = Color(0xFF002109),
    error = CurioError40,
    onError = Color.White,
    errorContainer = CurioError90,
    onErrorContainer = Color(0xFF410002),
    background = CurioBlue99,
    onBackground = CurioNeutral10,
    surface = CurioBlue99,
    onSurface = CurioNeutral10,
    surfaceVariant = CurioNeutral95,
    onSurfaceVariant = Color(0xFF40484A),
    outline = Color(0xFF70797B),
    outlineVariant = CurioNeutral90,
    inverseSurface = CurioNeutral20,
    inverseOnSurface = CurioNeutral95,
    inversePrimary = CurioBlue80
)

private val CurioDarkColorScheme = darkColorScheme(
    primary = CurioBlue80,
    onPrimary = CurioBlue20,
    primaryContainer = CurioBlue30,
    onPrimaryContainer = CurioBlue90,
    secondary = CurioYellow80,
    onSecondary = CurioYellow20,
    secondaryContainer = Color(0xFF594400),
    onSecondaryContainer = CurioYellow90,
    tertiary = CurioGreen80,
    onTertiary = Color(0xFF003914),
    tertiaryContainer = Color(0xFF005320),
    onTertiaryContainer = CurioGreen90,
    error = CurioError80,
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = CurioError90,
    background = CurioNeutral10,
    onBackground = CurioNeutral90,
    surface = CurioNeutral10,
    onSurface = CurioNeutral90,
    surfaceVariant = Color(0xFF40484A),
    onSurfaceVariant = CurioNeutral90,
    outline = Color(0xFF8A9294),
    outlineVariant = Color(0xFF40484A),
    inverseSurface = CurioNeutral90,
    inverseOnSurface = CurioNeutral20,
    inversePrimary = CurioBlue40
)

@Composable
fun CurioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> CurioDarkColorScheme
        else -> CurioLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CurioTypography,
        shapes = CurioShapes,
        content = content
    )
}
