@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
package com.hcworks.madhvadvija.ui.theme


import android.content.Context
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hcworks.madhvadvija.R

/**
 * Typography (spec section 3). Baloo 2 is the UI face for Latin and Devanagari glyphs. Its file has no Kannada glyphs,
 * so Kannada runs use the bundled Noto Sans Kannada, and Devanagari runs use Noto Sans Devanagari (see [ScriptFonts]).
 */
object ScriptFonts {
    private var latin: FontFamily? = null
    private var kannada: FontFamily? = null
    private var devanagari: FontFamily? = null

    /** Call once before the first composition. Idempotent. */
    fun init(@Suppress("UNUSED_PARAMETER") context: Context) {
        if (latin != null) return
        latin = balooFamily()
        kannada = FontFamily(
            Font(R.font.noto_sans_kannada_regular, FontWeight.Normal),
            Font(R.font.noto_sans_kannada_semibold, FontWeight.SemiBold),
        )
        devanagari = FontFamily(
            Font(R.font.noto_sans_devanagari_regular, FontWeight.Normal),
            Font(R.font.noto_sans_devanagari_semibold, FontWeight.SemiBold),
        )
    }

    fun latinFamily(): FontFamily = latin ?: FontFamily.SansSerif

    /** The family for a string, by its script. Mixed text uses the script of its first letters. */
    fun familyFor(text: String): FontFamily = when {
        text.any { it in 'ಀ'..'೿' } -> kannada ?: latinFamily()
        text.any { it in 'ऀ'..'ॿ' } -> devanagari ?: latinFamily()
        else -> latinFamily()
    }

    private fun balooFamily(): FontFamily = FontFamily(
        Font(R.font.baloo2_variable, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
        Font(R.font.baloo2_variable, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
        Font(R.font.baloo2_variable, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
        Font(R.font.baloo2_variable, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    )
}

/** Material 3 type scale mapped to Baloo 2, sizes and line heights in sp (spec section 3). */
fun dvijaTypography(family: FontFamily): Typography {
    fun style(size: Int, line: Int, weight: FontWeight) = TextStyle(
        fontFamily = family,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = line.sp,
    )
    return Typography(
        displayLarge = style(57, 64, FontWeight.Normal),
        displayMedium = style(45, 52, FontWeight.Normal),
        displaySmall = style(36, 44, FontWeight.Normal),
        headlineLarge = style(32, 40, FontWeight.Normal),
        headlineMedium = style(28, 36, FontWeight.Normal),
        headlineSmall = style(24, 32, FontWeight.Normal),
        titleLarge = style(22, 28, FontWeight.Normal),
        titleMedium = style(16, 24, FontWeight.Medium),
        titleSmall = style(14, 20, FontWeight.Medium),
        bodyLarge = style(16, 24, FontWeight.Normal),
        bodyMedium = style(14, 20, FontWeight.Normal),
        bodySmall = style(12, 16, FontWeight.Normal),
        labelLarge = style(14, 20, FontWeight.Medium),
        labelMedium = style(12, 16, FontWeight.Medium),
        labelSmall = style(11, 16, FontWeight.Medium),
    )
}
