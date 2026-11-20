package com.paperdesk.launcher.ui

import androidx.annotation.ColorRes
import com.paperdesk.launcher.R

/** Shared practice-day status colours (dashboard week + dialogs). */
/**
 * Four states from the Nityanushthana brief: completed, missed, pending, not applicable.
 * [SKIPPED] is the "missed" state. A past day is missed unless all prescribed Sandhyas were done.
 */
enum class DayStatus {
    COMPLETE,
    SKIPPED,
    PENDING,
    FUTURE,
    NOT_APPLICABLE;

    @get:ColorRes
    val accent: Int
        get() = when (this) {
            COMPLETE -> R.color.md_support_success
            SKIPPED -> R.color.md_support_error
            PENDING, FUTURE, NOT_APPLICABLE -> R.color.md_border_strong
        }

    companion object {
        /** [pendingToday] is true only for today with fewer than 3 done: today is not yet missed. */
        fun sandhyaDay(done: Int, future: Boolean, pendingToday: Boolean): DayStatus = when {
            future -> FUTURE
            done == 3 -> COMPLETE
            pendingToday -> PENDING
            else -> SKIPPED
        }
    }
}
