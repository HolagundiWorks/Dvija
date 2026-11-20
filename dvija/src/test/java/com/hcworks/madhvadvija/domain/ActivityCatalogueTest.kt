package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityCatalogueTest {

    @Test
    fun sandhya_hasThreeIndependentPeriods() {
        val sandhya = ActivityCatalogue.core.first { it.id == "sandhya" }
        assertEquals(listOf(RitualPeriod.PRATAH, RitualPeriod.MADHYAHNA, RitualPeriod.SAYAM), ActivityCatalogue.periodsFor(sandhya))
    }

    @Test
    fun gayatriAndNamaJapa_areSeparateCounters() {
        val ids = ActivityCatalogue.core.filter { it.category == ActivityCategory.JAPA }.map { it.id }
        assertEquals(listOf("japa_gayatri", "japa_nama"), ids)
    }

    @Test
    fun brahmachari_seesNoHouseholdObservances() {
        val applicable = ActivityCatalogue.applicableTo(Ashrama.BRAHMACHARI)
        assertTrue(applicable.none { it.category == ActivityCategory.HOUSEHOLD })
    }

    @Test
    fun grihastha_seesEveryHouseholdObservance() {
        val household = ActivityCatalogue.applicableTo(Ashrama.GRIHASTHA).count { it.category == ActivityCategory.HOUSEHOLD }
        assertEquals(HouseholdObservance.entries.size, household)
    }

    @Test
    fun householdObservance_isOffUnlessChosen() {
        val spec = ActivityCatalogue.household.first { it.householdObservance == HouseholdObservance.NAIVEDYA }
        assertFalse(ActivityCatalogue.isEnabled(spec, OnboardingState(ashrama = Ashrama.GRIHASTHA)))
        assertTrue(ActivityCatalogue.isEnabled(spec, OnboardingState(ashrama = Ashrama.GRIHASTHA, householdObservances = setOf(HouseholdObservance.NAIVEDYA))))
    }

    @Test
    fun activityIds_areUnique() {
        val ids = ActivityCatalogue.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }
}
