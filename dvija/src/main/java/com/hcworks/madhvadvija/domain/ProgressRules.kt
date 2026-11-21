package com.hcworks.madhvadvija.domain

/**
 * Progress rules (spec section 9, 10). Pure Kotlin, unit tested.
 *
 * Past days can be corrected. Today can be changed while it is open. Future days and days before the routine
 * started cannot, because they have no record to correct.
 */
object ProgressRules {

    /** How many days the Progress screen shows, newest first. */
    const val WINDOW_DAYS = 30

    /**
     * True when a period on [date] can be marked done or excused. [state] is null when the period has no row.
     * Dates are local "yyyy-MM-dd", which compare correctly as strings.
     */
    fun isEditable(date: String, today: String, state: ActivityState?): Boolean =
        state != null &&
            date <= today &&
            state != ActivityState.NOT_APPLICABLE &&
            state != ActivityState.NOT_DUE

    /** Whether an excuse can be set on a period in [state]. A completed period is never overwritten by an excuse. */
    fun canExcuse(state: ActivityState?): Boolean =
        state == ActivityState.PENDING || state == ActivityState.MISSED || state == ActivityState.EXCUSED
}
