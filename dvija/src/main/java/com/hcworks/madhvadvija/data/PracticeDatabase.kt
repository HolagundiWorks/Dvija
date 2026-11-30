package com.hcworks.madhvadvija.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = :id")
    suspend fun profile(id: Long): UserProfileEntity?

    @Query("SELECT * FROM user_profile WHERE id = :id")
    fun observeProfile(id: Long): Flow<UserProfileEntity?>

    /** Ignored when a profile already exists, so a repeated Finish never overwrites or duplicates it. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProfileIfAbsent(profile: UserProfileEntity): Long

    @Upsert
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Insert
    suspend fun insertRevision(revision: ProfileRevisionEntity): Long

    @Upsert
    suspend fun upsertActivityDefinitions(definitions: List<ActivityDefinitionEntity>)

    @Upsert
    suspend fun upsertProfileActivities(items: List<ProfileActivityEntity>)

    @Insert
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Query("SELECT * FROM profile_activity WHERE profileId = :profileId")
    suspend fun profileActivities(profileId: Long): List<ProfileActivityEntity>

    @Query("SELECT * FROM profile_activity WHERE profileId = :profileId")
    fun observeProfileActivities(profileId: Long): Flow<List<ProfileActivityEntity>>

    @Query("SELECT * FROM profile_activity WHERE profileId = :profileId AND activityDefinitionId = :activityId LIMIT 1")
    suspend fun profileActivity(profileId: Long, activityId: String): ProfileActivityEntity?

    @Query("UPDATE user_profile SET currentAshrama = :ashrama WHERE id = :id")
    suspend fun setAshrama(id: Long, ashrama: String)

    @Query("UPDATE user_profile SET paddhatiId = :paddhatiId WHERE id = :id")
    suspend fun setPaddhati(id: Long, paddhatiId: String?)

    @Query("UPDATE user_profile SET theme = :theme WHERE id = :id")
    suspend fun setTheme(id: Long, theme: String)

    @Query("UPDATE profile_activity SET enabled = :enabled WHERE profileId = :profileId AND activityDefinitionId = :activityId")
    suspend fun setActivityEnabled(profileId: Long, activityId: String, enabled: Boolean)

    @Query("UPDATE profile_activity SET goal = :goal WHERE profileId = :profileId AND activityDefinitionId = :activityId")
    suspend fun setGoal(profileId: Long, activityId: String, goal: Long?)

    @Query("UPDATE profile_activity SET reminderConfig = :config WHERE profileId = :profileId AND activityDefinitionId = :activityId")
    suspend fun setReminderConfig(profileId: Long, activityId: String, config: String?)

    @Query("SELECT theme FROM user_profile WHERE id = :id")
    fun observeTheme(id: Long): Flow<String?>

    @Query("SELECT * FROM profile_revision WHERE profileId = :profileId ORDER BY effectiveFrom ASC LIMIT 1")
    suspend fun firstRevision(profileId: Long): ProfileRevisionEntity?

    @Query("SELECT * FROM profile_revision WHERE profileId = :profileId ORDER BY effectiveFrom DESC LIMIT 1")
    suspend fun latestRevision(profileId: Long): ProfileRevisionEntity?

    // Backup and restore (BackupCodec). Restore replaces this profile's records inside one transaction.
    @Query("SELECT * FROM profile_revision WHERE profileId = :profileId ORDER BY id")
    suspend fun revisions(profileId: Long): List<ProfileRevisionEntity>

    @Query("DELETE FROM profile_revision WHERE profileId = :profileId")
    suspend fun deleteRevisions(profileId: Long)

    @Query("DELETE FROM profile_activity WHERE profileId = :profileId")
    suspend fun deleteProfileActivities(profileId: Long)
}

@Dao
interface DailyActivityDao {
    /** Returns -1 for a row that already exists (unique key), which keeps today's initialisation idempotent. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(rows: List<DailyActivityEntity>): List<Long>

    @Query("SELECT * FROM daily_activity WHERE profileId = :profileId AND localDate = :date ORDER BY activityDefinitionId, period")
    fun observeDay(profileId: Long, date: String): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE profileId = :profileId AND localDate = :date")
    suspend fun rowsForDay(profileId: Long, date: String): List<DailyActivityEntity>

    @Query("SELECT * FROM daily_activity WHERE profileId = :profileId AND localDate BETWEEN :from AND :to ORDER BY localDate")
    fun observeRange(profileId: Long, from: String, to: String): Flow<List<DailyActivityEntity>>

    /** Every Sandhya row, for the whole history. The streak is counted from these, not from one week. */
    @Query("SELECT * FROM daily_activity WHERE profileId = :profileId AND activityDefinitionId = 'sandhya'")
    fun observeSandhya(profileId: Long): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE profileId = :profileId AND activityDefinitionId = 'sandhya'")
    suspend fun sandhyaRows(profileId: Long): List<DailyActivityEntity>

    /** Past days end at local midnight: any day before [today] that is still PENDING is now MISSED. */
    /** Removes today's pending rows for activities that were switched off or hidden. Completed rows are kept. */
    @Query("DELETE FROM daily_activity WHERE profileId = :profileId AND localDate = :date AND state = 'PENDING' AND activityDefinitionId IN (:activityIds)")
    suspend fun deletePendingFor(profileId: Long, date: String, activityIds: List<String>): Int

    @Query("UPDATE daily_activity SET state = 'MISSED' WHERE profileId = :profileId AND localDate < :today AND state = 'PENDING'")
    suspend fun markPastPendingMissed(profileId: Long, today: String): Int

    @Query("UPDATE daily_activity SET state = :state WHERE id = :id")
    suspend fun setState(id: Long, state: String)

    @Query("SELECT * FROM daily_activity WHERE profileId = :profileId AND localDate = :date AND activityDefinitionId = :activityId AND period = :period LIMIT 1")
    suspend fun find(profileId: Long, date: String, activityId: String, period: String): DailyActivityEntity?

    /** Restore only: inserts a row with its original id, so practice sessions still point at it. */
    @Insert
    suspend fun insertRow(row: DailyActivityEntity): Long

    @Query("SELECT * FROM daily_activity WHERE profileId = :profileId ORDER BY id")
    suspend fun allForProfile(profileId: Long): List<DailyActivityEntity>

    @Query("DELETE FROM daily_activity WHERE profileId = :profileId")
    suspend fun deleteForProfile(profileId: Long)
}

