package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JapaTargetsTest {

    @Test
    fun presetsAreTheOwnerList() {
        assertEquals(listOf(10L, 28L, 32L, 54L, 108L, 216L, 324L, 540L, 1_008L, 1_080L), JapaPreset.entries.map { it.count })
        assertEquals(JapaPreset.ONE_MALA, JapaTargets.presetFor(108L))
        // A custom count, or no goal, is not a preset.
        assertNull(JapaTargets.presetFor(100L))
        assertNull(JapaTargets.presetFor(null))
    }

    @Test
    fun milestonesAreTheOwnerList() {
        assertEquals(
            listOf(1_008L, 10_000L, 25_000L, 50_000L, 100_000L, 200_000L, 500_000L, 1_000_000L, 2_400_000L, 10_000_000L),
            JapaMilestone.entries.map { it.count },
        )
    }

    @Test
    fun nextAndReached() {
        assertNull(JapaTargets.highestReached(0L))
        assertEquals(JapaMilestone.FIRST, JapaTargets.next(0L))
        assertEquals(JapaMilestone.FIRST, JapaTargets.highestReached(1_008L))
        assertEquals(JapaMilestone.DASHA_SAHASRA, JapaTargets.next(1_008L))
        assertEquals(JapaMilestone.PURASHCHARANA, JapaTargets.highestReached(2_400_000L))
        assertNull(JapaTargets.next(10_000_000L))
    }

    @Test
    fun progressRunsFromTheLastMilestone() {
        assertEquals(0f, JapaTargets.progressToNext(0L), 0f)
        assertEquals(0.5f, JapaTargets.progressToNext(504L), 0.001f)
        // Halfway from 1,008 to 10,000.
        assertEquals(0.5f, JapaTargets.progressToNext(5_504L), 0.001f)
        assertEquals(1f, JapaTargets.progressToNext(10_000_000L), 0f)
        // A total below zero (after corrections) shows no progress.
        assertEquals(0f, JapaTargets.progressToNext(-5L), 0f)
    }

    @Test
    fun indianGroupingMatchesTheOwnerNotation() {
        assertEquals("108", JapaTargets.indianGrouping(108L))
        assertEquals("1,008", JapaTargets.indianGrouping(1_008L))
        assertEquals("25,000", JapaTargets.indianGrouping(25_000L))
        assertEquals("1,00,000", JapaTargets.indianGrouping(100_000L))
        assertEquals("24,00,000", JapaTargets.indianGrouping(2_400_000L))
        assertEquals("1,00,00,000", JapaTargets.indianGrouping(10_000_000L))
    }
}
