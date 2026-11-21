package com.hcworks.madhvadvija.domain

/**
 * Practice rules (spec section 10). Pure Kotlin, unit tested.
 *
 * A checked box is a record that the user marked the practice done. It is not proof of correct performance
 * (spec section 10), so no UI wording claims correctness.
 */
object PracticeRules {

    /** Count amounts offered on the Japa cards. */
    val COUNT_AMOUNTS: List<Long> = listOf(1L, 10L, 108L)

    /** Minute amounts offered on the Svadhyaya and Stotra cards. */
    val MINUTE_AMOUNTS: List<Long> = listOf(5L, 10L, 15L)

    /** Marking a period done or undoing it. Undo returns the row to PENDING, and the change is still audited. */
    fun toggled(state: ActivityState): ActivityState = when (state) {
        ActivityState.COMPLETED -> ActivityState.PENDING
        else -> ActivityState.COMPLETED
    }

    /**
     * The state a period returns to when its record is reopened (undo, or a removed excuse). A past day cannot still
     * be pending, so an open period on a past [date] is MISSED. Dates are local "yyyy-MM-dd".
     */
    fun reopened(date: String, today: String): ActivityState =
        if (date < today) ActivityState.MISSED else ActivityState.PENDING

    /** A personal goal is reached when the total meets it. With no goal, nothing is reached automatically. */
    fun goalReached(total: Long, goal: Long?): Boolean = goal != null && goal > 0 && total >= goal

    /** A logged duration is a positive number of minutes, up to ten hours. Durations are not corrected with negatives. */
    fun isValidDuration(minutes: Long): Boolean = minutes in 1L..600L

    /** Counts can be corrected with a negative entry, so the total never needs an edit to history. */
    fun isValidCount(amount: Long): Boolean = amount != 0L && amount in -100_000L..100_000L
}
