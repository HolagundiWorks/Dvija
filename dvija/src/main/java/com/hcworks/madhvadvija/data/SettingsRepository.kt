package com.hcworks.madhvadvija.data

import androidx.room.withTransaction
import com.hcworks.madhvadvija.domain.ActivityCatalogue
import com.hcworks.madhvadvija.domain.ActivityCategory
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.HouseholdObservance
import kotlinx.coroutines.flow.Flow

/**
 * Settings changes (spec sections 4 and 8). Every change keeps history:
 * - An ashrama change writes a new ProfileRevision. Future schedule is regenerated; completed logs stay as they were.
 * - Switching an activity off removes only its pending rows for today. Completed rows and sessions stay.
 */
class SettingsRepository(private val db: PracticeDatabase, private val profiles: ProfileRepository) {

    private val profileId = PracticeDatabase.PROFILE_ID

    fun observeTheme(): Flow<String?> = db.profiles().observeTheme(profileId)

    /**
     * Changes the ashrama. Grihastha to Brahmachari hides the household observances from today's schedule
     * (their switched-on state is kept, so switching back restores them).
     */
    suspend fun changeAshrama(to: Ashrama, now: Long, today: String) = db.withTransaction {
        val dao = db.profiles()
        val current = dao.profile(profileId) ?: return@withTransaction
        if (current.currentAshrama == to.name) return@withTransaction
        dao.setAshrama(profileId, to.name)
        dao.insertRevision(
            ProfileRevisionEntity(
                profileId = profileId,
                ashrama = to.name,
                paddhatiId = current.paddhatiId,
                effectiveFrom = now,
                reason = "ashrama changed to ${to.name}",
            ),
        )
        if (to == Ashrama.BRAHMACHARI) {
            val household = ActivityCatalogue.household.map { it.id }
            db.dailyActivities().deletePendingFor(profileId, today, household)
        }
        profiles.refreshDay(today)
    }

    /**
     * Changes the ritual paddhati (null: not selected). Like an ashrama change, it writes a ProfileRevision; past
     * records are not touched. Only a paddhati with an installed guide unlocks procedural content.
     */
    suspend fun changePaddhati(paddhatiId: String?, now: Long) = db.withTransaction {
        val dao = db.profiles()
        val current = dao.profile(profileId) ?: return@withTransaction
        if (current.paddhatiId == paddhatiId) return@withTransaction
        dao.setPaddhati(profileId, paddhatiId)
        dao.insertRevision(
            ProfileRevisionEntity(
                profileId = profileId,
                ashrama = current.currentAshrama,
                paddhatiId = paddhatiId,
                effectiveFrom = now,
                reason = "paddhati changed to ${paddhatiId ?: "not set"}",
            ),
        )
    }

    /** Switches an activity on or off. Switching off removes its pending rows for today only. */
    suspend fun setActivityEnabled(activityId: String, enabled: Boolean, today: String) = db.withTransaction {
        db.profiles().setActivityEnabled(profileId, activityId, enabled)
        if (!enabled) {
            db.dailyActivities().deletePendingFor(profileId, today, listOf(activityId))
        }
        profiles.refreshDay(today)
    }

    /** Sets the category toggle for the five core activities (Gayatri and Nama Japa share the Japa toggle). */
    suspend fun setCategoryEnabled(category: ActivityCategory, enabled: Boolean, today: String) {
        val ids = ActivityCatalogue.core.filter { it.category == category }.map { it.id }
        ids.forEach { setActivityEnabled(it, enabled, today) }
    }

    suspend fun setHouseholdEnabled(observance: HouseholdObservance, enabled: Boolean, today: String) {
        setActivityEnabled("household_${observance.name.lowercase()}", enabled, today)
    }

    /** A personal goal. Null clears it. Gayatri has no goal until its target is confirmed (spec: configure). */
    suspend fun setGoal(activityId: String, goal: Long?) {
        db.profiles().setGoal(profileId, activityId, goal)
    }

    /** Reminders are per profile for Sandhya. The config is "per-period", or null when off. Scheduling is in ReminderScheduler. */
    suspend fun setSandhyaReminders(enabled: Boolean) {
        db.profiles().setReminderConfig(profileId, "sandhya", if (enabled) "per-period" else null)
    }

    suspend fun setTheme(theme: String) {
        db.profiles().setTheme(profileId, theme)
    }

    /** Reads everything this profile holds, in one transaction, so the snapshot is consistent. */
    suspend fun exportSnapshot(): BackupSnapshot = db.withTransaction {
        val profiles = db.profiles()
        val profile = profiles.profile(profileId) ?: error("no profile to back up")
        BackupSnapshot(
            profile = profile,
            revisions = profiles.revisions(profileId),
            profileActivities = profiles.profileActivities(profileId),
            dailyActivities = db.dailyActivities().allForProfile(profileId),
            sessions = db.sessions().forProfile(profileId),
        )
    }

    /**
     * Replaces this profile's records with [snapshot]. The snapshot is checked first: it must be for this profile and
     * every reference (revision, daily row, session) must point at a row in the same snapshot. Any failure rolls back.
     */
    suspend fun restoreSnapshot(snapshot: BackupSnapshot) = db.withTransaction {
        require(snapshot.profile.id == profileId) { "this backup is for another profile" }
        require(
            snapshot.revisions.all { it.profileId == profileId } &&
                snapshot.profileActivities.all { it.profileId == profileId } &&
                snapshot.dailyActivities.all { it.profileId == profileId },
        ) { "a row belongs to another profile" }
        val revisionIds = snapshot.revisions.map { it.id }.toSet()
        require(snapshot.dailyActivities.all { it.profileRevisionId in revisionIds }) { "a daily row points at a missing revision" }
        val dailyIds = snapshot.dailyActivities.map { it.id }.toSet()
        require(snapshot.sessions.all { it.dailyActivityId == null || it.dailyActivityId in dailyIds }) { "a session points at a missing row" }

        val profiles = db.profiles()
        val daily = db.dailyActivities()
        val sessions = db.sessions()
        sessions.deleteForProfile(profileId)
        daily.deleteForProfile(profileId)
        profiles.deleteProfileActivities(profileId)
        profiles.deleteRevisions(profileId)

        profiles.upsertProfile(snapshot.profile)
        snapshot.revisions.forEach { profiles.insertRevision(it) }
        profiles.upsertProfileActivities(snapshot.profileActivities)
        snapshot.dailyActivities.forEach { daily.insertRow(it) }
        snapshot.sessions.forEach { sessions.insert(it) }
    }

    suspend fun remindersEnabled(): Boolean =
        db.profiles().profileActivity(profileId, "sandhya")?.reminderConfig != null
}
