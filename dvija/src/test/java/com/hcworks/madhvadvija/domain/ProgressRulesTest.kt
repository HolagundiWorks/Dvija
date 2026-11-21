package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressRulesTest {

    private val today = "2026-11-21"

    @Test
    fun openToday_canBeChanged() {
        assertTrue(ProgressRules.isEditable(today, today, ActivityState.PENDING))
    }

    @Test
    fun pastMissedPeriod_canBeCorrected() {
        assertTrue(ProgressRules.isEditable("2026-11-19", today, ActivityState.MISSED))
    }

    @Test
    fun futureDay_cannotBeChanged() {
        assertFalse(ProgressRules.isEditable("2026-11-22", today, ActivityState.NOT_DUE))
    }

    @Test
    fun notApplicableDay_cannotBeChanged() {
        assertFalse(ProgressRules.isEditable("2026-11-10", today, ActivityState.NOT_APPLICABLE))
    }

    @Test
    fun periodWithoutRow_cannotBeChanged() {
        assertFalse(ProgressRules.isEditable("2026-11-19", today, null))
    }

    @Test
    fun completedPeriod_cannotBeExcused_butExcusedCanBeRemoved() {
        assertFalse(ProgressRules.canExcuse(ActivityState.COMPLETED))
        assertTrue(ProgressRules.canExcuse(ActivityState.PENDING))
        assertTrue(ProgressRules.canExcuse(ActivityState.MISSED))
        assertTrue(ProgressRules.canExcuse(ActivityState.EXCUSED))
    }

    @Test
    fun windowIsThirtyDays() {
        assertEquals(30, ProgressRules.WINDOW_DAYS)
    }
}
