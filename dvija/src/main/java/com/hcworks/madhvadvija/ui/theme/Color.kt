package com.hcworks.madhvadvija.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Board palette (brand identity board, supersedes the bundle palette):
//   Burnt Orange #8C2F06 · Amber Orange #F59E0B · Ivory #FFF8E8 · Ink #211713.
// Semantic neutrals and success follow the Final Developer Specification section 3. The remaining Material 3 roles
// are completed here with tones tested by ColorContractTest (WCAG AA for text pairs).

object BrandPalette {
    val BurntOrange = Color(0xFF8C2F06)
    val AmberOrange = Color(0xFFF59E0B)
    val Ivory = Color(0xFFFFF8E8)
    val Ink = Color(0xFF211713)
}

val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF8C2F06),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF6E1D3),
    onPrimaryContainer = Color(0xFF3A1203),
    inversePrimary = Color(0xFFFFB18C),
    secondary = Color(0xFF6B5A50),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF1E4DB),
    onSecondaryContainer = Color(0xFF2A1D16),
    tertiary = Color(0xFF386847),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCDEBD4),
    onTertiaryContainer = Color(0xFF0B2814),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFFFFCF8),
    onBackground = Color(0xFF211713),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF211713),
    surfaceVariant = Color(0xFFFFF1E4),
    onSurfaceVariant = Color(0xFF685A52),
    outline = Color(0xFF857468),
    outlineVariant = Color(0xFFD9CBC2),
    inverseSurface = Color(0xFF362F2B),
    inverseOnSurface = Color(0xFFFBF1EA),
    surfaceTint = Color(0xFF8C2F06),
    surfaceBright = Color(0xFFFFFCF8),
    surfaceDim = Color(0xFFE8DDD3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF9F3),
    surfaceContainer = Color(0xFFFBF2EA),
    surfaceContainerHigh = Color(0xFFF5EADF),
    surfaceContainerHighest = Color(0xFFEFE2D6),
)

val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFF59E0B),
    onPrimary = Color(0xFF211713),
    primaryContainer = Color(0xFF4A2A08),
    onPrimaryContainer = Color(0xFFFFE3B0),
    inversePrimary = Color(0xFF8C2F06),
    secondary = Color(0xFFD7C3B8),
    onSecondary = Color(0xFF3B2D25),
    secondaryContainer = Color(0xFF4F4037),
    onSecondaryContainer = Color(0xFFF5DFD2),
    tertiary = Color(0xFFA4D6B1),
    onTertiary = Color(0xFF0D3A1D),
    tertiaryContainer = Color(0xFF1F5130),
    onTertiaryContainer = Color(0xFFC0F0CE),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF171310),
    onBackground = Color(0xFFF5EDE6),
    surface = Color(0xFF241D19),
    onSurface = Color(0xFFF5EDE6),
    surfaceVariant = Color(0xFF332720),
    onSurfaceVariant = Color(0xFFC7B9AF),
    outline = Color(0xFF8F8178),
    outlineVariant = Color(0xFF64554B),
    inverseSurface = Color(0xFFF5EDE6),
    inverseOnSurface = Color(0xFF362F2B),
    surfaceTint = Color(0xFFF59E0B),
    surfaceBright = Color(0xFF3B322C),
    surfaceDim = Color(0xFF171310),
    surfaceContainerLowest = Color(0xFF120E0C),
    surfaceContainerLow = Color(0xFF1D1714),
    surfaceContainer = Color(0xFF241D19),
    surfaceContainerHigh = Color(0xFF2C231F),
    surfaceContainerHighest = Color(0xFF382E28),
)
