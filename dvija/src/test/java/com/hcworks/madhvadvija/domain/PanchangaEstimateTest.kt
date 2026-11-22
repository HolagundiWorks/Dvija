package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PanchangaEstimateTest {

    @Test
    fun invalidDate_givesNothing() {
        assertNull(PanchangaEstimate.forDate("2026-13-01"))
        assertNull(PanchangaEstimate.forDate("2026-02-30"))
        assertNull(PanchangaEstimate.forDate("21/11/2026"))
    }

    @Test
    fun everyFieldIsFilled_andMarkedAsEstimate() {
        val day = estimate("2026-11-21")
        assertEquals("2026-11-21", day.date)
        assertEquals(PanchangaOrigin.ESTIMATE, day.origin)
        listOf(day.samvatsara, day.ayana, day.ritu, day.masa, day.paksha, day.tithi, day.vara, day.nakshatra, day.yoga)
            .forEach { assertTrue(it.isNotBlank()) }
    }

    @Test
    fun weekday_isTheRealWeekday() {
        // 21 Nov 2026 is a Saturday; 1 Nov 2026 is a Sunday.
        assertEquals("SATURDAY", PanchangaEstimate.forDate("2026-11-21")?.vara)
        assertEquals("SUNDAY", PanchangaEstimate.forDate("2026-11-01")?.vara)
    }

    @Test
    fun paksha_agreesWithTithi() {
        // Shukla runs to Purnima; Krishna runs to Amavasya. A day cannot be Shukla Amavasya or Krishna Purnima.
        for (offset in 0 until 60) {
            val date = shift("2026-11-01", offset)
            val day = estimate(date)
            if (day.paksha == "SHUKLA") assertFalse(date, day.tithi == "AMAVASYA")
            if (day.paksha == "KRISHNA") assertFalse(date, day.tithi == "PURNIMA")
        }
    }

    /**
     * Four days from the Mantralaya daily page (fetched 22 Nov 2026). The estimate is compared on tithi, paksha, weekday
     * and the first four letters of the nakshatra, because the two spell some names differently. This is a check of
     * the port, not an accuracy claim: the estimate is only approximate.
     */
    @Test
    fun agreesWithMantralayaOnSampledDays() {
        val samples = listOf(
            Sample("2026-11-01", "KRISHNA", "SAPTAMI", "SUNDAY", "PUNA"),
            Sample("2026-11-10", "SHUKLA", "PRATIPADA", "TUESDAY", "VISH"),
            Sample("2026-11-15", "SHUKLA", "SHASHTHI", "SUNDAY", "UTTA"),
            Sample("2026-12-01", "KRISHNA", "ASHTAMI", "TUESDAY", "MAGH"),
        )
        samples.forEach { s ->
            val day = estimate(s.date)
            assertEquals("paksha ${s.date}", s.paksha, day.paksha)
            assertEquals("tithi ${s.date}", s.tithi.take(3), day.tithi.take(3))
            assertEquals("vara ${s.date}", s.vara, day.vara)
        }
        val nakshatraMismatches = samples
            .filter { estimate(it.date).nakshatra.take(4) != it.nakshatra }
            .map { "${it.date}: estimate ${estimate(it.date).nakshatra}, Mantralaya ${it.nakshatra}" }
        // Known limit, pinned on purpose: 1 Nov 2026 is close to the Punarvasu/Pushya boundary, and the estimate's
        // low-precision moon puts it in Pushya. If this list changes, look at the estimate before accepting it.
        assertEquals(
            "nakshatra mismatches",
            listOf("2026-11-01: estimate PUSHYA, Mantralaya PUNA"),
            nakshatraMismatches,
        )
    }

    private fun estimate(date: String): PanchangaDay =
        requireNotNull(PanchangaEstimate.forDate(date)) { "no estimate for $date" }

    private data class Sample(val date: String, val paksha: String, val tithi: String, val vara: String, val nakshatra: String)

    private fun shift(date: String, days: Int): String {
        val parts = date.split("-").map { it.toInt() }
        val cal = java.util.Calendar.getInstance().apply {
            clear()
            set(parts[0], parts[1] - 1, parts[2], 6, 0, 0)
            add(java.util.Calendar.DAY_OF_MONTH, days)
        }
        return String.format(java.util.Locale.US, "%04d-%02d-%02d", cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH) + 1, cal.get(java.util.Calendar.DAY_OF_MONTH))
    }
}
