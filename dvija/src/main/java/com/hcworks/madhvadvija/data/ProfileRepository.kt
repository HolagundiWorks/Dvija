package com.hcworks.madhvadvija.data

import androidx.room.withTransaction
import com.hcworks.madhvadvija.domain.ActivityCatalogue
import com.hcworks.madhvadvija.domain.ActivityCategory
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.OnboardingRules
import com.hcworks.madhvadvija.domain.OnboardingState
import com.hcworks.madhvadvija.domain.PaddhatiStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * The profile, its revisions and today's activities (spec sections 5, 8 and 11).
 *
 * Finish runs in one Room transaction: profile, revision, activity settings, today's rows and the completion
 * time are written together or not at all. A second Finish changes nothing, because the completion time is
 * checked first and every daily row has a unique key.
 */
class ProfileRepository(private val db: PracticeDatabase) {

    /** Null only until Room delivers the first value; then true or false. Lets the app avoid a flash of onboarding. */
    fun observeOnboardingComplete(): Flow<Boolean?> =
        db.profiles().observeProfile(PracticeDatabase.PROFILE_ID).map { it?.onboardingCompletedAt != null }

    /**
     * Creates the profile. Returns false if onboarding was already completed (nothing is written).
     * [today] is the local date "yyyy-MM-dd" in the device zone; [now] is epoch millis.
     */
    suspend fun finishOnboarding(state: OnboardingState, now: Long, today: String): Boolean {
        require(OnboardingRules.canFinish(state)) { "Finish needs a complete draft" }
        val ashrama = requireNotNull(state.ashrama)
        val household = OnboardingRules.householdFor(state)
        val scoped = state.copy(householdObservances = household)
        val paddhatiId = if (state.paddhatiStatus == PaddhatiStatus.SELECTED) state.paddhatiId else null
        val profileId = PracticeDatabase.PROFILE_ID

        return db.withTransaction {
            val profiles = db.profiles()
            if (profiles.profile(profileId)?.onboardingCompletedAt != null) return@withTransaction false

            profiles.insertProfileIfAbsent(
                UserProfileEntity(
                    id = profileId,
                    currentAshrama = ashrama.name,
                    paddhatiId = paddhatiId,
                    language = "en",
                    theme = "system",
                    onboardingCompletedAt = null,
                ),
            )
            val revisionId = profiles.insertRevision(
                ProfileRevisionEntity(
                    profileId = profileId,
                    ashrama = ashrama.name,
                    paddhatiId = paddhatiId,
                    effectiveFrom = now,
                    reason = "onboarding",
                ),
            )

            profiles.upsertActivityDefinitions(ActivityCatalogue.all.map { spec ->
                ActivityDefinitionEntity(
                    id = spec.id,
                    category = spec.category.name,
                    titleKey = spec.titleKey,
                    ashramaApplicability = spec.ashramas.joinToString(",") { it.name },
                    obligationClass = spec.obligationClass.name,
                    eligibilityRule = spec.eligibilityRule,
                    sourceId = null,
                )
            })

            val applicable = ActivityCatalogue.applicableTo(ashrama)
            profiles.upsertProfileActivities(applicable.map { spec ->
                ProfileActivityEntity(
                    profileId = profileId,
                    activityDefinitionId = spec.id,
                    enabled = ActivityCatalogue.isEnabled(spec, scoped),
                    // The personal goal belongs to additional Nama Japa only. Gayatri targets are configured later.
                    goal = if (spec.id == "japa_nama") state.japaGoal else null,
                    reminderConfig = null,
                )
            })

            val todayRows = applicable
                .filter { ActivityCatalogue.isEnabled(it, scoped) }
                .flatMap { spec ->
                    ActivityCatalogue.periodsFor(spec).map { period ->
                        DailyActivityEntity(
                            profileId = profileId,
                            activityDefinitionId = spec.id,
                            localDate = today,
                            period = period.name,
                            state = ActivityState.PENDING.name,
                            dueWindowStart = null,
                            dueWindowEnd = null,
                            profileRevisionId = revisionId,
                        )
                    }
                }
            db.dailyActivities().insertIfAbsent(todayRows)

            if (state.remindersEnabled) {
                // Reminders are opt-in and off by default. Sandhya reminders follow its three periods.
                profiles.insertReminder(
                    ReminderEntity(
                        profileId = profileId,
                        activityId = "sandhya",
                        enabled = true,
                        localTime = null,
                        schedulePolicy = "per-period",
                    ),
                )
            }

            profiles.upsertProfile(
                UserProfileEntity(
                    id = profileId,
                    currentAshrama = ashrama.name,
                    paddhatiId = paddhatiId,
                    language = "en",
                    theme = "system",
                    onboardingCompletedAt = now,
                ),
            )
            true
        }
    }

    /**
     * Keeps today's rows in step with the enabled activities (idempotent: unique keys), and closes past days
     * (PENDING becomes MISSED at the day boundary). Safe to call every time the dashboard opens.
     */
    suspend fun refreshDay(today: String): Unit = db.withTransaction {
        val profileId = PracticeDatabase.PROFILE_ID
        val profile = db.profiles().profile(profileId) ?: return@withTransaction
        if (profile.onboardingCompletedAt == null) return@withTransaction
        val revisionId = db.profiles().latestRevision(profileId)?.id ?: return@withTransaction
        val ashrama = Ashrama.valueOf(profile.currentAshrama)
        val enabledIds = db.profiles().profileActivities(profileId).filter { it.enabled }.map { it.activityDefinitionId }.toSet()
        val rows = ActivityCatalogue.applicableTo(ashrama)
            .filter { it.id in enabledIds }
            .flatMap { spec ->
                ActivityCatalogue.periodsFor(spec).map { period ->
                    DailyActivityEntity(
                        profileId = profileId,
                        activityDefinitionId = spec.id,
                        localDate = today,
                        period = period.name,
                        state = ActivityState.PENDING.name,
                        dueWindowStart = null,
                        dueWindowEnd = null,
                        profileRevisionId = revisionId,
                    )
                }
            }
        db.dailyActivities().insertIfAbsent(rows)
        db.dailyActivities().markPastPendingMissed(profileId, today)
    }

    /** Activity ids switched on for the profile (for the dashboard's tracked list). */
    suspend fun enabledActivityIds(): Set<String> =
        db.profiles().profileActivities(PracticeDatabase.PROFILE_ID).filter { it.enabled }.map { it.activityDefinitionId }.toSet()

    /** The local date of the routine's first revision ("yyyy-MM-dd"), or null before onboarding. */
    suspend fun routineStartDate(zoneDateOf: (Long) -> String): String? =
        db.profiles().firstRevision(PracticeDatabase.PROFILE_ID)?.let { zoneDateOf(it.effectiveFrom) }

    /** Tracked categories for the stored profile, for the Settings and dashboard summaries. */
    suspend fun trackedCategories(): Set<ActivityCategory> {
        val rows = db.profiles().profileActivities(PracticeDatabase.PROFILE_ID)
        return rows.filter { it.enabled }
            .mapNotNull { row -> ActivityCatalogue.all.firstOrNull { it.id == row.activityDefinitionId }?.category }
            .toSet()
    }
}
