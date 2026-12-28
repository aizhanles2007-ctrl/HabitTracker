package com.example.habittracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val Ink = Color(0xFF3A1524)
val Blush = Color(0xFFFFEFF3)
val Night = Color(0xFF1E1016)
private val Petal = Color(0xFFFFE9EF)

/** Үстінде ақ мәтін тұратын қызғылт ауысу: басты карточка, батырма, әдет беті. */
val PinkGradient = Brush.linearGradient(listOf(Color(0xFFCB2069), Color(0xFFE24B84)))

private val LightColors = lightColorScheme(
    primary = Color(0xFFD62B66),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD3E0),
    onPrimaryContainer = Ink,
    secondary = Color(0xFFD62B66),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD3E0),
    onSecondaryContainer = Ink,
    tertiary = Color(0xFFD62B66),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD3E0),
    onTertiaryContainer = Ink,
    background = Blush,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFFBE0E8),
    onSurfaceVariant = Color(0xFF86596A),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFFDE6ED),
    surfaceTint = Color.Transparent,
    outline = Color(0xFFB07F90),
    outlineVariant = Color(0xFFF7D5DF),
    inverseSurface = Ink,
    inverseOnSurface = Color.White,
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF8FB3),
    onPrimary = Color(0xFF4A0A22),
    primaryContainer = Color(0xFF6B2540),
    onPrimaryContainer = Petal,
    secondary = Color(0xFFFF8FB3),
    onSecondary = Color(0xFF4A0A22),
    secondaryContainer = Color(0xFF6B2540),
    onSecondaryContainer = Petal,
    tertiary = Color(0xFFFF8FB3),
    onTertiary = Color(0xFF4A0A22),
    tertiaryContainer = Color(0xFF6B2540),
    onTertiaryContainer = Petal,
    background = Night,
    onBackground = Petal,
    surface = Color(0xFF2D1A22),
    onSurface = Petal,
    surfaceVariant = Color(0xFF47303A),
    onSurfaceVariant = Color(0xFFD0A6B4),
    surfaceContainerLowest = Night,
    surfaceContainerLow = Color(0xFF2D1A22),
    surfaceContainer = Color(0xFF2D1A22),
    surfaceContainerHigh = Color(0xFF38222B),
    surfaceContainerHighest = Color(0xFF47303A),
    surfaceTint = Color.Transparent,
    outline = Color(0xFFA17686),
    outlineVariant = Color(0xFF47303A),
    inverseSurface = Color(0xFF38222B),
    inverseOnSurface = Petal,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/** Баптаудағы таңдау жүйе тақырыбынан басқаша болуы мүмкін, сондықтан бөлек беріледі. */
val LocalDarkTheme = staticCompositionLocalOf { false }

@Composable
fun HabitTrackerTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
