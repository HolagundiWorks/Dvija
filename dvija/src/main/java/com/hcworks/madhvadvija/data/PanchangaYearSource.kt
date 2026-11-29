package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.PanchangaYear

/**
 * Chooses which copy of a published panchanga year to show. Pure Kotlin, so it is unit-tested.
 *
 * Order: the copy just downloaded from the Panchanga API, then the last good download saved on the device, then the
 * copy bundled in the app. A copy is used only if it reads and is from the same publisher and samvatsara as the bundled
 * one, so a wrong or broken response never replaces good data.
 */
object PanchangaYearSource {

    enum class Origin { API, SAVED, BUNDLED }

    class Choice(val year: PanchangaYear, val json: String, val origin: Origin)

    fun choose(downloaded: String?, saved: String?, bundled: String): Choice {
        val reference = PanchangaReader.read(bundled)
        fun accept(json: String?, origin: Origin): Choice? {
            if (json.isNullOrBlank()) return null
            val year = runCatching { PanchangaReader.read(json) }.getOrNull() ?: return null
            val sameYear = year.publisher == reference.publisher && year.samvatsara == reference.samvatsara
            return if (sameYear && year.days.isNotEmpty()) Choice(year, json, origin) else null
        }
        return accept(downloaded, Origin.API)
            ?: accept(saved, Origin.SAVED)
            ?: Choice(reference, bundled, Origin.BUNDLED)
    }
}
