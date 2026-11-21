package com.hcworks.madhvadvija.domain

import androidx.compose.ui.graphics.Color
import com.hcworks.madhvadvija.designsystem.DarkColors
import com.hcworks.madhvadvija.designsystem.LightColors
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WCAG AA (4.5:1) for text pairs in both themes (spec section 3 and 16). The palette lives in ui/theme/Color.kt.
 */
class ColorContractTest {

    private fun channel(c: Float): Double {
        val v = c.toDouble()
        return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }

    private fun luminance(c: Color): Double = 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)

    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private fun check(name: String, scheme: androidx.compose.material3.ColorScheme) {
        // (label, background, foreground)
        val pairs = listOf(
            Triple("onPrimary/primary", scheme.primary, scheme.onPrimary),
            Triple("onPrimaryContainer/primaryContainer", scheme.primaryContainer, scheme.onPrimaryContainer),
            Triple("onSecondary/secondary", scheme.secondary, scheme.onSecondary),
            Triple("onTertiary/tertiary", scheme.tertiary, scheme.onTertiary),
            Triple("onError/error", scheme.error, scheme.onError),
            Triple("onSurface/surface", scheme.surface, scheme.onSurface),
            Triple("onSurface/surfaceContainer", scheme.surfaceContainer, scheme.onSurface),
            Triple("onSurfaceVariant/surfaceVariant", scheme.surfaceVariant, scheme.onSurfaceVariant),
            Triple("onSurfaceVariant/surfaceContainer", scheme.surfaceContainer, scheme.onSurfaceVariant),
            Triple("onBackground/background", scheme.background, scheme.onBackground),
            Triple("primary/background", scheme.background, scheme.primary),
        )
        pairs.forEach { (label, background, foreground) ->
            val ratio = contrast(foreground, background)
            assertTrue("$name $label is ${"%.2f".format(ratio)}:1 (needs 4.5)", ratio >= 4.5)
        }
    }

    @Test
    fun lightTheme_meetsWcagAaForTextPairs() = check("light", LightColors)

    @Test
    fun darkTheme_meetsWcagAaForTextPairs() = check("dark", DarkColors)
}
