package com.hcworks.madhvadvija.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.hcworks.madhvadvija.domain.ActivityCategory
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.HouseholdObservance
import com.hcworks.madhvadvija.domain.OnboardingState
import com.hcworks.madhvadvija.domain.OnboardingStep
import com.hcworks.madhvadvija.domain.PaddhatiStatus
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Spec section 17, acceptance test 3: the onboarding draft survives leaving and coming back. A new store instance
 * reads the same DataStore file. This runs in the same process, so it does not cover a real process kill.
 */
@RunWith(AndroidJUnit4::class)
class OnboardingDraftRestoreTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var store: OnboardingDraftStore

    @Before
    fun setUp() = runBlocking {
        store = OnboardingDraftStore(context)
        store.clear()
    }

    @After
    fun tearDown() = runBlocking {
        store.clear()
    }

    @Test
    fun draftSurvivesReopening() = runBlocking {
        val draft = OnboardingState(
            step = OnboardingStep.entries[2],
            ashrama = Ashrama.GRIHASTHA,
            paddhatiStatus = PaddhatiStatus.SELECTED,
            paddhatiId = "guru_family",
            tracked = setOf(ActivityCategory.SANDHYA, ActivityCategory.JAPA),
            householdObservances = setOf(HouseholdObservance.EKADASHI),
            remindersEnabled = true,
            japaGoal = 108L,
            emptyRoutineConfirmed = false,
        )
        store.save(draft)

        assertEquals(draft, OnboardingDraftStore(context).load())
    }

    @Test
    fun clearedDraftReturnsTheDefaults() = runBlocking {
        store.save(OnboardingState(ashrama = Ashrama.BRAHMACHARI, japaGoal = 10L))
        store.clear()

        assertEquals(OnboardingState(), OnboardingDraftStore(context).load())
    }
}
