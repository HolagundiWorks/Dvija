package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardLogicTest {

    private val today = "2026-11-20"
    private val all = mapOf(
        RitualPeriod.PRATAH to ActivityState.COMPLETED,
        RitualPeriod.MADHYAHNA to ActivityState.COMPLETED,
        RitualPeriod.SAYAM to ActivityState.COMPLETED,
    )

    @Test
    fun clockPeriods_areApproximateBands() {
        assertEquals(RitualPeriod.PRATAH, DashboardLogic.periodFor(6))
        assertEquals(RitualPeriod.MADHYAHNA, DashboardLogic.periodFor(13))
        assertEquals(RitualPeriod.SAYAM, DashboardLogic.periodFor(18))
        assertEquals(RitualPeriod.RATRI, DashboardLogic.periodFor(23))
        assertEquals(RitualPeriod.RATRI, DashboardLogic.periodFor(2))
    }

    @Test
    fun allThreeSessions_completeTheDay() {
        assertEquals(ActivityState.COMPLETED, DashboardLogic.sandhyaDayState(today, today, null, all))
    }

    @Test
    fun openToday_isPending_notMissed() {
        val partial = mapOf(RitualPeriod.PRATAH to ActivityState.COMPLETED)
        assertEquals(ActivityState.PENDING, DashboardLogic.sandhyaDayState(today, today, null, partial))
    }

    @Test
    fun pastIncompleteDay_isMissed() {
        assertEquals(ActivityState.MISSED, DashboardLogic.sandhyaDayState("2026-11-19", today, null, emptyMap()))
    }

    @Test
    fun futureDay_isNotDue_neverMissed() {
        assertEquals(ActivityState.NOT_DUE, DashboardLogic.sandhyaDayState("2026-11-21", today, null, emptyMap()))
    }

    @Test
    fun dayBeforeRoutineStart_isNotApplicable() {
        assertEquals(
            ActivityState.NOT_APPLICABLE,
            DashboardLogic.sandhyaDayState("2026-11-18", today, startDate = "2026-11-19", periodStates = emptyMap()),
        )
    }

    @Test
    fun streak_countsCompletedDays_andTodayStillOpenDoesNotBreakIt() {
        val days = listOf(
            "2026-11-20" to ActivityState.PENDING,
            "2026-11-19" to ActivityState.COMPLETED,
            "2026-11-18" to ActivityState.COMPLETED,
            "2026-11-17" to ActivityState.MISSED,
            "2026-11-16" to ActivityState.COMPLETED,
        )
        assertEquals(2, DashboardLogic.streak(days, today))
    }

    @Test
    fun streak_isZeroAfterAMissedDay() {
        assertEquals(0, DashboardLogic.streak(listOf("2026-11-19" to ActivityState.MISSED), today))
    }

    @Test
    fun streak_stopsAtTheRoutineStart() {
        val days = listOf(
            "2026-11-19" to ActivityState.COMPLETED,
            "2026-11-18" to ActivityState.NOT_APPLICABLE,
        )
        assertEquals(1, DashboardLogic.streak(days, today))
    }

    @Test
    fun shiftDate_movesAcrossMonths() {
        assertEquals("2026-11-19", DashboardLogic.shiftDate(today, -1))
        assertEquals("2026-12-01", DashboardLogic.shiftDate("2026-11-30", 1))
        assertEquals("2026-11-14", DashboardLogic.shiftDate(today, -6))
    }

    @Test
    fun excusedDay_keepsStreakButAddsNothing() {
        val days = listOf(
            "2026-11-19" to ActivityState.EXCUSED,
            "2026-11-18" to ActivityState.COMPLETED,
        )
        assertEquals(1, DashboardLogic.streak(days, today))
    }

    @Test
    fun longestStreak_findsTheBestRunAcrossHistory() {
        val oldestFirst = listOf(
            "2026-11-14" to ActivityState.COMPLETED,
            "2026-11-15" to ActivityState.COMPLETED,
            "2026-11-16" to ActivityState.COMPLETED,
            "2026-11-17" to ActivityState.MISSED,
            "2026-11-18" to ActivityState.COMPLETED,
            "2026-11-19" to ActivityState.EXCUSED,
            "2026-11-20" to ActivityState.PENDING,
        )
        assertEquals(3, DashboardLogic.longestStreak(oldestFirst, today))
        assertEquals(0, DashboardLogic.longestStreak(listOf("2026-11-19" to ActivityState.MISSED), today))
    }

    @Test
    fun datesBetween_isInclusiveAndOldestFirst() {
        assertEquals(listOf("2026-11-30", "2026-12-01", "2026-12-02"), DashboardLogic.datesBetween("2026-11-30", "2026-12-02"))
        assertEquals(emptyList<String>(), DashboardLogic.datesBetween("2026-11-21", "2026-11-20"))
    }

    @Test
    fun periodDisplay_recordedStateWins() {
        assertEquals(
            ActivityState.COMPLETED,
            DashboardLogic.periodDisplayState("2026-11-19", today, null, ActivityState.COMPLETED),
        )
    }

    @Test
    fun periodDisplay_unrecordedPeriods_followTheDay() {
        assertEquals(ActivityState.PENDING, DashboardLogic.periodDisplayState(today, today, null, null))
        assertEquals(ActivityState.MISSED, DashboardLogic.periodDisplayState("2026-11-19", today, null, null))
        assertEquals(ActivityState.NOT_DUE, DashboardLogic.periodDisplayState("2026-11-21", today, null, null))
        assertEquals(
            ActivityState.NOT_APPLICABLE,
            DashboardLogic.periodDisplayState("2026-11-18", today, startDate = "2026-11-19", recorded = null),
        )
    }

    @Test
    fun allPeriodsExcused_isExcusedDay() {
        val excused = mapOf(
            RitualPeriod.PRATAH to ActivityState.EXCUSED,
            RitualPeriod.MADHYAHNA to ActivityState.COMPLETED,
            RitualPeriod.SAYAM to ActivityState.EXCUSED,
        )
        assertEquals(ActivityState.EXCUSED, DashboardLogic.sandhyaDayState("2026-11-19", today, null, excused))
    }
}
