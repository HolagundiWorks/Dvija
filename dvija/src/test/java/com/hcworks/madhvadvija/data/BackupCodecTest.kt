package com.hcworks.madhvadvija.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupCodecTest {

    private val snapshot = BackupSnapshot(
        profile = UserProfileEntity(
            id = 1L,
            currentAshrama = "GRIHASTHA",
            paddhatiId = null,
            language = "en",
            theme = "dark",
            onboardingCompletedAt = 1_700_000_000_000L,
        ),
        revisions = listOf(
            ProfileRevisionEntity(id = 1L, profileId = 1L, ashrama = "GRIHASTHA", paddhatiId = null, effectiveFrom = 10L, reason = "onboarding"),
        ),
        profileActivities = listOf(
            ProfileActivityEntity(id = 1L, profileId = 1L, activityDefinitionId = "japa_nama", enabled = true, goal = 108L, reminderConfig = null),
            ProfileActivityEntity(id = 2L, profileId = 1L, activityDefinitionId = "sandhya", enabled = true, goal = null, reminderConfig = "per-period"),
        ),
        dailyActivities = listOf(
            DailyActivityEntity(
                id = 7L, profileId = 1L, activityDefinitionId = "sandhya", localDate = "2026-11-20", period = "PRATAH",
                state = "COMPLETED", dueWindowStart = null, dueWindowEnd = null, profileRevisionId = 1L,
            ),
        ),
        sessions = listOf(
            PracticeSessionEntity(id = 3L, dailyActivityId = 7L, practiceType = "sandhya", count = null, durationSeconds = null, completedAt = 20L, notes = "marked done"),
            PracticeSessionEntity(id = 4L, dailyActivityId = 7L, practiceType = "japa_nama", count = -8L, durationSeconds = null, completedAt = 21L, notes = null),
        ),
    )

    @Test
    fun roundTrip_keepsEveryRowAndEveryNull() {
        val text = BackupCodec.encode(snapshot, exportedAtMillis = 99L)
        assertEquals(snapshot, BackupCodec.decode(text))
    }

    @Test
    fun decode_rejectsAnotherFormat() {
        val text = BackupCodec.encode(snapshot, 0L).replace(BackupCodec.FORMAT, "something-else")
        assertThrows(IllegalArgumentException::class.java) { BackupCodec.decode(text) }
    }

    @Test
    fun decode_rejectsAnotherVersion() {
        val text = BackupCodec.encode(snapshot, 0L).replace("\"version\": ${BackupCodec.VERSION}", "\"version\": 99")
        assertThrows(IllegalArgumentException::class.java) { BackupCodec.decode(text) }
    }
}
