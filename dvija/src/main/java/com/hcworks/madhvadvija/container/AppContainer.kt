package com.hcworks.madhvadvija.container

import android.content.Context
import com.hcworks.madhvadvija.BuildConfig
import com.hcworks.madhvadvija.data.CalculatedPanchangaRepository
import com.hcworks.madhvadvija.data.OnboardingDraftStore
import com.hcworks.madhvadvija.data.PanchangaApiClient
import com.hcworks.madhvadvija.data.SandhyaGuideRepository
import com.hcworks.madhvadvija.data.PanchangaRepository
import com.hcworks.madhvadvija.data.PanchangaSettingsStore
import com.hcworks.madhvadvija.data.PracticeRepository
import com.hcworks.madhvadvija.data.PracticeDatabase
import com.hcworks.madhvadvija.data.ProfileRepository
import com.hcworks.madhvadvija.data.SettingsRepository
import com.hcworks.madhvadvija.reminders.ReminderScheduler

/** Manual dependency container (spec section 13 allows the project convention; there is no Hilt yet). */
class AppContainer(context: Context) {
    val database: PracticeDatabase = PracticeDatabase.open(context)
    val draftStore: OnboardingDraftStore = OnboardingDraftStore(context)
    val profiles: ProfileRepository = ProfileRepository(database)
    val practice: PracticeRepository = PracticeRepository(database)
    val settings: SettingsRepository = SettingsRepository(database, profiles)
    val reminders: ReminderScheduler = ReminderScheduler(context.applicationContext)
    private val panchangaApi: PanchangaApiClient = PanchangaApiClient(BuildConfig.PANCHANGA_API_BASE_URL)
    val panchanga: PanchangaRepository = PanchangaRepository(context.applicationContext, panchangaApi)
    val panchangaSettings: PanchangaSettingsStore = PanchangaSettingsStore(context.applicationContext)
    val calculatedPanchanga: CalculatedPanchangaRepository = CalculatedPanchangaRepository(panchangaApi)
    val sandhyaGuides: SandhyaGuideRepository = SandhyaGuideRepository(context.applicationContext)
}
