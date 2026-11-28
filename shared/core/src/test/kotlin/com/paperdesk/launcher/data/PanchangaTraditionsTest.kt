package com.paperdesk.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PanchangaTraditionsTest {
    @Test
    fun includesTwoMajorMathasAllEightUdupiMathasAndSringeri() {
        assertEquals(11, PanchangaTraditions.all.size)
        assertEquals(11, PanchangaTraditions.all.map { it.id }.distinct().size)
        assertTrue(PanchangaTraditions.all.any { it.id == PanchangaTraditions.SRS })
        assertTrue(PanchangaTraditions.all.any { it.id == PanchangaTraditions.UTTARADI })
        assertEquals(8, PanchangaTraditions.all.count { it.id.startsWith("udupi_") })
        assertEquals(1, PanchangaTraditions.all.count { it.id == PanchangaTraditions.SRINGERI })
    }

    @Test
    fun onlyVerifiedOfficialDailyProviderIsMarkedLive() {
        val live = PanchangaTraditions.all.filter { it.liveDailyData }
        assertEquals(listOf(PanchangaTraditions.SRS), live.map { it.id })
        assertTrue(live.single().sourceUrl.startsWith("https://"))
        assertFalse(PanchangaTraditions.find("unknown").id == "unknown")
    }
}
