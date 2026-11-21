package com.hcworks.madhvadvija.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Earth palette (owner request, 21 Nov 2026). Replaces the board palette (burnt orange and ivory) for the app UI.
// Light: moss and sage, terracotta, clay, oat cream and espresso ink. Dark: espresso, sage, peach and sand.
// Every text pair is checked against WCAG AA by ColorContractTest. The launcher artwork keeps its own brand colours.

object EarthPalette {
    val Moss = Color(0xFF4E6B3E)
    val Terracotta = Color(0xFFA4532E)
    val Clay = Color(0xFF7A5C3E)
    val Oat = Color(0xFFFBF7F0)
    val Espresso = Color(0xFF2B2420)
    val Sage = Color(0xFFA8C68F)
    val Peach = Color(0xFFF0A27E)
    val Sand = Color(0xFFD9BF9A)
}

val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF4E6B3E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE8CF),
    onPrimaryContainer = Color(0xFF1F2F17),
    inversePrimary = Color(0xFFA8C68F),
    secondary = Color(0xFFA4532E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4D9C6),
    onSecondaryContainer = Color(0xFF3D1E0E),
    tertiary = Color(0xFF7A5C3E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEFE0CC),
    onTertiaryContainer = Color(0xFF2E1F12),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFFBF7F0),
    onBackground = Color(0xFF2B2420),
    surface = Color(0xFFFFFCF7),
    onSurface = Color(0xFF2B2420),
    surfaceVariant = Color(0xFFEFE6DA),
    onSurfaceVariant = Color(0xFF5F5248),
    outline = Color(0xFF8A7B6E),
    outlineVariant = Color(0xFFD8CBBE),
    inverseSurface = Color(0xFF3A322C),
    inverseOnSurface = Color(0xFFF7F0E8),
    surfaceTint = Color(0xFF4E6B3E),
    surfaceBright = Color(0xFFFBF7F0),
    surfaceDim = Color(0xFFE7DDD0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF5EE),
    surfaceContainer = Color(0xFFF5EEE4),
    surfaceContainerHigh = Color(0xFFEFE6DA),
    surfaceContainerHighest = Color(0xFFE7DCCD),
)

val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFA8C68F),
    onPrimary = Color(0xFF1A2A12),
    primaryContainer = Color(0xFF34472B),
    onPrimaryContainer = Color(0xFFDDEBCB),
    inversePrimary = Color(0xFF4E6B3E),
    secondary = Color(0xFFF0A27E),
    onSecondary = Color(0xFF3B1A0B),
    secondaryContainer = Color(0xFF5A3424),
    onSecondaryContainer = Color(0xFFFBDCCB),
    tertiary = Color(0xFFD9BF9A),
    onTertiary = Color(0xFF3A2A17),
    tertiaryContainer = Color(0xFF4F3D28),
    onTertiaryContainer = Color(0xFFF3E3CB),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1A1714),
    onBackground = Color(0xFFF2EBE2),
    surface = Color(0xFF221E1A),
    onSurface = Color(0xFFF2EBE2),
    surfaceVariant = Color(0xFF3A332C),
    onSurfaceVariant = Color(0xFFCDBFB2),
    outline = Color(0xFF92857A),
    outlineVariant = Color(0xFF4F453D),
    inverseSurface = Color(0xFFF2EBE2),
    inverseOnSurface = Color(0xFF3A322C),
    surfaceTint = Color(0xFFA8C68F),
    surfaceBright = Color(0xFF3D352E),
    surfaceDim = Color(0xFF1A1714),
    surfaceContainerLowest = Color(0xFF151210),
    surfaceContainerLow = Color(0xFF201B17),
    surfaceContainer = Color(0xFF2A241F),
    surfaceContainerHigh = Color(0xFF332C26),
    surfaceContainerHighest = Color(0xFF3D352E),
)
