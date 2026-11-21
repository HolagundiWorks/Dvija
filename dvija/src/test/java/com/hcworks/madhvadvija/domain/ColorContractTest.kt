package com.hcworks.madhvadvija.domain

import androidx.compose.ui.graphics.Color
import com.hcworks.madhvadvija.designsystem.AlertKind
import com.hcworks.madhvadvija.designsystem.CarbonLight
import com.hcworks.madhvadvija.designsystem.container
import com.hcworks.madhvadvija.designsystem.onContainer
import com.hcworks.madhvadvija.designsystem.solid
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WCAG AA (4.5:1) for every text pair of the single theme (IBM Carbon, white), and for the alert colours used as
 * chip text. Icon contrast (3:1) is checked for the alert solids on white.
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

    @Test
    fun carbonLight_meetsWcagAaForTextPairs() {
        val scheme = CarbonLight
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
            assertTrue("carbon $label is ${"%.2f".format(ratio)}:1 (needs 4.5)", ratio >= 4.5)
        }
    }

    @Test
    fun alertText_meetsWcagAaOnItsContainer() {
        AlertKind.entries.forEach { kind ->
            val ratio = contrast(kind.onContainer(), kind.container())
            assertTrue("$kind text is ${"%.2f".format(ratio)}:1 (needs 4.5)", ratio >= 4.5)
        }
    }

    @Test
    fun alertSolid_meetsGraphicContrastOnWhite() {
        // Icons need 3:1. Warning is shown as text on its container, so only the others are icons.
        listOf(AlertKind.SUCCESS, AlertKind.INFO, AlertKind.ERROR).forEach { kind ->
            val ratio = contrast(kind.solid(), CarbonLight.surface)
            assertTrue("$kind icon is ${"%.2f".format(ratio)}:1 (needs 3)", ratio >= 3.0)
        }
    }
}
