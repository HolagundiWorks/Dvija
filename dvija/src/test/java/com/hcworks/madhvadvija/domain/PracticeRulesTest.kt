package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeRulesTest {

    @Test
    fun toggle_marksDoneThenUndoes() {
        assertEquals(ActivityState.COMPLETED, PracticeRules.toggled(ActivityState.PENDING))
        assertEquals(ActivityState.PENDING, PracticeRules.toggled(ActivityState.COMPLETED))
        assertEquals(ActivityState.COMPLETED, PracticeRules.toggled(ActivityState.MISSED))
    }

    @Test
    fun goal_isReachedOnlyWhenSet() {
        assertFalse(PracticeRules.goalReached(500, null))
        assertFalse(PracticeRules.goalReached(107, 108))
        assertTrue(PracticeRules.goalReached(108, 108))
        assertFalse(PracticeRules.goalReached(10, 0))
    }

    @Test
    fun counts_mustBeNonZeroAndBounded() {
        assertFalse(PracticeRules.isValidCount(0))
        assertTrue(PracticeRules.isValidCount(108))
        assertTrue(PracticeRules.isValidCount(-1))
        assertFalse(PracticeRules.isValidCount(200_000))
    }
}
