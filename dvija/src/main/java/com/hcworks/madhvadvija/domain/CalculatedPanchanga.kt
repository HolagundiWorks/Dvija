package com.hcworks.madhvadvija.domain

import java.text.SimpleDateFormat
import java.util.Locale

/**
 * A panchanga day calculated by the Panchanga API (Drigganita, Swiss Ephemeris), for one place. It is shown beside the
 * Sringeri panchanga, labelled, and never mixed with it: the two follow different calculations. Pure Kotlin.
 */

/** One tithi, nakshatra, yoga or karana in the day. [endTime] is null when it continues past the next sunrise. */
data class CalculatedSegment(
    val key: String?,
    val nameKn: String?,
    /** "HH:mm" in the place's time zone. */
    val endTime: String?,
    /** 1 when the end falls after midnight, on the next civil date. */
    val dayOffset: Int?,
    /** Ghati and vighati from sunrise to the end (1 ghati = 24 minutes, 1 vighati = 24 seconds). */
    val ghati: Int?,
    val vighati: Int?,
) {
    val isNextDay: Boolean get() = dayOffset == 1
}

data class CalculatedPanchangaDay(
    val date: String,
    /** "HH:mm" in the place's time zone. */
    val sunrise: String,
    val sunset: String,
    val pakshaKn: String?,
    val tithis: List<CalculatedSegment>,
    val nakshatras: List<CalculatedSegment>,
    val yogas: List<CalculatedSegment>,
    val karanas: List<CalculatedSegment>,
    val method: String,
    val ayanamsha: String,
    /** The API's review status for the calculation ("pending" until reviewed). */
    val verificationStatus: String,
    /** A festival label in Kannada from the API's festival list, with that list's review status. */
    val festivalKn: String? = null,
    val festivalStatus: String? = null,
)

object PanchangaCalculation {

    private const val SECONDS_PER_VIGHATI = 24L
    private const val VIGHATI_PER_GHATI = 60L

    /** A transition: the time it happens (ISO 8601 with offset) and the key of the element it enters. */
    data class Transition(val at: String, val enters: String?)

    /**
     * The segments of one element for the day: the element in effect at sunrise, then one for each transition. Each
     * segment ends at the next transition; the last continues past the next sunrise, so its end is null.
     */
    fun segments(
        date: String,
        sunrise: String,
        atSunrise: String?,
        transitions: List<Transition>,
        kannada: (String) -> String?,
    ): List<CalculatedSegment> {
        val keys = listOf(atSunrise) + transitions.map { it.enters }
        return keys.mapIndexed { index, key ->
            val end = transitions.getOrNull(index)?.at
            val elapsed = end?.let { elapsedVighati(sunrise, it) }
            CalculatedSegment(
                key = key,
                nameKn = key?.let(kannada),
                endTime = end?.let(::clock),
                dayOffset = end?.let { dayOffset(date, it) },
                ghati = elapsed?.let { (it / VIGHATI_PER_GHATI).toInt() },
                vighati = elapsed?.let { (it % VIGHATI_PER_GHATI).toInt() },
            )
        }
    }

    /** The local clock time of an ISO 8601 timestamp, as written in it ("2026-12-01T00:12:11+05:30" gives "00:12"). */
    fun clock(iso: String): String = iso.substring(CLOCK_START, CLOCK_END)

    /** 0 when [iso] falls on [date], 1 on the next date, otherwise the difference in days (dates as written). */
    fun dayOffset(date: String, iso: String): Int {
        var day = date
        val target = iso.substring(0, DATE_END)
        for (offset in 0..MAX_OFFSET) {
            if (day == target) return offset
            day = DashboardLogic.shiftDate(day, 1)
        }
        return MAX_OFFSET
    }

    /** Whole vighati from [from] to [to] (both ISO 8601 with offsets). */
    fun elapsedVighati(from: String, to: String): Long =
        (epochSeconds(to) - epochSeconds(from)).coerceAtLeast(0L) / SECONDS_PER_VIGHATI

    private fun epochSeconds(iso: String): Long {
        val format = SimpleDateFormat(if (iso.length > FRACTION_LENGTH) ISO_MILLIS else ISO_SECONDS, Locale.US)
        return (format.parse(iso) ?: error("Not an ISO 8601 time: $iso")).time / MILLIS
    }

    private const val CLOCK_START = 11
    private const val CLOCK_END = 16
    private const val DATE_END = 10
    private const val MAX_OFFSET = 2
    private const val MILLIS = 1000L
    private const val FRACTION_LENGTH = 25
    private const val ISO_MILLIS = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX"
    private const val ISO_SECONDS = "yyyy-MM-dd'T'HH:mm:ssXXX"
}
