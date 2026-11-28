package com.hcworks.madhvadvija.domain

import com.hcworks.madhvadvija.domain.PanchangaCalculation.Transition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Values from the Panchanga API for Sringeri on 30 Nov 2026 (Drigganita, Lahiri). */
class PanchangaCalculationTest {

    private val date = "2026-11-30"
    private val sunrise = "2026-11-30T06:35:28.209+05:30"

    @Test
    fun tithiEndsAfterMidnightAndTheNextContinuesPastSunrise() {
        val tithis = PanchangaCalculation.segments(
            date, sunrise, PanchangaNames.tithiKey(22),
            listOf(Transition("2026-12-01T00:12:11.352+05:30", PanchangaNames.tithiKey(23))),
            PanchangaNames::tithiKn,
        )
        assertEquals(listOf("saptami", "ashtami"), tithis.map { it.key })
        assertEquals("ಸಪ್ತಮೀ", tithis[0].nameKn)
        assertEquals("00:12", tithis[0].endTime)
        assertTrue(tithis[0].isNextDay)
        // 17 h 36 min 43 s after sunrise = 2641 vighati = 44 ghati 1 vighati.
        assertEquals(44, tithis[0].ghati)
        assertEquals(1, tithis[0].vighati)
        assertNull(tithis[1].endTime)
        assertNull(tithis[1].ghati)
    }

    @Test
    fun karanaSequenceFollowsTheTransitions() {
        val karanas = PanchangaCalculation.segments(
            date, sunrise, PanchangaNames.karanaKey("Vishti"),
            listOf(
                Transition("2026-11-30T12:55:00.395+05:30", PanchangaNames.karanaKey("Bava")),
                Transition("2026-12-01T00:12:11.352+05:30", PanchangaNames.karanaKey("Balava")),
            ),
            PanchangaNames::karanaKn,
        )
        assertEquals(listOf("vishti", "bava", "balava"), karanas.map { it.key })
        assertEquals(listOf("ಭದ್ರಃ", "ಬವಃ", "ಬಾಲವಃ"), karanas.map { it.nameKn })
        assertEquals(listOf("12:55", "00:12", null), karanas.map { it.endTime })
        assertEquals(listOf(0, 1, null), karanas.map { it.dayOffset })
    }

    @Test
    fun timeHelpers() {
        assertEquals("06:35", PanchangaCalculation.clock(sunrise))
        assertEquals(0, PanchangaCalculation.dayOffset(date, "2026-11-30T23:59:00+05:30"))
        assertEquals(1, PanchangaCalculation.dayOffset(date, "2026-12-01T00:00:00+05:30"))
        assertEquals(60L, PanchangaCalculation.elapsedVighati("2026-11-30T06:00:00+05:30", "2026-11-30T06:24:00.000+05:30"))
    }
}
