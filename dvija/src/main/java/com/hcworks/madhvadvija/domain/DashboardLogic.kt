package com.hcworks.madhvadvija.domain

/**
 * Dashboard rules (spec section 9). Pure Kotlin, unit tested.
 *
 * Day boundary: a period is MISSED only after its local day has ended. Today is never missed while open, and a
 * future day is NOT_DUE. Dates are local "yyyy-MM-dd", which compare correctly as strings.
 */
object DashboardLogic {

    /**
     * Current ritual period by the device clock. This is an approximation for orientation only. Exact ritual times
     * are not claimed (spec section 9), because they need location and a panchanga source.
     */
    fun periodFor(hour: Int): RitualPeriod = when (hour) {
        in 4..11 -> RitualPeriod.PRATAH
        in 12..15 -> RitualPeriod.MADHYAHNA
        in 16..20 -> RitualPeriod.SAYAM
        else -> RitualPeriod.RATRI
    }

    val SANDHYA_PERIODS: List<RitualPeriod> = listOf(RitualPeriod.PRATAH, RitualPeriod.MADHYAHNA, RitualPeriod.SAYAM)

    /**
     * State of one day for the Sandhya summary. [periodStates] maps each Sandhya period to its state for that day.
     * [startDate] is the first day of the routine; earlier days are NOT_APPLICABLE.
     */
    fun sandhyaDayState(
        date: String,
        today: String,
        startDate: String?,
        periodStates: Map<RitualPeriod, ActivityState>,
    ): ActivityState {
        if (startDate != null && date < startDate) return ActivityState.NOT_APPLICABLE
        if (date > today) return ActivityState.NOT_DUE
        val completed = SANDHYA_PERIODS.count { periodStates[it] == ActivityState.COMPLETED }
        val excused = SANDHYA_PERIODS.count { periodStates[it] == ActivityState.EXCUSED }
        return when {
            completed == SANDHYA_PERIODS.size -> ActivityState.COMPLETED
            completed + excused == SANDHYA_PERIODS.size -> ActivityState.EXCUSED
            date == today -> ActivityState.PENDING
            else -> ActivityState.MISSED
        }
    }

    /**
     * Private consistency streak: consecutive days, newest first, on which every prescribed Sandhya period was
     * completed. Today does not break the streak while it is open. Anything that is not COMPLETED on a past day
     * ends the count. NOT_APPLICABLE days before the routine also end it.
     */
    fun streak(newestFirst: List<Pair<String, ActivityState>>, today: String): Int =
        streakOf(newestFirst.asSequence(), today)

    /** Days [streakFromHistory] looks back at most. Ten years; the walk stops earlier at the first day that breaks it. */
    const val MAX_LOOKBACK_DAYS = 3650

    /**
     * The same streak over the whole history, not just the week on screen. Walks back from [today] one day at a time
     * and stops at the first day that ends the count. [stateOn] gives the Sandhya state of a local date.
     */
    fun streakFromHistory(today: String, stateOn: (String) -> ActivityState): Int =
        streakOf(
            generateSequence(today) { shiftDate(it, -1) }
                .take(MAX_LOOKBACK_DAYS)
                .map { date -> date to stateOn(date) },
            today,
        )

    /** Counts from the newest day backwards; stops at the first day that breaks the streak. */
    fun streakOf(newestFirst: Sequence<Pair<String, ActivityState>>, today: String): Int {
        var count = 0
        for ((date, state) in newestFirst) {
            when {
                state == ActivityState.COMPLETED -> count++
                state == ActivityState.EXCUSED -> continue // keeps the streak alive, adds nothing
                date == today && state == ActivityState.PENDING -> continue
                state == ActivityState.NOT_DUE -> continue
                else -> break
            }
        }
        return count
    }

    /**
     * The local date [days] after [date] ("yyyy-MM-dd"). Uses java.util.Calendar, which works on API 25
     * (java.time needs API 26 without desugaring).
     */
    fun shiftDate(date: String, days: Int): String {
        val (y, m, d) = date.split("-").map { it.toInt() }
        val cal = java.util.Calendar.getInstance().apply {
            clear()
            set(y, m - 1, d, 12, 0, 0)
            add(java.util.Calendar.DAY_OF_MONTH, days)
        }
        return String.format(java.util.Locale.US, "%04d-%02d-%02d",
            cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH) + 1, cal.get(java.util.Calendar.DAY_OF_MONTH))
    }
}
