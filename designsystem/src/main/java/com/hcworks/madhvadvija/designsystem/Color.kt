package com.hcworks.madhvadvija.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Colour tokens, from the IBM Carbon design system (white theme, v10 token names). This file is the only place
// with colour values. The app uses MaterialTheme roles and AlertKind; it never writes a colour.
// IBM Blue 60 (#0F62FE) is the accent.

/** Carbon grey and blue scale (raw values). */
object CarbonPalette {
    val Gray10 = Color(0xFFF4F4F4)
    val Gray20 = Color(0xFFE0E0E0)
    val Gray30 = Color(0xFFC6C6C6)
    val Gray50 = Color(0xFF8D8D8D)
    val Gray70 = Color(0xFF525252)
    val Gray80 = Color(0xFF393939)
    val Gray100 = Color(0xFF161616)
    val White = Color(0xFFFFFFFF)
    val Blue10 = Color(0xFFEDF5FF)
    val Blue20 = Color(0xFFD0E2FF)
    val Blue70 = Color(0xFF0043CE)
    val Blue60 = Color(0xFF0F62FE)
    val Blue80 = Color(0xFF002D9C)
    val Blue100 = Color(0xFF001D6C)
    val Blue40 = Color(0xFF78A9FF)
    val Red10 = Color(0xFFFFF1F1)
    val Red20 = Color(0xFFFFD7D9)
    val Red60 = Color(0xFFDA1E28)
    val Red70 = Color(0xFFA2191F)
    val Green10 = Color(0xFFDEFBE6)
    val Green20 = Color(0xFFA7F0BA)
    val Green50 = Color(0xFF24A148)
    val Green60 = Color(0xFF198038)
    val Green80 = Color(0xFF0E6027)
    val Yellow10 = Color(0xFFFCF4D6)
    val Yellow30 = Color(0xFFF1C21B)
}

/** Alert colours (Carbon support colours): a solid tone, plus a container and its text colour. */
object CarbonAlert {
    val SuccessSolid = Color(0xFF24A148)
    val SuccessContainer = Color(0xFFDEFBE6)
    val SuccessOnContainer = Color(0xFF0E6027)
    val WarningSolid = Color(0xFFF1C21B)
    /** Warning as an icon on white (3:1 for graphics; the solid yellow is too light for an icon). */
    val WarningIcon = Color(0xFF8E6A00)
    val WarningContainer = Color(0xFFFCF4D6)
    val WarningOnContainer = Color(0xFF161616)
    val InfoSolid = Color(0xFF0043CE)
    val InfoContainer = Color(0xFFEDF5FF)
    val InfoOnContainer = Color(0xFF0043CE)
    val ErrorSolid = Color(0xFFDA1E28)
    val ErrorContainer = Color(0xFFFFF1F1)
    val ErrorOnContainer = Color(0xFFA2191F)
}

/** The single theme: Carbon white. Every Material role is mapped to a Carbon token. */
val CarbonLight: ColorScheme = lightColorScheme(
    primary = Color(0xFF0F62FE),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD0E2FF),
    onPrimaryContainer = Color(0xFF001D6C),
    inversePrimary = Color(0xFF78A9FF),
    secondary = Color(0xFF393939),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE0E0E0),
    onSecondaryContainer = Color(0xFF161616),
    tertiary = Color(0xFF198038),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFA7F0BA),
    onTertiaryContainer = Color(0xFF0E6027),
    error = Color(0xFFDA1E28),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFD7D9),
    onErrorContainer = Color(0xFFA2191F),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF161616),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF161616),
    surfaceVariant = Color(0xFFF4F4F4),
    onSurfaceVariant = Color(0xFF525252),
    outline = Color(0xFF8D8D8D),
    outlineVariant = Color(0xFFE0E0E0),
    inverseSurface = Color(0xFF393939),
    inverseOnSurface = Color(0xFFF4F4F4),
    surfaceTint = Color(0xFF0F62FE),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE0E0E0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF4F4F4),
    surfaceContainerHigh = Color(0xFFE8E8E8),
    surfaceContainerHighest = Color(0xFFE0E0E0),
)
