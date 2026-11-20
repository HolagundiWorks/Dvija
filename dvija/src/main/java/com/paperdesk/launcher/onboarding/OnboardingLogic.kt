package com.paperdesk.launcher.onboarding

/** One local calendar day (yyyy-MM-dd) and the status of each activity on that day. */
data class DayRecord(val date: String, val statuses: Map<ActivityId, CompletionStatus>)

/**
 * Private consistency streak (Grihastha spec, section 7; brief section 6).
 *
 * - Only tracked activities count. A disabled category never breaks or penalizes the streak.
 * - An activity marked NOT_APPLICABLE is skipped.
 * - EXCUSED keeps the streak alive but does not add to it. It is only set by the user.
 * - Today is not yet missed: if today is incomplete, today is skipped, not broken.
 * - A past day with any eligible activity not COMPLETED or EXCUSED breaks the streak.
 * - A day with nothing eligible is neutral and is skipped.
 *
 * [days] is newest first.
 */
object StreakPolicy {
    fun currentStreak(days: List<DayRecord>, tracked: Set<ActivityId>, today: String): Int {
        var streak = 0
        for (day in days) {
            val eligible = tracked.filter { day.statuses[it] != CompletionStatus.NOT_APPLICABLE }
            if (eligible.isEmpty()) continue
            val states = eligible.map { day.statuses[it] ?: CompletionStatus.PENDING }
            val allDone = states.all { it == CompletionStatus.COMPLETED || it == CompletionStatus.EXCUSED }
            if (day.date == today && !allDone) continue // today is still open
            if (!allDone) break
            if (states.any { it == CompletionStatus.COMPLETED }) streak++
        }
        return streak
    }
}

/**
 * Encodes the draft for SavedStateHandle, so the wizard survives process death and back navigation.
 * Only plain strings are used, so the encoding works in unit tests and in Bundles.
 */
object DraftCodec {
    private const val ASHRAMA = "ashrama"
    private const val PADDHATI_STATUS = "paddhatiStatus"
    private const val PADDHATI_ID = "paddhatiId"
    private const val TRACKED = "tracked"
    private const val REMINDERS = "reminders"
    private const val JAPA_GOAL = "japaGoal"

    fun encode(draft: OnboardingDraft): Map<String, String> = buildMap {
        draft.ashrama?.let { put(ASHRAMA, it.name) }
        put(PADDHATI_STATUS, draft.paddhatiStatus.name)
        draft.paddhatiId?.let { put(PADDHATI_ID, it) }
        put(TRACKED, draft.tracked.joinToString(",") { it.name })
        put(REMINDERS, draft.remindersEnabled.toString())
        draft.japaGoal?.let { put(JAPA_GOAL, it.toString()) }
    }

    /** Unknown or malformed values fall back to the defaults, never to a crash. */
    fun decode(map: Map<String, String>): OnboardingDraft {
        val defaults = OnboardingDraft()
        return OnboardingDraft(
            ashrama = map[ASHRAMA]?.let { runCatching { Ashrama.valueOf(it) }.getOrNull() },
            paddhatiStatus = map[PADDHATI_STATUS]?.let { runCatching { PaddhatiStatus.valueOf(it) }.getOrNull() }
                ?: defaults.paddhatiStatus,
            paddhatiId = map[PADDHATI_ID],
            tracked = map[TRACKED]?.let { raw ->
                raw.split(",").filter { it.isNotBlank() }
                    .mapNotNull { name -> runCatching { ActivityId.valueOf(name) }.getOrNull() }
                    .toSet()
            } ?: defaults.tracked,
            remindersEnabled = map[REMINDERS]?.toBooleanStrictOrNull() ?: defaults.remindersEnabled,
            japaGoal = map[JAPA_GOAL]?.toLongOrNull(),
        ).normalized()
    }
}
