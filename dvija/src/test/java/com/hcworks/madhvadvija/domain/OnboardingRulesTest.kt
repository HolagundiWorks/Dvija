package com.hcworks.madhvadvija.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingRulesTest {

    @Test
    fun defaults_matchTheSpecification() {
        val s = OnboardingState()
        assertNull(s.ashrama)
        assertEquals(PaddhatiStatus.NOT_SET, s.paddhatiStatus)
        assertEquals(setOf(ActivityCategory.SANDHYA, ActivityCategory.PUJA, ActivityCategory.JAPA, ActivityCategory.SVADHYAYA, ActivityCategory.STOTRA), s.tracked)
        assertTrue(s.householdObservances.isEmpty())
        assertFalse(s.remindersEnabled)
        assertNull(s.japaGoal)
    }

    @Test
    fun ashrama_isRequiredBeforeContinuingOrFinishing() {
        assertFalse(OnboardingRules.canContinue(OnboardingStep.ASHRAMA, OnboardingState()))
        assertFalse(OnboardingRules.canFinish(OnboardingState()))
        assertTrue(OnboardingRules.canContinue(OnboardingStep.ASHRAMA, OnboardingState(ashrama = Ashrama.BRAHMACHARI)))
    }

    @Test
    fun paddhatiNotSet_doesNotBlockFinish() {
        assertTrue(OnboardingRules.canFinish(OnboardingState(ashrama = Ashrama.GRIHASTHA)))
    }

    @Test
    fun notSetPaddhati_cannotCarryAnId() {
        val issues = OnboardingRules.validate(OnboardingState(ashrama = Ashrama.GRIHASTHA, paddhatiId = "guru_family"))
        assertTrue(issues.any { it.field == "paddhati" && it.blocking })
    }

    @Test
    fun selectedPaddhati_needsAnId() {
        val missing = OnboardingState(ashrama = Ashrama.GRIHASTHA, paddhatiStatus = PaddhatiStatus.SELECTED)
        assertFalse(OnboardingRules.canFinish(missing))
        assertTrue(OnboardingRules.canFinish(missing.copy(paddhatiId = "guru_family")))
    }

    @Test
    fun householdObservances_areForbiddenForBrahmachari() {
        val s = OnboardingState(ashrama = Ashrama.BRAHMACHARI, householdObservances = setOf(HouseholdObservance.NAIVEDYA))
        assertFalse(OnboardingRules.canFinish(s))
        assertTrue(OnboardingRules.householdFor(s).isEmpty())
    }

    @Test
    fun emptyRoutine_needsExplicitConfirmation() {
        val empty = OnboardingState(ashrama = Ashrama.BRAHMACHARI, tracked = emptySet())
        assertFalse(OnboardingRules.canFinish(empty))
        assertTrue(OnboardingRules.canFinish(empty.copy(emptyRoutineConfirmed = true)))
    }

    @Test
    fun japaGoal_mustBeAtLeastOne() {
        assertFalse(OnboardingRules.canFinish(OnboardingState(ashrama = Ashrama.GRIHASTHA, japaGoal = 0)))
        assertTrue(OnboardingRules.canFinish(OnboardingState(ashrama = Ashrama.GRIHASTHA, japaGoal = 108)))
    }

    @Test
    fun stepsMoveForwardAndBackAndStopAtTheEnds() {
        assertEquals(OnboardingStep.ASHRAMA, OnboardingRules.nextStep(OnboardingStep.WELCOME))
        assertEquals(OnboardingStep.FINISH, OnboardingRules.nextStep(OnboardingStep.FINISH))
        assertEquals(OnboardingStep.WELCOME, OnboardingRules.previousStep(OnboardingStep.WELCOME))
    }
}
