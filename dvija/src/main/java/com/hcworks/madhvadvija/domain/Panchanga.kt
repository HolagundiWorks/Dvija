package com.hcworks.madhvadvija.domain

/**
 * Panchanga data for one publisher and one samvatsara. Pure Kotlin.
 *
 * The bundled Sringeri file is cross-checked but not yet marked "verified": every row has reviewRequired = true. By the
 * owner's decision, the Resources screen shows it as calendar data with its source and review status. It contains no
 * procedure or mantra (spec sections 6 and 16).
 */

/**
 * A tithi, nakshatra, yoga or karana with the ghati and vighati values printed for it. [name] is null when it could not
 * be confirmed. Ghati count from sunrise: 1 ghati = 24 minutes, 1 vighati = 24 seconds (60 ghati = 24 hours).
 * [endTime] is the clock time ("HH:mm", 24-hour) for tithi and nakshatra; [dayOffset] is 1 when that time falls after
 * midnight, on the next civil date.
 */
data class PanchangaSpan(
    val name: String?,
    val ghati: Int,
    val vighati: Int,
    val endTime: String? = null,
    val dayOffset: Int? = null,
    /** The name in Kannada, in the publisher's spelling. */
    val nameKn: String? = null,
) {
    /** True when the end time falls after midnight, on the next civil date. */
    val isNextDay: Boolean get() = dayOffset == 1
}

data class PanchangaDay(
    /** Local date, "yyyy-MM-dd". */
    val date: String,
    val weekday: String,
    val masa: String,
    val paksha: String,
    val sourcePage: Int,
    val tithis: List<PanchangaSpan>,
    val nakshatras: List<PanchangaSpan>,
    /** Yoga and karana are provisional: the extraction has values but no names. */
    val yoga: PanchangaSpan?,
    val karana: PanchangaSpan?,
    val reviewRequired: Boolean,
    /** Sunrise and sunset ("HH:mm", IST) from the publisher's digital data; null where it has no row. */
    val sunrise: String? = null,
    val sunset: String? = null,
    /** Masa and paksha in Kannada, in the publisher's spelling. */
    val masaKn: String? = null,
    val pakshaKn: String? = null,
)

data class PanchangaYear(
    val publisher: String,
    val samvatsara: String,
    val calculationMethod: String,
    val status: String,
    val days: List<PanchangaDay>,
    /** The panchanga's title and samvatsara in Kannada, from the printed cover. */
    val publisherKn: String? = null,
    val samvatsaraKn: String? = null,
) {
    val isVerified: Boolean get() = status == STATUS_VERIFIED

    companion object {
        const val STATUS_VERIFIED = "verified"
    }
}

object PanchangaRules {
    const val MAX_GHATI = 60
    const val MAX_VIGHATI = 59

    private val WEEKDAYS = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    /** The English weekday of a local date ("yyyy-MM-dd"), from java.util.Calendar (works on API 25). */
    fun weekdayOf(date: String): String {
        val (y, m, d) = date.split("-").map { it.toInt() }
        val cal = java.util.Calendar.getInstance().apply {
            clear()
            set(y, m - 1, d, 12, 0, 0)
        }
        return WEEKDAYS[cal.get(java.util.Calendar.DAY_OF_WEEK) - 1]
    }

    /** Problems in the data: an empty list means the structure is consistent. Values are not judged here. */
    fun problems(year: PanchangaYear): List<String> {
        val found = mutableListOf<String>()
        year.days.forEachIndexed { index, day ->
            if (index > 0 && DashboardLogic.shiftDate(year.days[index - 1].date, 1) != day.date) {
                found += "${day.date}: not the day after ${year.days[index - 1].date}"
            }
            if (weekdayOf(day.date) != day.weekday) {
                found += "${day.date}: weekday ${day.weekday} does not match the calendar"
            }
            val spans = day.tithis + day.nakshatras + listOfNotNull(day.yoga, day.karana)
            spans.forEach { span ->
                if (span.ghati !in 0..MAX_GHATI || span.vighati !in 0..MAX_VIGHATI) {
                    found += "${day.date}: ghati ${span.ghati} or vighati ${span.vighati} out of range"
                }
                if (span.dayOffset != null && span.dayOffset !in 0..1) {
                    found += "${day.date}: day offset ${span.dayOffset} out of range"
                }
            }
        }
        return found
    }
}
