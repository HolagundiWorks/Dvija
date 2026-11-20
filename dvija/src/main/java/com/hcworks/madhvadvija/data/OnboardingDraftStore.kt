package com.hcworks.madhvadvija.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hcworks.madhvadvija.domain.ActivityCategory
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.HouseholdObservance
import com.hcworks.madhvadvija.domain.OnboardingState
import com.hcworks.madhvadvija.domain.OnboardingStep
import com.hcworks.madhvadvija.domain.PaddhatiStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.onboardingDraft: DataStore<Preferences> by preferencesDataStore(name = "onboarding_draft")

/**
 * The onboarding draft in DataStore (spec sections 5 and 11). Saved after every answer, so back navigation and
 * process death keep the selections. The profile itself is written only by Finish, in Room.
 */
class OnboardingDraftStore(context: Context) {
    private val store = context.applicationContext.onboardingDraft

    val flow: Flow<OnboardingState> = store.data.map { decode(it) }

    suspend fun load(): OnboardingState = decode(store.data.first())

    suspend fun save(state: OnboardingState) {
        store.edit { encode(state, it) }
    }

    suspend fun clear() {
        store.edit { it.clear() }
    }

    private companion object {
        val STEP = stringPreferencesKey("step")
        val ASHRAMA = stringPreferencesKey("ashrama")
        val PADDHATI_STATUS = stringPreferencesKey("paddhati_status")
        val PADDHATI_ID = stringPreferencesKey("paddhati_id")
        val TRACKED = stringSetPreferencesKey("tracked")
        val HOUSEHOLD = stringSetPreferencesKey("household")
        val REMINDERS = booleanPreferencesKey("reminders")
        val JAPA_GOAL = longPreferencesKey("japa_goal")
        val EMPTY_CONFIRMED = booleanPreferencesKey("empty_confirmed")

        fun encode(state: OnboardingState, p: androidx.datastore.preferences.core.MutablePreferences) {
            p[STEP] = state.step.name
            if (state.ashrama != null) p[ASHRAMA] = state.ashrama.name else p.remove(ASHRAMA)
            p[PADDHATI_STATUS] = state.paddhatiStatus.name
            if (state.paddhatiId != null) p[PADDHATI_ID] = state.paddhatiId else p.remove(PADDHATI_ID)
            p[TRACKED] = state.tracked.map { it.name }.toSet()
            p[HOUSEHOLD] = state.householdObservances.map { it.name }.toSet()
            p[REMINDERS] = state.remindersEnabled
            if (state.japaGoal != null) p[JAPA_GOAL] = state.japaGoal else p.remove(JAPA_GOAL)
            p[EMPTY_CONFIRMED] = state.emptyRoutineConfirmed
        }

        /** Unknown or malformed values fall back to the defaults, never to a crash. */
        fun decode(p: Preferences): OnboardingState {
            val defaults = OnboardingState()
            return OnboardingState(
                step = p[STEP]?.let { runCatching { OnboardingStep.valueOf(it) }.getOrNull() } ?: defaults.step,
                ashrama = p[ASHRAMA]?.let { runCatching { Ashrama.valueOf(it) }.getOrNull() },
                paddhatiStatus = p[PADDHATI_STATUS]?.let { runCatching { PaddhatiStatus.valueOf(it) }.getOrNull() }
                    ?: defaults.paddhatiStatus,
                paddhatiId = p[PADDHATI_ID],
                tracked = p[TRACKED]?.mapNotNull { runCatching { ActivityCategory.valueOf(it) }.getOrNull() }?.toSet()
                    ?: defaults.tracked,
                householdObservances = p[HOUSEHOLD]
                    ?.mapNotNull { runCatching { HouseholdObservance.valueOf(it) }.getOrNull() }?.toSet()
                    ?: emptySet(),
                remindersEnabled = p[REMINDERS] ?: false,
                japaGoal = p[JAPA_GOAL],
                emptyRoutineConfirmed = p[EMPTY_CONFIRMED] ?: false,
            )
        }
    }
}
