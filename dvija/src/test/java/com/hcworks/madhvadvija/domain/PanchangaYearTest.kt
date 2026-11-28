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
    fun remainingGapsAreKeptAsNullsNotInvented() {
        // 2027-04-07 is not in the publisher's digital data, so its tithi and nakshatra stay empty.
        assertEquals(listOf("2027-04-07"), year.days.filter { it.tithis.isEmpty() }.map { it.date })
        assertEquals(listOf("2027-04-07"), year.days.filter { it.nakshatras.isEmpty() }.map { it.date })
        assertEquals(listOf("2027-04-07"), year.days.filter { it.yoga?.name == null }.map { it.date })
        // Karana names left open: 25 March prints a yoga name in the karana field, and the last day has no digital row.
        assertEquals(listOf("2026-03-25", "2027-04-07"), year.days.filter { it.karana?.name == null }.map { it.date })
    }

    @Test
    fun namesFollowTheStandardSequences() {
        val first = year.days.first()
        assertEquals("shukla", first.yoga?.name)
        assertEquals("naga", first.karana?.name)
        // 20 to 23 March: Balava, Taitila, Vanija (owner decision; printed as a yoga name), Bava; two karanas pass each day.
        assertEquals(listOf("balava", "taitila", "vanija", "bava"), year.days.subList(1, 5).map { it.karana?.name })
    }

    @Test
    fun endTimesAndDayOffsetsComeFromSunrisePlusGhati() {
        val march21 = year.days.single { it.date == "2026-03-21" }
        assertEquals("02:12", march21.tithis.single().endTime)
        assertEquals(1, march21.tithis.single().dayOffset)
        assertEquals("02:55", march21.nakshatras.single().endTime)
        assertTrue(year.days.filter { it.date != "2027-04-07" }.all { it.sunrise != null })
    }

    @Test
    fun kannadaNamesUseThePublisherSpelling() {
        assertEquals("ಶ್ರೀ ಶೃಂಗೇರಿ ಶ್ರೀ ಮಠೀಯ ಪಂಚಾಂಗ", year.publisherKn)
        assertEquals("ಪರಾಭವನಾಮ ಸಂವತ್ಸರ", year.samvatsaraKn)
        val march21 = year.days.single { it.date == "2026-03-21" }
        assertEquals("ಚೈತ್ರಃ", march21.masaKn)
        assertEquals("ಶುಕ್ಲಃ", march21.pakshaKn)
        assertEquals("ತೃತೀಯಾ", march21.tithis.single().nameKn)
        assertEquals("ಅಶ್ವಿನೀ", march21.nakshatras.single().nameKn)
        assertEquals("ಐಂದ್ರಃ", march21.yoga?.nameKn)
        assertEquals("ತೈತಿಲಃ", march21.karana?.nameKn)
        // Every named span has a Kannada name.
        val spans = year.days.flatMap { it.tithis + it.nakshatras + listOfNotNull(it.yoga, it.karana) }
        assertTrue(spans.filter { it.name != null }.all { it.nameKn != null })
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
