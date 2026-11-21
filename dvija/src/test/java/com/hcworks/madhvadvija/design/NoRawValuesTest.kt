package com.hcworks.madhvadvija.design

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Strict design-token rule. Everything visual in the app is inherited from the design system:
 * - Kotlin UI code (app and design system): no numbers, colours, shapes, borders, typography, alpha, elevation,
 *   clip, shadow or brushes written inline. Token sources are exempt: Tokens.kt, Color.kt and Type.kt.
 * - XML resources: no raw dp, sp or hex colour outside the token files (tokens_*.xml). Vector path data and viewport
 *   numbers are artwork, not design values, and are exempt.
 * Logic (non-UI) code may use numbers; it is not in scope.
 */
class NoRawValuesTest {

    private val exemptKotlin = setOf("Tokens.kt", "Color.kt", "Type.kt", "Patterns.kt")

    private val kotlinRules = listOf(
        "number" to Regex("""\b\d"""),
        "colour" to Regex("""Color\(|Color\.(?!Unspecified)"""),
        "shape" to Regex("""RoundedCornerShape\(|CircleShape|RectangleShape|CutCornerShape|\bShape\("""),
        "border" to Regex("""BorderStroke\((?!Border\.|if \(isSelected\) Border\.)"""),
        "typography" to Regex("""FontWeight\.|fontSize|lineHeight|TextStyle\(|FontFamily"""),
        "clip-shadow" to Regex("""\.clip\(|\.shadow\("""),
        "alpha-elevation" to Regex("""\.alpha\(|alpha\s*=|[Ee]levation"""),
        "brush" to Regex("""Brush\."""),
    )

    private val xmlRule = Regex("""#[0-9A-Fa-f]{6,8}\b|\d+(\.\d+)?(dp|sp)\b""")

    private fun kotlinOffences(roots: List<File>): List<String> {
        val offences = mutableListOf<String>()
        roots.forEach { root ->
            root.walkTopDown().filter { it.isFile && it.extension == "kt" && it.name !in exemptKotlin }.forEach { file ->
                val lines = file.readLines()
                val isUi = lines.any { it.startsWith("import androidx.compose") }
                lines.forEachIndexed { index, raw ->
                    val trimmed = raw.trimStart()
                    if (trimmed.startsWith("*") || trimmed.startsWith("/*") || trimmed.startsWith("//")) return@forEachIndexed
                    val code = raw.replace(Regex("\"(\\\\.|[^\"\\\\])*\""), "\"\"").replace(Regex("//.*$"), "")
                    kotlinRules.forEach { (name, rule) ->
                        if (name == "number" && !isUi) return@forEach
                        if (rule.containsMatchIn(code)) offences += "${file.name}:${index + 1} [$name] ${raw.trim()}"
                    }
                }
            }
        }
        return offences
    }

    private fun xmlOffences(roots: List<File>): List<String> {
        val offences = mutableListOf<String>()
        roots.forEach { root ->
            root.walkTopDown().filter { it.isFile && it.extension == "xml" && !it.name.startsWith("tokens_") }.forEach { file ->
                file.readLines().forEachIndexed { index, line ->
                    if (line.contains("pathData") || line.contains("viewport")) return@forEachIndexed
                    if (xmlRule.containsMatchIn(line)) offences += "${file.name}:${index + 1} [xml] ${line.trim()}"
                }
            }
        }
        return offences
    }

    @Test
    fun everyVisualValueComesFromTokens() {
        val kotlinRoots = listOf(File("src/main/java"), File("../designsystem/src/main/java"))
        val xmlRoots = listOf(File("src/main/res"), File("../designsystem/src/main/res"))
        val scanned = kotlinRoots.sumOf { root -> root.walkTopDown().count { it.isFile && it.extension == "kt" } }
        assertTrue("The scan found no Kotlin source files; the test would pass without checking anything.", scanned > 10)
        val offences = kotlinOffences(kotlinRoots) + xmlOffences(xmlRoots)
        assertTrue("Visual values outside the design tokens:\n" + offences.joinToString("\n"), offences.isEmpty())
    }
}
