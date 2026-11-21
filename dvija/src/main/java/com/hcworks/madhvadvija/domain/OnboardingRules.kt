package com.hcworks.madhvadvija.domain

/**
 * Onboarding validation (spec section 5). Pure Kotlin, so it is unit tested without Android.
 *
 * - Ashrama is required before continuing. It is never inferred.
 * - Paddhati is optional. NOT_SET must not carry a paddhati id.
 * - Household observances are for Grihastha only. A Brahmachari routine carries none.
 * - An empty routine is allowed only after the user confirms it explicitly.
 */
object OnboardingRules {

    /** Share of the onboarding steps reached, from 0 to 1, for the progress bar. Steps are counted from the first. */
    fun progressFraction(step: OnboardingStep, total: Int): Float = (step.ordinal + 1f) / total


    fun validate(state: OnboardingState): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()
        if (state.ashrama == null) {
            issues += ValidationIssue("ashrama", "Choose an ashrama to continue.", blocking = true)
        }
        when (state.paddhatiStatus) {
            PaddhatiStatus.NOT_SET -> if (state.paddhatiId != null) {
                issues += ValidationIssue("paddhati", "No paddhati id while paddhati is not set.", blocking = true)
            }
            PaddhatiStatus.SELECTED -> if (state.paddhatiId.isNullOrBlank()) {
                issues += ValidationIssue("paddhati", "A selected paddhati needs its reference id.", blocking = true)
            }
        }
        state.japaGoal?.let { goal ->
            if (goal < 1) issues += ValidationIssue("japaGoal", "A personal goal must be at least 1.", blocking = true)
        }
        if (state.ashrama == Ashrama.BRAHMACHARI && state.householdObservances.isNotEmpty()) {
            issues += ValidationIssue("household", "Household observances are only for Grihastha.", blocking = true)
        }
        if (state.tracked.isEmpty() && !state.emptyRoutineConfirmed) {
            issues += ValidationIssue("tracked", "No activities are tracked. Confirm an empty routine to continue.", blocking = true)
        }
        return issues
    }

    /** Whether the wizard may move past [step] for the current answers. */
    fun canContinue(step: OnboardingStep, state: OnboardingState): Boolean = when (step) {
        OnboardingStep.ASHRAMA -> state.ashrama != null
        OnboardingStep.ACTIVITIES -> state.tracked.isNotEmpty() || state.emptyRoutineConfirmed
        else -> true
    }

    fun canFinish(state: OnboardingState): Boolean = validate(state).none { it.blocking }

    /** Household observances the profile may hold, given the ashrama. */
    fun householdFor(state: OnboardingState): Set<HouseholdObservance> =
        if (state.ashrama == Ashrama.GRIHASTHA) state.householdObservances else emptySet()

    fun nextStep(step: OnboardingStep): OnboardingStep =
        OnboardingStep.entries.getOrElse(step.ordinal + 1) { step }

    fun previousStep(step: OnboardingStep): OnboardingStep =
        OnboardingStep.entries.getOrElse(step.ordinal - 1) { step }
}
