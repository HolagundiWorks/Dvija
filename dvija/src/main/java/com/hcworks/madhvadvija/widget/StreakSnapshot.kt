package com.hcworks.madhvadvija.widget

import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.data.PracticeDatabase
import com.hcworks.madhvadvija.data.SandhyaStreak
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.DashboardLogic
import com.hcworks.madhvadvija.domain.DateKeys
import com.hcworks.madhvadvija.domain.RitualPeriod

/** What the streak widgets show. Built the same way as the dashboard, so the numbers agree. */
data class StreakSnapshot(
    val onboarded: Boolean,
    val sandhyaTracked: Boolean,
    val streak: Int,
    /** The three Sandhya sessions for today, in order, with their states. */
    val todayPeriods: List<Pair<RitualPeriod, ActivityState>>,
) {
    companion object {
        val NOT_SET_UP = StreakSnapshot(onboarded = false, sandhyaTracked = false, streak = 0, todayPeriods = emptyList())
    }
}

/** Loads a [StreakSnapshot] from Room. Runs off the main thread. */
object StreakSnapshotLoader {

    suspend fun load(container: AppContainer, nowMillis: Long): StreakSnapshot {
        val today = DateKeys.of(nowMillis)
        val profile = container.database.profiles().profile(PracticeDatabase.PROFILE_ID)
        if (profile?.onboardingCompletedAt == null) return StreakSnapshot.NOT_SET_UP

        // Closes past days and creates today's rows, as opening the app does. Without it a widget could read a
        // stale PENDING row from yesterday.
        container.profiles.refreshDay(today)

        val sandhyaOn = "sandhya" in container.profiles.enabledActivityIds()
        val start = container.profiles.routineStartDate { DateKeys.of(it) }
        val rows = container.database.dailyActivities().sandhyaRows(PracticeDatabase.PROFILE_ID)
        val todays = rows.filter { it.localDate == today }
        val periods = DashboardLogic.SANDHYA_PERIODS.map { period ->
            val state = todays.firstOrNull { it.period == period.name }?.state?.let { ActivityState.valueOf(it) }
                ?: ActivityState.NOT_DUE
            period to state
        }
        return StreakSnapshot(
            onboarded = true,
            sandhyaTracked = sandhyaOn,
            streak = if (sandhyaOn) SandhyaStreak.count(rows, today, start) else 0,
            todayPeriods = periods,
        )
    }
}
