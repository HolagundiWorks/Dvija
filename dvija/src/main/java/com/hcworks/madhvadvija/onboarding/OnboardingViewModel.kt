package com.hcworks.madhvadvija.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.domain.ActivityCategory
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.HouseholdObservance
import com.hcworks.madhvadvija.domain.OnboardingRules
import com.hcworks.madhvadvija.domain.OnboardingState
import com.hcworks.madhvadvija.domain.PaddhatiStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The seven-step onboarding (spec section 5). Every answer is saved to the DataStore draft at once, so Back and
 * process death keep it. Nothing is written to the profile until [finish].
 */
class OnboardingViewModel(
    private val container: AppContainer,
    private val nowMillis: () -> Long = System::currentTimeMillis,
    private val todayKey: () -> String = { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) },
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    private var finishing = false

    init {
        viewModelScope.launch { _state.value = container.draftStore.load() }
    }

    private fun update(transform: (OnboardingState) -> OnboardingState) {
        val next = transform(_state.value)
        _state.value = next
        viewModelScope.launch { container.draftStore.save(next) }
    }

    fun chooseAshrama(ashrama: Ashrama) = update { current ->
        // Household observances belong to Grihastha. Switching to Brahmachari clears them from the draft.
        val household = if (ashrama == Ashrama.GRIHASTHA) current.householdObservances else emptySet()
        current.copy(ashrama = ashrama, householdObservances = household)
    }

    /** NOT_SET (the default), a label-only Guru or family choice, or a paddhati with an installed guide (spec section 5). */
    fun choosePaddhati(status: PaddhatiStatus, id: String? = null) = update {
        it.copy(paddhatiStatus = status, paddhatiId = if (status == PaddhatiStatus.SELECTED) id else null)
    }

    fun setTracked(category: ActivityCategory, on: Boolean) = update {
        it.copy(tracked = if (on) it.tracked + category else it.tracked - category, emptyRoutineConfirmed = false)
    }

    fun setHousehold(observance: HouseholdObservance, on: Boolean) = update {
        it.copy(householdObservances = if (on) it.householdObservances + observance else it.householdObservances - observance)
    }

    fun setReminders(on: Boolean) = update { it.copy(remindersEnabled = on) }

    fun setJapaGoal(goal: Long?) = update { it.copy(japaGoal = goal) }

    fun setEmptyRoutineConfirmed(confirmed: Boolean) = update { it.copy(emptyRoutineConfirmed = confirmed) }

    fun goTo(step: com.hcworks.madhvadvija.domain.OnboardingStep) = update { it.copy(step = step) }

    /** Moves forward when the current step is valid. Returns false if the step blocks. */
    fun next(): Boolean {
        val current = _state.value
        if (!OnboardingRules.canContinue(current.step, current)) return false
        update { it.copy(step = OnboardingRules.nextStep(it.step)) }
        return true
    }

    fun back() = update { it.copy(step = OnboardingRules.previousStep(it.step)) }

    /**
     * Persists the profile atomically, clears the draft and calls [onDone]. A repeated tap is ignored while the
     * first call runs, and a completed profile is never written twice.
     */
    fun finish(onDone: () -> Unit) {
        if (finishing) return
        val snapshot = _state.value
        if (!OnboardingRules.canFinish(snapshot)) return
        finishing = true
        viewModelScope.launch {
            container.profiles.finishOnboarding(snapshot, nowMillis(), todayKey())
            container.draftStore.clear()
            finishing = false
            onDone()
        }
    }
}
