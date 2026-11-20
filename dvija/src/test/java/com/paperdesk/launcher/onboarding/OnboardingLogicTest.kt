package com.paperdesk.launcher.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingLogicTest {

    // Defaults (acceptance: defaults match the specification exactly)

    @Test
    fun defaults_areNotSetAshramaNotSetPaddhatiAndFiveActivitiesOn() {
        val draft = OnboardingDraft()
        assertNull(draft.ashrama)
        assertEquals(PaddhatiStatus.NOT_SET, draft.paddhatiStatus)
        assertNull(draft.paddhatiId)
        assertEquals(
            setOf(ActivityId.SANDHYA, ActivityId.PUJA, ActivityId.JAPA, ActivityId.SVADHYAYA, ActivityId.STOTRA),
            draft.tracked
        )
        assertFalse(draft.remindersEnabled)
        assertNull(draft.japaGoal)
    }

    @Test
    fun grihasthaObservances_areOffByDefault() {
        val tracked = OnboardingDraft().tracked
        ActivityId.GRIHASTHA_OBSERVANCES.forEach { assertFalse(it.name, it in tracked) }
    }

    // Validation

    @Test
    fun finish_isBlockedUntilAshramaIsChosen() {
        assertFalse(OnboardingDraft().canFinish)
        assertTrue(OnboardingDraft(ashrama = Ashrama.GRIHASTHA).canFinish)
    }

    @Test
    fun paddhati_notSetDoesNotBlockFinish() {
        val draft = OnboardingDraft(ashrama = Ashrama.BRAHMACHARI, paddhatiStatus = PaddhatiStatus.NOT_SET)
        assertTrue(draft.validate().isEmpty())
    }

    @Test
    fun paddhatiId_mustBeNullWhileNotSet() {
        val draft = OnboardingDraft(ashrama = Ashrama.OTHER, paddhatiId = "guru-x")
        assertFalse(draft.validate().isEmpty())
    }

    @Test
    fun verifiedPaddhati_requiresAnId() {
        val draft = OnboardingDraft(
            ashrama = Ashrama.OTHER,
            paddhatiStatus = PaddhatiStatus.VERIFIED_SELECTED,
            paddhatiId = " "
        )
        assertFalse(draft.validate().isEmpty())
    }

    @Test
    fun japaGoal_mustBeAtLeastOneWhenSet() {
        assertFalse(OnboardingDraft(ashrama = Ashrama.GRIHASTHA, japaGoal = 0).canFinish)
        assertTrue(OnboardingDraft(ashrama = Ashrama.GRIHASTHA, japaGoal = 108).canFinish)
    }

    // Toggles

    @Test
    fun toggles_areIndependentAndSandhyaStaysOn() {
        val draft = OnboardingDraft().withTracked(ActivityId.PUJA, false).withTracked(ActivityId.NAIVEDYA, true)
        assertFalse(ActivityId.PUJA in draft.tracked)
        assertTrue(ActivityId.NAIVEDYA in draft.tracked)
        assertTrue(ActivityId.JAPA in draft.tracked)
        // Sandhya cannot be switched off: normalized() keeps it on.
        assertTrue(ActivityId.SANDHYA in draft.copy(tracked = draft.tracked - ActivityId.SANDHYA).normalized().tracked)
    }

    // Draft codec (process death and back navigation)

    @Test
    fun draft_roundTripsThroughSavedState() {
        val draft = OnboardingDraft(
            ashrama = Ashrama.GRIHASTHA,
            tracked = setOf(ActivityId.SANDHYA, ActivityId.NAIVEDYA),
            remindersEnabled = true,
            japaGoal = 1008
        )
        assertEquals(draft, DraftCodec.decode(DraftCodec.encode(draft)))
    }

    @Test
    fun draft_decodesMalformedValuesToDefaults() {
        val decoded = DraftCodec.decode(mapOf("ashrama" to "NOPE", "japaGoal" to "x", "reminders" to "maybe"))
        assertNull(decoded.ashrama)
        assertNull(decoded.japaGoal)
        assertFalse(decoded.remindersEnabled)
        assertTrue(ActivityId.SANDHYA in decoded.tracked)
    }

    // Streak policy (private indicator; only tracked activities; excused keeps it alive)

    private fun day(date: String, vararg pairs: Pair<ActivityId, CompletionStatus>) =
        DayRecord(date, pairs.toMap())

    private val tracked = setOf(ActivityId.SANDHYA, ActivityId.PUJA)

    @Test
    fun streak_countsConsecutiveCompletedDays() {
        val days = listOf(
            day("2026-11-19", ActivityId.SANDHYA to CompletionStatus.COMPLETED, ActivityId.PUJA to CompletionStatus.COMPLETED),
            day("2026-11-18", ActivityId.SANDHYA to CompletionStatus.COMPLETED, ActivityId.PUJA to CompletionStatus.COMPLETED),
            day("2026-11-17", ActivityId.SANDHYA to CompletionStatus.MISSED, ActivityId.PUJA to CompletionStatus.COMPLETED),
        )
        assertEquals(2, StreakPolicy.currentStreak(days, tracked, today = "2026-11-20"))
    }

    @Test
    fun streak_todayStillOpenDoesNotBreakIt() {
        val days = listOf(
            day("2026-11-20", ActivityId.SANDHYA to CompletionStatus.PENDING, ActivityId.PUJA to CompletionStatus.PENDING),
            day("2026-11-19", ActivityId.SANDHYA to CompletionStatus.COMPLETED, ActivityId.PUJA to CompletionStatus.COMPLETED),
        )
        assertEquals(1, StreakPolicy.currentStreak(days, tracked, today = "2026-11-20"))
    }

    @Test
    fun streak_disabledCategoryIsIgnored() {
        // Puja is not tracked, so a missing Puja must not break the streak.
        val onlySandhya = setOf(ActivityId.SANDHYA)
        val days = listOf(day("2026-11-19", ActivityId.SANDHYA to CompletionStatus.COMPLETED))
        assertEquals(1, StreakPolicy.currentStreak(days, onlySandhya, today = "2026-11-20"))
    }

    @Test
    fun streak_excusedDayKeepsStreakButDoesNotAdd() {
        val days = listOf(
            day("2026-11-19", ActivityId.SANDHYA to CompletionStatus.EXCUSED, ActivityId.PUJA to CompletionStatus.EXCUSED),
            day("2026-11-18", ActivityId.SANDHYA to CompletionStatus.COMPLETED, ActivityId.PUJA to CompletionStatus.COMPLETED),
        )
        assertEquals(1, StreakPolicy.currentStreak(days, tracked, today = "2026-11-20"))
    }

    @Test
    fun streak_notApplicableActivityIsSkipped() {
        val days = listOf(
            day("2026-11-19", ActivityId.SANDHYA to CompletionStatus.COMPLETED, ActivityId.PUJA to CompletionStatus.NOT_APPLICABLE),
        )
        assertEquals(1, StreakPolicy.currentStreak(days, tracked, today = "2026-11-20"))
    }
}
