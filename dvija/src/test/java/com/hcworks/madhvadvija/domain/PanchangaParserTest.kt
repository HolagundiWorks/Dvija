package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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

    /** Text lines captured from the live Mantralaya daily page on different dates (one per date). */
    @Test
    fun liveDaysAllParseTithiAndMasa() {
        val lines = listOf(
            "Sri Parabhavasamvatsare , Dakshinayaana SharadRutu, AshwejaMase, KrishnaPakshe, Saptami Shubha Tithou Sunday, Punarvasu Nakshatre Saadhya Yoge, Bhadra Karana",
            "Sri Parabhavasamvatsare , Dakshinayaana SharadRutu, KarteekaMase, ShuklaPakshe, Pratipada Shubha Tithou Tuesday, Vishaaka Nakshatre Shobhana Yoge, Bava Karana",
            "Sri Parabhavasamvatsare , Dakshinayaana SharadRutu, KarteekaMase, ShuklaPakshe, Shashti Shubha Tithou Sunday, Uttaraashadha Nakshatre Ganda Yoge, Kaulava Karana",
            "Sri Parabhavasamvatsare , Dakshinayaana SharadRutu, KarteekaMase, KrishnaPakshe, Ashtami Shubha Tithou Tuesday, Magha Nakshatre Vaidhruti Yoge, Balava Karana",
            "Sri Parabhavasamvatsare , Dakshinayaana HemantaRutu, MargashiraMase, ShuklaPakshe, Shashti Shubha Tithou Tuesday, Dhanishtha Nakshatre Harshana Yoge, Taitila Karana",
            "Sri Parabhavasamvatsare , Dakshinayaana HemantaRutu, MargashiraMase, KrishnaPakshe, Trayodashi Shubha Tithou Tuesday, Jyeshtha Nakshatre Ganda Yoge, Garaja Karana",
            "Sri Parabhavasamvatsare , Uttarayana ShishiraRutu, PhalgunaMase, ShuklaPakshe, Trayodashi Shubha Tithou Saturday, Magha Nakshatre Dhruti Yoge, Kaulava Karana",
        )
        lines.forEach { line ->
            val day = PanchangaParser.parseSrs("<div><p>$line</p></div>", "2026-11-14")
            assertNotNull(line, day)
            assertNotNull(line, day?.tithi)
            assertNotNull(line, day?.masa)
            assertNotNull(line, day?.paksha)
        }
    }
}
