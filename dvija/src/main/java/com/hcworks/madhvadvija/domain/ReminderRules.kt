package com.hcworks.madhvadvija.domain

/**
 * When a Sandhya reminder is due (spec section 16). Pure Kotlin, unit tested.
 *
 * A reminder names the current period only when it is a Sandhya period (Pratah, Madhyahna, Sayam, by the device clock)
 * and that period is still pending today. Nothing is sent at night or for a period that is already done or excused.
 */
object ReminderRules {

    /** The Sandhya period to remind about at [hour], or null when no reminder is due. */
    fun dueFor(hour: Int, pendingPeriods: Set<RitualPeriod>): RitualPeriod? {
        val current = DashboardLogic.periodFor(hour)
        return if (current in DashboardLogic.SANDHYA_PERIODS && current in pendingPeriods) current else null
    }
}
