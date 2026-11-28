package com.hcworks.madhvadvija.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Everything one profile holds, as read from Room. Activity definitions are seeded by the app, so they are not
 * part of a backup. Reminder rows are not part of it either; reminders are restored from the profile's Sandhya setting.
 */
data class BackupSnapshot(
    val profile: UserProfileEntity,
    val revisions: List<ProfileRevisionEntity>,
    val profileActivities: List<ProfileActivityEntity>,
    val dailyActivities: List<DailyActivityEntity>,
    val sessions: List<PracticeSessionEntity>,
)

/**
 * JSON backup (spec section 12). Versioned, readable, offline. Decoding checks the format and the version; it does
 * not decide whether the data belongs on this device (SettingsRepository does that).
 */
object BackupCodec {
    /** Kept from before the rename to Dwija, so backups made by earlier versions still import. Do not change. */
    const val FORMAT = "madhva-dvija-backup"
    const val VERSION = 1

    fun encode(snapshot: BackupSnapshot, exportedAtMillis: Long): String {
        val root = JSONObject()
        root.put("format", FORMAT)
        root.put("version", VERSION)
        root.put("exportedAt", exportedAtMillis)
        root.put("profile", snapshot.profile.toJson())
        root.put("revisions", JSONArray(snapshot.revisions.map { it.toJson() }))
        root.put("profileActivities", JSONArray(snapshot.profileActivities.map { it.toJson() }))
        root.put("dailyActivities", JSONArray(snapshot.dailyActivities.map { it.toJson() }))
        root.put("sessions", JSONArray(snapshot.sessions.map { it.toJson() }))
        return root.toString(2)
    }

    /** Throws IllegalArgumentException for a file that is not a backup of this format and version. */
    fun decode(text: String): BackupSnapshot {
        val root = JSONObject(text)
        require(root.optString("format") == FORMAT) { "not a Dwija backup" }
        require(root.optInt("version", -1) == VERSION) { "unsupported backup version" }
        return BackupSnapshot(
            profile = root.getJSONObject("profile").toProfile(),
            revisions = root.getJSONArray("revisions").objects().map { it.toRevision() },
            profileActivities = root.getJSONArray("profileActivities").objects().map { it.toProfileActivity() },
            dailyActivities = root.getJSONArray("dailyActivities").objects().map { it.toDailyActivity() },
            sessions = root.getJSONArray("sessions").objects().map { it.toSession() },
        )
    }

    private fun UserProfileEntity.toJson() = JSONObject()
        .put("id", id)
        .put("currentAshrama", currentAshrama)
        .put("paddhatiId", paddhatiId ?: JSONObject.NULL)
        .put("language", language)
        .put("theme", theme)
        .put("onboardingCompletedAt", onboardingCompletedAt ?: JSONObject.NULL)

    private fun ProfileRevisionEntity.toJson() = JSONObject()
        .put("id", id)
        .put("profileId", profileId)
        .put("ashrama", ashrama)
        .put("paddhatiId", paddhatiId ?: JSONObject.NULL)
        .put("effectiveFrom", effectiveFrom)
        .put("reason", reason)

    private fun ProfileActivityEntity.toJson() = JSONObject()
        .put("id", id)
        .put("profileId", profileId)
        .put("activityDefinitionId", activityDefinitionId)
        .put("enabled", enabled)
        .put("goal", goal ?: JSONObject.NULL)
        .put("reminderConfig", reminderConfig ?: JSONObject.NULL)

    private fun DailyActivityEntity.toJson() = JSONObject()
        .put("id", id)
        .put("profileId", profileId)
        .put("activityDefinitionId", activityDefinitionId)
        .put("localDate", localDate)
        .put("period", period)
        .put("state", state)
        .put("dueWindowStart", dueWindowStart ?: JSONObject.NULL)
        .put("dueWindowEnd", dueWindowEnd ?: JSONObject.NULL)
        .put("profileRevisionId", profileRevisionId)

    private fun PracticeSessionEntity.toJson() = JSONObject()
        .put("id", id)
        .put("dailyActivityId", dailyActivityId ?: JSONObject.NULL)
        .put("practiceType", practiceType)
        .put("count", count ?: JSONObject.NULL)
        .put("durationSeconds", durationSeconds ?: JSONObject.NULL)
        .put("completedAt", completedAt)
        .put("notes", notes ?: JSONObject.NULL)

    private fun JSONObject.toProfile() = UserProfileEntity(
        id = getLong("id"),
        currentAshrama = getString("currentAshrama"),
        paddhatiId = stringOrNull("paddhatiId"),
        language = getString("language"),
        theme = getString("theme"),
        onboardingCompletedAt = longOrNull("onboardingCompletedAt"),
    )

    private fun JSONObject.toRevision() = ProfileRevisionEntity(
        id = getLong("id"),
        profileId = getLong("profileId"),
        ashrama = getString("ashrama"),
        paddhatiId = stringOrNull("paddhatiId"),
        effectiveFrom = getLong("effectiveFrom"),
        reason = getString("reason"),
    )

    private fun JSONObject.toProfileActivity() = ProfileActivityEntity(
        id = getLong("id"),
        profileId = getLong("profileId"),
        activityDefinitionId = getString("activityDefinitionId"),
        enabled = getBoolean("enabled"),
        goal = longOrNull("goal"),
        reminderConfig = stringOrNull("reminderConfig"),
    )

    private fun JSONObject.toDailyActivity() = DailyActivityEntity(
        id = getLong("id"),
        profileId = getLong("profileId"),
        activityDefinitionId = getString("activityDefinitionId"),
        localDate = getString("localDate"),
        period = getString("period"),
        state = getString("state"),
        dueWindowStart = longOrNull("dueWindowStart"),
        dueWindowEnd = longOrNull("dueWindowEnd"),
        profileRevisionId = getLong("profileRevisionId"),
    )

    private fun JSONObject.toSession() = PracticeSessionEntity(
        id = getLong("id"),
        dailyActivityId = longOrNull("dailyActivityId"),
        practiceType = getString("practiceType"),
        count = longOrNull("count"),
        durationSeconds = longOrNull("durationSeconds"),
        completedAt = getLong("completedAt"),
        notes = stringOrNull("notes"),
    )

    private fun JSONObject.stringOrNull(key: String): String? = if (isNull(key)) null else getString(key)

    private fun JSONObject.longOrNull(key: String): Long? = if (isNull(key)) null else getLong(key)

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }
}
