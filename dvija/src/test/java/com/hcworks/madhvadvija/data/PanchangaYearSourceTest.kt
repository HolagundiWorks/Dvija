package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.data.PanchangaYearSource.Origin
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The Panchanga API's /v1/publications/sringeri_2026_27/source returns the same bytes as the bundled asset, so the
 * bundled file stands in for a download here.
 */
class PanchangaYearSourceTest {

    private val bundled = File("src/main/assets/panchanga/sringeri_panchanga_2026_27.json").readText(Charsets.UTF_8)

    /** A copy with one corrected yoga name, as a later engine release could serve. */
    private val corrected = JSONObject(bundled).apply {
        getJSONArray("days").getJSONObject(0).getJSONObject("yoga").put("name_kn", "ಶುಕ್ಲ (corrected)")
    }.toString()

    @Test
    fun prefersTheDownloadedYear() {
        val choice = PanchangaYearSource.choose(corrected, bundled, bundled)
        assertEquals(Origin.API, choice.origin)
        assertEquals("ಶುಕ್ಲ (corrected)", choice.year.days.first().yoga?.nameKn)
        assertEquals(385, choice.year.days.size)
    }

    @Test
    fun fallsBackToTheSavedCopyThenTheBundledOne() {
        assertEquals(Origin.SAVED, PanchangaYearSource.choose(null, corrected, bundled).origin)
        assertEquals(Origin.BUNDLED, PanchangaYearSource.choose(null, null, bundled).origin)
        assertEquals(Origin.BUNDLED, PanchangaYearSource.choose("", "  ", bundled).origin)
    }

    @Test
    fun rejectsBrokenOrUnrelatedResponses() {
        val otherYear = JSONObject(bundled).put("samvatsara", "Plavanga").toString()
        val otherPublisher = JSONObject(bundled).put("publisher", "Someone else").toString()
        val noDays = JSONObject(bundled).put("days", org.json.JSONArray()).toString()
        for (bad in listOf("{\"detail\": \"Not Found\"}", "<html>", otherYear, otherPublisher, noDays)) {
            assertEquals(bad.take(40), Origin.SAVED, PanchangaYearSource.choose(bad, corrected, bundled).origin)
        }
        assertEquals(Origin.BUNDLED, PanchangaYearSource.choose("<html>", otherYear, bundled).origin)
    }
}
