package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PanchangaDisplayTest {

    @Test
    fun keysBecomeNames() {
        assertEquals("Uttara Bhadrapada", PanchangaDisplay.name("uttara_bhadrapada"))
        assertEquals("Adhika Jyeshtha", PanchangaDisplay.name("adhika_jyeshtha"))
        assertEquals("Tritiya", PanchangaDisplay.name("tritiya"))
        assertNull(PanchangaDisplay.name(null))
    }

    @Test
    fun ghatiIsPrintedWithTwoDigitVighati() {
        assertEquals("48-55", PanchangaDisplay.ghati(PanchangaSpan("tritiya", 48, 55)))
        assertEquals("0-03", PanchangaDisplay.ghati(PanchangaSpan(null, 0, 3)))
        assertEquals(true, PanchangaSpan("tritiya", 48, 55, "02:12", 1).isNextDay)
        assertEquals(false, PanchangaSpan("tritiya", 10, 0, "10:24", 0).isNextDay)
    }

    @Test
    fun kannadaNameIsThePublisherSpelling() {
        assertEquals("ತೃತೀಯಾ", PanchangaDisplay.nameKn(PanchangaSpan("tritiya", 48, 55, nameKn = "ತೃತೀಯಾ")))
        assertNull(PanchangaDisplay.nameKn(PanchangaSpan(null, 52, 20)))
    }

    @Test
    fun dayForFindsTheRow() {
        val day = PanchangaDay("2026-03-21", "Saturday", "chaitra", "shukla", 29, emptyList(), emptyList(), null, null, true)
        val year = PanchangaYear("p", "s", "m", "draft", listOf(day))
        assertEquals(day, PanchangaDisplay.dayFor(year, "2026-03-21"))
        assertNull(PanchangaDisplay.dayFor(year, "2026-03-22"))
    }
}
