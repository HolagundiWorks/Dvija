package com.hcworks.madhvadvija.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Real Panchanga API responses for Sringeri (Drigganita, Lahiri), saved from the engine's HTTP API. */
class CalculatedPanchangaParserTest {

    private fun fixture(name: String) = File("src/test/resources/panchanga-api/$name").readText(Charsets.UTF_8)

    @Test
    fun readsTheDayWithEndTimesAndKannadaNames() {
        val day = CalculatedPanchangaParser.parse(fixture("day_sringeri_2026-11-30.json"))
        assertEquals("2026-11-30", day.date)
        assertEquals("06:35", day.sunrise)
        assertEquals("17:59", day.sunset)
        assertEquals("ಕೃಷ್ಣಃ", day.pakshaKn)
        assertEquals(listOf("ಸಪ್ತಮೀ", "ಅಷ್ಟಮೀ"), day.tithis.map { it.nameKn })
        assertEquals("00:12", day.tithis[0].endTime)
        assertTrue(day.tithis[0].isNextDay)
        assertNull(day.tithis[1].endTime)
        assertEquals(listOf("ಆಶ್ಲೇಷಾ", "ಮಘಾ"), day.nakshatras.map { it.nameKn })
        assertEquals("09:42", day.nakshatras[0].endTime)
        assertEquals(listOf("ಐಂದ್ರಃ", "ವೈಧೃತಿಃ"), day.yogas.map { it.nameKn })
        assertEquals(listOf("ಭದ್ರಃ", "ಬವಃ", "ಬಾಲವಃ"), day.karanas.map { it.nameKn })
        assertEquals("drigganita", day.method)
        assertEquals("lahiri", day.ayanamsha)
        assertEquals("pending", day.verificationStatus)
        assertNull(day.festivalKn)
    }

    @Test
    fun readsAMonthlyFileWithFestivalLabels() {
        val festivals = CalculatedPanchangaParser.parseFestivals(fixture("festivals.json"))
        val month = CalculatedPanchangaParser.parseMonth(fixture("month_sringeri_2026-03.json"), festivals)
        assertEquals(31, month.size)
        assertEquals("2026-03-01", month.keys.first())
        val ramanavami = month.getValue("2026-03-27")
        assertEquals("ಶ್ರೀ ರಾಮನವಮಿ", ramanavami.festivalKn)
        assertEquals("imported_unreviewed", ramanavami.festivalStatus)
        assertNull(month.getValue("2026-03-28").festivalKn)
        assertNull(month.getValue("2026-03-28").festivalStatus)
    }
}