@Dao
interface PracticeSessionDao {
    @Insert
    suspend fun insert(session: PracticeSessionEntity): Long

    @Query("SELECT * FROM practice_session WHERE dailyActivityId = :dailyActivityId ORDER BY completedAt")
    suspend fun forDailyActivity(dailyActivityId: Long): List<PracticeSessionEntity>

    /** Sum of counts per daily row. Corrections are negative entries, so history is never rewritten. */
    @Query("SELECT dailyActivityId AS dailyActivityId, SUM(count) AS total FROM practice_session WHERE dailyActivityId IS NOT NULL GROUP BY dailyActivityId")
    fun observeTotals(): Flow<List<SessionTotal>>

    /** Lifetime count for one japa practice. Corrections are negative entries, so the sum is the true total. */
    @Query("SELECT COALESCE(SUM(s.count), 0) FROM practice_session s INNER JOIN daily_activity d ON s.dailyActivityId = d.id WHERE d.profileId = :profileId AND s.practiceType = :practiceType")
    fun observeLifetimeCount(profileId: Long, practiceType: String): Flow<Long>

    /** Logged minutes per daily row, as seconds in the database (Svadhyaya and Stotra durations). */
    @Query("SELECT dailyActivityId AS dailyActivityId, SUM(durationSeconds) AS total FROM practice_session WHERE dailyActivityId IS NOT NULL AND durationSeconds IS NOT NULL GROUP BY dailyActivityId")
    fun observeDurationTotals(): Flow<List<SessionTotal>>

    @Query("SELECT s.* FROM practice_session s INNER JOIN daily_activity d ON s.dailyActivityId = d.id WHERE d.profileId = :profileId ORDER BY s.id")
    suspend fun forProfile(profileId: Long): List<PracticeSessionEntity>

    @Query("DELETE FROM practice_session WHERE dailyActivityId IN (SELECT id FROM daily_activity WHERE profileId = :profileId)")
    suspend fun deleteForProfile(profileId: Long)
}

data class SessionTotal(val dailyActivityId: Long, val total: Long?)

@Database(
    entities = [
        UserProfileEntity::class,
        ProfileRevisionEntity::class,
        ActivityDefinitionEntity::class,
        ProfileActivityEntity::class,
        DailyActivityEntity::class,
        PracticeSessionEntity::class,
        ContentReferenceEntity::class,
        ReminderEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class PracticeDatabase : RoomDatabase() {
    abstract fun profiles(): ProfileDao
    abstract fun dailyActivities(): DailyActivityDao
    abstract fun sessions(): PracticeSessionDao

    companion object {
        /** The single local profile id. The app has one profile per device (spec section 8 keeps history by revision). */
        const val PROFILE_ID = 1L

        /** Kept from before the rename to Dwija: renaming the file would leave existing records behind. Do not change. */
        private const val FILE_NAME = "madhva_dvija.db"

        fun open(context: Context): PracticeDatabase =
            Room.databaseBuilder(context.applicationContext, PracticeDatabase::class.java, FILE_NAME)
                .build()
    }
}
