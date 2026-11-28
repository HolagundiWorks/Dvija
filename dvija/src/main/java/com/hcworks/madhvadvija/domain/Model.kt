package com.hcworks.madhvadvija.domain

// Domain types from Final Developer Specification section 12. Religious eligibility is data, never UI logic (section 11).

enum class Ashrama { BRAHMACHARI, GRIHASTHA }

enum class PaddhatiStatus { NOT_SET, SELECTED }

enum class ActivityCategory { SANDHYA, PUJA, JAPA, SVADHYAYA, STOTRA, HOUSEHOLD }

enum class RitualPeriod { PRATAH, MADHYAHNA, SAYAM, RATRI, ANYTIME }

/** EXCUSED is set only by the user, from the Progress screen (spec sections 9 and 12). It keeps a streak alive but does not add to it. */
enum class ActivityState { NOT_DUE, PENDING, COMPLETED, MISSED, SKIPPED, NOT_APPLICABLE, EXCUSED }

enum class ObligationClass { NITYA_KARMA, NITYA_ACHARA, OPTIONAL_SADHANA, NAIMITTIKA }

/**
 * Opt-in household observances (spec section 7). Only offered to Grihastha; none is on by default.
 * The obligation class is a placeholder until a reviewer confirms it (see docs/spec/STATUS.md, "Open").
 */
enum class HouseholdObservance(val obligationClass: ObligationClass) {
    NAIVEDYA(ObligationClass.NITYA_ACHARA),
    VAISHVADEVA(ObligationClass.NITYA_KARMA),
    PANCHA_MAHAYAJNA_BRAHMA(ObligationClass.NITYA_KARMA),
    PANCHA_MAHAYAJNA_DEVA(ObligationClass.NITYA_KARMA),
    PANCHA_MAHAYAJNA_PITRU(ObligationClass.NITYA_KARMA),
    PANCHA_MAHAYAJNA_BHUTA(ObligationClass.NITYA_KARMA),
    PANCHA_MAHAYAJNA_MANUSHYA(ObligationClass.NITYA_KARMA),
    EKADASHI(ObligationClass.NAIMITTIKA),
    DVADASHI(ObligationClass.NAIMITTIKA),
    NAIMITTIKA_KARMA(ObligationClass.NAIMITTIKA),
}

enum class OnboardingStep { WELCOME, ASHRAMA, PADDHATI, ACTIVITIES, PREFERENCES, REVIEW, FINISH }

/** Draft answers before Finish (spec section 12). Nothing is persisted as a profile until Finish. */
data class OnboardingState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val ashrama: Ashrama? = null,
    val paddhatiStatus: PaddhatiStatus = PaddhatiStatus.NOT_SET,
    val paddhatiId: String? = null,
    val tracked: Set<ActivityCategory> = DEFAULT_TRACKED,
    val householdObservances: Set<HouseholdObservance> = emptySet(),
    val remindersEnabled: Boolean = false,
    val japaGoal: Long? = null,
    /** Set when the user confirms an empty custom routine (spec section 5). */
    val emptyRoutineConfirmed: Boolean = false,
) {
    companion object {
        /** Preselected for both paths (spec sections 6 and 7). Enabled means tracked, not prescribed. */
        val DEFAULT_TRACKED: Set<ActivityCategory> =
            setOf(ActivityCategory.SANDHYA, ActivityCategory.PUJA, ActivityCategory.JAPA, ActivityCategory.SVADHYAYA, ActivityCategory.STOTRA)
    }
}

data class ValidationIssue(val field: String, val message: String, val blocking: Boolean)
