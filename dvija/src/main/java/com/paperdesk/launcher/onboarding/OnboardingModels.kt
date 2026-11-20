package com.paperdesk.launcher.onboarding

/** Ashrama has no default: onboarding asks the user to choose one. */
enum class Ashrama { BRAHMACHARI, GRIHASTHA, OTHER }

/** Paddhati starts NOT_SET. Procedural instructions are shown only for a verified selection. */
enum class PaddhatiStatus { NOT_SET, VERIFIED_SELECTED }

/**
 * Tracked activity categories. Enabled means tracked, not ritually prescribed for the user.
 * The four Grihastha observances are off by default.
 */
enum class ActivityId {
    SANDHYA, PUJA, JAPA, SVADHYAYA, STOTRA,
    NAIVEDYA, VAISHVADEVA, BRAHMA_YAJNA, PANCHA_MAHAYAJNA;

    companion object {
        /** The five categories that are on when onboarding starts. */
        val DEFAULT_TRACKED: Set<ActivityId> = setOf(SANDHYA, PUJA, JAPA, SVADHYAYA, STOTRA)

        /** Household observances, offered only as optional references. Off by default. */
        val GRIHASTHA_OBSERVANCES: Set<ActivityId> = setOf(NAIVEDYA, VAISHVADEVA, BRAHMA_YAJNA, PANCHA_MAHAYAJNA)
    }
}

/** The three independently logged Sandhya periods. */
enum class SandhyaPeriod { PRATAH, MADHYAHNIKA, SAYAM }

/**
 * Daily status. EXCUSED is only set when the user chooses it. A future period is never MISSED before it ends.
 */
enum class CompletionStatus { PENDING, COMPLETED, MISSED, NOT_APPLICABLE, EXCUSED }

/**
 * Onboarding answers before Finish. Nothing here is persisted as a profile until Finish is pressed.
 * [ashrama] is null until the user chooses; Finish is blocked while it is null.
 */
data class OnboardingDraft(
    val ashrama: Ashrama? = null,
    val paddhatiStatus: PaddhatiStatus = PaddhatiStatus.NOT_SET,
    val paddhatiId: String? = null,
    val tracked: Set<ActivityId> = ActivityId.DEFAULT_TRACKED,
    val remindersEnabled: Boolean = false,
    val japaGoal: Long? = null,
) {
    /** Validation messages. Empty means the draft can be finished. */
    fun validate(): List<String> {
        val errors = mutableListOf<String>()
        if (ashrama == null) errors += "ashrama"
        if (paddhatiStatus == PaddhatiStatus.NOT_SET && paddhatiId != null) {
            errors += "paddhatiId must be null while paddhati is NOT_SET"
        }
        if (paddhatiStatus == PaddhatiStatus.VERIFIED_SELECTED && paddhatiId.isNullOrBlank()) {
            errors += "paddhatiId is required for a verified paddhati"
        }
        if (japaGoal != null && japaGoal < 1) errors += "japaGoal must be at least 1 when set"
        return errors
    }

    val canFinish: Boolean get() = validate().isEmpty()

    fun withTracked(activity: ActivityId, on: Boolean): OnboardingDraft =
        copy(tracked = if (on) tracked + activity else tracked - activity)

    /** Sandhya is always tracked: it is the core daily practice. */
    fun normalized(): OnboardingDraft = copy(tracked = tracked + ActivityId.SANDHYA)
}

/** The persisted profile. Written only by a successful Finish. */
data class PracticeProfile(
    val schemaVersion: Int = SCHEMA_VERSION,
    val ashrama: Ashrama,
    val paddhatiStatus: PaddhatiStatus,
    val paddhatiId: String?,
    val tracked: Set<ActivityId>,
    val remindersEnabled: Boolean,
    val japaGoal: Long?,
    val createdAt: Long,
    val updatedAt: Long,
    val onboardingComplete: Boolean,
) {
    companion object {
        const val SCHEMA_VERSION = 1
    }
}
