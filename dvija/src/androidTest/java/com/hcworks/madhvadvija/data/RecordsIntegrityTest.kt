package com.hcworks.madhvadvija.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.OnboardingState
import com.hcworks.madhvadvija.domain.RitualPeriod
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Spec section 17, acceptance tests 4, 5 and 8, and the duration log (section 10). These run the real repositories
 * against an in-memory Room database on a device, so they cover the transactions as well as the rules.
 */
@RunWith(AndroidJUnit4::class)
class RecordsIntegrityTest {

    private lateinit var db: PracticeDatabase
    private lateinit var profiles: ProfileRepository
    private lateinit var settings: SettingsRepository
    private lateinit var practice: PracticeRepository

    private val today = "2026-11-21"
    private val now = 1_700_000_000_000L
    private val profileId = PracticeDatabase.PROFILE_ID

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, PracticeDatabase::class.java).build()
        profiles = ProfileRepository(db)
        settings = SettingsRepository(db, profiles)
        practice = PracticeRepository(db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    /** Acceptance 4: a repeated Finish creates one profile and no duplicate daily rows. */
    @Test
    fun repeatedFinish_createsOneProfileAndNoDuplicateRows() = runBlocking {
        val draft = OnboardingState(ashrama = Ashrama.BRAHMACHARI)
        assertTrue(profiles.finishOnboarding(draft, now, today))
        val rowsAfterFirstFinish = db.dailyActivities().allForProfile(profileId).size
        assertTrue(rowsAfterFirstFinish > 0)

        assertFalse(profiles.finishOnboarding(draft, now + 1_000, today))
        assertEquals(rowsAfterFirstFinish, db.dailyActivities().allForProfile(profileId).size)
        assertNotNull(db.profiles().profile(profileId))
    }

    /** Acceptance 5: an ashrama change keeps completed logs and adds a revision. */
    @Test
    fun ashramaChange_keepsCompletedLogs_andAddsRevision() = runBlocking {
        profiles.finishOnboarding(OnboardingState(ashrama = Ashrama.BRAHMACHARI), now, today)
        practice.toggle(today, "sandhya", RitualPeriod.PRATAH, now, today)

        settings.changeAshrama(Ashrama.GRIHASTHA, now + 1_000, today)

        val row = db.dailyActivities().find(profileId, today, "sandhya", RitualPeriod.PRATAH.name)
        assertNotNull(row)
        assertEquals(ActivityState.COMPLETED.name, row!!.state)
        assertEquals(2, db.profiles().revisions(profileId).size)
        assertEquals("GRIHASTHA", db.profiles().profile(profileId)!!.currentAshrama)
        assertEquals(1, db.sessions().forProfile(profileId).count { it.practiceType == "sandhya" })
    }

    /** Acceptance 8: Gayatri and Nama Japa are counted separately, never added together. */
    @Test
    fun gayatriAndNamaJapa_countSeparately() = runBlocking {
        profiles.finishOnboarding(OnboardingState(ashrama = Ashrama.BRAHMACHARI), now, today)
        practice.logCount(today, "japa_gayatri", 108, now)
        practice.logCount(today, "japa_nama", 10, now)

        val gayatri = db.dailyActivities().find(profileId, today, "japa_gayatri", RitualPeriod.ANYTIME.name)!!
        val nama = db.dailyActivities().find(profileId, today, "japa_nama", RitualPeriod.ANYTIME.name)!!
        assertEquals(108L, db.sessions().forDailyActivity(gayatri.id).sumOf { it.count ?: 0L })
        assertEquals(10L, db.sessions().forDailyActivity(nama.id).sumOf { it.count ?: 0L })
    }

    /** Section 10: a logged duration is stored in seconds and never marks the row done by itself. */
    @Test
    fun svadhyayaDuration_isLoggedWithoutCompletingTheRow() = runBlocking {
        profiles.finishOnboarding(OnboardingState(ashrama = Ashrama.BRAHMACHARI), now, today)
        practice.logDuration(today, "svadhyaya", 15, now)

        val row = db.dailyActivities().find(profileId, today, "svadhyaya", RitualPeriod.ANYTIME.name)!!
        assertEquals(900L, db.sessions().forDailyActivity(row.id).sumOf { it.durationSeconds ?: 0L })
        assertEquals(ActivityState.PENDING.name, row.state)
    }
}
