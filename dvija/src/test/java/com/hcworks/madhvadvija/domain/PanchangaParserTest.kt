package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Parser for the Mantralaya daily page. The sample has the same text shape as the MadhvaNidhi fixture. */
class PanchangaParserTest {

    private val sample =
        "<div><p>Sri Parabhavasamvatsare, Dakshinayaana SharadRutu, KarteekaMase, ShuklaPakshe, " +
            "Panchami Shubha Tithou Saturday, Purvaashadha Nakshatre Shoola Yoge, Garaja Karana</p></div>"

    @Test
    fun parsesEveryField_fromTheTextBlock() {
        val day = PanchangaParser.parseSrs(sample, "2026-11-14")
        assertEquals(
            PanchangaDay(
                date = "2026-11-14",
                samvatsara = "PARABHAVA",
                ayana = "DAKSHINAYANA",
                ritu = "SHARAD",
                masa = "KARTEEKA",
                paksha = "SHUKLA",
                tithi = "PANCHAMI",
                vara = "SATURDAY",
                nakshatra = "PURVAASHADHA",
                yoga = "SHOOLA",
            ),
            day,
        )
    }

    @Test
    fun pageWithoutTithou_isNotPanchanga() {
        assertNull(PanchangaParser.parseSrs("<html><body>Welcome</body></html>", "2026-11-14"))
    }

    @Test
    fun missingTithi_givesNothing_ratherThanAGuess() {
        assertNull(PanchangaParser.parseSrs("<div><p>KarteekaMase Tithou</p></div>", "2026-11-14"))
    }

    @Test
    fun shravanaSpellingIsNormalised() {
        val html = "<div><p>Sri Xsamvatsare, Uttarayana Varsha Rutu, ShraavanaMase, ShuklaPakshe, " +
            "Dwitiya Shubha Tithou Monday, Shraavana Nakshatre Siddhi Yoge</p></div>"
        val day = PanchangaParser.parseSrs(html, "2026-08-01")
        assertEquals("SHRAVANA", day?.masa)
        assertEquals("SHRAVANA", day?.nakshatra)
    }
}
