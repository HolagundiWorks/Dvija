package com.paperdesk.launcher.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.paperdesk.launcher.onboarding.ActivityId
import com.paperdesk.launcher.onboarding.CompletionStatus

/**
 * One daily record. The key (localDate, activityId, sessionId) is stable, so repeated saves are upserts and
 * never duplicates. sessionId is the Sandhya period name, or a session number for other activities.
 * [updatedAt] is the time of the last correction, so retroactive edits keep their timestamp.
 */
@Entity(tableName = "daily_logs", primaryKeys = ["localDate", "activityId", "sessionId"])
data class DailyLogEntity(
    val localDate: String,
    val activityId: String,
    val sessionId: String,
    val status: String,
    val updatedAt: Long,
)

@Dao
interface DailyLogDao {
    @Upsert
    suspend fun upsert(entry: DailyLogEntity)

    @Query("SELECT * FROM daily_logs WHERE localDate BETWEEN :from AND :to ORDER BY localDate")
    suspend fun range(from: String, to: String): List<DailyLogEntity>
}

/** Daily logs, sessions and history (Grihastha spec, section 6). Version 1; add migrations when the schema changes. */
@Database(entities = [DailyLogEntity::class], version = 1, exportSchema = false)
abstract class PracticeDatabase : RoomDatabase() {
    abstract fun dailyLogs(): DailyLogDao

    companion object {
        fun open(context: Context): PracticeDatabase =
            Room.databaseBuilder(context.applicationContext, PracticeDatabase::class.java, "dvija_practice.db")
                .build()
    }
}

/** Writes daily statuses. Corrections overwrite the same key and refresh the timestamp. */
class PracticeLogRepository(private val dao: DailyLogDao) {
    suspend fun record(
        localDate: String,
        activity: ActivityId,
        sessionId: String,
        status: CompletionStatus,
        now: Long,
    ) {
        dao.upsert(DailyLogEntity(localDate, activity.name, sessionId, status.name, now))
    }

    suspend fun range(from: String, to: String): List<DailyLogEntity> = dao.range(from, to)
}
