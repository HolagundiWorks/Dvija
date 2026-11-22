package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The Vyasaraja Matha daily page: a run of "Label: value" pairs. Sample text captured on 22 Nov 2026. */
class PanchangaVyasarajaTest {

    private val sample =
        "<div class=\"panchanga\"><p>Samvatsara: shri parabhava samvatsara Ayana: dakshinayana Rutu: sharad " +
            "Masa: kartika Paksha: shukla Tithi: trayodashi Vasara: ravivara Nakshatra: ashvini Yoga: vyatipata " +
            "Karana: kaula Shraddha Tithi: trayodashi Masa Niyamaka: shriindiradamodara Festivals/Events: " +
            "antyapus</p></div>"

    @Test
    fun parsesEveryField_fromTheLabelledText() {
        val day = PanchangaParser.parseVyasaraja(sample, "2026-11-22")
        assertEquals(
            PanchangaDay(
                date = "2026-11-22",
                samvatsara = "PARABHAVA",
                ayana = "DAKSHINAYANA",
                ritu = "SHARAD",
                masa = "KARTIKA",
                paksha = "SHUKLA",
                tithi = "TRAYODASHI",
                vara = "SUNDAY",
                nakshatra = "ASHVINI",
                yoga = "VYATIPATA",
                origin = PanchangaOrigin.VYASARAJA,
            ),
            day,
        )
    }

    @Test
    fun weekdayNames_mapToEnglish() {
        val tuesday = sample.replace("ravivara", "mangalavara")
        assertEquals("TUESDAY", PanchangaParser.parseVyasaraja(tuesday, "2026-11-22")?.vara)
    }

    @Test
    fun pageWithoutTithi_givesNothing() {
        assertNull(PanchangaParser.parseVyasaraja("<html><body>Welcome</body></html>", "2026-11-22"))
    }

    @Test
    fun missingMasa_givesNothing_ratherThanAGuess() {
        assertNull(PanchangaParser.parseVyasaraja("<p>Tithi: trayodashi Vasara: ravivara</p>", "2026-11-22"))
    }
}
