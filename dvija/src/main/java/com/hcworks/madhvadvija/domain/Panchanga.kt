package com.hcworks.madhvadvija.domain

import java.util.Locale

/**
 * One day of Panchanga. Usually from the Sri Raghavendra Swami Matha (Mantralaya) daily page, with names as the source
 * gives them, in upper case. When the page cannot be read, the day comes from [PanchangaEstimate] and [isEstimate] is
 * true. The other mutts have no verified live source yet.
 */
data class PanchangaDay(
    val date: String,
    val samvatsara: String,
    val ayana: String,
    val ritu: String,
    val masa: String,
    val paksha: String,
    val tithi: String,
    val vara: String,
    val nakshatra: String,
    val yoga: String,
    val isEstimate: Boolean = false,
)

object PanchangaParser {

    /**
     * Reads one day from the page's text block. Returns null when the page is not a Panchanga page or the tithi or
     * masa is missing, so nothing is shown rather than a guessed value.
     */
    fun parseSrs(html: String, date: String): PanchangaDay? {
        val block = Regex("<div><p>(.*?)</p></div>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            .find(html)?.groupValues?.get(1)
        val text = (block ?: html)
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace(Regex("[,\\s]+"), " ")
            .trim()
        if (!text.contains("Tithou", ignoreCase = true)) return null
        val tithi = find(text, "(\\S+)\\s+Shubha\\s+Tithou")
        val masa = find(text, "(\\S+?)Mase")
        if (tithi.isNullOrBlank() || masa.isNullOrBlank()) return null
        return PanchangaDay(
            date = date,
            samvatsara = neat(find(text, "(?:Sri\\s+)?(\\S+?)samvatsare")),
            ayana = neat(find(text, "(Dakshinayaana|Dakshinayana|Uttarayana\\w*)")).replace("DAKSHINAYAANA", "DAKSHINAYANA"),
            ritu = neat(find(text, "(Vasanta|Grishma|Varsha|Sharad|Hemanta|Shishira|Sisira)Rutu")),
            masa = neat(masa).replace("SHRAAVANA", "SHRAVANA"),
            paksha = neat(find(text, "(Shukla|Krishna)Pakshe")),
            tithi = neat(tithi),
            vara = neat(find(text, "(Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday)")),
            nakshatra = neat(find(text, "(\\S+)\\s+Nakshatre")).replace("SHRAAVANA", "SHRAVANA"),
            yoga = neat(find(text, "(\\S+)\\s+Yoge")),
        )
    }

    private fun find(text: String, pattern: String): String? =
        Regex(pattern, RegexOption.IGNORE_CASE).find(text)?.groupValues?.get(1)

    private fun neat(raw: String?): String =
        if (raw.isNullOrBlank()) "" else raw.replace("-", " ").uppercase(Locale.US)
}
