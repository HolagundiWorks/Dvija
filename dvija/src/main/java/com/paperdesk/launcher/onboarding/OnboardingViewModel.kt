package com.paperdesk.launcher.onboarding

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The seven onboarding steps, in order (Grihastha spec, section 3). */
enum class OnboardingStep { WELCOME, ASHRAMA, PADDHATI, ACTIVITIES, OBSERVANCES, REMINDERS_GOALS, REVIEW }

/**
 * Holds the wizard draft and the current step. The draft is saved in [SavedStateHandle], so Back navigation and
 * process death keep the answers. Nothing is written to the profile here; Finish does that (see OnboardingRepository).
 */
class OnboardingViewModel(private val handle: SavedStateHandle) : ViewModel() {

    private val _draft = MutableStateFlow(DraftCodec.decode(restoredMap()))
    val draft: StateFlow<OnboardingDraft> = _draft.asStateFlow()

    private val _step = MutableStateFlow(
        OnboardingStep.entries.getOrElse(handle.get<Int>(KEY_STEP) ?: 0) { OnboardingStep.WELCOME }
    )
    val step: StateFlow<OnboardingStep> = _step.asStateFlow()

    /** True once the profile was loaded for editing (Settings → Daily Routine), so it is not loaded twice. */
    var seeded: Boolean
        get() = handle.get<Boolean>(KEY_SEEDED) ?: false
        set(value) { handle[KEY_SEEDED] = value }

    private fun restoredMap(): Map<String, String> {
        @Suppress("UNCHECKED_CAST")
        return (handle.get<HashMap<String, String>>(KEY_DRAFT) ?: HashMap())
    }

    fun update(transform: (OnboardingDraft) -> OnboardingDraft) {
        _draft.update(transform)
        handle[KEY_DRAFT] = HashMap(DraftCodec.encode(_draft.value))
    }

    /** Replaces the draft with the saved profile when editing from Settings. */
    fun seed(profileDraft: OnboardingDraft) {
        _draft.value = profileDraft.normalized()
        handle[KEY_DRAFT] = HashMap(DraftCodec.encode(_draft.value))
        seeded = true
    }

    /** Validation for the current step. Null means the step may continue. */
    fun blockReason(step: OnboardingStep = _step.value): String? = when (step) {
        OnboardingStep.ASHRAMA -> if (_draft.value.ashrama == null) "ashrama" else null
        else -> null
    }

    fun next(): Boolean {
        if (blockReason() != null) return false
        val index = OnboardingStep.entries.indexOf(_step.value)
        if (index < OnboardingStep.entries.lastIndex) moveTo(OnboardingStep.entries[index + 1])
        return true
    }

    fun back(): Boolean {
        val index = OnboardingStep.entries.indexOf(_step.value)
        if (index == 0) return false
        moveTo(OnboardingStep.entries[index - 1])
        return true
    }

    private fun moveTo(step: OnboardingStep) {
        _step.value = step
        handle[KEY_STEP] = step.ordinal
    }

    companion object {
        private const val KEY_DRAFT = "draft"
        private const val KEY_STEP = "step"
        private const val KEY_SEEDED = "seeded"
    }
}
