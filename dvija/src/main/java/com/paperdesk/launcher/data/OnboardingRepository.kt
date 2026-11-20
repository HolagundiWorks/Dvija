package com.paperdesk.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.paperdesk.launcher.onboarding.ActivityId
import com.paperdesk.launcher.onboarding.Ashrama
import com.paperdesk.launcher.onboarding.OnboardingDraft
import com.paperdesk.launcher.onboarding.PaddhatiStatus
import com.paperdesk.launcher.onboarding.PracticeProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.onboardingStore: DataStore<Preferences> by preferencesDataStore(name = "dvija_profile")

/**
 * The practice profile in DataStore (Grihastha spec, section 6).
 *
 * The profile is written only by [finish]. Daily logs are kept in Room (see [PracticeDatabase]), so the two
 * stores are never written as one transaction. Finish is safe to repeat: it checks the completion flag inside
 * the DataStore edit, so a second press creates nothing.
 */
class OnboardingRepository(context: Context) {
    private val store = context.applicationContext.onboardingStore

    val completeFlow: Flow<Boolean> = store.data.map { it[KEY_COMPLETE] == true }

    /** The stored profile, or null before onboarding is finished. */
    suspend fun profile(): PracticeProfile? {
        val p = store.data.first()
        if (p[KEY_COMPLETE] != true) return null
        return p.toProfile()
    }

    /**
     * Creates the profile. Returns true if this call created it, false if the profile already existed.
     * The draft must pass [OnboardingDraft.canFinish]; otherwise nothing is written.
     */
    suspend fun finish(draft: OnboardingDraft, now: Long): Boolean {
        val normalized = draft.normalized()
        require(normalized.canFinish) { "Finish requires a complete draft: ${normalized.validate()}" }
        var created = false
        store.edit { p ->
            if (p[KEY_COMPLETE] == true) return@edit // already finished: do not duplicate or overwrite
            writeDraft(p, normalized, createdAt = now, updatedAt = now)
            p[KEY_COMPLETE] = true
            created = true
        }
        return created
    }

    /** Settings > Daily Routine: changes answers, keeps the creation time. Daily logs are not touched. */
    suspend fun updateProfile(draft: OnboardingDraft, now: Long) {
        val normalized = draft.normalized()
        require(normalized.canFinish) { "Update requires a complete draft: ${normalized.validate()}" }
        store.edit { p ->
            if (p[KEY_COMPLETE] != true) return@edit
            val created = p[KEY_CREATED] ?: now
            writeDraft(p, normalized, createdAt = created, updatedAt = now)
        }
    }

    private fun writeDraft(p: MutablePreferences, d: OnboardingDraft, createdAt: Long, updatedAt: Long) {
        p[KEY_SCHEMA] = PracticeProfile.SCHEMA_VERSION
        p[KEY_ASHRAMA] = d.ashrama!!.name
        p[KEY_PADDHATI_STATUS] = d.paddhatiStatus.name
        if (d.paddhatiId != null) p[KEY_PADDHATI_ID] = d.paddhatiId else p.remove(KEY_PADDHATI_ID)
        p[KEY_TRACKED] = d.tracked.map { it.name }.toSet()
        p[KEY_REMINDERS] = d.remindersEnabled
        if (d.japaGoal != null) p[KEY_JAPA_GOAL] = d.japaGoal else p.remove(KEY_JAPA_GOAL)
        p[KEY_CREATED] = createdAt
        p[KEY_UPDATED] = updatedAt
    }

    private fun Preferences.toProfile(): PracticeProfile? {
        val ashrama = this[KEY_ASHRAMA]?.let { runCatching { Ashrama.valueOf(it) }.getOrNull() } ?: return null
        val status = this[KEY_PADDHATI_STATUS]?.let { runCatching { PaddhatiStatus.valueOf(it) }.getOrNull() }
            ?: PaddhatiStatus.NOT_SET
        return PracticeProfile(
            schemaVersion = this[KEY_SCHEMA] ?: PracticeProfile.SCHEMA_VERSION,
            ashrama = ashrama,
            paddhatiStatus = status,
            paddhatiId = this[KEY_PADDHATI_ID],
            tracked = (this[KEY_TRACKED] ?: emptySet())
                .mapNotNull { runCatching { ActivityId.valueOf(it) }.getOrNull() }
                .toSet() + ActivityId.SANDHYA,
            remindersEnabled = this[KEY_REMINDERS] ?: false,
            japaGoal = this[KEY_JAPA_GOAL],
            createdAt = this[KEY_CREATED] ?: 0L,
            updatedAt = this[KEY_UPDATED] ?: 0L,
            onboardingComplete = this[KEY_COMPLETE] == true,
        )
    }

    private companion object {
        val KEY_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val KEY_SCHEMA = intPreferencesKey("schema_version")
        val KEY_ASHRAMA = stringPreferencesKey("ashrama")
        val KEY_PADDHATI_STATUS = stringPreferencesKey("paddhati_status")
        val KEY_PADDHATI_ID = stringPreferencesKey("paddhati_id")
        val KEY_TRACKED = stringSetPreferencesKey("tracked_activities")
        val KEY_REMINDERS = booleanPreferencesKey("reminders_enabled")
        val KEY_JAPA_GOAL = longPreferencesKey("japa_goal")
        val KEY_CREATED = longPreferencesKey("created_at")
        val KEY_UPDATED = longPreferencesKey("updated_at")
    }
}
