package com.paperdesk.launcher.tokens

import java.io.File
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contract for the Material 3 colour tokens (docs/split/DESIGN_TOKENS.md).
 *
 * - Light and dark define exactly the same roles, so no role is missing in one theme.
 * - Every text-on-background pair meets WCAG AA (4.5:1 for text).
 * - Values are #RRGGBB or #AARRGGBB; the retired accents never come back.
 *
 * Unit tests run in the module directory, so the resource paths are relative to dvija/.
 */
class TokenContractTest {

    private fun roles(path: String): Map<String, String> {
        val text = File(path).readText()
        val regex = Regex("""<color name="(md_theme_[A-Za-z]+)">([^<]+)</color>""")
        return regex.findAll(text).associate { it.groupValues[1] to it.groupValues[2].trim() }
    }

    private val light by lazy { roles("src/main/res/values/m3_colors.xml") }
    private val dark by lazy { roles("src/main/res/values-night/m3_colors.xml") }

    private fun channel(c: Int): Double {
        val v = c / 255.0
        return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }

    private fun luminance(hex: String): Double {
        val h = hex.removePrefix("#").let { if (it.length == 8) it.substring(2) else it }
        val r = h.substring(0, 2).toInt(16)
        val g = h.substring(2, 4).toInt(16)
        val b = h.substring(4, 6).toInt(16)
        return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)
    }

    private fun contrast(a: String, b: String): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    @Test
    fun lightAndDark_defineTheSameRoles() {
        assertEquals(light.keys.sorted(), dark.keys.sorted())
    }

    @Test
    fun everyRole_isAHexColour() {
        (light.values + dark.values).forEach { value ->
            assertTrue("not a hex colour: $value", Regex("""#[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?""").matches(value))
        }
    }

    @Test
    fun retiredAccents_areGone() {
        val retired = setOf("#FF4F18", "#BA4E00", "#A93408", "#FF9B17", "#FFE4DC", "#4A2115", "#FFA68B")
        val used = (light.values + dark.values).map { it.uppercase().take(7) }.filter { it in retired }
        assertTrue("retired colour still in use: $used", used.isEmpty())
    }

    @Test
    fun textPairs_meetWcagAa_inBothThemes() {
        val pairs = listOf(
            "md_theme_onPrimary" to "md_theme_primary",
            "md_theme_onPrimaryContainer" to "md_theme_primaryContainer",
            "md_theme_onSecondary" to "md_theme_secondary",
            "md_theme_onTertiary" to "md_theme_tertiary",
            "md_theme_onError" to "md_theme_error",
            "md_theme_onSurface" to "md_theme_surface",
            "md_theme_onSurface" to "md_theme_surfaceContainer",
            "md_theme_onSurface" to "md_theme_surfaceContainerHigh",
            "md_theme_onSurfaceVariant" to "md_theme_surfaceVariant",
            "md_theme_onSurfaceVariant" to "md_theme_surfaceContainer",
            "md_theme_onBackground" to "md_theme_background",
            "md_theme_primary" to "md_theme_background",
        )
        listOf("light" to light, "dark" to dark).forEach { (name, map) ->
            pairs.forEach { (text, bg) ->
                val ratio = contrast(map.getValue(text), map.getValue(bg))
                assertTrue("$name: $text on $bg is ${"%.2f".format(ratio)}:1 (needs 4.5)", ratio >= 4.5)
            }
        }
    }
}
