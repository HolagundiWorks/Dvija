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

    @Query("SELECT * FROM profile_activity WHERE profileId = :profileId AND activityDefinitionId = :activityId LIMIT 1")
    suspend fun profileActivity(profileId: Long, activityId: String): ProfileActivityEntity?

    @Query("SELECT * FROM profile_revision WHERE profileId = :profileId ORDER BY effectiveFrom ASC LIMIT 1")
    suspend fun firstRevision(profileId: Long): ProfileRevisionEntity?

    @Query("SELECT * FROM profile_revision WHERE profileId = :profileId ORDER BY effectiveFrom DESC LIMIT 1")
    suspend fun latestRevision(profileId: Long): ProfileRevisionEntity?
}

@Dao
interface DailyActivityDao {
    /** Returns -1 for a row that already exists (unique key), which keeps today's initialisation idempotent. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(rows: List<DailyActivityEntity>): List<Long>

    @Query("SELECT * FROM daily_activity WHERE profileId = :profileId AND localDate = :date ORDER BY activityDefinitionId, period")
    fun observeDay(profileId: Long, date: String): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE profileId = :profileId AND localDate BETWEEN :from AND :to ORDER BY localDate")
    fun observeRange(profileId: Long, from: String, to: String): Flow<List<DailyActivityEntity>>

    /** Past days end at local midnight: any day before [today] that is still PENDING is now MISSED. */
    @Query("UPDATE daily_activity SET state = 'MISSED' WHERE profileId = :profileId AND localDate < :today AND state = 'PENDING'")
    suspend fun markPastPendingMissed(profileId: Long, today: String): Int

    @Query("UPDATE daily_activity SET state = :state WHERE id = :id")
    suspend fun setState(id: Long, state: String)

    @Query("SELECT * FROM daily_activity WHERE profileId = :profileId AND localDate = :date AND activityDefinitionId = :activityId AND period = :period LIMIT 1")
    suspend fun find(profileId: Long, date: String, activityId: String, period: String): DailyActivityEntity?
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
    exportSchema = false,
)
abstract class PracticeDatabase : RoomDatabase() {
    abstract fun profiles(): ProfileDao
    abstract fun dailyActivities(): DailyActivityDao
    abstract fun sessions(): PracticeSessionDao

    companion object {
        /** The single local profile id. The app has one profile per device (spec section 8 keeps history by revision). */
        const val PROFILE_ID = 1L

        fun open(context: Context): PracticeDatabase =
            Room.databaseBuilder(context.applicationContext, PracticeDatabase::class.java, "madhva_dvija.db")
                .build()
    }
}
