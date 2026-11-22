package com.hcworks.madhvadvija.domain

import java.util.Locale

/**
 * One day of Panchanga, with names as the source gives them, in upper case. [origin] says where it came from: a mutt's
 * daily page, or [PanchangaEstimate] when no page could be read.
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
    val origin: PanchangaOrigin = PanchangaOrigin.MANTRALAYA,
)

enum class PanchangaOrigin { MANTRALAYA, VYASARAJA, ESTIMATE }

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

    /**
     * Reads one day from the Vyasaraja Matha daily page, whose text is a run of "Label: value" pairs. The page shows
     * today only and ignores any date in the request, so the caller uses it for the current day. Returns null when the
     * tithi or masa is missing.
     */
    fun parseVyasaraja(html: String, date: String): PanchangaDay? {
        val text = html.replace(Regex("<[^>]+>"), " ").replace("&nbsp;", " ").replace(Regex("\\s+"), " ").trim()
        fun field(label: String, next: String): String? =
            Regex("$label:\\s*(.+?)\\s+$next:", RegexOption.IGNORE_CASE).find(text)?.groupValues?.get(1)
        val tithi = field("Tithi", "Vasara")
        val masa = field("Masa", "Paksha")
        if (tithi.isNullOrBlank() || masa.isNullOrBlank()) return null
        val samvatsara = field("Samvatsara", "Ayana")?.replace(Regex("(?i)^shri\\s+"), "")?.replace(Regex("(?i)\\s*samvatsara$"), "")
        val vara = field("Vasara", "Nakshatra")?.lowercase(Locale.US)
        return PanchangaDay(
            date = date,
            samvatsara = neat(samvatsara),
            ayana = neat(field("Ayana", "Rutu")),
            ritu = neat(field("Rutu", "Masa")),
            masa = neat(masa),
            paksha = neat(field("Paksha", "Tithi")),
            tithi = neat(tithi),
            vara = VYASARAJA_VARA[vara] ?: neat(vara),
            nakshatra = neat(field("Nakshatra", "Yoga")),
            yoga = neat(field("Yoga", "Karana")),
            origin = PanchangaOrigin.VYASARAJA,
        )
    }

    /** The Sanskrit weekday names on the Vyasaraja page, mapped to the names the app uses. */
    private val VYASARAJA_VARA = mapOf(
        "ravivara" to "SUNDAY", "somavara" to "MONDAY", "mangalavara" to "TUESDAY", "budhavara" to "WEDNESDAY",
        "guruvara" to "THURSDAY", "shukravara" to "FRIDAY", "shanivara" to "SATURDAY",
    )

    private fun find(text: String, pattern: String): String? =
        Regex(pattern, RegexOption.IGNORE_CASE).find(text)?.groupValues?.get(1)

    private fun neat(raw: String?): String =
        if (raw.isNullOrBlank()) "" else raw.replace("-", " ").uppercase(Locale.US)
}
