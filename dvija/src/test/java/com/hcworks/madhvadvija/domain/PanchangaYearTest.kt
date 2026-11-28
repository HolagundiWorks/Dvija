package com.hcworks.madhvadvija.domain

import com.hcworks.madhvadvija.data.PanchangaReader
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The bundled Sringeri Sharada Peetham panchanga 2026-27 (draft extraction). */
class PanchangaYearTest {

    private val year: PanchangaYear by lazy {
        PanchangaReader.read(File("src/main/assets/panchanga/sringeri_panchanga_2026_27.json").readText(Charsets.UTF_8))
    }

    @Test
    fun readsTheWholeYearInOrder() {
        assertEquals("Sringeri Sharada Peetham", year.publisher)
        assertEquals("Paraabhava", year.samvatsara)
        assertEquals(385, year.days.size)
        assertEquals("2026-03-19", year.days.first().date)
        assertEquals("2027-04-07", year.days.last().date)
    }

    @Test
    fun structureIsConsistent() {
        assertEquals(emptyList<String>(), PanchangaRules.problems(year))
    }

    @Test
    fun draftIsNotMarkedVerifiedAndEveryRowNeedsReview() {
        assertFalse(year.isVerified)
        assertTrue(year.days.all { it.reviewRequired })
    }

    @Test
    fun knownGapsAreKeptAsNullsNotInvented() {
        // Three days have no tithi, one has no yoga and six have no karana in the source.
        assertEquals(3, year.days.count { it.tithis.isEmpty() })
        assertEquals(1, year.days.count { it.yoga == null })
        assertEquals(6, year.days.count { it.karana == null })
        // Yoga and karana carry numbers only; the names were not read.
        assertTrue(year.days.filter { it.yoga != null }.all { it.yoga!!.name == null })
    }

    @Test
    fun weekdayCheckCatchesAWrongWeekday() {
        val first = year.days.first()
        val wrong = year.copy(days = listOf(first.copy(weekday = "Monday")))
        assertEquals(1, PanchangaRules.problems(wrong).size)
    }

    @Test
    fun weekdayOfMatchesTheCalendar() {
        assertEquals("Thursday", PanchangaRules.weekdayOf("2026-03-19"))
    }
}
