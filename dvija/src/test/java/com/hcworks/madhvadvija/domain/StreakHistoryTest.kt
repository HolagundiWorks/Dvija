package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/** The Sandhya streak counted over the whole history (the dashboard and the widgets use this). */
class StreakHistoryTest {

    private val today = "2026-11-20"
    private val allThree = mapOf(
        RitualPeriod.PRATAH to ActivityState.COMPLETED,
        RitualPeriod.MADHYAHNA to ActivityState.COMPLETED,
        RitualPeriod.SAYAM to ActivityState.COMPLETED,
    )

    private fun back(days: Int) = DashboardLogic.shiftDate(today, -days)

    /** A day's state from a map of date to state; any date not in the map is MISSED. */
    private fun from(states: Map<String, ActivityState>): (String) -> ActivityState =
        { date -> states[date] ?: ActivityState.MISSED }

    @Test
    fun countsPastOneWeek() {
        // Twelve completed days ending today, then a missed day. The old week-only count stopped at seven.
        val states = (0 until 12).associate { back(it) to ActivityState.COMPLETED }
        assertEquals(12, DashboardLogic.streakFromHistory(today, from(states)))
    }

    @Test
    fun openToday_doesNotBreakIt() {
        val states = mapOf(today to ActivityState.PENDING, back(1) to ActivityState.COMPLETED, back(2) to ActivityState.COMPLETED)
        assertEquals(2, DashboardLogic.streakFromHistory(today, from(states)))
    }

    @Test
    fun missedYesterday_endsItAtToday() {
        val states = mapOf(today to ActivityState.COMPLETED, back(1) to ActivityState.MISSED, back(2) to ActivityState.COMPLETED)
        assertEquals(1, DashboardLogic.streakFromHistory(today, from(states)))
    }

    @Test
    fun excusedDay_keepsTheStreakAliveWithoutAddingToIt() {
        val states = mapOf(
            today to ActivityState.COMPLETED,
            back(1) to ActivityState.EXCUSED,
            back(2) to ActivityState.COMPLETED,
            back(3) to ActivityState.MISSED,
        )
        assertEquals(2, DashboardLogic.streakFromHistory(today, from(states)))
    }

    @Test
    fun beforeTheRoutineStarts_endsTheCount() {
        val start = back(4)
        // Days from the routine start are fully completed; earlier days are NOT_APPLICABLE.
        val stateOn: (String) -> ActivityState = { date ->
            DashboardLogic.sandhyaDayState(date, today, start, if (date >= start) allThree else emptyMap())
        }
        assertEquals(5, DashboardLogic.streakFromHistory(today, stateOn))
    }

    @Test
    fun noCompletedDay_isZero() {
        val states = mapOf(today to ActivityState.PENDING, back(1) to ActivityState.MISSED)
        assertEquals(0, DashboardLogic.streakFromHistory(today, from(states)))
    }

    @Test
    fun lookbackIsCapped() {
        assertEquals(DashboardLogic.MAX_LOOKBACK_DAYS, DashboardLogic.streakFromHistory(today) { ActivityState.COMPLETED })
    }
}
