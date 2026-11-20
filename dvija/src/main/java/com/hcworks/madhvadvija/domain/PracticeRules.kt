package com.hcworks.madhvadvija.domain

/**
 * Practice rules (spec section 10). Pure Kotlin, unit tested.
 *
 * A checked box is a record that the user marked the practice done. It is not proof of correct performance
 * (spec section 10), so no UI wording claims correctness.
 */
object PracticeRules {

    /** Marking a period done or undoing it. Undo returns the row to PENDING, and the change is still audited. */
    fun toggled(state: ActivityState): ActivityState = when (state) {
        ActivityState.COMPLETED -> ActivityState.PENDING
        else -> ActivityState.COMPLETED
    }

    /** A personal goal is reached when the total meets it. With no goal, nothing is reached automatically. */
    fun goalReached(total: Long, goal: Long?): Boolean = goal != null && goal > 0 && total >= goal

    /** Counts can be corrected with a negative entry, so the total never needs an edit to history. */
    fun isValidCount(amount: Long): Boolean = amount != 0L && amount in -100_000L..100_000L
}
