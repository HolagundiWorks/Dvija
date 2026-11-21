package com.hcworks.madhvadvija.data

import androidx.room.withTransaction
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.PracticeRules
import com.hcworks.madhvadvija.domain.RitualPeriod
import kotlinx.coroutines.flow.Flow

/**
 * Manual tracking (spec sections 10 and 11). Every change runs in one transaction with an audit session row, so
 * a correction keeps the earlier record instead of overwriting it.
 */
class PracticeRepository(private val db: PracticeDatabase) {

    private val profileId = PracticeDatabase.PROFILE_ID

    fun observeDay(date: String): Flow<List<DailyActivityEntity>> =
        db.dailyActivities().observeRange(profileId, date, date)

    fun observeTotals(): Flow<List<SessionTotal>> = db.sessions().observeTotals()

    fun observeDurationTotals(): Flow<List<SessionTotal>> = db.sessions().observeDurationTotals()

    /** Marks one period done, or undoes it. Only the day that is open can change; past days are read-only for now. */
    suspend fun toggle(date: String, activityId: String, period: RitualPeriod, now: Long, today: String) = db.withTransaction {
        val row = db.dailyActivities().find(profileId, date, activityId, period.name) ?: return@withTransaction
        val current = ActivityState.valueOf(row.state)
        val next = if (current == ActivityState.COMPLETED) PracticeRules.reopened(date, today) else PracticeRules.toggled(current)
        db.dailyActivities().setState(row.id, next.name)
        db.sessions().insert(
            PracticeSessionEntity(
                dailyActivityId = row.id,
                practiceType = activityId,
                count = null,
                durationSeconds = null,
                completedAt = now,
                notes = if (next == ActivityState.COMPLETED) "marked done" else "undone",
            ),
        )
    }

    /** The user excuses one period (spec section 5). EXCUSED is never set automatically. Reverting it clears the excuse. */
    suspend fun setExcused(date: String, activityId: String, period: RitualPeriod, excused: Boolean, now: Long, today: String) = db.withTransaction {
        val row = db.dailyActivities().find(profileId, date, activityId, period.name) ?: return@withTransaction
        val next = if (excused) ActivityState.EXCUSED else PracticeRules.reopened(date, today)
        db.dailyActivities().setState(row.id, next.name)
        db.sessions().insert(
            PracticeSessionEntity(
                dailyActivityId = row.id,
                practiceType = activityId,
                count = null,
                durationSeconds = null,
                completedAt = now,
                notes = if (excused) "excused by user" else "excuse removed",
            ),
        )
    }

    /**
     * Logs a count for a Japa row (or corrects it with a negative amount). A personal goal completes the row when
     * the total reaches it. Without a goal, the row stays as the user set it.
     */
    suspend fun logCount(date: String, activityId: String, amount: Long, now: Long) {
        require(PracticeRules.isValidCount(amount)) { "count out of range" }
        db.withTransaction {
            val row = db.dailyActivities().find(profileId, date, activityId, RitualPeriod.ANYTIME.name) ?: return@withTransaction
            db.sessions().insert(
                PracticeSessionEntity(
                    dailyActivityId = row.id,
                    practiceType = activityId,
                    count = amount,
                    durationSeconds = null,
                    completedAt = now,
                    notes = if (amount < 0) "correction" else "count",
                ),
            )
            val total = db.sessions().forDailyActivity(row.id).sumOf { it.count ?: 0L }
            val goal = db.profiles().profileActivity(profileId, activityId)?.goal
            if (PracticeRules.goalReached(total, goal)) {
                db.dailyActivities().setState(row.id, ActivityState.COMPLETED.name)
            } else if (ActivityState.valueOf(row.state) == ActivityState.COMPLETED && goal != null) {
                db.dailyActivities().setState(row.id, ActivityState.PENDING.name)
            }
        }
    }

    /**
     * Logs minutes of Svadhyaya or Stotra on the day's row. The row's completion is still set by the user, so a logged
     * duration never marks the practice done on its own.
     */
    suspend fun logDuration(date: String, activityId: String, minutes: Long, now: Long) {
        require(PracticeRules.isValidDuration(minutes)) { "duration out of range" }
        db.withTransaction {
            val row = db.dailyActivities().find(profileId, date, activityId, RitualPeriod.ANYTIME.name) ?: return@withTransaction
            db.sessions().insert(
                PracticeSessionEntity(
                    dailyActivityId = row.id,
                    practiceType = activityId,
                    count = null,
                    durationSeconds = minutes * 60,
                    completedAt = now,
                    notes = "duration",
                ),
            )
        }
    }

    suspend fun goalFor(activityId: String): Long? = db.profiles().profileActivity(profileId, activityId)?.goal
}
