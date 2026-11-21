package com.hcworks.madhvadvija.design

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Design system rule: the app uses tokens only. The app source must not contain raw dp or sp sizes, colour literals,
 * corner or border values. Those values live in the design system module (tokens, theme and fonts).
 */
class NoRawValuesTest {

    private val rules = listOf(
        "raw dp" to Regex("""(?<![\w.])\d+(\.\d+)?\.dp\b"""),
        "raw sp" to Regex("""(?<![\w.])\d+(\.\d+)?\.sp\b"""),
        "colour literal" to Regex("""Color\(0x"""),
        "corner literal" to Regex("""RoundedCornerShape\("""),
        "border literal" to Regex("""BorderStroke\(\s*\d"""),
    )

    @Test
    fun appSourceUsesOnlyTokens() {
        val offences = mutableListOf<String>()
        var scanned = 0
        File("src/main/java").walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { file ->
            scanned++
            file.readLines().forEachIndexed { index, line ->
                rules.forEach { (name, rule) ->
                    if (rule.containsMatchIn(line)) offences += "${file.name}:${index + 1} $name: ${line.trim()}"
                }
            }
        }
        assertTrue("The scan found no source files; the test would pass without checking anything.", scanned > 10)
        assertTrue("Raw design values in app code:\n" + offences.joinToString("\n"), offences.isEmpty())
    }
}
