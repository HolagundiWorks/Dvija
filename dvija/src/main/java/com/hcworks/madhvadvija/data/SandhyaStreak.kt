package com.hcworks.madhvadvija.data

import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.DashboardLogic
import com.hcworks.madhvadvija.domain.RitualPeriod

/**
 * The Sandhyavandana streak from stored rows. The dashboard and the home-screen widgets both use this, so they
 * always show the same number.
 */
object SandhyaStreak {

    /** Consecutive days with all Sandhya sessions completed, counted back from [today] over all stored rows. */
    fun count(rows: List<DailyActivityEntity>, today: String, routineStart: String?): Int {
        val byDate = rows
            .filter { it.activityDefinitionId == "sandhya" }
            .groupBy { it.localDate }

        fun periodStates(date: String): Map<RitualPeriod, ActivityState> =
            byDate[date].orEmpty().associate { RitualPeriod.valueOf(it.period) to ActivityState.valueOf(it.state) }

        return DashboardLogic.streakFromHistory(today) { date ->
            DashboardLogic.sandhyaDayState(date, today, routineStart, periodStates(date))
        }
    }
}
