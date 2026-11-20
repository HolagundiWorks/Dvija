package com.hcworks.madhvadvija.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Room schema, Final Developer Specification section 11. Version 1.
// Local dates are "yyyy-MM-dd" in the device zone; instants are epoch millis (UTC).

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Long,
    val currentAshrama: String,
    val paddhatiId: String?,
    val language: String,
    val theme: String,
    val onboardingCompletedAt: Long?,
)

@Entity(
    tableName = "profile_revision",
    foreignKeys = [ForeignKey(entity = UserProfileEntity::class, parentColumns = ["id"], childColumns = ["profileId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("profileId")],
)
data class ProfileRevisionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val ashrama: String,
    val paddhatiId: String?,
    val effectiveFrom: Long,
    val reason: String,
)

@Entity(tableName = "activity_definition")
data class ActivityDefinitionEntity(
    @PrimaryKey val id: String,
    val category: String,
    val titleKey: String,
    val ashramaApplicability: String,
    val obligationClass: String,
    val eligibilityRule: String,
    val sourceId: String?,
)

@Entity(
    tableName = "profile_activity",
    foreignKeys = [ForeignKey(entity = UserProfileEntity::class, parentColumns = ["id"], childColumns = ["profileId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["profileId", "activityDefinitionId"], unique = true)],
)
data class ProfileActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val activityDefinitionId: String,
    val enabled: Boolean,
    val goal: Long?,
    val reminderConfig: String?,
)

/**
 * One daily instance. The unique key (profileId, activityDefinitionId, localDate, period) stops duplicate rows
 * when Finish or a day change runs twice (spec sections 5 and 11).
 */
@Entity(
    tableName = "daily_activity",
    foreignKeys = [ForeignKey(entity = UserProfileEntity::class, parentColumns = ["id"], childColumns = ["profileId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["profileId", "activityDefinitionId", "localDate", "period"], unique = true)],
)
data class DailyActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val activityDefinitionId: String,
    val localDate: String,
    val period: String,
    val state: String,
    val dueWindowStart: Long?,
    val dueWindowEnd: Long?,
    val profileRevisionId: Long,
)

@Entity(
    tableName = "practice_session",
    indices = [Index("dailyActivityId")],
)
data class PracticeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dailyActivityId: Long?,
    val practiceType: String,
    val count: Long?,
    val durationSeconds: Long?,
    val completedAt: Long,
    val notes: String?,
)

@Entity(tableName = "content_reference")
data class ContentReferenceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val language: String,
    val source: String,
    val reviewer: String?,
    val version: String?,
    val paddhatiId: String?,
    val eligibilityTags: String,
    val verified: Boolean,
)

@Entity(tableName = "reminder")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val activityId: String,
    val enabled: Boolean,
    val localTime: String?,
    val schedulePolicy: String,
)
