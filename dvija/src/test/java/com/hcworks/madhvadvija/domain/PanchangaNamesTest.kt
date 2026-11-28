package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PanchangaNamesTest {

    @Test
    fun apiIndexesMapToKeys() {
        assertEquals("pratipada", PanchangaNames.tithiKey(1))
        assertEquals("purnima", PanchangaNames.tithiKey(15))
        assertEquals("pratipada", PanchangaNames.tithiKey(16))
        assertEquals("amavasya", PanchangaNames.tithiKey(30))
        assertNull(PanchangaNames.tithiKey(31))
        assertEquals("ashwini", PanchangaNames.nakshatraKey(1))
        assertEquals("revati", PanchangaNames.nakshatraKey(27))
        assertEquals("vishkambha", PanchangaNames.yogaKey(1))
        assertEquals("vaidhriti", PanchangaNames.yogaKey(27))
        assertEquals("chatushpada", PanchangaNames.karanaKey("Chatushpada"))
        assertNull(PanchangaNames.karanaKey("Vajra"))
        assertEquals("krishna", PanchangaNames.pakshaKey("Krishna"))
    }

    @Test
    fun everyKeyHasAKannadaName() {
        assertEquals(30, PanchangaNames.TITHI_BY_INDEX.count { PanchangaNames.tithiKn(it) != null })
        assertEquals(27, PanchangaNames.NAKSHATRA_BY_INDEX.count { PanchangaNames.nakshatraKn(it) != null })
        assertEquals(27, PanchangaNames.YOGA_BY_INDEX.count { PanchangaNames.yogaKn(it) != null })
        assertEquals("ಅಮಾವಾಸ್ಯಾ", PanchangaNames.tithiKn("amavasya"))
        assertEquals("ಉತ್ತರಭಾದ್ರಾ", PanchangaNames.nakshatraKn("uttara_bhadrapada"))
        assertEquals("ಶುಕ್ಲಃ", PanchangaNames.pakshaKn("shukla"))
    }

    @Test
    fun placesDefaultToSringeri() {
        assertEquals("sringeri", PanchangaPlaces.byId(null).id)
        assertEquals("sringeri", PanchangaPlaces.byId("unknown").id)
        assertEquals("bengaluru", PanchangaPlaces.byId("bengaluru").id)
        assertEquals(PanchangaPlaces.ALL.size, PanchangaPlaces.ALL.map { it.id }.distinct().size)
    }
}
